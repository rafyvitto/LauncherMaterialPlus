package com.rafyvitto.MotoFoldcher.ui.fold

import android.content.Intent
import android.graphics.BitmapFactory
import android.net.Uri
import android.provider.Settings
import android.widget.Toast
import androidx.activity.compose.BackHandler
import androidx.activity.compose.PredictiveBackHandler
import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.animateDpAsState
import androidx.annotation.StringRes
import androidx.compose.ui.res.stringResource
import com.rafyvitto.MotoFoldcher.R
import com.rafyvitto.MotoFoldcher.ui.theme.AuroraPalette
import com.rafyvitto.MotoFoldcher.ui.theme.IconGesture
import com.rafyvitto.MotoFoldcher.ui.theme.iconGesture
import com.rafyvitto.MotoFoldcher.ui.theme.rememberReducedMotion
import com.rafyvitto.MotoFoldcher.ui.theme.LocalAuroraGlow
import com.rafyvitto.MotoFoldcher.ui.theme.LocalGlassAvailable
import com.rafyvitto.MotoFoldcher.ui.theme.LocalHomeHazeState
import com.rafyvitto.MotoFoldcher.ui.theme.LocalSettingsGlass
import com.rafyvitto.MotoFoldcher.ui.theme.LocalThemeSpec
import com.rafyvitto.MotoFoldcher.ui.theme.SettingsGlass
import com.rafyvitto.MotoFoldcher.ui.theme.SettingsGlassMath
import com.rafyvitto.MotoFoldcher.ui.theme.SettingsGlassMode
import com.rafyvitto.MotoFoldcher.ui.theme.frostedWallpaperBackdrop
import com.rafyvitto.MotoFoldcher.ui.theme.liquidGlassHazeBackdrop
import com.rafyvitto.MotoFoldcher.ui.theme.material3FrostedBackdrop
import com.rafyvitto.MotoFoldcher.ui.theme.settingsGlassBase
import com.rafyvitto.MotoFoldcher.ui.theme.settingsGlassBorder
import com.rafyvitto.MotoFoldcher.ui.theme.settingsGlassSheen
import com.rafyvitto.MotoFoldcher.ui.theme.withSettingsGlass
import com.rafyvitto.MotoFoldcher.notifications.NotificationPreviewStore
import com.rafyvitto.MotoFoldcher.ui.theme.withSettingsGlassHalo
import com.rafyvitto.MotoFoldcher.ui.theme.ParallaxWallpaper
import androidx.compose.runtime.collectAsState
import com.rafyvitto.MotoFoldcher.ui.theme.ParallaxWallpaperSource
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.ui.graphics.luminance
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.expandVertically
import androidx.compose.animation.shrinkVertically
import androidx.compose.animation.scaleIn
import androidx.compose.animation.scaleOut
import androidx.compose.animation.slideInHorizontally
import androidx.compose.animation.slideInVertically
import androidx.compose.animation.slideOutHorizontally
import androidx.compose.animation.slideOutVertically
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ColumnScope
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.material.icons.filled.Coffee
import androidx.compose.material.icons.filled.Favorite
import androidx.compose.material.icons.filled.Groups
import androidx.compose.material.icons.filled.Policy
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.systemBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.BasicTextField
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.automirrored.filled.KeyboardArrowRight
import androidx.compose.material.icons.automirrored.filled.OpenInNew
import androidx.compose.material.icons.filled.Apps
import androidx.compose.material.icons.filled.AutoAwesome
import androidx.compose.material.icons.filled.Backup
import androidx.compose.material.icons.filled.Bedtime
import androidx.compose.material.icons.filled.BlurLinear
import androidx.compose.material.icons.filled.BlurOn
import androidx.compose.material.icons.filled.Bolt
import androidx.compose.material.icons.filled.Check
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.Code
import androidx.compose.material.icons.filled.DevicesFold
import androidx.compose.material.icons.filled.Dock
import androidx.compose.material.icons.filled.Download
import androidx.compose.material.icons.filled.Gesture
import androidx.compose.material.icons.filled.Home
import androidx.compose.material.icons.filled.Info
import androidx.compose.material.icons.filled.MoreVert
import androidx.compose.material.icons.filled.NewReleases
import androidx.compose.material.icons.filled.Palette
import androidx.compose.material.icons.filled.Refresh
import androidx.compose.material.icons.filled.Restore
import androidx.compose.material.icons.filled.Search
import androidx.compose.material.icons.filled.Splitscreen
import androidx.compose.material.icons.filled.SystemUpdate
import androidx.compose.material.icons.filled.ViewCarousel
import androidx.compose.material.icons.filled.Visibility
import androidx.compose.material.icons.filled.Wallpaper
import androidx.compose.material.icons.rounded.GridView
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.ExperimentalMaterial3ExpressiveApi
import androidx.compose.material3.FilledTonalButton
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialExpressiveTheme
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.RadioButton
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.TopAppBar
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.ui.graphics.graphicsLayer
import kotlin.coroutines.cancellation.CancellationException
import androidx.compose.material3.TopAppBarDefaults
import com.rafyvitto.MotoFoldcher.ui.theme.ExpressiveButton
import com.rafyvitto.MotoFoldcher.ui.theme.ExpressiveButtonGroupItem
import com.rafyvitto.MotoFoldcher.ui.theme.ExpressiveButtonSize
import com.rafyvitto.MotoFoldcher.ui.theme.ExpressiveButtonVariant
import com.rafyvitto.MotoFoldcher.ui.theme.ExpressiveConnectedButtonGroup
import com.rafyvitto.MotoFoldcher.ui.theme.ExpressiveHeroBadge
import com.rafyvitto.MotoFoldcher.ui.theme.ExpressiveLoadingIndicator
import com.rafyvitto.MotoFoldcher.ui.theme.ExpressiveSegmentedColumn
import com.rafyvitto.MotoFoldcher.ui.theme.ExpressiveSegmentedRow
import com.rafyvitto.MotoFoldcher.ui.theme.ExpressiveShapeMath
import com.rafyvitto.MotoFoldcher.ui.theme.ExpressiveSlider as Slider
import com.rafyvitto.MotoFoldcher.ui.theme.ExpressiveSwitch as Switch
import com.rafyvitto.MotoFoldcher.ui.theme.M3ExpressiveMotion
import com.rafyvitto.MotoFoldcher.ui.theme.M3ExpressivePolygons
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.produceState
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.ImageBitmap
import androidx.compose.ui.graphics.Shape
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.graphics.TransformOrigin
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.LifecycleEventObserver
import androidx.lifecycle.compose.LocalLifecycleOwner
import com.rafyvitto.MotoFoldcher.BuildConfig
import com.rafyvitto.MotoFoldcher.fold.AccentColorOption
import com.rafyvitto.MotoFoldcher.fold.AppIconCache
import com.rafyvitto.MotoFoldcher.fold.AppInfo
import com.rafyvitto.MotoFoldcher.fold.AppOpenAnimation
import com.rafyvitto.MotoFoldcher.fold.ColorStyleOption
import com.rafyvitto.MotoFoldcher.fold.DarkThemeOption
import com.rafyvitto.MotoFoldcher.fold.DoubleTapAction
import com.rafyvitto.MotoFoldcher.fold.DrawerTransitionAnimation
import com.rafyvitto.MotoFoldcher.fold.FoldDrawerLayout
import com.rafyvitto.MotoFoldcher.fold.FoldHomeLayout
import com.rafyvitto.MotoFoldcher.fold.FoldScreenState
import com.rafyvitto.MotoFoldcher.fold.FolderOpenAnimation
import com.rafyvitto.MotoFoldcher.fold.FolderPopupMode
import com.rafyvitto.MotoFoldcher.fold.GitHubReleaseUpdateMath
import com.rafyvitto.MotoFoldcher.fold.GitHubUpdateManager
import com.rafyvitto.MotoFoldcher.fold.HingeAngleState
import com.rafyvitto.MotoFoldcher.fold.InAppInstallStage
import com.rafyvitto.MotoFoldcher.fold.ReleaseUpdateStatus
import com.rafyvitto.MotoFoldcher.fold.HomeButtonAction
import com.rafyvitto.MotoFoldcher.fold.HomeSwipeAnimation
import com.rafyvitto.MotoFoldcher.fold.IconPackOption
import com.rafyvitto.MotoFoldcher.fold.IconShapeOption
import com.rafyvitto.MotoFoldcher.fold.InstalledIconPack
import com.rafyvitto.MotoFoldcher.fold.LauncherSettings
import com.rafyvitto.MotoFoldcher.fold.LauncherStyle
import com.rafyvitto.MotoFoldcher.fold.PopupMenuAnimation
import com.rafyvitto.MotoFoldcher.fold.SearchBarCornerStyle
import com.rafyvitto.MotoFoldcher.fold.SurfaceStyleOption
import com.rafyvitto.MotoFoldcher.fold.SurfaceTintOption
import com.rafyvitto.MotoFoldcher.ui.theme.contentColorForSurface
import com.rafyvitto.MotoFoldcher.ui.theme.resolveCustomSurfaceColor
import com.rafyvitto.MotoFoldcher.fold.SearchBarLook
import com.rafyvitto.MotoFoldcher.fold.SearchBarPlacement
import com.rafyvitto.MotoFoldcher.fold.SearchBarProvider
import com.rafyvitto.MotoFoldcher.fold.SwipeDownAction
import com.rafyvitto.MotoFoldcher.fold.SwipeUpAction
import com.rafyvitto.MotoFoldcher.fold.TaskbarDisplayMode
import com.rafyvitto.MotoFoldcher.fold.rememberAppIconBitmap
import com.rafyvitto.MotoFoldcher.taskbar.PersistentTaskbarController
import com.rafyvitto.MotoFoldcher.taskbar.TaskbarRecentsResolver
import com.rafyvitto.MotoFoldcher.ui.theme.previewColorStyleSwatches
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import java.net.HttpURLConnection
import java.net.URL
import kotlin.math.roundToInt

enum class SettingsDestination(
    val title: String,
    val subtitle: String,
    val icon: ImageVector,
    val keywords: String,
    @StringRes val titleRes: Int,
    @StringRes val subtitleRes: Int,
) {
    THEME(
        title = "Theme & Icon Pack",
        subtitle = "Accent color, color style, Liquid Glass, Material You & Icon Pack",
        icon = Icons.Default.Palette,
        keywords = "theme accent color palette style vibrant pastel monochrome amoled liquid glass expressive material you lite dynamic color icon pack shape size dark light scrim highlight bounce welcome setup",
        titleRes = R.string.settings_cat_theme_title,
        subtitleRes = R.string.settings_cat_theme_sub,
    ),
    HOME_SCREEN(
        title = "Home & Search Bar",
        subtitle = "Animations, folders, depth shadow, popup menu, search bar & widgets",
        icon = Icons.Default.Home,
        keywords = "home search bar google qsb voice lens placement movable drag drop resize widget corner radius padding backdrop grid columns glance clock labels page dots lock swipe animation app opening launch zoom slide crossfade folder opening spring morph popup menu animation depth cube stack fade wallpaper shadow paginated pages scrolling edit icon rename",
        titleRes = R.string.settings_cat_home_title,
        subtitleRes = R.string.settings_cat_home_sub,
    ),
    FOLDABLE(
        title = "Foldable screen",
        subtitle = "Large screen layout, dock, drawer, transitions",
        icon = Icons.Default.DevicesFold,
        keywords = "foldable hinge angle unfold transition window wave book simple dock merge side two pages expand independent",
        titleRes = R.string.settings_cat_foldable_title,
        subtitleRes = R.string.settings_cat_foldable_sub,
    ),
    STANDBY(
        title = "StandBy Desk Mode",
        subtitle = "Panoramic landscape clock, Foldate scenes, media deck & lock-screen saver",
        icon = Icons.Default.Bedtime,
        keywords = "standby desk clock tabletop flex panoramic phone charging landscape screen saver daydream oled sleep mode night nightstand weather calendar media foldate aurora silk lava waves stars rain snow fireflies ripples flip ring dial",
        titleRes = R.string.settings_cat_standby_title,
        subtitleRes = R.string.settings_cat_standby_sub,
    ),
    DOCK(
        title = "Dock",
        subtitle = "Dock visibility, background style & color, cover slots",
        icon = Icons.Default.Dock,
        keywords = "dock pill background style color tint opacity slots merge side",
        titleRes = R.string.settings_cat_dock_title,
        subtitleRes = R.string.settings_cat_dock_sub,
    ),
    TASKBAR(
        title = "Taskbar (Experimental)",
        subtitle = "Floating recents & app drawer that stays over other apps",
        icon = Icons.Default.ViewCarousel,
        keywords = "taskbar persistent recents floating overlay app drawer oneui samsung experimental handle unfolded",
        titleRes = R.string.settings_cat_taskbar_title,
        subtitleRes = R.string.settings_cat_taskbar_sub,
    ),
    APP_DRAWER(
        title = "App drawer",
        subtitle = "Drawer style & color, suggestions, A-Z rail, hidden apps",
        icon = Icons.Default.Apps,
        keywords = "drawer background style color tint opacity suggestions recent fast scroller alphabet hidden apps search bottom columns",
        titleRes = R.string.settings_cat_drawer_title,
        subtitleRes = R.string.settings_cat_drawer_sub,
    ),
    GESTURES(
        title = "Gestures & App Pair",
        subtitle = "Swipe up/down, double tap, home button, sensitivity & App Pair",
        icon = Icons.Default.Gesture,
        keywords = "gestures swipe up down double tap home button quick settings notifications sensitivity app pair split screen",
        titleRes = R.string.settings_cat_gestures_title,
        subtitleRes = R.string.settings_cat_gestures_sub,
    ),
    BACKUP(
        title = "Backup & restore",
        subtitle = "Save or restore settings, layout, icons, widgets & wallpaper",
        icon = Icons.Default.Backup,
        keywords = "backup restore export import lawnchair zip layout widgets wallpaper icons settings",
        titleRes = R.string.settings_cat_backup_title,
        subtitleRes = R.string.settings_cat_backup_sub,
    ),
    ABOUT(
        title = "About",
        subtitle = if (BuildConfig.ENABLE_GITHUB_UPDATER) {
            "App updates, GitHub repository, Ko-fi support & credits"
        } else {
            "GitHub repository, Ko-fi support & credits"
        },
        icon = Icons.Default.Info,
        keywords = if (BuildConfig.ENABLE_GITHUB_UPDATER) {
            "about update updates check release download github rafyvitto credits lawnchair joc kotlolipapos expressive supernova haze repo source version ko-fi kofi support donate tip"
        } else {
            "about github rafyvitto credits lawnchair joc kotlolipapos expressive supernova haze repo source version ko-fi kofi support donate tip"
        },
        titleRes = R.string.settings_cat_about_title,
        subtitleRes = if (BuildConfig.ENABLE_GITHUB_UPDATER) {
            R.string.settings_cat_about_sub_github
        } else {
            R.string.settings_cat_about_sub_play
        },
    ),
}

/** Hint gesture for each settings category icon (shared M3 Expressive icon gestures). */
private fun SettingsDestination.iconGesture(): IconGesture = when (this) {
    SettingsDestination.THEME -> IconGesture.TWIST
    SettingsDestination.HOME_SCREEN -> IconGesture.HOP
    SettingsDestination.FOLDABLE -> IconGesture.FOLD
    SettingsDestination.STANDBY -> IconGesture.NOD
    SettingsDestination.DOCK -> IconGesture.RISE
    SettingsDestination.TASKBAR -> IconGesture.SLIDE
    SettingsDestination.APP_DRAWER -> IconGesture.GROW
    SettingsDestination.GESTURES -> IconGesture.SWIPE
    SettingsDestination.BACKUP -> IconGesture.LIFT
    SettingsDestination.ABOUT -> IconGesture.NOD
}

@OptIn(ExperimentalMaterial3Api::class, ExperimentalMaterial3ExpressiveApi::class)
@Composable
fun LawnchairSettingsOverlay(
    settings: LauncherSettings,
    allApps: List<AppInfo>,
    screenState: FoldScreenState,
    hingeAngleState: HingeAngleState,
    widgetController: LauncherWidgetController,
    initialDestination: SettingsDestination? = null,
    onUpdate: ((LauncherSettings) -> LauncherSettings) -> Unit,
    onResetLayoutOrder: () -> Unit,
    onTryFoldAnimation: () -> Unit,
    onClose: () -> Unit,
    isFoldableDevice: Boolean = screenState.supportsBookFoldLayout ||
        (hingeAngleState.hasSensor && !screenState.isClamshellFlip),
) {
    val isTwoPane = screenState.isLargeScreen &&
        screenState.screenWidthDp >= 600 &&
        screenState.screenHeightDp >= 500
    val sanitizedInitial = if (!isFoldableDevice && initialDestination == SettingsDestination.FOLDABLE) {
        null
    } else {
        initialDestination
    }
    var activeDestination by remember(isTwoPane, sanitizedInitial) {
        mutableStateOf(
            if (isTwoPane) sanitizedInitial ?: SettingsDestination.THEME else sanitizedInitial,
        )
    }
    var searchQuery by remember { mutableStateOf("") }
    // Second-level menus (sections with more than 3 options open as their own page)
    val subPage = remember { SettingsSubPageController() }
    LaunchedEffect(activeDestination) { subPage.close() }
    val reducedMotion = rememberReducedMotion()
    var predictiveBackProgress by remember { mutableFloatStateOf(0f) }

    PredictiveBackHandler(enabled = true) { progress ->
        try {
            progress.collect { backEvent ->
                predictiveBackProgress = if (reducedMotion) 0f else backEvent.progress
            }
            predictiveBackProgress = 0f
            if (subPage.isOpen) {
                subPage.close()
            } else if (!isTwoPane && activeDestination != null) {
                activeDestination = null
            } else {
                onClose()
            }
        } catch (_: CancellationException) {
            predictiveBackProgress = 0f
        }
    }

    // Liquid Glass / Material 3 Frosted settings: ONE shared blurred background (wallpaper + Home)
    // and see-through surface tokens, so every card/row/search/top bar turns into glass without
    // blurring individually. Expressive / Lite (or the switch off) keep the solid look.
    val baseScheme = MaterialTheme.colorScheme
    val homeHazeState = LocalHomeHazeState.current
    val isDarkSettings = baseScheme.surface.luminance() < 0.5f
    val glassMode = SettingsGlassMath.mode(
        style = settings.launcherStyle,
        enabled = settings.glassSettingsScreen,
        glassAvailable = LocalGlassAvailable.current,
        hasBlurSource = homeHazeState != null,
    )
    val settingsGlass = remember(glassMode, isDarkSettings, baseScheme) {
        SettingsGlass(mode = glassMode, dark = isDarkSettings, opaqueScheme = baseScheme)
    }
    val glassScheme = remember(glassMode, isDarkSettings, baseScheme) {
        baseScheme.withSettingsGlass(glassMode, isDarkSettings)
    }
    val glassTint = baseScheme.settingsGlassBase(isDarkSettings)
    val baseTypography = MaterialTheme.typography
    val haloBlurPx = with(androidx.compose.ui.platform.LocalDensity.current) { SettingsGlassMath.HALO_BLUR_DP.dp.toPx() }
    val glassTypography = remember(glassMode, isDarkSettings, baseTypography, haloBlurPx) {
        baseTypography.withSettingsGlassHalo(glassMode, isDarkSettings, haloBlurPx)
    }
    val fullScreenShape = remember { RoundedCornerShape(0.dp) }

    CompositionLocalProvider(LocalSettingsGlass provides settingsGlass, LocalSettingsSubPage provides subPage) {
    MaterialExpressiveTheme(
        colorScheme = glassScheme,
        motionScheme = MaterialTheme.motionScheme,
        typography = glassTypography,
        shapes = MaterialTheme.shapes,
    ) {
    Surface(
        modifier = Modifier
            .fillMaxSize()
            .graphicsLayer {
                if (predictiveBackProgress > 0f) {
                    val s = 1f - 0.08f * predictiveBackProgress
                    scaleX = s
                    scaleY = s
                    translationX = predictiveBackProgress * 20.dp.toPx()
                }
            }
            .frostedWallpaperBackdrop(
                shape = fullScreenShape,
                enabled = settingsGlass.active,
                dark = isDarkSettings,
                frostOpacity = SettingsGlassMath.veilAlpha(glassMode, isDarkSettings),
                tintColor = glassTint,
            )
            .material3FrostedBackdrop(
                hazeState = homeHazeState,
                enabled = glassMode == SettingsGlassMode.FROSTED,
                blurStrength = settings.glassBlurStrength,
                tintColor = glassTint,
                tintAlpha = 0.30f,
                noiseFactor = 0.05f,
            )
            .liquidGlassHazeBackdrop(
                hazeState = homeHazeState,
                shape = fullScreenShape,
                enabled = glassMode == SettingsGlassMode.LIQUID,
                blurStrength = settings.glassBlurStrength,
                refractionStrength = settings.liquidRefractionStrength,
                specularStrength = settings.glassHighlightStrength * 0.6f,
                containerColor = glassTint,
                tintAlpha = 0.18f,
            ),
        color = if (settingsGlass.active) Color.Transparent else MaterialTheme.colorScheme.surface,
        // A transparent container can't derive its text colour (it would fall back to black):
        // always use the theme's on-surface colour.
        contentColor = MaterialTheme.colorScheme.onSurface,
    ) {
        Scaffold(
            modifier = Modifier
                .fillMaxSize()
                .systemBarsPadding(),
            containerColor = if (settingsGlass.active) Color.Transparent else MaterialTheme.colorScheme.surface,
            contentColor = MaterialTheme.colorScheme.onSurface,
            topBar = {
                TopAppBar(
                    colors = TopAppBarDefaults.topAppBarColors(
                        containerColor = MaterialTheme.colorScheme.surface,
                    ),
                    navigationIcon = {
                        IconButton(
                            onClick = {
                                if (subPage.isOpen) {
                                    subPage.close()
                                } else if (!isTwoPane && activeDestination != null) {
                                    activeDestination = null
                                } else {
                                    onClose()
                                }
                            },
                        ) {
                            Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "Back")
                        }
                    },
                    title = {
                        val headerDest = if (!isTwoPane) activeDestination else null
                        val subTitle = subPage.title
                        AnimatedContent(
                            targetState = headerDest to subTitle,
                            transitionSpec = {
                                fadeIn(M3ExpressiveMotion.fastEffects()) togetherWith
                                    fadeOut(M3ExpressiveMotion.fastEffects())
                            },
                            label = "SettingsTopBarTitle",
                        ) { (dest, openSubTitle) ->
                            val resolvedTitle = when {
                                openSubTitle != null -> openSubTitle
                                dest == null -> stringResource(R.string.settings_title)
                                dest == SettingsDestination.GESTURES && !isFoldableDevice ->
                                    stringResource(R.string.settings_cat_gestures_title_phone)
                                else -> stringResource(dest.titleRes)
                            }
                            Column {
                                Text(
                                    text = resolvedTitle,
                                    fontWeight = FontWeight.SemiBold,
                                )
                                if (openSubTitle != null && dest != null) {
                                    Text(
                                        text = stringResource(dest.titleRes),
                                        style = MaterialTheme.typography.labelSmall,
                                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                                    )
                                } else if (dest == null) {
                                    Text(
                                        text = if (isFoldableDevice) {
                                            stringResource(R.string.settings_subtitle_foldable, settings.launcherStyle.label)
                                        } else {
                                            settings.launcherStyle.label
                                        },
                                        style = MaterialTheme.typography.labelSmall,
                                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                                    )
                                }
                            }
                        }
                    },
                    actions = {
                        val isAboutVisible = !subPage.isOpen && (
                            (isTwoPane && (activeDestination ?: SettingsDestination.THEME) == SettingsDestination.ABOUT) ||
                                (!isTwoPane && activeDestination == SettingsDestination.ABOUT)
                            )
                        if (isAboutVisible) {
                            val actionContext = LocalContext.current
                            var showAboutOverflow by remember { mutableStateOf(false) }
                            Box {
                                IconButton(onClick = { showAboutOverflow = true }) {
                                    Icon(
                                        imageVector = Icons.Default.MoreVert,
                                        contentDescription = stringResource(R.string.about_more_options_cd),
                                    )
                                }
                                DropdownMenu(
                                    expanded = showAboutOverflow,
                                    onDismissRequest = { showAboutOverflow = false },
                                ) {
                                    DropdownMenuItem(
                                        leadingIcon = {
                                            Icon(
                                                imageVector = Icons.Default.Refresh,
                                                contentDescription = null,
                                            )
                                        },
                                        text = { Text(stringResource(R.string.about_restart_launcher)) },
                                        onClick = {
                                            showAboutOverflow = false
                                            restartLauncher(actionContext)
                                        },
                                    )
                                }
                            }
                        }
                    },
                )
            },
        ) { innerPadding ->
            if (isTwoPane) {
                Row(
                    modifier = Modifier
                        .fillMaxSize()
                        .padding(innerPadding)
                        .padding(horizontal = 12.dp),
                ) {
                    SettingsDashboardList(
                        selected = activeDestination,
                        searchQuery = searchQuery,
                        onSearchQueryChange = { searchQuery = it },
                        settings = settings,
                        isFoldableDevice = isFoldableDevice,
                        isLargeScreen = screenState.isLargeScreen,
                        onSelect = { activeDestination = it },
                        modifier = Modifier
                            .weight(0.40f)
                            .fillMaxHeight()
                            .padding(end = 12.dp),
                    )
                    Box(
                        modifier = Modifier
                            .width(1.dp)
                            .fillMaxHeight()
                            .padding(vertical = 8.dp)
                            .background(MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.35f)),
                    )
                    Box(
                        modifier = Modifier
                            .weight(0.60f)
                            .fillMaxHeight()
                            .padding(start = 6.dp),
                    ) {
                        AnimatedContent(
                            targetState = activeDestination ?: SettingsDestination.THEME,
                            transitionSpec = {
                                val forward = targetState.ordinal >= initialState.ordinal
                                (fadeIn(M3ExpressiveMotion.defaultEffects()) +
                                    slideInVertically(M3ExpressiveMotion.defaultSpatial()) {
                                        if (forward) it / 24 else -it / 24
                                    }) togetherWith
                                    (fadeOut(M3ExpressiveMotion.fastEffects()) +
                                        slideOutVertically(M3ExpressiveMotion.fastSpatial()) {
                                            if (forward) -it / 32 else it / 32
                                        })
                            },
                            label = "SettingsTwoPaneDetailTransition",
                        ) { detailDest ->
                            SettingsDetailPane(
                                destination = detailDest,
                                settings = settings,
                                allApps = allApps,
                                screenState = screenState,
                                hingeAngleState = hingeAngleState,
                                widgetController = widgetController,
                                isFoldableDevice = isFoldableDevice,
                                onUpdate = onUpdate,
                                onResetLayoutOrder = onResetLayoutOrder,
                                onTryFoldAnimation = onTryFoldAnimation,
                            )
                        }
                    }
                }
            } else {
                AnimatedContent(
                    targetState = activeDestination,
                    transitionSpec = {
                        val navigatingForward = targetState != null && initialState == null
                        if (navigatingForward) {
                            (slideInHorizontally(M3ExpressiveMotion.defaultSpatial()) { it / 4 } +
                                fadeIn(M3ExpressiveMotion.defaultEffects())) togetherWith
                                (slideOutHorizontally(M3ExpressiveMotion.fastSpatial()) { -it / 6 } +
                                    fadeOut(M3ExpressiveMotion.fastEffects()))
                        } else {
                            (slideInHorizontally(M3ExpressiveMotion.defaultSpatial()) { -it / 6 } +
                                fadeIn(M3ExpressiveMotion.defaultEffects())) togetherWith
                                (slideOutHorizontally(M3ExpressiveMotion.fastSpatial()) { it / 4 } +
                                    fadeOut(M3ExpressiveMotion.fastEffects()))
                        }
                    },
                    modifier = Modifier
                        .fillMaxSize()
                        .padding(innerPadding),
                    label = "SettingsSinglePaneTransition",
                ) { dest ->
                    if (dest == null) {
                        SettingsDashboardList(
                            selected = null,
                            searchQuery = searchQuery,
                            onSearchQueryChange = { searchQuery = it },
                            settings = settings,
                            isFoldableDevice = isFoldableDevice,
                            isLargeScreen = screenState.isLargeScreen,
                            onSelect = { activeDestination = it },
                            modifier = Modifier
                                .fillMaxSize()
                                .padding(horizontal = 16.dp),
                        )
                    } else {
                        Box(modifier = Modifier.fillMaxSize()) {
                            SettingsDetailPane(
                                destination = dest,
                                settings = settings,
                                allApps = allApps,
                                screenState = screenState,
                                hingeAngleState = hingeAngleState,
                                widgetController = widgetController,
                                isFoldableDevice = isFoldableDevice,
                                onUpdate = onUpdate,
                                onResetLayoutOrder = onResetLayoutOrder,
                                onTryFoldAnimation = onTryFoldAnimation,
                            )
                        }
                    }
                }
            }
        }
    }
    } // MaterialTheme (glass scheme)
    } // LocalSettingsGlass
}

