package tv.porkmas.core.update

/** Human-readable results for PackageInstaller broadcasts (unit-tested without Android). */
object InstallMessages {
    fun installResult(status: Int, statusFailureConflict: Int, detail: String, appName: String = "Porkmas"): String {
        val mismatch = detail.contains("signature", ignoreCase = true) ||
            detail.contains("conflict", ignoreCase = true) ||
            status == statusFailureConflict
        return when {
            status == 0 -> "$appName updated. Oink yeah!"
            mismatch -> "The signatures do not match. Uninstall $appName once, then install this build."
            status == 4 -> "The television does not have room for the update."
            status == 3 -> "The update was cancelled."
            status == 2 -> "The television blocked the install. Allow Porkmas to install unknown apps, then try again."
            status == 7 -> "This television cannot install that build."
            detail.isNotBlank() -> detail
            else -> "The update did not install."
        }
    }
}