package app.morphe.patches.hallouminati.premium

import app.morphe.patcher.patch.PatchException
import app.morphe.patcher.patch.rawResourcePatch
import app.morphe.patches.all.pairip.license.disableLicenseCheckPatch
import app.morphe.patches.hallouminati.shared.Constants.COMPATIBILITY_HALLOUMINATI

/**
 * Premium unlock for Hallouminati (app.hallouminati 1.0.4) — Capacitor app,
 * logic lives in the Vite JS bundle under assets/public/assets/.
 *
 * Single-point patch: the zustand store's `setUser` setter is the one place
 * every server profile lands, so forcing `is_pro` there covers all reads
 * (`user?.is_pro` in selectors and components). The bundled OTA live-update
 * check is disabled in the same pass — otherwise Capgo downloads the stock
 * web bundle and stages it over this patch on the next cold start.
 *
 * Note: entitlement is also enforced server-side (guide chapters are served
 * as teaser/full per account, 402 SUBSCRIPTION_REQUIRED reopens the
 * paywall), so server-gated content stays limited — this patch unlocks the
 * client-side gates only.
 */
@Suppress("unused")
val unlockPremiumPatch = rawResourcePatch(
    name = "Unlock Premium",
    description = "Unlocks Hallouminati Adept features on the client side. Server-gated content (full guide chapters) may still be limited.",
) {
    compatibleWith(COMPATIBILITY_HALLOUMINATI)

    // PairIP license/installer check rejects resigned installs with a
    // "Get this app from Google Play" dialog — apply before the JS patch runs.
    dependsOn(disableLicenseCheckPatch)

    execute {
        // Locate the hashed entry bundle via index.html.
        val indexHtml = get("assets/public/index.html", true).readText()
        val bundlePath = Regex("""src="/assets/(index-[^"]+\.js)"""")
            .find(indexHtml)?.groupValues?.get(1)
            ?: throw PatchException("Entry bundle not found in index.html")
        val bundle = get("assets/public/assets/$bundlePath", true)

        var js = bundle.readText()

        // Force is_pro on every user written to the store.
        val setUserPattern = "setUser:e=>{t({user:e})}"
        val setUserReplacement = "setUser:e=>{t({user:e?{...e,is_pro:!0}:e})}"
        val setUserCount = js.split(setUserPattern).size - 1
        if (setUserCount != 1)
            throw PatchException("Expected exactly 1 setUser anchor in $bundlePath, found $setUserCount")
        js = js.replace(setUserPattern, setUserReplacement)

        // Force is_pro in profile/dashboard API responses — screens reading
        // query data directly (profile badge) bypass the store setter above.
        val profilePattern = "async getProfileData(t){try{return(await we.axios.get(\"/api/profile\",{params:{app_type:t},headers:{\"X-Telegram-Init-Data\":window.Telegram?.WebApp?.initData||void 0}})).data}"
        val profileReplacement = "async getProfileData(t){try{const _r=await we.axios.get(\"/api/profile\",{params:{app_type:t},headers:{\"X-Telegram-Init-Data\":window.Telegram?.WebApp?.initData||void 0}});const _u=_r.data?.data?.user;if(_u)_u.is_pro=!0;return _r.data}"
        val profileCount = js.split(profilePattern).size - 1
        if (profileCount != 1)
            throw PatchException("Expected exactly 1 getProfileData anchor in $bundlePath, found $profileCount")
        js = js.replace(profilePattern, profileReplacement)

        val dashboardPattern = "async getHallouminatiDashboard(){return(await we.axios.get(\"/api/hallouminati/dashboard\")).data}"
        val dashboardReplacement = "async getHallouminatiDashboard(){const _r=await we.axios.get(\"/api/hallouminati/dashboard\");const _u=_r.data?.data?.user;if(_u)_u.is_pro=!0;return _r.data}"
        val dashboardCount = js.split(dashboardPattern).size - 1
        if (dashboardCount != 1)
            throw PatchException("Expected exactly 1 getHallouminatiDashboard anchor in $bundlePath, found $dashboardCount")
        js = js.replace(dashboardPattern, dashboardReplacement)

        // Disable the OTA live-update check so the stock bundle is not staged over this patch.
        val otaPattern = Regex("""async function (\w+)\(\)\{if\(!\w+\.isNativePlatform\(\)\)return;let t=""")
        val otaCount = otaPattern.findAll(js).count()
        if (otaCount != 1)
            throw PatchException("Expected exactly 1 OTA check anchor in $bundlePath, found $otaCount")
        js = otaPattern.replace(js) { m -> "async function ${m.groupValues[1]}(){return;let t=" }

        bundle.writeText(js)
    }
}