@Composable
private fun SettingsDashboardList(
    selected: SettingsDestination?,
    searchQuery: String,
    onSearchQueryChange: (String) -> Unit,
    settings: LauncherSettings,
    isFoldableDevice: Boolean,
    isLargeScreen: Boolean,
    onSelect: (SettingsDestination) -> Unit,
    modifier: Modifier = Modifier,
) {
    val q = searchQuery.trim().lowercase()
    val filtered = remember(q, isFoldableDevice) {
        val base = if (isFoldableDevice) {
            SettingsDestination.entries
        } else {
            SettingsDestination.entries.filterNot { it == SettingsDestination.FOLDABLE }
        }
        if (q.isEmpty()) base
        else base.filter { dest ->
            val searchableTitle = if (dest == SettingsDestination.GESTURES && !isFoldableDevice) {
                "gestures"
            } else {
                dest.title.lowercase()
            }
            val searchableSubtitle = if (!isFoldableDevice) {
                when (dest) {
                    SettingsDestination.GESTURES -> "swipe up/down, double tap, home button & sensitivity"
                    SettingsDestination.DOCK -> "dock visibility, background style & color, slots"
                    else -> dest.subtitle.lowercase()
                }
            } else {
                dest.subtitle.lowercase()
            }
            val searchableKeywords = if (!isFoldableDevice && dest == SettingsDestination.GESTURES) {
                dest.keywords.replace("app pair", "").replace("split screen", "")
            } else {
                dest.keywords
            }
            searchableTitle.contains(q) ||
                searchableSubtitle.contains(q) ||
                searchableKeywords.contains(q)
        }
    }

    val cs = MaterialTheme.colorScheme

    @Composable
    fun compactValueFor(dest: SettingsDestination): String = when (dest) {
        SettingsDestination.THEME -> when (settings.launcherStyle) {
            LauncherStyle.AURORA_EXPRESSIVE -> "Aurora"
            LauncherStyle.LIQUID_GLASS -> "Glass"
            LauncherStyle.FROSTED_GLASS -> "Frosted"
            LauncherStyle.EXPRESSIVE -> "Expressive"
            LauncherStyle.LITE -> "Lite"
        }
        SettingsDestination.HOME_SCREEN -> {
            val useUnfoldedGrid = isLargeScreen && settings.homeLayout != FoldHomeLayout.MIRROR
            if (useUnfoldedGrid) {
                "${settings.unfoldedColumns}×${settings.unfoldedRows}"
            } else {
                "${settings.coverColumns}×${settings.coverRows}"
            }
        }
        SettingsDestination.APP_DRAWER ->
            if (isFoldableDevice) {
                when (settings.drawerLayout) {
                    FoldDrawerLayout.PAGES -> "2 pages"
                    FoldDrawerLayout.EXPAND -> "Expand"
                    FoldDrawerLayout.BIG_ICONS -> "Big icons"
                }
            } else if (settings.hiddenPackages.isNotEmpty()) {
                "${settings.hiddenPackages.size} hidden"
            } else {
                "Standard"
            }
        SettingsDestination.FOLDABLE -> settings.transitionStyle.label
        SettingsDestination.STANDBY -> when {
            !settings.flexStandByEnabled -> "Off"
            settings.flexStandByMode == com.rafyvitto.MotoFoldcher.fold.FlexStandByMode.ANIMATED ->
                settings.flexStandByScene.label
            else -> "Simple"
        }
        SettingsDestination.DOCK ->
            if (settings.showDock) "${settings.coverDockSlots} slots"
            else stringResource(R.string.settings_summary_hidden)
        SettingsDestination.TASKBAR ->
            if (settings.taskbarEnabled) {
                when (settings.taskbarDisplayMode) {
                    TaskbarDisplayMode.ALWAYS_VISIBLE -> "Pill"
                    TaskbarDisplayMode.AUTO_HIDE_HANDLE -> "Auto-hide"
                }
            } else {
                "Off"
            }
        SettingsDestination.GESTURES ->
            if (isFoldableDevice) "Pairs" else "Active"
        SettingsDestination.BACKUP -> ".lawnchair"
        SettingsDestination.ABOUT -> "v${BuildConfig.VERSION_NAME}"
    }

    fun iconTintFor(dest: SettingsDestination): Color = when (dest) {
        SettingsDestination.THEME -> cs.primary
        SettingsDestination.HOME_SCREEN -> cs.secondary
        SettingsDestination.APP_DRAWER -> cs.tertiary
        SettingsDestination.FOLDABLE -> cs.tertiary
        SettingsDestination.STANDBY -> cs.tertiary
        SettingsDestination.DOCK -> cs.primary
        SettingsDestination.TASKBAR -> cs.secondary
        SettingsDestination.GESTURES -> cs.primary
        SettingsDestination.BACKUP -> cs.onSurfaceVariant
        SettingsDestination.ABOUT -> cs.primary
    }

    @Composable
    fun RenderSection(
        sectionTitle: String?,
        entries: List<SettingsDestination>,
        startIndex: Int,
    ) {
        if (entries.isEmpty()) return
        SettingsSectionGroup(title = sectionTitle) {
            entries.forEachIndexed { localIdx, dest ->
                val isSelected = dest == selected
                val prevSelected = localIdx > 0 && entries[localIdx - 1] == selected
                if (localIdx > 0 && !isSelected && !prevSelected) {
                    SettingsRowDivider(inset = 60.dp)
                }
                val displayTitle = stringResource(
                    if (dest == SettingsDestination.GESTURES && !isFoldableDevice) {
                        R.string.settings_cat_gestures_title_phone
                    } else {
                        dest.titleRes
                    },
                )
                SettingsMenuRow(
                    title = displayTitle,
                    icon = dest.icon,
                    value = compactValueFor(dest),
                    iconTint = iconTintFor(dest),
                    selected = isSelected,
                    iconModifier = Modifier.iconGesture(dest.iconGesture(), index = startIndex + localIdx),
                    onClick = { onSelect(dest) },
                )
            }
        }
    }

    Column(
        modifier = modifier.verticalScroll(rememberScrollState()),
        verticalArrangement = Arrangement.spacedBy(16.dp),
    ) {
        // Sleek Foldate-style pill search bar
        Surface(
            modifier = Modifier
                .fillMaxWidth()
                .height(46.dp),
            shape = CircleShape,
            color = cs.surfaceContainerLow,
            border = settingsGlassBorder()
                ?: BorderStroke(1.dp, cs.outlineVariant.copy(alpha = 0.45f)),
        ) {
            Row(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(horizontal = 16.dp),
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Icon(
                    imageVector = Icons.Default.Search,
                    contentDescription = null,
                    tint = cs.onSurfaceVariant,
                    modifier = Modifier.size(18.dp),
                )
                Spacer(modifier = Modifier.width(10.dp))
                Box(modifier = Modifier.weight(1f), contentAlignment = Alignment.CenterStart) {
                    if (searchQuery.isEmpty()) {
                        Text(
                            text = stringResource(R.string.settings_search_placeholder),
                            style = MaterialTheme.typography.bodyMedium,
                            color = cs.onSurfaceVariant,
                        )
                    }
                    BasicTextField(
                        value = searchQuery,
                        onValueChange = onSearchQueryChange,
                        singleLine = true,
                        textStyle = TextStyle(
                            color = cs.onSurface,
                            fontSize = 14.sp,
                        ),
                        cursorBrush = SolidColor(cs.primary),
                        modifier = Modifier.fillMaxWidth(),
                    )
                }
                if (searchQuery.isNotEmpty()) {
                    IconButton(onClick = { onSearchQueryChange("") }) {
                        Icon(
                            Icons.Default.Close,
                            contentDescription = stringResource(R.string.action_clear),
                            modifier = Modifier.size(18.dp),
                        )
                    }
                }
            }
        }

        if (q.isNotEmpty()) {
            RenderSection(sectionTitle = "Results", entries = filtered, startIndex = 0)
        } else {
            val appearanceGroup = listOf(
                SettingsDestination.THEME,
                SettingsDestination.HOME_SCREEN,
                SettingsDestination.APP_DRAWER,
            )
            val controlsGroup = buildList {
                if (isFoldableDevice) add(SettingsDestination.FOLDABLE)
                add(SettingsDestination.STANDBY)
                add(SettingsDestination.DOCK)
                add(SettingsDestination.TASKBAR)
                add(SettingsDestination.GESTURES)
            }
            val systemGroup = listOf(
                SettingsDestination.BACKUP,
                SettingsDestination.ABOUT,
            )
            RenderSection(sectionTitle = "Appearance", entries = appearanceGroup, startIndex = 0)
            RenderSection(
                sectionTitle = if (isFoldableDevice) "Foldable & Controls" else "Controls",
                entries = controlsGroup,
                startIndex = appearanceGroup.size,
            )
            RenderSection(
                sectionTitle = "System",
                entries = systemGroup,
                startIndex = appearanceGroup.size + controlsGroup.size,
            )
        }

        Spacer(modifier = Modifier.height(12.dp))
    }
}

@Composable
private fun SettingsDetailPane(
    destination: SettingsDestination,
    settings: LauncherSettings,
    allApps: List<AppInfo>,
    screenState: FoldScreenState,
    hingeAngleState: HingeAngleState,
    widgetController: LauncherWidgetController,
    isFoldableDevice: Boolean,
    onUpdate: ((LauncherSettings) -> LauncherSettings) -> Unit,
    onResetLayoutOrder: () -> Unit,
    onTryFoldAnimation: () -> Unit,
) {
    val subPage = LocalSettingsSubPage.current
    if (subPage != null) {
        SettingsSubPageHost(controller = subPage) {
            SettingsDetailPaneContent(
                destination, settings, allApps, screenState, hingeAngleState, widgetController,
                isFoldableDevice, onUpdate, onResetLayoutOrder, onTryFoldAnimation,
            )
        }
    } else {
        SettingsDetailPaneContent(
            destination, settings, allApps, screenState, hingeAngleState, widgetController,
            isFoldableDevice, onUpdate, onResetLayoutOrder, onTryFoldAnimation,
        )
    }
}

