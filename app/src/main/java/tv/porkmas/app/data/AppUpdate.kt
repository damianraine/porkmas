package tv.porkmas.app.data

import android.app.PendingIntent
import android.content.Context
import android.content.Intent
import android.content.pm.PackageInfo
import android.content.pm.PackageInstaller
import android.content.pm.PackageManager
import android.net.Uri
import android.os.Build
import android.provider.Settings
import androidx.core.content.FileProvider
import java.io.File
import java.security.MessageDigest
import java.util.concurrent.TimeUnit
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import okhttp3.OkHttpClient
import okhttp3.Request
import tv.porkmas.app.BuildConfig
import tv.porkmas.app.UpdateInstallReceiver
import tv.porkmas.core.update.ReleaseVersion

class AppUpdate(private val context: Context, private val http: OkHttpClient) {
    private val apkUrl = "https://github.com/damianraine/porkmas/releases/download/continuous/porkmas.apk"
    private val notesUrl = "https://api.github.com/repos/damianraine/porkmas/releases/tags/continuous"

    fun installedLabel(): String = "Porkmas ${BuildConfig.VERSION_NAME} (${BuildConfig.VERSION_CODE})"

    suspend fun remoteVersion(): ReleaseVersion.Parsed? = withContext(Dispatchers.IO) { fetchRemoteNotes() }

    suspend fun isUpdateAvailable(): Boolean {
        val remote = remoteVersion()
        return ReleaseVersion.shouldDownload(BuildConfig.VERSION_CODE, remote)
    }

    suspend fun installLatest(onStatus: (String) -> Unit) {
        val report: suspend (String) -> Unit = { text ->
            withContext(Dispatchers.Main) { onStatus(text) }
        }
        withContext(Dispatchers.IO) {
            val remote = fetchRemoteNotes()
            if (!ReleaseVersion.shouldDownload(BuildConfig.VERSION_CODE, remote)) {
                report(
                    when {
                        remote == null -> "You're on the latest squeal we could reach."
                        remote.code == BuildConfig.VERSION_CODE -> "Already the latest — ${remote.name}."
                        else -> "This copy is newer than the published build."
                    },
                )
                return@withContext
            }
            report(
                if (remote == null) "Fetching the latest Porkmas from the sty…"
                else "Oink! Downloading ${remote.name}…",
            )
            val file = File(context.cacheDir, "updates/porkmas.apk")
            file.parentFile?.mkdirs()
            if (!downloadApk(file, report)) return@withContext
            if (!looksLikeApk(file)) {
                file.delete()
                report("That file isn't an app. The GitHub repository must be public.")
                return@withContext
            }
            report("Opening the installer — confirm on your telly.")
            withContext(Dispatchers.Main) {
                onStatus(launchInstaller(file))
            }
        }
    }

    private suspend fun downloadApk(file: File, report: suspend (String) -> Unit): Boolean {
        val request = Request.Builder()
            .url(apkUrl)
            .header("User-Agent", "Porkmas")
            .header("Accept", "application/octet-stream")
            .build()
        val client = http.newBuilder()
            .connectTimeout(20, TimeUnit.SECONDS)
            .readTimeout(3, TimeUnit.MINUTES)
            .writeTimeout(3, TimeUnit.MINUTES)
            .callTimeout(0, TimeUnit.MILLISECONDS)
            .build()
        return try {
            client.newCall(request).execute().use { response ->
                if (response.code == 404 || response.code == 401 || response.code == 403) {
                    report("Cannot fetch the APK while the repository is private. Make it public, then try again.")
                    return false
                }
                if (!response.isSuccessful) {
                    report("Download failed — HTTP ${response.code}.")
                    return false
                }
                val body = response.body
                val total = body.contentLength()
                var copied = 0L
                var mark = 0
                file.outputStream().use { out ->
                    body.byteStream().use { input ->
                        val buffer = ByteArray(64 * 1024)
                        while (true) {
                            val read = input.read(buffer)
                            if (read < 0) break
                            out.write(buffer, 0, read)
                            copied += read
                            if (total > 0) {
                                val percent = ((copied * 100) / total).toInt()
                                if (percent >= mark + 10) {
                                    mark = percent
                                    report("Downloading… $percent%")
                                }
                            }
                        }
                    }
                }
            }
            true
        } catch (_: Exception) {
            report("Download didn't finish. Check the internet and try again.")
            false
        }
    }

    private fun fetchRemoteNotes(): ReleaseVersion.Parsed? {
        val request = Request.Builder()
            .url(notesUrl)
            .header("User-Agent", "Porkmas")
            .header("Accept", "application/vnd.github+json")
            .build()
        return try {
            http.newCall(request).execute().use { response ->
                if (!response.isSuccessful) return null
                ReleaseVersion.parseReleaseNotes(response.body.string())
            }
        } catch (_: Exception) {
            null
        }
    }

    private fun looksLikeApk(file: File): Boolean {
        if (file.length() < 100_000) return false
        val header = ByteArray(2)
        return try {
            file.inputStream().use { input ->
                input.read(header) == 2 && header[0] == 0x50.toByte() && header[1] == 0x4B.toByte()
            }
        } catch (_: Exception) {
            false
        }
    }

