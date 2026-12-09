package com.abhim5yu.fontbox.data.repository

import android.content.Context
import androidx.core.content.FileProvider
import com.abhim5yu.fontbox.BuildConfig
import dagger.hilt.android.qualifiers.ApplicationContext
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import org.json.JSONObject
import java.io.File
import java.net.HttpURLConnection
import java.net.URL
import javax.inject.Inject
import javax.inject.Singleton

data class ReleaseInfo(val tagName: String, val assetName: String, val assetUrl: String, val assetSize: Long)

sealed class UpdateCheckResult {
    data class Available(val release: ReleaseInfo) : UpdateCheckResult()
    object UpToDate : UpdateCheckResult()
    data class Error(val message: String) : UpdateCheckResult()
}

/**
 * Checks, downloads and verifies app updates from this repo's GitHub Releases
 * (public repo, unauthenticated REST API, no token involved). Never installs
 * silently: the UI always asks the user to confirm before firing the install intent.
 */
@Singleton
class UpdateRepository @Inject constructor(
    @ApplicationContext private val context: Context
) {
    val installedTag: String = BuildConfig.RELEASE_TAG

    suspend fun checkForUpdate(): UpdateCheckResult = withContext(Dispatchers.IO) {
        runCatching {
            val url = URL("https://api.github.com/repos/${BuildConfig.GITHUB_REPO}/releases/latest")
            val connection = (url.openConnection() as HttpURLConnection).apply {
                requestMethod = "GET"
                setRequestProperty("Accept", "application/vnd.github+json")
                connectTimeout = 15_000
                readTimeout = 15_000
            }
            val code = connection.responseCode
            if (code !in 200..299) return@runCatching UpdateCheckResult.Error("GitHub returned HTTP $code") as UpdateCheckResult

            val body = connection.inputStream.bufferedReader().use { it.readText() }
            val json = JSONObject(body)
            val tagName = json.getString("tag_name")
            val assets = json.getJSONArray("assets")

            var chosenName: String? = null
            var chosenUrl: String? = null
            var chosenSize = 0L
            for (i in 0 until assets.length()) {
                val asset = assets.getJSONObject(i)
                val name = asset.getString("name")
                if (!name.endsWith(".apk")) continue
                val isDebug = name.contains("debug", ignoreCase = true)
                val currentIsDebug = chosenName?.contains("debug", ignoreCase = true) ?: true
                val isBetterPick = chosenName == null || (currentIsDebug && !isDebug)
                if (isBetterPick) {
                    chosenName = name
                    chosenUrl = asset.getString("browser_download_url")
                    chosenSize = asset.getLong("size")
                }
            }

            when {
                chosenName == null || chosenUrl == null -> UpdateCheckResult.Error("Release $tagName has no APK asset")
                tagName == installedTag -> UpdateCheckResult.UpToDate
                else -> UpdateCheckResult.Available(ReleaseInfo(tagName, chosenName, chosenUrl, chosenSize))
            }
        }.getOrElse { UpdateCheckResult.Error(it.message ?: "Could not reach GitHub") }
    }

    /** Downloads the APK to a cache file, reporting 0f..1f progress, then returns the file. */
    suspend fun download(release: ReleaseInfo, onProgress: (Float) -> Unit): Result<File> = withContext(Dispatchers.IO) {
        runCatching {
            val dir = File(context.cacheDir, "updates").apply { mkdirs() }
            val dest = File(dir, release.assetName)
            val connection = (URL(release.assetUrl).openConnection() as HttpURLConnection).apply {
                instanceFollowRedirects = true
                connectTimeout = 15_000
                readTimeout = 30_000
            }
            val total = release.assetSize.takeIf { it > 0 } ?: connection.contentLengthLong
            connection.inputStream.use { input ->
                dest.outputStream().use { output ->
                    val buffer = ByteArray(8 * 1024)
                    var downloaded = 0L
                    while (true) {
                        val read = input.read(buffer)
                        if (read == -1) break
                        output.write(buffer, 0, read)
                        downloaded += read
                        if (total > 0) onProgress((downloaded.toFloat() / total).coerceIn(0f, 1f))
                    }
                }
            }
            if (total > 0 && dest.length() != total) error("Download incomplete: got ${dest.length()} of $total bytes")
            dest
        }
    }

    /** Verifies the downloaded file is actually an APK for this app before offering to install it. */
    fun verifyPackage(file: File): Result<Unit> = runCatching {
        @Suppress("DEPRECATION")
        val info = context.packageManager.getPackageArchiveInfo(file.absolutePath, 0)
            ?: error("Could not read the downloaded file as an APK")
        if (info.packageName != BuildConfig.APPLICATION_ID) {
            error("Downloaded package (${info.packageName}) does not match this app (${BuildConfig.APPLICATION_ID})")
        }
    }

    fun contentUriFor(file: File) =
        FileProvider.getUriForFile(context, "${BuildConfig.APPLICATION_ID}.fileprovider", file)

    fun canRequestInstallPackages(): Boolean = context.packageManager.canRequestPackageInstalls()
}