@Composable
private fun SettingsDetailPaneContent(
    destination: SettingsDestination,
    settings: LauncherSettings,
    allApps: List<AppInfo>,
    screenState: FoldScreenState,
    hingeAngleState: HingeAngleState,
    widgetController: LauncherWidgetController,
    isFoldableDevice: Boolean,
    onUpdate: ((LauncherSettings) -> LauncherSettings) -> Unit,
    onResetLayoutOrder: () -> Unit,
    onTryFoldAnimation: () -> Unit,
) {
    when (destination) {
        SettingsDestination.THEME -> {
            ThemeDesignSettingsContent(
                settings = settings,
                allApps = allApps,
                onUpdate = onUpdate,
            )
        }

        SettingsDestination.FOLDABLE -> {
            if (isFoldableDevice) {
                FoldableSettingsSheet(
                    settings = settings,
                    hingeAngleState = hingeAngleState,
                    onUpdate = onUpdate,
                    onTryAnimation = onTryFoldAnimation,
                    includeGridSliders = false,
                )
            } else {
                ThemeDesignSettingsContent(
                    settings = settings,
                    allApps = allApps,
                    onUpdate = onUpdate,
                )
            }
        }

        SettingsDestination.STANDBY -> {
            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .verticalScroll(rememberScrollState()),
                verticalArrangement = Arrangement.spacedBy(16.dp),
            ) {
                Surface(
                    shape = RoundedCornerShape(22.dp),
                    color = MaterialTheme.colorScheme.surfaceContainerLow,
                    border = BorderStroke(
                        1.dp,
                        MaterialTheme.colorScheme.primary.copy(alpha = 0.25f),
                    ),
                    modifier = Modifier.fillMaxWidth(),
                ) {
                    Column(
                        modifier = Modifier.padding(16.dp),
                        verticalArrangement = Arrangement.spacedBy(6.dp),
                    ) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(10.dp),
                        ) {
                            Icon(
                                imageVector = Icons.Default.Bedtime,
                                contentDescription = null,
                                tint = MaterialTheme.colorScheme.primary,
                                modifier = Modifier.size(22.dp),
                            )
                            Text(
                                text = if (isFoldableDevice) {
                                    "Tabletop & Panoramic StandBy"
                                } else {
                                    "Panoramic StandBy Desk Mode"
                                },
                                style = MaterialTheme.typography.titleMedium,
                                fontWeight = FontWeight.Bold,
                            )
                        }
                        Text(
                            text = if (isFoldableDevice) {
                                "Half-open your foldable on a desk for split Tabletop mode, or dock sideways while charging for full-bleed Panoramic StandBy."
                            } else {
                                "Set your phone sideways on a charger for an OLED landscape clock, live weather, upcoming calendar events, and Now Playing deck — or enable it as your Android Screen Saver on the lock screen."
                            },
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                        )
                    }
                }
                StandByDeskSettingsSection(
                    settings = settings,
                    isFoldableDevice = isFoldableDevice,
                    onUpdate = onUpdate,
                )
                Spacer(modifier = Modifier.height(20.dp))
            }
        }

        SettingsDestination.HOME_SCREEN -> {
            HomeScreenSettingsContent(
                settings = settings,
                isFoldableDevice = isFoldableDevice,
                isLargeScreen = screenState.isLargeScreen,
                widgetController = widgetController,
                onUpdate = onUpdate,
                onResetLayoutOrder = onResetLayoutOrder,
            )
        }

        SettingsDestination.DOCK -> {
            DockSettingsContent(
                settings = settings,
                isFoldableDevice = isFoldableDevice,
                onUpdate = onUpdate,
            )
        }

        SettingsDestination.TASKBAR -> {
            TaskbarSettingsContent(
                settings = settings,
                isFoldableDevice = isFoldableDevice,
                onUpdate = onUpdate,
            )
        }

        SettingsDestination.APP_DRAWER -> {
            AppDrawerSettingsContent(
                settings = settings,
                allApps = allApps,
                isFoldableDevice = isFoldableDevice,
                onUpdate = onUpdate,
            )
        }

        SettingsDestination.GESTURES -> {
            GesturesAndAppPairContent(
                settings = settings,
                allApps = allApps,
                isFoldableDevice = isFoldableDevice,
                onUpdate = onUpdate,
            )
        }

        SettingsDestination.BACKUP -> {
            BackupRestoreContent(
                settings = settings,
                screenState = screenState,
                widgetController = widgetController,
                onApplyRestoredSettings = { restored -> onUpdate { restored } },
                isFoldableDevice = isFoldableDevice,
            )
        }

        SettingsDestination.ABOUT -> {
            AboutSettingsContent(isFoldableDevice = isFoldableDevice)
        }
    }
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
private fun ThemeDesignSettingsContent(
    settings: LauncherSettings,
    allApps: List<AppInfo>,
    onUpdate: ((LauncherSettings) -> LauncherSettings) -> Unit,
) {
    val context = LocalContext.current
    var isIconPackPickerOpen by remember { mutableStateOf(false) }

    BackHandler(enabled = isIconPackPickerOpen) {
        isIconPackPickerOpen = false
    }

    if (isIconPackPickerOpen) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(14.dp),
        ) {
            Surface(
                shape = RoundedCornerShape(14.dp),
                color = MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.4f),
                modifier = Modifier
                    .fillMaxWidth()
                    .clickable { isIconPackPickerOpen = false },
            ) {
                Row(
                    modifier = Modifier.padding(horizontal = 14.dp, vertical = 10.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(10.dp),
                ) {
                    Icon(
                        imageVector = Icons.AutoMirrored.Filled.ArrowBack,
                        contentDescription = "Back to Theme settings",
                        tint = MaterialTheme.colorScheme.primary,
                    )
                    Text(
                        text = "Back to Theme & Icon Pack",
                        style = MaterialTheme.typography.titleMedium,
                        color = MaterialTheme.colorScheme.primary,
                        fontWeight = FontWeight.Bold,
                    )
                }
            }

            IconPackSettingsContent(
                settings = settings,
                allApps = allApps,
                onUpdate = onUpdate,
            )
        }
    } else {
        val cs = MaterialTheme.colorScheme
        val systemDark = isSystemInDarkTheme()
        val useDarkPreview = when (settings.darkTheme) {
            DarkThemeOption.SYSTEM -> systemDark
            DarkThemeOption.DARK -> true
            DarkThemeOption.LIGHT -> false
        }
        val activeHeroIcon = when (settings.launcherStyle) {
            LauncherStyle.AURORA_EXPRESSIVE -> Icons.Default.Home
            LauncherStyle.LIQUID_GLASS -> Icons.Default.BlurOn
            LauncherStyle.FROSTED_GLASS -> Icons.Default.BlurLinear
            LauncherStyle.EXPRESSIVE -> Icons.Default.AutoAwesome
            LauncherStyle.LITE -> Icons.Default.Bolt
        }
        val activeHeroBrush = when (settings.launcherStyle) {
            LauncherStyle.AURORA_EXPRESSIVE -> Brush.linearGradient(
                listOf(Color(0xFF4B287C), Color(0xFF2F3AC0), Color(0xFF106F84)),
            )
            LauncherStyle.LIQUID_GLASS -> Brush.linearGradient(
                listOf(Color(0xFF1F3878), Color(0xFF17607E), Color(0xFF2A4A8C)),
            )
            LauncherStyle.FROSTED_GLASS -> Brush.linearGradient(
                listOf(Color(0xFF333952), Color(0xFF243B55), Color(0xFF3D3456)),
            )
            else -> Brush.linearGradient(
                listOf(cs.primary.copy(alpha = 0.88f), cs.tertiary.copy(alpha = 0.88f)),
            )
        }

        Column(
            modifier = Modifier
                .fillMaxSize()
                .verticalScroll(rememberScrollState())
                .padding(horizontal = 18.dp, vertical = 14.dp),
            verticalArrangement = Arrangement.spacedBy(18.dp),
        ) {
            // Signature active-style Hero Banner (Foldate brandBrush pattern)
            SettingsHeroBanner(
                title = settings.launcherStyle.label,
                subtitle = settings.launcherStyle.tagline,
                icon = activeHeroIcon,
                brush = activeHeroBrush,
                badgeText = "Active style",
                iconShape = if (settings.launcherStyle == LauncherStyle.AURORA_EXPRESSIVE) {
                    M3ExpressivePolygons.Cookie10Sided
                } else {
                    RoundedCornerShape(15.dp)
                },
            )

            // Design System grouped card with Foldate wrap pills + style-specific options
            SettingsSectionGroup(
                title = "Design system",
                footer = if (settings.launcherStyle == LauncherStyle.AURORA_EXPRESSIVE) {
                    "Aurora Expressive uses your icon's signature aubergine, orchid, and cyan palette in both dark and light modes."
                } else {
                    "Applies to Home folders, Dock, Search bar, App Drawer, and glass Settings."
                },
            ) {
                Box(modifier = Modifier.padding(16.dp)) {
                    SettingsChoicePills(
                        options = LauncherStyle.entries,
                        selected = settings.launcherStyle,
                        label = { it.label },
                        onPick = { style -> onUpdate { it.withLauncherStyle(style) } },
                    )
                }

                when (settings.launcherStyle) {
                    LauncherStyle.AURORA_EXPRESSIVE -> {
                        SettingsRowDivider(inset = 16.dp)
                        Column(
                            modifier = Modifier.padding(horizontal = 16.dp, vertical = 12.dp),
                            verticalArrangement = Arrangement.spacedBy(6.dp),
                        ) {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween,
                            ) {
                                Text("Aurora rim glow", style = MaterialTheme.typography.bodyMedium, fontWeight = FontWeight.Medium)
                                Text(
                                    "${(settings.auroraRimGlow * 100).roundToInt()}%",
                                    style = MaterialTheme.typography.labelMedium,
                                    fontFamily = FontFamily.Monospace,
                                    color = cs.primary,
                                )
                            }
                            Slider(
                                value = settings.auroraRimGlow,
                                onValueChange = { v -> onUpdate { it.copy(auroraRimGlow = v) } },
                                valueRange = 0f..1.2f,
                            )
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween,
                            ) {
                                Text("Spring bounce intensity", style = MaterialTheme.typography.bodyMedium, fontWeight = FontWeight.Medium)
                                Text(
                                    "${(settings.expressiveBounce * 100).roundToInt()}%",
                                    style = MaterialTheme.typography.labelMedium,
                                    fontFamily = FontFamily.Monospace,
                                    color = cs.primary,
                                )
                            }
                            Slider(
                                value = settings.expressiveBounce,
                                onValueChange = { v -> onUpdate { it.copy(expressiveBounce = v) } },
                                valueRange = 0f..1f,
                            )
                        }
                    }

                    LauncherStyle.LIQUID_GLASS -> {
                        SettingsRowDivider(inset = 16.dp)
                        SettingsCategoryCard(
                            title = "Liquid Glass options",
                            icon = Icons.Default.Palette,
                            subMenu = true,
                            summary = "Opacity, blur, rim highlight, refraction, tilt light, glass settings screen",
                        ) {
                            Text("Glass opacity: ${(settings.glassOpacity * 100).roundToInt()}%", style = MaterialTheme.typography.bodyMedium)
                            Slider(
                                value = settings.glassOpacity,
                                onValueChange = { v -> onUpdate { it.copy(glassOpacity = v) } },
                                valueRange = 0.18f..0.75f,
                            )
                            Text("Optical blur depth: ${(settings.glassBlurStrength * 100).roundToInt()}%", style = MaterialTheme.typography.bodyMedium)
                            Slider(
                                value = settings.glassBlurStrength,
                                onValueChange = { v -> onUpdate { it.copy(glassBlurStrength = v) } },
                                valueRange = 0f..1f,
                            )
                            Text("Specular rim highlight: ${(settings.glassHighlightStrength * 100).roundToInt()}%", style = MaterialTheme.typography.bodyMedium)
                            Slider(
                                value = settings.glassHighlightStrength,
                                onValueChange = { v -> onUpdate { it.copy(glassHighlightStrength = v) } },
                                valueRange = 0f..1.4f,
                            )
                            Text("Refraction & chromatic dispersion: ${(settings.liquidRefractionStrength * 100).roundToInt()}%", style = MaterialTheme.typography.bodyMedium)
                            Slider(
                                value = settings.liquidRefractionStrength,
                                onValueChange = { v -> onUpdate { it.copy(liquidRefractionStrength = v) } },
                                valueRange = 0f..1f,
                            )
                            SwitchPreferenceRow(
                                title = "Tilt-reactive specular light",
                                subtitle = "Uses gravity sensor so glass edge highlights shift smoothly as you tilt your phone",
                                checked = settings.liquidSensorLighting,
                                onCheckedChange = { checked -> onUpdate { it.copy(liquidSensorLighting = checked) } },
                            )
                            SwitchPreferenceRow(
                                title = "Glass settings screen",
                                subtitle = "Show these settings as Liquid Glass over your blurred wallpaper",
                                checked = settings.glassSettingsScreen,
                                onCheckedChange = { checked -> onUpdate { it.copy(glassSettingsScreen = checked) } },
                            )
                            SwitchPreferenceRow(
                                title = "Reduce transparency",
                                subtitle = "Fallback to opaque high-contrast Material 3 containers",
                                checked = settings.frostedReduceTransparency,
                                onCheckedChange = { checked -> onUpdate { it.copy(frostedReduceTransparency = checked) } },
                            )
                        }
                    }

                    LauncherStyle.FROSTED_GLASS -> {
                        SettingsRowDivider(inset = 16.dp)
                        SettingsCategoryCard(
                            title = "Material 3 Frosted options",
                            icon = Icons.Default.Palette,
                            subMenu = true,
                            summary = "Opacity, blur, sheen, glass settings screen, wallpaper source",
                        ) {
                            Text("Frost opacity: ${(settings.glassOpacity * 100).roundToInt()}%", style = MaterialTheme.typography.bodyMedium)
                            Slider(
                                value = settings.glassOpacity,
                                onValueChange = { v -> onUpdate { it.copy(glassOpacity = v) } },
                                valueRange = 0.20f..0.78f,
                            )
                            Text("Frosted blur radius: ${(settings.glassBlurStrength * 100).roundToInt()}%", style = MaterialTheme.typography.bodyMedium)
                            Slider(
                                value = settings.glassBlurStrength,
                                onValueChange = { v -> onUpdate { it.copy(glassBlurStrength = v) } },
                                valueRange = 0f..1f,
                            )
                            Text("Frost sheen & hairline edge: ${(settings.glassHighlightStrength * 100).roundToInt()}%", style = MaterialTheme.typography.bodyMedium)
                            Slider(
                                value = settings.glassHighlightStrength,
                                onValueChange = { v -> onUpdate { it.copy(glassHighlightStrength = v) } },
                                valueRange = 0f..1.4f,
                            )
                            SwitchPreferenceRow(
                                title = "Glass settings screen",
                                subtitle = "Show these settings as frosted glass over your blurred wallpaper",
                                checked = settings.glassSettingsScreen,
                                onCheckedChange = { checked -> onUpdate { it.copy(glassSettingsScreen = checked) } },
                            )
                            SwitchPreferenceRow(
                                title = "Reduce transparency",
                                subtitle = "Automatically swaps frosted surfaces to opaque high-contrast Material 3 chrome",
                                checked = settings.frostedReduceTransparency,
                                onCheckedChange = { checked -> onUpdate { it.copy(frostedReduceTransparency = checked) } },
                            )
                            FrostedWallpaperSourceCard()
                        }
                    }

                    LauncherStyle.EXPRESSIVE -> {
                        SettingsRowDivider(inset = 16.dp)
                        Column(
                            modifier = Modifier.padding(horizontal = 16.dp, vertical = 12.dp),
                            verticalArrangement = Arrangement.spacedBy(6.dp),
                        ) {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween,
                            ) {
                                Text("Spring bounce intensity", style = MaterialTheme.typography.bodyMedium, fontWeight = FontWeight.Medium)
                                Text(
                                    "${(settings.expressiveBounce * 100).roundToInt()}%",
                                    style = MaterialTheme.typography.labelMedium,
                                    fontFamily = FontFamily.Monospace,
                                    color = cs.primary,
                                )
                            }
                            Slider(
                                value = settings.expressiveBounce,
                                onValueChange = { v -> onUpdate { it.copy(expressiveBounce = v) } },
                                valueRange = 0f..1f,
                            )
                        }
                    }

                    LauncherStyle.LITE -> Unit
                }
            }

            // Color & Surfaces grouped card with Foldate SegmentedTrack, Dynamic toggle, Accents & Color Style
            SettingsSectionGroup(title = "Color & surfaces") {
                Column(
                    modifier = Modifier.padding(horizontal = 16.dp, vertical = 14.dp),
                    verticalArrangement = Arrangement.spacedBy(10.dp),
                ) {
                    Text(
                        text = "Appearance",
                        style = MaterialTheme.typography.bodyMedium,
                        fontWeight = FontWeight.Medium,
                        color = cs.onSurface,
                    )
                    SettingsSegmentedTrack(
                        options = DarkThemeOption.entries,
                        selected = settings.darkTheme,
                        label = { it.label },
                        onPick = { option -> onUpdate { it.copy(darkTheme = option) } },
                    )
                }

                SettingsRowDivider(inset = 16.dp)
                Box(modifier = Modifier.padding(horizontal = 16.dp, vertical = 10.dp)) {
                    SwitchPreferenceRow(
                        title = "Material You dynamic colors",
                        subtitle = "Extract base accent automatically from your wallpaper",
                        checked = settings.useDynamicColors,
                        onCheckedChange = { checked ->
                            onUpdate {
                                it.copy(
                                    useDynamicColors = checked,
                                    accentColor = if (checked) AccentColorOption.WALLPAPER else it.accentColor,
                                )
                            }
                        },
                    )
                }

                SettingsRowDivider(inset = 16.dp)
                Column(
                    modifier = Modifier.padding(horizontal = 16.dp, vertical = 14.dp),
                    verticalArrangement = Arrangement.spacedBy(10.dp),
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically,
                    ) {
                        Text("Accent color", style = MaterialTheme.typography.bodyMedium, fontWeight = FontWeight.Medium)
                        Text(
                            text = settings.accentColor.label,
                            style = MaterialTheme.typography.bodySmall,
                            color = cs.onSurfaceVariant,
                        )
                    }
                    FlowRow(
                        horizontalArrangement = Arrangement.spacedBy(10.dp),
                        verticalArrangement = Arrangement.spacedBy(10.dp),
                        modifier = Modifier.fillMaxWidth(),
                    ) {
                        AccentColorOption.entries.forEach { option ->
                            val isSelected = settings.accentColor == option
                            val swatchColor = if (option == AccentColorOption.WALLPAPER) {
                                cs.primary
                            } else {
                                Color(option.seedColorArgb)
                            }
                            val swatchShape = if (isSelected) M3ExpressivePolygons.Cookie9Sided else CircleShape
                            Box(
                                contentAlignment = Alignment.Center,
                                modifier = Modifier
                                    .size(if (isSelected) 44.dp else 40.dp)
                                    .clip(swatchShape)
                                    .background(swatchColor)
                                    .then(
                                        if (!isSelected) {
                                            Modifier.border(1.dp, cs.outlineVariant, swatchShape)
                                        } else {
                                            Modifier
                                        },
                                    )
                                    .clickable {
                                        onUpdate { cur ->
                                            cur.copy(
                                                accentColor = option,
                                                useDynamicColors = option == AccentColorOption.WALLPAPER,
                                            )
                                        }
                                    },
                            ) {
                                when {
                                    isSelected -> Icon(
                                        imageVector = Icons.Default.Check,
                                        contentDescription = option.label,
                                        tint = Color.White,
                                        modifier = Modifier.size(18.dp),
                                    )
                                    option == AccentColorOption.WALLPAPER -> Icon(
                                        imageVector = Icons.Default.Wallpaper,
                                        contentDescription = option.label,
                                        tint = Color.White,
                                        modifier = Modifier.size(16.dp),
                                    )
                                }
                            }
                        }
                    }
                }

                SettingsRowDivider(inset = 16.dp)
                SettingsSubMenuEntry(
                    title = "Color style",
                    summary = settings.colorStyle.label,
                    icon = Icons.Default.Palette,
                    content = {
                        val previewSeed = if (settings.accentColor == AccentColorOption.WALLPAPER) {
                            cs.primary
                        } else {
                            Color(settings.accentColor.seedColorArgb)
                        }
                        SettingsSectionGroup(title = "Tonal palette style") {
                            ColorStyleOption.entries.forEachIndexed { idx, style ->
                                if (idx > 0) SettingsRowDivider(inset = 16.dp)
                                val selected = settings.colorStyle == style
                                val (c1, c2, c3) = remember(previewSeed, style, useDarkPreview) {
                                    previewColorStyleSwatches(previewSeed, style, useDarkPreview)
                                }
                                Row(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .background(if (selected) cs.primary.copy(alpha = 0.12f) else Color.Transparent)
                                        .clickable { onUpdate { it.copy(colorStyle = style) } }
                                        .padding(horizontal = 16.dp, vertical = 12.dp),
                                    verticalAlignment = Alignment.CenterVertically,
                                ) {
                                    Row(horizontalArrangement = Arrangement.spacedBy(4.dp)) {
                                        Box(modifier = Modifier.size(14.dp).clip(CircleShape).background(c1))
                                        Box(modifier = Modifier.size(14.dp).clip(CircleShape).background(c2))
                                        Box(modifier = Modifier.size(14.dp).clip(CircleShape).background(c3))
                                    }
                                    Spacer(modifier = Modifier.width(12.dp))
                                    Column(modifier = Modifier.weight(1f)) {
                                        Text(
                                            style.label,
                                            style = MaterialTheme.typography.bodyLarge,
                                            fontWeight = if (selected) FontWeight.SemiBold else FontWeight.Medium,
                                            color = if (selected) cs.primary else cs.onSurface,
                                        )
                                        Text(
                                            style.description,
                                            style = MaterialTheme.typography.bodySmall,
                                            color = cs.onSurfaceVariant,
                                        )
                                    }
                                    RadioButton(
                                        selected = selected,
                                        onClick = { onUpdate { it.copy(colorStyle = style) } },
                                    )
                                }
                            }
                        }
                    },
                )

                SettingsRowDivider(inset = 16.dp)
                Column(
                    modifier = Modifier.padding(horizontal = 16.dp, vertical = 12.dp),
                    verticalArrangement = Arrangement.spacedBy(4.dp),
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                    ) {
                        Text("Wallpaper dim scrim", style = MaterialTheme.typography.bodyMedium, fontWeight = FontWeight.Medium)
                        Text(
                            "${(settings.wallpaperScrimAlpha * 100).roundToInt()}%",
                            style = MaterialTheme.typography.labelMedium,
                            fontFamily = FontFamily.Monospace,
                            color = cs.primary,
                        )
                    }
                    Slider(
                        value = settings.wallpaperScrimAlpha,
                        onValueChange = { value -> onUpdate { it.copy(wallpaperScrimAlpha = value) } },
                        valueRange = 0f..0.75f,
                    )
                }
            }

            // Icons grouped card
            val (installedPacks, _, _) = rememberLiveInstalledIconPacks()
            val packValue = when (settings.iconPackMode) {
                IconPackOption.SYSTEM -> "System"
                IconPackOption.MATERIAL_YOU -> "Material You"
                IconPackOption.MONOCHROME_INK -> "Monochrome"
                IconPackOption.CUSTOM_PACK -> {
                    val pack = installedPacks.firstOrNull { it.packageName == settings.customIconPackPackage }
                    pack?.label ?: settings.customIconPackPackage.ifBlank { "Custom" }
                }
            }
            var showIconShapePicker by remember { mutableStateOf(false) }

            SettingsSectionGroup(title = "Icons") {
                SettingsMenuRow(
                    title = "Icon pack",
                    icon = Icons.Default.Apps,
                    value = packValue,
                    iconTint = cs.tertiary,
                    onClick = { isIconPackPickerOpen = true },
                )
                SettingsRowDivider(inset = 60.dp)
                SettingsMenuRow(
                    title = "Icon shape",
                    icon = Icons.Default.Palette,
                    value = settings.iconShape.label,
                    iconTint = cs.primary,
                    onClick = { showIconShapePicker = !showIconShapePicker },
                )
                AnimatedVisibility(
                    visible = showIconShapePicker,
                    enter = fadeIn(M3ExpressiveMotion.fastEffects()) +
                        expandVertically(
                            animationSpec = M3ExpressiveMotion.defaultSpatial(),
                            expandFrom = Alignment.Top,
                        ),
                    exit = fadeOut(M3ExpressiveMotion.fastEffects()) +
                        shrinkVertically(
                            animationSpec = M3ExpressiveMotion.fastSpatial(),
                            shrinkTowards = Alignment.Top,
                        ),
                ) {
                    Box(modifier = Modifier.padding(horizontal = 12.dp, vertical = 8.dp)) {
                        OptionSelectorCard(
                            title = "Icon shape",
                            subtitle = "Select mask silhouette for app icons",
                            options = IconShapeOption.entries,
                            selectedOption = settings.iconShape,
                            getLabel = { it.label },
                            getDescription = { "" },
                            onSelect = { shape -> onUpdate { it.copy(iconShape = shape) } },
                            onDismiss = { showIconShapePicker = false },
                            getLeadingIcon = { shape -> IconShapePreview(shapeOption = shape) },
                        )
                    }
                }
                SettingsRowDivider(inset = 16.dp)
                Column(
                    modifier = Modifier.padding(horizontal = 16.dp, vertical = 12.dp),
                    verticalArrangement = Arrangement.spacedBy(4.dp),
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                    ) {
                        Text("Icon size", style = MaterialTheme.typography.bodyMedium, fontWeight = FontWeight.Medium)
                        Text(
                            "${settings.iconSizeDp.roundToInt()} dp",
                            style = MaterialTheme.typography.labelMedium,
                            fontFamily = FontFamily.Monospace,
                            color = cs.primary,
                        )
                    }
                    Slider(
                        value = settings.iconSizeDp,
                        onValueChange = { value -> onUpdate { it.copy(iconSizeDp = value) } },
                        valueRange = 40f..68f,
                    )
                }
            }

            // Setup & Reset grouped card
            SettingsSectionGroup(title = "Setup & reset") {
                SettingsMenuRow(
                    title = "Run Welcome Setup Wizard",
                    icon = Icons.Default.AutoAwesome,
                    iconTint = cs.primary,
                    onClick = { onUpdate { it.copy(hasCompletedOnboarding = false) } },
                )
                SettingsRowDivider(inset = 60.dp)
                SettingsMenuRow(
                    title = "Default launcher",
                    icon = Icons.Default.Home,
                    iconTint = cs.secondary,
                    onClick = { context.startActivity(Intent(Settings.ACTION_HOME_SETTINGS)) },
                )
                SettingsRowDivider(inset = 60.dp)
                SettingsMenuRow(
                    title = "Reset all settings",
                    icon = Icons.Default.Restore,
                    iconTint = cs.error,
                    onClick = { onUpdate { LauncherSettings(hasCompletedOnboarding = true) } },
                )
            }

            Spacer(modifier = Modifier.height(8.dp))
        }
    }
}

@Composable
private fun SubMenuOptionRow(
    title: String,
    subtitle: String,
    currentValueLabel: String,
    onClick: () -> Unit,
) {
    val cs = MaterialTheme.colorScheme
    Surface(
        shape = RoundedCornerShape(18.dp),
        color = cs.surfaceContainerHigh.copy(alpha = 0.65f),
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(18.dp))
            .clickable(onClick = onClick),
    ) {
        Row(
            modifier = Modifier.padding(horizontal = 14.dp, vertical = 12.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(10.dp),
        ) {
            Column(
                modifier = Modifier.weight(1f),
                verticalArrangement = Arrangement.spacedBy(2.dp),
            ) {
                Text(
                    text = title,
                    style = MaterialTheme.typography.bodyLarge,
                    fontWeight = FontWeight.Medium,
                    color = cs.onSurface,
                )
                if (subtitle.isNotBlank()) {
                    Text(
                        text = subtitle,
                        style = MaterialTheme.typography.bodySmall,
                        color = cs.onSurfaceVariant,
                    )
                }
            }
            Text(
                text = currentValueLabel,
                style = MaterialTheme.typography.labelLarge,
                color = cs.primary,
                fontWeight = FontWeight.SemiBold,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
            )
            Icon(
                imageVector = Icons.AutoMirrored.Filled.KeyboardArrowRight,
                contentDescription = null,
                tint = cs.onSurfaceVariant.copy(alpha = 0.72f),
                modifier = Modifier.size(18.dp),
            )
        }
    }
}

@Composable
private fun IconShapePreview(
    shapeOption: IconShapeOption,
    modifier: Modifier = Modifier,
) {
    val composeShape: Shape = when (shapeOption) {
        IconShapeOption.CIRCLE -> CircleShape
        IconShapeOption.SQUIRCLE -> RoundedCornerShape(32)
        IconShapeOption.ROUNDED_SQUARE -> RoundedCornerShape(22)
        IconShapeOption.CLOVER -> M3ExpressivePolygons.Clover4Leaf
        IconShapeOption.COOKIE -> M3ExpressivePolygons.Cookie9Sided
        IconShapeOption.GEM -> M3ExpressivePolygons.Gem
        IconShapeOption.PILL -> RoundedCornerShape(50)
        IconShapeOption.SYSTEM -> RoundedCornerShape(28)
    }

    Surface(
        shape = composeShape,
        color = MaterialTheme.colorScheme.primary,
        modifier = modifier.size(28.dp),
    ) {}
}

@Composable
private fun <T> OptionSelectorCard(
    title: String,
    subtitle: String,
    options: List<T>,
    selectedOption: T,
    getLabel: (T) -> String,
    getDescription: (T) -> String,
    onSelect: (T) -> Unit,
    onDismiss: () -> Unit,
    getLeadingIcon: (@Composable (T) -> Unit)? = null,
) {
    val optionShape = RoundedCornerShape(20.dp)
    Surface(
        shape = optionShape,
        color = MaterialTheme.colorScheme.surfaceContainerHighest,
        border = BorderStroke(1.5.dp, MaterialTheme.colorScheme.primary.copy(alpha = 0.5f)),
        modifier = Modifier
            .fillMaxWidth()
            .padding(vertical = 4.dp)
            .clip(optionShape)
            .settingsGlassSheen(LocalSettingsGlass.current),
    ) {
        Column(
            modifier = Modifier.padding(14.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp),
        ) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween,
                modifier = Modifier.fillMaxWidth(),
            ) {
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = title,
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.Bold,
                        color = MaterialTheme.colorScheme.primary,
                    )
                    if (subtitle.isNotBlank()) {
                        Text(
                            text = subtitle,
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                        )
                    }
                }
                IconButton(onClick = onDismiss, modifier = Modifier.size(32.dp)) {
                    Icon(Icons.Default.Close, contentDescription = "Close sub-menu", modifier = Modifier.size(18.dp))
                }
            }
            options.forEach { option ->
                val isSelected = option == selectedOption
                val label = getLabel(option)
                val desc = getDescription(option)
                Surface(
                    shape = RoundedCornerShape(14.dp),
                    color = if (isSelected) {
                        MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.85f)
                    } else {
                        MaterialTheme.colorScheme.surfaceContainerLow
                    },
                    border = if (isSelected) BorderStroke(1.5.dp, MaterialTheme.colorScheme.primary) else null,
                    modifier = Modifier
                        .fillMaxWidth()
                        .clickable {
                            onSelect(option)
                            onDismiss()
                        },
                ) {
                    Row(
                        modifier = Modifier.padding(horizontal = 12.dp, vertical = 10.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(12.dp),
                    ) {
                        if (getLeadingIcon != null) {
                            getLeadingIcon(option)
                        }
                        Column(modifier = Modifier.weight(1f)) {
                            Text(label, style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.SemiBold)
                            if (desc.isNotBlank()) {
                                Text(
                                    desc,
                                    style = MaterialTheme.typography.bodySmall,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                                )
                            }
                        }
                        RadioButton(
                            selected = isSelected,
                            onClick = {
                                onSelect(option)
                                onDismiss()
                            },
                        )
                    }
                }
            }
        }
    }
}

private enum class HomeSubMenu {
    SEARCH_LOOK,
    SEARCH_PROVIDER,
    SEARCH_POSITION,
    SEARCH_STYLE,
    PAGE_SWIPE_ANIM,
    APP_OPEN_ANIM,
    POPUP_ANIM,
    FOLDER_MODE,
    FOLDER_OPEN_ANIM,
    SWIPE_UP,
    TWO_FINGER_SWIPE_UP,
    TWO_FINGER_SWIPE_DOWN,
    DOUBLE_TAP,
}

