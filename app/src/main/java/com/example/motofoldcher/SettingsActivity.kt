package com.rafyvitto.MotoFoldcher

import android.content.Context
import android.content.Intent
import android.content.pm.LauncherApps
import android.os.Bundle
import android.os.UserHandle
import android.widget.Toast
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.runtime.DisposableEffect
import androidx.compose.foundation.background
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.key
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.rememberUpdatedState
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.onSizeChanged
import androidx.compose.ui.platform.LocalContext
import com.rafyvitto.MotoFoldcher.fold.AppIconCache
import com.rafyvitto.MotoFoldcher.fold.AppInfo
import com.rafyvitto.MotoFoldcher.fold.DarkThemeOption
import com.rafyvitto.MotoFoldcher.fold.observeLauncherSettings
import com.rafyvitto.MotoFoldcher.fold.rememberFoldScreenState
import com.rafyvitto.MotoFoldcher.fold.rememberHingeAngleState
import com.rafyvitto.MotoFoldcher.fold.updateLauncherSettings
import com.rafyvitto.MotoFoldcher.ui.fold.GitHubUpdateDialogHost
import com.rafyvitto.MotoFoldcher.ui.fold.LauncherWidgetController
import com.rafyvitto.MotoFoldcher.ui.fold.LawnchairSettingsOverlay
import com.rafyvitto.MotoFoldcher.ui.fold.SettingsDestination
import com.rafyvitto.MotoFoldcher.ui.theme.ExpressiveLauncherTheme
import com.rafyvitto.MotoFoldcher.ui.theme.LocalBlurredWallpaper
import com.rafyvitto.MotoFoldcher.ui.theme.LocalHomeHazeState
import com.rafyvitto.MotoFoldcher.ui.theme.LocalThemeSpec
import com.rafyvitto.MotoFoldcher.ui.theme.buildLauncherColorScheme
import com.rafyvitto.MotoFoldcher.ui.theme.homeWallpaper
import com.rafyvitto.MotoFoldcher.ui.theme.rememberBlurredWallpaperSnapshot
import com.rafyvitto.MotoFoldcher.ui.theme.rememberParallaxWallpaperImage
import dev.chrisbanes.haze.hazeSource
import dev.chrisbanes.haze.rememberHazeState
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.launch

/**
 * Launcher settings in their own task, so they show up in Recents like other launchers' settings
 * (the Home activity itself is always hidden from Recents). Settings are saved to the shared
 * DataStore, which Home observes, so changes apply to Home as before.
 */
class SettingsActivity : ComponentActivity() {

    companion object {
        private const val EXTRA_DESTINATION = "settings_destination"

        /** Opens launcher settings, optionally on [destination]. */
        fun open(context: Context, destination: SettingsDestination? = null) {
            val intent = Intent(context, SettingsActivity::class.java)
                .addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
            if (destination != null) intent.putExtra(EXTRA_DESTINATION, destination.name)
            context.startActivity(intent)
        }

        private fun destinationOf(intent: Intent?): SettingsDestination? =
            intent?.getStringExtra(EXTRA_DESTINATION)?.let { name ->
                SettingsDestination.entries.firstOrNull { it.name == name }
            }
    }

    private var requestedDestination by mutableStateOf<SettingsDestination?>(null)

    /** Bumped when settings are reopened on a specific page, so they navigate to it. */
    private var destinationRequest by mutableIntStateOf(0)

    // Only used to allocate / bind / release widget ids (Pixel Search widget, backup restore).
    // It never starts listening: that's Home's job, and a second listener would take over Home's
    // widget updates.
    private lateinit var widgetController: LauncherWidgetController

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        widgetController = LauncherWidgetController(this)
        requestedDestination = destinationOf(intent)

