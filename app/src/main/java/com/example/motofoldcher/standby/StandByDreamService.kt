package com.rafyvitto.MotoFoldcher.standby

import android.app.Activity
import android.os.Bundle
import android.service.dreams.DreamService
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.rememberUpdatedState
import androidx.compose.ui.platform.ComposeView
import androidx.compose.ui.platform.ViewCompositionStrategy
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.LifecycleOwner
import androidx.lifecycle.LifecycleRegistry
import androidx.lifecycle.ViewModelStore
import androidx.lifecycle.ViewModelStoreOwner
import androidx.lifecycle.setViewTreeLifecycleOwner
import androidx.lifecycle.setViewTreeViewModelStoreOwner
import androidx.savedstate.SavedStateRegistry
import androidx.savedstate.SavedStateRegistryController
import androidx.savedstate.SavedStateRegistryOwner
import androidx.savedstate.setViewTreeSavedStateRegistryOwner
import com.rafyvitto.MotoFoldcher.SettingsActivity
import com.rafyvitto.MotoFoldcher.fold.DarkThemeOption
import com.rafyvitto.MotoFoldcher.fold.observeLauncherSettings
import com.rafyvitto.MotoFoldcher.fold.updateLauncherSettings
import com.rafyvitto.MotoFoldcher.ui.fold.FlexStandByOverlay
import com.rafyvitto.MotoFoldcher.ui.fold.SettingsDestination
import com.rafyvitto.MotoFoldcher.ui.theme.ExpressiveLauncherTheme
import com.rafyvitto.MotoFoldcher.ui.theme.buildLauncherColorScheme
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.launch

/**
 * Standard Android Screen Saver (`DreamService`) that displays LauncherMaterialPlus's
 * Panoramic StandBy Mode over the lock screen while charging or docked.
 *
 * Uses zero restricted permissions — enabled directly by the user via
 * System Settings → Display → Screen saver.
 */
class StandByDreamService : DreamService() {

    private var lifecycleOwner: DreamComposeOwner? = null

    override fun onAttachedToWindow() {
        super.onAttachedToWindow()
        isInteractive = true
        isFullscreen = true
        isScreenBright = true

        val owner = DreamComposeOwner().also {
            it.performRestore()
            it.moveToState(Lifecycle.State.CREATED)
        }
        lifecycleOwner = owner

        window?.decorView?.let { decor ->
            decor.setViewTreeLifecycleOwner(owner)
            decor.setViewTreeViewModelStoreOwner(owner)
            decor.setViewTreeSavedStateRegistryOwner(owner)
        }

        val composeView = ComposeView(this).apply {
            setViewTreeLifecycleOwner(owner)
            setViewTreeViewModelStoreOwner(owner)
            setViewTreeSavedStateRegistryOwner(owner)
            setViewCompositionStrategy(ViewCompositionStrategy.DisposeOnViewTreeLifecycleDestroyed)
            setContent {
                val scope = rememberCoroutineScope()
                val emptyDefaults = remember { MutableStateFlow<List<String>>(emptyList()) }
                val loadedSettings by remember(this@StandByDreamService) {
                    this@StandByDreamService.observeLauncherSettings(emptyDefaults)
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
                    settings.launcherStyle,
                    settings.accentColor,
                    settings.colorStyle,
                    settings.useDynamicColors,
                    useDark,
                ) {
                    buildLauncherColorScheme(
                        context = this@StandByDreamService,
                        settings = settings,
                        useDark = useDark,
                    )
                }

                ExpressiveLauncherTheme(colorScheme = colorScheme, settings = settings) {
                    FlexStandByOverlay(
                        hingeSplitFraction = 0.5f,
                        hingeAngleDegrees = null,
                        showSeconds = settings.flexStandByShowSeconds,
                        isPreview = false,
                        standByMode = settings.flexStandByMode,
                        standByScene = settings.flexStandByScene,
                        clockStyle = settings.flexStandByClockStyle,
                        isPanoramicPhoneMode = true,
                        windowOverride = window,
                        onChangeMode = { mode ->
                            scope.launch {
                                this@StandByDreamService.updateLauncherSettings(
                                    current = latestSettings,
                                    transform = { it.copy(flexStandByMode = mode) },
                                )
                            }
                        },
                        onChangeScene = { scene ->
                            scope.launch {
                                this@StandByDreamService.updateLauncherSettings(
                                    current = latestSettings,
                                    transform = { it.copy(flexStandByScene = scene) },
                                )
                            }
                        },
                        onChangeClockStyle = { style ->
                            scope.launch {
                                this@StandByDreamService.updateLauncherSettings(
                                    current = latestSettings,
                                    transform = { it.copy(flexStandByClockStyle = style) },
                                )
                            }
                        },
                        onDismiss = { wakeUp() },
                    )
                }
            }
        }
        setContentView(composeView)
    }

    override fun onDreamingStarted() {
        super.onDreamingStarted()
        lifecycleOwner?.moveToState(Lifecycle.State.RESUMED)
    }

    override fun onDreamingStopped() {
        lifecycleOwner?.moveToState(Lifecycle.State.STARTED)
        super.onDreamingStopped()
    }

    override fun onDetachedFromWindow() {
        lifecycleOwner?.destroy()
        lifecycleOwner = null
        super.onDetachedFromWindow()
    }
}

private class DreamComposeOwner : LifecycleOwner, ViewModelStoreOwner, SavedStateRegistryOwner {
    private val lifecycleRegistry = LifecycleRegistry(this)
    private val store = ViewModelStore()
    private val savedStateController = SavedStateRegistryController.create(this)

    override val lifecycle: Lifecycle get() = lifecycleRegistry
    override val viewModelStore: ViewModelStore get() = store
    override val savedStateRegistry: SavedStateRegistry get() = savedStateController.savedStateRegistry

    fun performRestore() {
        savedStateController.performRestore(null)
    }

    fun moveToState(state: Lifecycle.State) {
        lifecycleRegistry.currentState = state
    }

    fun destroy() {
        lifecycleRegistry.currentState = Lifecycle.State.DESTROYED
        store.clear()
    }
}

/**
 * Lightweight entry point launched by Android's Screen Saver gear button (`standby_dream.xml`).
 * Ignores incoming intent extras and opens [SettingsActivity] directly on [SettingsDestination.STANDBY].
 */
class StandByDreamSettingsActivity : Activity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        SettingsActivity.open(this, SettingsDestination.STANDBY)
        finish()
    }
}