@Composable
private fun HomeScreenSettingsContent(
    settings: LauncherSettings,
    isFoldableDevice: Boolean,
    isLargeScreen: Boolean,
    widgetController: LauncherWidgetController,
    onUpdate: ((LauncherSettings) -> LauncherSettings) -> Unit,
    onResetLayoutOrder: () -> Unit,
) {
    var activeSubMenu by remember { mutableStateOf<HomeSubMenu?>(null) }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp),
    ) {
        SettingsCategoryCard(title = "Google Feed & Gestures", icon = Icons.Default.Home) {
            SwitchPreferenceRow(
                title = "Swipe right for Google app / feed",
                subtitle = "Swipe right from the main home page to open the Google app",
                checked = settings.enableGoogleFeed,
                onCheckedChange = { checked -> onUpdate { it.copy(enableGoogleFeed = checked) } },
            )
        }

        HomeScreenGridSizeCard(
            settings = settings,
            isFoldableDevice = isFoldableDevice,
            isLargeScreen = isLargeScreen,
            onUpdate = onUpdate,
        )

        SettingsCategoryCard(
            title = "Editing & Layout",
            icon = Icons.Default.Gesture,
            subMenu = true,
            summary = if (settings.lockDesktop) "Layout locked" else "Movable icons, widget resizing, grid guides, lock",
        ) {
            SwitchPreferenceRow(
                title = "Movable icons & widgets",
                subtitle = "Long-press & drag icons between home slots and dock, or move widgets",
                checked = settings.allowMovableItems,
                onCheckedChange = { checked -> onUpdate { it.copy(allowMovableItems = checked) } },
            )
            SwitchPreferenceRow(
                title = "Allow widget resizing",
                subtitle = if (isFoldableDevice) {
                    "Show height +/- and pane swap controls when editing home widgets"
                } else {
                    "Show height +/- controls when editing home widgets"
                },
                checked = settings.allowWidgetResizing,
                onCheckedChange = { checked -> onUpdate { it.copy(allowWidgetResizing = checked) } },
            )
            SwitchPreferenceRow(
                title = "Show grid guides in Edit mode",
                subtitle = "Outline icon drop slots while long-press overview is active",
                checked = settings.showEditGridGuides,
                onCheckedChange = { checked -> onUpdate { it.copy(showEditGridGuides = checked) } },
            )
            SwitchPreferenceRow(
                title = "Drag haptic feedback",
                subtitle = "Vibrate lightly when picking up and dropping icons",
                checked = settings.dragHapticsEnabled,
                onCheckedChange = { checked -> onUpdate { it.copy(dragHapticsEnabled = checked) } },
            )
            SwitchPreferenceRow(
                title = "Lock desktop layout",
                subtitle = "Prevent moving, pinning, or removing home & dock items",
                checked = settings.lockDesktop,
                onCheckedChange = { checked -> onUpdate { it.copy(lockDesktop = checked) } },
            )
            FilledTonalButton(
                onClick = onResetLayoutOrder,
                modifier = Modifier.fillMaxWidth(),
            ) {
                Icon(Icons.Default.Restore, contentDescription = null, modifier = Modifier.size(18.dp))
                Spacer(modifier = Modifier.width(8.dp))
                Text("Reset home & dock icon order")
            }
        }

        SettingsCategoryCard(
            title = "Pages & Widgets",
            icon = Icons.Default.ViewCarousel,
            subMenu = true,
            summary = "Infinite scrolling, scrolling wallpaper, rounded widget corners",
        ) {
            SwitchPreferenceRow(
                title = "Infinite scrolling",
                subtitle = "Swipe past the last Home page to loop back to the first (and the other way)",
                checked = settings.homeInfiniteScroll,
                onCheckedChange = { checked -> onUpdate { it.copy(homeInfiniteScroll = checked) } },
            )
            SwitchPreferenceRow(
                title = "Scrolling wallpaper",
                subtitle = "The wallpaper slides along as you swipe between Home pages",
                checked = settings.wallpaperScrolls,
                onCheckedChange = { checked -> onUpdate { it.copy(wallpaperScrolls = checked) } },
            )
            if (settings.wallpaperScrolls) {
                val parallaxSource by ParallaxWallpaper.sourceFlow.collectAsState()
                when (parallaxSource) {
                    ParallaxWallpaperSource.LIVE_WALLPAPER -> Text(
                        "You're using a live wallpaper - it decides for itself whether it scrolls.",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                    )
                    ParallaxWallpaperSource.NONE -> {
                        Text(
                            "Android is blocking access to your wallpaper image. Pick the same image below so the launcher can scroll it.",
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                        )
                        FrostedWallpaperSourceCard()
                    }
                    ParallaxWallpaperSource.PICKED_IMAGE -> Text(
                        "Scrolling your picked wallpaper image. If it doesn't match your wallpaper, change it in Theme & Icon Pack.",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                    )
                    ParallaxWallpaperSource.SYSTEM -> Unit
                }
            }
            SwitchPreferenceRow(
                title = "Rounded widget corners",
                subtitle = "Clip widgets on Home to rounded corners",
                checked = settings.widgetRoundCorners,
                onCheckedChange = { checked -> onUpdate { it.copy(widgetRoundCorners = checked) } },
            )
            AnimatedVisibility(visible = settings.widgetRoundCorners) {
                Column {
                    Text(
                        "Widget corner radius: ${settings.widgetCornerRadiusDp.roundToInt()} dp",
                        style = MaterialTheme.typography.bodyMedium,
                    )
                    Slider(
                        value = settings.widgetCornerRadiusDp.coerceIn(4f, 32f),
                        onValueChange = { v -> onUpdate { it.copy(widgetCornerRadiusDp = v.roundToInt().toFloat()) } },
                        valueRange = 4f..32f,
                    )
                }
            }
        }

        SettingsCategoryCard(
            title = "Home Search Bar",
            icon = Icons.Default.Search,
            subMenu = true,
            summary = "${if (settings.showSearchBar) settings.searchBarProvider.label else "Hidden"} • look, position, shape, padding & buttons",
        ) {
            SwitchPreferenceRow(
                title = "Show search bar on home screen",
                subtitle = "Enable or hide the Google / Launcher search bar pill",
                checked = settings.showSearchBar,
                onCheckedChange = { checked -> onUpdate { it.copy(showSearchBar = checked) } },
            )
            if (settings.showSearchBar) {
                // Live interactive preview of the active Search Bar look
                Surface(
                    shape = RoundedCornerShape(18.dp),
                    color = MaterialTheme.colorScheme.surfaceContainerLow,
                    modifier = Modifier.fillMaxWidth(),
                ) {
                    Column(
                        modifier = Modifier.padding(14.dp),
                        verticalArrangement = Arrangement.spacedBy(8.dp),
                    ) {
                        Text(
                            text = "Live search bar preview",
                            style = MaterialTheme.typography.labelMedium,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                        )
                        LawnchairQsbBar(
                            settings = settings,
                            onOpenSearch = {},
                            onLaunchAppPair = {},
                            isFoldableDevice = isFoldableDevice,
                            allowHostedWidget = false,
                        )
                        if (settings.searchBarProvider == SearchBarProvider.PIXEL_SEARCH && settings.searchBarPixelWidgetId > 0) {
                            Text(
                                text = "Home shows the Pixel Search widget in place of this bar.",
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant,
                            )
                        }
                    }
                }

                PaddingSliderRow(
                    title = "Search bar side padding",
                    subtitle = "Space between the search bar and the screen edges",
                    valueDp = settings.searchBarSidePaddingDp,
                    maxDp = 48f,
                    onChange = { v -> onUpdate { it.copy(searchBarSidePaddingDp = v) } },
                )
                PaddingSliderRow(
                    title = "Search bar vertical padding",
                    subtitle = "Extra space above and below the search bar",
                    valueDp = settings.searchBarVerticalPaddingDp,
                    maxDp = 24f,
                    onChange = { v -> onUpdate { it.copy(searchBarVerticalPaddingDp = v) } },
                )

                SubMenuOptionRow(
                    title = "Google Search widget look",
                    subtitle = "Surface material, blur & gloss style of the search pill",
                    currentValueLabel = settings.searchBarLook.label,
                    onClick = { activeSubMenu = if (activeSubMenu == HomeSubMenu.SEARCH_LOOK) null else HomeSubMenu.SEARCH_LOOK },
                )
                AnimatedVisibility(
                    visible = activeSubMenu == HomeSubMenu.SEARCH_LOOK,
                    enter = fadeIn(M3ExpressiveMotion.fastEffects()) +
                        expandVertically(
                            animationSpec = M3ExpressiveMotion.defaultSpatial(),
                            expandFrom = Alignment.Top,
                        ) +
                        scaleIn(
                            initialScale = 0.94f,
                            transformOrigin = TransformOrigin(0.5f, 0f),
                            animationSpec = M3ExpressiveMotion.fastSpatial(),
                        ),
                    exit = fadeOut(M3ExpressiveMotion.fastEffects()) +
                        shrinkVertically(
                            animationSpec = M3ExpressiveMotion.fastSpatial(),
                            shrinkTowards = Alignment.Top,
                        ) +
                        scaleOut(
                            targetScale = 0.94f,
                            transformOrigin = TransformOrigin(0.5f, 0f),
                            animationSpec = M3ExpressiveMotion.fastSpatial(),
                        ),
                ) {
                    OptionSelectorCard(
                        title = "Google Search widget look",
                        subtitle = "Select search bar pill style",
                        options = SearchBarLook.entries,
                        selectedOption = settings.searchBarLook,
                        getLabel = { it.label },
                        getDescription = { it.description },
                        onSelect = { look ->
                            onUpdate {
                                it.copy(
                                    searchBarLook = look,
                                    searchBarCornerStyle = if (look == SearchBarLook.LIQUID_GLASS) {
                                        SearchBarCornerStyle.GLASS
                                    } else if (it.searchBarCornerStyle == SearchBarCornerStyle.GLASS) {
                                        SearchBarCornerStyle.PILL
                                    } else {
                                        it.searchBarCornerStyle
                                    },
                                )
                            }
                        },
                        onDismiss = { activeSubMenu = null },
                    )
                }

                SubMenuOptionRow(
                    title = "Search provider",
                    subtitle = "Search engine or application launched when tapping search",
                    currentValueLabel = settings.searchBarProvider.label,
                    onClick = { activeSubMenu = if (activeSubMenu == HomeSubMenu.SEARCH_PROVIDER) null else HomeSubMenu.SEARCH_PROVIDER },
                )
                AnimatedVisibility(
                    visible = activeSubMenu == HomeSubMenu.SEARCH_PROVIDER,
                    enter = fadeIn(M3ExpressiveMotion.fastEffects()) +
                        expandVertically(
                            animationSpec = M3ExpressiveMotion.defaultSpatial(),
                            expandFrom = Alignment.Top,
                        ) +
                        scaleIn(
                            initialScale = 0.94f,
                            transformOrigin = TransformOrigin(0.5f, 0f),
                            animationSpec = M3ExpressiveMotion.fastSpatial(),
                        ),
                    exit = fadeOut(M3ExpressiveMotion.fastEffects()) +
                        shrinkVertically(
                            animationSpec = M3ExpressiveMotion.fastSpatial(),
                            shrinkTowards = Alignment.Top,
                        ) +
                        scaleOut(
                            targetScale = 0.94f,
                            transformOrigin = TransformOrigin(0.5f, 0f),
                            animationSpec = M3ExpressiveMotion.fastSpatial(),
                        ),
                ) {
                    OptionSelectorCard(
                        title = "Search provider",
                        subtitle = "Choose search provider",
                        options = SearchBarProvider.entries,
                        selectedOption = settings.searchBarProvider,
                        getLabel = { it.label },
                        getDescription = { it.subtitle },
                        onSelect = { provider ->
                            // Leaving Pixel Search releases its widget.
                            if (provider != SearchBarProvider.PIXEL_SEARCH && settings.searchBarPixelWidgetId > 0) {
                                widgetController.deleteId(settings.searchBarPixelWidgetId)
                            }
                            onUpdate {
                                it.copy(
                                    searchBarProvider = provider,
                                    searchBarPixelWidgetId = if (provider == SearchBarProvider.PIXEL_SEARCH) it.searchBarPixelWidgetId else -1,
                                )
                            }
                        },
                        onDismiss = { activeSubMenu = null },
                    )
                }
                if (settings.searchBarProvider == SearchBarProvider.PIXEL_SEARCH) {
                    val ctx = LocalContext.current
                    // Re-check when settings come back to the foreground (e.g. after installing from Play).
                    val lifecycleOwner = androidx.lifecycle.compose.LocalLifecycleOwner.current
                    var pixelInstalled by remember { mutableStateOf(isPixelSearchInstalled(ctx)) }
                    DisposableEffect(lifecycleOwner) {
                        val observer = androidx.lifecycle.LifecycleEventObserver { _, event ->
                            if (event == androidx.lifecycle.Lifecycle.Event.ON_RESUME) {
                                pixelInstalled = isPixelSearchInstalled(ctx)
                            }
                        }
                        lifecycleOwner.lifecycle.addObserver(observer)
                        onDispose { lifecycleOwner.lifecycle.removeObserver(observer) }
                    }
                    if (!pixelInstalled) {
                        Text(
                            "Pixel Search isn't installed. Tapping the search bar will open the Play Store until it is.",
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                        )
                        FilledTonalButton(
                            onClick = { openPixelSearchStorePage(ctx) },
                            modifier = Modifier.fillMaxWidth(),
                        ) {
                            Icon(Icons.Default.Download, contentDescription = null, modifier = Modifier.size(18.dp))
                            Spacer(modifier = Modifier.width(8.dp))
                            Text("Download Pixel Search")
                        }
                    } else {
                        Text(
                            "Pixel Search is installed ✓",
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.primary,
                        )
                        val bindPixelWidget = rememberPixelSearchWidgetBinder(widgetController) { id ->
                            onUpdate { it.copy(searchBarPixelWidgetId = id) }
                        }
                        SwitchPreferenceRow(
                            title = "Use Pixel Search widget",
                            subtitle = "Show the Pixel Search app's own widget on Home instead of the launcher's search bar",
                            checked = settings.searchBarPixelWidgetId > 0,
                            onCheckedChange = { checked ->
                                if (checked) {
                                    bindPixelWidget()
                                } else {
                                    widgetController.deleteId(settings.searchBarPixelWidgetId)
                                    onUpdate { it.copy(searchBarPixelWidgetId = -1) }
                                }
                            },
                        )
                    }
                }

                SubMenuOptionRow(
                    title = "Search bar position",
                    subtitle = "Placement on the home screen layout",
                    currentValueLabel = settings.searchBarPlacement.label,
                    onClick = { activeSubMenu = if (activeSubMenu == HomeSubMenu.SEARCH_POSITION) null else HomeSubMenu.SEARCH_POSITION },
                )
                AnimatedVisibility(
                    visible = activeSubMenu == HomeSubMenu.SEARCH_POSITION,
                    enter = fadeIn(M3ExpressiveMotion.fastEffects()) +
                        expandVertically(
                            animationSpec = M3ExpressiveMotion.defaultSpatial(),
                            expandFrom = Alignment.Top,
                        ) +
                        scaleIn(
                            initialScale = 0.94f,
                            transformOrigin = TransformOrigin(0.5f, 0f),
                            animationSpec = M3ExpressiveMotion.fastSpatial(),
                        ),
                    exit = fadeOut(M3ExpressiveMotion.fastEffects()) +
                        shrinkVertically(
                            animationSpec = M3ExpressiveMotion.fastSpatial(),
                            shrinkTowards = Alignment.Top,
                        ) +
                        scaleOut(
                            targetScale = 0.94f,
                            transformOrigin = TransformOrigin(0.5f, 0f),
                            animationSpec = M3ExpressiveMotion.fastSpatial(),
                        ),
                ) {
                    OptionSelectorCard(
                        title = "Search bar position",
                        subtitle = "Choose search bar placement",
                        options = SearchBarPlacement.entries,
                        selectedOption = settings.searchBarPlacement,
                        getLabel = { placement ->
                            if (!isFoldableDevice && placement == SearchBarPlacement.ABOVE_DOCK) {
                                "Above dock"
                            } else {
                                placement.label
                            }
                        },
                        getDescription = { placement ->
                            if (!isFoldableDevice && placement == SearchBarPlacement.ABOVE_DOCK) {
                                "Classic bottom search bar above the dock"
                            } else {
                                placement.description
                            }
                        },
                        onSelect = { placement -> onUpdate { it.copy(searchBarPlacement = placement) } },
                        onDismiss = { activeSubMenu = null },
                    )
                }

                SubMenuOptionRow(
                    title = "Search bar shape & surface",
                    subtitle = "Corner roundness and border contour",
                    currentValueLabel = settings.searchBarCornerStyle.label,
                    onClick = { activeSubMenu = if (activeSubMenu == HomeSubMenu.SEARCH_STYLE) null else HomeSubMenu.SEARCH_STYLE },
                )
                AnimatedVisibility(
                    visible = activeSubMenu == HomeSubMenu.SEARCH_STYLE,
                    enter = fadeIn(M3ExpressiveMotion.fastEffects()) +
                        expandVertically(
                            animationSpec = M3ExpressiveMotion.defaultSpatial(),
                            expandFrom = Alignment.Top,
                        ) +
                        scaleIn(
                            initialScale = 0.94f,
                            transformOrigin = TransformOrigin(0.5f, 0f),
                            animationSpec = M3ExpressiveMotion.fastSpatial(),
                        ),
                    exit = fadeOut(M3ExpressiveMotion.fastEffects()) +
                        shrinkVertically(
                            animationSpec = M3ExpressiveMotion.fastSpatial(),
                            shrinkTowards = Alignment.Top,
                        ) +
                        scaleOut(
                            targetScale = 0.94f,
                            transformOrigin = TransformOrigin(0.5f, 0f),
                            animationSpec = M3ExpressiveMotion.fastSpatial(),
                        ),
                ) {
                    OptionSelectorCard(
                        title = "Search bar shape & surface",
                        subtitle = "Select corner shape",
                        options = SearchBarCornerStyle.entries,
                        selectedOption = settings.searchBarCornerStyle,
                        getLabel = { it.label },
                        getDescription = { "" },
                        onSelect = { style -> onUpdate { it.copy(searchBarCornerStyle = style) } },
                        onDismiss = { activeSubMenu = null },
                    )
                }

                SwitchPreferenceRow(
                    title = "Gemini / Voice button",
                    subtitle = "Show microphone shortcut to invoke Gemini / Voice Assistant",
                    checked = settings.showSearchVoice,
                    onCheckedChange = { checked -> onUpdate { it.copy(showSearchVoice = checked) } },
                )
                SwitchPreferenceRow(
                    title = "Google Lens button",
                    subtitle = "Show Lens camera shortcut next to the microphone",
                    checked = settings.showSearchLens,
                    onCheckedChange = { checked -> onUpdate { it.copy(showSearchLens = checked) } },
                )
                if (isFoldableDevice) {
                    SwitchPreferenceRow(
                        title = "App Pair quick button",
                        subtitle = "Show foldable split-screen shortcut inside the search bar",
                        checked = settings.showSearchAppPair,
                        onCheckedChange = { checked -> onUpdate { it.copy(showSearchAppPair = checked) } },
                    )
                }
            }
        }

        SettingsCategoryCard(title = "Display Elements", icon = Icons.Default.Apps) {
            SwitchPreferenceRow(
                title = "Page indicator dots",
                subtitle = "Show dots below multi-page home screens",
                checked = settings.showPageIndicator,
                onCheckedChange = { checked -> onUpdate { it.copy(showPageIndicator = checked) } },
            )
            SwitchPreferenceRow(
                title = "Show icon labels",
                subtitle = "Display app titles underneath home screen icons",
                checked = settings.showLabels,
                onCheckedChange = { checked -> onUpdate { it.copy(showLabels = checked) } },
            )
        }

        SettingsCategoryCard(
            title = "Animations & Wallpaper",
            icon = Icons.Default.Palette,
            subMenu = true,
            summary = "Page swipe, app opening, wallpaper depth & shadow",
        ) {
            SubMenuOptionRow(
                title = "Page swipe animation",
                subtitle = "Transition motion when scrolling multi-page home screens",
                currentValueLabel = settings.homeSwipeAnimation.label,
                onClick = { activeSubMenu = if (activeSubMenu == HomeSubMenu.PAGE_SWIPE_ANIM) null else HomeSubMenu.PAGE_SWIPE_ANIM },
            )
            AnimatedVisibility(
                visible = activeSubMenu == HomeSubMenu.PAGE_SWIPE_ANIM,
                enter = fadeIn(M3ExpressiveMotion.fastEffects()) +
                    expandVertically(
                        animationSpec = M3ExpressiveMotion.defaultSpatial(),
                        expandFrom = Alignment.Top,
                    ) +
                    scaleIn(
                        initialScale = 0.94f,
                        transformOrigin = TransformOrigin(0.5f, 0f),
                        animationSpec = M3ExpressiveMotion.fastSpatial(),
                    ),
                exit = fadeOut(M3ExpressiveMotion.fastEffects()) +
                    shrinkVertically(
                        animationSpec = M3ExpressiveMotion.fastSpatial(),
                        shrinkTowards = Alignment.Top,
                    ) +
                    scaleOut(
                        targetScale = 0.94f,
                        transformOrigin = TransformOrigin(0.5f, 0f),
                        animationSpec = M3ExpressiveMotion.fastSpatial(),
                    ),
            ) {
                OptionSelectorCard(
                    title = "Page swipe animation",
                    subtitle = "Select page scroll transition effect",
                    options = HomeSwipeAnimation.entries,
                    selectedOption = settings.homeSwipeAnimation,
                    getLabel = { it.label },
                    getDescription = { it.description },
                    onSelect = { anim -> onUpdate { it.copy(homeSwipeAnimation = anim) } },
                    onDismiss = { activeSubMenu = null },
                )
            }

            SubMenuOptionRow(
                title = "App opening animation",
                subtitle = "Transition motion when launching apps from Home or Drawer",
                currentValueLabel = settings.appOpenAnimation.label,
                onClick = { activeSubMenu = if (activeSubMenu == HomeSubMenu.APP_OPEN_ANIM) null else HomeSubMenu.APP_OPEN_ANIM },
            )
            AnimatedVisibility(
                visible = activeSubMenu == HomeSubMenu.APP_OPEN_ANIM,
                enter = fadeIn(M3ExpressiveMotion.fastEffects()) +
                    expandVertically(
                        animationSpec = M3ExpressiveMotion.defaultSpatial(),
                        expandFrom = Alignment.Top,
                    ) +
                    scaleIn(
                        initialScale = 0.94f,
                        transformOrigin = TransformOrigin(0.5f, 0f),
                        animationSpec = M3ExpressiveMotion.fastSpatial(),
                    ),
                exit = fadeOut(M3ExpressiveMotion.fastEffects()) +
                    shrinkVertically(
                        animationSpec = M3ExpressiveMotion.fastSpatial(),
                        shrinkTowards = Alignment.Top,
                    ) +
                    scaleOut(
                        targetScale = 0.94f,
                        transformOrigin = TransformOrigin(0.5f, 0f),
                        animationSpec = M3ExpressiveMotion.fastSpatial(),
                    ),
            ) {
                OptionSelectorCard(
                    title = "App opening animation",
                    subtitle = "Select app launch animation",
                    options = AppOpenAnimation.entries,
                    selectedOption = settings.appOpenAnimation,
                    getLabel = { it.label },
                    getDescription = { it.description },
                    onSelect = { anim -> onUpdate { it.copy(appOpenAnimation = anim) } },
                    onDismiss = { activeSubMenu = null },
                )
            }

            SwitchPreferenceRow(
                title = "Wallpaper depth effect",
                subtitle = "Subtle parallax shift and depth zoom when swiping pages or opening overlays",
                checked = settings.wallpaperDepthEffect,
                onCheckedChange = { checked -> onUpdate { it.copy(wallpaperDepthEffect = checked) } },
            )
            SwitchPreferenceRow(
                title = "Top wallpaper shadow",
                subtitle = "Smooth dark gradient at the top so the status bar stays readable",
                checked = settings.wallpaperTopShadow,
                onCheckedChange = { checked -> onUpdate { it.copy(wallpaperTopShadow = checked) } },
            )
            if (settings.wallpaperTopShadow) {
                Column {
                    Text(
                        text = "Top shadow intensity: ${(settings.wallpaperTopShadowStrength * 100).roundToInt()}%",
                        style = MaterialTheme.typography.bodyMedium,
                    )
                    Slider(
                        value = settings.wallpaperTopShadowStrength,
                        onValueChange = { value -> onUpdate { it.copy(wallpaperTopShadowStrength = value) } },
                        valueRange = 0.15f..0.85f,
                    )
                }
            }
        }

        SettingsCategoryCard(
            title = "Home Long-Press Popup Menu",
            icon = Icons.Default.Info,
            subMenu = true,
            summary = "Menu items & opening animation",
        ) {
            SwitchPreferenceRow(
                title = "Wallpaper & style",
                subtitle = "Quick shortcut to change system wallpaper",
                checked = settings.popupShowWallpaper,
                onCheckedChange = { checked -> onUpdate { it.copy(popupShowWallpaper = checked) } },
            )
            SwitchPreferenceRow(
                title = "Widgets",
                subtitle = "Open the drag-and-drop Widget Drawer",
                checked = settings.popupShowWidgets,
                onCheckedChange = { checked -> onUpdate { it.copy(popupShowWidgets = checked) } },
            )
            SwitchPreferenceRow(
                title = "Home settings",
                subtitle = "Open LauncherMaterialPlus settings (always shown if all other items are hidden)",
                checked = settings.popupShowHomeSettings,
                onCheckedChange = { checked -> onUpdate { it.copy(popupShowHomeSettings = checked) } },
            )
            SwitchPreferenceRow(
                title = "App drawer",
                subtitle = "Add a quick App Drawer shortcut to the popup menu",
                checked = settings.popupShowAppDrawer,
                onCheckedChange = { checked -> onUpdate { it.copy(popupShowAppDrawer = checked) } },
            )
            if (isFoldableDevice) {
                SwitchPreferenceRow(
                    title = "Foldable settings",
                    subtitle = "Jump directly to foldable screen layout & transition settings",
                    checked = settings.popupShowFoldableSettings,
                    onCheckedChange = { checked -> onUpdate { it.copy(popupShowFoldableSettings = checked) } },
                )
            }
            SwitchPreferenceRow(
                title = "Lock / Unlock layout",
                subtitle = "Quickly toggle desktop layout lock from the home popup",
                checked = settings.popupShowLockLayout,
                onCheckedChange = { checked -> onUpdate { it.copy(popupShowLockLayout = checked) } },
            )

            NotificationPreviewSettings(settings = settings, onUpdate = onUpdate)

            SubMenuOptionRow(
                title = "Long-press popup menu animation",
                subtitle = "Opening motion when long-pressing an empty spot on Home",
                currentValueLabel = settings.popupMenuAnimation.label,
                onClick = { activeSubMenu = if (activeSubMenu == HomeSubMenu.POPUP_ANIM) null else HomeSubMenu.POPUP_ANIM },
            )
            AnimatedVisibility(
                visible = activeSubMenu == HomeSubMenu.POPUP_ANIM,
                enter = fadeIn(M3ExpressiveMotion.fastEffects()) +
                    expandVertically(
                        animationSpec = M3ExpressiveMotion.defaultSpatial(),
                        expandFrom = Alignment.Top,
                    ) +
                    scaleIn(
                        initialScale = 0.94f,
                        transformOrigin = TransformOrigin(0.5f, 0f),
                        animationSpec = M3ExpressiveMotion.fastSpatial(),
                    ),
                exit = fadeOut(M3ExpressiveMotion.fastEffects()) +
                    shrinkVertically(
                        animationSpec = M3ExpressiveMotion.fastSpatial(),
                        shrinkTowards = Alignment.Top,
                    ) +
                    scaleOut(
                        targetScale = 0.94f,
                        transformOrigin = TransformOrigin(0.5f, 0f),
                        animationSpec = M3ExpressiveMotion.fastSpatial(),
                    ),
            ) {
                OptionSelectorCard(
                    title = "Long-press popup menu animation",
                    subtitle = "Select popup opening animation",
                    options = PopupMenuAnimation.entries,
                    selectedOption = settings.popupMenuAnimation,
                    getLabel = { it.label },
                    getDescription = { it.description },
                    onSelect = { anim -> onUpdate { it.copy(popupMenuAnimation = anim) } },
                    onDismiss = { activeSubMenu = null },
                )
            }
        }

        SettingsCategoryCard(title = "Folder Display Options", icon = Icons.Default.Apps) {
            SubMenuOptionRow(
                title = "Folder popup display mode",
                subtitle = "Choose how open home screen folders display their apps",
                currentValueLabel = settings.folderPopupMode.label,
                onClick = { activeSubMenu = if (activeSubMenu == HomeSubMenu.FOLDER_MODE) null else HomeSubMenu.FOLDER_MODE },
            )
            AnimatedVisibility(
                visible = activeSubMenu == HomeSubMenu.FOLDER_MODE,
                enter = fadeIn(M3ExpressiveMotion.fastEffects()) +
                    expandVertically(
                        animationSpec = M3ExpressiveMotion.defaultSpatial(),
                        expandFrom = Alignment.Top,
                    ) +
                    scaleIn(
                        initialScale = 0.94f,
                        transformOrigin = TransformOrigin(0.5f, 0f),
                        animationSpec = M3ExpressiveMotion.fastSpatial(),
                    ),
                exit = fadeOut(M3ExpressiveMotion.fastEffects()) +
                    shrinkVertically(
                        animationSpec = M3ExpressiveMotion.fastSpatial(),
                        shrinkTowards = Alignment.Top,
                    ) +
                    scaleOut(
                        targetScale = 0.94f,
                        transformOrigin = TransformOrigin(0.5f, 0f),
                        animationSpec = M3ExpressiveMotion.fastSpatial(),
                    ),
            ) {
                OptionSelectorCard(
                    title = "Folder popup display mode",
                    subtitle = "Select folder layout mode",
                    options = FolderPopupMode.entries,
                    selectedOption = settings.folderPopupMode,
                    getLabel = { it.label },
                    getDescription = { it.description },
                    onSelect = { mode -> onUpdate { it.copy(folderPopupMode = mode) } },
                    onDismiss = { activeSubMenu = null },
                )
            }

            SwitchPreferenceRow(
                title = "Auto-size open folders",
                subtitle = "The folder card's columns follow how many apps it holds (2 for up to 4, 3 up to 9)",
                checked = settings.folderAutoSize,
                onCheckedChange = { checked -> onUpdate { it.copy(folderAutoSize = checked) } },
            )

            SubMenuOptionRow(
                title = "Folder opening animation",
                subtitle = "Transition animation when tapping to open a folder",
                currentValueLabel = settings.folderOpenAnimation.label,
                onClick = { activeSubMenu = if (activeSubMenu == HomeSubMenu.FOLDER_OPEN_ANIM) null else HomeSubMenu.FOLDER_OPEN_ANIM },
            )
            AnimatedVisibility(
                visible = activeSubMenu == HomeSubMenu.FOLDER_OPEN_ANIM,
                enter = fadeIn(M3ExpressiveMotion.fastEffects()) +
                    expandVertically(
                        animationSpec = M3ExpressiveMotion.defaultSpatial(),
                        expandFrom = Alignment.Top,
                    ) +
                    scaleIn(
                        initialScale = 0.94f,
                        transformOrigin = TransformOrigin(0.5f, 0f),
                        animationSpec = M3ExpressiveMotion.fastSpatial(),
                    ),
                exit = fadeOut(M3ExpressiveMotion.fastEffects()) +
                    shrinkVertically(
                        animationSpec = M3ExpressiveMotion.fastSpatial(),
                        shrinkTowards = Alignment.Top,
                    ) +
                    scaleOut(
                        targetScale = 0.94f,
                        transformOrigin = TransformOrigin(0.5f, 0f),
                        animationSpec = M3ExpressiveMotion.fastSpatial(),
                    ),
            ) {
                OptionSelectorCard(
                    title = "Folder opening animation",
                    subtitle = "Select folder open transition effect",
                    options = FolderOpenAnimation.entries,
                    selectedOption = settings.folderOpenAnimation,
                    getLabel = { it.label },
                    getDescription = { it.description },
                    onSelect = { anim -> onUpdate { it.copy(folderOpenAnimation = anim) } },
                    onDismiss = { activeSubMenu = null },
                )
            }
        }

        val customIconCount = (settings.customAppLabels.keys + settings.customAppIcons.keys).size
        if (customIconCount > 0) {
            OutlinedButton(
                onClick = {
                    onUpdate {
                        it.copy(
                            customAppLabels = emptyMap(),
                            customAppIcons = emptyMap(),
                        )
                    }
                },
                modifier = Modifier.fillMaxWidth(),
            ) {
                Text("Reset customized icons & labels ($customIconCount)")
            }
        }
    }
}


