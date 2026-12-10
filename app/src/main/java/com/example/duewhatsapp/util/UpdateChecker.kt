package com.example.duewhatsapp.util

import android.content.Context
import android.content.Intent
import android.net.Uri
import android.os.Build
import android.provider.Settings
import androidx.core.content.FileProvider
import com.example.duewhatsapp.BuildConfig
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import org.json.JSONObject
import java.io.File
import java.net.HttpURLConnection
import java.net.URL

data class AppUpdateInfo(
    val latestVersion: String,
    val downloadUrl: String,
    val releaseNotes: String = "",
    val assetName: String = "DueReminders-update.apk",
)

object UpdateChecker {
    private const val LATEST_RELEASE_URL =
        "https://api.github.com/repos/likith007/duesy-smart-collections/releases/latest"

    suspend fun checkForUpdate(): AppUpdateInfo? = withContext(Dispatchers.IO) {
        val conn = (URL(LATEST_RELEASE_URL).openConnection() as HttpURLConnection).apply {
            requestMethod = "GET"
            connectTimeout = 15000
            readTimeout = 15000
            setRequestProperty("Accept", "application/vnd.github+json")
            setRequestProperty("User-Agent", "DueReminders/${BuildConfig.VERSION_NAME}")
        }
        try {
            val code = conn.responseCode
            if (code !in 200..299) return@withContext null
            val body = conn.inputStream.bufferedReader().use { it.readText() }
            val json = JSONObject(body)
            val tag = json.optString("tag_name", "").trim()
            val latest = normalizeVersion(tag)
            val current = normalizeVersion(BuildConfig.VERSION_NAME)
            if (latest.isBlank() || !isNewerVersion(latest, current)) return@withContext null

            val assets = json.optJSONArray("assets") ?: return@withContext null
            var apkUrl: String? = null
            var apkName = "DueReminders-$tag-release.apk"
            for (i in 0 until assets.length()) {
                val asset = assets.optJSONObject(i) ?: continue
                val name = asset.optString("name", "")
                val url = asset.optString("browser_download_url", "")
                if (name.endsWith(".apk", ignoreCase = true) && url.startsWith("https://")) {
                    apkUrl = url
                    apkName = name.ifBlank { apkName }
                    break
                }
            }
            val downloadUrl = apkUrl ?: return@withContext null
            AppUpdateInfo(
                latestVersion = latest,
                downloadUrl = downloadUrl,
                releaseNotes = json.optString("body", "").take(500),
                assetName = apkName,
            )
        } finally {
            conn.disconnect()
        }
    }

    suspend fun downloadApk(
        context: Context,
        info: AppUpdateInfo,
        onProgress: (Int) -> Unit = {},
    ): File = withContext(Dispatchers.IO) {
        val updatesDir = File(context.cacheDir, "updates").apply { mkdirs() }
        updatesDir.listFiles()?.forEach { runCatching { it.delete() } }
        val safeName = info.assetName.replace(Regex("[^A-Za-z0-9._-]"), "_").ifBlank { "Duesy-update.apk" }
        val target = File(updatesDir, safeName)
        val conn = (URL(info.downloadUrl).openConnection() as HttpURLConnection).apply {
            requestMethod = "GET"
            connectTimeout = 20000
            readTimeout = 60000
            setRequestProperty("User-Agent", "DueReminders/${BuildConfig.VERSION_NAME}")
            instanceFollowRedirects = true
        }
        try {
            val code = conn.responseCode
            if (code !in 200..299) error("Download failed (HTTP $code)")
            val total = conn.contentLengthLong
            conn.inputStream.use { input ->
                target.outputStream().use { out ->
                    val buffer = ByteArray(8192)
                    var read: Int
                    var downloaded = 0L
                    var lastProgress = -1
                    while (input.read(buffer).also { read = it } != -1) {
                        out.write(buffer, 0, read)
                        downloaded += read
                        if (total > 0) {
                            val p = ((downloaded * 100) / total).toInt().coerceIn(0, 100)
                            if (p != lastProgress) {
                                lastProgress = p
                                onProgress(p)
                            }
                        }
                    }
                    out.flush()
                }
            }
            if (!target.exists() || target.length() <= 0L) error("Downloaded file is empty")
            target
        } finally {
            conn.disconnect()
        }
    }

    fun canInstallPackages(context: Context): Boolean {
        return if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
            context.packageManager.canRequestPackageInstalls()
        } else true
    }

    fun openUnknownAppSourcesSettings(context: Context) {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
            val intent = Intent(
                Settings.ACTION_MANAGE_UNKNOWN_APP_SOURCES,
                Uri.parse("package:${context.packageName}")
            ).addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
            context.startActivity(intent)
        }
    }

    fun verifyDownloadedApk(context: Context, apkFile: File): String? {
        return runCatching {
            val pm = context.packageManager
            val pkg = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
                pm.getPackageArchiveInfo(apkFile.absolutePath, android.content.pm.PackageManager.PackageInfoFlags.of(android.content.pm.PackageManager.GET_SIGNING_CERTIFICATES.toLong()))
            } else {
                @Suppress("DEPRECATION")
                pm.getPackageArchiveInfo(apkFile.absolutePath, android.content.pm.PackageManager.GET_SIGNING_CERTIFICATES)
            } ?: return "Downloaded APK could not be read."
            if (pkg.packageName != context.packageName) return "Downloaded APK package does not match this app."
            val installed = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
                pm.getPackageInfo(context.packageName, android.content.pm.PackageManager.PackageInfoFlags.of(android.content.pm.PackageManager.GET_SIGNING_CERTIFICATES.toLong()))
            } else {
                @Suppress("DEPRECATION")
                pm.getPackageInfo(context.packageName, android.content.pm.PackageManager.GET_SIGNING_CERTIFICATES)
            }
            val apkCert = pkg.signingInfo?.apkContentsSigners?.firstOrNull()?.toByteArray()?.contentHashCode()
            val instCert = installed.signingInfo?.apkContentsSigners?.firstOrNull()?.toByteArray()?.contentHashCode()
            if (apkCert == null || instCert == null || apkCert != instCert) return "Downloaded APK signature does not match the installed app."
            null
        }.getOrElse { "Could not verify downloaded APK: ${it.message ?: "unknown error"}" }
    }

    fun installApk(context: Context, apkFile: File) {
        val verifyError = verifyDownloadedApk(context, apkFile)
        if (verifyError != null) error(verifyError)
        val uri = FileProvider.getUriForFile(context, "${context.packageName}.fileprovider", apkFile)
        val intent = Intent(Intent.ACTION_VIEW).apply {
            setDataAndType(uri, "application/vnd.android.package-archive")
            addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION)
            addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
        }
        context.startActivity(intent)
    }

    private fun normalizeVersion(raw: String): String = raw.trim().removePrefix("v").removePrefix("V")

    private fun isNewerVersion(latest: String, current: String): Boolean {
        val l = latest.split('.', '-', '_').mapNotNull { it.toIntOrNull() }
        val c = current.split('.', '-', '_').mapNotNull { it.toIntOrNull() }
        val max = maxOf(l.size, c.size)
        for (i in 0 until max) {
            val lv = l.getOrElse(i) { 0 }
            val cv = c.getOrElse(i) { 0 }
            if (lv != cv) return lv > cv
        }
        return false
    }
}
