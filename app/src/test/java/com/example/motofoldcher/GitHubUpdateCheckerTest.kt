package com.rafyvitto.MotoFoldcher

import com.rafyvitto.MotoFoldcher.fold.GitHubReleaseInfo
import com.rafyvitto.MotoFoldcher.fold.GitHubReleaseUpdateMath
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test

class GitHubUpdateCheckerTest {

    @Test
    fun versionComparison_handlesPrefixesMultiDigitSegmentsAndPrereleases() {
        assertTrue(GitHubReleaseUpdateMath.isUpdateAvailable("1.6.9", "v1.7.0"))
        assertTrue(GitHubReleaseUpdateMath.isUpdateAvailable("1.6.9", "v1.6.10"))
        assertTrue(GitHubReleaseUpdateMath.isUpdateAvailable("1.6", "v1.6.9"))
        assertTrue(GitHubReleaseUpdateMath.isUpdateAvailable("1.7.0-rc1", "v1.7.0"))

        assertFalse(GitHubReleaseUpdateMath.isUpdateAvailable("1.6.9", "v1.6.9"))
        assertFalse(GitHubReleaseUpdateMath.isUpdateAvailable("v1.6.9", "1.6.9"))
        assertFalse(GitHubReleaseUpdateMath.isUpdateAvailable("1.7", "v1.7.0"))
        assertFalse(GitHubReleaseUpdateMath.isUpdateAvailable("1.7.0", "v1.7.0-beta1"))
        assertFalse(GitHubReleaseUpdateMath.isUpdateAvailable("1.8.0", "v1.6.9"))
        assertFalse(GitHubReleaseUpdateMath.isUpdateAvailable("1.6.9", ""))
    }

    @Test
    fun updateUrls_pointAtRenamedRepository() {
        assertEquals(
            "https://api.github.com/repos/rafyvitto/LauncherMaterialPlus/releases/latest",
            GitHubReleaseUpdateMath.LATEST_RELEASE_API_URL,
        )
        assertEquals(
            "https://github.com/rafyvitto/LauncherMaterialPlus/releases/latest",
            GitHubReleaseUpdateMath.RELEASES_PAGE_URL,
        )
    }

    @Test
    fun parseReleaseJson_prefersLauncherMaterialPlusApk() {
        val json = """
            {
              "tag_name": "v1.7.2",
              "name": "LauncherMaterialPlus v1.7.2",
              "draft": false,
              "prerelease": false,
              "html_url": "https://github.com/rafyvitto/LauncherMaterialPlus/releases/tag/v1.7.2",
              "assets": [
                { "name": "other.apk", "browser_download_url": "https://example.com/other.apk" },
                { "name": "LauncherMaterialPlus-v1.7.2.apk", "browser_download_url": "https://example.com/LauncherMaterialPlus-v1.7.2.apk" }
              ]
            }
        """.trimIndent()
        val parsed = GitHubReleaseUpdateMath.parseReleaseJson(json)
        assertNotNull(parsed)
        assertEquals("LauncherMaterialPlus-v1.7.2.apk", parsed!!.apkAssetName)
    }

    @Test
    fun parseReleaseJson_prefersMotoFoldcherApkAndExtractsMetadata() {
        val json = """
            {
              "tag_name": "v1.7.0",
              "name": "MotoFoldcher v1.7.0",
              "body": "### Improvements\n- Added GitHub release update check in About.",
              "html_url": "https://github.com/rafyvitto/MotoFoldCher/releases/tag/v1.7.0",
              "published_at": "2026-12-19T22:00:00Z",
              "draft": false,
              "prerelease": false,
              "assets": [
                {
                  "name": "other-helper.apk",
                  "size": 100000,
                  "browser_download_url": "https://github.com/rafyvitto/MotoFoldCher/releases/download/v1.7.0/other-helper.apk"
                },
                {
                  "name": "MotoFoldcher-v1.7.0.apk",
                  "size": 4413341,
                  "browser_download_url": "https://github.com/rafyvitto/MotoFoldCher/releases/download/v1.7.0/MotoFoldcher-v1.7.0.apk"
                }
              ]
            }
        """.trimIndent()

        val parsed = GitHubReleaseUpdateMath.parseReleaseJson(json)
        assertNotNull(parsed)
        parsed!!
        assertEquals("v1.7.0", parsed.tagName)
        assertEquals("MotoFoldcher v1.7.0", parsed.releaseName)
        assertTrue(parsed.body.contains("GitHub release update check"))
        assertEquals("https://github.com/rafyvitto/MotoFoldCher/releases/tag/v1.7.0", parsed.htmlUrl)
        assertEquals("MotoFoldcher-v1.7.0.apk", parsed.apkAssetName)
        assertEquals(4413341L, parsed.apkSizeBytes)
        assertEquals(
            "https://github.com/rafyvitto/MotoFoldCher/releases/download/v1.7.0/MotoFoldcher-v1.7.0.apk",
            GitHubReleaseUpdateMath.resolveDownloadUrl(parsed),
        )
        assertEquals("4.2 MB", GitHubReleaseUpdateMath.formatAssetSize(parsed.apkSizeBytes))
        assertEquals("2026-12-19", GitHubReleaseUpdateMath.formatPublishedDate(parsed.publishedAt))
    }