@Composable
private fun HomeScreenGridSizeCard(
    settings: LauncherSettings,
    isFoldableDevice: Boolean,
    isLargeScreen: Boolean,
    onUpdate: ((LauncherSettings) -> LauncherSettings) -> Unit,
) {
    val unfoldedMirrorsCover = settings.homeLayout == FoldHomeLayout.MIRROR
    var editingUnfolded by remember(isFoldableDevice, isLargeScreen, unfoldedMirrorsCover) {
        mutableStateOf(isFoldableDevice && isLargeScreen && !unfoldedMirrorsCover)
    }
    val useUnfolded = isFoldableDevice && editingUnfolded && !unfoldedMirrorsCover
    val activeCols = (if (useUnfolded) settings.unfoldedColumns else settings.coverColumns).coerceIn(3, 6)
    val activeRows = (if (useUnfolded) settings.unfoldedRows else settings.coverRows).coerceIn(4, 10)
    val cs = MaterialTheme.colorScheme
    val unfoldedTabLabel = when (settings.homeLayout) {
        FoldHomeLayout.PAGES, FoldHomeLayout.INDEPENDENT -> "Unfolded (per page)"
        FoldHomeLayout.EXPAND -> "Unfolded (per half)"
        FoldHomeLayout.MIRROR -> "Unfolded"
    }

    SettingsCategoryCard(
        title = "Home Screen Grid",
        icon = Icons.Rounded.GridView,
        summary = "${activeCols}×${activeRows} • ${activeCols * activeRows} spots per page",
    ) {
        if (isFoldableDevice && !unfoldedMirrorsCover) {
            SettingsSegmentedTrack(
                options = listOf(false, true),
                selected = editingUnfolded,
                label = { unfolded -> if (unfolded) unfoldedTabLabel else "Cover" },
                onPick = { editingUnfolded = it },
            )
        } else if (isFoldableDevice) {
            Text(
                text = "Unfolded layout is set to \"Same as cover\", so both screens share this grid.",
                style = MaterialTheme.typography.bodySmall,
                color = cs.onSurfaceVariant,
            )
        }

        // Live miniature grid preview
        Surface(
            shape = RoundedCornerShape(18.dp),
            color = cs.surfaceContainerHigh,
            modifier = Modifier.fillMaxWidth(),
        ) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 24.dp, vertical = 14.dp),
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.spacedBy(8.dp),
            ) {
                val previewTileH = if (activeRows >= 8) 8.dp else 11.dp
                val previewRowGap = if (activeRows >= 8) 3.5.dp else 5.dp
                Column(
                    verticalArrangement = Arrangement.spacedBy(previewRowGap),
                    horizontalAlignment = Alignment.CenterHorizontally,
                ) {
                    repeat(activeRows) { row ->
                        Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                            repeat(activeCols) { col ->
                                val isFeatured = row == 0 && col < 2
                                Box(
                                    modifier = Modifier
                                        .size(width = 18.dp, height = previewTileH)
                                        .clip(RoundedCornerShape(3.dp))
                                        .background(
                                            if (isFeatured) {
                                                cs.primary.copy(alpha = 0.85f)
                                            } else {
                                                cs.primary.copy(alpha = 0.28f)
                                            },
                                        ),
                                )
                            }
                        }
                    }
                }
                Text(
                    text = "$activeCols columns × $activeRows rows · ${activeCols * activeRows} spots per page",
                    style = MaterialTheme.typography.labelSmall,
                    color = cs.onSurfaceVariant,
                )
            }
        }

        Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Text("Columns", style = MaterialTheme.typography.bodyMedium, fontWeight = FontWeight.Medium)
                Text(
                    "$activeCols",
                    style = MaterialTheme.typography.labelLarge,
                    fontFamily = FontFamily.Monospace,
                    color = cs.primary,
                    fontWeight = FontWeight.Bold,
                )
            }
            SettingsSegmentedTrack(
                options = listOf(3, 4, 5, 6),
                selected = activeCols,
                label = { "$it" },
                onPick = { cols ->
                    onUpdate { cur ->
                        if (useUnfolded) cur.withUnfoldedGrid(newColumns = cols)
                        else cur.withCoverGrid(newColumns = cols)
                    }
                },
            )
        }

        Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Text("Rows", style = MaterialTheme.typography.bodyMedium, fontWeight = FontWeight.Medium)
                Text(
                    "$activeRows",
                    style = MaterialTheme.typography.labelLarge,
                    fontFamily = FontFamily.Monospace,
                    color = cs.primary,
                    fontWeight = FontWeight.Bold,
                )
            }
            SettingsSegmentedTrack(
                options = listOf(4, 5, 6, 7, 8, 9, 10),
                selected = activeRows,
                label = { "$it" },
                onPick = { rows ->
                    onUpdate { cur ->
                        if (useUnfolded) cur.withUnfoldedGrid(newRows = rows)
                        else cur.withCoverGrid(newRows = rows)
                    }
                },
            )
        }
    }
}