    private fun launchInstaller(file: File): String {
        if (sameCertificate(file) == false) {
            openUninstall()
            return "This Porkmas was signed with a different key. Uninstall once; the next update installs over the top."
        }
        if (!television()) return openPackageView(file)
        return try {
            commit(file)
            "Confirm the install on this device. If it says App not installed, uninstall Porkmas once and try again."
        } catch (_: SecurityException) {
            openUnknownSources()
            "Allow Porkmas to install unknown apps (Settings), then press Update again."
        } catch (_: Exception) {
            openPackageView(file)
        }
    }

    private fun television(): Boolean {
        val manager = context.packageManager
        return manager.hasSystemFeature("android.software.leanback") ||
            manager.hasSystemFeature("amazon.hardware.fire_tv")
    }

    private fun sameCertificate(file: File): Boolean? {
        val manager = context.packageManager
        val flags = if (Build.VERSION.SDK_INT >= 28) PackageManager.GET_SIGNING_CERTIFICATES else {
            @Suppress("DEPRECATION")
            PackageManager.GET_SIGNATURES
        }
        val installed = runCatching {
            if (Build.VERSION.SDK_INT >= 33) {
                manager.getPackageInfo(context.packageName, PackageManager.PackageInfoFlags.of(flags.toLong()))
            } else {
                @Suppress("DEPRECATION")
                manager.getPackageInfo(context.packageName, flags)
            }
        }.getOrNull()
        val incoming = if (Build.VERSION.SDK_INT >= 33) {
            manager.getPackageArchiveInfo(file.absolutePath, PackageManager.PackageInfoFlags.of(flags.toLong()))
        } else {
            @Suppress("DEPRECATION")
            manager.getPackageArchiveInfo(file.absolutePath, flags)
        }
        val mine = certificateDigests(installed)
        val theirs = certificateDigests(incoming)
        if (mine.isEmpty() || theirs.isEmpty()) return null
        return mine.intersect(theirs).isNotEmpty()
    }

    private fun certificateDigests(info: PackageInfo?): Set<String> {
        if (info == null) return emptySet()
        val signatures = if (Build.VERSION.SDK_INT >= 28) {
            val signing = info.signingInfo ?: return emptySet()
            if (signing.hasMultipleSigners()) signing.apkContentsSigners else signing.signingCertificateHistory
        } else {
            @Suppress("DEPRECATION")
            info.signatures
        }
        return signatures.orEmpty().map { sha256(it.toByteArray()) }.toSet()
    }

    private fun sha256(bytes: ByteArray): String =
        MessageDigest.getInstance("SHA-256").digest(bytes).joinToString("") { "%02x".format(it) }

    private fun openUninstall() {
        val uninstall = Intent(Intent.ACTION_DELETE, Uri.parse("package:${context.packageName}"))
        uninstall.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
        runCatching { context.startActivity(uninstall) }
    }

    private fun commit(file: File) {
        val installer = context.packageManager.packageInstaller
        val params = PackageInstaller.SessionParams(PackageInstaller.SessionParams.MODE_FULL_INSTALL)
        params.setSize(file.length())
        params.setAppPackageName(context.packageName)
        val sessionId = installer.createSession(params)
        val session = installer.openSession(sessionId)
        try {
            session.openWrite("porkmas.apk", 0, file.length()).use { out ->
                file.inputStream().use { input -> input.copyTo(out) }
                session.fsync(out)
            }
            val flags = PendingIntent.FLAG_UPDATE_CURRENT or
                if (Build.VERSION.SDK_INT >= 31) PendingIntent.FLAG_MUTABLE else 0
            val pending = PendingIntent.getBroadcast(
                context,
                sessionId,
                Intent(context, UpdateInstallReceiver::class.java),
                flags,
            )
            session.commit(pending.intentSender)
        } catch (error: Exception) {
            session.abandon()
            throw error
        } finally {
            session.close()
        }
    }

    private fun openUnknownSources() {
        if (Build.VERSION.SDK_INT < Build.VERSION_CODES.O) return
        val settings = Intent(Settings.ACTION_MANAGE_UNKNOWN_APP_SOURCES, Uri.parse("package:${context.packageName}"))
        settings.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
        runCatching { context.startActivity(settings) }
    }

    private fun openPackageView(file: File): String {
        val uri = FileProvider.getUriForFile(context, "tv.porkmas.app.files", file)
        listOf(
            "com.android.packageinstaller",
            "com.google.android.packageinstaller",
            "com.samsung.android.packageinstaller",
        ).forEach { installer ->
            runCatching { context.grantUriPermission(installer, uri, Intent.FLAG_GRANT_READ_URI_PERMISSION) }
        }
        val install = Intent(Intent.ACTION_VIEW).apply {
            setDataAndType(uri, "application/vnd.android.package-archive")
            addFlags(Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_GRANT_READ_URI_PERMISSION)
        }
        return try {
            context.startActivity(install)
            "Confirm the install. If signatures do not match, uninstall Porkmas once first."
        } catch (_: Exception) {
            "Could not open the installer. Allow unknown apps for Porkmas, then try again."
        }
    }
}