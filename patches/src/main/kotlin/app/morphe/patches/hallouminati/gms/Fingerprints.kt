package app.morphe.patches.hallouminati.gms

import app.morphe.patcher.Fingerprint
import com.android.tools.smali.dexlib2.AccessFlags

/**
 * Matches `GooglePlayServicesUtilLight.isGooglePlayServicesAvailable(Context, int)` —
 * bundled Play Services availability check.
 */
object GooglePlayServicesAvailableFingerprint : Fingerprint(
    definingClass = "Lcom/google/android/gms/common/GooglePlayServicesUtilLight;",
    name = "isGooglePlayServicesAvailable",
    returnType = "I",
    parameters = listOf("Landroid/content/Context;", "I"),
)

/**
 * Matches private `openHttpURLConnection(URL, String)` in
 * `FirebaseInstallationServiceClient` — sets the `X-Android-Cert` header.
 */
internal val FirebaseOpenHttpConnectionFingerprint = Fingerprint(
    definingClass = "Lcom/google/firebase/installations/remote/FirebaseInstallationServiceClient;",
    name = "openHttpURLConnection",
    returnType = "Ljava/net/HttpURLConnection;",
    parameters = listOf("Ljava/net/URL;", "Ljava/lang/String;"),
    strings = listOf("X-Android-Cert"),
)

/**
 * Matches `CredentialProviderFactory.tryCreatePostUProvider()` — returns the
 * framework Credential Manager provider on API 34+. Returning null makes the
 * factory fall back to the pre-U Play Services (GMS binder) provider, which
 * the MicroG string replacements above actually redirect.
 */
object PostUProviderFingerprint : Fingerprint(
    definingClass = "Landroidx/credentials/CredentialProviderFactory;",
    name = "tryCreatePostUProvider",
    returnType = "Landroidx/credentials/CredentialProvider;",
    parameters = listOf(),
)

/**
 * Matches private `getFingerprintHashForPackage()` in
 * `FirebaseInstallationServiceClient` — source of the cert SHA-1 header value.
 */
internal val FirebaseFingerprintHashFingerprint = Fingerprint(
    definingClass = "Lcom/google/firebase/installations/remote/FirebaseInstallationServiceClient;",
    name = "getFingerprintHashForPackage",
    returnType = "Ljava/lang/String;",
    accessFlags = listOf(AccessFlags.PRIVATE),
    parameters = listOf(),
)