        setContent {
            val context = LocalContext.current
            val scope = rememberCoroutineScope()
            var apps by remember { mutableStateOf<List<AppInfo>>(emptyList()) }
            val defaultPackages = remember { MutableStateFlow<List<String>>(emptyList()) }
            val packageChangeVersion by AppIconCache.packageChangeVersion.collectAsState()
            DisposableEffect(context) {
                val launcherApps = context.getSystemService(LauncherApps::class.java)
                val callback = object : LauncherApps.Callback() {
                    override fun onPackageRemoved(packageName: String, user: UserHandle) {
                        AppIconCache.invalidatePackage(packageName)
                    }

                    override fun onPackageAdded(packageName: String, user: UserHandle) {
                        AppIconCache.invalidatePackage(packageName)
                    }

                    override fun onPackageChanged(packageName: String, user: UserHandle) {
                        AppIconCache.invalidatePackage(packageName)
                    }

                    override fun onPackagesAvailable(packageNames: Array<out String>, user: UserHandle, replacing: Boolean) {
                        packageNames.forEach { AppIconCache.invalidatePackage(it) }
                    }

                    override fun onPackagesUnavailable(packageNames: Array<out String>, user: UserHandle, replacing: Boolean) {
                        packageNames.forEach { AppIconCache.invalidatePackage(it) }
                    }
                }
                runCatching { launcherApps?.registerCallback(callback) }
                onDispose {
                    runCatching { launcherApps?.unregisterCallback(callback) }
                }
            }
            LaunchedEffect(packageChangeVersion) {
                val loaded = AppIconCache.loadInstalledAppsFast(context)
                apps = loaded
                defaultPackages.value = loaded.map { it.packageName }
            }
            val loadedSettings by remember(context) {
                context.observeLauncherSettings(defaultPackages)
            }.collectAsState(initial = null)
            val settings = loadedSettings ?: return@setContent
            val latestSettings by rememberUpdatedState(settings)

            val systemDark = isSystemInDarkTheme()
            val useDark = when (settings.darkTheme) {
                DarkThemeOption.SYSTEM -> systemDark
                DarkThemeOption.DARK -> true
                DarkThemeOption.LIGHT -> false
            }
            val colorScheme = remember(
                context,
                settings.launcherStyle,
                settings.accentColor,
                settings.colorStyle,
                settings.useDynamicColors,
                useDark,
            ) {
                buildLauncherColorScheme(context = context, settings = settings, useDark = useDark)
            }

            ExpressiveLauncherTheme(colorScheme = colorScheme, settings = settings) {
                val themeSpec = LocalThemeSpec.current
                val screenState = rememberFoldScreenState()
                val hingeAngleState = rememberHingeAngleState(
                    enabled = settings.trackHingeAngle && screenState.supportsBookFoldLayout,
                )
                val isFoldableDevice = screenState.supportsBookFoldLayout ||
                    (hingeAngleState.hasSensor && !screenState.isClamshellFlip)

                // Glass settings: the launcher draws the wallpaper itself as the one blur source, as on
                // Home (only the Home icons are missing behind the glass). Without a readable wallpaper
                // the settings fall back to their solid look.
                val wantsGlass = settings.glassSettingsScreen && themeSpec.isTranslucent && !settings.frostedReduceTransparency
                var rootW by remember { mutableIntStateOf(0) }
                var rootH by remember { mutableIntStateOf(0) }
                val wallpaper = rememberParallaxWallpaperImage(enabled = wantsGlass, rootHeightPx = rootH)
                val blurredWallpaper = rememberBlurredWallpaperSnapshot(
                    enabled = wantsGlass,
                    blurStrength = settings.glassBlurStrength,
                    syncSignal = 0,
                    rootWidthPx = rootW,
                    rootHeightPx = rootH,
                )
                val hazeState = rememberHazeState()
                val glassSource = wantsGlass && wallpaper != null

                Box(
                    modifier = Modifier
                        .fillMaxSize()
                        .background(colorScheme.surface)
                        .onSizeChanged {
                            rootW = it.width
                            rootH = it.height
                        },
                ) {
                    if (glassSource) {
                        Box(
                            modifier = Modifier
                                .fillMaxSize()
                                .hazeSource(state = hazeState)
                                .homeWallpaper(image = wallpaper, scrolls = false) { 0f }
                                .background(Color.Black.copy(alpha = settings.wallpaperScrimAlpha.coerceIn(0f, 0.85f))),
                        )
                    }
                    CompositionLocalProvider(
                        LocalHomeHazeState provides if (glassSource) hazeState else null,
                        LocalBlurredWallpaper provides blurredWallpaper,
                    ) {
                        key(destinationRequest) {
                            LawnchairSettingsOverlay(
                                settings = settings,
                                allApps = apps,
                                screenState = screenState,
                                hingeAngleState = hingeAngleState,
                                widgetController = widgetController,
                                initialDestination = requestedDestination,
                                onUpdate = { transform ->
                                    scope.launch {
                                        context.updateLauncherSettings(current = latestSettings, transform = transform)
                                    }
                                },
                                onResetLayoutOrder = {
                                    val defaults = apps.map { it.packageName }
                                    scope.launch {
                                        context.updateLauncherSettings(
                                            current = latestSettings,
                                            transform = { cur ->
                                                cur.copy(
                                                    coverHomePages = listOf(defaults.take(12)),
                                                    unfoldedHomePages = listOf(defaults.take(12)),
                                                    homeFolders = emptyList(),
                                                    dockPackages = defaults.take(6),
                                                    unfoldedDockPackages = defaults.take(6),
                                                )
                                            },
                                        )
                                    }
                                    Toast.makeText(context, "Home & dock order reset", Toast.LENGTH_SHORT).show()
                                },
                                onTryFoldAnimation = {
                                    if (screenState.isLargeScreen) {
                                        // Home plays it: go back to Home and ask it to replay the fold animation.
                                        startActivity(MainActivity.replayFoldAnimationIntent(this@SettingsActivity))
                                        finish()
                                    } else {
                                        Toast.makeText(
                                            context,
                                            "Unfold to the inner screen to preview the opening animation",
                                            Toast.LENGTH_SHORT,
                                        ).show()
                                    }
                                },
                                onClose = { finish() },
                                isFoldableDevice = isFoldableDevice,
                            )
                        }
                    }

                    // GitHub-flavor-only proactive update dialog (no-op in play flavor)
                    GitHubUpdateDialogHost(enabled = settings.hasCompletedOnboarding)
                }
            }
        }
    }

    override fun onNewIntent(intent: Intent) {
        super.onNewIntent(intent)
        val destination = destinationOf(intent)
        if (destination != null) {
            requestedDestination = destination
            destinationRequest++
        }
    }
}
