package com.rafyvitto.MotoFoldcher.fold

import androidx.compose.runtime.Immutable
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import org.json.JSONObject
import java.net.HttpURLConnection
import java.net.URL
import java.util.Locale

@Immutable
data class GitHubReleaseInfo(
    val tagName: String,
    val releaseName: String,
    val body: String,
    val htmlUrl: String,
    val apkDownloadUrl: String?,
    val apkAssetName: String?,
    val apkSizeBytes: Long?,
    val publishedAt: String?,
    val isPrerelease: Boolean = false,
    val isDraft: Boolean = false,
)

sealed interface ReleaseUpdateStatus {
    data object Idle : ReleaseUpdateStatus
    data object Checking : ReleaseUpdateStatus
    data class UpdateAvailable(
        val installedVersion: String,
        val release: GitHubReleaseInfo,
    ) : ReleaseUpdateStatus

    data class UpToDate(
        val installedVersion: String,
        val release: GitHubReleaseInfo,
    ) : ReleaseUpdateStatus

    data class Error(
        val message: String,
        val releasesPageUrl: String = GitHubReleaseUpdateMath.RELEASES_PAGE_URL,
    ) : ReleaseUpdateStatus
}

/**
 * Pure-Kotlin GitHub Release parser, semantic version comparator, and browser-handoff URL
 * resolver for [rafyvitto/LauncherMaterialPlus](https://github.com/rafyvitto/LauncherMaterialPlus/releases).
 *
 * The repository was renamed from `MotoFoldCher`; GitHub redirects the old API path, so builds up to
 * v1.7.1 (which still query the old name) keep finding new releases.
 */
object GitHubReleaseUpdateMath {
    const val REPO_OWNER = "rafyvitto"
    const val REPO_NAME = "LauncherMaterialPlus"
    const val LATEST_RELEASE_API_URL =
        "https://api.github.com/repos/$REPO_OWNER/$REPO_NAME/releases/latest"
    const val RELEASES_PAGE_URL =
        "https://github.com/$REPO_OWNER/$REPO_NAME/releases/latest"

    private val NON_DIGIT_SPLIT = Regex("[^0-9]+")
    private val DATE_PREFIX_REGEX = Regex("""^\d{4}-\d{2}-\d{2}""")

    /**
     * Compares two semantic version strings (e.g. `"1.6.9"` vs `"v1.7.0"` or `"1.7.0-rc1"`).
     * Returns `< 0` if [installedVersion] is older than [remoteVersion], `0` if equal, `> 0` if newer.
     */
    fun compareVersions(installedVersion: String, remoteVersion: String): Int {
        val (instNums, instPre) = parseVersionParts(installedVersion)
        val (remNums, remPre) = parseVersionParts(remoteVersion)
        val maxLen = maxOf(instNums.size, remNums.size)
        for (i in 0 until maxLen) {
            val a = instNums.getOrElse(i) { 0 }
            val b = remNums.getOrElse(i) { 0 }
            if (a != b) return a.compareTo(b)
        }
        return when {
            instPre == null && remPre == null -> 0
            instPre == null && remPre != null -> 1   // stable > prerelease
            instPre != null && remPre == null -> -1  // prerelease < stable
            else -> instPre!!.compareTo(remPre!!, ignoreCase = true)
        }
    }

    fun isUpdateAvailable(installedVersion: String, remoteTag: String): Boolean {
        if (remoteTag.isBlank()) return false
        return compareVersions(installedVersion, remoteTag) < 0
    }

    private fun parseVersionParts(raw: String): Pair<List<Int>, String?> {
        val trimmed = raw.trim()
            .removePrefix("v")
            .removePrefix("V")
            .substringBefore('+')
            .trim()
        if (trimmed.isEmpty()) return listOf(0) to null

        val dashIdx = trimmed.indexOf('-')
        val core = if (dashIdx >= 0) trimmed.substring(0, dashIdx) else trimmed
        val pre = if (dashIdx >= 0) trimmed.substring(dashIdx + 1).trim().ifEmpty { null } else null

        val nums = core.split('.')
            .mapNotNull { seg ->
                val clean = seg.trim().split(NON_DIGIT_SPLIT).firstOrNull { it.isNotEmpty() }
                clean?.toIntOrNull()
            }
            .ifEmpty { listOf(0) }
        return nums to pre
    }

    /**
     * Parses a GitHub Releases API JSON payload (`/releases/latest`) into [GitHubReleaseInfo].
     * Prefers an attached `.apk` asset named `LauncherMaterialPlus` (or the old `MotoFoldcher`),
     * falling back to the first `.apk`.
     */
    fun parseReleaseJson(jsonText: String): GitHubReleaseInfo? = runCatching {
        val root = JSONObject(jsonText)
        val tagName = root.optString("tag_name").trim()
        if (tagName.isEmpty()) return@runCatching null

        val releaseName = root.optString("name").trim().ifEmpty { tagName }
        val body = root.optString("body").trim()
        val htmlUrl = sanitizeHttpsUrl(root.optString("html_url")) ?: RELEASES_PAGE_URL
        val publishedAt = root.optString("published_at").trim().ifEmpty { null }
        val isPrerelease = root.optBoolean("prerelease", false)
        val isDraft = root.optBoolean("draft", false)

        var chosenApkUrl: String? = null
        var chosenApkName: String? = null
        var chosenApkSize: Long? = null

        val assets = root.optJSONArray("assets")
        if (assets != null) {
            for (i in 0 until assets.length()) {
                val asset = assets.optJSONObject(i) ?: continue
                val assetName = asset.optString("name").trim()
                if (!assetName.endsWith(".apk", ignoreCase = true)) continue
                val downloadUrl = sanitizeHttpsUrl(asset.optString("browser_download_url")) ?: continue
                val size = asset.optLong("size", -1L).takeIf { it > 0L }

                val isPreferred = (assetName.contains("LauncherMaterialPlus", ignoreCase = true) || assetName.contains("MotoFoldcher", ignoreCase = true))
                if (chosenApkUrl == null || isPreferred) {
                    chosenApkUrl = downloadUrl
                    chosenApkName = assetName
                    chosenApkSize = size
                    if (isPreferred) break
                }
            }
        }

        GitHubReleaseInfo(
            tagName = tagName,
            releaseName = releaseName,
            body = body,
            htmlUrl = htmlUrl,
            apkDownloadUrl = chosenApkUrl,
            apkAssetName = chosenApkName,
            apkSizeBytes = chosenApkSize,
            publishedAt = publishedAt,
            isPrerelease = isPrerelease,
            isDraft = isDraft,
        )
    }.getOrNull()