@Composable
private fun DockSettingsContent(
    settings: LauncherSettings,
    isFoldableDevice: Boolean,
    onUpdate: ((LauncherSettings) -> LauncherSettings) -> Unit,
) {
    Column(
        modifier = Modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(20.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp),
    ) {
        SwitchPreferenceRow(
            title = "Show dock",
            subtitle = if (isFoldableDevice) {
                "Keep favorite apps anchored at the bottom (or side when unfolded)"
            } else {
                "Keep favorite apps anchored at the bottom of your home screen"
            },
            checked = settings.showDock,
            onCheckedChange = { checked -> onUpdate { it.copy(showDock = checked) } },
        )
        Text(
            "Dock icon size: ${(settings.dockIconScale * 100).roundToInt()}%",
            style = MaterialTheme.typography.bodyMedium,
        )
        Slider(
            value = settings.dockIconScale,
            onValueChange = { v -> onUpdate { it.copy(dockIconScale = (v * 20f).roundToInt() / 20f) } },
            valueRange = 0.8f..1.3f,
            steps = 9,
        )
        PaddingSliderRow(
            title = "Dock side padding",
            subtitle = "Space between the dock and the screen edges",
            valueDp = settings.dockSidePaddingDp,
            maxDp = 48f,
            onChange = { v -> onUpdate { it.copy(dockSidePaddingDp = v) } },
        )
        PaddingSliderRow(
            title = "Dock vertical padding",
            subtitle = "Extra space above and below the dock icons",
            valueDp = settings.dockVerticalPaddingDp,
            maxDp = 16f,
            onChange = { v -> onUpdate { it.copy(dockVerticalPaddingDp = v) } },
        )
        SettingsCategoryCard(
            title = "Dock Background",
            icon = Icons.Default.Palette,
            subMenu = true,
            summary = if (settings.showDockBackground || settings.dockSurfaceStyle != SurfaceStyleOption.MATCH_THEME) {
                "${settings.dockSurfaceStyle.label} • color & opacity"
            } else {
                "No background panel"
            },
        ) {
        SwitchPreferenceRow(
            title = "Dock background panel",
            subtitle = "Show a styled backdrop behind dock icons",
            checked = settings.showDockBackground || settings.dockSurfaceStyle != SurfaceStyleOption.MATCH_THEME,
            onCheckedChange = { checked ->
                onUpdate {
                    it.copy(
                        showDockBackground = checked,
                        dockSurfaceStyle = if (checked && it.dockSurfaceStyle == SurfaceStyleOption.TRANSPARENT) {
                            SurfaceStyleOption.MATCH_THEME
                        } else if (!checked) {
                            SurfaceStyleOption.TRANSPARENT
                        } else {
                            it.dockSurfaceStyle
                        },
                    )
                }
            },
        )
        SurfaceAppearanceSection(
            sectionTitle = "Dock background style & color",
            selectedStyle = settings.dockSurfaceStyle,
            selectedTint = settings.dockBackgroundColor,
            alpha = settings.dockBackgroundAlpha,
            alphaRange = 0.15f..1f,
            onSelectStyle = { style ->
                onUpdate {
                    it.copy(
                        dockSurfaceStyle = style,
                        showDockBackground = style != SurfaceStyleOption.TRANSPARENT,
                    )
                }
            },
            onSelectTint = { tint ->
                onUpdate {
                    it.copy(
                        dockBackgroundColor = tint,
                        showDockBackground = if (tint != SurfaceTintOption.THEME_SURFACE) true else it.showDockBackground,
                        dockSurfaceStyle = if (tint != SurfaceTintOption.THEME_SURFACE && it.dockSurfaceStyle == SurfaceStyleOption.TRANSPARENT) {
                            SurfaceStyleOption.SOLID
                        } else {
                            it.dockSurfaceStyle
                        },
                    )
                }
            },
            onAlphaChange = { value ->
                onUpdate { it.copy(dockBackgroundAlpha = value) }
            },
        )
        } // Dock Background
        HorizontalDivider()
        Column {
            Text(
                text = if (isFoldableDevice) "Cover dock icon slots: ${settings.coverDockSlots}" else "Dock icon slots: ${settings.coverDockSlots}",
                style = MaterialTheme.typography.bodyMedium,
            )
            Slider(
                value = settings.coverDockSlots.toFloat(),
                onValueChange = { value -> onUpdate { it.copy(coverDockSlots = value.roundToInt()) } },
                valueRange = 3f..7f,
                steps = 3,
            )
            if (isFoldableDevice) {
                Text(
                    text = "Extra pinned dock icons beyond ${settings.coverDockSlots} are hidden on the cover screen and restored on unfold.",
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
            }
        }
    }
}

/** Padding slider in 2 dp steps (Dock and Home Search Bar padding). */
@Composable
private fun PaddingSliderRow(
    title: String,
    subtitle: String,
    valueDp: Float,
    maxDp: Float,
    onChange: (Float) -> Unit,
) {
    Column {
        Text(
            text = "$title: ${valueDp.roundToInt()} dp",
            style = MaterialTheme.typography.bodyMedium,
        )
        Text(
            text = subtitle,
            style = MaterialTheme.typography.bodySmall,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
        )
        Slider(
            value = valueDp.coerceIn(0f, maxDp),
            onValueChange = { v -> onChange(((v / 2f).roundToInt() * 2f).coerceIn(0f, maxDp)) },
            valueRange = 0f..maxDp,
            steps = (maxDp / 2f).roundToInt() - 1,
        )
    }
}

@Composable
private fun AppDrawerSettingsContent(
    settings: LauncherSettings,
    allApps: List<AppInfo>,
    isFoldableDevice: Boolean,
    onUpdate: ((LauncherSettings) -> LauncherSettings) -> Unit,
) {
    val appMap = remember(allApps) { allApps.associateBy { it.packageName } }
    Column(
        modifier = Modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(20.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp),
    ) {
        SurfaceAppearanceSection(
            sectionTitle = "App drawer background style & color",
            selectedStyle = settings.drawerSurfaceStyle,
            selectedTint = settings.drawerBackgroundColor,
            alpha = settings.drawerBackgroundAlpha,
            alphaRange = 0.05f..1f,
            onSelectStyle = { style -> onUpdate { it.copy(drawerSurfaceStyle = style) } },
            onSelectTint = { tint -> onUpdate { it.copy(drawerBackgroundColor = tint) } },
            onAlphaChange = { value -> onUpdate { it.copy(drawerBackgroundAlpha = value) } },
        )
        HorizontalDivider()
        SwitchPreferenceRow(
            title = "Use app drawer",
            subtitle = if (settings.appDrawerEnabled) {
                "Turn off to put every app on Home pages instead (no drawer). Search still works."
            } else {
                "Off: all apps live on Home pages; new apps are added to the last page. Turning it back on restores your previous Home layout."
            },
            checked = settings.appDrawerEnabled,
            onCheckedChange = { checked -> onUpdate { it.copy(appDrawerEnabled = checked) } },
        )
        SwitchPreferenceRow(
            title = "Categorize apps by type",
            subtitle = if (settings.drawerCategorized) {
                "Chips at the top of the drawer filter by Games, Social, Entertainment, Productivity, Utilities and more. Search still covers every app."
            } else {
                "Group the drawer by app type (Games, Productivity, Entertainment, Utilities…) using the category each app declares"
            },
            checked = settings.drawerCategorized,
            onCheckedChange = { checked -> onUpdate { it.copy(drawerCategorized = checked) } },
        )
        Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
            Text(
                text = "Drawer order",
                style = MaterialTheme.typography.titleSmall,
                fontWeight = FontWeight.Medium,
            )
            Text(
                text = if (settings.drawerSortMode == com.rafyvitto.MotoFoldcher.fold.DrawerSortMode.CUSTOM) {
                    "Your own order. Change it from the drawer's ⋮ menu → Arrange apps & folders; new apps go at the end."
                } else {
                    "Alphabetical. Drawer folders: long-press an app → Add to drawer folder. Arrange by hand from the drawer's ⋮ menu."
                },
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
            )
            ExpressiveConnectedButtonGroup(
                items = com.rafyvitto.MotoFoldcher.fold.DrawerSortMode.entries.map {
                    ExpressiveButtonGroupItem(it, it.label)
                },
                selectedValue = settings.drawerSortMode,
                onSelect = { mode -> onUpdate { it.copy(drawerSortMode = mode) } },
            )
        }
        SettingsCategoryCard(
            title = "Scrolling & Search",
            icon = Icons.Default.Search,
            subMenu = true,
            summary = "Suggestions, A–Z scroller, scroll bar, remember position, search bar position",
        ) {
        SwitchPreferenceRow(
            title = "App suggestions",
            subtitle = "Show recent and suggested apps at the top of the drawer",
            checked = settings.drawerShowSuggestions,
            onCheckedChange = { checked -> onUpdate { it.copy(drawerShowSuggestions = checked) } },
        )
        SwitchPreferenceRow(
            title = "A–Z fast scroller",
            subtitle = "Show alphabetical scrubber rail along the right edge",
            checked = settings.drawerShowFastScroller,
            onCheckedChange = { checked -> onUpdate { it.copy(drawerShowFastScroller = checked) } },
        )
        SwitchPreferenceRow(
            title = "Scroll bar",
            subtitle = if (settings.drawerShowFastScroller) {
                "Thin draggable scroll bar on the right edge (shown when the A–Z scroller is off)"
            } else {
                "Thin draggable scroll bar on the right edge of the app list"
            },
            checked = settings.drawerShowScrollBar,
            onCheckedChange = { checked -> onUpdate { it.copy(drawerShowScrollBar = checked) } },
        )
        SwitchPreferenceRow(
            title = "Remember scroll position",
            subtitle = "Reopen the drawer where you left it instead of at the top",
            checked = settings.drawerRememberScroll,
            onCheckedChange = { checked -> onUpdate { it.copy(drawerRememberScroll = checked) } },
        )
        SwitchPreferenceRow(
            title = "Search bar at bottom",
            subtitle = "Place drawer search field within thumb reach",
            checked = settings.drawerSearchAtBottom,
            onCheckedChange = { checked -> onUpdate { it.copy(drawerSearchAtBottom = checked) } },
        )
        } // Scrolling & Search
        SettingsCategoryCard(
            title = "Icons & Animation",
            icon = Icons.Default.Apps,
            subMenu = true,
            summary = "Icon size ${(settings.drawerIconScale * 100).roundToInt()}% • ${settings.drawerTransitionAnimation.label}",
        ) {
        Text(
            "Drawer icon size: ${(settings.drawerIconScale * 100).roundToInt()}%",
            style = MaterialTheme.typography.bodyMedium,
        )
        Slider(
            value = settings.drawerIconScale,
            onValueChange = { v -> onUpdate { it.copy(drawerIconScale = (v * 20f).roundToInt() / 20f) } },
            valueRange = 0.8f..1.3f,
            steps = 9,
        )
        var showDrawerAnimPicker by remember { mutableStateOf(false) }
        SubMenuOptionRow(
            title = "App drawer transition animation",
            subtitle = "Transition effect when opening or closing the App Drawer",
            currentValueLabel = settings.drawerTransitionAnimation.label,
            onClick = { showDrawerAnimPicker = !showDrawerAnimPicker },
        )
        if (showDrawerAnimPicker) {
            OptionSelectorCard(
                title = "App drawer transition animation",
                subtitle = "Select drawer transition scheme",
                options = DrawerTransitionAnimation.entries,
                selectedOption = settings.drawerTransitionAnimation,
                getLabel = { it.label },
                getDescription = { it.description },
                onSelect = { anim -> onUpdate { it.copy(drawerTransitionAnimation = anim) } },
                onDismiss = { showDrawerAnimPicker = false },
            )
        }
        } // Icons & Animation (unfolded columns / two-pages rows live in Foldable screen settings)

        HorizontalDivider()
        Text(
            text = "Hidden apps (${settings.hiddenPackages.size})",
            style = MaterialTheme.typography.titleMedium,
            fontWeight = FontWeight.Bold,
        )
        if (settings.hiddenPackages.isEmpty()) {
            Text(
                text = "Long-press any app in the drawer and tap \"Hide from drawer\" to hide it.",
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
            )
        } else {
            settings.hiddenPackages.forEach { pkg ->
                val item = appMap[pkg]
                val iconBmp = rememberAppIconBitmap(pkg)
                Surface(
                    shape = RoundedCornerShape(14.dp),
                    color = MaterialTheme.colorScheme.surfaceContainerLow,
                    modifier = Modifier.fillMaxWidth(),
                ) {
                    Row(
                        modifier = Modifier.padding(horizontal = 12.dp, vertical = 10.dp),
                        verticalAlignment = Alignment.CenterVertically,
                    ) {
                        if (iconBmp != null) {
                            Image(
                                bitmap = iconBmp,
                                contentDescription = item?.label ?: pkg,
                                modifier = Modifier.size(32.dp),
                            )
                            Spacer(modifier = Modifier.width(10.dp))
                        }
                        Text(
                            text = item?.label ?: pkg,
                            modifier = Modifier.weight(1f),
                            style = MaterialTheme.typography.bodyMedium,
                        )
                        FilledTonalButton(
                            onClick = {
                                onUpdate { cur -> cur.copy(hiddenPackages = cur.hiddenPackages - pkg) }
                            },
                        ) {
                            Icon(Icons.Default.Visibility, contentDescription = null, modifier = Modifier.size(16.dp))
                            Spacer(modifier = Modifier.width(4.dp))
                            Text("Show")
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun GesturesAndAppPairContent(
    settings: LauncherSettings,
    allApps: List<AppInfo>,
    isFoldableDevice: Boolean,
    onUpdate: ((LauncherSettings) -> LauncherSettings) -> Unit,
) {
    val appMap = remember(allApps) { allApps.associateBy { it.packageName } }
    Column(
        modifier = Modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(20.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp),
    ) {
        Text("Gesture behavior", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
        var activeSubMenu by remember { mutableStateOf<HomeSubMenu?>(null) }

        SubMenuOptionRow(
            title = "1-Finger swipe up action",
            subtitle = "Swipe up with 1 finger from the home screen",
            currentValueLabel = settings.swipeUpAction.label,
            onClick = { activeSubMenu = if (activeSubMenu == HomeSubMenu.SWIPE_UP) null else HomeSubMenu.SWIPE_UP },
        )
        AnimatedVisibility(
            visible = activeSubMenu == HomeSubMenu.SWIPE_UP,
            enter = fadeIn(M3ExpressiveMotion.fastEffects()) + expandVertically(animationSpec = M3ExpressiveMotion.defaultSpatial(), expandFrom = Alignment.Top) + scaleIn(initialScale = 0.94f, transformOrigin = TransformOrigin(0.5f, 0f), animationSpec = M3ExpressiveMotion.fastSpatial()),
            exit = fadeOut(M3ExpressiveMotion.fastEffects()) + shrinkVertically(animationSpec = M3ExpressiveMotion.fastSpatial(), shrinkTowards = Alignment.Top) + scaleOut(targetScale = 0.94f, transformOrigin = TransformOrigin(0.5f, 0f), animationSpec = M3ExpressiveMotion.fastSpatial()),
        ) {
            OptionSelectorCard(
                title = "1-Finger swipe up action",
                subtitle = "Choose 1-finger swipe up action",
                options = SwipeUpAction.entries.filter {
                    (isFoldableDevice || it != SwipeUpAction.APP_PAIR) &&
                        (BuildConfig.ENABLE_ACCESSIBILITY_FEATURES || it != SwipeUpAction.LOCK_SCREEN)
                },
                selectedOption = settings.swipeUpAction,
                getLabel = { it.label },
                getDescription = { "" },
                onSelect = { action -> onUpdate { it.copy(swipeUpAction = action) } },
                onDismiss = { activeSubMenu = null },
            )
        }

        SubMenuOptionRow(
            title = "2-Finger swipe up action",
            subtitle = "Swipe up with 2 fingers across the home screen",
            currentValueLabel = settings.twoFingerSwipeUpAction.label,
            onClick = { activeSubMenu = if (activeSubMenu == HomeSubMenu.TWO_FINGER_SWIPE_UP) null else HomeSubMenu.TWO_FINGER_SWIPE_UP },
        )
        AnimatedVisibility(
            visible = activeSubMenu == HomeSubMenu.TWO_FINGER_SWIPE_UP,
            enter = fadeIn(M3ExpressiveMotion.fastEffects()) + expandVertically(animationSpec = M3ExpressiveMotion.defaultSpatial(), expandFrom = Alignment.Top) + scaleIn(initialScale = 0.94f, transformOrigin = TransformOrigin(0.5f, 0f), animationSpec = M3ExpressiveMotion.fastSpatial()),
            exit = fadeOut(M3ExpressiveMotion.fastEffects()) + shrinkVertically(animationSpec = M3ExpressiveMotion.fastSpatial(), shrinkTowards = Alignment.Top) + scaleOut(targetScale = 0.94f, transformOrigin = TransformOrigin(0.5f, 0f), animationSpec = M3ExpressiveMotion.fastSpatial()),
        ) {
            OptionSelectorCard(
                title = "2-Finger swipe up action",
                subtitle = "Choose 2-finger swipe up action",
                options = SwipeUpAction.entries.filter {
                    (isFoldableDevice || it != SwipeUpAction.APP_PAIR) &&
                        (BuildConfig.ENABLE_ACCESSIBILITY_FEATURES || it != SwipeUpAction.LOCK_SCREEN)
                },
                selectedOption = settings.twoFingerSwipeUpAction,
                getLabel = { it.label },
                getDescription = { "" },
                onSelect = { action -> onUpdate { it.copy(twoFingerSwipeUpAction = action) } },
                onDismiss = { activeSubMenu = null },
            )
        }

        SubMenuOptionRow(
            title = "2-Finger swipe down action",
            subtitle = "Swipe down with 2 fingers across the home screen",
            currentValueLabel = settings.twoFingerSwipeDownAction.label,
            onClick = { activeSubMenu = if (activeSubMenu == HomeSubMenu.TWO_FINGER_SWIPE_DOWN) null else HomeSubMenu.TWO_FINGER_SWIPE_DOWN },
        )
        AnimatedVisibility(
            visible = activeSubMenu == HomeSubMenu.TWO_FINGER_SWIPE_DOWN,
            enter = fadeIn(M3ExpressiveMotion.fastEffects()) + expandVertically(animationSpec = M3ExpressiveMotion.defaultSpatial(), expandFrom = Alignment.Top) + scaleIn(initialScale = 0.94f, transformOrigin = TransformOrigin(0.5f, 0f), animationSpec = M3ExpressiveMotion.fastSpatial()),
            exit = fadeOut(M3ExpressiveMotion.fastEffects()) + shrinkVertically(animationSpec = M3ExpressiveMotion.fastSpatial(), shrinkTowards = Alignment.Top) + scaleOut(targetScale = 0.94f, transformOrigin = TransformOrigin(0.5f, 0f), animationSpec = M3ExpressiveMotion.fastSpatial()),
        ) {
            OptionSelectorCard(
                title = "2-Finger swipe down action",
                subtitle = "Choose 2-finger swipe down action",
                options = SwipeUpAction.entries.filter {
                    (isFoldableDevice || it != SwipeUpAction.APP_PAIR) &&
                        (BuildConfig.ENABLE_ACCESSIBILITY_FEATURES || it != SwipeUpAction.LOCK_SCREEN)
                },
                selectedOption = settings.twoFingerSwipeDownAction,
                getLabel = { it.label },
                getDescription = { "" },
                onSelect = { action -> onUpdate { it.copy(twoFingerSwipeDownAction = action) } },
                onDismiss = { activeSubMenu = null },
            )
        }

        SubMenuOptionRow(
            title = "Double tap action",
            subtitle = "Double tap on empty home screen area",
            currentValueLabel = settings.doubleTapAction.label,
            onClick = { activeSubMenu = if (activeSubMenu == HomeSubMenu.DOUBLE_TAP) null else HomeSubMenu.DOUBLE_TAP },
        )
        AnimatedVisibility(
            visible = activeSubMenu == HomeSubMenu.DOUBLE_TAP,
            enter = fadeIn(M3ExpressiveMotion.fastEffects()) + expandVertically(animationSpec = M3ExpressiveMotion.defaultSpatial(), expandFrom = Alignment.Top) + scaleIn(initialScale = 0.94f, transformOrigin = TransformOrigin(0.5f, 0f), animationSpec = M3ExpressiveMotion.fastSpatial()),
            exit = fadeOut(M3ExpressiveMotion.fastEffects()) + shrinkVertically(animationSpec = M3ExpressiveMotion.fastSpatial(), shrinkTowards = Alignment.Top) + scaleOut(targetScale = 0.94f, transformOrigin = TransformOrigin(0.5f, 0f), animationSpec = M3ExpressiveMotion.fastSpatial()),
        ) {
            OptionSelectorCard(
                title = "Double tap action",
                subtitle = "Choose double tap action",
                options = DoubleTapAction.entries.filter {
                    (isFoldableDevice || it != DoubleTapAction.APP_PAIR) &&
                        (BuildConfig.ENABLE_ACCESSIBILITY_FEATURES || it != DoubleTapAction.LOCK_SCREEN)
                },
                selectedOption = settings.doubleTapAction,
                getLabel = { it.label },
                getDescription = { "" },
                onSelect = { action -> onUpdate { it.copy(doubleTapAction = action) } },
                onDismiss = { activeSubMenu = null },
            )
        }

        if (isFoldableDevice) {
            HorizontalDivider()
            Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                Icon(Icons.Default.Splitscreen, contentDescription = null, tint = MaterialTheme.colorScheme.primary)
                Text("Split-screen App Pair", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
            }
            Text(
                text = "Apps launched side-by-side from the search bar App Pair shortcut or home gestures.",
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
            )

            AppPickerDropdown(
                label = "First app (primary)",
                selectedPkg = settings.appPairFirstPkg,
                allApps = allApps,
                appMap = appMap,
                onSelect = { pkg -> onUpdate { it.copy(appPairFirstPkg = pkg) } },
            )
            AppPickerDropdown(
                label = "Second app (adjacent)",
                selectedPkg = settings.appPairSecondPkg,
                allApps = allApps,
                appMap = appMap,
                onSelect = { pkg -> onUpdate { it.copy(appPairSecondPkg = pkg) } },
            )
        }
    }
}

@Composable
private fun AppPickerDropdown(
    label: String,
    selectedPkg: String,
    allApps: List<AppInfo>,
    appMap: Map<String, AppInfo>,
    onSelect: (String) -> Unit,
) {
    var expanded by remember { mutableStateOf(false) }
    val selectedApp = appMap[selectedPkg]
    Box(modifier = Modifier.fillMaxWidth()) {
        Surface(
            shape = RoundedCornerShape(14.dp),
            color = MaterialTheme.colorScheme.surfaceContainerLow,
            modifier = Modifier
                .fillMaxWidth()
                .clickable { expanded = true },
        ) {
            Column(modifier = Modifier.padding(14.dp)) {
                Text(label, style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.primary)
                Spacer(modifier = Modifier.height(4.dp))
                Text(
                    text = selectedApp?.label ?: selectedPkg.ifEmpty { "Not set" },
                    style = MaterialTheme.typography.bodyMedium,
                    fontWeight = FontWeight.Medium,
                )
            }
        }
        // Popup floats above the glass page with no blur of its own: keep it solid.
        MaterialTheme(colorScheme = LocalSettingsGlass.current.opaqueScheme ?: MaterialTheme.colorScheme) {
            DropdownMenu(
                expanded = expanded,
                onDismissRequest = { expanded = false },
                modifier = Modifier.height(340.dp),
            ) {
                allApps.forEach { app ->
                    DropdownMenuItem(
                        text = { Text(app.label) },
                        onClick = {
                            expanded = false
                            onSelect(app.packageName)
                        },
                    )
                }
            }
        }
    }
}

@Composable
internal fun SwitchPreferenceRow(
    title: String,
    subtitle: String,
    checked: Boolean,
    onCheckedChange: (Boolean) -> Unit,
) {
    val bg by animateColorAsState(
        targetValue = if (checked) {
            MaterialTheme.colorScheme.surfaceContainer
        } else {
            MaterialTheme.colorScheme.surfaceContainerLow
        },
        animationSpec = M3ExpressiveMotion.fastEffects(),
        label = "SwitchPrefBg",
    )
    val shape = RoundedCornerShape(20.dp)
    val glass = LocalSettingsGlass.current
    Surface(
        shape = shape,
        color = bg,
        border = settingsGlassBorder(glass),
        modifier = Modifier
            .fillMaxWidth()
            .clip(shape)
            .settingsGlassSheen(glass)
            .clickable { onCheckedChange(!checked) },
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 16.dp, vertical = 12.dp),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Column(modifier = Modifier.weight(1f).padding(end = 12.dp)) {
                Text(title, style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.SemiBold)
                Text(subtitle, style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
            }
            Switch(checked = checked, onCheckedChange = onCheckedChange)
        }
    }
}

@Composable
internal fun RadioOptionRow(
    label: String,
    selected: Boolean,
    onClick: () -> Unit,
) {
    val corner by animateDpAsState(
        targetValue = if (selected) 24.dp else 14.dp,
        animationSpec = M3ExpressiveMotion.fastSpatial(),
        label = "RadioRowCorner",
    )
    val bg by animateColorAsState(
        targetValue = if (selected) {
            MaterialTheme.colorScheme.secondaryContainer
        } else {
            MaterialTheme.colorScheme.surfaceContainerLow
        },
        animationSpec = M3ExpressiveMotion.fastEffects(),
        label = "RadioRowBg",
    )
    val shape = RoundedCornerShape(corner)
    Surface(
        shape = shape,
        color = bg,
        contentColor = if (selected) MaterialTheme.colorScheme.onSecondaryContainer else MaterialTheme.colorScheme.onSurface,
        modifier = Modifier
            .fillMaxWidth()
            .clip(shape)
            .clickable(onClick = onClick),
    ) {
        Row(
            modifier = Modifier.padding(horizontal = 14.dp, vertical = 10.dp),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            RadioButton(selected = selected, onClick = onClick)
            Spacer(modifier = Modifier.width(6.dp))
            Text(
                text = label,
                style = MaterialTheme.typography.bodyMedium,
                fontWeight = if (selected) FontWeight.Bold else FontWeight.Medium,
            )
        }
    }
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
private fun SurfaceAppearanceSection(
    sectionTitle: String,
    selectedStyle: SurfaceStyleOption,
    selectedTint: SurfaceTintOption,
    alpha: Float,
    alphaRange: ClosedFloatingPointRange<Float>,
    onSelectStyle: (SurfaceStyleOption) -> Unit,
    onSelectTint: (SurfaceTintOption) -> Unit,
    onAlphaChange: (Float) -> Unit,
) {
    Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
        Text(
            text = sectionTitle,
            style = MaterialTheme.typography.titleMedium,
            fontWeight = FontWeight.Bold,
        )

        SurfaceStyleOption.entries.forEach { style ->
            val selected = selectedStyle == style
            Surface(
                shape = RoundedCornerShape(16.dp),
                color = if (selected) {
                    MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.65f)
                } else {
                    MaterialTheme.colorScheme.surfaceContainerLow
                },
                border = if (selected) BorderStroke(1.5.dp, MaterialTheme.colorScheme.primary) else null,
                modifier = Modifier
                    .fillMaxWidth()
                    .clickable { onSelectStyle(style) },
            ) {
                Row(
                    modifier = Modifier.padding(horizontal = 14.dp, vertical = 10.dp),
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    Column(modifier = Modifier.weight(1f)) {
                        Text(style.label, style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.SemiBold)
                        Text(
                            style.description,
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                        )
                    }
                    RadioButton(selected = selected, onClick = { onSelectStyle(style) })
                }
            }
        }

        if (selectedStyle != SurfaceStyleOption.TRANSPARENT) {
            Text(
                text = "Background color — ${selectedTint.label}",
                style = MaterialTheme.typography.labelLarge,
                color = MaterialTheme.colorScheme.primary,
            )
            FlowRow(
                horizontalArrangement = Arrangement.spacedBy(10.dp),
                verticalArrangement = Arrangement.spacedBy(10.dp),
                modifier = Modifier.fillMaxWidth(),
            ) {
                SurfaceTintOption.entries.forEach { tint ->
                    val swatchColor = resolveCustomSurfaceColor(
                        tint = tint,
                        fallback = MaterialTheme.colorScheme.surfaceContainerHigh,
                    )
                    val isSelected = selectedTint == tint
                    Column(
                        horizontalAlignment = Alignment.CenterHorizontally,
                        modifier = Modifier
                            .width(76.dp)
                            .clip(RoundedCornerShape(12.dp))
                            .clickable { onSelectTint(tint) }
                            .padding(vertical = 4.dp, horizontal = 2.dp),
                    ) {
                        Box(
                            modifier = Modifier
                                .size(38.dp)
                                .clip(CircleShape)
                                .background(swatchColor)
                                .border(
                                    width = if (isSelected) 2.5.dp else 1.dp,
                                    color = if (isSelected) {
                                        MaterialTheme.colorScheme.primary
                                    } else {
                                        MaterialTheme.colorScheme.outlineVariant
                                    },
                                    shape = CircleShape,
                                ),
                            contentAlignment = Alignment.Center,
                        ) {
                            if (isSelected) {
                                Icon(
                                    imageVector = Icons.Default.Check,
                                    contentDescription = tint.label,
                                    tint = contentColorForSurface(swatchColor),
                                    modifier = Modifier.size(18.dp),
                                )
                            }
                        }
                        Spacer(modifier = Modifier.height(4.dp))
                        Text(
                            text = tint.label,
                            style = MaterialTheme.typography.labelSmall,
                            textAlign = TextAlign.Center,
                            maxLines = 2,
                            overflow = TextOverflow.Ellipsis,
                            color = if (isSelected) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.onSurfaceVariant,
                        )
                    }
                }
            }

            Column {
                Text(
                    text = "Background opacity: ${(alpha * 100).roundToInt()}%",
                    style = MaterialTheme.typography.bodyMedium,
                )
                Slider(
                    value = alpha.coerceIn(alphaRange.start, alphaRange.endInclusive),
                    onValueChange = onAlphaChange,
                    valueRange = alphaRange,
                )
            }
        }
    }
}

private var cachedInstalledIconPacks: List<InstalledIconPack>? = null
private var cachedGitHubAvatarBitmap: ImageBitmap? = null

@Composable
private fun rememberLiveInstalledIconPacks(): Triple<List<InstalledIconPack>, Boolean, () -> Unit> {
    val context = LocalContext.current
    val lifecycleOwner = LocalLifecycleOwner.current
    val packageChangeVersion by AppIconCache.packageChangeVersion.collectAsState()
    var installedPacks by remember { mutableStateOf(cachedInstalledIconPacks.orEmpty()) }
    var isLoading by remember { mutableStateOf(cachedInstalledIconPacks == null) }
    var refreshTick by remember { mutableStateOf(0) }

    DisposableEffect(lifecycleOwner) {
        val observer = LifecycleEventObserver { _, event ->
            if (event == Lifecycle.Event.ON_RESUME) {
                refreshTick++
            }
        }
        lifecycleOwner.lifecycle.addObserver(observer)
        onDispose { lifecycleOwner.lifecycle.removeObserver(observer) }
    }

    LaunchedEffect(packageChangeVersion, refreshTick) {
        val discovered = withContext(Dispatchers.IO) {
            AppIconCache.discoverInstalledIconPacks(context)
        }
        cachedInstalledIconPacks = discovered
        installedPacks = discovered
        isLoading = false
    }

    return Triple(installedPacks, isLoading) {
        isLoading = true
        refreshTick++
    }
}

private fun restartLauncher(context: android.content.Context) {
    AppIconCache.clearAll()
    cachedInstalledIconPacks = null
    cachedGitHubAvatarBitmap = null
    val restartIntent = Intent(context, com.rafyvitto.MotoFoldcher.MainActivity::class.java).apply {
        addFlags(Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TASK)
    }
    runCatching { context.startActivity(restartIntent) }
    android.os.Process.killProcess(android.os.Process.myPid())
}

private const val GITHUB_REPO_URL = "https://github.com/rafyvitto/LauncherMaterialPlus"
private const val PRIVACY_POLICY_URL = "https://github.com/rafyvitto/LauncherMaterialPlus/blob/main/PRIVACY.md"
private const val KOFI_URL = "https://ko-fi.com/rafyvitto"
private const val GITHUB_AVATAR_URL = "https://avatars.githubusercontent.com/rafyvitto"
private const val CREDIT_LAWNCHAIR_URL = "https://github.com/LawnchairLauncher/lawnchair/discussions/7400"
private const val CREDIT_EXPRESSIVE_URL = "https://github.com/kotlalipopus/expressive-launcher"

@Composable
private fun AboutSettingsContent(isFoldableDevice: Boolean = true) {
    val context = LocalContext.current
    val scope = rememberCoroutineScope()
    val versionName = remember(context) {
        runCatching {
            @Suppress("DEPRECATION")
            context.packageManager.getPackageInfo(context.packageName, 0).versionName
        }.getOrNull().orEmpty().ifBlank { "1.0" }
    }

    val updateUiState by GitHubUpdateManager.state.collectAsState()
    val updateStatus = updateUiState.status
    val installStage = updateUiState.installStage

    fun runUpdateCheck(forceRefresh: Boolean) {
        if (updateStatus is ReleaseUpdateStatus.Checking) return
        GitHubUpdateManager.checkNow(
            context = context,
            installedVersion = versionName,
            forceRefresh = forceRefresh,
        )
    }

    LaunchedEffect(versionName) {
        if (BuildConfig.ENABLE_GITHUB_UPDATER && updateStatus is ReleaseUpdateStatus.Idle) {
            GitHubUpdateManager.checkNow(
                context = context,
                installedVersion = versionName,
                forceRefresh = false,
            )
        }
    }

    val githubAvatar by produceState<ImageBitmap?>(initialValue = cachedGitHubAvatarBitmap) {
        if (value != null) return@produceState
        val loaded = withContext(Dispatchers.IO) {
            runCatching {
                val conn = (URL(GITHUB_AVATAR_URL).openConnection() as HttpURLConnection).apply {
                    instanceFollowRedirects = true
                    connectTimeout = 6000
                    readTimeout = 6000
                }
                try {
                    if (conn.responseCode in 200..299) {
                        conn.inputStream.use { stream ->
                            BitmapFactory.decodeStream(stream)?.asImageBitmap()
                        }
                    } else {
                        null
                    }
                } finally {
                    conn.disconnect()
                }
            }.getOrNull()
        }
        if (loaded != null) {
            cachedGitHubAvatarBitmap = loaded
            value = loaded
        }
    }

    fun openExternalUrl(url: String) {
        try {
            context.startActivity(
                Intent(Intent.ACTION_VIEW, Uri.parse(url)).apply {
                    addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
                },
            )
        } catch (_: Exception) {
            Toast.makeText(context, R.string.about_open_link_error, Toast.LENGTH_SHORT).show()
        }
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(20.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp),
    ) {
        // Developer & GitHub Profile Card with medium circular avatar
        Surface(
            shape = RoundedCornerShape(24.dp),
            color = MaterialTheme.colorScheme.surfaceContainerLow,
            border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.55f)),
            modifier = Modifier.fillMaxWidth(),
        ) {
            Column(
                modifier = Modifier.padding(20.dp),
                verticalArrangement = Arrangement.spacedBy(14.dp),
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(16.dp),
                ) {
                    Box(
                        modifier = Modifier
                            .size(76.dp)
                            .clip(CircleShape)
                            .background(MaterialTheme.colorScheme.primaryContainer)
                            .border(2.dp, MaterialTheme.colorScheme.primary, CircleShape)
                            .clickable { openExternalUrl(GITHUB_REPO_URL) },
                        contentAlignment = Alignment.Center,
                    ) {
                        if (githubAvatar != null) {
                            Image(
                                bitmap = githubAvatar!!,
                                contentDescription = "rafyvitto GitHub avatar",
                                contentScale = ContentScale.Crop,
                                modifier = Modifier.fillMaxSize(),
                            )
                        } else {
                            Icon(
                                imageVector = Icons.Default.Code,
                                contentDescription = "rafyvitto",
                                tint = MaterialTheme.colorScheme.onPrimaryContainer,
                                modifier = Modifier.size(34.dp),
                            )
                        }
                    }

                    Column(
                        modifier = Modifier.weight(1f),
                        verticalArrangement = Arrangement.spacedBy(2.dp),
                    ) {
                        Text(
                            text = "LauncherMaterialPlus",
                            style = MaterialTheme.typography.headlineSmall,
                            fontWeight = FontWeight.Bold,
                        )
                        Text(
                            text = stringResource(R.string.about_by_version, versionName),
                            style = MaterialTheme.typography.bodyMedium,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                        )
                        Text(
                            text = stringResource(
                                if (isFoldableDevice) R.string.about_tagline_fold else R.string.about_tagline_phone,
                            ),
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                        )
                    }
                }

                FilledTonalButton(
                    onClick = { openExternalUrl(GITHUB_REPO_URL) },
                    modifier = Modifier.fillMaxWidth(),
                ) {
                    Icon(
                        imageVector = Icons.Default.Code,
                        contentDescription = null,
                        modifier = Modifier.size(18.dp),
                    )
                    Spacer(modifier = Modifier.width(8.dp))
                    Text(
                        text = "GitHub • rafyvitto/LauncherMaterialPlus",
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                    )
                    Spacer(modifier = Modifier.width(6.dp))
                    Icon(
                        imageVector = Icons.AutoMirrored.Filled.OpenInNew,
                        contentDescription = null,
                        modifier = Modifier.size(16.dp),
                    )
                }
            }
        }

        if (BuildConfig.ENABLE_GITHUB_UPDATER) {
            AboutUpdateCard(
                installedVersion = versionName,
                status = updateStatus,
                installStage = installStage,
                onCheckForUpdates = { runUpdateCheck(forceRefresh = true) },
                onStartUpdate = { release -> GitHubUpdateManager.startUpdate(context, release) },
                onCancelDownload = { GitHubUpdateManager.cancelDownload() },
                onRequestInstallPermission = { openUnknownAppsPermission(context) },
                onOpenUrl = { url -> openExternalUrl(url) },
            )
        }

        AboutSupportCard(onSupport = { openExternalUrl(KOFI_URL) })

        AboutPrivacyPolicyCard(onOpenPrivacyPolicy = { openExternalUrl(PRIVACY_POLICY_URL) })

        SettingsSubMenuEntry(
            title = stringResource(R.string.about_credits_title),
            summary = stringResource(R.string.about_credits_summary),
            icon = Icons.Default.Groups,
            content = { AboutCreditsList(onOpenUrl = { url -> openExternalUrl(url) }) },
        )
    }
}

@Composable
private fun AboutPrivacyPolicyCard(onOpenPrivacyPolicy: () -> Unit) {
    val glass = LocalSettingsGlass.current
    val shape = RoundedCornerShape(24.dp)
    Surface(
        shape = shape,
        color = MaterialTheme.colorScheme.surfaceContainerLow.copy(alpha = if (glass.active) 0.55f else 1f),
        border = settingsGlassBorder(glass)
            ?: BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.55f)),
        modifier = Modifier
            .fillMaxWidth()
            .clip(shape)
            .settingsGlassSheen(glass)
            .clickable(onClick = onOpenPrivacyPolicy),
    ) {
        Row(
            modifier = Modifier.padding(horizontal = 20.dp, vertical = 16.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(16.dp),
        ) {
            Box(
                modifier = Modifier
                    .size(44.dp)
                    .clip(RoundedCornerShape(14.dp))
                    .background(MaterialTheme.colorScheme.secondaryContainer),
                contentAlignment = Alignment.Center,
            ) {
                Icon(
                    imageVector = Icons.Default.Policy,
                    contentDescription = null,
                    tint = MaterialTheme.colorScheme.onSecondaryContainer,
                    modifier = Modifier.size(22.dp),
                )
            }
            Column(
                modifier = Modifier.weight(1f),
                verticalArrangement = Arrangement.spacedBy(2.dp),
            ) {
                Text(
                    text = stringResource(R.string.about_privacy_title),
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.SemiBold,
                )
                Text(
                    text = stringResource(R.string.about_privacy_desc),
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
            }
            Icon(
                imageVector = Icons.AutoMirrored.Filled.OpenInNew,
                contentDescription = stringResource(R.string.about_privacy_title),
                tint = MaterialTheme.colorScheme.onSurfaceVariant,
                modifier = Modifier.size(18.dp),
            )
        }
    }
}

/** Scalloped "cookie" badge (M3 Expressive shape) for the support card's heart. */
private val AboutCookieShape = androidx.compose.foundation.shape.GenericShape { size, _ ->
    val cx = size.width / 2f
    val cy = size.height / 2f
    val baseR = kotlin.math.min(cx, cy)
    val steps = 96
    for (i in 0..steps) {
        val theta = (i.toDouble() / steps) * (2.0 * kotlin.math.PI)
        val r = baseR * (0.9 + 0.1 * kotlin.math.cos(8 * theta))
        val px = cx + (r * kotlin.math.cos(theta)).toFloat()
        val py = cy + (r * kotlin.math.sin(theta)).toFloat()
        if (i == 0) moveTo(px, py) else lineTo(px, py)
    }
    close()
}

/** "Support development" card with the Ko-fi button. */
@Composable
private fun AboutSupportCard(onSupport: () -> Unit) {
    val glass = LocalSettingsGlass.current
    val shape = RoundedCornerShape(28.dp)
    Surface(
        shape = shape,
        color = MaterialTheme.colorScheme.tertiaryContainer.copy(alpha = if (glass.active) 0.55f else 1f),
        contentColor = MaterialTheme.colorScheme.onTertiaryContainer,
        border = settingsGlassBorder(glass)
            ?: BorderStroke(1.dp, MaterialTheme.colorScheme.tertiary.copy(alpha = 0.35f)),
        modifier = Modifier
            .fillMaxWidth()
            .clip(shape)
            .settingsGlassSheen(glass),
    ) {
        Column(
            modifier = Modifier.padding(20.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp),
        ) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(16.dp),
            ) {
                Box(
                    modifier = Modifier
                        .size(56.dp)
                        .clip(AboutCookieShape)
                        .background(MaterialTheme.colorScheme.tertiary),
                    contentAlignment = Alignment.Center,
                ) {
                    Icon(
                        imageVector = Icons.Default.Favorite,
                        contentDescription = null,
                        tint = MaterialTheme.colorScheme.onTertiary,
                        modifier = Modifier.size(26.dp),
                    )
                }
                Column(
                    modifier = Modifier.weight(1f),
                    verticalArrangement = Arrangement.spacedBy(2.dp),
                ) {
                    Text(
                        text = stringResource(R.string.about_support_title),
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.Bold,
                    )
                    Text(
                        text = stringResource(R.string.about_support_desc),
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.onTertiaryContainer.copy(alpha = 0.85f),
                    )
                }
            }
            androidx.compose.material3.Button(
                onClick = onSupport,
                modifier = Modifier
                    .fillMaxWidth()
                    .height(56.dp),
                shape = RoundedCornerShape(28.dp),
                colors = androidx.compose.material3.ButtonDefaults.buttonColors(
                    containerColor = MaterialTheme.colorScheme.primaryContainer,
                    contentColor = MaterialTheme.colorScheme.onPrimaryContainer,
                ),
            ) {
                Icon(
                    imageVector = Icons.Default.Coffee,
                    contentDescription = null,
                    modifier = Modifier.size(20.dp),
                )
                Spacer(modifier = Modifier.width(10.dp))
                Text(
                    text = stringResource(R.string.about_support_button),
                    style = MaterialTheme.typography.titleMedium,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                )
                Spacer(modifier = Modifier.width(8.dp))
                Icon(
                    imageVector = Icons.AutoMirrored.Filled.OpenInNew,
                    contentDescription = null,
                    modifier = Modifier.size(18.dp),
                )
            }
        }
    }
}

@Composable
private fun AboutCreditsList(onOpenUrl: (String) -> Unit) {
    Column(
        modifier = Modifier.fillMaxWidth(),
        verticalArrangement = Arrangement.spacedBy(12.dp),
    ) {
        AboutCreditCard(
            title = "Lawnchair (JOC)",
            subtitle = "For the foldable adaptations",
            urlLabel = "LawnchairLauncher/lawnchair • Discussion #7400",
            onClick = { onOpenUrl(CREDIT_LAWNCHAIR_URL) },
        )

        AboutCreditCard(
            title = "Kotlolipapos",
            subtitle = "For the Liquid Glass, Material 3 Expressive and Material You Lite UI",
            urlLabel = "kotlalipopus/expressive-launcher",
            onClick = { onOpenUrl(CREDIT_EXPRESSIVE_URL) },
        )

        AboutCreditCard(
            title = "QWEA0 — Liquid-Glass-Android",
            subtitle = "AGSL refraction shaders behind the Liquid Glass surfaces",
            urlLabel = "QWEA0/Liquid-Glass-Android",
            onClick = { onOpenUrl("https://github.com/QWEA0/Liquid-Glass-Android") },
        )

        AboutCreditCard(
            title = "marodriguezd — material-3-frosted",
            subtitle = "The Material 3 Frosted design system",
            urlLabel = "marodriguezd/material-3-frosted",
            onClick = { onOpenUrl("https://github.com/marodriguezd/material-3-frosted") },
        )

        AboutCreditCard(
            title = "Chris Banes — Haze 2",
            subtitle = "Real-time Jetpack Compose backdrop blur",
            urlLabel = "chrisbanes/haze",
            onClick = { onOpenUrl("https://github.com/chrisbanes/haze") },
        )

        AboutCreditCard(
            title = "Canine Labs — M3 Expressive Design",
            subtitle = "Material 3 Expressive typography, shape contrast, sizing & motion guidelines",
            urlLabel = "canine-labs/m3-expressive-design-md",
            onClick = { onOpenUrl("https://github.com/canine-labs/m3-expressive-design-md") },
        )

        AboutCreditCard(
            title = "Eden Kollçinaku — ExpressiveUI",
            subtitle = "Material 3 Expressive spring physics, segmented menus, switches, sliders, toolbars & connected button groups",
            urlLabel = "edenkollcinaku/ExpressiveUI",
            onClick = { onOpenUrl("https://github.com/edenkollcinaku/ExpressiveUI") },
        )

        AboutCreditCard(
            title = "tanujnotes — Supernova Launcher",
            subtitle = "Inspiration for the folder system: cover folders, swipe actions, nested, drawer and large folders",
            urlLabel = "tanujnotes/Supernova",
            onClick = { onOpenUrl("https://github.com/tanujnotes/Supernova") },
        )

        AboutCreditCard(
            title = "joeconsorti — duo-fold-live",
            subtitle = "The Hinge blur unfold transition",
            urlLabel = "joeconsorti/duo-fold-live",
            onClick = { onOpenUrl("https://github.com/joeconsorti/duo-fold-live") },
        )

        AboutCreditCard(
            title = "chuspeeism — iphone-duo",
            subtitle = "The original fold effect Hinge blur is based on",
            urlLabel = "chuspeeism/iphone-duo",
            onClick = { onOpenUrl("https://github.com/chuspeeism/iphone-duo") },
        )

        AboutCreditCard(
            title = "wasimahin — Foldate",
            subtitle = "Inspiration for the Doors, Stretch, Curtain, Iris & Blinds unfold animations and discrete hinge pacing (GPL-3.0)",
            urlLabel = "wasimahin/Foldate",
            onClick = { onOpenUrl("https://github.com/wasimahin/Foldate") },
        )
    }
}

@Composable
private fun AboutCreditCard(
    title: String,
    subtitle: String,
    urlLabel: String,
    onClick: () -> Unit,
) {
    Surface(
        shape = RoundedCornerShape(18.dp),
        color = MaterialTheme.colorScheme.surfaceContainerLow,
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.45f)),
        modifier = Modifier
            .fillMaxWidth()
            .clickable(onClick = onClick),
    ) {
        Row(
            modifier = Modifier.padding(horizontal = 16.dp, vertical = 14.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(12.dp),
        ) {
            Column(
                modifier = Modifier.weight(1f),
                verticalArrangement = Arrangement.spacedBy(3.dp),
            ) {
                Text(
                    text = title,
                    style = MaterialTheme.typography.titleSmall,
                    fontWeight = FontWeight.SemiBold,
                )
                Text(
                    text = subtitle,
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
                Text(
                    text = urlLabel,
                    style = MaterialTheme.typography.labelSmall,
                    color = MaterialTheme.colorScheme.primary,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                )
            }
            Icon(
                imageVector = Icons.AutoMirrored.Filled.OpenInNew,
                contentDescription = "Open link",
                tint = MaterialTheme.colorScheme.primary,
                modifier = Modifier.size(18.dp),
            )
        }
    }
}

@Composable
private fun AboutUpdateCard(
    installedVersion: String,
    status: ReleaseUpdateStatus,
    installStage: InAppInstallStage,
    onCheckForUpdates: () -> Unit,
    onStartUpdate: (com.rafyvitto.MotoFoldcher.fold.GitHubReleaseInfo) -> Unit,
    onCancelDownload: () -> Unit,
    onRequestInstallPermission: () -> Unit,
    onOpenUrl: (String) -> Unit,
) {
    var showFullNotes by remember { mutableStateOf(false) }
    val cs = MaterialTheme.colorScheme
    val isUpdateAvailable = status is ReleaseUpdateStatus.UpdateAvailable
    val cardBg = if (isUpdateAvailable) {
        cs.primaryContainer.copy(alpha = 0.36f)
    } else {
        cs.surfaceContainerLow
    }
    val cardBorder = if (isUpdateAvailable) {
        BorderStroke(1.25.dp, cs.primary.copy(alpha = 0.55f))
    } else {
        BorderStroke(1.dp, cs.outlineVariant.copy(alpha = 0.55f))
    }

    Surface(
        shape = RoundedCornerShape(24.dp),
        color = cardBg,
        border = cardBorder,
        modifier = Modifier.fillMaxWidth(),
    ) {
        Column(
            modifier = Modifier.padding(18.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp),
        ) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(14.dp),
            ) {
                when (status) {
                    is ReleaseUpdateStatus.Checking -> ExpressiveLoadingIndicator(size = 44.dp)
                    is ReleaseUpdateStatus.UpdateAvailable -> ExpressiveHeroBadge(
                        icon = Icons.Default.NewReleases,
                        shape = M3ExpressivePolygons.Sunny,
                        containerColor = cs.primary,
                        contentColor = cs.onPrimary,
                    )
                    is ReleaseUpdateStatus.UpToDate -> ExpressiveHeroBadge(
                        icon = Icons.Default.CheckCircle,
                        shape = M3ExpressivePolygons.Clover4Leaf,
                        containerColor = cs.secondaryContainer,
                        contentColor = cs.onSecondaryContainer,
                    )
                    else -> ExpressiveHeroBadge(
                        icon = Icons.Default.SystemUpdate,
                        shape = M3ExpressivePolygons.Cookie9Sided,
                    )
                }

                Column(
                    modifier = Modifier.weight(1f),
                    verticalArrangement = Arrangement.spacedBy(2.dp),
                ) {
                    Text(
                        text = when (status) {
                            is ReleaseUpdateStatus.UpdateAvailable ->
                                "Update available (${status.release.tagName})"
                            is ReleaseUpdateStatus.UpToDate -> "You're up to date"
                            is ReleaseUpdateStatus.Checking -> "Checking GitHub Releases…"
                            else -> "App updates"
                        },
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.Bold,
                    )
                    val subtitleText = when (status) {
                        is ReleaseUpdateStatus.Idle ->
                            "Installed: v$installedVersion • Check GitHub for newer APKs"
                        is ReleaseUpdateStatus.Checking ->
                            "Installed: v$installedVersion • Contacting rafyvitto/LauncherMaterialPlus"
                        is ReleaseUpdateStatus.UpdateAvailable -> {
                            val parts = buildList {
                                add("Installed v$installedVersion")
                                GitHubReleaseUpdateMath.formatAssetSize(status.release.apkSizeBytes)?.let { add(it) }
                                GitHubReleaseUpdateMath.formatPublishedDate(status.release.publishedAt)?.let { add(it) }
                            }
                            parts.joinToString(" • ")
                        }
                        is ReleaseUpdateStatus.UpToDate -> {
                            val date = GitHubReleaseUpdateMath.formatPublishedDate(status.release.publishedAt)
                            if (date != null) {
                                "Installed v$installedVersion matches ${status.release.tagName} ($date)"
                            } else {
                                "Installed v$installedVersion matches ${status.release.tagName}"
                            }
                        }
                        is ReleaseUpdateStatus.Error -> status.message
                    }
                    Text(
                        text = subtitleText,
                        style = MaterialTheme.typography.bodySmall,
                        color = if (status is ReleaseUpdateStatus.Error) cs.error else cs.onSurfaceVariant,
                    )
                }
            }

            if (status is ReleaseUpdateStatus.UpdateAvailable && status.release.body.isNotBlank()) {
                Surface(
                    shape = RoundedCornerShape(16.dp),
                    color = cs.surfaceContainerHigh.copy(alpha = 0.78f),
                    modifier = Modifier.fillMaxWidth(),
                ) {
                    Column(
                        modifier = Modifier.padding(14.dp),
                        verticalArrangement = Arrangement.spacedBy(6.dp),
                    ) {
                        Text(
                            text = "WHAT'S NEW IN ${status.release.tagName.uppercase()}",
                            style = MaterialTheme.typography.labelSmall,
                            fontFamily = FontFamily.Monospace,
                            color = cs.primary,
                            fontWeight = FontWeight.Bold,
                        )
                        Text(
                            text = status.release.body,
                            style = MaterialTheme.typography.bodySmall,
                            color = cs.onSurfaceVariant,
                            maxLines = if (showFullNotes) Int.MAX_VALUE else 6,
                            overflow = TextOverflow.Ellipsis,
                        )
                        if (status.release.body.length > 260) {
                            Text(
                                text = if (showFullNotes) "Show less" else "Show more",
                                style = MaterialTheme.typography.labelMedium,
                                color = cs.primary,
                                fontWeight = FontWeight.SemiBold,
                                modifier = Modifier.clickable { showFullNotes = !showFullNotes },
                            )
                        }
                    }
                }
            }

            when (status) {
                is ReleaseUpdateStatus.Idle -> {
                    ExpressiveButton(
                        onClick = onCheckForUpdates,
                        variant = ExpressiveButtonVariant.TONAL,
                        size = ExpressiveButtonSize.M,
                        modifier = Modifier.fillMaxWidth(),
                    ) {
                        Icon(Icons.Default.Refresh, contentDescription = null, modifier = Modifier.size(18.dp))
                        Spacer(modifier = Modifier.width(8.dp))
                        Text("Check for updates", fontWeight = FontWeight.SemiBold)
                    }
                }
                is ReleaseUpdateStatus.Checking -> Unit
                is ReleaseUpdateStatus.UpdateAvailable -> {
                    InAppUpdateActionBlock(
                        release = status.release,
                        installStage = installStage,
                        onStartUpdate = { onStartUpdate(status.release) },
                        onCancelDownload = onCancelDownload,
                        onRequestInstallPermission = onRequestInstallPermission,
                        onOpenUrl = onOpenUrl,
                    )
                    val isBusy = installStage is InAppInstallStage.Downloading ||
                        installStage is InAppInstallStage.Installing
                    if (!isBusy) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(8.dp),
                        ) {
                            ExpressiveButton(
                                onClick = { onOpenUrl(status.release.htmlUrl) },
                                variant = ExpressiveButtonVariant.OUTLINED,
                                size = ExpressiveButtonSize.S,
                                modifier = Modifier.weight(1f),
                            ) {
                                Text("Release page", maxLines = 1, overflow = TextOverflow.Ellipsis)
                                Spacer(modifier = Modifier.width(4.dp))
                                Icon(Icons.AutoMirrored.Filled.OpenInNew, contentDescription = null, modifier = Modifier.size(14.dp))
                            }
                            ExpressiveButton(
                                onClick = onCheckForUpdates,
                                variant = ExpressiveButtonVariant.TONAL,
                                size = ExpressiveButtonSize.S,
                            ) {
                                Icon(Icons.Default.Refresh, contentDescription = "Recheck", modifier = Modifier.size(16.dp))
                                Spacer(modifier = Modifier.width(6.dp))
                                Text("Recheck")
                            }
                        }
                    }
                }
                is ReleaseUpdateStatus.UpToDate -> {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                    ) {
                        ExpressiveButton(
                            onClick = onCheckForUpdates,
                            variant = ExpressiveButtonVariant.TONAL,
                            size = ExpressiveButtonSize.S,
                            modifier = Modifier.weight(1f),
                        ) {
                            Icon(Icons.Default.Refresh, contentDescription = null, modifier = Modifier.size(16.dp))
                            Spacer(modifier = Modifier.width(6.dp))
                            Text("Check again", maxLines = 1, overflow = TextOverflow.Ellipsis)
                        }
                        ExpressiveButton(
                            onClick = { onOpenUrl(status.release.htmlUrl) },
                            variant = ExpressiveButtonVariant.OUTLINED,
                            size = ExpressiveButtonSize.S,
                            modifier = Modifier.weight(1f),
                        ) {
                            Text("Release notes", maxLines = 1, overflow = TextOverflow.Ellipsis)
                            Spacer(modifier = Modifier.width(4.dp))
                            Icon(Icons.AutoMirrored.Filled.OpenInNew, contentDescription = null, modifier = Modifier.size(14.dp))
                        }
                    }
                }
                is ReleaseUpdateStatus.Error -> {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                    ) {
                        ExpressiveButton(
                            onClick = onCheckForUpdates,
                            variant = ExpressiveButtonVariant.TONAL,
                            size = ExpressiveButtonSize.S,
                            modifier = Modifier.weight(1f),
                        ) {
                            Icon(Icons.Default.Refresh, contentDescription = null, modifier = Modifier.size(16.dp))
                            Spacer(modifier = Modifier.width(6.dp))
                            Text("Try again", maxLines = 1, overflow = TextOverflow.Ellipsis)
                        }
                        ExpressiveButton(
                            onClick = { onOpenUrl(status.releasesPageUrl) },
                            variant = ExpressiveButtonVariant.OUTLINED,
                            size = ExpressiveButtonSize.S,
                            modifier = Modifier.weight(1f),
                        ) {
                            Text("Open Releases", maxLines = 1, overflow = TextOverflow.Ellipsis)
                            Spacer(modifier = Modifier.width(4.dp))
                            Icon(Icons.AutoMirrored.Filled.OpenInNew, contentDescription = null, modifier = Modifier.size(14.dp))
                        }
                    }
                }
            }
        }
    }
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
private fun TaskbarSettingsContent(
    settings: LauncherSettings,
    isFoldableDevice: Boolean,
    onUpdate: ((LauncherSettings) -> LauncherSettings) -> Unit,
) {
    val context = LocalContext.current
    val lifecycleOwner = LocalLifecycleOwner.current

    var accessibilityGranted by remember { mutableStateOf(TaskbarRecentsResolver.isAccessibilityTaskbarEnabled(context)) }
    var overlayGranted by remember { mutableStateOf(TaskbarRecentsResolver.hasOverlayPermission(context)) }
    var usageGranted by remember { mutableStateOf(TaskbarRecentsResolver.hasUsageStatsPermission(context)) }
    val hasAnyHostPermission = accessibilityGranted || overlayGranted

    DisposableEffect(lifecycleOwner, context, settings.taskbarEnabled) {
        val observer = LifecycleEventObserver { _, event ->
            if (event == Lifecycle.Event.ON_RESUME) {
                accessibilityGranted = TaskbarRecentsResolver.isAccessibilityTaskbarEnabled(context)
                overlayGranted = TaskbarRecentsResolver.hasOverlayPermission(context)
                usageGranted = TaskbarRecentsResolver.hasUsageStatsPermission(context)
                if ((accessibilityGranted || overlayGranted) && settings.taskbarEnabled) {
                    PersistentTaskbarController.syncServiceState(context, settings)
                }
            }
        }
        lifecycleOwner.lifecycle.addObserver(observer)
        onDispose { lifecycleOwner.lifecycle.removeObserver(observer) }
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(horizontal = 20.dp, vertical = 14.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp),
    ) {
        Surface(
            shape = RoundedCornerShape(18.dp),
            color = MaterialTheme.colorScheme.secondaryContainer.copy(alpha = 0.55f),
            border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.4f)),
            modifier = Modifier.fillMaxWidth(),
        ) {
            Column(
                modifier = Modifier.padding(14.dp),
                verticalArrangement = Arrangement.spacedBy(6.dp),
            ) {
                Text(
                    text = "Experimental: One UI-style Persistent Taskbar",
                    style = MaterialTheme.typography.titleSmall,
                    fontWeight = FontWeight.SemiBold,
                    color = MaterialTheme.colorScheme.onSecondaryContainer,
                )
                Text(
                    text = if (BuildConfig.ENABLE_ACCESSIBILITY_FEATURES) {
                        if (isFoldableDevice) {
                            "Shows a floating row of recent apps, pinned dock apps, and an in-app App Drawer cleanly above the navigation bar. Enable LauncherMaterialPlus Taskbar in Accessibility so it stays visible even inside Phone Settings, hides automatically on any Home screen, and switches cleanly between unfolded & cover displays."
                        } else {
                            "Shows a floating row of recent apps, pinned dock apps, and an in-app App Drawer cleanly above the navigation bar. Enable LauncherMaterialPlus Taskbar in Accessibility so it stays visible even inside Phone Settings and hides automatically on Home & the Lock Screen."
                        }
                    } else {
                        if (isFoldableDevice) {
                            "Shows a floating row of recent apps, pinned dock apps, and an in-app App Drawer cleanly above the navigation bar across apps, hiding automatically on Home and switching cleanly between unfolded & cover displays."
                        } else {
                            "Shows a floating row of recent apps, pinned dock apps, and an in-app App Drawer cleanly above the navigation bar across apps, hiding automatically on Home & the Lock Screen."
                        }
                    },
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSecondaryContainer.copy(alpha = 0.88f),
                )
                val activeModeText = when {
                    !settings.taskbarEnabled -> "Status: Disabled"
                    BuildConfig.ENABLE_ACCESSIBILITY_FEATURES && accessibilityGranted ->
                        "Active engine: Accessibility Overlay (works inside Phone Settings • no notification)"
                    overlayGranted ->
                        "Active engine: Standard Overlay (hidden by Android inside Phone Settings)"
                    BuildConfig.ENABLE_ACCESSIBILITY_FEATURES ->
                        "Status: Grant Accessibility or Overlay permission below"
                    else ->
                        "Status: Grant Display over other apps permission below"
                }
                Text(
                    text = activeModeText,
                    style = MaterialTheme.typography.labelSmall,
                    fontWeight = FontWeight.SemiBold,
                    color = MaterialTheme.colorScheme.primary,
                )
            }
        }

        // Permissions section
        Text(
            text = "Permissions",
            style = MaterialTheme.typography.titleMedium,
            fontWeight = FontWeight.SemiBold,
        )

        if (BuildConfig.ENABLE_ACCESSIBILITY_FEATURES) {
            TaskbarPermissionCard(
                title = "Accessibility service (Recommended)",
                subtitle = if (accessibilityGranted) {
                    "Enabled — stays visible inside Phone Settings, hides on any Home screen, instant recents, no notification"
                } else {
                    "Enable \"LauncherMaterialPlus Taskbar\" in Installed apps so the taskbar stays visible in Phone Settings (does not read screen content)"
                },
                granted = accessibilityGranted,
                actionLabel = "Enable",
                onAction = { TaskbarRecentsResolver.openAccessibilitySettings(context) },
            )
        }

        TaskbarPermissionCard(
            title = if (BuildConfig.ENABLE_ACCESSIBILITY_FEATURES) {
                "Display over other apps (Fallback)"
            } else {
                "Display over other apps (Required)"
            },
            subtitle = if (BuildConfig.ENABLE_ACCESSIBILITY_FEATURES) {
                if (overlayGranted) {
                    "Granted — fallback overlay ready if Accessibility service is turned off"
                } else {
                    "Optional fallback if you prefer not to use Accessibility (Android hides standard overlays inside Phone Settings)"
                }
            } else {
                if (overlayGranted) {
                    "Granted — floating taskbar overlay is ready"
                } else {
                    "Required to display the floating taskbar over other apps"
                }
            },
            granted = overlayGranted,
            actionLabel = "Grant",
            onAction = { TaskbarRecentsResolver.openOverlayPermissionSettings(context) },
        )

        TaskbarPermissionCard(
            title = "Usage access (Historical recents)",
            subtitle = if (usageGranted) {
                "Granted — populates recent apps immediately even after a reboot"
            } else {
                "Optional — supplements live recents with 24-hour recent app history"
            },
            granted = usageGranted,
            actionLabel = "Enable",
            onAction = { TaskbarRecentsResolver.openUsageAccessSettings(context) },
        )

        HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.45f))

        // Master enable switch
        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween,
        ) {
            Column(modifier = Modifier.weight(1f).padding(end = 12.dp)) {
                Text(
                    text = "Enable Persistent Taskbar",
                    style = MaterialTheme.typography.titleSmall,
                    fontWeight = FontWeight.SemiBold,
                )
                Text(
                    text = if (isFoldableDevice) {
                        "Hides automatically on Home & cover screen, stays active across apps"
                    } else {
                        "Hides automatically on Home & lock screen, stays active across apps"
                    },
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
            }
            Switch(
                checked = settings.taskbarEnabled && hasAnyHostPermission,
                onCheckedChange = { wantEnable ->
                    if (wantEnable && !TaskbarRecentsResolver.hasAnyTaskbarPermission(context)) {
                        if (BuildConfig.ENABLE_ACCESSIBILITY_FEATURES) {
                            Toast.makeText(
                                context,
                                "Enable LauncherMaterialPlus Taskbar in Accessibility (or Display over other apps) first",
                                Toast.LENGTH_LONG,
                            ).show()
                            TaskbarRecentsResolver.openAccessibilitySettings(context)
                        } else {
                            Toast.makeText(
                                context,
                                "Grant Display over other apps permission first",
                                Toast.LENGTH_LONG,
                            ).show()
                            TaskbarRecentsResolver.openOverlayPermissionSettings(context)
                        }
                    } else {
                        onUpdate { it.copy(taskbarEnabled = wantEnable) }
                    }
                },
            )
        }

        SettingsCategoryCard(
            title = "Taskbar Options",
            icon = Icons.Default.ViewCarousel,
            subMenu = true,
            summary = "${settings.taskbarDisplayMode.label} • screens, dock apps, app drawer, auto-hide, animations",
        ) {
        Text(
            text = "Display Mode",
            style = MaterialTheme.typography.titleMedium,
            fontWeight = FontWeight.SemiBold,
        )

        Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
            TaskbarDisplayMode.entries.forEach { mode ->
                val selected = settings.taskbarDisplayMode == mode
                Surface(
                    shape = RoundedCornerShape(16.dp),
                    color = if (selected) {
                        MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.65f)
                    } else {
                        MaterialTheme.colorScheme.surfaceContainerLow
                    },
                    border = if (selected) {
                        BorderStroke(1.5.dp, MaterialTheme.colorScheme.primary)
                    } else {
                        BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.35f))
                    },
                    modifier = Modifier
                        .fillMaxWidth()
                        .clickable { onUpdate { it.copy(taskbarDisplayMode = mode) } },
                ) {
                    Row(
                        modifier = Modifier.padding(horizontal = 14.dp, vertical = 12.dp),
                        verticalAlignment = Alignment.CenterVertically,
                    ) {
                        RadioButton(
                            selected = selected,
                            onClick = { onUpdate { it.copy(taskbarDisplayMode = mode) } },
                        )
                        Spacer(modifier = Modifier.width(8.dp))
                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                text = mode.label,
                                style = MaterialTheme.typography.titleSmall,
                                fontWeight = FontWeight.SemiBold,
                            )
                            Text(
                                text = mode.description,
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant,
                            )
                        }
                    }
                }
            }
        }

        if (isFoldableDevice) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween,
            ) {
                Column(modifier = Modifier.weight(1f).padding(end = 12.dp)) {
                    Text(
                        text = "Enable in the outer screen",
                        style = MaterialTheme.typography.titleSmall,
                        fontWeight = FontWeight.Medium,
                    )
                    Text(
                        text = "Off by default — when disabled, the taskbar only appears on the unfolded inner screen",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                    )
                }
                Switch(
                    checked = settings.taskbarEnableOnOuterScreen,
                    onCheckedChange = { checked -> onUpdate { it.copy(taskbarEnableOnOuterScreen = checked) } },
                )
            }
        }

        if (isFoldableDevice) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween,
            ) {
                Column(modifier = Modifier.weight(1f).padding(end = 12.dp)) {
                    Text(
                        text = "Show on inner home screen",
                        style = MaterialTheme.typography.titleSmall,
                        fontWeight = FontWeight.Medium,
                    )
                    Text(
                        text = "Off by default — hides automatically on the unfolded inner Home screen unless enabled here",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                    )
                }
                Switch(
                    checked = settings.taskbarShowOnInnerHomeScreen,
                    onCheckedChange = { checked -> onUpdate { it.copy(taskbarShowOnInnerHomeScreen = checked) } },
                )
            }
        }

        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween,
        ) {
            Column(modifier = Modifier.weight(1f).padding(end = 12.dp)) {
                Text(
                    text = "Include pinned dock apps",
                    style = MaterialTheme.typography.titleSmall,
                    fontWeight = FontWeight.Medium,
                )
                Text(
                    text = "Show your pinned Dock icons beside the recent apps divider",
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
            }
            Switch(
                checked = settings.taskbarShowDockApps,
                onCheckedChange = { checked -> onUpdate { it.copy(taskbarShowDockApps = checked) } },
            )
        }

        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween,
        ) {
            Column(modifier = Modifier.weight(1f).padding(end = 12.dp)) {
                Text(
                    text = "Taskbar app drawer",
                    style = MaterialTheme.typography.titleSmall,
                    fontWeight = FontWeight.Medium,
                )
                Text(
                    text = "Show the All Apps button and floating blurred app drawer inside the taskbar overlay",
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
            }
            Switch(
                checked = settings.taskbarShowAppDrawer,
                onCheckedChange = { checked -> onUpdate { it.copy(taskbarShowAppDrawer = checked) } },
            )
        }

        if (settings.taskbarShowAppDrawer) {
            var showTaskbarDrawerAnimPicker by remember { mutableStateOf(false) }
            SubMenuOptionRow(
                title = "Floating taskbar app drawer animation",
                subtitle = "Dedicated opening animation for the taskbar overlay app drawer",
                currentValueLabel = settings.taskbarDrawerTransitionAnimation.label,
                onClick = { showTaskbarDrawerAnimPicker = !showTaskbarDrawerAnimPicker },
            )
            if (showTaskbarDrawerAnimPicker) {
                OptionSelectorCard(
                    title = "Floating taskbar app drawer animation",
                    subtitle = "Select taskbar drawer animation",
                    options = DrawerTransitionAnimation.entries,
                    selectedOption = settings.taskbarDrawerTransitionAnimation,
                    getLabel = { it.label },
                    getDescription = { it.taskbarDescription },
                    onSelect = { anim -> onUpdate { it.copy(taskbarDrawerTransitionAnimation = anim) } },
                    onDismiss = { showTaskbarDrawerAnimPicker = false },
                )
            }
        }

        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween,
        ) {
            Column(modifier = Modifier.weight(1f).padding(end = 12.dp)) {
                Text(
                    text = "Taskbar background",
                    style = MaterialTheme.typography.titleSmall,
                    fontWeight = FontWeight.Medium,
                )
                Text(
                    text = if (settings.taskbarShowBackground) {
                        "Icons sit on a bar styled by your design system"
                    } else {
                        "One UI look: icons float on their own, no bar, border or shadow"
                    },
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
            }
            Switch(
                checked = settings.taskbarShowBackground,
                onCheckedChange = { checked -> onUpdate { it.copy(taskbarShowBackground = checked) } },
            )
        }

        if (settings.taskbarShowBackground) {
            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                Text(
                    text = "Taskbar shape",
                    style = MaterialTheme.typography.titleSmall,
                    fontWeight = FontWeight.Medium,
                )
                Text(
                    text = "Theme keeps your design system's corners",
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
                ExpressiveConnectedButtonGroup(
                    items = com.rafyvitto.MotoFoldcher.fold.TaskbarShape.entries.map {
                        ExpressiveButtonGroupItem(it, it.label)
                    },
                    selectedValue = settings.taskbarShape,
                    onSelect = { shape -> onUpdate { it.copy(taskbarShape = shape) } },
                    height = 42.dp,
                )
            }
        }

        Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
            Text(
                text = "Recent apps shown: ${settings.taskbarRecentCount}",
                style = MaterialTheme.typography.titleSmall,
                fontWeight = FontWeight.Medium,
            )
            Slider(
                value = settings.taskbarRecentCount.toFloat(),
                onValueChange = { v -> onUpdate { it.copy(taskbarRecentCount = v.roundToInt().coerceIn(2, 6)) } },
                valueRange = 2f..6f,
                steps = 3,
            )
        }

        Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
            Text(
                text = "Bottom height offset: ${settings.taskbarBottomOffsetDp} dp",
                style = MaterialTheme.typography.titleSmall,
                fontWeight = FontWeight.Medium,
            )
            Text(
                text = "Adjust to sit cleanly above 3-button navigation or gesture bar",
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
            )
            Slider(
                value = settings.taskbarBottomOffsetDp.toFloat(),
                onValueChange = { v -> onUpdate { it.copy(taskbarBottomOffsetDp = v.roundToInt().coerceIn(0, 72)) } },
                valueRange = 0f..72f,
            )
        }

        if (settings.taskbarDisplayMode == TaskbarDisplayMode.AUTO_HIDE_HANDLE) {
            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                Text(
                    text = "Auto-hide delay after expanding",
                    style = MaterialTheme.typography.titleSmall,
                    fontWeight = FontWeight.Medium,
                )
                ExpressiveConnectedButtonGroup(
                    items = listOf(
                        ExpressiveButtonGroupItem(4, "4s"),
                        ExpressiveButtonGroupItem(6, "6s"),
                        ExpressiveButtonGroupItem(10, "10s"),
                        ExpressiveButtonGroupItem(0, "Manual"),
                    ),
                    selectedValue = settings.taskbarAutoHideSeconds,
                    onSelect = { secs -> onUpdate { it.copy(taskbarAutoHideSeconds = secs) } },
                    height = 42.dp,
                )
            }
        }

        Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
            Text(
                text = "Taskbar opening animation",
                style = MaterialTheme.typography.titleSmall,
                fontWeight = FontWeight.Medium,
            )
            FolderOpenAnimation.entries.forEach { anim ->
                val selected = settings.taskbarOpenAnimation == anim
                Surface(
                    shape = RoundedCornerShape(16.dp),
                    color = if (selected) {
                        MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.65f)
                    } else {
                        MaterialTheme.colorScheme.surfaceContainerLow
                    },
                    border = if (selected) BorderStroke(1.5.dp, MaterialTheme.colorScheme.primary) else null,
                    modifier = Modifier
                        .fillMaxWidth()
                        .clickable { onUpdate { it.copy(taskbarOpenAnimation = anim) } },
                ) {
                    Row(
                        modifier = Modifier.padding(horizontal = 14.dp, vertical = 10.dp),
                        verticalAlignment = Alignment.CenterVertically,
                    ) {
                        Column(modifier = Modifier.weight(1f)) {
                            Text(anim.label, style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.SemiBold)
                            Text(
                                anim.description,
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant,
                            )
                        }
                        RadioButton(
                            selected = selected,
                            onClick = { onUpdate { it.copy(taskbarOpenAnimation = anim) } },
                        )
                    }
                }
            }
        }
        } // Taskbar Options

        Spacer(modifier = Modifier.height(20.dp))
    }
}

