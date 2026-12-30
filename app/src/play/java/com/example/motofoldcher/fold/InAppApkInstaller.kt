package com.rafyvitto.MotoFoldcher.fold

import android.content.Context
import android.content.Intent
import java.io.File

/**
 * Google Play flavor compile-time stub.
 *
 * Intentionally contains zero references to `REQUEST_INSTALL_PACKAGES`, `PackageInstaller`,
 * `FileProvider`, or `ACTION_MANAGE_UNKNOWN_APP_SOURCES` to maintain strict Google Play compliance.
 */
object InAppApkInstaller {
    const val isSupported: Boolean = false

    fun canInstallPackages(context: Context): Boolean = false

    fun createInstallPermissionIntent(context: Context): Intent? = null

    suspend fun downloadApk(
        context: Context,
        release: GitHubReleaseInfo,
        onProgress: (downloadedBytes: Long, totalBytes: Long) -> Unit,
    ): Result<File> = Result.failure(UnsupportedOperationException("In-app APK updates are disabled in the Play build."))

    suspend fun installApk(context: Context, apkFile: File): InstallLaunchResult =
        InstallLaunchResult.Error("In-app APK updates are disabled in the Play build.")
}
