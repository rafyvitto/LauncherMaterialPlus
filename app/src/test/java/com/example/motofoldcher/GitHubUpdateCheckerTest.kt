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
}
