package com.metroplay.app.update

import android.content.Context
import android.content.Intent
import android.net.Uri
import android.os.Build
import android.provider.Settings
import androidx.core.content.FileProvider
import com.metroplay.app.BuildConfig
import org.json.JSONArray
import java.io.File
import java.net.HttpURLConnection
import java.net.URL
import java.security.MessageDigest

data class MetroPlayRelease(
    val versionName: String,
    val versionCode: Long,
    val apkUrl: String,
    val checksumUrl: String,
)

object UpdateService {
    private const val RELEASE_API =
        "https://api.github.com/repos/omisonic3-web/MetroPlay/releases?per_page=30"

    fun check(): MetroPlayRelease? {
        val connection = (URL(RELEASE_API).openConnection() as HttpURLConnection).apply {
            connectTimeout = 12_000
            readTimeout = 12_000
            setRequestProperty("Accept", "application/vnd.github+json")
            setRequestProperty("User-Agent", "MetroPlay-Android")
        }
        try {
            val releases = JSONArray(connection.inputStream.bufferedReader().use { it.readText() })
            val release = (0 until releases.length())
                .map { releases.getJSONObject(it) }
                .firstOrNull {
                    it.optString("tag_name").startsWith("metroplay-v") &&
                        !it.optBoolean("draft") && !it.optBoolean("prerelease")
                } ?: return null
            val version = release.optString("tag_name").removePrefix("metroplay-v")
            val versionCode = Regex("""(?m)^MetroPlay-Version-Code:\s*(\d+)\s*$""")
                .find(release.optString("body"))?.groupValues?.get(1)?.toLongOrNull()
                ?: return null
            val installedVersionCode = BuildConfig.VERSION_CODE.toLong()
            if (version.isBlank() || versionCode <= installedVersionCode) return null
            val assets = release.getJSONArray("assets")
            val suffix = if (BuildConfig.DEVICE_MODE == "tv") "tv" else "phone"
            val apkName = "MetroPlay-$suffix.apk"
            var apkUrl: String? = null
            var checksumUrl: String? = null
            for (index in 0 until assets.length()) {
                val asset = assets.getJSONObject(index)
                when (asset.optString("name")) {
                    apkName -> apkUrl = asset.optString("browser_download_url")
                    "$apkName.sha256" -> checksumUrl = asset.optString("browser_download_url")
                }
            }
            if (apkUrl.isNullOrBlank() || checksumUrl.isNullOrBlank()) return null
            return MetroPlayRelease(version, versionCode, apkUrl, checksumUrl)
        } finally {
            connection.disconnect()
        }
    }

    fun downloadAndVerify(context: Context, release: MetroPlayRelease): File {
        val directory = File(context.cacheDir, "updates").apply { mkdirs() }
        val suffix = if (BuildConfig.DEVICE_MODE == "tv") "tv" else "phone"
        val apk = File(directory, "MetroPlay-$suffix-${release.versionName}.apk")
        download(release.apkUrl, apk)
        val checksum = File(directory, "MetroPlay-$suffix.sha256")
        download(release.checksumUrl, checksum)
        val expected = checksum.readText().trim().substringBefore(' ').lowercase()
        val actual = MessageDigest.getInstance("SHA-256").digest(apk.readBytes())
            .joinToString("") { "%02x".format(it) }
        check(expected == actual) { "Verificarea SHA-256 a eșuat. APK-ul nu va fi instalat." }
        checksum.delete()
        return apk
    }

    fun install(context: Context, apk: File): String {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O &&
            !context.packageManager.canRequestPackageInstalls()
        ) {
            val settings = Intent(
                Settings.ACTION_MANAGE_UNKNOWN_APP_SOURCES,
                Uri.parse("package:${context.packageName}"),
            )
            context.startActivity(settings)
            return "Permite instalarea aplicațiilor pentru MetroPlay, apoi apasă din nou Instalează."
        }
        val uri = FileProvider.getUriForFile(
            context,
            "${context.packageName}.fileprovider",
            apk,
        )
        val intent = Intent(Intent.ACTION_VIEW).apply {
            setDataAndType(uri, "application/vnd.android.package-archive")
            addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION or Intent.FLAG_ACTIVITY_NEW_TASK)
        }
        context.startActivity(intent)
        return "Deschide instalatorul Android și confirmă actualizarea."
    }

    private fun download(url: String, destination: File) {
        val connection = (URL(url).openConnection() as HttpURLConnection).apply {
            connectTimeout = 15_000
            readTimeout = 30_000
            setRequestProperty("User-Agent", "MetroPlay-Android")
        }
        try {
            connection.inputStream.use { input ->
                destination.outputStream().use { output -> input.copyTo(output) }
            }
        } finally {
            connection.disconnect()
        }
    }

    private fun compareVersions(left: String, right: String): Int {
        val a = left.split('.').map { it.toIntOrNull() ?: 0 }
        val b = right.split('.').map { it.toIntOrNull() ?: 0 }
        for (index in 0 until maxOf(a.size, b.size)) {
            val difference = (a.getOrElse(index) { 0 }).compareTo(b.getOrElse(index) { 0 })
            if (difference != 0) return difference
        }
        return 0
    }
}
