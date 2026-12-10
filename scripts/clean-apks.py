#!/usr/bin/env python3
"""Prune build/apks so only useful artifacts survive.

Keeps, per package:
  - every source artifact whose version is a current Constants target,
  - the newest source version overall (pending bump),
  - the newest patched output (`*-patches-*.apk`, regenerable),
  - anything whose package/version cannot be parsed (reported, kept).

Deletes older source versions, duplicate formats of a kept version,
and stale patched outputs. Dry-run by default; pass --apply to delete.

Usage:
  python3 scripts/clean-apks.py [--apply] [--root DIR]
"""

import argparse
import glob
import importlib.util
import os
import re
import sys

HERE = os.path.dirname(os.path.abspath(__file__))
ROOT = os.path.dirname(HERE)


def load_checker():
    spec = importlib.util.spec_from_file_location(
        "check_app_updates",
        os.path.join(ROOT, ".github", "scripts", "check-app-updates.py"),
    )
    m = importlib.util.module_from_spec(spec)
    spec.loader.exec_module(m)
    return m


def slug(text):
    return re.sub(r"[^a-z0-9]", "", text.lower())


def normalize_version(v):
    v = v.strip()
    # Loose manual downloads use dashes: 9-53-0, 2026-12-04-release.
    if re.fullmatch(r"\d+(-\d+)+(-release)?", v):
        parts = v.replace("-release", "").split("-")
        v = ".".join(parts) + ("-release" if v.endswith("-release") else "")
    return v


VERSION_PATTERNS = [
    re.compile(r"@([^@/]+)@"),  # pkg@ver@arch
    re.compile(r"@([^@/]+?)\.(?:xapk|apk|apkm)$"),  # pkg@ver.xapk
    re.compile(r"_([^_/]+)_APKPure"),
    # Dashed loose downloads (medisafe-9-53-0, log-1-612): the whole
    # dash-separated number token before the extension, not one segment.
    re.compile(r"-v?(\d+(?:-\d+)+(?:-release)?)\.(?:xapk|apk|apkm)$"),
    re.compile(r"-v?(\d[\d.]*?)-patches-"),  # Name-ver-patches-...
    re.compile(r"-v?(\d[\d.]*?)\.(?:xapk|apk|apkm)$"),  # pkg-ver.xapk
]


def extract_version(filename):
    for pat in VERSION_PATTERNS:
        m = pat.search(filename)
        if m and m.lastindex:
            return normalize_version(m.group(1))
    return None


def main():
    ap = argparse.ArgumentParser()
    ap.add_argument("--apply", action="store_true", help="delete (default: dry-run)")
    ap.add_argument("--root", default=os.path.join(ROOT, "build", "apks"))
    args = ap.parse_args()
    if not os.path.isdir(args.root):
        print(f"no such directory: {args.root}", file=sys.stderr)
        return 1

    checker = load_checker()
    targets = {}  # package -> set(versions)
    slug_to_pkg = {}
    for path, pkg, versions in checker.targets():
        targets[pkg] = set(versions)
        text = open(path, encoding="utf-8").read()
        m = re.search(r'name\s*=\s*"([^"]+)"', text)
        if m:
            slug_to_pkg[slug(m.group(1))] = pkg
        slug_to_pkg[slug(pkg)] = pkg

    files = []
    for dirpath, _dirs, names in os.walk(args.root):
        for name in names:
            if not name.lower().endswith((".apk", ".xapk", ".apkm")):
                continue
            full = os.path.join(dirpath, name)
            rel = os.path.relpath(full, args.root)
            files.append(
                {
                    "path": full,
                    "rel": rel,
                    "name": name,
                    "mtime": os.path.getmtime(full),
                    "size": os.path.getsize(full),
                }
            )

    def package_of(f):
        # Ancestor dirs first (per-package subdirs), then filename prefixes.
        parts = f["rel"].split(os.sep)[:-1]
        for part in parts:
            if part in targets or "." in part:
                return part
            if slug(part) in slug_to_pkg:
                return slug_to_pkg[slug(part)]
        for pkg in list(targets) + [p for p in slug_to_pkg.values()]:
            if f["name"].startswith(pkg):
                return pkg
        stem = slug(f["name"])
        for s, pkg in slug_to_pkg.items():
            if stem.startswith(s):
                return pkg
        return None

    for f in files:
        f["pkg"] = package_of(f)
        f["version"] = extract_version(f["name"]) if f["pkg"] else None
        # Patched outputs carry the app display name, not the package.
        if f["pkg"] and f["version"] is None:
            f["version"] = extract_version(f["name"])
        f["patched"] = "-patches-" in f["name"]

    def vkey(f):
        return checker._vkey(f["version"]) if f["version"] else (0, ())

    # Newest source version and newest patched output per package.
    newest_source = {}
    newest_patched = {}
    for f in files:
        if not f["pkg"] or not f["version"]:
            continue
        book = newest_patched if f["patched"] else newest_source
        cur = book.get(f["pkg"])
        if cur is None or (vkey(f), f["mtime"]) > (vkey(cur), cur["mtime"]):
            book[f["pkg"]] = f

    def format_rank(f):
        n = f["name"].lower()
        return ("arm64" in n, n.endswith((".xapk", ".apkm")), f["mtime"])

    # One winner per (package, version) among non-patched duplicates.
    groups = {}
    for f in files:
        if f["pkg"] and f["version"] and not f["patched"]:
            groups.setdefault((f["pkg"], f["version"]), []).append(f)
    dup_losers = set()
    for group in groups.values():
        if len(group) > 1:
            winner = max(group, key=format_rank)
            for f in group:
                if f is not winner:
                    dup_losers.add(id(f))

    keep, delete = [], []
    for f in files:
        if not f["pkg"] or not f["version"]:
            keep.append((f, "unparsed (kept for safety)"))
        elif f["patched"]:
            if newest_patched.get(f["pkg"]) is f:
                keep.append((f, "newest patched output"))
            else:
                delete.append((f, "stale patched output (regenerable)"))
        elif f["version"] in targets.get(f["pkg"], set()) and id(f) not in dup_losers:
            keep.append((f, "current Constants target"))
        elif newest_source.get(f["pkg"]) is f:
            keep.append((f, "newest downloaded version"))
        elif id(f) in dup_losers:
            delete.append((f, "duplicate format of kept version"))
        else:
            delete.append((f, "older version"))

    def mb(n):
        return f"{n / 1e6:.0f} MB"

    print(f"KEEP ({len(keep)}):")
    for f, why in sorted(keep, key=lambda x: x[0]["rel"]):
        print(f"  {f['rel']} [{why}]")
    print(f"\nDELETE ({len(delete)}, {mb(sum(f['size'] for f, _ in delete))} freed):")
    for f, why in sorted(delete, key=lambda x: x[0]["rel"]):
        print(f"  {f['rel']} [{why}]")

    if not args.apply:
        print("\nDry-run only. Re-run with --apply to delete.")
        return 0

    freed = 0
    for f, _why in delete:
        freed += f["size"]
        os.remove(f["path"])
    for dirpath, dirs, names in os.walk(args.root, topdown=False):
        for d in dirs:
            p = os.path.join(dirpath, d)
            if not os.listdir(p):
                os.rmdir(p)
    print(f"\nDeleted {len(delete)} files, freed {mb(freed)}.")
    return 0


if __name__ == "__main__":
    sys.exit(main())