    @Test
    fun resolveDownloadUrl_fallsBackToHttpsHtmlUrlAndRejectsInsecureUrls() {
        val noApk = GitHubReleaseInfo(
            tagName = "v1.7.0",
            releaseName = "v1.7.0",
            body = "",
            htmlUrl = "https://github.com/rafyvitto/MotoFoldCher/releases/tag/v1.7.0",
            apkDownloadUrl = null,
            apkAssetName = null,
            apkSizeBytes = null,
            publishedAt = null,
        )
        assertEquals(
            "https://github.com/rafyvitto/MotoFoldCher/releases/tag/v1.7.0",
            GitHubReleaseUpdateMath.resolveDownloadUrl(noApk),
        )

        val insecureJson = """
            {
              "tag_name": "v1.7.0",
              "html_url": "http://insecure.example.com/release",
              "assets": [
                {
                  "name": "MotoFoldcher-v1.7.0.apk",
                  "browser_download_url": "javascript:alert(1)"
                }
              ]
            }
        """.trimIndent()
        val parsed = GitHubReleaseUpdateMath.parseReleaseJson(insecureJson)!!
        assertNull(parsed.apkDownloadUrl)
        assertEquals(GitHubReleaseUpdateMath.RELEASES_PAGE_URL, parsed.htmlUrl)
        assertEquals(
            GitHubReleaseUpdateMath.RELEASES_PAGE_URL,
            GitHubReleaseUpdateMath.resolveDownloadUrl(parsed),
        )
        assertNull(GitHubReleaseUpdateMath.parseReleaseJson("{bad json"))
        assertNull(GitHubReleaseUpdateMath.parseReleaseJson("""{"tag_name": ""}"""))
    }

    @Test
    fun autoCheckThrottle_respectsIntervalAndClockSkew() {
        val interval = GitHubReleaseUpdateMath.AUTO_CHECK_INTERVAL_MS
        assertTrue(GitHubReleaseUpdateMath.shouldAutoCheck(lastCheckedAtMs = 0L, nowMs = 1_000L))
        assertFalse(GitHubReleaseUpdateMath.shouldAutoCheck(lastCheckedAtMs = 10_000L, nowMs = 10_000L + interval - 1L))
        assertTrue(GitHubReleaseUpdateMath.shouldAutoCheck(lastCheckedAtMs = 10_000L, nowMs = 10_000L + interval))
        assertTrue(GitHubReleaseUpdateMath.shouldAutoCheck(lastCheckedAtMs = 50_000L, nowMs = 10_000L))
    }

    @Test
    fun updateDialogVisibility_respectsSkippedAndSessionDismissedVersions() {
        assertTrue(
            GitHubReleaseUpdateMath.shouldShowUpdateDialog(
                availableTag = "v1.7.12",
                skippedTag = null,
                sessionDismissedTag = null,
            ),
        )
        assertFalse(
            GitHubReleaseUpdateMath.shouldShowUpdateDialog(
                availableTag = "v1.7.12",
                skippedTag = "1.7.12",
                sessionDismissedTag = null,
            ),
        )
        assertFalse(
            GitHubReleaseUpdateMath.shouldShowUpdateDialog(
                availableTag = "v1.7.12",
                skippedTag = null,
                sessionDismissedTag = "V1.7.12",
            ),
        )
        // A newer release overrides a previously skipped older tag
        assertTrue(
            GitHubReleaseUpdateMath.shouldShowUpdateDialog(
                availableTag = "v1.7.13",
                skippedTag = "v1.7.12",
                sessionDismissedTag = "v1.7.12",
            ),
        )
        assertFalse(
            GitHubReleaseUpdateMath.shouldShowUpdateDialog(
                availableTag = "   ",
                skippedTag = null,
                sessionDismissedTag = null,
            ),
        )
    }

    @Test
    fun sanitizeApkFileName_andDownloadFraction_handleEdgeCases() {
        assertEquals(
            "LauncherMaterialPlus-v1.7.12.apk",
            GitHubReleaseUpdateMath.sanitizeApkFileName("LauncherMaterialPlus-v1.7.12.apk", "v1.7.12"),
        )
        assertEquals(
            "evil.apk",
            GitHubReleaseUpdateMath.sanitizeApkFileName("../../etc/evil.apk", "v1.7.12"),
        )
        assertEquals(
            "LauncherMaterialPlus-v1.7.12.apk",
            GitHubReleaseUpdateMath.sanitizeApkFileName(null, "v1.7.12"),
        )
        assertEquals(
            "custom_build.apk",
            GitHubReleaseUpdateMath.sanitizeApkFileName("custom build", "v1.7.12"),
        )

        assertNull(GitHubReleaseUpdateMath.downloadFraction(downloadedBytes = 1024L, totalBytes = -1L))
        assertNull(GitHubReleaseUpdateMath.downloadFraction(downloadedBytes = 1024L, totalBytes = 0L))
        assertEquals(0.5f, GitHubReleaseUpdateMath.downloadFraction(500L, 1000L)!!, 0.001f)
        assertEquals(1.0f, GitHubReleaseUpdateMath.downloadFraction(2000L, 1000L)!!, 0.001f)
    }
}