/**
 * Opt-in notification previews in app long-press menus. Off by default; when on, a card asks for Android's
 * Notification access (rechecked whenever settings come back to the front).
 */
@Composable
private fun NotificationPreviewSettings(
    settings: LauncherSettings,
    onUpdate: ((LauncherSettings) -> LauncherSettings) -> Unit,
) {
    val context = LocalContext.current
    val lifecycleOwner = LocalLifecycleOwner.current
    var hasAccess by remember { mutableStateOf(NotificationPreviewStore.hasAccess(context)) }
    DisposableEffect(lifecycleOwner, context) {
        val observer = LifecycleEventObserver { _, event ->
            if (event == Lifecycle.Event.ON_RESUME) hasAccess = NotificationPreviewStore.hasAccess(context)
        }
        lifecycleOwner.lifecycle.addObserver(observer)
        onDispose { lifecycleOwner.lifecycle.removeObserver(observer) }
    }
    SwitchPreferenceRow(
        title = "Notifications in app menus",
        subtitle = "Long-press an app to see its notifications; swipe one away to dismiss it",
        checked = settings.notificationPreviews,
        onCheckedChange = { checked ->
            onUpdate { it.copy(notificationPreviews = checked) }
            if (checked && !NotificationPreviewStore.hasAccess(context)) {
                runCatching { context.startActivity(NotificationPreviewStore.accessSettingsIntent(context)) }
            }
        },
    )
    if (settings.notificationPreviews || hasAccess) {
        TaskbarPermissionCard(
            title = "Notification access",
            subtitle = when {
                hasAccess && settings.notificationPreviews -> "Granted — notifications stay on this phone and aren't saved"
                hasAccess -> "Still granted while previews are off. You can turn it off in Android settings"
                else -> "Needed to read notifications. If Android says it's a restricted setting, open App info → ⋮ → Allow restricted settings first"
            },
            granted = hasAccess,
            actionLabel = "Grant",
            onAction = { runCatching { context.startActivity(NotificationPreviewStore.accessSettingsIntent(context)) } },
        )
    }
}

