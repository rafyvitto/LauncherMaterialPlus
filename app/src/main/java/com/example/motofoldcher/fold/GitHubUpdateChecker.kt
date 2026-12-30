package com.rafyvitto.MotoFoldcher.fold

import android.content.Context
import androidx.compose.runtime.Immutable
import com.rafyvitto.MotoFoldcher.BuildConfig
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.Job
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import org.json.JSONObject
import java.io.File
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

sealed interface InstallLaunchResult {
    data object Started : InstallLaunchResult
    data object NeedsPermission : InstallLaunchResult
    data class Error(val message: String) : InstallLaunchResult
}

@Immutable
sealed interface InAppInstallStage {
    data object Idle : InAppInstallStage
    data class Downloading(
        val releaseTag: String,
        val downloadedBytes: Long,
        val totalBytes: Long,
    ) : InAppInstallStage

    data class NeedsInstallPermission(
        val release: GitHubReleaseInfo,
        val apkFilePath: String,
    ) : InAppInstallStage

    data class Installing(
        val releaseTag: String,
    ) : InAppInstallStage

    data class Failed(
        val releaseTag: String,
        val message: String,
    ) : InAppInstallStage
}

@Immutable
data class GitHubUpdateUiState(
    val status: ReleaseUpdateStatus = ReleaseUpdateStatus.Idle,
    val installStage: InAppInstallStage = InAppInstallStage.Idle,
    val dialogRelease: GitHubReleaseInfo? = null,
)

/**
 * Pure-Kotlin GitHub Release parser, semantic version comparator, auto-check throttle math,
 * and download/file-name sanitizer for
 * [rafyvitto/LauncherMaterialPlus](https://github.com/rafyvitto/LauncherMaterialPlus/releases).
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
    const val AUTO_CHECK_INTERVAL_MS = 12L * 60L * 60L * 1000L

    private val NON_DIGIT_SPLIT = Regex("[^0-9]+")
    private val DATE_PREFIX_REGEX = Regex("""^\d{4}-\d{2}-\d{2}""")
    private val UNSAFE_FILE_CHARS = Regex("[^A-Za-z0-9._-]+")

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

    fun normalizeTag(tag: String?): String =
        tag?.trim()?.removePrefix("v")?.removePrefix("V")?.trim()?.lowercase(Locale.US).orEmpty()

    fun shouldAutoCheck(
        lastCheckedAtMs: Long,
        nowMs: Long,
        intervalMs: Long = AUTO_CHECK_INTERVAL_MS,
    ): Boolean {
        if (lastCheckedAtMs <= 0L) return true
        if (nowMs < lastCheckedAtMs) return true
        return (nowMs - lastCheckedAtMs) >= intervalMs
    }

    fun shouldShowUpdateDialog(
        availableTag: String,
        skippedTag: String?,
        sessionDismissedTag: String?,
    ): Boolean {
        val normalized = normalizeTag(availableTag)
        if (normalized.isEmpty()) return false
        if (normalized == normalizeTag(skippedTag)) return false
        if (normalized == normalizeTag(sessionDismissedTag)) return false
        return true
    }

    fun sanitizeApkFileName(assetName: String?, tagName: String): String {
        val leaf = assetName
            ?.substringAfterLast('/')
            ?.substringAfterLast('\\')
            ?.trim()
            ?.takeIf { it.isNotEmpty() }
            ?: "LauncherMaterialPlus-${tagName.trim().ifEmpty { "update" }}.apk"
        val cleaned = leaf
            .replace("..", "_")
            .replace(UNSAFE_FILE_CHARS, "_")
            .trim('_')
            .ifEmpty { "LauncherMaterialPlus-update.apk" }
        return if (cleaned.endsWith(".apk", ignoreCase = true)) cleaned else "$cleaned.apk"
    }

    fun downloadFraction(downloadedBytes: Long, totalBytes: Long): Float? {
        if (totalBytes <= 0L) return null
        return (downloadedBytes.toFloat() / totalBytes.toFloat()).coerceIn(0f, 1f)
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

/**
 * Process-wide coordinator for the GitHub-flavor proactive update check, Home/Settings dialog,
 * and in-app APK download/install lifecycle.
 *
 * Completely inactive in the `play` flavor (`BuildConfig.ENABLE_GITHUB_UPDATER == false`).
 */
object GitHubUpdateManager {
    private const val PREFS_NAME = "github_updater_prefs"
    private const val KEY_LAST_AUTO_CHECK_MS = "last_auto_check_ms"
    private const val KEY_SKIPPED_TAG = "skipped_tag"