    /**
     * Resolves the URL handed off to the device browser when the user taps Download:
     * prefers the direct `.apk` asset download URL if HTTPS, otherwise falls back to the
     * GitHub Release HTML page.
     */
    fun resolveDownloadUrl(release: GitHubReleaseInfo): String =
        sanitizeHttpsUrl(release.apkDownloadUrl)
            ?: sanitizeHttpsUrl(release.htmlUrl)
            ?: RELEASES_PAGE_URL

    fun formatAssetSize(bytes: Long?): String? {
        if (bytes == null || bytes <= 0L) return null
        val kb = 1024.0
        val mb = kb * 1024.0
        return if (bytes >= mb) {
            String.format(Locale.US, "%.1f MB", bytes / mb)
        } else {
            String.format(Locale.US, "%.0f KB", (bytes / kb).coerceAtLeast(1.0))
        }
    }

    fun formatPublishedDate(publishedAt: String?): String? {
        val raw = publishedAt?.trim().orEmpty()
        return DATE_PREFIX_REGEX.find(raw)?.value
    }

    fun sanitizeHttpsUrl(url: String?): String? {
        val trimmed = url?.trim().orEmpty()
        return trimmed.takeIf { it.startsWith("https://", ignoreCase = true) }
    }
}

/**
 * Checks [rafyvitto/LauncherMaterialPlus](https://github.com/rafyvitto/LauncherMaterialPlus/releases) for newer
 * APK releases and caches successful checks in memory for the current launcher session so
 * reopening **Settings → About** stays instant without redundant GitHub API calls.
 */
object GitHubUpdateChecker {
    @Volatile
    private var sessionCache: Pair<String, ReleaseUpdateStatus>? = null

    fun peekCached(installedVersion: String): ReleaseUpdateStatus? {
        val cached = sessionCache ?: return null
        return if (cached.first == installedVersion) cached.second else null
    }

    suspend fun checkForUpdates(
        installedVersion: String,
        forceRefresh: Boolean = false,
    ): ReleaseUpdateStatus {
        if (!forceRefresh) {
            peekCached(installedVersion)?.let { return it }
        }

        val result = withContext(Dispatchers.IO) {
            runCatching {
                val conn = (URL(GitHubReleaseUpdateMath.LATEST_RELEASE_API_URL).openConnection() as HttpURLConnection).apply {
                    instanceFollowRedirects = true
                    connectTimeout = 8000
                    readTimeout = 8000
                    requestMethod = "GET"
                    setRequestProperty("Accept", "application/vnd.github+json")
                    setRequestProperty("X-GitHub-Api-Version", "2022-11-28")
                    setRequestProperty("User-Agent", "LauncherMaterialPlus/$installedVersion")
                }
                try {
                    when (val code = conn.responseCode) {
                        in 200..299 -> {
                            val body = conn.inputStream.bufferedReader().use { it.readText() }
                            val release = GitHubReleaseUpdateMath.parseReleaseJson(body)
                            when {
                                release == null || release.isDraft -> ReleaseUpdateStatus.Error(
                                    message = "Couldn't read release info from GitHub.",
                                )
                                GitHubReleaseUpdateMath.isUpdateAvailable(installedVersion, release.tagName) ->
                                    ReleaseUpdateStatus.UpdateAvailable(
                                        installedVersion = installedVersion,
                                        release = release,
                                    )
                                else ->
                                    ReleaseUpdateStatus.UpToDate(
                                        installedVersion = installedVersion,
                                        release = release,
                                    )
                            }
                        }
                        404 -> ReleaseUpdateStatus.Error(
                            message = "No GitHub releases have been published yet.",
                        )
                        403, 429 -> ReleaseUpdateStatus.Error(
                            message = "GitHub rate limit reached. Try again later or view Releases in your browser.",
                        )
                        else -> ReleaseUpdateStatus.Error(
                            message = "GitHub returned HTTP $code. Try opening Releases in your browser.",
                        )
                    }
                } finally {
                    conn.disconnect()
                }
            }.getOrElse {
                ReleaseUpdateStatus.Error(
                    message = "Unable to check GitHub right now. Verify your internet connection and try again.",
                )
            }
        }

        if (result is ReleaseUpdateStatus.UpdateAvailable || result is ReleaseUpdateStatus.UpToDate) {
            sessionCache = installedVersion to result
        }
        return result
    }
}