@Composable
private fun TaskbarPermissionCard(
    title: String,
    subtitle: String,
    granted: Boolean,
    actionLabel: String,
    onAction: () -> Unit,
) {
    Surface(
        shape = RoundedCornerShape(16.dp),
        color = MaterialTheme.colorScheme.surfaceContainerLow,
        border = BorderStroke(
            1.dp,
            if (granted) MaterialTheme.colorScheme.primary.copy(alpha = 0.45f)
            else MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.45f),
        ),
        modifier = Modifier.fillMaxWidth(),
    ) {
        Row(
            modifier = Modifier.padding(horizontal = 14.dp, vertical = 12.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(12.dp),
        ) {
            Column(
                modifier = Modifier.weight(1f),
                verticalArrangement = Arrangement.spacedBy(2.dp),
            ) {
                Text(
                    text = title,
                    style = MaterialTheme.typography.titleSmall,
                    fontWeight = FontWeight.SemiBold,
                )
                Text(
                    text = subtitle,
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
            }
            if (granted) {
                Surface(
                    shape = CircleShape,
                    color = MaterialTheme.colorScheme.primaryContainer,
                ) {
                    Row(
                        modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(4.dp),
                    ) {
                        Icon(
                            imageVector = Icons.Default.Check,
                            contentDescription = null,
                            tint = MaterialTheme.colorScheme.onPrimaryContainer,
                            modifier = Modifier.size(15.dp),
                        )
                        Text(
                            text = "Granted",
                            style = MaterialTheme.typography.labelMedium,
                            color = MaterialTheme.colorScheme.onPrimaryContainer,
                        )
                    }
                }
            } else {
                FilledTonalButton(onClick = onAction) {
                    Text(actionLabel)
                }
            }
        }
    }
}

@Composable
private fun SettingsCategoryCard(
    title: String? = null,
    eyebrow: String? = null,
    icon: ImageVector? = null,
    modifier: Modifier = Modifier,
    // Sections with more than 3 options: show one row that opens the section as its own page.
    subMenu: Boolean = false,
    summary: String? = null,
    content: @Composable ColumnScope.() -> Unit,
) {
    if (subMenu && title != null) {
        SettingsSubMenuEntry(title = title, summary = summary, icon = icon, content = content, modifier = modifier)
        return
    }
    val sectionHeading = title ?: eyebrow
    SettingsSectionGroup(
        title = sectionHeading,
        modifier = modifier,
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(ExpressiveShapeMath.SETTINGS_CARD_GAP_DP.dp),
        ) {
            content()
        }
    }
}

@Composable
private fun IconPackSettingsContent(
    settings: LauncherSettings,
    allApps: List<AppInfo>,
    onUpdate: ((LauncherSettings) -> LauncherSettings) -> Unit,
) {
    val context = LocalContext.current
    val (installedPacks, isLoadingPacks, refreshPacks) = rememberLiveInstalledIconPacks()
    val sampleApps = remember(allApps) { allApps.take(6) }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp),
    ) {
        SettingsCategoryCard(title = "Built-in Themes", icon = Icons.Default.Palette) {
            IconPackOption.entries
                .filter { it != IconPackOption.CUSTOM_PACK }
                .forEach { packMode ->
                    val isSelected = settings.iconPackMode == packMode
                    BuiltInIconPackPreviewCard(
                        packMode = packMode,
                        isSelected = isSelected,
                        sampleApps = sampleApps,
                        onClick = {
                            onUpdate { cur -> cur.copy(iconPackMode = packMode) }
                        },
                    )
                }
        }

        SettingsCategoryCard(title = "Installed Icon Packs", icon = Icons.Default.Apps) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.End,
            ) {
                TextButton(onClick = refreshPacks) {
                    Icon(Icons.Default.Refresh, contentDescription = null, modifier = Modifier.size(16.dp))
                    Spacer(modifier = Modifier.width(6.dp))
                    Text("Rescan icon packs")
                }
            }
            if (isLoadingPacks) {
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(24.dp),
                    contentAlignment = Alignment.Center,
                ) {
                    CircularProgressIndicator(modifier = Modifier.size(28.dp))
                }
            } else if (installedPacks.isEmpty()) {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(12.dp),
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.spacedBy(8.dp),
                ) {
                    Text(
                        text = "No third-party icon packs detected",
                        style = MaterialTheme.typography.titleSmall,
                        fontWeight = FontWeight.SemiBold,
                    )
                    Text(
                        text = "Install icon packs from the Google Play Store to apply custom app icons.",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                        textAlign = TextAlign.Center,
                    )
                }
            } else {
                installedPacks.forEach { pack ->
                    val isSelected = settings.iconPackMode == IconPackOption.CUSTOM_PACK &&
                        settings.customIconPackPackage == pack.packageName
                    CustomIconPackPreviewCard(
                        pack = pack,
                        isSelected = isSelected,
                        sampleApps = sampleApps,
                        onClick = {
                            onUpdate { cur ->
                                cur.copy(
                                    iconPackMode = IconPackOption.CUSTOM_PACK,
                                    customIconPackPackage = pack.packageName,
                                )
                            }
                        },
                    )
                }
            }
        }

        SettingsCategoryCard(title = "Get Icon Packs", icon = Icons.AutoMirrored.Filled.OpenInNew) {
            Surface(
                shape = RoundedCornerShape(16.dp),
                color = MaterialTheme.colorScheme.surfaceContainerLow,
                modifier = Modifier
                    .fillMaxWidth()
                    .clickable {
                        runCatching {
                            val intent = Intent(
                                Intent.ACTION_VIEW,
                                Uri.parse("https://play.google.com/store/search?q=icon%20pack&c=apps"),
                            ).apply {
                                addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
                            }
                            context.startActivity(intent)
                        }
                    },
            ) {
                Row(
                    modifier = Modifier.padding(14.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(12.dp),
                ) {
                    Icon(
                        imageVector = Icons.AutoMirrored.Filled.OpenInNew,
                        contentDescription = null,
                        tint = MaterialTheme.colorScheme.primary,
                        modifier = Modifier.size(20.dp),
                    )
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = "Get icon packs on Play Store",
                            style = MaterialTheme.typography.titleSmall,
                            fontWeight = FontWeight.SemiBold,
                        )
                        Text(
                            text = "Search Google Play for thousands of compatible icon packs",
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun BuiltInIconPackPreviewCard(
    packMode: IconPackOption,
    isSelected: Boolean,
    sampleApps: List<AppInfo>,
    onClick: () -> Unit,
) {
    Surface(
        shape = RoundedCornerShape(16.dp),
        color = if (isSelected) {
            MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.68f)
        } else {
            MaterialTheme.colorScheme.surfaceContainerLow
        },
        border = if (isSelected) BorderStroke(1.5.dp, MaterialTheme.colorScheme.primary) else null,
        modifier = Modifier
            .fillMaxWidth()
            .clickable(onClick = onClick),
    ) {
        Column(
            modifier = Modifier.padding(14.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp),
        ) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(10.dp),
            ) {
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = packMode.label,
                        style = MaterialTheme.typography.titleSmall,
                        fontWeight = FontWeight.SemiBold,
                    )
                    Text(
                        text = packMode.description,
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                    )
                }
                RadioButton(
                    selected = isSelected,
                    onClick = onClick,
                )
            }

            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .background(
                        color = MaterialTheme.colorScheme.surface.copy(alpha = 0.5f),
                        shape = RoundedCornerShape(12.dp),
                    )
                    .padding(horizontal = 12.dp, vertical = 10.dp),
                horizontalArrangement = Arrangement.SpaceAround,
                verticalAlignment = Alignment.CenterVertically,
            ) {
                sampleApps.take(4).forEach { app ->
                    FastAppIconTile(
                        app = app,
                        iconSizeDp = 42f,
                        iconShape = IconShapeOption.ROUNDED_SQUARE,
                        showLabel = false,
                        onWallpaper = false,
                        onClick = onClick,
                        onLongClick = null,
                        iconPackMode = packMode,
                        customIconPackPackage = "",
                    )
                }
            }
        }
    }
}

@Composable
private fun CustomIconPackPreviewCard(
    pack: InstalledIconPack,
    isSelected: Boolean,
    sampleApps: List<AppInfo>,
    onClick: () -> Unit,
) {
    val context = LocalContext.current
    var sampleBitmaps by remember(pack.packageName) { mutableStateOf<List<ImageBitmap>>(emptyList()) }

    LaunchedEffect(pack.packageName, sampleApps) {
        val loaded = withContext(Dispatchers.IO) {
            AppIconCache.loadIconPackSampleIcons(context, pack.packageName, sampleApps)
        }
        sampleBitmaps = loaded
    }

    Surface(
        shape = RoundedCornerShape(16.dp),
        color = if (isSelected) {
            MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.68f)
        } else {
            MaterialTheme.colorScheme.surfaceContainerLow
        },
        border = if (isSelected) BorderStroke(1.5.dp, MaterialTheme.colorScheme.primary) else null,
        modifier = Modifier
            .fillMaxWidth()
            .clickable(onClick = onClick),
    ) {
        Column(
            modifier = Modifier.padding(14.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp),
        ) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(12.dp),
            ) {
                if (pack.icon != null) {
                    Image(
                        bitmap = pack.icon,
                        contentDescription = pack.label,
                        modifier = Modifier
                            .size(36.dp)
                            .clip(CircleShape),
                    )
                } else {
                    Icon(
                        imageVector = Icons.Default.Apps,
                        contentDescription = null,
                        tint = MaterialTheme.colorScheme.primary,
                        modifier = Modifier.size(26.dp),
                    )
                }
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = pack.label,
                        style = MaterialTheme.typography.titleSmall,
                        fontWeight = FontWeight.SemiBold,
                    )
                    Text(
                        text = pack.packageName,
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                    )
                }
                RadioButton(
                    selected = isSelected,
                    onClick = onClick,
                )
            }

            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .background(
                        color = MaterialTheme.colorScheme.surface.copy(alpha = 0.5f),
                        shape = RoundedCornerShape(12.dp),
                    )
                    .padding(horizontal = 12.dp, vertical = 10.dp),
                horizontalArrangement = Arrangement.SpaceAround,
                verticalAlignment = Alignment.CenterVertically,
            ) {
                if (sampleBitmaps.isNotEmpty()) {
                    sampleBitmaps.forEach { bmp ->
                        Image(
                            bitmap = bmp,
                            contentDescription = null,
                            modifier = Modifier
                                .size(42.dp)
                                .clip(RoundedCornerShape(10.dp)),
                        )
                    }
                } else {
                    sampleApps.take(4).forEach { app ->
                        FastAppIconTile(
                            app = app,
                            iconSizeDp = 42f,
                            iconShape = IconShapeOption.ROUNDED_SQUARE,
                            showLabel = false,
                            onWallpaper = false,
                            onClick = onClick,
                            onLongClick = null,
                            iconPackMode = IconPackOption.CUSTOM_PACK,
                            customIconPackPackage = pack.packageName,
                        )
                    }
                }
            }
        }
    }
}