    private val scope = CoroutineScope(SupervisorJob() + Dispatchers.Main.immediate)
    private val _state = MutableStateFlow(GitHubUpdateUiState())
    val state: StateFlow<GitHubUpdateUiState> = _state.asStateFlow()

    @Volatile
    private var sessionDismissedTag: String? = null
    private var checkJob: Job? = null
    private var downloadJob: Job? = null

    private fun prefs(context: Context) =
        context.applicationContext.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)

    /**
     * Runs at most once per [GitHubReleaseUpdateMath.AUTO_CHECK_INTERVAL_MS] (12 h) and pops the
     * Home/Settings update dialog if a newer release is available and has not been skipped or
     * dismissed in this session.
     */
    fun maybeAutoCheck(context: Context, installedVersion: String) {
        if (!BuildConfig.ENABLE_GITHUB_UPDATER || !InAppApkInstaller.isSupported) return

        val appContext = context.applicationContext
        val p = prefs(appContext)
        val skippedTag = p.getString(KEY_SKIPPED_TAG, null)

        // Reuse session cache immediately without hitting the network again.
        GitHubUpdateChecker.peekCached(installedVersion)?.let { cached ->
            _state.update { cur ->
                val showDialog = cached is ReleaseUpdateStatus.UpdateAvailable &&
                    GitHubReleaseUpdateMath.shouldShowUpdateDialog(
                        availableTag = cached.release.tagName,
                        skippedTag = skippedTag,
                        sessionDismissedTag = sessionDismissedTag,
                    )
                cur.copy(
                    status = cached,
                    dialogRelease = if (showDialog) cached.release else cur.dialogRelease,
                )
            }
            return
        }

        val now = System.currentTimeMillis()
        val lastCheck = p.getLong(KEY_LAST_AUTO_CHECK_MS, 0L)
        if (!GitHubReleaseUpdateMath.shouldAutoCheck(lastCheck, now)) return
        if (checkJob?.isActive == true) return

        p.edit().putLong(KEY_LAST_AUTO_CHECK_MS, now).apply()
        checkJob = scope.launch {
            val result = GitHubUpdateChecker.checkForUpdates(
                installedVersion = installedVersion,
                forceRefresh = false,
            )
            _state.update { cur ->
                val showDialog = result is ReleaseUpdateStatus.UpdateAvailable &&
                    GitHubReleaseUpdateMath.shouldShowUpdateDialog(
                        availableTag = result.release.tagName,
                        skippedTag = p.getString(KEY_SKIPPED_TAG, null),
                        sessionDismissedTag = sessionDismissedTag,
                    )
                cur.copy(
                    status = result,
                    dialogRelease = if (showDialog) result.release else cur.dialogRelease,
                )
            }
        }
    }

    /**
     * Explicit check triggered from **Settings → About**. Always updates [state] and clears any
     * prior skipped-version suppression when [forceRefresh] is true.
     */
    fun checkNow(
        context: Context,
        installedVersion: String,
        forceRefresh: Boolean = true,
    ) {
        if (!BuildConfig.ENABLE_GITHUB_UPDATER) return
        if (checkJob?.isActive == true && !forceRefresh) return

        val appContext = context.applicationContext
        if (forceRefresh) {
            prefs(appContext).edit()
                .putLong(KEY_LAST_AUTO_CHECK_MS, System.currentTimeMillis())
                .remove(KEY_SKIPPED_TAG)
                .apply()
            sessionDismissedTag = null
        }

        checkJob?.cancel()
        _state.update { it.copy(status = ReleaseUpdateStatus.Checking) }
        checkJob = scope.launch {
            val result = GitHubUpdateChecker.checkForUpdates(
                installedVersion = installedVersion,
                forceRefresh = forceRefresh,
            )
            _state.update { it.copy(status = result) }
        }
    }

    /**
     * Downloads the release APK in-app with live progress and hands it straight to Android's
     * package installer (or requests "Install unknown apps" permission first if needed).
     */
    fun startUpdate(context: Context, release: GitHubReleaseInfo) {
        if (!BuildConfig.ENABLE_GITHUB_UPDATER || !InAppApkInstaller.isSupported) return

        val appContext = context.applicationContext
        downloadJob?.cancel()
        _state.update {
            it.copy(
                installStage = InAppInstallStage.Downloading(
                    releaseTag = release.tagName,
                    downloadedBytes = 0L,
                    totalBytes = release.apkSizeBytes ?: -1L,
                ),
            )
        }

        downloadJob = scope.launch {
            try {
                val downloadResult = InAppApkInstaller.downloadApk(
                    context = appContext,
                    release = release,
                    onProgress = { downloaded, total ->
                        _state.update { cur ->
                            if (cur.installStage is InAppInstallStage.Downloading) {
                                cur.copy(
                                    installStage = InAppInstallStage.Downloading(
                                        releaseTag = release.tagName,
                                        downloadedBytes = downloaded,
                                        totalBytes = total,
                                    ),
                                )
                            } else {
                                cur
                            }
                        }
                    },
                )

                val apkFile = downloadResult.getOrElse { err ->
                    _state.update {
                        it.copy(
                            installStage = InAppInstallStage.Failed(
                                releaseTag = release.tagName,
                                message = err.message?.takeIf { m -> m.isNotBlank() }
                                    ?: "Couldn't download the update APK.",
                            ),
                        )
                    }
                    return@launch
                }

                launchInstallForFile(appContext, release, apkFile)
            } catch (_: CancellationException) {
                _state.update { it.copy(installStage = InAppInstallStage.Idle) }
            }
        }
    }

    /**
     * Automatically resumes installation when the user returns from Android's
     * "Install unknown apps" settings screen after granting permission.
     */
    fun retryInstallAfterPermission(context: Context) {
        if (!BuildConfig.ENABLE_GITHUB_UPDATER || !InAppApkInstaller.isSupported) return
        val stage = _state.value.installStage as? InAppInstallStage.NeedsInstallPermission ?: return
        val appContext = context.applicationContext
        if (!InAppApkInstaller.canInstallPackages(appContext)) return

        val apkFile = File(stage.apkFilePath)
        if (!apkFile.isFile || apkFile.length() <= 0L) {
            startUpdate(appContext, stage.release)
            return
        }

        downloadJob?.cancel()
        downloadJob = scope.launch {
            launchInstallForFile(appContext, stage.release, apkFile)
        }
    }

    private suspend fun launchInstallForFile(
        appContext: Context,
        release: GitHubReleaseInfo,
        apkFile: File,
    ) {
        if (!InAppApkInstaller.canInstallPackages(appContext)) {
            _state.update {
                it.copy(
                    installStage = InAppInstallStage.NeedsInstallPermission(
                        release = release,
                        apkFilePath = apkFile.absolutePath,
                    ),
                )
            }
            return
        }

        _state.update { it.copy(installStage = InAppInstallStage.Installing(release.tagName)) }
        when (val result = InAppApkInstaller.installApk(appContext, apkFile)) {
            InstallLaunchResult.Started -> Unit
            InstallLaunchResult.NeedsPermission -> {
                _state.update {
                    it.copy(
                        installStage = InAppInstallStage.NeedsInstallPermission(
                            release = release,
                            apkFilePath = apkFile.absolutePath,
                        ),
                    )
                }
            }
            is InstallLaunchResult.Error -> {
                _state.update {
                    it.copy(
                        installStage = InAppInstallStage.Failed(
                            releaseTag = release.tagName,
                            message = result.message,
                        ),
                    )
                }
            }
        }
    }

    fun cancelDownload() {
        downloadJob?.cancel()
        downloadJob = null
        _state.update { it.copy(installStage = InAppInstallStage.Idle) }
    }

    fun dismissDialogForSession() {
        val tag = _state.value.dialogRelease?.tagName
        if (!tag.isNullOrBlank()) {
            sessionDismissedTag = tag
        }
        _state.update { it.copy(dialogRelease = null) }
    }

    fun skipVersion(context: Context, tagName: String) {
        downloadJob?.cancel()
        downloadJob = null
        sessionDismissedTag = tagName
        prefs(context).edit().putString(KEY_SKIPPED_TAG, tagName).apply()
        _state.update {
            it.copy(
                dialogRelease = null,
                installStage = InAppInstallStage.Idle,
            )
        }
    }

    fun onInstallSucceeded() {
        _state.update {
            it.copy(
                dialogRelease = null,
                installStage = InAppInstallStage.Idle,
            )
        }
    }

    fun onInstallCancelled() {
        _state.update { it.copy(installStage = InAppInstallStage.Idle) }
    }

    fun onInstallFailed(message: String) {
        val tag = (_state.value.status as? ReleaseUpdateStatus.UpdateAvailable)?.release?.tagName
            ?: _state.value.dialogRelease?.tagName
            ?: ""
        _state.update {
            it.copy(
                installStage = InAppInstallStage.Failed(
                    releaseTag = tag,
                    message = message,
                ),
            )
        }
    }
}
