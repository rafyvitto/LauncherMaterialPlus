package com.rafyvitto.MotoFoldcher.ui.fold

import android.content.Context
import android.content.Intent
import android.net.Uri
import android.os.Build
import android.os.SystemClock
import android.provider.CalendarContract
import android.provider.Settings
import android.view.HapticFeedbackConstants
import android.widget.Toast
import androidx.compose.ui.res.stringResource
import com.rafyvitto.MotoFoldcher.R
import com.rafyvitto.MotoFoldcher.fold.updateLauncherSettings
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.Animatable
import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.VectorConverter
import androidx.compose.animation.core.animateDpAsState
import androidx.compose.animation.core.animateFloat
import com.rafyvitto.MotoFoldcher.ui.theme.IconGesture
import com.rafyvitto.MotoFoldcher.ui.theme.iconGesture
import androidx.compose.animation.core.FiniteAnimationSpec
import androidx.compose.animation.core.snap
import androidx.compose.animation.EnterExitState
import androidx.compose.animation.EnterTransition
import androidx.compose.animation.ExitTransition
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.animateIntOffsetAsState
import androidx.compose.animation.core.FastOutLinearInEasing
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.LinearOutSlowInEasing
import androidx.compose.animation.core.MutableTransitionState
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.spring
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.scaleIn
import androidx.compose.animation.scaleOut
import androidx.compose.animation.slideInVertically
import androidx.compose.animation.slideOutVertically
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.ExperimentalFoundationApi
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.combinedClickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.gestures.awaitEachGesture
import androidx.compose.foundation.gestures.awaitFirstDown
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ColumnScope
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.items
import androidx.compose.foundation.lazy.grid.itemsIndexed
import androidx.compose.foundation.pager.HorizontalPager
import androidx.compose.foundation.pager.PagerState
import androidx.compose.foundation.pager.rememberPagerState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.Edit
import androidx.compose.material.icons.filled.Home
import androidx.compose.material.icons.filled.Widgets
import androidx.compose.material.icons.automirrored.outlined.KeyboardArrowLeft
import androidx.compose.material.icons.automirrored.outlined.KeyboardArrowRight
import androidx.compose.material.icons.outlined.Apps
import androidx.compose.material.icons.outlined.CenterFocusWeak
import androidx.compose.material.icons.outlined.DeleteOutline
import androidx.compose.material.icons.outlined.DevicesFold
import androidx.compose.material.icons.outlined.CreateNewFolder
import androidx.compose.material.icons.outlined.FolderOpen
import androidx.compose.material.icons.outlined.Home
import androidx.compose.material.icons.outlined.Info
import androidx.compose.material.icons.outlined.Lock
import androidx.compose.material.icons.outlined.LockOpen
import androidx.compose.material.icons.outlined.Mic
import androidx.compose.material.icons.outlined.Palette
import androidx.compose.material.icons.outlined.PushPin
import androidx.compose.material.icons.outlined.Search
import androidx.compose.material.icons.outlined.Settings
import androidx.compose.material.icons.outlined.ShoppingBag
import androidx.compose.material.icons.outlined.Splitscreen
import androidx.compose.material.icons.outlined.VisibilityOff
import androidx.compose.material.icons.outlined.Widgets
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.LocalContentColor
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.snapshotFlow
import androidx.compose.runtime.staticCompositionLocalOf
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.SideEffect
import androidx.compose.runtime.compositionLocalOf
import androidx.compose.runtime.getValue
import androidx.compose.runtime.key
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.mutableStateMapOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.rememberUpdatedState
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.clipToBounds
import androidx.compose.ui.draw.drawWithCache
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Rect
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.ColorFilter
import androidx.compose.ui.graphics.ColorMatrix
import androidx.compose.ui.graphics.FilterQuality
import androidx.compose.ui.graphics.PathEffect
import androidx.compose.ui.graphics.Shadow
import androidx.compose.ui.graphics.Shape
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.TransformOrigin
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.graphics.lerp
import androidx.compose.ui.graphics.luminance
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.hapticfeedback.HapticFeedback
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.ui.input.nestedscroll.NestedScrollConnection
import androidx.compose.ui.input.nestedscroll.NestedScrollSource
import androidx.compose.ui.input.nestedscroll.nestedScroll
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.layout.boundsInRoot
import kotlinx.coroutines.launch
import androidx.compose.ui.layout.onGloballyPositioned
import androidx.compose.ui.layout.LayoutCoordinates
import androidx.compose.ui.layout.onPlaced
import androidx.compose.ui.layout.onSizeChanged
import androidx.compose.ui.layout.layout
import androidx.compose.ui.platform.LocalConfiguration
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.platform.LocalHapticFeedback
import androidx.compose.ui.platform.LocalView
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.IntOffset
import androidx.compose.ui.unit.IntSize
import androidx.compose.ui.unit.toSize
import androidx.compose.ui.unit.Velocity
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.window.Popup
import androidx.compose.ui.window.PopupProperties
import androidx.compose.ui.zIndex
import com.rafyvitto.MotoFoldcher.fold.AppInfo
import com.rafyvitto.MotoFoldcher.fold.AppShortcutItem
import com.rafyvitto.MotoFoldcher.fold.FoldDockLayout
import com.rafyvitto.MotoFoldcher.fold.FoldDockMode
import com.rafyvitto.MotoFoldcher.fold.FoldHomeLayout
import com.rafyvitto.MotoFoldcher.fold.FoldPageOrder
import com.rafyvitto.MotoFoldcher.fold.FoldPagePairs
import com.rafyvitto.MotoFoldcher.fold.FoldScreenState
import com.rafyvitto.MotoFoldcher.fold.FoldTransitionState
import com.rafyvitto.MotoFoldcher.fold.FolderOpenAnimation
import com.rafyvitto.MotoFoldcher.fold.FolderGesture
import com.rafyvitto.MotoFoldcher.fold.FolderGestures
import com.rafyvitto.MotoFoldcher.fold.FolderPopupMode
import com.rafyvitto.MotoFoldcher.fold.HomeDragState
import com.rafyvitto.MotoFoldcher.fold.HomeFolderEntry
import com.rafyvitto.MotoFoldcher.fold.HomeFolderSlots
import com.rafyvitto.MotoFoldcher.fold.HomeGridFit
import com.rafyvitto.MotoFoldcher.fold.NestedFolders
import com.rafyvitto.MotoFoldcher.fold.HomeFolderLogic
import com.rafyvitto.MotoFoldcher.fold.HomeReorderLogic
import com.rafyvitto.MotoFoldcher.fold.HomeSwipeAnimation
import com.rafyvitto.MotoFoldcher.fold.PopupMenuAnimation
import com.rafyvitto.MotoFoldcher.fold.HotseatLogic
import com.rafyvitto.MotoFoldcher.fold.IconPackOption
import com.rafyvitto.MotoFoldcher.fold.IconShapeOption
import com.rafyvitto.MotoFoldcher.fold.LauncherSettings
import com.rafyvitto.MotoFoldcher.fold.LauncherStyle
import com.rafyvitto.MotoFoldcher.fold.PinnedWidgetEntry
import com.rafyvitto.MotoFoldcher.fold.WidgetSlot
import com.rafyvitto.MotoFoldcher.fold.WidgetStackLogic
import com.rafyvitto.MotoFoldcher.fold.Posture
import com.rafyvitto.MotoFoldcher.fold.SearchBarCornerStyle
import com.rafyvitto.MotoFoldcher.fold.SearchBarLook
import com.rafyvitto.MotoFoldcher.fold.SearchBarPlacement
import com.rafyvitto.MotoFoldcher.fold.SearchBarProvider
import com.rafyvitto.MotoFoldcher.fold.SurfaceStyleOption
import com.rafyvitto.MotoFoldcher.fold.SurfaceTintOption
import com.rafyvitto.MotoFoldcher.fold.foldFixedHalfTransform
import com.rafyvitto.MotoFoldcher.fold.foldPaneTransform
import com.rafyvitto.MotoFoldcher.fold.foldWaveItemEffect
import com.rafyvitto.MotoFoldcher.fold.launchAppShortcut
import com.rafyvitto.MotoFoldcher.fold.rememberAppShortcuts
import com.rafyvitto.MotoFoldcher.fold.rememberHasAppWidgets
import com.rafyvitto.MotoFoldcher.fold.rememberResolvedAppIcon
import com.rafyvitto.MotoFoldcher.ui.theme.ExpressiveFloatingToolbar
import com.rafyvitto.MotoFoldcher.ui.theme.ExpressiveShapeMath
import com.rafyvitto.MotoFoldcher.ui.theme.ExpressiveToolbarActionButton
import com.rafyvitto.MotoFoldcher.ui.theme.FrostedGlassMath
import com.rafyvitto.MotoFoldcher.ui.theme.LocalHomeHazeState
import com.rafyvitto.MotoFoldcher.ui.theme.LocalThemeSpec
import com.rafyvitto.MotoFoldcher.ui.theme.M3ExpressiveMotion
import com.rafyvitto.MotoFoldcher.ui.theme.PopupWindowBlurEffect
import com.rafyvitto.MotoFoldcher.ui.theme.ThemedPanel
import com.rafyvitto.MotoFoldcher.ui.theme.contentColorForSurface
import com.rafyvitto.MotoFoldcher.ui.theme.frostedAcrylicBevel
import com.rafyvitto.MotoFoldcher.ui.theme.frostedWallpaperBackdrop
import com.rafyvitto.MotoFoldcher.ui.theme.glassEdge
import com.rafyvitto.MotoFoldcher.ui.theme.liquidGlassLensRim
import com.rafyvitto.MotoFoldcher.ui.theme.LocalHomeBackdropHazeState
import com.rafyvitto.MotoFoldcher.ui.theme.HOME_BACKDROP_PAGES_Z
import com.rafyvitto.MotoFoldcher.ui.theme.liquidGlassHazeBackdrop
import com.rafyvitto.MotoFoldcher.ui.theme.material3FrostedBackdrop
import dev.chrisbanes.haze.hazeSource
import com.rafyvitto.MotoFoldcher.ui.theme.rememberAccentColors
import com.rafyvitto.MotoFoldcher.ui.theme.resolveCustomSurfaceColor
import com.rafyvitto.MotoFoldcher.ui.theme.toExpressiveShape
import com.rafyvitto.MotoFoldcher.ui.theme.toRoundedShape
import kotlinx.coroutines.NonCancellable
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.collectLatest
import kotlinx.coroutines.flow.distinctUntilChanged
import kotlinx.coroutines.withContext
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale
import kotlin.math.abs
import kotlin.math.roundToInt

private val WallpaperTextShadow = Shadow(
    color = Color.Black.copy(alpha = 0.65f),
    offset = Offset(0f, 2f),
    blurRadius = 6f,
)

private val GrayscaleColorFilter: ColorFilter = ColorFilter.colorMatrix(
    ColorMatrix().apply { setToSaturation(0f) },
)

/** CompositionLocal letting any Home/Dock/Drawer app long-press menu open Widget Picker filtered to that app. */
val LocalOpenAppWidgets = compositionLocalOf<((String) -> Unit)?> { null }

/**
 * Draws the optional top status-bar contrast gradient shadow and bottom wallpaper depth vignette
 * using [Modifier.drawWithCache] so Brushes are allocated only on size/preference changes.
 */
fun Modifier.wallpaperDepthAndTopShadow(
    showTopShadow: Boolean,
    topShadowStrength: Float,
    depthEffect: Boolean,
): Modifier {
    if (!showTopShadow && !depthEffect) return this
    return this.drawWithCache {
        val topBrush = if (showTopShadow) {
            val s = topShadowStrength.coerceIn(0.15f, 0.85f)
            Brush.verticalGradient(
                colorStops = arrayOf(
                    0.0f to Color.Black.copy(alpha = s),
                    0.12f to Color.Black.copy(alpha = s * 0.45f),
                    0.28f to Color.Transparent,
                ),
                startY = 0f,
                endY = size.height,
            )
        } else {
            null
        }
        val depthBrush = if (depthEffect) {
            Brush.verticalGradient(
                colorStops = arrayOf(
                    0.0f to Color.Transparent,
                    0.78f to Color.Transparent,
                    1.0f to Color.Black.copy(alpha = 0.24f),
                ),
                startY = 0f,
                endY = size.height,
            )
        } else {
            null
        }
        onDrawBehind {
            if (topBrush != null) drawRect(topBrush)
            if (depthBrush != null) drawRect(depthBrush)
        }
    }
}

/**
 * Hardware-accelerated Draw-phase page swipe animation for [HorizontalPager].
 * Isolated from foldable hinge animations ([isFoldAnimating]) and reads
 * [PagerState.getOffsetDistanceInPages] strictly inside [graphicsLayer] for zero recompositions.
 */
fun Modifier.homePageTransition(
    pagerState: PagerState,
    pageIndex: Int,
    animation: HomeSwipeAnimation,
    isFoldAnimating: Boolean = false,
): Modifier {
    if (animation == HomeSwipeAnimation.SLIDE || isFoldAnimating) return this
    val baseModifier = if (animation == HomeSwipeAnimation.STACK) {
        this.zIndex(-pageIndex.toFloat())
    } else {
        this
    }
    return baseModifier.graphicsLayer {
        val pageOffset = pagerState.getOffsetDistanceInPages(pageIndex).coerceIn(-1.25f, 1.25f)
        val absOffset = abs(pageOffset).coerceIn(0f, 1f)
        when (animation) {
            HomeSwipeAnimation.SLIDE -> Unit
            HomeSwipeAnimation.DEPTH -> {
                // Classic ViewPager2 ZoomOutPageTransformer (symmetric, zero overlap)
                val scale = 1f - 0.10f * absOffset
                scaleX = scale
                scaleY = scale
                alpha = (1f - 0.38f * absOffset).coerceIn(0.45f, 1f)
            }
            HomeSwipeAnimation.SCALE_FADE -> {
                val scale = 1f - 0.08f * absOffset
                scaleX = scale
                scaleY = scale
                translationY = absOffset * 14.dp.toPx()
                alpha = (1f - 0.42f * absOffset).coerceIn(0.4f, 1f)
            }
            HomeSwipeAnimation.FADE -> {
                alpha = (1f - absOffset * 0.85f).coerceIn(0.15f, 1f)
            }
            HomeSwipeAnimation.CUBE -> {
                // Gentle centered carousel perspective (never uses foldable book-hinge pivots)
                cameraDistance = 16f * density
                rotationY = 10f * pageOffset
                transformOrigin = TransformOrigin.Center
                val scale = 1f - 0.07f * absOffset
                scaleX = scale
                scaleY = scale
                alpha = (1f - 0.25f * absOffset).coerceIn(0.6f, 1f)
            }
            HomeSwipeAnimation.STACK -> {
                if (pageOffset > 0f) {
                    val scale = 1f - 0.09f * absOffset
                    scaleX = scale
                    scaleY = scale
                    translationX = -pageOffset * size.width * 0.45f
                    alpha = if (absOffset >= 0.98f) 0f else (1f - 0.45f * absOffset).coerceIn(0.35f, 1f)
                }
            }
        }
    }
}

@Composable
fun LawnchairAtAGlance(
    screenState: FoldScreenState,
    homeLayout: FoldHomeLayout,
    showPostureChip: Boolean,
    modifier: Modifier = Modifier,
) {
    val context = LocalContext.current
    val spec = LocalThemeSpec.current
    val dateText = remember {
        SimpleDateFormat("EEE, MMM d", Locale.getDefault()).format(Date())
    }

    Column(
        modifier = modifier
            .fillMaxWidth()
            .padding(horizontal = 8.dp, vertical = 6.dp)
            .clickable {
                val calIntent = Intent(Intent.ACTION_MAIN).apply {
                    addCategory(Intent.CATEGORY_APP_CALENDAR)
                }
                val fallback = Intent(Intent.ACTION_VIEW).apply {
                    data = CalendarContract.CONTENT_URI.buildUpon().appendPath("time").build()
                }
                runCatching { context.startActivity(calIntent) }.onFailure {
                    runCatching { context.startActivity(fallback) }
                }
            },
    ) {
        Text(
            text = dateText,
            style = TextStyle(
                color = Color.White,
                fontSize = if (spec.boldHeadlines) 25.sp else 23.sp,
                fontWeight = if (spec.boldHeadlines) FontWeight.SemiBold else FontWeight.Normal,
                shadow = WallpaperTextShadow,
            ),
        )
        if (showPostureChip) {
            Spacer(modifier = Modifier.height(2.dp))
            Text(
                text = when (screenState.posture) {
                    Posture.FOLDED_COVER -> "Cover display"
                    Posture.UNFOLDED_TABLET -> "Unfolded • ${homeLayout.label}"
                    Posture.HALF_OPENED_TENT -> "Flex mode • ${homeLayout.label}"
                },
                style = TextStyle(
                    color = Color.White.copy(alpha = 0.85f),
                    fontSize = 12.sp,
                    fontWeight = FontWeight.Medium,
                    shadow = WallpaperTextShadow,
                ),
            )
        }
    }
}

@OptIn(ExperimentalFoundationApi::class)
@Composable
fun LawnchairQsbBar(
    settings: LauncherSettings,
    onOpenSearch: () -> Unit,
    onLaunchAppPair: () -> Unit,
    modifier: Modifier = Modifier,
    isCompactCover: Boolean = false,
    isUnfoldedFullWidth: Boolean = false,
    isFoldableDevice: Boolean = true,
    onOpenSearchSettings: (() -> Unit)? = null,
    /** False for previews: a widget view can only be shown in one place at a time. */
    allowHostedWidget: Boolean = true,
) {
    // Pixel Search widget mode: show the Pixel Search app's own widget in place of the drawn bar.
    val widgetController = LocalLauncherWidgetController.current
    if (allowHostedWidget && widgetController != null &&
        settings.searchBarProvider == SearchBarProvider.PIXEL_SEARCH && settings.searchBarPixelWidgetId > 0
    ) {
        val widgetId = settings.searchBarPixelWidgetId
        val info = remember(widgetController, widgetId) { boundPixelSearchWidgetInfo(widgetController, widgetId) }
        if (info != null) {
            // Give the widget a full Home row's height, as on a Home page; squeezing it to the drawn
            // bar's 46 dp made its layout clip and misalign.
            val density = LocalDensity.current
            val naturalHeight = maxOf(with(density) { info.minHeight.toDp() }, 72.dp).coerceAtMost(120.dp)
            PixelSearchWidgetHost(
                controller = widgetController,
                widgetId = widgetId,
                info = info,
                settings = settings,
                modifier = modifier
                    .padding(
                        horizontal = settings.searchBarSidePaddingDp.coerceIn(0f, 48f).dp,
                        vertical = settings.searchBarVerticalPaddingDp.coerceIn(0f, 24f).dp,
                    )
                    .then(
                        if (isUnfoldedFullWidth) {
                            Modifier.widthIn(max = 500.dp).fillMaxWidth()
                        } else {
                            Modifier.fillMaxWidth().padding(horizontal = if (isCompactCover) 10.dp else 0.dp)
                        },
                    )
                    .height(naturalHeight),
            )
            return
        }
    }
    val context = LocalContext.current
    val spec = LocalThemeSpec.current
    val accent = rememberAccentColors()
    val isDarkSurface = MaterialTheme.colorScheme.surface.luminance() < 0.5f
    val isClassicGoogle = settings.searchBarLook == SearchBarLook.DEFAULT_GOOGLE ||
        settings.searchBarLook == SearchBarLook.LIQUID_GLASS
    val isExplicitLiquidQsb = settings.searchBarLook == SearchBarLook.LIQUID_GLASS ||
        settings.searchBarCornerStyle == SearchBarCornerStyle.GLASS
    val isExplicitFrostedQsb = settings.searchBarLook == SearchBarLook.FROSTED_GLASS

    // The user's "Search bar shape & surface" choice always decides the shape (it used to be
    // overridden by the theme's uniform corners and by the Liquid Glass look).
    val barShape = when (settings.searchBarCornerStyle) {
        SearchBarCornerStyle.PILL, SearchBarCornerStyle.GLASS -> CircleShape
        SearchBarCornerStyle.ROUNDED -> RoundedCornerShape(spec.uniformCorner ?: if (isCompactCover) 24.dp else 20.dp)
    }
    // Likewise the chosen look decides the surface: glass only for the glass looks, solid for Material You
    // and Default Google even on a glass launcher theme (switching theme resets the look to match it).
    val useGlassBar = isExplicitLiquidQsb || isExplicitFrostedQsb
    val qsbStyleOverride = when {
        isExplicitLiquidQsb -> LauncherStyle.LIQUID_GLASS
        isExplicitFrostedQsb -> LauncherStyle.FROSTED_GLASS
        spec.isTranslucent -> LauncherStyle.EXPRESSIVE
        else -> null
    }
    val fieldColor = when {
        settings.searchBarLook == SearchBarLook.DEFAULT_GOOGLE -> if (isDarkSurface) Color(0xFF303134) else Color.White
        spec.accentChrome -> accent.field
        else -> MaterialTheme.colorScheme.surfaceContainerHigh
    }
    val contentTint = when {
        useGlassBar -> if (isDarkSurface) Color.White else Color(0xFF141821)
        isClassicGoogle -> if (isDarkSurface) Color(0xFFE8EAED) else Color(0xFF5F6368)
        spec.accentChrome -> accent.onField
        else -> MaterialTheme.colorScheme.onSurfaceVariant
    }

    val placeholder = when (settings.searchBarProvider) {
        SearchBarProvider.GOOGLE -> stringResource(R.string.search_google)
        SearchBarProvider.DUCKDUCKGO -> stringResource(R.string.search_duckduckgo)
        SearchBarProvider.APP_SEARCH -> stringResource(R.string.search_apps)
        SearchBarProvider.PIXEL_SEARCH -> stringResource(R.string.search_pixel)
    }

    // Match sleek pill width & height with the Dock on both outer cover and unfolded inner screens
    val barModifier = modifier
        // Home Search Bar -> Padding: user-chosen space to the screen edges and above/below the bar.
        .padding(
            horizontal = settings.searchBarSidePaddingDp.coerceIn(0f, 48f).dp,
            vertical = settings.searchBarVerticalPaddingDp.coerceIn(0f, 24f).dp,
        )
        .then(
            if (isUnfoldedFullWidth) {
                Modifier.widthIn(max = 500.dp).fillMaxWidth()
            } else {
                Modifier.fillMaxWidth().padding(horizontal = if (isCompactCover) 10.dp else 0.dp)
            },
        )
        .height(46.dp)
        .clip(barShape)
        .combinedClickable(
            onClick = {
                launchSearchForProvider(
                    context = context,
                    provider = settings.searchBarProvider,
                    onOpenAppDrawerSearch = onOpenSearch,
                )
            },
            onLongClick = onOpenSearchSettings,
        )

    val rowContent: @Composable () -> Unit = {
        Row(
            modifier = Modifier
                .fillMaxSize()
                .padding(start = 16.dp, end = 8.dp),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            if (settings.searchBarProvider == SearchBarProvider.GOOGLE) {
                if (isClassicGoogle) {
                    ClassicGoogleGLogo(modifier = Modifier.size(22.dp))
                } else {
                    Surface(
                        shape = CircleShape,
                        color = MaterialTheme.colorScheme.primaryContainer,
                        contentColor = MaterialTheme.colorScheme.onPrimaryContainer,
                        modifier = Modifier.size(30.dp),
                    ) {
                        Box(contentAlignment = Alignment.Center) {
                            Text(
                                text = "G",
                                fontWeight = FontWeight.Bold,
                                fontSize = 15.sp,
                            )
                        }
                    }
                }
            } else {
                Icon(
                    imageVector = Icons.Outlined.Search,
                    contentDescription = stringResource(R.string.search_cd),
                    tint = if (isClassicGoogle) Color(0xFF4285F4) else MaterialTheme.colorScheme.primary,
                    modifier = Modifier.size(22.dp),
                )
            }
            Spacer(modifier = Modifier.width(12.dp))
            Text(
                text = placeholder,
                color = contentTint.copy(alpha = if (isClassicGoogle) 0.85f else 0.78f),
                fontSize = 15.sp,
                modifier = Modifier.weight(1f),
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
            )
            if (settings.showSearchVoice) {
                IconButton(
                    onClick = { launchVoiceSearch(context) },
                    modifier = Modifier.size(38.dp),
                ) {
                    if (isClassicGoogle) {
                        ClassicGoogleMicIcon(modifier = Modifier.size(20.dp))
                    } else {
                        Icon(
                            imageVector = Icons.Outlined.Mic,
                            contentDescription = stringResource(R.string.search_voice_cd),
                            tint = contentTint,
                            modifier = Modifier.size(21.dp),
                        )
                    }
                }
            }
            if (settings.showSearchLens) {
                IconButton(
                    onClick = { launchGoogleLens(context) },
                    modifier = Modifier.size(38.dp),
                ) {
                    if (isClassicGoogle) {
                        ClassicGoogleLensIcon(modifier = Modifier.size(20.dp))
                    } else {
                        Icon(
                            imageVector = Icons.Outlined.CenterFocusWeak,
                            contentDescription = stringResource(R.string.search_lens_cd),
                            tint = contentTint,
                            modifier = Modifier.size(21.dp),
                        )
                    }
                }
            }
            if (isFoldableDevice && settings.showSearchAppPair) {
                if (spec.accentChrome && !isClassicGoogle) {
                    Surface(
                        shape = CircleShape,
                        color = accent.pill,
                        contentColor = accent.onPill,
                        modifier = Modifier.clickable(onClick = onLaunchAppPair),
                    ) {
                        Icon(
                            imageVector = Icons.Outlined.Splitscreen,
                            contentDescription = stringResource(R.string.search_app_pair_cd),
                            modifier = Modifier
                                .padding(horizontal = 10.dp, vertical = 6.dp)
                                .size(18.dp),
                        )
                    }
                } else {
                    IconButton(onClick = onLaunchAppPair, modifier = Modifier.size(38.dp)) {
                        Icon(
                            imageVector = Icons.Outlined.Splitscreen,
                            contentDescription = stringResource(R.string.search_app_pair_cd),
                            tint = contentTint,
                            modifier = Modifier.size(20.dp),
                        )
                    }
                }
            }
        }
    }

    Box(
        modifier = Modifier.fillMaxWidth(),
        contentAlignment = Alignment.Center,
    ) {
        if (isClassicGoogle && !useGlassBar) {
            Surface(
                shape = barShape,
                color = fieldColor,
                contentColor = contentTint,
                shadowElevation = 4.dp,
                border = BorderStroke(
                    width = 1.dp,
                    color = if (isDarkSurface) Color(0xFF5F6368).copy(alpha = 0.45f) else Color(0xFFDADCE0),
                ),
                modifier = barModifier,
            ) {
                rowContent()
            }
        } else {
            ThemedPanel(
                shape = barShape,
                settings = settings,
                expressiveColor = fieldColor,
                contentColor = contentTint,
                alphaOverride = when {
                    !useGlassBar -> 0.96f
                    isExplicitFrostedQsb -> (settings.glassOpacity + 0.08f).coerceIn(0.30f, 0.58f)
                    else -> (settings.glassOpacity + 0.06f).coerceIn(0.22f, 0.64f)
                },
                styleOverride = qsbStyleOverride,
                modifier = barModifier,
            ) {
                rowContent()
            }
        }
    }
}

@Composable
private fun ClassicGoogleGLogo(modifier: Modifier = Modifier) {
    Canvas(modifier = modifier) {
        val stroke = size.minDimension * 0.22f
        val inset = stroke / 2f
        val arcSize = Size(size.width - stroke, size.height - stroke)
        val topLeft = Offset(inset, inset)
        // Red top-right
        drawArc(
            color = Color(0xFFEA4335),
            startAngle = -140f,
            sweepAngle = 95f,
            useCenter = false,
            topLeft = topLeft,
            size = arcSize,
            style = Stroke(width = stroke, cap = StrokeCap.Butt),
        )
        // Yellow left
        drawArc(
            color = Color(0xFFFBBC05),
            startAngle = 140f,
            sweepAngle = 80f,
            useCenter = false,
            topLeft = topLeft,
            size = arcSize,
            style = Stroke(width = stroke, cap = StrokeCap.Butt),
        )
        // Green bottom
        drawArc(
            color = Color(0xFF34A853),
            startAngle = 45f,
            sweepAngle = 95f,
            useCenter = false,
            topLeft = topLeft,
            size = arcSize,
            style = Stroke(width = stroke, cap = StrokeCap.Butt),
        )
        // Blue lower-right + crossbar
        drawArc(
            color = Color(0xFF4285F4),
            startAngle = -5f,
            sweepAngle = 52f,
            useCenter = false,
            topLeft = topLeft,
            size = arcSize,
            style = Stroke(width = stroke, cap = StrokeCap.Butt),
        )
        drawLine(
            color = Color(0xFF4285F4),
            start = Offset(size.width * 0.52f, size.height * 0.50f),
            end = Offset(size.width - inset, size.height * 0.50f),
            strokeWidth = stroke,
            cap = StrokeCap.Butt,
        )
    }
}

@Composable
private fun ClassicGoogleMicIcon(modifier: Modifier = Modifier) {
    Canvas(modifier = modifier) {
        val w = size.width
        val h = size.height
        val stroke = w * 0.11f
        // Blue capsule
        drawRoundRect(
            color = Color(0xFF4285F4),
            topLeft = Offset(w * 0.36f, h * 0.12f),
            size = Size(w * 0.28f, h * 0.44f),
            cornerRadius = CornerRadius(w * 0.14f, w * 0.14f),
        )
        // Yellow left arc
        drawArc(
            color = Color(0xFFFBBC05),
            startAngle = 125f,
            sweepAngle = 55f,
            useCenter = false,
            topLeft = Offset(w * 0.22f, h * 0.24f),
            size = Size(w * 0.56f, h * 0.46f),
            style = Stroke(width = stroke, cap = StrokeCap.Round),
        )
        // Red right/bottom arc
        drawArc(
            color = Color(0xFFEA4335),
            startAngle = 0f,
            sweepAngle = 125f,
            useCenter = false,
            topLeft = Offset(w * 0.22f, h * 0.24f),
            size = Size(w * 0.56f, h * 0.46f),
            style = Stroke(width = stroke, cap = StrokeCap.Round),
        )
        // Green stem
        drawLine(
            color = Color(0xFF34A853),
            start = Offset(w * 0.5f, h * 0.70f),
            end = Offset(w * 0.5f, h * 0.88f),
            strokeWidth = stroke,
            cap = StrokeCap.Round,
        )
    }
}

@Composable
private fun ClassicGoogleLensIcon(modifier: Modifier = Modifier) {
    Canvas(modifier = modifier) {
        val w = size.width
        val h = size.height
        val stroke = w * 0.11f
        val inset = w * 0.14f
        val boxSize = Size(w - inset * 2f, h - inset * 2f)
        val tl = Offset(inset, inset)
        // Top-left yellow corner arc
        drawArc(Color(0xFFFBBC05), 180f, 80f, false, tl, boxSize, style = Stroke(stroke, cap = StrokeCap.Round))
        // Top-right red corner arc
        drawArc(Color(0xFFEA4335), 270f, 80f, false, tl, boxSize, style = Stroke(stroke, cap = StrokeCap.Round))
        // Bottom-left blue corner arc
        drawArc(Color(0xFF4285F4), 90f, 80f, false, tl, boxSize, style = Stroke(stroke, cap = StrokeCap.Round))
        // Center blue lens dot
        drawCircle(color = Color(0xFF4285F4), radius = w * 0.14f, center = Offset(w * 0.5f, h * 0.5f))
        // Bottom-right green dot
        drawCircle(color = Color(0xFF34A853), radius = w * 0.08f, center = Offset(w * 0.76f, h * 0.76f))
    }
}

@Composable
fun LawnchairOverviewActions(
    visible: Boolean,
    settings: LauncherSettings,
    onOpenWallpaper: () -> Unit,
    onOpenWidgets: () -> Unit,
    onOpenSettings: () -> Unit,
    modifier: Modifier = Modifier,
) {
    AnimatedVisibility(
        visible = visible,
        enter = fadeIn(M3ExpressiveMotion.defaultEffects()) +
            slideInVertically(M3ExpressiveMotion.defaultSpatial()) { it / 2 } +
            scaleIn(initialScale = 0.90f, animationSpec = M3ExpressiveMotion.fastSpatial()),
        exit = fadeOut(M3ExpressiveMotion.fastEffects()) +
            slideOutVertically(M3ExpressiveMotion.fastSpatial()) { it / 2 },
        modifier = modifier,
    ) {
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 6.dp, vertical = 8.dp),
            contentAlignment = Alignment.Center,
        ) {
            ExpressiveFloatingToolbar(vibrant = true) {
                ExpressiveToolbarActionButton(
                    icon = Icons.Outlined.Palette,
                    label = stringResource(R.string.overview_style),
                    onClick = onOpenWallpaper,
                )
                ExpressiveToolbarActionButton(
                    icon = Icons.Outlined.Widgets,
                    label = stringResource(R.string.overview_widgets),
                    onClick = onOpenWidgets,
                )
                ExpressiveToolbarActionButton(
                    icon = Icons.Outlined.Settings,
                    label = stringResource(R.string.overview_settings),
                    onClick = onOpenSettings,
                )
            }
        }
    }
}

@Composable
fun OverviewPageManagerRow(
    pageCount: Int,
    activePageIndex: Int,
    defaultHomePageIndex: Int,
    onSelectPage: (Int) -> Unit,
    onSetDefaultPage: (Int) -> Unit,
    modifier: Modifier = Modifier,
) {
    Row(
        modifier = modifier
            .fillMaxWidth()
            .horizontalScroll(rememberScrollState())
            .padding(horizontal = 8.dp, vertical = 2.dp),
        horizontalArrangement = Arrangement.spacedBy(6.dp, Alignment.CenterHorizontally),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        repeat(pageCount) { idx ->
            val isSelected = idx == activePageIndex
            val isDefault = idx == defaultHomePageIndex
            val shape = RoundedCornerShape(14.dp)

            Surface(
                shape = shape,
                color = if (isSelected) {
                    MaterialTheme.colorScheme.surfaceContainerHigh
                } else {
                    Color.Black.copy(alpha = 0.50f)
                },
                border = BorderStroke(
                    width = if (isSelected) 1.5.dp else 1.dp,
                    color = if (isSelected) MaterialTheme.colorScheme.primary else Color.White.copy(alpha = 0.28f),
                ),
                modifier = Modifier
                    .clip(shape)
                    .clickable { onSelectPage(idx) },
            ) {
                Row(
                    modifier = Modifier.padding(horizontal = 10.dp, vertical = 5.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(4.dp),
                ) {
                    Text(
                        text = stringResource(R.string.overview_page_number, idx + 1),
                        style = MaterialTheme.typography.labelLarge,
                        fontWeight = if (isSelected) FontWeight.Bold else FontWeight.Medium,
                        color = if (isSelected) MaterialTheme.colorScheme.onSurface else Color.White,
                    )

                    IconButton(
                        onClick = { onSetDefaultPage(idx) },
                        modifier = Modifier.size(24.dp),
                    ) {
                        Icon(
                            imageVector = if (isDefault) Icons.Filled.Home else Icons.Outlined.Home,
                            contentDescription = stringResource(R.string.overview_set_default_page),
                            tint = if (isDefault) MaterialTheme.colorScheme.primary else Color.White.copy(alpha = 0.75f),
                            modifier = Modifier.size(16.dp),
                        )
                    }
                }
            }
        }
    }
}

/**
 * Lawnchair 16-dev / Launcher3 `OptionsPopupView`:
 * Floating Material 3 Expressive popup anchored directly at the long-pressed empty spot on Home
 * without shrinking the workspace or hiding the dock. Popup items are customizable in Home settings.
 */
@Composable
fun LawnchairHomeOptionsPopup(
    anchorInRoot: Offset?,
    settings: LauncherSettings,
    onOpenWallpaper: () -> Unit,
    onOpenWidgets: () -> Unit,
    onOpenSettings: () -> Unit,
    onEditHomeScreen: () -> Unit = {},
    onOpenAppDrawer: () -> Unit = {},
    onToggleLockLayout: () -> Unit = {},
    onOpenFoldableSettings: () -> Unit = {},
    onDismiss: () -> Unit,
    modifier: Modifier = Modifier,
    isFoldableDevice: Boolean = true,
) {
    val visible = anchorInRoot != null
    val popupState = remember { MutableTransitionState(false) }
    popupState.targetState = visible

    if (!popupState.currentState && !popupState.targetState) {
        return
    }

    val density = LocalDensity.current
    val spec = LocalThemeSpec.current
    val accent = rememberAccentColors()

    var lastAnchor by remember { mutableStateOf(Offset.Zero) }
    if (anchorInRoot != null) {
        lastAnchor = anchorInRoot
    }
    var containerSize by remember { mutableStateOf(IntSize.Zero) }
    var popupSize by remember { mutableStateOf(IntSize.Zero) }

    val bgAlpha by animateFloatAsState(
        targetValue = if (visible) 0.16f else 0f,
        animationSpec = tween(150),
        label = "HomeOptionsPopupBgAlpha",
    )

    Box(
        modifier = modifier
            .fillMaxSize()
            .background(Color.Black.copy(alpha = bgAlpha))
            .onSizeChanged { containerSize = it }
            .clickable(
                interactionSource = remember { MutableInteractionSource() },
                indication = null,
                onClick = onDismiss,
            ),
    ) {
        val popupWidthPx = if (popupSize.width > 0) popupSize.width else with(density) { 244.dp.roundToPx() }
        val popupHeightPx = if (popupSize.height > 0) popupSize.height else with(density) { 196.dp.roundToPx() }
        val marginX = with(density) { 16.dp.roundToPx() }
        val marginTop = with(density) { 56.dp.roundToPx() }
        val marginBottom = with(density) { 96.dp.roundToPx() }

        val maxX = (containerSize.width - popupWidthPx - marginX).coerceAtLeast(marginX)
        val maxY = (containerSize.height - popupHeightPx - marginBottom).coerceAtLeast(marginTop)
        val clampedX = (lastAnchor.x.roundToInt() - popupWidthPx / 2).coerceIn(marginX, maxX)
        val clampedY = (lastAnchor.y.roundToInt() - popupHeightPx / 2).coerceIn(marginTop, maxY)

        val pivotX = if (popupWidthPx > 0) {
            ((lastAnchor.x - clampedX) / popupWidthPx.toFloat()).coerceIn(0.1f, 0.9f)
        } else 0.5f
        val pivotY = if (popupHeightPx > 0) {
            ((lastAnchor.y - clampedY) / popupHeightPx.toFloat()).coerceIn(0.1f, 0.9f)
        } else 0.5f
        val popupPivot = TransformOrigin(pivotX, pivotY)

        val shape = RoundedCornerShape(spec.uniformCorner ?: ExpressiveShapeMath.MENU_GROUP_OUTER_DP.dp)
        val popupEnter = when (settings.popupMenuAnimation) {
            PopupMenuAnimation.SPRING_POP -> fadeIn(tween(140)) + scaleIn(
                initialScale = 0.50f,
                transformOrigin = popupPivot,
                animationSpec = spring(stiffness = Spring.StiffnessMediumLow, dampingRatio = Spring.DampingRatioMediumBouncy),
            )
            PopupMenuAnimation.GLIDE_REVEAL -> fadeIn(tween(200)) + slideInVertically(
                animationSpec = spring(stiffness = Spring.StiffnessMediumLow),
                initialOffsetY = { it / 2 },
            ) + scaleIn(initialScale = 0.90f, transformOrigin = popupPivot, animationSpec = spring(stiffness = Spring.StiffnessMediumLow))
            PopupMenuAnimation.FADE -> fadeIn(tween(240, easing = LinearOutSlowInEasing))
            PopupMenuAnimation.INSTANT -> fadeIn(tween(20))
        }
        val popupExit = when (settings.popupMenuAnimation) {
            PopupMenuAnimation.SPRING_POP -> fadeOut(tween(100)) + scaleOut(
                targetScale = 0.70f,
                transformOrigin = popupPivot,
                animationSpec = spring(stiffness = Spring.StiffnessHigh),
            )
            PopupMenuAnimation.GLIDE_REVEAL -> fadeOut(tween(140)) + slideOutVertically(
                animationSpec = tween(140),
            ) { it / 3 }
            PopupMenuAnimation.FADE -> fadeOut(tween(160, easing = FastOutLinearInEasing))
            PopupMenuAnimation.INSTANT -> fadeOut(tween(20))
        }

        AnimatedVisibility(
            visibleState = popupState,
            enter = popupEnter,
            exit = popupExit,
            modifier = Modifier
                .offset { IntOffset(clampedX, clampedY) }
                .onSizeChanged { popupSize = it },
        ) {
                val anyVisible = settings.popupShowWallpaper ||
                    settings.popupShowWidgets ||
                    settings.popupShowHomeSettings ||
                    settings.popupShowAppDrawer ||
                    settings.popupShowLockLayout ||
                    (isFoldableDevice && settings.popupShowFoldableSettings)

                val homeHazeState = LocalHomeHazeState.current
                ThemedPanel(
                    shape = shape,
                    settings = settings,
                    expressiveColor = if (spec.accentChrome) accent.panel else MaterialTheme.colorScheme.surfaceContainerHigh,
                    contentColor = if (spec.accentChrome) accent.onPanel else MaterialTheme.colorScheme.onSurface,
                    alphaOverride = when {
                        spec.frosted -> (settings.glassOpacity + 0.14f).coerceIn(0.30f, 0.62f)
                        spec.glass -> (settings.glassOpacity + 0.08f).coerceIn(0.24f, 0.58f)
                        else -> 0.98f
                    },
                    hazeState = if (spec.isTranslucent) homeHazeState else null,
                    modifier = Modifier
                        .width(244.dp)
                        .then(
                            if (!spec.isTranslucent) {
                                Modifier.border(
                                    width = 1.dp,
                                    color = if (spec.accentChrome) {
                                        accent.onPanel.copy(alpha = 0.16f)
                                    } else {
                                        MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.45f)
                                    },
                                    shape = shape,
                                )
                            } else {
                                Modifier
                            },
                        ),
                ) {
                    val labelEditHome = stringResource(R.string.home_popup_edit_home)
                    val labelWallpaperStyle = stringResource(R.string.home_popup_wallpaper_style)
                    val labelWidgets = stringResource(R.string.home_popup_widgets)
                    val labelAppDrawer = stringResource(R.string.home_popup_app_drawer)
                    val labelFoldableSettings = stringResource(R.string.home_popup_foldable_settings)
                    val labelLockToggle = stringResource(
                        if (settings.lockDesktop) R.string.home_popup_unlock_layout else R.string.home_popup_lock_layout,
                    )
                    val labelHomeSettings = stringResource(R.string.home_popup_home_settings)
                    val popupItems = buildList {
                        if (settings.popupShowEditHomeScreen) add(Triple(Icons.Outlined.Home, labelEditHome, onEditHomeScreen))
                        if (settings.popupShowWallpaper) add(Triple(Icons.Outlined.Palette, labelWallpaperStyle, onOpenWallpaper))
                        if (settings.popupShowWidgets) add(Triple(Icons.Outlined.Widgets, labelWidgets, onOpenWidgets))
                        if (settings.popupShowAppDrawer) add(Triple(Icons.Outlined.Apps, labelAppDrawer, onOpenAppDrawer))
                        if (isFoldableDevice && settings.popupShowFoldableSettings) {
                            add(Triple(Icons.Outlined.DevicesFold, labelFoldableSettings, onOpenFoldableSettings))
                        }
                        if (settings.popupShowLockLayout) {
                            add(
                                Triple(
                                    if (settings.lockDesktop) Icons.Outlined.LockOpen else Icons.Outlined.Lock,
                                    labelLockToggle,
                                    onToggleLockLayout,
                                ),
                            )
                        }
                        if (settings.popupShowHomeSettings || !anyVisible) {
                            add(Triple(Icons.Outlined.Settings, labelHomeSettings, onOpenSettings))
                        }
                    }
                    Column(
                        modifier = Modifier.padding(vertical = 8.dp, horizontal = 8.dp),
                        verticalArrangement = Arrangement.spacedBy(2.dp),
                    ) {
                        popupItems.forEachIndexed { idx, (icon, label, action) ->
                            LawnchairOptionPopupRow(
                                icon = icon,
                                label = label,
                                index = idx,
                                count = popupItems.size,
                                onClick = action,
                            )
                        }
                    }
                }
            }
        }
    }

@Composable
private fun LawnchairOptionPopupRow(
    icon: ImageVector,
    label: String,
    index: Int,
    count: Int,
    onClick: () -> Unit,
) {
    val spec = LocalThemeSpec.current
    val haptics = LocalHapticFeedback.current
    val rowShape = ExpressiveShapeMath.menuItemCorners(index, count, isSelected = false).toRoundedShape()
    val containerColor = if (spec.isTranslucent) {
        LocalContentColor.current.copy(alpha = 0.08f)
    } else if (spec.accentChrome) {
        LocalContentColor.current.copy(alpha = 0.10f)
    } else {
        MaterialTheme.colorScheme.surfaceContainerHighest.copy(alpha = 0.65f)
    }
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .clip(rowShape)
            .background(containerColor)
            .clickable {
                haptics.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                onClick()
            }
            .padding(horizontal = 14.dp, vertical = 13.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(14.dp),
    ) {
        Icon(
            imageVector = icon,
            contentDescription = label,
            tint = if (spec.accentChrome) LocalContentColor.current else MaterialTheme.colorScheme.primary,
            modifier = Modifier.menuIconGesture(icon, index).size(22.dp),
        )
        Text(
            text = label,
            style = MaterialTheme.typography.titleSmall,
            fontWeight = FontWeight.SemiBold,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis,
        )
    }
}

/**
 * Multi-page wallpaper-first Workspace supporting:
 * - Explicit persisted pages + trailing "+ New page" drop page while dragging icons or widgets
 * - Edge auto-flip when dragging near left/right workspace edges
 * - Direct long-press & drag for both icons and widgets (top/bottom, across pages, left/right halves)
 * - Full-screen upward swipe pass-through via [NestedScrollConnection] to open App Drawer anywhere
 */
@Composable
fun LawnchairWorkspace(
    allApps: List<AppInfo>,
    screenState: FoldScreenState,
    settings: LauncherSettings,
    transition: FoldTransitionState,
    dragState: HomeDragState,
    isOverviewMode: Boolean,
    widgetController: LauncherWidgetController,
    onActivePageChanged: (Int) -> Unit,
    onDropWidget: (widgetId: Int, targetPage: Int, targetPane: Int, offsetXFraction: Float, offsetYFraction: Float) -> Unit,
    onMoveWidgetOrder: (Int, Int) -> Unit,
    onMoveWidgetPage: (Int, Int) -> Unit,
    onSwapWidgetPane: (Int) -> Unit,
    onResizeWidget: (Int, Int) -> Unit,
    onRemoveWidget: (Int) -> Unit,
    onLaunchApp: (String) -> Unit,
    onOpenDrawerBySwipe: () -> Unit,
    onDropAppMove: (draggedPkg: String, targetPkg: String?, targetPage: Int, fromDock: Boolean, toDock: Boolean, inUnfolded: Boolean) -> Unit,
    onToggleDockPin: (String) -> Unit,
    modifier: Modifier = Modifier,
    onToggleHomePin: ((String, Boolean) -> Unit)? = null,
    onHideApp: ((String) -> Unit)? = null,
    onEditAppIcon: (AppInfo) -> Unit = {},
    onOpenFolder: (HomeFolderEntry) -> Unit = {},
    onEditFolder: (HomeFolderEntry) -> Unit = {},
    onMoveFolderPage: (folderId: String, delta: Int) -> Unit = { _, _ -> },
    onRemoveAppFromFolder: (folderId: String, pkg: String) -> Unit = { _, _ -> },
    onDeleteFolder: (folderId: String) -> Unit = {},
    onEnterOverview: () -> Unit = {},
    onExitOverview: () -> Unit = {},
    onLaunchAppPair: () -> Unit = {},
    onOpenSearchSettings: (() -> Unit)? = null,
    resizingWidgetId: Int? = null,
    widgetConfigVersion: Int = 0,
    onConfigureWidget: (Int) -> Unit = {},
    onStartResizeWidget: (Int) -> Unit = {},
    onFinishResizeWidget: () -> Unit = {},
    onResizeWidgetGrid: (Int, Int, Int, Int, Float?, Float?) -> Unit = { id, _, _, h, _, _ -> onResizeWidget(id, h) },
    onManageWidgetStack: (Int) -> Unit = {},
    // Home's side padding: the cover pager extends this far past its slot so pages slide off the
    // real screen edge instead of being clipped at the padding line.
    pageBleed: Dp = 0.dp,
) {
    CompositionLocalProvider(LocalManageWidgetStack provides onManageWidgetStack) {
    val context = LocalContext.current
    val scope = rememberCoroutineScope()
    val configuration = LocalConfiguration.current
    val density = LocalDensity.current
    val spec = LocalThemeSpec.current
    val isRtl = configuration.layoutDirection == android.view.View.LAYOUT_DIRECTION_RTL
    val appByPkg = remember(allApps) { allApps.associateBy { it.packageName } }

    val isDragging = dragState.isDraggingAnything
    val bounceStiffness = if (spec.lite) 600f else (420f - settings.expressiveBounce * 120f).coerceAtLeast(220f)
    // Pure GPU Draw-phase zoom-out (never animates HorizontalPager.contentPadding, eliminating
    // per-frame widget re-layout / half-width squishing when dropping an icon, folder, or widget!)
    // Outer screen Edit mode: the page keeps its exact normal Home layout size (measured outside Edit
    // mode) and is only scaled down to fit above the edit toolbar, so its proportions match Home.
    var normalWorkspaceHeightPx by remember { mutableFloatStateOf(0f) }
    var workspaceSlotHeightPx by remember { mutableFloatStateOf(0f) }
    val coverOverviewFit = isOverviewMode && !screenState.isLargeScreen &&
        normalWorkspaceHeightPx > 0f && workspaceSlotHeightPx > 0f
    val overviewScaleTarget = when {
        isOverviewMode -> {
            val cap = if (!screenState.isLargeScreen && screenState.screenWidthDp < 400) 0.90f else 0.85f
            if (coverOverviewFit) {
                minOf(cap, workspaceSlotHeightPx / normalWorkspaceHeightPx * 0.97f).coerceAtLeast(0.6f)
            } else {
                cap
            }
        }
        isDragging -> 0.87f
        else -> 1f
    }
    val overviewScaleState = animateFloatAsState(
        targetValue = overviewScaleTarget,
        animationSpec = spring(stiffness = bounceStiffness, dampingRatio = 0.84f),
        label = "OverviewScale",
    )
    // Gentle downward shift while dragging so top "Remove / Widget settings" pills never overlap top widgets
    val dragShiftYDp by animateDpAsState(
        targetValue = if (isDragging) 20.dp else 0.dp,
        animationSpec = spring(stiffness = bounceStiffness, dampingRatio = 1f),
        label = "DragShiftY",
    )
    // Smoothly fades frosted page card border/background in sync with GPU zoom-out/zoom-back
    val dragCardAlpha by animateFloatAsState(
        targetValue = if (isDragging || isOverviewMode) 1f else 0f,
        animationSpec = tween(210),
        label = "DragPageCardAlpha",
    )
    var workspaceLocalHeightPx by remember { mutableFloatStateOf(0f) }
    val coverWidgets = remember(settings.pinnedWidgets, settings.homeLayout) {
        settings.widgetsForScreen(isLargeScreen = false)
    }
    val unfoldedWidgets = remember(settings.pinnedWidgets, settings.homeLayout) {
        settings.widgetsForScreen(isLargeScreen = true)
    }
    val activeWidgets = if (screenState.isLargeScreen) unfoldedWidgets else coverWidgets

    val coverFolders = remember(settings.homeFolders, settings.homeLayout) {
        settings.foldersForScreen(isLargeScreen = false)
    }
    val unfoldedFolders = remember(settings.homeFolders, settings.homeLayout) {
        settings.foldersForScreen(isLargeScreen = true)
    }
    val activeFolders = if (screenState.isLargeScreen) unfoldedFolders else coverFolders

    val widgetsByPage = remember(activeWidgets) {
        activeWidgets.groupBy { it.pageIndex }
    }
    val foldersByPage = remember(activeFolders, settings.hiddenPackages, appByPkg) {
        activeFolders
            .mapNotNull { folder ->
                val visiblePkgs = folder.packages.filter { !settings.hiddenPackages.contains(it) && appByPkg.containsKey(it) }
                if (visiblePkgs.isEmpty()) null else folder.copy(packages = visiblePkgs)
            }
            .groupBy { it.pageIndex }
    }
    // Stored folder cells per page (free placement for folders). Uses every folder of the screen
    // context, hidden ones too, so on-screen cell indices match what the drop handler stores.
    // In Two Pages mode (PAGES), Cover and Unfolded have independent grid dimensions; project
    // Cover's cell coordinates into Unfolded's grid per page so bottom-row icons stay anchored
    // and never disappear when Cover and Unfolded grids differ.
    val isPagesIndependentGrid = screenState.isLargeScreen &&
        settings.homeLayout == FoldHomeLayout.PAGES &&
        (settings.unfoldedColumns != settings.coverColumns || settings.unfoldedRows != settings.coverRows)
    val projectedPagesRaw = remember(
        isPagesIndependentGrid,
        settings.coverHomePages,
        coverFolders,
        settings.coverColumns,
        settings.coverRows,
        settings.unfoldedColumns,
        settings.unfoldedRows,
    ) {
        if (!isPagesIndependentGrid) {
            settings.coverHomePages
        } else {
            val materialized = HomeFolderSlots.materialize(settings.coverHomePages, coverFolders)
            HomeReorderLogic.reflowPagesForGridChange(
                pages = materialized,
                oldCols = settings.coverColumns,
                oldRows = settings.coverRows,
                newCols = settings.unfoldedColumns,
                newRows = settings.unfoldedRows,
                spillAcrossPages = false,
            )
        }
    }
    val activeRawHomePages = when {
        screenState.isLargeScreen && settings.homeLayout == FoldHomeLayout.INDEPENDENT -> settings.unfoldedHomePages
        isPagesIndependentGrid -> projectedPagesRaw
        else -> settings.coverHomePages
    }
    val folderLayoutsByPage = remember(activeRawHomePages, activeFolders) {
        val byPage = activeFolders.groupBy { it.pageIndex }
        val lastPage = maxOf(activeRawHomePages.size - 1, byPage.keys.maxOrNull() ?: -1)
        (0..lastPage).associateWith { p ->
            HomeFolderSlots.pageLayout(activeRawHomePages.getOrElse(p) { emptyList() }, byPage[p].orEmpty())
        }
    }

    val editingLayout = isOverviewMode && settings.allowMovableItems && !settings.lockDesktop

    val swipeThresholdPx = with(density) { 36.dp.toPx() }
    var upSwipeAccum by remember { mutableFloatStateOf(0f) }
    val drawerPullConnection = remember(swipeThresholdPx, isOverviewMode, dragState.isDraggingAnything, resizingWidgetId) {
        object : NestedScrollConnection {
            private fun isBlockedByWidgetStack(): Boolean =
                dragState.isTouchingWidgetStack ||
                    (SystemClock.uptimeMillis() - dragState.lastWidgetStackTouchMs) < 400L

            override fun onPostScroll(
                consumed: Offset,
                available: Offset,
                source: NestedScrollSource,
            ): Offset {
                if (isOverviewMode || dragState.isDraggingAnything || resizingWidgetId != null || isBlockedByWidgetStack()) {
                    upSwipeAccum = 0f
                    return Offset.Zero
                }
                if (source == NestedScrollSource.UserInput && available.y < 0f) {
                    upSwipeAccum += -available.y
                    if (upSwipeAccum >= swipeThresholdPx) {
                        upSwipeAccum = 0f
                        onOpenDrawerBySwipe()
                    }
                    return Offset(0f, available.y)
                } else if (available.y > 4f) {
                    upSwipeAccum = 0f
                }
                return Offset.Zero
            }

            override suspend fun onPreFling(available: Velocity): Velocity {
                if (isBlockedByWidgetStack()) {
                    upSwipeAccum = 0f
                    return Velocity.Zero
                }
                if (!isOverviewMode && !dragState.isDraggingAnything && resizingWidgetId == null && available.y < -520f) {
                    upSwipeAccum = 0f
                    onOpenDrawerBySwipe()
                    return available
                }
                upSwipeAccum = 0f
                return Velocity.Zero
            }
        }
    }

    // Build persisted multi-page lists (and extend for any screen-scoped widgets or folders on higher pages)
    val coverPages = remember(allApps, settings.coverHomePages, settings.hiddenPackages, coverWidgets, coverFolders, appByPkg) {
        // Free placement: each stored entry is one grid cell. Empty slots, hidden apps and
        // uninstalled apps render as gaps (null) so the on-screen cell index always matches the
        // stored index used when dropping an icon.
        val mapped: MutableList<List<AppInfo?>> = settings.coverHomePages.map { page ->
            page.map { pkg -> mapHomeCell(pkg, settings.hiddenPackages, appByPkg) }
                .dropLastWhile { it == null }
        }.toMutableList()
        if (mapped.isEmpty() && coverFolders.isEmpty() && coverWidgets.isEmpty()) {
            mapped.add(allApps.filterNot { settings.hiddenPackages.contains(it.packageName) }.take(12))
        } else if (mapped.isEmpty()) {
            mapped.add(emptyList())
        }
        val maxExtraPage = maxOf(
            coverWidgets.maxOfOrNull { it.pageIndex } ?: 0,
            coverFolders.maxOfOrNull { it.pageIndex } ?: 0,
        )
        while (mapped.size <= maxExtraPage) {
            mapped.add(emptyList())
        }
        mapped.toList()
    }

    val unfoldedPages = remember(allApps, settings.unfoldedHomePages, projectedPagesRaw, isPagesIndependentGrid, coverPages, settings.homeLayout, settings.hiddenPackages, unfoldedWidgets, unfoldedFolders, appByPkg) {
        when {
            settings.homeLayout == FoldHomeLayout.INDEPENDENT -> {
                val mapped: MutableList<List<AppInfo?>> = settings.unfoldedHomePages.map { page ->
                    page.map { pkg -> mapHomeCell(pkg, settings.hiddenPackages, appByPkg) }
                        .dropLastWhile { it == null }
                }.toMutableList()
                if (mapped.isEmpty()) mapped.add(emptyList())
                val maxExtraPage = maxOf(
                    unfoldedWidgets.maxOfOrNull { it.pageIndex } ?: 0,
                    unfoldedFolders.maxOfOrNull { it.pageIndex } ?: 0,
                )
                while (mapped.size <= maxExtraPage) mapped.add(emptyList())
                mapped.toList()
            }
            isPagesIndependentGrid -> {
                if (projectedPagesRaw.isEmpty() && unfoldedFolders.isEmpty() && unfoldedWidgets.isEmpty()) {
                    coverPages
                } else {
                    val mapped: MutableList<List<AppInfo?>> = projectedPagesRaw.map { page ->
                        page.map { pkg -> mapHomeCell(pkg, settings.hiddenPackages, appByPkg) }
                            .dropLastWhile { it == null }
                    }.toMutableList()
                    if (mapped.isEmpty()) mapped.add(emptyList())
                    val maxExtraPage = maxOf(
                        unfoldedWidgets.maxOfOrNull { it.pageIndex } ?: 0,
                        unfoldedFolders.maxOfOrNull { it.pageIndex } ?: 0,
                    )
                    while (mapped.size <= maxExtraPage) mapped.add(emptyList())
                    mapped.toList()
                }
            }
            else -> coverPages
        }
    }

    val coverPageCountWithNew = coverPages.size + if (isDragging) 1 else 0

    var currentCoverPage by remember { mutableIntStateOf(0) }
    var lastTouchedLargePage by remember { mutableIntStateOf(0) }
    var previousLarge by remember { mutableStateOf(screenState.isLargeScreen) }

    val coverPagerState = rememberPagerState(
        initialPage = currentCoverPage.coerceIn(0, (coverPageCountWithNew - 1).coerceAtLeast(0)),
        pageCount = { coverPageCountWithNew },
    )

    LaunchedEffect(coverPagerState.currentPage, screenState.isLargeScreen, coverPages.size) {
        if (!screenState.isLargeScreen) {
            currentCoverPage = coverPagerState.currentPage
            dragState.activeLeftPageIndex = coverPagerState.currentPage
            dragState.activeRightPageIndex = coverPagerState.currentPage
            dragState.isOnTrailingNewSpread = coverPagerState.currentPage >= coverPages.size
            onActivePageChanged(coverPagerState.currentPage)
        }
    }

    LaunchedEffect(screenState.isLargeScreen) {
        if (previousLarge && !screenState.isLargeScreen) {
            val targetPage = FoldPagePairs.coverLandingPage(
                afterFold = settings.afterFold,
                lastTouchedPage = lastTouchedLargePage,
                pageCount = coverPages.size,
            )
            currentCoverPage = targetPage
            coverPagerState.scrollToPage(targetPage)
        }
        previousLarge = screenState.isLargeScreen
    }

    val frameShape = RoundedCornerShape(spec.cardRadius)
    val overviewBorder = if (isOverviewMode) BorderStroke(1.dp, Color.White.copy(alpha = 0.28f)) else null
    val overviewBg = if (isOverviewMode) Color.White.copy(alpha = 0.08f) else Color.Transparent
    val isDraggingWidget = dragState.draggingWidgetId != null || dragState.draggingPickerWidget != null
    val workspaceHeightDp = if (workspaceLocalHeightPx > 80f) {
        with(density) { workspaceLocalHeightPx.toDp().value }
    } else {
        dragState.workspaceBounds?.height?.let { with(density) { it.toDp().value } } ?: 540f
    }
    val maxGridRows = if (screenState.isLargeScreen && settings.homeLayout != FoldHomeLayout.MIRROR) {
        settings.unfoldedRows.coerceIn(4, 10)
    } else {
        settings.coverRows.coerceIn(4, 10)
    }
    val cellRowHeightDp = ((workspaceHeightDp - 24f) / maxGridRows).toInt().coerceIn(48, 118)

    val overviewFrameModifier = Modifier
        .onGloballyPositioned { coords ->
            dragState.workspaceBounds = coords.boundsInRoot()
            if (coords.size.height > 0) {
                workspaceLocalHeightPx = coords.size.height.toFloat()
                if (!isOverviewMode && !isDragging) {
                    normalWorkspaceHeightPx = coords.size.height.toFloat()
                }
            }
        }
        .nestedScroll(drawerPullConnection)
        .graphicsLayer {
            val s = overviewScaleState.value
            scaleX = s
            scaleY = s
            translationY = dragShiftYDp.toPx()
            clip = false
        }
        .let { if (isOverviewMode) it.clickable(onClick = onExitOverview) else it }

    // Liquid Glass: the Home pages are the layer above the wallpaper that the Dock / search bar bend live.
    val homeBackdropHazeState = LocalHomeBackdropHazeState.current
    Box(
        modifier = modifier
            .then(
                if (homeBackdropHazeState != null) {
                    Modifier.hazeSource(state = homeBackdropHazeState, zIndex = HOME_BACKDROP_PAGES_Z)
                } else {
                    Modifier
                },
            )
            .onSizeChanged { workspaceSlotHeightPx = it.height.toFloat() }
            .layout { measurable, constraints ->
                val forcedHeight = normalWorkspaceHeightPx.roundToInt()
                if (coverOverviewFit && constraints.hasBoundedHeight && forcedHeight > 0) {
                    // Lay the page out at its normal Home height and centre it in the (smaller) Edit
                    // slot; the graphicsLayer scale below shrinks it to fit.
                    val placeable = measurable.measure(
                        constraints.copy(minHeight = forcedHeight, maxHeight = forcedHeight),
                    )
                    val slotHeight = constraints.maxHeight
                    layout(placeable.width, slotHeight) {
                        placeable.place(0, (slotHeight - forcedHeight) / 2)
                    }
                } else {
                    val placeable = measurable.measure(constraints)
                    layout(placeable.width, placeable.height) { placeable.place(0, 0) }
                }
            }
            .then(overviewFrameModifier),
    ) {
        if (!screenState.isLargeScreen) {
            DragEdgeAutoFlip(
                isDragging = isDragging,
                dragState = dragState,
                pagerState = coverPagerState,
            )
            ReportWallpaperScroll(pagerState = coverPagerState, realPageCount = coverPages.size)

            Column(modifier = Modifier.fillMaxSize()) {
                Box(modifier = Modifier.weight(1f)) {
                    // No Edit-mode content padding: it narrowed the page (re-laying out icons & widgets).
                    // The workspace scale alone shrinks the page and lets the neighbours peek in.
                    HorizontalPager(
                        state = coverPagerState,
                        userScrollEnabled = !isDragging && resizingWidgetId == null,
                        beyondViewportPageCount = 1,
                        pageSpacing = 14.dp,
                        contentPadding = PaddingValues(0.dp),
                        modifier = Modifier
                            .horizontalBleed(pageBleed)
                            .fillMaxSize()
                            .graphicsLayer { clip = false }
                            .homeEdgeBoundaryHaptics(
                                pagerState = coverPagerState,
                                enabled = !isDragging && resizingWidgetId == null,
                                onSwipeRightFromFirstPage = if (settings.enableGoogleFeed) { { launchGoogleFeed(context) } } else null,
                                loopPages = settings.homeInfiniteScroll,
                                realPageCount = coverPages.size,
                            ),
                    ) { pageIndex ->
                        val pageCardShape = RoundedCornerShape(26.dp)
                        Box(
                            modifier = Modifier
                                .padding(horizontal = pageBleed)
                                .fillMaxSize()
                                .background(Color.White.copy(alpha = 0.13f * dragCardAlpha), pageCardShape)
                                .then(
                                    if (dragCardAlpha > 0.02f) {
                                        Modifier.border(
                                            BorderStroke(1.dp, Color.White.copy(alpha = 0.28f * dragCardAlpha)),
                                            pageCardShape,
                                        )
                                    } else {
                                        Modifier
                                    },
                                )
                                .glassEdge(pageCardShape, enabled = dragCardAlpha > 0.15f && spec.glass)
                                .graphicsLayer {
                                    clip = !isDraggingWidget
                                    shape = pageCardShape
                                },
                        ) {
                        if (pageIndex >= coverPages.size) {
                            NewPageDropZone(
                                isWidget = isDraggingWidget,
                                isFolder = dragState.draggingFolderId != null,
                            )
                        } else {
                            val pageWidgets = widgetsByPage[pageIndex].orEmpty()
                            val pageFolders = foldersByPage[pageIndex].orEmpty()
                            var pageSize by remember(pageIndex) { mutableStateOf(IntSize.Zero) }

                            val effectiveCoverCols = if (screenState.screenWidthDp < 340) {
                                settings.coverColumns.coerceAtMost(4)
                            } else {
                                settings.coverColumns
                            }
                            val effectiveCoverIconSize = settings.iconSizeDp
                                .coerceAtMost(((screenState.screenWidthDp - 36f) / effectiveCoverCols.coerceAtLeast(1)) - 14f)
                                .coerceAtLeast(38f)

                            Box(
                                modifier = Modifier
                                    .fillMaxSize()
                                    .clipToBounds()
                                    .onSizeChanged { pageSize = it }
                                    .homePageTransition(
                                        pagerState = coverPagerState,
                                        pageIndex = pageIndex,
                                        animation = settings.homeSwipeAnimation,
                                        isFoldAnimating = false,
                                    ),
                            ) {
                                if (isDraggingWidget && settings.showEditGridGuides) {
                                    DragRowSlotGuides(rows = maxGridRows)
                                }
                                HomeIconGridPane(
                                    apps = coverPages[pageIndex],
                                    folders = pageFolders,
                                    appByPkg = appByPkg,
                                    columns = effectiveCoverCols,
                                    settings = settings,
                                    iconSizeDp = effectiveCoverIconSize,
                                    transition = transition,
                                    dragState = dragState,
                                    showGridGuides = editingLayout && settings.showEditGridGuides,
                                    paneXStart = 0f,
                                    paneXWidth = 1f,
                                    isUnfoldedContext = false,
                                    pageIndex = pageIndex,
                                    paneIndex = 0,
                                    isSplitPane = false,
                                    isWidgetResizing = resizingWidgetId != null,
                                    bottomAlign = false,
                                    folderLayout = folderLayoutsByPage[pageIndex],
                                    onAppClick = onLaunchApp,
                                    onOpenFolder = onOpenFolder,
                                    onEditFolder = onEditFolder,
                                    onMoveFolderPage = onMoveFolderPage,
                                    onDeleteFolder = onDeleteFolder,
                                    onShowMenu = {},
                                    onEditAppIcon = onEditAppIcon,
                                    onToggleDockPin = onToggleDockPin,
                                    onToggleHomePin = onToggleHomePin,
                                    onHideApp = onHideApp,
                                    onDropAppMove = { pkg, target, fromDock, toDock, unfolded ->
                                        onDropAppMove(pkg, target, coverPagerState.currentPage, fromDock, toDock, unfolded)
                                    },
                                    modifier = Modifier.fillMaxSize(),
                                )
                                FreeWidgetLayer(
                                    widgets = pageWidgets,
                                    paneSize = pageSize,
                                    maxCols = settings.coverColumns,
                                    maxGridRows = maxGridRows,
                                    cellRowHeightDp = cellRowHeightDp,
                                    isUnfoldedSplit = false,
                                    pageIndex = pageIndex,
                                    paneIndex = 0,
                                    isOverviewMode = isOverviewMode,
                                    settings = settings,
                                    dragState = dragState,
                                    widgetController = widgetController,
                                    resizingWidgetId = resizingWidgetId,
                                    widgetConfigVersion = widgetConfigVersion,
                                    onEnterOverview = onEnterOverview,
                                    onDropWidget = { id, _, ox, oy ->
                                        onDropWidget(id, coverPagerState.currentPage, 0, ox, oy)
                                    },
                                    onMoveWidgetOrder = onMoveWidgetOrder,
                                    onMoveWidgetPage = onMoveWidgetPage,
                                    onSwapWidgetPane = onSwapWidgetPane,
                                    onResizeWidget = onResizeWidget,
                                    onRemoveWidget = onRemoveWidget,
                                    onConfigureWidget = onConfigureWidget,
                                    onStartResizeWidget = onStartResizeWidget,
                                    onFinishResizeWidget = onFinishResizeWidget,
                                    onResizeWidgetGrid = onResizeWidgetGrid,
                                )
                            }
                        }
                        }
                    }
                }
                if (settings.showPageIndicator && coverPageCountWithNew > 1) {
                    PageDotsRow(
                        pageCount = coverPageCountWithNew,
                        activeIndex = coverPagerState.currentPage,
                        hasTrailingNewPage = isDragging,
                    )
                }
            }

            DragEdgeIndicators(isDragging = isDragging, currentPage = coverPagerState.currentPage, maxPage = coverPageCountWithNew - 1)
        } else {
            when (settings.homeLayout) {
                FoldHomeLayout.MIRROR -> {
                    val mirrorPageCountWithNew = coverPages.size + if (isDragging) 1 else 0
                    val mirrorPagerState = rememberPagerState(
                        initialPage = currentCoverPage.coerceIn(0, (mirrorPageCountWithNew - 1).coerceAtLeast(0)),
                        pageCount = { mirrorPageCountWithNew },
                    )
                    LaunchedEffect(mirrorPagerState.currentPage, coverPages.size) {
                        val pageIdx = mirrorPagerState.currentPage
                        if (pageIdx < coverPages.size) {
                            currentCoverPage = pageIdx
                            lastTouchedLargePage = pageIdx
                        }
                        dragState.activeLeftPageIndex = pageIdx
                        dragState.activeRightPageIndex = pageIdx
                        dragState.isOnTrailingNewSpread = pageIdx >= coverPages.size
                        onActivePageChanged(pageIdx)
                    }
                    DragEdgeAutoFlip(isDragging = isDragging, dragState = dragState, pagerState = mirrorPagerState)
                ReportWallpaperScroll(pagerState = mirrorPagerState, realPageCount = coverPages.size)

                    Column(modifier = Modifier.fillMaxSize()) {
                        Surface(
                            modifier = Modifier
                                .weight(1f)
                                .glassEdge(frameShape, enabled = isOverviewMode && spec.glass),
                            color = overviewBg,
                            shape = frameShape,
                            border = overviewBorder,
                        ) {
                            HorizontalPager(
                                state = mirrorPagerState,
                                userScrollEnabled = !isDragging && resizingWidgetId == null,
                                beyondViewportPageCount = 1,
                                modifier = Modifier
                                    .fillMaxSize()
                                    .homeEdgeBoundaryHaptics(
                                        pagerState = mirrorPagerState,
                                loopPages = settings.homeInfiniteScroll,
                                realPageCount = coverPages.size,
                                        enabled = !isDragging && resizingWidgetId == null,
                                        onSwipeRightFromFirstPage = if (settings.enableGoogleFeed) { { launchGoogleFeed(context) } } else null,
                                    ),
                            ) { pageIdx ->
                                if (pageIdx >= coverPages.size) {
                                    NewPageDropZone(
                                        isWidget = isDraggingWidget,
                                        isFolder = dragState.draggingFolderId != null,
                                    )
                                } else {
                                    val activeApps = coverPages.getOrElse(pageIdx) { emptyList() }
                                    val pageWidgets = widgetsByPage[pageIdx].orEmpty()
                                    val pageFolders = foldersByPage[pageIdx].orEmpty()
                                    var mirrorSize by remember(pageIdx) { mutableStateOf(IntSize.Zero) }
                                    Box(
                                        modifier = Modifier
                                            .fillMaxSize()
                                            .clipToBounds()
                                            .onSizeChanged { mirrorSize = it }
                                            .homePageTransition(
                                                pagerState = mirrorPagerState,
                                                pageIndex = pageIdx,
                                                animation = settings.homeSwipeAnimation,
                                                isFoldAnimating = transition.isAnimating,
                                            ),
                                    ) {
                                        if (isDraggingWidget && settings.showEditGridGuides) {
                                            DragRowSlotGuides(rows = maxGridRows)
                                        }
                                        HomeIconGridPane(
                                            apps = activeApps,
                                            folders = pageFolders,
                                            appByPkg = appByPkg,
                                            columns = settings.coverColumns,
                                            settings = settings,
                                            iconSizeDp = (settings.iconSizeDp * 1.15f).coerceAtMost(72f),
                                            transition = transition,
                                            dragState = dragState,
                                            showGridGuides = editingLayout && settings.showEditGridGuides,
                                            paneXStart = 0f,
                                            paneXWidth = 1f,
                                            isUnfoldedContext = true,
                                            targetRows = settings.coverRows.coerceIn(4, 10),
                                            pageIndex = pageIdx,
                                            paneIndex = 0,
                                            isSplitPane = false,
                                            isWidgetResizing = resizingWidgetId != null,
                                            bottomAlign = false,
                                            // Re-flowed cells don't map 1:1 to stored slots.
                                            reportDropSlot = false,
                                            folderLayout = folderLayoutsByPage[pageIdx],
                                            onAppClick = { pkg ->
                                                lastTouchedLargePage = pageIdx
                                                onLaunchApp(pkg)
                                            },
                                            onOpenFolder = { folder ->
                                                lastTouchedLargePage = pageIdx
                                                onOpenFolder(folder)
                                            },
                                            onEditFolder = onEditFolder,
                                            onMoveFolderPage = onMoveFolderPage,
                                            onDeleteFolder = onDeleteFolder,
                                            onShowMenu = {},
                                            onEditAppIcon = onEditAppIcon,
                                            onToggleDockPin = onToggleDockPin,
                                            onToggleHomePin = onToggleHomePin,
                                            onHideApp = onHideApp,
                                            onDropAppMove = { pkg, target, fromDock, toDock, unfolded ->
                                                onDropAppMove(pkg, target, mirrorPagerState.currentPage, fromDock, toDock, unfolded)
                                            },
                                            modifier = Modifier.fillMaxSize(),
                                        )
                                        FreeWidgetLayer(
                                            widgets = pageWidgets,
                                            paneSize = mirrorSize,
                                            maxCols = settings.coverColumns,
                                            maxGridRows = maxGridRows,
                                            cellRowHeightDp = cellRowHeightDp,
                                            isUnfoldedSplit = false,
                                            pageIndex = pageIdx,
                                            paneIndex = 0,
                                            isOverviewMode = isOverviewMode,
                                            settings = settings,
                                            dragState = dragState,
                                            widgetController = widgetController,
                                            resizingWidgetId = resizingWidgetId,
                                            widgetConfigVersion = widgetConfigVersion,
                                            onEnterOverview = onEnterOverview,
                                            onDropWidget = { id, _, ox, oy ->
                                                onDropWidget(id, mirrorPagerState.currentPage, 0, ox, oy)
                                            },
                                            onMoveWidgetOrder = onMoveWidgetOrder,
                                            onMoveWidgetPage = onMoveWidgetPage,
                                            onSwapWidgetPane = onSwapWidgetPane,
                                            onResizeWidget = onResizeWidget,
                                            onRemoveWidget = onRemoveWidget,
                                            onConfigureWidget = onConfigureWidget,
                                            onStartResizeWidget = onStartResizeWidget,
                                            onFinishResizeWidget = onFinishResizeWidget,
                                            onResizeWidgetGrid = onResizeWidgetGrid,
                                        )
                                    }
                                }
                            }
                        }
                        if (settings.showPageIndicator && mirrorPageCountWithNew > 1) {
                            PageDotsRow(
                                pageCount = mirrorPageCountWithNew,
                                activeIndex = mirrorPagerState.currentPage,
                                hasTrailingNewPage = isDragging,
                            )
                        }
                    }
                    DragEdgeIndicators(
                        isDragging = isDragging,
                        currentPage = mirrorPagerState.currentPage,
                        maxPage = mirrorPageCountWithNew - 1,
                    )
                }

                FoldHomeLayout.EXPAND -> {
                    val totalCols = settings.unfoldedColumns * 2
                    val expandedPages = remember(coverPages, totalCols, activeWidgets, activeFolders) {
                        // Expanded view re-flows the cover pages, so free-placement gaps are dropped here.
                        val list = coverPages.flatten().filterNotNull().chunked(totalCols * 4).toMutableList()
                        if (list.isEmpty()) list.add(emptyList())
                        val maxExtraPage = maxOf(
                            activeWidgets.maxOfOrNull { it.pageIndex } ?: 0,
                            activeFolders.maxOfOrNull { it.pageIndex } ?: 0,
                        )
                        while (list.size <= maxExtraPage) list.add(emptyList())
                        list.toList()
                    }
                    val pageCountWithNew = expandedPages.size + if (isDragging) 1 else 0
                    val pagerState = rememberPagerState(pageCount = { pageCountWithNew })
                    val isEvenEnd = if (settings.pageOrder == FoldPageOrder.READING) isRtl else screenState.isMovingHalfLeftUpright

                    LaunchedEffect(pagerState.currentPage, expandedPages.size) {
                        if (pagerState.currentPage < expandedPages.size) {
                            lastTouchedLargePage = pagerState.currentPage
                        }
                        dragState.activeLeftPageIndex = pagerState.currentPage
                        dragState.activeRightPageIndex = pagerState.currentPage
                        dragState.isOnTrailingNewSpread = pagerState.currentPage >= expandedPages.size
                        onActivePageChanged(pagerState.currentPage)
                    }
                    DragEdgeAutoFlip(isDragging = isDragging, dragState = dragState, pagerState = pagerState)
                ReportWallpaperScroll(pagerState = pagerState, realPageCount = expandedPages.size)

                    Column(modifier = Modifier.fillMaxSize()) {
                        Surface(
                            modifier = Modifier
                                .weight(1f)
                                .foldPaneTransform(transition, isLeftPane = true)
                                .glassEdge(frameShape, enabled = isOverviewMode && spec.glass),
                            color = overviewBg,
                            shape = frameShape,
                            border = overviewBorder,
                        ) {
                            val unfoldedOverviewPadding = if (screenState.screenWidthDp > 600) 48.dp else 28.dp
                            HorizontalPager(
                                state = pagerState,
                                userScrollEnabled = !isDragging && resizingWidgetId == null,
                                beyondViewportPageCount = 1,
                                pageSpacing = if (isOverviewMode) 16.dp else 0.dp,
                                contentPadding = if (isOverviewMode) PaddingValues(horizontal = unfoldedOverviewPadding, vertical = 6.dp) else PaddingValues(0.dp),
                                modifier = Modifier
                                    .fillMaxSize()
                                    .homeEdgeBoundaryHaptics(
                                        pagerState = pagerState,
                                loopPages = settings.homeInfiniteScroll,
                                realPageCount = expandedPages.size,
                                        enabled = !isDragging && resizingWidgetId == null,
                                        onSwipeRightFromFirstPage = if (settings.enableGoogleFeed) { { launchGoogleFeed(context) } } else null,
                                    ),
                            ) { pageIdx ->
                                if (pageIdx >= expandedPages.size) {
                                    NewPageDropZone(
                                        isWidget = isDraggingWidget,
                                        isFolder = dragState.draggingFolderId != null,
                                    )
                                } else {
                                    val pageApps = expandedPages[pageIdx]
                                    val orderedApps = remember(pageApps, isEvenEnd) {
                                        if (!isEvenEnd || pageApps.size <= settings.unfoldedColumns) {
                                            pageApps
                                        } else {
                                            pageApps.chunked(totalCols).flatMap { row ->
                                                val firstHalf = row.take(settings.unfoldedColumns)
                                                val secondHalf = row.drop(settings.unfoldedColumns)
                                                secondHalf + firstHalf
                                            }
                                        }
                                    }
                                    val pageWidgets = widgetsByPage[pageIdx].orEmpty()
                                    val pageFolders = foldersByPage[pageIdx].orEmpty()
                                    var expandSize by remember(pageIdx) { mutableStateOf(IntSize.Zero) }
                                    Box(
                                        modifier = Modifier
                                            .fillMaxSize()
                                            .clipToBounds()
                                            .onSizeChanged { expandSize = it }
                                            .homePageTransition(
                                                pagerState = pagerState,
                                                pageIndex = pageIdx,
                                                animation = settings.homeSwipeAnimation,
                                                isFoldAnimating = transition.isAnimating,
                                            ),
                                    ) {
                                        HomeIconGridPane(
                                            apps = orderedApps,
                                            folders = pageFolders,
                                            appByPkg = appByPkg,
                                            columns = totalCols,
                                            settings = settings,
                                            iconSizeDp = settings.iconSizeDp,
                                            transition = transition,
                                            dragState = dragState,
                                            showGridGuides = editingLayout && settings.showEditGridGuides,
                                            paneXStart = 0f,
                                            paneXWidth = 1f,
                                            isUnfoldedContext = true,
                                            pageIndex = pageIdx,
                                            paneIndex = 0,
                                            isSplitPane = false,
                                            isWidgetResizing = resizingWidgetId != null,
                                            bottomAlign = false,
                                            // Re-flowed cells don't map 1:1 to stored slots.
                                            reportDropSlot = false,
                                            folderLayout = folderLayoutsByPage[pageIdx],
                                            onAppClick = { pkg ->
                                                lastTouchedLargePage = pageIdx
                                                onLaunchApp(pkg)
                                            },
                                            onOpenFolder = { folder ->
                                                lastTouchedLargePage = pageIdx
                                                onOpenFolder(folder)
                                            },
                                            onEditFolder = onEditFolder,
                                            onMoveFolderPage = onMoveFolderPage,
                                            onDeleteFolder = onDeleteFolder,
                                            onShowMenu = {},
                                            onEditAppIcon = onEditAppIcon,
                                            onToggleDockPin = onToggleDockPin,
                                            onToggleHomePin = onToggleHomePin,
                                            onHideApp = onHideApp,
                                            onDropAppMove = { pkg, target, fromDock, toDock, unfolded ->
                                                onDropAppMove(pkg, target, pagerState.currentPage, fromDock, toDock, unfolded)
                                            },
                                            modifier = Modifier.fillMaxSize(),
                                        )
                                        FreeWidgetLayer(
                                            widgets = pageWidgets,
                                            paneSize = expandSize,
                                            maxCols = totalCols,
                                            maxGridRows = maxGridRows,
                                            cellRowHeightDp = cellRowHeightDp,
                                            isUnfoldedSplit = false,
                                            pageIndex = pageIdx,
                                            paneIndex = 0,
                                            isOverviewMode = isOverviewMode,
                                            settings = settings,
                                            dragState = dragState,
                                            widgetController = widgetController,
                                            resizingWidgetId = resizingWidgetId,
                                            widgetConfigVersion = widgetConfigVersion,
                                            onEnterOverview = onEnterOverview,
                                            onDropWidget = { id, pane, ox, oy ->
                                                onDropWidget(id, pagerState.currentPage, pane, ox, oy)
                                            },
                                            onMoveWidgetOrder = onMoveWidgetOrder,
                                            onMoveWidgetPage = onMoveWidgetPage,
                                            onSwapWidgetPane = onSwapWidgetPane,
                                            onResizeWidget = onResizeWidget,
                                            onRemoveWidget = onRemoveWidget,
                                            onConfigureWidget = onConfigureWidget,
                                            onStartResizeWidget = onStartResizeWidget,
                                            onFinishResizeWidget = onFinishResizeWidget,
                                            onResizeWidgetGrid = onResizeWidgetGrid,
                                        )
                                    }
                                }
                            }
                        }
                        if (settings.showPageIndicator && pageCountWithNew > 1) {
                            PageDotsRow(pageCount = pageCountWithNew, activeIndex = pagerState.currentPage, hasTrailingNewPage = isDragging)
                        }
                    }
                    DragEdgeIndicators(isDragging = isDragging, currentPage = pagerState.currentPage, maxPage = pageCountWithNew - 1)
                }

                FoldHomeLayout.PAGES, FoldHomeLayout.INDEPENDENT -> {
                    val basePanes = if (settings.homeLayout == FoldHomeLayout.INDEPENDENT || isPagesIndependentGrid) {
                        unfoldedPages
                    } else {
                        coverPages
                    }
                    val paddedPanes = remember(basePanes) {
                        val list = basePanes.toMutableList()
                        while (list.size < 2) list.add(emptyList())
                        if (list.size % 2 != 0) list.add(emptyList())
                        list.toList()
                    }
                    val baseSpreadCount = (paddedPanes.size / 2).coerceAtLeast(1)
                    val spreadCount = baseSpreadCount + if (isDragging) 1 else 0
                    val spreadPagerState = rememberPagerState(pageCount = { spreadCount })

                    LaunchedEffect(
                        spreadPagerState.currentPage,
                        baseSpreadCount,
                        paddedPanes.size,
                        basePanes.size,
                        settings.pageOrder,
                        isRtl,
                        screenState.isMovingHalfLeftUpright,
                        screenState.isMovingHalfLeftNow,
                    ) {
                        val curSpread = spreadPagerState.currentPage
                        if (curSpread >= baseSpreadCount) {
                            val newIdx = basePanes.size.coerceAtLeast(2)
                            dragState.isOnTrailingNewSpread = true
                            dragState.activeLeftPageIndex = newIdx
                            dragState.activeRightPageIndex = newIdx
                            onActivePageChanged(newIdx)
                        } else {
                            val (leftIdx, rightIdx) = FoldPagePairs.orderedPair(
                                coverPage = curSpread * 2,
                                pageCount = paddedPanes.size,
                                order = settings.pageOrder,
                                isRtlLanguage = isRtl,
                                isMovingHalfLeftUpright = screenState.isMovingHalfLeftUpright,
                                isMovingHalfLeftNow = screenState.isMovingHalfLeftNow,
                            )
                            dragState.isOnTrailingNewSpread = false
                            dragState.activeLeftPageIndex = leftIdx
                            dragState.activeRightPageIndex = rightIdx
                            lastTouchedLargePage = leftIdx
                            onActivePageChanged(curSpread * 2)
                        }
                    }
                    DragEdgeAutoFlip(isDragging = isDragging, dragState = dragState, pagerState = spreadPagerState)
                ReportWallpaperScroll(pagerState = spreadPagerState, realPageCount = baseSpreadCount)

                    Column(modifier = Modifier.fillMaxSize()) {
                        HorizontalPager(
                            state = spreadPagerState,
                            userScrollEnabled = !isDragging && resizingWidgetId == null,
                            beyondViewportPageCount = 1,
                            modifier = Modifier
                                .weight(1f)
                                .homeEdgeBoundaryHaptics(
                                    pagerState = spreadPagerState,
                                loopPages = settings.homeInfiniteScroll,
                                realPageCount = baseSpreadCount,
                                    enabled = !isDragging && resizingWidgetId == null,
                                    onSwipeRightFromFirstPage = if (settings.enableGoogleFeed) { { launchGoogleFeed(context) } } else null,
                                ),
                        ) { spreadIdx ->
                            if (spreadIdx >= baseSpreadCount) {
                                NewPageDropZone(
                                    isWidget = isDraggingWidget,
                                    isFolder = dragState.draggingFolderId != null,
                                )
                            } else {
                                val basePage = spreadIdx * 2
                                val (leftPageIdx, rightPageIdx) = FoldPagePairs.orderedPair(
                                    coverPage = basePage,
                                    pageCount = paddedPanes.size,
                                    order = settings.pageOrder,
                                    isRtlLanguage = isRtl,
                                    isMovingHalfLeftUpright = screenState.isMovingHalfLeftUpright,
                                    isMovingHalfLeftNow = screenState.isMovingHalfLeftNow,
                                )

                                val leftModifier = Modifier.foldPaneTransform(transition, isLeftPane = true)
                                val rightModifier = Modifier.foldPaneTransform(transition, isLeftPane = false)

                                Row(
                                    modifier = Modifier
                                        .fillMaxSize()
                                        .clipToBounds()
                                        .homePageTransition(
                                            pagerState = spreadPagerState,
                                            pageIndex = spreadIdx,
                                            animation = settings.homeSwipeAnimation,
                                            isFoldAnimating = transition.isAnimating,
                                        ),
                                ) {
                                    UnfoldedSplitPane(
                                        paneApps = paddedPanes.getOrElse(leftPageIdx) { emptyList() },
                                        paneFolders = foldersByPage[leftPageIdx].orEmpty(),
                            paneFolderLayout = folderLayoutsByPage[leftPageIdx],
                                        paneWidgets = widgetsByPage[leftPageIdx].orEmpty(),
                                        appByPkg = appByPkg,
                                        pageIndex = leftPageIdx,
                                        paneIndex = 0,
                                        spreadLeftPageIdx = leftPageIdx,
                                        spreadRightPageIdx = rightPageIdx,
                                        paneXStart = 0f,
                                        paneModifier = leftModifier,
                                        frameShape = frameShape,
                                        overviewBg = overviewBg,
                                        overviewBorder = overviewBorder,
                                        isOverviewMode = isOverviewMode,
                                        editingLayout = editingLayout,
                                        settings = settings,
                                        transition = transition,
                                        dragState = dragState,
                                        widgetController = widgetController,
                                        onEnterOverview = onEnterOverview,
                                        onDropWidget = onDropWidget,
                                        onMoveWidgetOrder = onMoveWidgetOrder,
                                        onMoveWidgetPage = onMoveWidgetPage,
                                        onSwapWidgetPane = onSwapWidgetPane,
                                        onResizeWidget = onResizeWidget,
                                        onRemoveWidget = onRemoveWidget,
                                        maxGridRows = maxGridRows,
                                        cellRowHeightDp = cellRowHeightDp,
                                        resizingWidgetId = resizingWidgetId,
                                        widgetConfigVersion = widgetConfigVersion,
                                        onConfigureWidget = onConfigureWidget,
                                        onStartResizeWidget = onStartResizeWidget,
                                        onFinishResizeWidget = onFinishResizeWidget,
                                        onResizeWidgetGrid = onResizeWidgetGrid,
                                        onLaunchApp = { pkg ->
                                            lastTouchedLargePage = leftPageIdx
                                            onLaunchApp(pkg)
                                        },
                                        onOpenFolder = { folder ->
                                            lastTouchedLargePage = leftPageIdx
                                            onOpenFolder(folder)
                                        },
                                        onEditFolder = onEditFolder,
                                        onMoveFolderPage = onMoveFolderPage,
                                        onDeleteFolder = onDeleteFolder,
                                        onShowMenu = {},
                                        onEditAppIcon = onEditAppIcon,
                                        onToggleDockPin = onToggleDockPin,
                                        onToggleHomePin = onToggleHomePin,
                                        onHideApp = onHideApp,
                                        onDropAppMove = onDropAppMove,
                                        onOpenDrawerBySwipe = onOpenDrawerBySwipe,
                                        onLaunchAppPair = onLaunchAppPair,
                                        onOpenSearchSettings = onOpenSearchSettings,
                                        modifier = Modifier.weight(1f).fillMaxHeight(),
                                    )
                                    Spacer(modifier = Modifier.width(16.dp))
                                    UnfoldedSplitPane(
                                        paneApps = paddedPanes.getOrElse(rightPageIdx) { emptyList() },
                                        paneFolders = foldersByPage[rightPageIdx].orEmpty(),
                            paneFolderLayout = folderLayoutsByPage[rightPageIdx],
                                        paneWidgets = widgetsByPage[rightPageIdx].orEmpty(),
                                        appByPkg = appByPkg,
                                        pageIndex = rightPageIdx,
                                        paneIndex = 1,
                                        spreadLeftPageIdx = leftPageIdx,
                                        spreadRightPageIdx = rightPageIdx,
                                        paneXStart = 0.52f,
                                        paneModifier = rightModifier,
                                        frameShape = frameShape,
                                        overviewBg = overviewBg,
                                        overviewBorder = overviewBorder,
                                        isOverviewMode = isOverviewMode,
                                        editingLayout = editingLayout,
                                        settings = settings,
                                        transition = transition,
                                        dragState = dragState,
                                        widgetController = widgetController,
                                        onEnterOverview = onEnterOverview,
                                        onDropWidget = onDropWidget,
                                        onMoveWidgetOrder = onMoveWidgetOrder,
                                        onMoveWidgetPage = onMoveWidgetPage,
                                        onSwapWidgetPane = onSwapWidgetPane,
                                        onResizeWidget = onResizeWidget,
                                        onRemoveWidget = onRemoveWidget,
                                        maxGridRows = maxGridRows,
                                        cellRowHeightDp = cellRowHeightDp,
                                        resizingWidgetId = resizingWidgetId,
                                        widgetConfigVersion = widgetConfigVersion,
                                        onConfigureWidget = onConfigureWidget,
                                        onStartResizeWidget = onStartResizeWidget,
                                        onFinishResizeWidget = onFinishResizeWidget,
                                        onResizeWidgetGrid = onResizeWidgetGrid,
                                        onLaunchApp = { pkg ->
                                            lastTouchedLargePage = rightPageIdx
                                            onLaunchApp(pkg)
                                        },
                                        onOpenFolder = { folder ->
                                            lastTouchedLargePage = rightPageIdx
                                            onOpenFolder(folder)
                                        },
                                        onEditFolder = onEditFolder,
                                        onMoveFolderPage = onMoveFolderPage,
                                        onDeleteFolder = onDeleteFolder,
                                        onShowMenu = {},
                                        onEditAppIcon = onEditAppIcon,
                                        onToggleDockPin = onToggleDockPin,
                                        onToggleHomePin = onToggleHomePin,
                                        onHideApp = onHideApp,
                                        onDropAppMove = onDropAppMove,
                                        onOpenDrawerBySwipe = onOpenDrawerBySwipe,
                                        onLaunchAppPair = onLaunchAppPair,
                                        onOpenSearchSettings = onOpenSearchSettings,
                                        modifier = Modifier.weight(1f).fillMaxHeight(),
                                    )
                                }
                            }
                        }
                        if (settings.showPageIndicator && spreadCount > 1) {
                            PageDotsRow(pageCount = spreadCount, activeIndex = spreadPagerState.currentPage, hasTrailingNewPage = isDragging)
                        }
                    }
                    DragEdgeIndicators(isDragging = isDragging, currentPage = spreadPagerState.currentPage, maxPage = spreadCount - 1)
                }
            }
        }
    }
    } // CompositionLocalProvider(LocalManageWidgetStack)
}

private fun Modifier.dashedSilhouetteBorder(
    color: Color,
    cornerRadiusDp: Dp,
    strokeWidthDp: Dp = 2.dp,
    dashDp: Dp = 8.dp,
    gapDp: Dp = 6.dp,
): Modifier = this.drawWithCache {
    val strokePx = strokeWidthDp.toPx()
    val cornerPx = cornerRadiusDp.toPx()
    val effect = PathEffect.dashPathEffect(floatArrayOf(dashDp.toPx(), gapDp.toPx()), 0f)
    val stroke = Stroke(width = strokePx, pathEffect = effect, cap = StrokeCap.Round)
    onDrawWithContent {
        drawContent()
        val half = strokePx / 2f
        drawRoundRect(
            color = color,
            topLeft = Offset(half, half),
            size = Size((size.width - strokePx).coerceAtLeast(1f), (size.height - strokePx).coerceAtLeast(1f)),
            cornerRadius = CornerRadius(cornerPx, cornerPx),
            style = stroke,
        )
    }
}

@Composable
private fun FreeWidgetLayer(
    widgets: List<PinnedWidgetEntry>,
    paneSize: IntSize,
    maxCols: Int,
    maxGridRows: Int,
    cellRowHeightDp: Int,
    isUnfoldedSplit: Boolean,
    pageIndex: Int,
    paneIndex: Int,
    isOverviewMode: Boolean,
    settings: LauncherSettings,
    dragState: HomeDragState,
    widgetController: LauncherWidgetController,
    resizingWidgetId: Int?,
    widgetConfigVersion: Int,
    onEnterOverview: () -> Unit,
    onDropWidget: (widgetId: Int, targetPane: Int, offsetXFraction: Float, offsetYFraction: Float) -> Unit,
    onMoveWidgetOrder: (Int, Int) -> Unit,
    onMoveWidgetPage: (Int, Int) -> Unit,
    onSwapWidgetPane: (Int) -> Unit,
    onResizeWidget: (Int, Int) -> Unit,
    onRemoveWidget: (Int) -> Unit,
    onConfigureWidget: (Int) -> Unit,
    onStartResizeWidget: (Int) -> Unit,
    onFinishResizeWidget: () -> Unit,
    onResizeWidgetGrid: (Int, Int, Int, Int, Float?, Float?) -> Unit,
) {
    val isDraggingWidget = (dragState.draggingWidgetId != null || dragState.draggingPickerWidget != null) && !dragState.hoveredOverRemove
    val isWidgetDropTarget = isDraggingWidget &&
        pageIndex == dragState.resolveDropPage(isSplitPages = isUnfoldedSplit, paneIdx = dragState.hoveredPaneIndex) &&
        (!isUnfoldedSplit || paneIndex == dragState.hoveredPaneIndex)
    if (widgets.isEmpty() && !isWidgetDropTarget) return
    // Wait until this pane has been measured before mounting widgets or offset animations;
    // avoids frame-1 IntSize.Zero -> final height slide-in jumps and bogus initial size IPC.
    if (paneSize.width <= 0 || paneSize.height <= 0) return
    val density = LocalDensity.current
    val safeMaxCols = maxCols.coerceAtLeast(1)
    val safeMaxRows = maxGridRows.coerceAtLeast(2)
    val paneWidthPx = paneSize.width.toFloat()
    val paneHeightPx = paneSize.height.toFloat()
    val paneHeightDp = if (paneHeightPx > 80f) {
        with(density) { paneHeightPx.toDp().value }
    } else {
        (cellRowHeightDp * safeMaxRows).toFloat()
    }
    // Derive cell row height directly from this pane's actual laid-out height so stacked widgets fill the screen cleanly!
    val safeRowHeight = (paneHeightDp / safeMaxRows).toInt().coerceIn(52, 144)
    val maxCommittedHeightDp = (safeMaxRows * safeRowHeight).coerceIn(72, 720)
    val widgetPadDp = settings.widgetPaddingDp.coerceIn(0f, 20f)
    val widgetSpacingDp = settings.widgetSpacingDp.coerceIn(0f, 28f)
    val widgetPadPx = with(density) { widgetPadDp.dp.toPx() }
    val gapPx = with(density) { widgetSpacingDp.dp.toPx() }
    val minWidgetHeightPx = with(density) { 76.dp.toPx() }

    val onManageStack = LocalManageWidgetStack.current
    val widgetSlots = remember(widgets) { WidgetStackLogic.groupWidgetsIntoSlots(widgets) }

    data class PlacedWidgetSlot(
        val slot: WidgetSlot,
        val offsetXPx: Int,
        val offsetYPx: Int,
        val widthPx: Float,
        val heightPx: Float,
        val maxAllowedHeightDp: Int,
    ) {
        val entry: PinnedWidgetEntry get() = slot.anchor
    }

    // Compute collision-free placements respecting each slot's free (x, y) coordinates
    val placedWidgets = remember(
        widgetSlots,
        paneWidthPx,
        paneHeightPx,
        safeMaxCols,
        safeMaxRows,
        safeRowHeight,
        widgetPadDp,
        widgetSpacingDp,
        resizingWidgetId,
        density.density,
    ) {
        var legacyTopIdx = 0
        var legacyBottomIdx = 0
        val raw = widgetSlots.mapIndexed { idx, slot ->
            val widget = slot.anchor
            val hasFreeCoords = widget.offsetYFraction >= 0f
            val effectiveX = if (hasFreeCoords) widget.offsetXFraction.coerceIn(0f, 1f) else 0f
            val effectiveY = if (hasFreeCoords) {
                widget.offsetYFraction.coerceIn(0f, 1f)
            } else if (widget.placeAtBottom) {
                (0.95f - legacyBottomIdx++ * 0.30f).coerceIn(0.05f, 1f)
            } else {
                (legacyTopIdx++ * 0.30f).coerceIn(0f, 0.85f)
            }
            val committedCols = widget.spanCols.coerceIn(1, safeMaxCols)
            val committedRows = widget.spanRows.coerceIn(1, safeMaxRows)
            val widthFraction = (committedCols.toFloat() / safeMaxCols.toFloat()).coerceIn(0.25f, 1f)
            val widthPx = paneWidthPx * widthFraction
            val desiredHeightDp = (committedRows * safeRowHeight).coerceIn(72, maxCommittedHeightDp)
            val desiredHeightPx = with(density) { desiredHeightDp.dp.toPx() }
            val maxOffsetX = (paneWidthPx - widthPx).coerceAtLeast(0f)
            val maxOffsetY = (paneHeightPx - desiredHeightPx).coerceAtLeast(0f)
            val targetX = if (paneWidthPx > 0f) maxOffsetX * effectiveX else 0f
            val targetY = if (paneWidthPx > 0f) maxOffsetY * effectiveY else 0f
            Triple(idx, effectiveY, PlacedWidgetSlot(slot, targetX.roundToInt(), targetY.roundToInt(), widthPx, desiredHeightPx, maxCommittedHeightDp))
        }.sortedWith(compareBy<Triple<Int, Float, PlacedWidgetSlot>> { it.second }.thenBy { it.first })

        val result = ArrayList<PlacedWidgetSlot>(raw.size)
        for ((_, _, candidate) in raw) {
            val cLeft = candidate.offsetXPx.toFloat()
            val cRight = cLeft + candidate.widthPx
            var y = candidate.offsetYPx.toFloat()
            // Always preserve each slot's own committed height so resizing a widget above NEVER
            // crushes or shrinks the widget below!
            val h = candidate.heightPx.coerceAtMost(paneHeightPx.coerceAtLeast(minWidgetHeightPx))

            // Keep clean vertical spacing from already-placed slots sharing horizontal columns
            if (paneHeightPx > 80f) {
                var minAllowedY = 0f
                for (prev in result) {
                    val pLeft = prev.offsetXPx.toFloat()
                    val pRight = pLeft + prev.widthPx
                    val overlapsX = cLeft < pRight - 4f && pLeft < cRight - 4f
                    if (overlapsX) {
                        val prevBottom = prev.offsetYPx + prev.heightPx + gapPx
                        if (prevBottom > minAllowedY) {
                            minAllowedY = prevBottom
                        }
                    }
                }
                if (y < minAllowedY) {
                    y = minAllowedY
                }
                if (y + h > paneHeightPx) {
                    y = (paneHeightPx - h).coerceAtLeast(0f)
                }
            }
            result.add(
                candidate.copy(
                    offsetYPx = y.roundToInt().coerceAtLeast(0),
                    heightPx = h,
                    maxAllowedHeightDp = maxCommittedHeightDp,
                ),
            )
        }
        result
    }

    val haptics = LocalHapticFeedback.current
    val paneKey = dragState.paneBoundsKey(pageIndex, paneIndex)
    var paneBoundsInRoot by remember(pageIndex, paneIndex) { mutableStateOf<Rect?>(null) }
    SideEffect {
        if (paneWidthPx > 1f && paneHeightPx > 1f) {
            dragState.activePaneUnscaledSizeByKey[paneKey] = Size(paneWidthPx, paneHeightPx)
        }
    }
    Box(
        modifier = Modifier
            .fillMaxSize()
            .onGloballyPositioned { coords ->
                val bounds = coords.boundsInRoot()
                paneBoundsInRoot = bounds
                if (bounds.width > 1f && bounds.height > 1f) {
                    dragState.activePaneBoundsByKey[paneKey] = bounds
                }
            },
    ) {
        placedWidgets.forEach { placed ->
            val slot = placed.slot
            val widget = placed.entry
            val isResizingThis = slot.widgets.any { it.appWidgetId == resizingWidgetId }
            val isDraggingThis = slot.widgets.any { it.appWidgetId == dragState.draggingWidgetId }
            val hideSourceForRootOverlay = isDraggingThis && dragState.draggingWidgetSnapshot != null

            key(slot.slotKey) {
                val targetOffset = IntOffset(placed.offsetXPx, placed.offsetYPx)
                val slotWidgetIds = remember(slot.widgets) { slot.widgets.map { it.appWidgetId } }
                val initialDropOffset = remember(slot.slotKey) {
                    if (!isDraggingThis) {
                        dragState.consumePendingDropOffset(slotWidgetIds, pageIndex, paneIndex)
                    } else {
                        null
                    }
                }
                val offsetAnimatable = remember(slot.slotKey) {
                    Animatable(initialDropOffset ?: targetOffset, IntOffset.VectorConverter)
                }
                LaunchedEffect(isDraggingThis, hideSourceForRootOverlay, paneWidthPx, paneHeightPx) {
                    if (isDraggingThis && !hideSourceForRootOverlay) {
                        snapshotFlow {
                            val activeId = dragState.draggingWidgetId
                            val stillMine = activeId != null && activeId in slotWidgetIds
                            if (!stillMine) {
                                null
                            } else {
                                Triple(dragState.pointerInRoot, dragState.dragGrabOffsetPx, paneBoundsInRoot)
                            }
                        }.collect { sample ->
                            if (sample == null) return@collect
                            val (ptr, grab, b) = sample
                            val origin = b?.topLeft ?: Offset.Zero
                            val sx = if (b != null && paneWidthPx > 1f) (b.width / paneWidthPx).coerceIn(0.5f, 1.5f) else 1f
                            val sy = if (b != null && paneHeightPx > 1f) (b.height / paneHeightPx).coerceIn(0.5f, 1.5f) else 1f
                            val lx = ((ptr.x - origin.x) / sx - grab.x).roundToInt()
                            val ly = ((ptr.y - origin.y) / sy - grab.y).roundToInt()
                            offsetAnimatable.snapTo(IntOffset(lx, ly))
                        }
                    }
                }
                LaunchedEffect(targetOffset, isDraggingThis) {
                    if (!isDraggingThis) {
                        val droppedAt = dragState.consumePendingDropOffset(slotWidgetIds, pageIndex, paneIndex)
                        if (droppedAt != null) {
                            offsetAnimatable.snapTo(droppedAt)
                        }
                        if (offsetAnimatable.value != targetOffset) {
                            offsetAnimatable.animateTo(
                                targetValue = targetOffset,
                                animationSpec = spring(dampingRatio = 0.88f, stiffness = 1200f),
                            )
                        }
                    }
                }
                val slotWidthDp = with(density) { placed.widthPx.toDp() }
                val slotHeightDp = with(density) { placed.heightPx.toDp() }

                Box(
                    modifier = Modifier
                        .offset {
                            val pending = if (
                                !isDraggingThis &&
                                dragState.pendingDropPage == pageIndex &&
                                dragState.pendingDropPane == paneIndex &&
                                dragState.pendingDropWidgetId in slotWidgetIds
                            ) {
                                dragState.pendingDropLocalOffset
                            } else {
                                null
                            }
                            pending ?: offsetAnimatable.value
                        }
                        .zIndex(
                            when {
                                isDraggingThis -> 30f
                                isResizingThis -> 10f
                                else -> 2f
                            },
                        )
                        .graphicsLayer {
                            alpha = if (hideSourceForRootOverlay) 0f else 1f
                        },
                ) {
                    if (slot.isStack) {
                        SmartWidgetStackContainer(
                            slot = slot,
                            dragState = dragState,
                            cornerRadiusDp = settings.widgetCornerRadiusDp,
                            modifier = Modifier.size(width = slotWidthDp, height = slotHeightDp),
                        ) { member, _, totalCount ->
                            HostedWidgetCard(
                                entry = member,
                                controller = widgetController,
                                dragState = dragState,
                                isEditMode = isOverviewMode,
                                allowMove = settings.allowMovableItems && !settings.lockDesktop,
                                allowResize = settings.allowWidgetResizing && !settings.lockDesktop,
                                dragHapticsEnabled = settings.dragHapticsEnabled,
                                isUnfoldedSplit = isUnfoldedSplit,
                                onEnterEditMode = onEnterOverview,
                                onDropWidget = onDropWidget,
                                onMoveOrder = { delta -> onMoveWidgetOrder(member.appWidgetId, delta) },
                                onMovePage = { delta -> onMoveWidgetPage(member.appWidgetId, delta) },
                                onSwapPane = { if (isUnfoldedSplit) onSwapWidgetPane(member.appWidgetId) },
                                onResize = { newHeight -> onResizeWidget(member.appWidgetId, newHeight) },
                                onRemove = { onRemoveWidget(member.appWidgetId) },
                                containerWidthPx = paneWidthPx,
                                maxAllowedHeightDp = placed.maxAllowedHeightDp,
                                maxResizeHeightDp = maxCommittedHeightDp,
                                maxCols = maxCols,
                                maxRows = maxGridRows,
                                cellRowHeightDp = safeRowHeight,
                                isResizing = isResizingThis,
                                widgetConfigVersion = widgetConfigVersion,
                                widgetCornerRadiusDp = settings.widgetCornerRadiusDp,
                                widgetPaddingDp = settings.widgetPaddingDp,
                                widgetSpacingDp = settings.widgetSpacingDp,
                                widgetShowBackground = settings.widgetShowBackground,
                                widgetFrostAlpha = settings.glassOpacity,
                                widgetFrostSheen = settings.glassHighlightStrength,
                                widgetLiquidRefraction = settings.liquidRefractionStrength,
                                widgetRoundCorners = settings.widgetRoundCorners,
                                onConfigureWidget = onConfigureWidget,
                                onStartResize = { onStartResizeWidget(member.appWidgetId) },
                                onFinishResize = onFinishResizeWidget,
                                onResizeGrid = { cols, rows, h -> onResizeWidgetGrid(member.appWidgetId, cols, rows, h, null, null) },
                                onManageStack = onManageStack?.let { cb -> { cb(member.appWidgetId) } },
                                stackCount = totalCount,
                                slotWidthPx = placed.widthPx,
                                slotHeightPx = placed.heightPx,
                                sourcePageIndex = pageIndex,
                                sourcePaneIndex = paneIndex,
                            )
                        }
                    } else {
                        HostedWidgetCard(
                            entry = widget,
                            controller = widgetController,
                            dragState = dragState,
                            isEditMode = isOverviewMode,
                            allowMove = settings.allowMovableItems && !settings.lockDesktop,
                            allowResize = settings.allowWidgetResizing && !settings.lockDesktop,
                            dragHapticsEnabled = settings.dragHapticsEnabled,
                            isUnfoldedSplit = isUnfoldedSplit,
                            onEnterEditMode = onEnterOverview,
                            onDropWidget = onDropWidget,
                            onMoveOrder = { delta -> onMoveWidgetOrder(widget.appWidgetId, delta) },
                            onMovePage = { delta -> onMoveWidgetPage(widget.appWidgetId, delta) },
                            onSwapPane = { if (isUnfoldedSplit) onSwapWidgetPane(widget.appWidgetId) },
                            onResize = { newHeight -> onResizeWidget(widget.appWidgetId, newHeight) },
                            onRemove = { onRemoveWidget(widget.appWidgetId) },
                            containerWidthPx = paneWidthPx,
                            maxAllowedHeightDp = placed.maxAllowedHeightDp,
                            maxResizeHeightDp = maxCommittedHeightDp,
                            maxCols = maxCols,
                            maxRows = maxGridRows,
                            cellRowHeightDp = safeRowHeight,
                            isResizing = isResizingThis,
                            widgetConfigVersion = widgetConfigVersion,
                            widgetCornerRadiusDp = settings.widgetCornerRadiusDp,
                            widgetPaddingDp = settings.widgetPaddingDp,
                            widgetSpacingDp = settings.widgetSpacingDp,
                            widgetShowBackground = settings.widgetShowBackground,
                            widgetFrostAlpha = settings.glassOpacity,
                            widgetFrostSheen = settings.glassHighlightStrength,
                            widgetLiquidRefraction = settings.liquidRefractionStrength,
                            widgetRoundCorners = settings.widgetRoundCorners,
                            onConfigureWidget = onConfigureWidget,
                            onStartResize = { onStartResizeWidget(widget.appWidgetId) },
                            onFinishResize = onFinishResizeWidget,
                            onResizeGrid = { cols, rows, h -> onResizeWidgetGrid(widget.appWidgetId, cols, rows, h, null, null) },
                            onManageStack = onManageStack?.let { cb -> { cb(widget.appWidgetId) } },
                            stackCount = 1,
                            slotWidthPx = placed.widthPx,
                            slotHeightPx = placed.heightPx,
                            sourcePageIndex = pageIndex,
                            sourcePaneIndex = paneIndex,
                        )
                    }
                }
            }
        }

        // Full-pane Lawnchair 16-dev Resize Overlay (unclipped handle hits + blocks Home swipe-up!)
        val resizingPlaced = resizingWidgetId?.let { targetId ->
            placedWidgets.firstOrNull { p -> p.slot.widgets.any { it.appWidgetId == targetId } }
        }
        val resizingMember = resizingWidgetId?.let { targetId ->
            resizingPlaced?.slot?.widgets?.firstOrNull { it.appWidgetId == targetId }
        } ?: resizingPlaced?.entry
        if (resizingPlaced != null && resizingMember != null && paneWidthPx > 20f && paneHeightPx > 20f) {
            val siblingRects = remember(placedWidgets, resizingPlaced.slot.slotKey) {
                placedWidgets
                    .filter { it.slot.slotKey != resizingPlaced.slot.slotKey }
                    .map { sib ->
                        Rect(
                            left = sib.offsetXPx.toFloat(),
                            top = sib.offsetYPx.toFloat(),
                            right = sib.offsetXPx + sib.widthPx,
                            bottom = sib.offsetYPx + sib.heightPx,
                        )
                    }
            }
            WidgetResizeOverlay(
                entry = resizingMember,
                controller = widgetController,
                widgetOffsetXPx = resizingPlaced.offsetXPx,
                widgetOffsetYPx = resizingPlaced.offsetYPx,
                widgetWidthPx = resizingPlaced.widthPx,
                widgetHeightPx = resizingPlaced.heightPx,
                paneWidthPx = paneWidthPx,
                paneHeightPx = paneHeightPx,
                maxCols = maxCols,
                maxRows = maxGridRows,
                cellRowHeightDp = safeRowHeight,
                widgetCornerRadiusDp = settings.widgetCornerRadiusDp,
                widgetPaddingDp = settings.widgetPaddingDp,
                widgetSpacingDp = settings.widgetSpacingDp,
                allowMove = settings.allowMovableItems && !settings.lockDesktop,
                allowResize = settings.allowWidgetResizing && !settings.lockDesktop,
                dragHapticsEnabled = settings.dragHapticsEnabled,
                isUnfoldedSplit = isUnfoldedSplit,
                siblingRects = siblingRects,
                onConfigureWidget = onConfigureWidget,
                onMovePage = { delta -> onMoveWidgetPage(resizingMember.appWidgetId, delta) },
                onSwapPane = { if (isUnfoldedSplit) onSwapWidgetPane(resizingMember.appWidgetId) },
                onRemove = { onRemoveWidget(resizingMember.appWidgetId) },
                onFinishResize = onFinishResizeWidget,
                onCommitResize = { cols, rows, h, newOffX, newOffY ->
                    onResizeWidgetGrid(resizingMember.appWidgetId, cols, rows, h, newOffX, newOffY)
                },
                onManageStack = onManageStack?.let { cb -> { cb(resizingMember.appWidgetId) } },
                stackCount = resizingPlaced.slot.widgets.size,
                modifier = Modifier.zIndex(25f),
            )
        }

        // Live Grid-Snapped Widget Drop Placement Silhouette showing exact snapped landing cell
        if (isWidgetDropTarget && paneWidthPx > 20f && paneHeightPx > 20f) {
            val spanCols = dragState.draggingWidgetSpanCols.coerceIn(1, safeMaxCols)
            val spanRows = dragState.draggingWidgetSpanRows.coerceIn(1, safeMaxRows)
            val (snappedXFrac, snappedYFrac) = HomeReorderLogic.snapWidgetFractionsToGrid(
                rawXFraction = dragState.hoveredWidgetXFraction,
                rawYFraction = dragState.hoveredWidgetYFraction,
                spanCols = spanCols,
                spanRows = spanRows,
                maxCols = safeMaxCols,
                maxRows = safeMaxRows,
            )
            val widthFraction = (spanCols.toFloat() / safeMaxCols.toFloat()).coerceIn(0.25f, 1f)
            val silWidthPx = paneWidthPx * widthFraction
            val silDesiredHeightDp = (spanRows * safeRowHeight).coerceIn(72, maxCommittedHeightDp)
            val silDesiredHeightPx = with(density) { silDesiredHeightDp.dp.toPx() } + widgetPadPx
            val maxOffX = (paneWidthPx - silWidthPx).coerceAtLeast(0f)
            val maxOffY = (paneHeightPx - silDesiredHeightPx).coerceAtLeast(0f)
            val silX = (maxOffX * snappedXFrac)
            var silY = (maxOffY * snappedYFrac)
            var silH = silDesiredHeightPx

            // Resolve vertical placement against non-dragged neighbor widgets so silhouette matches final snap
            val otherWidgets = placedWidgets.filter { it.entry.appWidgetId != dragState.draggingWidgetId }
            val cLeft = silX
            val cRight = silX + silWidthPx
            var minAllowedY = 0f
            for (other in otherWidgets) {
                val pLeft = other.offsetXPx.toFloat()
                val pRight = pLeft + other.widthPx
                if (cLeft < pRight - 4f && pLeft < cRight - 4f) {
                    val otherTop = other.offsetYPx.toFloat()
                    val otherBottom = otherTop + other.heightPx + gapPx
                    if (silY < otherBottom && silY + silH > otherTop - gapPx && silY >= otherTop - silH * 0.4f) {
                        if (otherBottom > minAllowedY) minAllowedY = otherBottom
                    }
                }
            }
            if (silY < minAllowedY) silY = minAllowedY
            if (silY + silH > paneHeightPx) {
                silH = (paneHeightPx - silY).coerceAtLeast(minWidgetHeightPx).coerceAtMost(silH)
                if (silY + silH > paneHeightPx) {
                    silY = (paneHeightPx - silH).coerceAtLeast(0f)
                }
            }

            val targetSilOffset = IntOffset(silX.roundToInt(), silY.roundToInt())
            val animatedSilOffset by animateIntOffsetAsState(
                targetValue = targetSilOffset,
                animationSpec = spring(dampingRatio = 0.78f, stiffness = 560f),
                label = "WidgetSilhouetteSnap",
            )
            var lastSnapKey by remember { mutableStateOf("") }
            val snapKey = "${snappedXFrac}_${snappedYFrac}_$pageIndex"
            LaunchedEffect(snapKey) {
                if (lastSnapKey.isNotEmpty() && lastSnapKey != snapKey && settings.dragHapticsEnabled) {
                    haptics.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                }
                lastSnapKey = snapKey
            }

            val silCornerDp = settings.widgetCornerRadiusDp.coerceIn(8f, 32f).dp
            val silShape = RoundedCornerShape(silCornerDp)
            val silWidthDp = with(density) { silWidthPx.toDp() }
            val silHeightDp = with(density) { silH.toDp() }

            Box(
                modifier = Modifier
                    .offset { animatedSilOffset }
                    .size(width = silWidthDp, height = silHeightDp)
                    .padding(horizontal = (widgetPadDp * 0.5f).dp, vertical = (widgetPadDp * 0.5f).dp)
                    .zIndex(15f)
                    .clip(silShape)
                    .background(MaterialTheme.colorScheme.primary.copy(alpha = 0.22f))
                    .dashedSilhouetteBorder(
                        color = MaterialTheme.colorScheme.primary.copy(alpha = 0.92f),
                        cornerRadiusDp = silCornerDp,
                        strokeWidthDp = 2.2.dp,
                    ),
                contentAlignment = Alignment.Center,
            ) {
                Surface(
                    shape = CircleShape,
                    color = MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.92f),
                    contentColor = MaterialTheme.colorScheme.onPrimaryContainer,
                ) {
                    Text(
                        text = "${spanCols}×${spanRows} • ${dragState.draggingWidgetLabel.ifBlank { "Widget" }}",
                        style = MaterialTheme.typography.labelMedium,
                        fontWeight = FontWeight.SemiBold,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                        modifier = Modifier.padding(horizontal = 12.dp, vertical = 5.dp),
                    )
                }
            }
        }
    }
}

@Composable
private fun UnfoldedSplitPane(
    paneApps: List<AppInfo?>,
    paneFolders: List<HomeFolderEntry>,
    paneFolderLayout: HomeFolderSlots.PageLayout?,
    paneWidgets: List<PinnedWidgetEntry>,
    appByPkg: Map<String, AppInfo>,
    pageIndex: Int,
    paneIndex: Int,
    spreadLeftPageIdx: Int,
    spreadRightPageIdx: Int,
    paneXStart: Float,
    paneModifier: Modifier,
    frameShape: RoundedCornerShape,
    overviewBg: Color,
    overviewBorder: BorderStroke?,
    isOverviewMode: Boolean,
    editingLayout: Boolean,
    settings: LauncherSettings,
    transition: FoldTransitionState,
    dragState: HomeDragState,
    widgetController: LauncherWidgetController,
    onEnterOverview: () -> Unit,
    onDropWidget: (widgetId: Int, targetPage: Int, targetPane: Int, offsetXFraction: Float, offsetYFraction: Float) -> Unit,
    onMoveWidgetOrder: (Int, Int) -> Unit,
    onMoveWidgetPage: (Int, Int) -> Unit,
    onSwapWidgetPane: (Int) -> Unit,
    onResizeWidget: (Int, Int) -> Unit,
    onRemoveWidget: (Int) -> Unit,
    maxGridRows: Int,
    cellRowHeightDp: Int,
    resizingWidgetId: Int?,
    widgetConfigVersion: Int,
    onConfigureWidget: (Int) -> Unit,
    onStartResizeWidget: (Int) -> Unit,
    onFinishResizeWidget: () -> Unit,
    onResizeWidgetGrid: (Int, Int, Int, Int, Float?, Float?) -> Unit,
    onLaunchApp: (String) -> Unit,
    onOpenFolder: (HomeFolderEntry) -> Unit,
    onEditFolder: (HomeFolderEntry) -> Unit,
    onMoveFolderPage: (folderId: String, delta: Int) -> Unit,
    onDeleteFolder: (folderId: String) -> Unit,
    onShowMenu: (AppInfo) -> Unit,
    onEditAppIcon: (AppInfo) -> Unit,
    onToggleDockPin: (String) -> Unit,
    onToggleHomePin: ((String, Boolean) -> Unit)?,
    onHideApp: ((String) -> Unit)?,
    onDropAppMove: (draggedPkg: String, targetPkg: String?, targetPage: Int, fromDock: Boolean, toDock: Boolean, inUnfolded: Boolean) -> Unit,
    onOpenDrawerBySwipe: () -> Unit,
    onLaunchAppPair: () -> Unit,
    onOpenSearchSettings: (() -> Unit)?,
    modifier: Modifier = Modifier,
) {
    val spec = LocalThemeSpec.current
    Surface(
        modifier = modifier
            .then(paneModifier)
            .glassEdge(frameShape, enabled = isOverviewMode && spec.glass),
        color = overviewBg,
        shape = frameShape,
        border = overviewBorder,
    ) {
        var contentSize by remember(pageIndex) { mutableStateOf(IntSize.Zero) }

        Column(modifier = Modifier.fillMaxSize().padding(horizontal = 4.dp)) {
            Box(
                modifier = Modifier
                    .weight(1f)
                    .fillMaxWidth()
                    .onSizeChanged { contentSize = it },
            ) {
                HomeIconGridPane(
                    apps = paneApps,
                    folders = paneFolders,
                    folderLayout = paneFolderLayout,
                    appByPkg = appByPkg,
                    columns = settings.unfoldedColumns,
                    settings = settings,
                    iconSizeDp = settings.iconSizeDp,
                    transition = transition,
                    dragState = dragState,
                    showGridGuides = editingLayout && settings.showEditGridGuides,
                    paneXStart = paneXStart,
                    paneXWidth = 0.48f,
                    isUnfoldedContext = true,
                    pageIndex = pageIndex,
                    paneIndex = paneIndex,
                    isSplitPane = true,
                    isWidgetResizing = resizingWidgetId != null,
                    bottomAlign = false,
                    onAppClick = onLaunchApp,
                    onOpenFolder = onOpenFolder,
                    onEditFolder = onEditFolder,
                    onMoveFolderPage = onMoveFolderPage,
                    onDeleteFolder = onDeleteFolder,
                    onShowMenu = onShowMenu,
                    onEditAppIcon = onEditAppIcon,
                    onToggleDockPin = onToggleDockPin,
                    onToggleHomePin = onToggleHomePin,
                    onHideApp = onHideApp,
                    onDropAppMove = { pkg, target, fromDock, toDock, unfolded ->
                        onDropAppMove(pkg, target, pageIndex, fromDock, toDock, unfolded)
                    },
                    modifier = Modifier.fillMaxSize(),
                )
                FreeWidgetLayer(
                    widgets = paneWidgets,
                    paneSize = contentSize,
                    maxCols = settings.unfoldedColumns,
                    maxGridRows = maxGridRows,
                    cellRowHeightDp = cellRowHeightDp,
                    isUnfoldedSplit = true,
                    pageIndex = pageIndex,
                    paneIndex = paneIndex,
                    isOverviewMode = isOverviewMode,
                    settings = settings,
                    dragState = dragState,
                    widgetController = widgetController,
                    resizingWidgetId = resizingWidgetId,
                    widgetConfigVersion = widgetConfigVersion,
                    onEnterOverview = onEnterOverview,
                    onDropWidget = { id, dropPane, ox, oy ->
                        val resolvedPage = if (dropPane == 0) spreadLeftPageIdx else spreadRightPageIdx
                        onDropWidget(id, resolvedPage, dropPane, ox, oy)
                    },
                    onMoveWidgetOrder = onMoveWidgetOrder,
                    onMoveWidgetPage = onMoveWidgetPage,
                    onSwapWidgetPane = onSwapWidgetPane,
                    onResizeWidget = onResizeWidget,
                    onRemoveWidget = onRemoveWidget,
                    onConfigureWidget = onConfigureWidget,
                    onStartResizeWidget = onStartResizeWidget,
                    onFinishResizeWidget = onFinishResizeWidget,
                    onResizeWidgetGrid = onResizeWidgetGrid,
                )
            }
        }
    }
}

@Composable
private fun NewPageDropZone(
    isWidget: Boolean = false,
    isFolder: Boolean = false,
) {
    val shape = RoundedCornerShape(28.dp)
    Box(
        modifier = Modifier
            .fillMaxSize()
            .padding(horizontal = 10.dp, vertical = 14.dp)
            .clip(shape)
            .background(MaterialTheme.colorScheme.primary.copy(alpha = 0.14f))
            .dashedSilhouetteBorder(
                color = MaterialTheme.colorScheme.primary.copy(alpha = 0.88f),
                cornerRadiusDp = 28.dp,
                strokeWidthDp = 2.dp,
            ),
        contentAlignment = Alignment.Center,
    ) {
        Column(
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(10.dp),
        ) {
            Surface(
                shape = CircleShape,
                color = MaterialTheme.colorScheme.primaryContainer,
                contentColor = MaterialTheme.colorScheme.onPrimaryContainer,
                modifier = Modifier.size(56.dp),
            ) {
                Box(contentAlignment = Alignment.Center) {
                    Icon(
                        imageVector = Icons.Default.Add,
                        contentDescription = null,
                        modifier = Modifier.size(28.dp),
                    )
                }
            }
            Text(
                text = "New Page",
                style = MaterialTheme.typography.titleMedium.copy(shadow = WallpaperTextShadow),
                fontWeight = FontWeight.Bold,
                color = Color.White,
            )
            Text(
                text = when {
                    isWidget -> "Release to place widget here"
                    isFolder -> "Release to place folder here"
                    else -> "Release to drop icon here"
                },
                style = MaterialTheme.typography.bodySmall,
                color = Color.White.copy(alpha = 0.85f),
            )
        }
    }
}

fun launchGoogleFeed(context: Context) {
    try {
        val intent = context.packageManager.getLaunchIntentForPackage("com.google.android.googlequicksearchbox")
        if (intent != null) {
            intent.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
            context.startActivity(intent)
        } else {
            val searchIntent = Intent(Intent.ACTION_WEB_SEARCH).apply {
                addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
            }
            context.startActivity(searchIntent)
        }
    } catch (e: Exception) {
        e.printStackTrace()
    }
}

/**
 * Triggers a crisp boundary haptic bump whenever the user overscrolls past the first (left)
 * or last (right) page of the home screen, and optionally launches Google Feed when swiping right on page 0.
 */
/**
 * Lays the element out [bleed] wider on each side than its slot (centred), so a clipping container
 * such as a pager clips at the screen edge rather than at the parent's padding. Pair it with the same
 * padding inside each page to keep the page content exactly where it was.
 */
private fun Modifier.horizontalBleed(bleed: Dp): Modifier = if (bleed <= 0.dp) {
    this
} else {
    layout { measurable, constraints ->
        val extra = bleed.roundToPx() * 2
        if (!constraints.hasBoundedWidth) {
            val p = measurable.measure(constraints)
            return@layout layout(p.width, p.height) { p.place(0, 0) }
        }
        val placeable = measurable.measure(
            constraints.copy(minWidth = constraints.minWidth + extra, maxWidth = constraints.maxWidth + extra),
        )
        layout((placeable.width - extra).coerceAtLeast(0), placeable.height) {
            placeable.place(-extra / 2, 0)
        }
    }
}

@Composable
private fun Modifier.homeEdgeBoundaryHaptics(
    pagerState: PagerState,
    enabled: Boolean,
    onSwipeRightFromFirstPage: (() -> Unit)? = null,
    // Infinite scrolling: swiping past the last page goes to the first, and past the first to the
    // last (unless the first-page swipe opens the Google app). Real page count, without the
    // trailing "new page" shown while dragging.
    loopPages: Boolean = false,
    realPageCount: Int = pagerState.pageCount,
): Modifier {
    val view = LocalView.current
    val loopScope = rememberCoroutineScope()
    val connection = remember(pagerState, view, enabled, onSwipeRightFromFirstPage, loopPages, realPageCount) {
        var hitBoundaryThisGesture = false
        var lastBumpMs = 0L
        object : NestedScrollConnection {
            override fun onPostScroll(
                consumed: Offset,
                available: Offset,
                source: NestedScrollSource,
            ): Offset {
                if (!enabled || source != NestedScrollSource.UserInput) return Offset.Zero
                if (abs(consumed.x) > 3f) {
                    hitBoundaryThisGesture = false
                    return Offset.Zero
                }
                val atLeftEdge = pagerState.currentPage == 0 && available.x > 6f
                val atRightEdge = pagerState.currentPage >= (pagerState.pageCount - 1).coerceAtLeast(0) && available.x < -6f
                if ((atLeftEdge || atRightEdge) && !hitBoundaryThisGesture) {
                    val now = SystemClock.uptimeMillis()
                    if (now - lastBumpMs >= 320L) {
                        hitBoundaryThisGesture = true
                        lastBumpMs = now
                        val canLoop = loopPages && realPageCount > 1
                        val loopTarget = when {
                            !canLoop -> null
                            atRightEdge -> 0
                            atLeftEdge && onSwipeRightFromFirstPage == null -> realPageCount - 1
                            else -> null
                        }
                        if (loopTarget != null) {
                            view.performHapticFeedback(HapticFeedbackConstants.CLOCK_TICK)
                            loopScope.launch { pagerState.animateScrollToPage(loopTarget) }
                            return Offset.Zero
                        }
                        val feedback = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.R) {
                            HapticFeedbackConstants.REJECT
                        } else {
                            HapticFeedbackConstants.LONG_PRESS
                        }
                        view.performHapticFeedback(feedback)
                        if (atLeftEdge && onSwipeRightFromFirstPage != null) {
                            onSwipeRightFromFirstPage()
                        }
                    }
                }
                return Offset.Zero
            }

            override suspend fun onPreFling(available: Velocity): Velocity {
                hitBoundaryThisGesture = false
                return Velocity.Zero
            }
        }
    }
    return this.nestedScroll(connection)
}

/**
 * Scrolling wallpaper: reports the Home pager position as a 0..1 wallpaper x-offset (and the page
 * count for offset steps). Provided only when "Scrolling wallpaper" is on.
 */
val LocalHomeWallpaperScroll = staticCompositionLocalOf<((xOffset: Float, pages: Int) -> Unit)?> { null }

@Composable
private fun ReportWallpaperScroll(pagerState: PagerState, realPageCount: Int) {
    val report = LocalHomeWallpaperScroll.current ?: return
    LaunchedEffect(pagerState, realPageCount, report) {
        snapshotFlow { pagerState.currentPage + pagerState.currentPageOffsetFraction }
            .collect { position ->
                val pages = realPageCount.coerceAtLeast(1)
                val x = if (pages <= 1) 0.5f else (position / (pages - 1)).coerceIn(0f, 1f)
                report(x, pages)
            }
    }
}

@Composable
private fun DragEdgeAutoFlip(
    isDragging: Boolean,
    dragState: HomeDragState,
    pagerState: PagerState,
) {
    val density = LocalDensity.current
    val view = LocalView.current
    val edgeWidthPx = with(density) { 46.dp.toPx() }
    val bounds = dragState.workspaceBounds
    val px = dragState.pointerInRoot.x

    val direction = when {
        !isDragging || bounds == null -> 0
        // A folder popup is open on top of Home: its own edge zones flip *folder* pages, so Home must not
        // flip underneath it. (Bounds are cleared as soon as the popup closes, e.g. after dragging out.)
        dragState.openFolderPanelBounds != null -> 0
        px >= bounds.right - edgeWidthPx -> 1
        px <= bounds.left + edgeWidthPx -> -1
        else -> 0
    }
    val latestDirection by rememberUpdatedState(direction)
    val latestPageCount by rememberUpdatedState(pagerState.pageCount)

    // Keyed only on pagerState & isDragging so currentPage changing mid-scroll or moving out of
    // the edge strip NEVER cancels an in-flight animateScrollToPage halfway between pages!
    LaunchedEffect(pagerState, isDragging) {
        if (!isDragging) {
            if (abs(pagerState.currentPageOffsetFraction) > 0.001f) {
                pagerState.animateScrollToPage(
                    pagerState.currentPage.coerceIn(0, (latestPageCount - 1).coerceAtLeast(0)),
                )
            }
            return@LaunchedEffect
        }

        var dwellMs = 0L
        var dwellDir = 0
        var bumpedEdgeDir = 0
        while (true) {
            val dir = latestDirection
            if (dir == 0) {
                dwellMs = 0L
                dwellDir = 0
                bumpedEdgeDir = 0
                delay(40L)
                continue
            }
            if (dir != dwellDir) {
                dwellDir = dir
                dwellMs = 0L
                bumpedEdgeDir = 0
            }
            delay(40L)
            dwellMs += 40L
            if (dwellMs >= 380L) {
                val maxIdx = (latestPageCount - 1).coerceAtLeast(0)
                val target = (pagerState.currentPage + dwellDir).coerceIn(0, maxIdx)
                if (target != pagerState.currentPage) {
                    bumpedEdgeDir = 0
                    withContext(NonCancellable) {
                        pagerState.animateScrollToPage(target)
                    }
                    dwellMs = 0L
                    delay(260L)
                } else {
                    if (bumpedEdgeDir != dwellDir) {
                        bumpedEdgeDir = dwellDir
                        val feedback = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.R) {
                            HapticFeedbackConstants.REJECT
                        } else {
                            HapticFeedbackConstants.LONG_PRESS
                        }
                        view.performHapticFeedback(feedback)
                    }
                    dwellMs = 0L
                    delay(120L)
                }
            }
        }
    }
}

@Composable
private fun DragEdgeIndicators(
    isDragging: Boolean,
    currentPage: Int,
    maxPage: Int,
) {
    if (!isDragging) return
    Box(modifier = Modifier.fillMaxSize()) {
        if (currentPage > 0) {
            Surface(
                shape = RoundedCornerShape(topEnd = 16.dp, bottomEnd = 16.dp),
                color = MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.72f),
                modifier = Modifier
                    .align(Alignment.CenterStart)
                    .padding(vertical = 24.dp),
            ) {
                Text(
                    text = "‹",
                    color = MaterialTheme.colorScheme.onPrimaryContainer,
                    fontSize = 20.sp,
                    fontWeight = FontWeight.Bold,
                    modifier = Modifier.padding(horizontal = 8.dp, vertical = 14.dp),
                )
            }
        }
        if (currentPage < maxPage) {
            Surface(
                shape = RoundedCornerShape(topStart = 16.dp, bottomStart = 16.dp),
                color = MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.72f),
                modifier = Modifier
                    .align(Alignment.CenterEnd)
                    .padding(vertical = 24.dp),
            ) {
                Text(
                    text = if (currentPage == maxPage - 1) "+" else "›",
                    color = MaterialTheme.colorScheme.onPrimaryContainer,
                    fontSize = 20.sp,
                    fontWeight = FontWeight.Bold,
                    modifier = Modifier.padding(horizontal = 8.dp, vertical = 14.dp),
                )
            }
        }
    }
}

@Composable
fun ExpressivePageDot(
    selected: Boolean,
    modifier: Modifier = Modifier,
    activeColor: Color = Color.White,
    inactiveColor: Color = Color.White.copy(alpha = 0.38f),
    activeWidthDp: Dp = 18.dp,
    inactiveWidthDp: Dp = 6.dp,
    dotHeightDp: Dp = 6.dp,
) {
    val widthDp by animateDpAsState(
        targetValue = if (selected) activeWidthDp else inactiveWidthDp,
        animationSpec = M3ExpressiveMotion.fastSpatial(),
        label = "M3EPageDotWidth",
    )
    val color by animateColorAsState(
        targetValue = if (selected) activeColor else inactiveColor,
        animationSpec = M3ExpressiveMotion.fastEffects(),
        label = "M3EPageDotColor",
    )

    val isAurora = LocalThemeSpec.current.aurora
    Box(
        modifier = modifier
            .padding(horizontal = 3.dp)
            .height(dotHeightDp)
            .width(widthDp)
            .clip(CircleShape)
            .then(
                if (isAurora && selected) {
                    Modifier.background(com.rafyvitto.MotoFoldcher.ui.theme.AuroraPalette.accentTrackBrush())
                } else {
                    Modifier.background(color)
                },
            ),
    )
}

@Composable
private fun PageDotsRow(
    pageCount: Int,
    activeIndex: Int,
    hasTrailingNewPage: Boolean = false,
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(vertical = 4.dp),
        horizontalArrangement = Arrangement.Center,
        verticalAlignment = Alignment.CenterVertically,
    ) {
        repeat(pageCount) { index ->
            val selected = index == activeIndex
            val isNewDot = hasTrailingNewPage && index == pageCount - 1
            if (isNewDot) {
                Icon(
                    imageVector = Icons.Default.Add,
                    contentDescription = "New page",
                    tint = if (selected) MaterialTheme.colorScheme.primary else Color.White.copy(alpha = 0.7f),
                    modifier = Modifier.padding(horizontal = 2.dp).size(11.dp),
                )
            } else {
                ExpressivePageDot(
                    selected = selected,
                    activeColor = Color.White,
                    inactiveColor = Color.White.copy(alpha = 0.45f),
                )
            }
        }
    }
}

/**
 * Subtle Lawnchair 16-dev horizontal rounded-rectangle row guides shown inside the zoomed-out
 * workspace card while dragging a widget so users see clear snap lanes.
 */
@Composable
private fun DragRowSlotGuides(
    rows: Int,
    modifier: Modifier = Modifier,
) {
    val safeRows = rows.coerceIn(3, 6)
    Column(
        modifier = modifier
            .fillMaxSize()
            .padding(horizontal = 12.dp, vertical = 12.dp),
        verticalArrangement = Arrangement.spacedBy(10.dp),
    ) {
        repeat(safeRows) {
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .weight(1f)
                    .clip(RoundedCornerShape(18.dp))
                    .background(Color.White.copy(alpha = 0.05f))
                    .border(
                        width = 1.dp,
                        color = Color.White.copy(alpha = 0.16f),
                        shape = RoundedCornerShape(18.dp),
                    ),
            )
        }
    }
}

/**
 * Lawnchair 16-dev / Launcher3 dual top action pills shown while dragging on Home:
 * - Left pill: "× Remove" (for Home/Dock apps, folders, and widgets)
 * - Right pill: "⚙ Widget settings" (shown automatically when dragging a configurable widget)
 */
@Composable
fun DeleteDropTargetBar(
    dragState: HomeDragState,
    modifier: Modifier = Modifier,
) {
    val showRemove = (dragState.draggingPkg != null && !dragState.draggingFromDrawer) ||
        dragState.draggingFolderId != null ||
        dragState.draggingWidgetId != null
    val showWidgetSettings = dragState.draggingWidgetId != null && dragState.draggingWidgetConfigurable
    val hoveredRemove = dragState.hoveredOverRemove
    val hoveredSettings = dragState.hoveredOverWidgetSettings

    AnimatedVisibility(
        visible = showRemove,
        enter = fadeIn(tween(150)) + slideInVertically(spring(dampingRatio = 0.82f, stiffness = 460f)) { -it },
        exit = fadeOut(tween(120)) + slideOutVertically(tween(140)) { -it },
        modifier = modifier,
    ) {
        Row(
            horizontalArrangement = Arrangement.spacedBy(10.dp),
            verticalAlignment = Alignment.CenterVertically,
            modifier = Modifier.padding(horizontal = 14.dp),
        ) {
            Surface(
                shape = CircleShape,
                color = if (hoveredRemove) {
                    MaterialTheme.colorScheme.errorContainer
                } else {
                    Color.Black.copy(alpha = 0.62f)
                },
                border = BorderStroke(
                    width = if (hoveredRemove) 2.dp else 1.2.dp,
                    color = if (hoveredRemove) {
                        MaterialTheme.colorScheme.error
                    } else {
                        Color.White.copy(alpha = 0.72f)
                    },
                ),
                tonalElevation = 6.dp,
                shadowElevation = if (hoveredRemove) 10.dp else 4.dp,
                modifier = Modifier
                    .onGloballyPositioned { coords ->
                        dragState.removeTargetBounds = coords.boundsInRoot()
                    },
            ) {
                Row(
                    modifier = Modifier.padding(horizontal = 18.dp, vertical = 10.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                ) {
                    Icon(
                        imageVector = Icons.Default.Close,
                        contentDescription = stringResource(R.string.action_remove),
                        tint = if (hoveredRemove) MaterialTheme.colorScheme.onErrorContainer else Color.White,
                        modifier = Modifier.size(18.dp),
                    )
                    Text(
                        text = stringResource(if (hoveredRemove) R.string.drop_release_to_remove else R.string.action_remove),
                        style = MaterialTheme.typography.labelLarge,
                        fontWeight = FontWeight.SemiBold,
                        color = if (hoveredRemove) MaterialTheme.colorScheme.onErrorContainer else Color.White,
                    )
                }
            }

            if (showWidgetSettings) {
                Surface(
                    shape = CircleShape,
                    color = if (hoveredSettings) {
                        MaterialTheme.colorScheme.primaryContainer
                    } else {
                        Color.Black.copy(alpha = 0.62f)
                    },
                    border = BorderStroke(
                        width = if (hoveredSettings) 2.dp else 1.2.dp,
                        color = if (hoveredSettings) {
                            MaterialTheme.colorScheme.primary
                        } else {
                            Color.White.copy(alpha = 0.72f)
                        },
                    ),
                    tonalElevation = 6.dp,
                    shadowElevation = if (hoveredSettings) 10.dp else 4.dp,
                    modifier = Modifier
                        .onGloballyPositioned { coords ->
                            dragState.widgetSettingsTargetBounds = coords.boundsInRoot()
                        },
                ) {
                    Row(
                        modifier = Modifier.padding(horizontal = 18.dp, vertical = 10.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                    ) {
                        Icon(
                            imageVector = Icons.Outlined.Settings,
                            contentDescription = stringResource(R.string.drop_widget_settings),
                            tint = if (hoveredSettings) MaterialTheme.colorScheme.onPrimaryContainer else Color.White,
                            modifier = Modifier.size(18.dp),
                        )
                        Text(
                            text = stringResource(R.string.drop_widget_settings),
                            style = MaterialTheme.typography.labelLarge,
                            fontWeight = FontWeight.SemiBold,
                            color = if (hoveredSettings) MaterialTheme.colorScheme.onPrimaryContainer else Color.White,
                        )
                    }
                }
            }
        }
    }
}

/**
 * Lawnchair 16-dev / Launcher3 fixed-slot Hotseat Dock:
 * - Preserves exact slot indices (`0 until visibleSlots`, `""` = empty slot)
 * - Highlights individual slots (including empty slots) during drag-and-drop
 * - Supports drag-in from Home/App Drawer, drag-out to Home or Remove bar, and in-dock swaps
 */
@Composable
fun LawnchairDock(
    dockSlots: List<String>,
    appByPkg: Map<String, AppInfo>,
    screenState: FoldScreenState,
    settings: LauncherSettings,
    transition: FoldTransitionState,
    dragState: HomeDragState,
    activeHomePage: Int,
    onAppClick: (String) -> Unit,
    onDropAppMove: (draggedPkg: String, targetPkg: String?, targetPage: Int, fromDock: Boolean, toDock: Boolean, inUnfolded: Boolean) -> Unit,
    onToggleDockPin: (String) -> Unit,
    onEditAppIcon: (AppInfo) -> Unit = {},
) {
    val isDraggingApp = dragState.draggingPkg != null
    if (!settings.showDock && !isDraggingApp) return
    if (screenState.isLargeScreen && settings.dockMode == FoldDockMode.SIDE) return

    val spec = LocalThemeSpec.current
    val accent = rememberAccentColors()
    val haptics = LocalHapticFeedback.current
    val coverSlots = settings.coverDockSlots.coerceIn(3, 7)
    val unfoldedSlots = (coverSlots + 3).coerceAtMost(8)

    val orderedSlots = remember(
        dockSlots,
        screenState.isLargeScreen,
        settings.dockMode,
        screenState.isMovingHalfLeftNow,
        coverSlots,
    ) {
        val normalized = HotseatLogic.normalizeSlots(dockSlots, maxSlots = 8)
        if (!screenState.isLargeScreen || settings.dockMode == FoldDockMode.SAME) {
            List(coverSlots) { rank -> rank to normalized[rank] }
        } else {
            FoldDockLayout(
                coverIcons = coverSlots,
                dockIcons = unfoldedSlots,
                isMovingHalfLeft = screenState.isMovingHalfLeftNow,
                isSide = false,
            ).arrangeHorizontalSlots(normalized)
        }
    }

    LaunchedEffect(orderedSlots.size, screenState.isLargeScreen, settings.dockMode) {
        val activeRanks = orderedSlots.map { it.first }.toSet()
        dragState.dockSlotBounds.keys.retainAll(activeRanks)
    }

    var menuApp by remember { mutableStateOf<AppInfo?>(null) }

    val dockModifier = if (screenState.isLargeScreen && settings.dockMode == FoldDockMode.MERGE) {
        Modifier.foldFixedHalfTransform(transition, isLeftPane = !transition.isMovingHalfLeft)
    } else {
        Modifier
    }

    val isCompactCover = !screenState.isLargeScreen
    val isDarkDockSurface = MaterialTheme.colorScheme.surface.luminance() < 0.5f
    val dockShape = RoundedCornerShape(
        spec.uniformCorner ?: if (isCompactCover || spec.frosted) 28.dp else spec.dockRadius,
    )
    val isDockDropHovered = isDraggingApp && dragState.hoveredOverDock

    val hasCustomDockStyle = settings.dockSurfaceStyle != SurfaceStyleOption.MATCH_THEME ||
        settings.dockBackgroundColor != SurfaceTintOption.THEME_SURFACE
    val showDockPanel = settings.dockSurfaceStyle != SurfaceStyleOption.TRANSPARENT &&
        (settings.showDockBackground || hasCustomDockStyle || spec.isTranslucent)

    val defaultDockBase = when {
        spec.frosted -> if (isDarkDockSurface) Color(0xFF282E3A) else Color(0xFFF2F5FB)
        spec.accentChrome -> accent.panel
        else -> MaterialTheme.colorScheme.surfaceContainer
    }
    val dockBaseColor = resolveCustomSurfaceColor(settings.dockBackgroundColor, fallback = defaultDockBase)
    val dockResolvedColor = when (settings.dockSurfaceStyle) {
        SurfaceStyleOption.MATCH_THEME -> dockBaseColor.copy(alpha = settings.dockBackgroundAlpha.coerceIn(0.25f, 1f))
        SurfaceStyleOption.SOLID -> dockBaseColor.copy(alpha = settings.dockBackgroundAlpha.coerceIn(0.82f, 1f))
        SurfaceStyleOption.LIQUID_GLASS -> dockBaseColor.copy(alpha = (settings.dockBackgroundAlpha * 0.55f).coerceIn(0.20f, 0.68f))
        SurfaceStyleOption.FROSTED_GLASS -> dockBaseColor.copy(alpha = settings.dockBackgroundAlpha.coerceIn(0.32f, 0.86f))
        SurfaceStyleOption.TRANSPARENT -> Color.Transparent
    }
    val dockContentColor = if (settings.dockBackgroundColor != SurfaceTintOption.THEME_SURFACE) {
        contentColorForSurface(dockBaseColor)
    } else {
        if (spec.accentChrome) accent.onPanel else MaterialTheme.colorScheme.onSurface
    }

    // Dock settings -> Padding: extra space above/below the icons and to the screen edges.
    val dockExtraVertical = settings.dockVerticalPaddingDp.coerceIn(0f, 16f).dp
    val dockSidePadding = settings.dockSidePaddingDp.coerceIn(0f, 48f).dp

    val content: @Composable () -> Unit = {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .then(
                    if (isCompactCover) {
                        Modifier
                            .height(56.dp + dockExtraVertical * 2)
                            .padding(vertical = 2.dp + dockExtraVertical, horizontal = 10.dp)
                    } else {
                        Modifier
                            .height(60.dp + dockExtraVertical * 2)
                            .padding(vertical = 3.dp + dockExtraVertical, horizontal = 14.dp)
                    },
                ),
            horizontalArrangement = Arrangement.SpaceEvenly,
            verticalAlignment = Alignment.CenterVertically,
        ) {
            val totalSlots = orderedSlots.size.coerceAtLeast(1)
            // Dock settings -> Icon size scales the dock's normal size; the per-slot width cap still wins so
            // icons never overlap.
            val dockScale = settings.dockIconScale.coerceIn(0.8f, 1.3f)
            val dockIconSizeDp = if (isCompactCover) {
                (settings.iconSizeDp.coerceAtMost(40f) * dockScale)
                    .coerceAtMost(((screenState.screenWidthDp - 76f - dockSidePadding.value * 2f) / totalSlots) - 6f)
                    .coerceAtLeast(28f)
            } else {
                val maxDockWidth = minOf(screenState.screenWidthDp.toFloat(), 500f)
                (settings.iconSizeDp.coerceAtMost(43f) * dockScale)
                    .coerceAtMost(((maxDockWidth - 60f - dockSidePadding.value * 2f) / totalSlots) - 6f)
                    .coerceAtLeast(28f)
            }
            val canDragDock = settings.allowMovableItems && !settings.lockDesktop

            orderedSlots.forEachIndexed { visualIdx, (rank, pkg) ->
                val app = if (pkg.isNotEmpty()) appByPkg[pkg] else null
                val normX = (visualIdx + 0.5f) / totalSlots
                val isDragged = app != null && dragState.draggingPkg == app.packageName
                val isHoveredSlot = isDockDropHovered && dragState.hoveredDockRank == rank

                Box(
                    modifier = Modifier
                        .weight(1f)
                        .heightIn(min = if (isCompactCover) 48.dp else 50.dp)
                        .reportBoundsTo(dragState.dockSlotBounds, rank)
                        .then(
                            if (app != null) {
                                Modifier.reportBoundsTo(dragState.dockItemBounds, app.packageName)
                            } else {
                                Modifier
                            },
                        )
                        .then(
                            if (app != null) {
                                Modifier.draggableTilePointer(
                                    packageName = app.packageName,
                                    fromDock = true,
                                    inUnfolded = screenState.isLargeScreen,
                                    canDrag = canDragDock,
                                    dragHapticsEnabled = settings.dragHapticsEnabled,
                                    haptics = haptics,
                                    boundsLookup = { dragState.dockSlotBounds[rank] },
                                    dragState = dragState,
                                    onTap = { onAppClick(app.packageName) },
                                    onShowMenu = { menuApp = app },
                                    onDrop = { target, toDock ->
                                        onDropAppMove(app.packageName, target, activeHomePage, true, toDock, screenState.isLargeScreen)
                                    },
                                )
                            } else {
                                Modifier
                            },
                        ),
                    contentAlignment = Alignment.Center,
                ) {
                    if (app != null) {
                        FastAppIconTile(
                            app = app,
                            iconSizeDp = dockIconSizeDp,
                            iconShape = settings.iconShape,
                            showLabel = false,
                            onWallpaper = true,
                            onClick = {},
                            onLongClick = null,
                            interactive = false,
                            iconPackMode = settings.iconPackMode,
                            customIconPackPackage = settings.customIconPackPackage,
                            customLabel = settings.customAppLabels[app.packageName],
                            customIconSpec = settings.customAppIcons[app.packageName].orEmpty(),
                            compactPadding = true,
                            modifier = Modifier
                                .then(
                                    if (screenState.isLargeScreen) {
                                        Modifier.foldWaveItemEffect(transition, normX)
                                    } else {
                                        Modifier
                                    },
                                )
                                .graphicsLayer { alpha = if (isDragged) 0.22f else 1f }
                                .then(
                                    if (isHoveredSlot && !isDragged) {
                                        Modifier.border(2.dp, MaterialTheme.colorScheme.primary, CircleShape)
                                    } else {
                                        Modifier
                                    },
                                ),
                        )
                        if (menuApp?.packageName == app.packageName) {
                            AppContextDropdown(
                                app = app,
                                expanded = true,
                                settings = settings,
                                isUnfoldedContext = screenState.isLargeScreen,
                                onDismiss = { menuApp = null },
                                onEditIcon = { onEditAppIcon(app) },
                                onToggleDockPin = { onToggleDockPin(app.packageName) },
                                onToggleHomePin = null,
                                onHideApp = null,
                                alignment = Alignment.BottomCenter,
                            )
                        }
                    } else if (isDraggingApp) {
                        Box(
                            modifier = Modifier
                                .size((settings.iconSizeDp * 0.88f).dp)
                                .clip(RoundedCornerShape(16.dp))
                                .background(
                                    if (isHoveredSlot) {
                                        MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.85f)
                                    } else {
                                        Color.White.copy(alpha = 0.14f)
                                    },
                                )
                                .border(
                                    width = if (isHoveredSlot) 2.dp else 1.dp,
                                    color = if (isHoveredSlot) {
                                        MaterialTheme.colorScheme.primary
                                    } else {
                                        Color.White.copy(alpha = 0.42f)
                                    },
                                    shape = RoundedCornerShape(16.dp),
                                ),
                            contentAlignment = Alignment.Center,
                        ) {
                            Icon(
                                imageVector = Icons.Default.Add,
                                contentDescription = "Empty dock slot",
                                tint = if (isHoveredSlot) {
                                    MaterialTheme.colorScheme.onPrimaryContainer
                                } else {
                                    Color.White.copy(alpha = 0.75f)
                                },
                                modifier = Modifier.size(18.dp),
                            )
                        }
                    } else {
                        Spacer(modifier = Modifier.size(settings.iconSizeDp.dp))
                    }
                }
            }
        }
    }

    Box(
        modifier = Modifier.fillMaxWidth(),
        contentAlignment = Alignment.Center,
    ) {
        Box(
            modifier = dockModifier
                .padding(horizontal = dockSidePadding)
                .then(
                    if (isCompactCover) {
                        Modifier.fillMaxWidth().padding(horizontal = 10.dp)
                    } else {
                        Modifier.widthIn(max = 500.dp).fillMaxWidth()
                    },
                )
                .onGloballyPositioned { coords ->
                dragState.dockContainerBounds = coords.boundsInRoot()
            }
            .then(
                if (isDraggingApp) {
                    Modifier
                        .clip(dockShape)
                        .background(
                            if (isDockDropHovered) {
                                MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.48f)
                            } else {
                                MaterialTheme.colorScheme.surfaceContainerHigh.copy(alpha = 0.26f)
                            },
                        )
                        .border(
                            width = if (isDockDropHovered) 2.dp else 1.dp,
                            color = if (isDockDropHovered) {
                                MaterialTheme.colorScheme.primary
                            } else {
                                MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.65f)
                            },
                            shape = dockShape,
                        )
                } else {
                    Modifier
                },
            ),
    ) {
        if (showDockPanel && !isDraggingApp) {
            when (settings.dockSurfaceStyle) {
                SurfaceStyleOption.LIQUID_GLASS -> {
                    ThemedPanel(
                        shape = dockShape,
                        settings = settings,
                        expressiveColor = dockBaseColor,
                        contentColor = dockContentColor,
                        alphaOverride = if (settings.dockBackgroundColor != SurfaceTintOption.THEME_SURFACE) {
                            (settings.dockBackgroundAlpha * 0.65f).coerceIn(0.22f, 0.72f)
                        } else {
                            (settings.glassOpacity + 0.04f).coerceIn(0.20f, 0.58f)
                        },
                        styleOverride = LauncherStyle.LIQUID_GLASS,
                        modifier = Modifier.fillMaxWidth(),
                    ) {
                        content()
                    }
                }
                SurfaceStyleOption.FROSTED_GLASS -> {
                    ThemedPanel(
                        shape = dockShape,
                        settings = settings,
                        expressiveColor = dockBaseColor,
                        contentColor = dockContentColor,
                        alphaOverride = if (settings.dockBackgroundColor != SurfaceTintOption.THEME_SURFACE) {
                            settings.dockBackgroundAlpha.coerceIn(0.30f, 0.84f)
                        } else {
                            (settings.glassOpacity + 0.12f).coerceIn(0.30f, 0.64f)
                        },
                        styleOverride = LauncherStyle.FROSTED_GLASS,
                        modifier = Modifier.fillMaxWidth(),
                    ) {
                        content()
                    }
                }
                SurfaceStyleOption.SOLID -> {
                    Surface(
                        shape = dockShape,
                        color = dockResolvedColor,
                        contentColor = dockContentColor,
                        tonalElevation = 4.dp,
                        modifier = Modifier.fillMaxWidth(),
                    ) {
                        content()
                    }
                }
                SurfaceStyleOption.MATCH_THEME -> {
                    ThemedPanel(
                        shape = dockShape,
                        settings = settings,
                        expressiveColor = dockBaseColor,
                        contentColor = dockContentColor,
                        alphaOverride = when {
                            settings.dockBackgroundColor != SurfaceTintOption.THEME_SURFACE -> settings.dockBackgroundAlpha
                            spec.frosted -> (settings.glassOpacity + 0.08f).coerceIn(0.30f, 0.58f)
                            spec.glass -> (settings.glassOpacity + 0.04f).coerceIn(0.20f, 0.54f)
                            spec.lite -> 0.98f
                            settings.dockBackgroundAlpha < 0.99f -> settings.dockBackgroundAlpha
                            else -> null
                        },
                        modifier = Modifier.fillMaxWidth(),
                    ) {
                        content()
                    }
                }
                else -> content()
            }
        } else {
            content()
        }
        }
    }
}

@Composable
fun LawnchairSideDock(
    dockSlots: List<String>,
    appByPkg: Map<String, AppInfo>,
    screenState: FoldScreenState,
    settings: LauncherSettings,
    transition: FoldTransitionState,
    dragState: HomeDragState,
    activeHomePage: Int,
    onAppClick: (String) -> Unit,
    onDropAppMove: (draggedPkg: String, targetPkg: String?, targetPage: Int, fromDock: Boolean, toDock: Boolean, inUnfolded: Boolean) -> Unit,
    onToggleDockPin: (String) -> Unit,
    onEditAppIcon: (AppInfo) -> Unit = {},
    modifier: Modifier = Modifier,
) {
    val spec = LocalThemeSpec.current
    val accent = rememberAccentColors()
    val haptics = LocalHapticFeedback.current
    val coverSlots = settings.coverDockSlots.coerceIn(3, 7)
    val unfoldedSlots = (coverSlots + 3).coerceAtMost(8)

    val orderedSlots = remember(dockSlots, screenState.isMovingHalfLeftNow, coverSlots) {
        val normalized = HotseatLogic.normalizeSlots(dockSlots, maxSlots = 8)
        FoldDockLayout(
            coverIcons = coverSlots,
            dockIcons = unfoldedSlots,
            isMovingHalfLeft = screenState.isMovingHalfLeftNow,
            isSide = true,
        ).arrangeSideSlots(normalized)
    }

    LaunchedEffect(orderedSlots.size, screenState.isLargeScreen, settings.dockMode) {
        val activeRanks = orderedSlots.map { it.first }.toSet()
        dragState.dockSlotBounds.keys.retainAll(activeRanks)
    }

    var menuApp by remember { mutableStateOf<AppInfo?>(null) }
    val dockShape = RoundedCornerShape(spec.uniformCorner ?: spec.dockRadius)
    val isDraggingApp = dragState.draggingPkg != null
    val isDockDropHovered = isDraggingApp && dragState.hoveredOverDock

    val hasCustomDockStyle = settings.dockSurfaceStyle != SurfaceStyleOption.MATCH_THEME ||
        settings.dockBackgroundColor != SurfaceTintOption.THEME_SURFACE
    val showDockPanel = settings.dockSurfaceStyle != SurfaceStyleOption.TRANSPARENT &&
        (settings.showDockBackground || hasCustomDockStyle || spec.isTranslucent)
    val defaultDockBase = if (spec.accentChrome) accent.panel else MaterialTheme.colorScheme.surfaceContainer
    val dockBaseColor = resolveCustomSurfaceColor(settings.dockBackgroundColor, fallback = defaultDockBase)
    val dockAlpha = when (settings.dockSurfaceStyle) {
        SurfaceStyleOption.TRANSPARENT -> 0f
        SurfaceStyleOption.LIQUID_GLASS -> (settings.dockBackgroundAlpha * 0.58f).coerceIn(0.20f, 0.66f)
        SurfaceStyleOption.FROSTED_GLASS -> (settings.dockBackgroundAlpha * 0.65f).coerceIn(0.24f, 0.78f)
        SurfaceStyleOption.SOLID -> settings.dockBackgroundAlpha.coerceIn(0.82f, 1f)
        SurfaceStyleOption.MATCH_THEME -> when {
            !showDockPanel -> 0f
            spec.lite -> 0.98f
            spec.frosted -> (settings.glassOpacity + 0.08f).coerceIn(0.30f, 0.58f)
            spec.glass -> (settings.glassOpacity + 0.04f).coerceIn(0.20f, 0.54f)
            else -> settings.dockBackgroundAlpha
        }
    }
    val sideDockStyleOverride = when (settings.dockSurfaceStyle) {
        SurfaceStyleOption.LIQUID_GLASS -> LauncherStyle.LIQUID_GLASS
        SurfaceStyleOption.FROSTED_GLASS -> LauncherStyle.FROSTED_GLASS
        else -> null
    }

    Box(
        modifier = modifier
            .width((settings.iconSizeDp + 24f).dp)
            .onGloballyPositioned { coords ->
                dragState.dockContainerBounds = coords.boundsInRoot()
            }
            .then(
                if (isDraggingApp) {
                    Modifier
                        .clip(dockShape)
                        .border(
                            width = if (isDockDropHovered) 2.dp else 1.dp,
                            color = if (isDockDropHovered) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.outlineVariant,
                            shape = dockShape,
                        )
                } else {
                    Modifier
                },
            ),
    ) {
        ThemedPanel(
            shape = dockShape,
            settings = settings,
            expressiveColor = dockBaseColor,
            contentColor = contentColorForSurface(dockBaseColor),
            alphaOverride = if (showDockPanel) dockAlpha else 0f,
            styleOverride = sideDockStyleOverride,
            modifier = Modifier.fillMaxHeight(),
        ) {
            val canDragDock = settings.allowMovableItems && !settings.lockDesktop
            Column(
                modifier = Modifier
                    .fillMaxHeight()
                    .padding(vertical = 12.dp, horizontal = 4.dp),
                verticalArrangement = Arrangement.SpaceEvenly,
                horizontalAlignment = Alignment.CenterHorizontally,
            ) {
                orderedSlots.forEach { (rank, pkg) ->
                    val app = if (pkg.isNotEmpty()) appByPkg[pkg] else null
                    val isDragged = app != null && dragState.draggingPkg == app.packageName
                    val isHoveredSlot = isDockDropHovered && dragState.hoveredDockRank == rank

                    Box(
                        modifier = Modifier
                            .weight(1f)
                            .fillMaxWidth()
                            .reportBoundsTo(dragState.dockSlotBounds, rank)
                            .then(
                                if (app != null) {
                                    Modifier.reportBoundsTo(dragState.dockItemBounds, app.packageName)
                                } else {
                                    Modifier
                                },
                            )
                            .then(
                                if (app != null) {
                                    Modifier.draggableTilePointer(
                                        packageName = app.packageName,
                                        fromDock = true,
                                        inUnfolded = screenState.isLargeScreen,
                                        canDrag = canDragDock,
                                        dragHapticsEnabled = settings.dragHapticsEnabled,
                                        haptics = haptics,
                                        boundsLookup = { dragState.dockSlotBounds[rank] },
                                        dragState = dragState,
                                        onTap = { onAppClick(app.packageName) },
                                        onShowMenu = { menuApp = app },
                                        onDrop = { target, toDock ->
                                            onDropAppMove(app.packageName, target, activeHomePage, true, toDock, screenState.isLargeScreen)
                                        },
                                    )
                                } else {
                                    Modifier
                                },
                            ),
                        contentAlignment = Alignment.Center,
                    ) {
                        if (app != null) {
                            FastAppIconTile(
                                app = app,
                                iconSizeDp = settings.iconSizeDp * 0.88f,
                                iconShape = settings.iconShape,
                                showLabel = false,
                                onWallpaper = true,
                                onClick = {},
                                onLongClick = null,
                                interactive = false,
                                iconPackMode = settings.iconPackMode,
                                customIconPackPackage = settings.customIconPackPackage,
                                customLabel = settings.customAppLabels[app.packageName],
                                customIconSpec = settings.customAppIcons[app.packageName].orEmpty(),
                                modifier = Modifier
                                    .foldWaveItemEffect(
                                        transition,
                                        if (screenState.isMovingHalfLeftNow) 0.94f else 0.06f,
                                    )
                                    .graphicsLayer { alpha = if (isDragged) 0.22f else 1f }
                                    .then(
                                        if (isHoveredSlot && !isDragged) {
                                            Modifier.border(2.dp, MaterialTheme.colorScheme.primary, CircleShape)
                                        } else {
                                            Modifier
                                        },
                                    ),
                            )
                            if (menuApp?.packageName == app.packageName) {
                                AppContextDropdown(
                                    app = app,
                                    expanded = true,
                                    settings = settings,
                                    isUnfoldedContext = screenState.isLargeScreen,
                                    onDismiss = { menuApp = null },
                                    onEditIcon = { onEditAppIcon(app) },
                                    onToggleDockPin = { onToggleDockPin(app.packageName) },
                                    onToggleHomePin = null,
                                    onHideApp = null,
                                    alignment = Alignment.CenterEnd,
                                )
                            }
                        } else if (isDraggingApp) {
                            Box(
                                modifier = Modifier
                                    .size((settings.iconSizeDp * 0.78f).dp)
                                    .clip(RoundedCornerShape(14.dp))
                                    .background(
                                        if (isHoveredSlot) {
                                            MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.85f)
                                        } else {
                                            Color.White.copy(alpha = 0.14f)
                                        },
                                    )
                                    .border(
                                        width = if (isHoveredSlot) 2.dp else 1.dp,
                                        color = if (isHoveredSlot) MaterialTheme.colorScheme.primary else Color.White.copy(alpha = 0.42f),
                                        shape = RoundedCornerShape(14.dp),
                                    ),
                                contentAlignment = Alignment.Center,
                            ) {
                                Icon(
                                    imageVector = Icons.Default.Add,
                                    contentDescription = "Empty dock slot",
                                    tint = if (isHoveredSlot) MaterialTheme.colorScheme.onPrimaryContainer else Color.White.copy(alpha = 0.75f),
                                    modifier = Modifier.size(16.dp),
                                )
                            }
                        }
                    }
                }
            }
        }
    }
}

/**
 * Records this item's on-screen bounds in [map] under [key] (drag & drop hit testing) and deletes the
 * record when the item leaves the screen or its key changes, so removed / hidden / moved icons never
 * keep acting as drop targets. Only deletes its own record, in case another item already took the key.
 */
@Composable
private fun <K> Modifier.reportBoundsTo(map: MutableMap<K, Rect>, key: K): Modifier {
    val lastReported = remember(map, key) { arrayOfNulls<Rect>(1) }
    DisposableEffect(map, key) {
        onDispose {
            val mine = lastReported[0]
            if (mine != null && map[key] == mine) map.remove(key)
        }
    }
    return this.onGloballyPositioned { coords ->
        val rect = coords.boundsInRoot()
        lastReported[0] = rect
        map[key] = rect
    }
}

/** One on-screen cell of a Home grid page. */
private sealed interface HomeGridCell {
    data class Folder(val folder: HomeFolderEntry) : HomeGridCell
    data class App(val app: AppInfo) : HomeGridCell
    data object Gap : HomeGridCell
    /** Top-left cell of a large (2×2) folder; the folder itself is drawn over its 4 cells. */
    data class LargeFolder(val folder: HomeFolderEntry) : HomeGridCell
    /** One of the 3 other cells a large folder covers. */
    data class Covered(val folderId: String, val part: Int) : HomeGridCell
}

/**
 * Turns large folders into a 2×2 block (anchor + 3 covered cells). Apps stored in a covered cell
 * are shown in the next free cells, so nothing disappears. A large folder that can't span (last
 * column, or overlapping another large folder or a folder) is shown as a normal folder.
 */
private fun applyLargeFolders(cells: List<HomeGridCell>, columns: Int): List<HomeGridCell> {
    if (columns < 2 || cells.none { it is HomeGridCell.Folder && it.folder.large }) return cells
    val out = cells.toMutableList()
    val displaced = ArrayList<HomeGridCell>()
    val blocked = HashSet<Int>()
    for (i in cells.indices) {
        val folder = (out[i] as? HomeGridCell.Folder)?.folder ?: continue
        if (!folder.large || i % columns == columns - 1 || i in blocked) continue
        val covered = listOf(i + 1, i + columns, i + columns + 1)
        if (covered.any { it in blocked || (it < out.size && out[it] !is HomeGridCell.App && out[it] != HomeGridCell.Gap) }) continue
        while (out.size <= i + columns + 1) out.add(HomeGridCell.Gap)
        out[i] = HomeGridCell.LargeFolder(folder)
        covered.forEachIndexed { part, cell ->
            val occupant = out[cell]
            if (occupant is HomeGridCell.App) displaced.add(occupant)
            out[cell] = HomeGridCell.Covered(folder.id, part + 1)
        }
        blocked.add(i)
        blocked.addAll(covered)
    }
    displaced.forEach { cell ->
        val gap = out.indexOfFirst { it == HomeGridCell.Gap }
        if (gap >= 0) out[gap] = cell else out.add(cell)
    }
    while (out.isNotEmpty() && out.last() == HomeGridCell.Gap) out.removeAt(out.lastIndex)
    return out
}

/**
 * Merges a page's app cells and folders into the on-screen cell list. With a [layout], folders sit
 * in their stored cells (legacy token-less folders in the first [HomeFolderSlots.PageLayout.leadingCells]);
 * without one (expanded layout) folders simply come first, as before.
 */
private fun buildHomeGridCells(
    apps: List<AppInfo?>,
    folders: List<HomeFolderEntry>,
    layout: HomeFolderSlots.PageLayout?,
): List<HomeGridCell> {
    if (layout == null) {
        return folders.map { HomeGridCell.Folder(it) } + apps.map { it?.let { a -> HomeGridCell.App(a) } ?: HomeGridCell.Gap }
    }
    val cells = ArrayList<HomeGridCell>(layout.leadingCells + apps.size + folders.size)
    repeat(layout.leadingCells) { cells.add(HomeGridCell.Gap) }
    apps.forEach { cells.add(it?.let { a -> HomeGridCell.App(a) } ?: HomeGridCell.Gap) }
    val unplaced = ArrayList<HomeFolderEntry>()
    folders.forEach { folder ->
        val slot = layout.slots[folder.id]
        if (slot == null) {
            unplaced.add(folder)
            return@forEach
        }
        while (cells.size <= slot) cells.add(HomeGridCell.Gap)
        if (cells[slot] == HomeGridCell.Gap) cells[slot] = HomeGridCell.Folder(folder) else unplaced.add(folder)
    }
    // Never lose a folder (shouldn't happen: a stored folder cell maps to no app).
    unplaced.forEach { folder ->
        val gap = cells.indexOfFirst { it == HomeGridCell.Gap }
        if (gap >= 0) cells[gap] = HomeGridCell.Folder(folder) else cells.add(HomeGridCell.Folder(folder))
    }
    while (cells.isNotEmpty() && cells.last() == HomeGridCell.Gap) cells.removeAt(cells.lastIndex)
    return cells
}

/** Maps one stored Home cell to an app, or null for an empty / hidden / uninstalled cell. */
private fun mapHomeCell(pkg: String, hidden: Set<String>, appByPkg: Map<String, AppInfo>): AppInfo? =
    if (pkg.isEmpty() || pkg in hidden) null else appByPkg[pkg]

@Composable
fun HomeIconGridPane(
    apps: List<AppInfo?>,
    columns: Int,
    settings: LauncherSettings,
    iconSizeDp: Float,
    transition: FoldTransitionState,
    dragState: HomeDragState,
    showGridGuides: Boolean,
    paneXStart: Float,
    paneXWidth: Float,
    isUnfoldedContext: Boolean,
    onAppClick: (String) -> Unit,
    onShowMenu: (AppInfo) -> Unit,
    onDropAppMove: (draggedPkg: String, targetPkg: String?, fromDock: Boolean, toDock: Boolean, inUnfolded: Boolean) -> Unit,
    modifier: Modifier = Modifier,
    folders: List<HomeFolderEntry> = emptyList(),
    appByPkg: Map<String, AppInfo> = emptyMap(),
    onOpenFolder: (HomeFolderEntry) -> Unit = {},
    onEditFolder: (HomeFolderEntry) -> Unit = {},
    onMoveFolderPage: (folderId: String, delta: Int) -> Unit = { _, _ -> },
    onDeleteFolder: (folderId: String) -> Unit = {},
    onEditAppIcon: (AppInfo) -> Unit = {},
    onToggleDockPin: (String) -> Unit = {},
    onToggleHomePin: ((String, Boolean) -> Unit)? = null,
    onHideApp: ((String) -> Unit)? = null,
    onWallpaper: Boolean = true,
    bottomAlign: Boolean = false,
    pageIndex: Int = 0,
    paneIndex: Int = 0,
    isSplitPane: Boolean = false,
    isWidgetResizing: Boolean = false,
    reportDropSlot: Boolean = true,
    folderLayout: HomeFolderSlots.PageLayout? = null,
    targetRows: Int = (if (isUnfoldedContext) settings.unfoldedRows else settings.coverRows).coerceIn(4, 10),
) {
    val haptics = LocalHapticFeedback.current
    val canDrag = settings.allowMovableItems && !settings.lockDesktop
    val gridCells = remember(apps, folders, folderLayout, columns) {
        val cells = buildHomeGridCells(apps, folders, folderLayout)
        if (folderLayout != null) applyLargeFolders(cells, columns.coerceAtLeast(1)) else cells
    }
    val largeFolders = remember(gridCells) { gridCells.filterIsInstance<HomeGridCell.LargeFolder>().map { it.folder } }
    // Where each large folder's top-left cell sits inside this pane (the 2×2 tile is drawn over it).
    val largeAnchors = remember { mutableStateMapOf<String, Rect>() }
    val paneCoords = remember { arrayOfNulls<LayoutCoordinates>(1) }
    var folderMenuId by remember { mutableStateOf<String?>(null) }
    var appMenuPkg by remember { mutableStateOf<String?>(null) }
    var gridBounds by remember { mutableStateOf<Rect?>(null) }
    var gridLocalSize by remember { mutableStateOf(IntSize.Zero) }
    val gridDensity = LocalDensity.current
    // Rows this pane fits and the gap between them; shared with the drop silhouette so every
    // visible row (e.g. the one just above the search bar) is also a drop target.
    val safeTargetRows = targetRows.coerceIn(4, 10)
    val labelOverheadDp = if (settings.showLabels) 24f else 0f
    val rowFit = remember(gridLocalSize.height, iconSizeDp, settings.showLabels, safeTargetRows, gridDensity) {
        with(gridDensity) {
            val prefTilePx = (iconSizeDp + 8f + labelOverheadDp).dp.toPx()
            val prefGapPx = 14.dp.toPx()
            if (gridLocalSize.height <= 0) {
                HomeGridFit.RowFit(safeTargetRows, prefGapPx, prefTilePx)
            } else {
                HomeGridFit.fitForTargetRows(
                    usableHeightPx = gridLocalSize.height - 12.dp.toPx(),
                    preferredTileHeightPx = prefTilePx,
                    targetRows = safeTargetRows,
                    preferredSpacingPx = prefGapPx,
                    minSpacingPx = 2.dp.toPx(),
                )
            }
        }
    }
    val gridFit = remember(rowFit) { HomeGridFit.Fit(rowFit.rows, rowFit.spacingPx) }
    val effectiveIconSizeDp = with(gridDensity) {
        (rowFit.tileHeightPx.toDp().value - 8f - labelOverheadDp).coerceIn(24f, iconSizeDp)
    }
    val gridRowSpacing = with(gridDensity) { gridFit.spacingPx.toDp() }

    val isThisPaneDropTarget = pageIndex == dragState.resolveDropPage(
        isSplitPages = isSplitPane,
        paneIdx = dragState.hoveredPaneIndex,
    ) && (!isSplitPane || paneIndex == dragState.hoveredPaneIndex)
    val isDraggingFolderHere = dragState.draggingFolderId != null &&
        !dragState.hoveredOverRemove &&
        isThisPaneDropTarget
    val isDraggingIconHere = dragState.draggingPkg != null &&
        !dragState.hoveredOverDock &&
        !dragState.hoveredOverRemove &&
        isThisPaneDropTarget

    Box(
        modifier = modifier.onGloballyPositioned { coords ->
            paneCoords[0] = coords
            gridBounds = coords.boundsInRoot()
            if (coords.size.width > 0 && coords.size.height > 0) {
                gridLocalSize = coords.size
            }
        },
    ) {
        LazyVerticalGrid(
            columns = GridCells.Fixed(columns.coerceAtLeast(1)),
            userScrollEnabled = !dragState.isDraggingAnything && !isWidgetResizing,
            modifier = Modifier.fillMaxSize(),
            contentPadding = PaddingValues(top = 4.dp, bottom = 8.dp),
            verticalArrangement = if (bottomAlign) Arrangement.spacedBy(gridRowSpacing, Alignment.Bottom) else Arrangement.spacedBy(gridRowSpacing),
            horizontalArrangement = Arrangement.spacedBy(6.dp),
        ) {
            itemsIndexed(
                items = gridCells,
                key = { index, cell ->
                    when (cell) {
                        is HomeGridCell.Folder -> "folder:${cell.folder.id}"
                        is HomeGridCell.App -> cell.app.packageName
                        HomeGridCell.Gap -> "gap:$index"
                        is HomeGridCell.LargeFolder -> "folder:${cell.folder.id}"
                        is HomeGridCell.Covered -> "covered:${cell.folderId}:${cell.part}"
                    }
                },
                contentType = { _, cell ->
                    when (cell) {
                        is HomeGridCell.Folder -> "home_folder_tile"
                        is HomeGridCell.App -> "home_app_tile"
                        HomeGridCell.Gap, is HomeGridCell.LargeFolder, is HomeGridCell.Covered -> "home_gap_cell"
                    }
                },
            ) { index, gridCell ->
                when (gridCell) {
                is HomeGridCell.Folder -> {
                    val folder = gridCell.folder
                    val col = index % columns.coerceAtLeast(1)
                    val normX = paneXStart + ((col + 0.5f) / columns.coerceAtLeast(1)) * paneXWidth
                    val isDraggedFolder = dragState.draggingFolderId == folder.id
                    val isHoveredFolderTarget = dragState.hoveredTargetFolderId == folder.id && !dragState.hoveredOverRemove

                    Box(
                        modifier = Modifier
                            .animateItem(
                                placementSpec = spring(dampingRatio = 0.76f, stiffness = 460f),
                            )
                            .reportBoundsTo(dragState.folderItemBounds, folder.id)
                            .draggableFolderPointer(
                                folder = folder,
                                inUnfolded = isUnfoldedContext,
                                canDrag = canDrag,
                                dragHapticsEnabled = settings.dragHapticsEnabled,
                                haptics = haptics,
                                boundsLookup = { dragState.folderItemBounds[folder.id] },
                                dragState = dragState,
                                onTap = {
                                    runFolderAction(folder, folder.tapAction, appByPkg, onOpenFolder, onAppClick)
                                },
                                onShowMenu = { folderMenuId = folder.id },
                                onSwipe = if (folder.ownsSwipes && !showGridGuides) {
                                    { up ->
                                        val action = if (up) folder.effectiveSwipeUp else folder.swipeDownAction
                                        if (action != FolderGesture.NONE && settings.dragHapticsEnabled) {
                                            haptics.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                                        }
                                        runFolderAction(folder, action, appByPkg, onOpenFolder, onAppClick)
                                    }
                                } else {
                                    null
                                },
                            )
                            .then(
                                when {
                                    isHoveredFolderTarget -> Modifier
                                        .clip(RoundedCornerShape(16.dp))
                                        .background(MaterialTheme.colorScheme.primary.copy(alpha = 0.24f))
                                        .dashedSilhouetteBorder(
                                            color = MaterialTheme.colorScheme.primary.copy(alpha = 0.92f),
                                            cornerRadiusDp = 16.dp,
                                        )
                                    showGridGuides -> Modifier.border(
                                        1.dp,
                                        Color.White.copy(alpha = 0.16f),
                                        RoundedCornerShape(14.dp),
                                    )
                                    else -> Modifier
                                },
                            ),
                    ) {
                        HomeFolderTile(
                            folder = folder,
                            appByPkg = appByPkg,
                            iconSizeDp = effectiveIconSizeDp,
                            settings = settings,
                            onWallpaper = onWallpaper,
                            interactive = false,
                            onClick = {},
                            modifier = Modifier
                                .then(
                                    if (isUnfoldedContext) {
                                        Modifier.foldWaveItemEffect(transition, normX)
                                    } else {
                                        Modifier
                                    },
                                )
                                .graphicsLayer {
                                    alpha = if (isDraggedFolder) 0.22f else 1f
                                },
                        )
                        if (folderMenuId == folder.id) {
                            FolderContextDropdown(
                                folder = folder,
                                expanded = true,
                                settings = settings,
                                onDismiss = { folderMenuId = null },
                                onOpenFolder = { onOpenFolder(folder) },
                                onEditFolder = { onEditFolder(folder) },
                                onMovePage = { delta -> onMoveFolderPage(folder.id, delta) },
                                onDeleteFolder = { onDeleteFolder(folder.id) },
                            )
                        }
                    }
                }
                is HomeGridCell.LargeFolder, is HomeGridCell.Covered -> {
                    // Reserved cells of a large folder; the anchor reports where the 2×2 tile goes.
                    val anchorId = (gridCell as? HomeGridCell.LargeFolder)?.folder?.id
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .height((effectiveIconSizeDp + 8f + labelOverheadDp).dp)
                            .then(
                                if (anchorId != null) {
                                    Modifier.onPlaced { coords ->
                                        val pane = paneCoords[0]
                                        if (pane != null && pane.isAttached && coords.isAttached) {
                                            val rect = Rect(pane.localPositionOf(coords, Offset.Zero), coords.size.toSize())
                                            if (largeAnchors[anchorId] != rect) largeAnchors[anchorId] = rect
                                        }
                                    }
                                } else {
                                    Modifier
                                },
                            ),
                    )
                }
                HomeGridCell.Gap -> {
                    // Empty cell kept by free placement: same footprint as an icon tile so the
                    // following icons stay in their own columns/rows.
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .height((effectiveIconSizeDp + 8f + labelOverheadDp).dp)
                            .then(
                                if (showGridGuides) {
                                    Modifier.border(
                                        1.dp,
                                        Color.White.copy(alpha = 0.16f),
                                        RoundedCornerShape(14.dp),
                                    )
                                } else {
                                    Modifier
                                },
                            ),
                    )
                }
                is HomeGridCell.App -> {
                val app: AppInfo = gridCell.app
                val col = index % columns.coerceAtLeast(1)
                val normX = paneXStart + ((col + 0.5f) / columns.coerceAtLeast(1)) * paneXWidth
                val isDragged = dragState.draggingPkg == app.packageName
                val isHoveredTarget = dragState.hoveredTargetPkg == app.packageName && !dragState.hoveredOverDock
                // Held long enough: dropping now makes a folder, shown as a solid plate that swells slightly.
                val isMergeTarget = isHoveredTarget && dragState.folderMergeTargetPkg == app.packageName
                val mergeScale by animateFloatAsState(
                    targetValue = if (isMergeTarget) 1.08f else 1f,
                    animationSpec = spring(dampingRatio = 0.6f, stiffness = Spring.StiffnessMedium),
                    label = "FolderMergeScale",
                )

                Box(
                    modifier = Modifier
                        .animateItem(
                            placementSpec = spring(dampingRatio = 0.76f, stiffness = 460f),
                        )
                        .graphicsLayer {
                            scaleX = mergeScale
                            scaleY = mergeScale
                        }
                        .reportBoundsTo(dragState.homeItemBounds, app.packageName)
                        .draggableTilePointer(
                            packageName = app.packageName,
                            fromDock = false,
                            inUnfolded = isUnfoldedContext,
                            canDrag = canDrag,
                            dragHapticsEnabled = settings.dragHapticsEnabled,
                            haptics = haptics,
                            boundsLookup = { dragState.homeItemBounds[app.packageName] },
                            dragState = dragState,
                            onTap = { onAppClick(app.packageName) },
                            onShowMenu = {
                                appMenuPkg = app.packageName
                                onShowMenu(app)
                            },
                            onDrop = { target, toDock ->
                                onDropAppMove(app.packageName, target, false, toDock, isUnfoldedContext)
                            },
                        )
                        .then(
                            when {
                                isMergeTarget -> Modifier
                                    .clip(RoundedCornerShape(18.dp))
                                    .background(MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.72f))
                                    .border(2.dp, MaterialTheme.colorScheme.primary, RoundedCornerShape(18.dp))
                                isHoveredTarget -> Modifier
                                    .clip(RoundedCornerShape(16.dp))
                                    .background(MaterialTheme.colorScheme.primary.copy(alpha = 0.24f))
                                    .dashedSilhouetteBorder(
                                        color = MaterialTheme.colorScheme.primary.copy(alpha = 0.92f),
                                        cornerRadiusDp = 16.dp,
                                    )
                                showGridGuides -> Modifier.border(
                                    1.dp,
                                    Color.White.copy(alpha = 0.16f),
                                    RoundedCornerShape(14.dp),
                                )
                                else -> Modifier
                            },
                        ),
                ) {
                    FastAppIconTile(
                        app = app,
                        iconSizeDp = effectiveIconSizeDp,
                        iconShape = settings.iconShape,
                        showLabel = settings.showLabels,
                        onWallpaper = onWallpaper,
                        onClick = {},
                        onLongClick = null,
                        interactive = false,
                        iconPackMode = settings.iconPackMode,
                        customIconPackPackage = settings.customIconPackPackage,
                        customLabel = settings.customAppLabels[app.packageName],
                        customIconSpec = settings.customAppIcons[app.packageName].orEmpty(),
                        modifier = Modifier
                            .then(
                                if (isUnfoldedContext) {
                                    Modifier.foldWaveItemEffect(transition, normX)
                                } else {
                                    Modifier
                                },
                            )
                            .graphicsLayer {
                                alpha = if (isDragged) 0.22f else 1f
                            },
                    )
                    if (appMenuPkg == app.packageName) {
                        AppContextDropdown(
                            app = app,
                            expanded = true,
                            settings = settings,
                            isUnfoldedContext = isUnfoldedContext,
                            onDismiss = { appMenuPkg = null },
                            onEditIcon = { onEditAppIcon(app) },
                            onToggleDockPin = { onToggleDockPin(app.packageName) },
                            onToggleHomePin = onToggleHomePin?.let { cb ->
                                { cb(app.packageName, isUnfoldedContext && settings.homeLayout == FoldHomeLayout.INDEPENDENT) }
                            },
                            onHideApp = onHideApp?.let { cb -> { cb(app.packageName) } },
                        )
                    }
                }
                }
                }
            }
        }

        // Large (2×2) folders, drawn over their reserved cells.
        largeFolders.forEach { folder ->
            val anchor = largeAnchors[folder.id] ?: return@forEach
            key(folder.id) {
                LargeFolderOverlay(
                    folder = folder,
                    anchor = anchor,
                    appByPkg = appByPkg,
                    iconSizeDp = effectiveIconSizeDp,
                    settings = settings,
                    onWallpaper = onWallpaper,
                    dragState = dragState,
                    canDrag = canDrag,
                    showGridGuides = showGridGuides,
                    isUnfoldedContext = isUnfoldedContext,
                    showMenu = folderMenuId == folder.id,
                    onShowMenu = { folderMenuId = folder.id },
                    onDismissMenu = { folderMenuId = null },
                    onAppClick = onAppClick,
                    onOpenFolder = onOpenFolder,
                    onEditFolder = onEditFolder,
                    onMoveFolderPage = onMoveFolderPage,
                    onDeleteFolder = onDeleteFolder,
                )
            }
        }

        // Live finger-following silhouette lives in its own composable so per-frame pointer
        // updates only recompose the silhouette, not the whole icon grid.
        HomeDropSilhouette(
            dragState = dragState,
            gridBounds = gridBounds,
            gridLocalSize = gridLocalSize,
            isDraggingFolderHere = isDraggingFolderHere,
            isDraggingIconHere = isDraggingIconHere,
            columns = columns,
            settings = settings,
            iconSizeDp = effectiveIconSizeDp,
            cellCount = gridCells.size,
            bottomAlign = bottomAlign,
            pageIndex = pageIndex,
            reportDropSlot = reportDropSlot,
            gridFit = gridFit,
        )
    }
}

/**
 * Live Finger-Following, Grid-Snapped Silhouette Preview for Folders & Icons.
 * Uses normalized root->local coordinates (immune to workspace zoom-out scale) and
 * matches LazyVerticalGrid's exact Arrangement.Bottom / Top alignment and item spacing.
 * Also reports the hovered Home slot to [HomeDragState] for free placement drops.
 */
@Composable
private fun HomeDropSilhouette(
    dragState: HomeDragState,
    gridBounds: Rect?,
    gridLocalSize: IntSize,
    isDraggingFolderHere: Boolean,
    isDraggingIconHere: Boolean,
    columns: Int,
    settings: LauncherSettings,
    iconSizeDp: Float,
    cellCount: Int,
    bottomAlign: Boolean,
    pageIndex: Int,
    reportDropSlot: Boolean,
    gridFit: HomeGridFit.Fit,
) {
    val density = LocalDensity.current
    val haptics = LocalHapticFeedback.current
    run {
        val bounds = gridBounds
        val showMovingSilhouette = (isDraggingFolderHere || isDraggingIconHere) &&
            bounds != null && bounds.width > 16f && bounds.height > 16f &&
            gridLocalSize.width > 16 && gridLocalSize.height > 16 &&
            !(isDraggingFolderHere && dragState.hoveredTargetFolderId != null) &&
            !(isDraggingIconHere && dragState.hoveredTargetPkg != null)

        // Always report how many icons this page's grid fits (used by "Home screen only" mode to
        // fill pages without overflowing), using the same row maths as the drop silhouette below.
        if (gridLocalSize.width > 16 && gridLocalSize.height > 16) {
            val fitCols = columns.coerceAtLeast(1)
            val fitCapacity = gridFit.rows * fitCols
            SideEffect { dragState.reportPageCapacity(fitCols, pageIndex, fitCapacity) }
        }
        var reportSlot: Int? = null
        var reportCapacity: Int? = null
        if (showMovingSilhouette && bounds != null) {
            val safeCols = columns.coerceAtLeast(1)
            val localW = gridLocalSize.width.toFloat()
            val localH = gridLocalSize.height.toFloat()
            val spacingXPx = with(density) { 6.dp.toPx() }
            val spacingYPx = gridFit.spacingPx
            val topPadPx = with(density) { 4.dp.toPx() }
            val bottomPadPx = with(density) { 8.dp.toPx() }

            val cellWidthPx = ((localW - spacingXPx * (safeCols - 1)) / safeCols).coerceAtLeast(1f)
            val colStridePx = cellWidthPx + spacingXPx
            // Exact tile height matching HomeFolderTile / FastAppIconTile (4dp top + iconSize + optional label + 4dp bottom)
            val showTileLabel = settings.showLabels || isDraggingFolderHere
            // Row stride matches the grid (its rows are sized for the label setting); the folder
            // silhouette may still draw its own label inside that row.
            val tileHeightPx = with(density) {
                (iconSizeDp + 8f + (if (settings.showLabels) 24f else 0f)).dp.toPx()
            }.coerceAtLeast(1f)
            val rowStridePx = tileHeightPx + spacingYPx
            val maxRows = gridFit.rows

            // Convert root pointer -> normalized [0..1] inside scaled bounds -> unscaled local pixels
            val normX = ((dragState.pointerInRoot.x - bounds.left) / bounds.width.coerceAtLeast(1f)).coerceIn(0f, 0.999f)
            val normY = ((dragState.pointerInRoot.y - bounds.top) / bounds.height.coerceAtLeast(1f)).coerceIn(0f, 0.999f)
            val localX = normX * localW
            val localY = normY * localH

            val snapCol = (localX / colStridePx).toInt().coerceIn(0, safeCols - 1)
            val cellX = (snapCol * colStridePx).roundToInt()

            val maxTopY = (localH - bottomPadPx - tileHeightPx).coerceAtLeast(topPadPx)
            val snapRow: Int
            val cellY: Int
            if (bottomAlign) {
                val distFromBottom = ((localH - bottomPadPx) - localY).coerceAtLeast(0f)
                val rowFromBottom = (distFromBottom / rowStridePx).toInt().coerceIn(0, maxRows - 1)
                snapRow = rowFromBottom
                cellY = (maxTopY - rowFromBottom * rowStridePx).coerceIn(topPadPx, maxTopY).roundToInt()
            } else {
                val distFromFirstCenter = localY - topPadPx - tileHeightPx * 0.5f
                val rowFromTop = (distFromFirstCenter / rowStridePx).roundToInt().coerceIn(0, maxRows - 1)
                snapRow = rowFromTop
                cellY = (topPadPx + rowFromTop * rowStridePx).coerceIn(topPadPx, maxTopY).roundToInt()
            }

            if (isDraggingIconHere || isDraggingFolderHere) {
                // On-screen cell index (apps and folders share the grid). On bottom-aligned pages a
                // drop above the top row gives a negative row: the drop handler adds empty rows on
                // top so existing icons and folders stay where they are.
                val rowFromTop = if (bottomAlign) {
                    val totalRows = (cellCount + safeCols - 1) / safeCols
                    totalRows - 1 - snapRow
                } else {
                    snapRow
                }
                val capacity = (maxRows * safeCols).coerceAtLeast(1)
                reportCapacity = capacity
                reportSlot = (rowFromTop * safeCols + snapCol).coerceAtMost(capacity - 1)
            }

            val targetCellOffset = IntOffset(cellX, cellY)
            // Initialize directly at finger's snapped cell so silhouette never flies in from (0, 0)
            val cellOffsetAnim = remember(isDraggingFolderHere, isDraggingIconHere, pageIndex) {
                Animatable(targetCellOffset, IntOffset.VectorConverter)
            }
            LaunchedEffect(targetCellOffset) {
                cellOffsetAnim.animateTo(
                    targetValue = targetCellOffset,
                    animationSpec = spring(dampingRatio = 0.82f, stiffness = 620f),
                )
            }

            var lastCellKey by remember { mutableStateOf("") }
            val cellKey = "${snapCol}_${snapRow}_$pageIndex"
            LaunchedEffect(cellKey) {
                if (lastCellKey.isNotEmpty() && lastCellKey != cellKey && settings.dragHapticsEnabled) {
                    haptics.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                }
                lastCellKey = cellKey
            }

            Box(
                modifier = Modifier
                    .offset { cellOffsetAnim.value }
                    .width(with(density) { cellWidthPx.toDp() })
                    .zIndex(12f),
            ) {
                DropSlotSilhouetteTile(
                    iconSizeDp = iconSizeDp,
                    iconShape = settings.iconShape,
                    showLabel = showTileLabel,
                    label = if (isDraggingFolderHere) {
                        dragState.draggingFolderTitle.ifBlank { "Folder" }
                    } else {
                        "Drop here"
                    },
                    isFolder = isDraggingFolderHere,
                )
            }
        }

        if (reportDropSlot && (isDraggingIconHere || isDraggingFolderHere)) {
            val slot = reportSlot
            val capacity = reportCapacity
            val cols = columns.coerceAtLeast(1)
            SideEffect {
                dragState.hoveredHomeSlot = slot
                dragState.hoveredHomeSlotCapacity = capacity
                dragState.hoveredHomeSlotPage = pageIndex
                dragState.hoveredHomeSlotColumns = cols
            }
        }
    }
}

@Composable
private fun DropSlotSilhouetteTile(
    iconSizeDp: Float,
    iconShape: IconShapeOption,
    showLabel: Boolean,
    label: String,
    isFolder: Boolean,
) {
    val shape = remember(iconShape) { iconShape.toExpressiveShape() }
    val primary = MaterialTheme.colorScheme.primary
    val cornerDp = if (iconShape == IconShapeOption.CIRCLE) (iconSizeDp * 0.5f).dp else 16.dp

    Column(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 4.dp, vertical = 4.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
    ) {
        Box(
            modifier = Modifier
                .size(iconSizeDp.dp)
                .clip(shape)
                .background(primary.copy(alpha = 0.22f))
                .dashedSilhouetteBorder(
                    color = primary.copy(alpha = 0.95f),
                    cornerRadiusDp = cornerDp,
                    strokeWidthDp = 2.dp,
                    dashDp = 6.dp,
                    gapDp = 4.dp,
                ),
            contentAlignment = Alignment.Center,
        ) {
            if (isFolder) {
                // 2x2 mini-grid folder silhouette
                Column(
                    verticalArrangement = Arrangement.spacedBy(4.dp),
                    horizontalAlignment = Alignment.CenterHorizontally,
                ) {
                    repeat(2) {
                        Row(horizontalArrangement = Arrangement.spacedBy(4.dp)) {
                            repeat(2) {
                                Box(
                                    modifier = Modifier
                                        .size((iconSizeDp * 0.24f).dp)
                                        .clip(RoundedCornerShape(4.dp))
                                        .background(Color.White.copy(alpha = 0.55f)),
                                )
                            }
                        }
                    }
                }
            } else {
                Icon(
                    imageVector = Icons.Default.Add,
                    contentDescription = null,
                    tint = Color.White.copy(alpha = 0.85f),
                    modifier = Modifier.size((iconSizeDp * 0.42f).dp),
                )
            }
        }
        if (showLabel) {
            Spacer(modifier = Modifier.height(6.dp))
            Text(
                text = label,
                style = TextStyle(
                    color = Color.White.copy(alpha = 0.90f),
                    fontSize = 12.sp,
                    shadow = WallpaperTextShadow,
                ),
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
                textAlign = TextAlign.Center,
            )
        }
    }
}

/**
 * Floating overlay rendered above the workspace while dragging either an app icon or a widget.
 */
@Composable
fun DraggingItemOverlay(
    dragState: HomeDragState,
    appsByPkg: Map<String, AppInfo>,
    settings: LauncherSettings,
) {
    val pkg = dragState.draggingPkg
    if (pkg != null) {
        val app = appsByPkg[pkg] ?: return
        val density = LocalDensity.current
        val tileWidthDp = settings.iconSizeDp + 16f
        val halfPx = with(density) { (tileWidthDp.dp / 2).toPx() }

        Box(
            modifier = Modifier
                .width(tileWidthDp.dp)
                .offset {
                    IntOffset(
                        (dragState.pointerInRoot.x - halfPx).roundToInt(),
                        (dragState.pointerInRoot.y - halfPx).roundToInt(),
                    )
                }
                .graphicsLayer {
                    scaleX = 1.15f
                    scaleY = 1.15f
                    shadowElevation = 16f
                },
        ) {
            FastAppIconTile(
                app = app,
                iconSizeDp = settings.iconSizeDp,
                iconShape = settings.iconShape,
                showLabel = false,
                onWallpaper = true,
                onClick = {},
                onLongClick = null,
                interactive = false,
                iconPackMode = settings.iconPackMode,
                customIconPackPackage = settings.customIconPackPackage,
                customLabel = settings.customAppLabels[app.packageName],
                customIconSpec = settings.customAppIcons[app.packageName].orEmpty(),
            )
        }
        return
    }

    val folderId = dragState.draggingFolderId
    if (folderId != null) {
        val folder = settings.homeFolders.firstOrNull { it.id == folderId } ?: return
        val density = LocalDensity.current
        val tileWidthDp = settings.iconSizeDp + 16f
        val halfPx = with(density) { (tileWidthDp.dp / 2).toPx() }

        Box(
            modifier = Modifier
                .width(tileWidthDp.dp)
                .offset {
                    IntOffset(
                        (dragState.pointerInRoot.x - halfPx).roundToInt(),
                        (dragState.pointerInRoot.y - halfPx).roundToInt(),
                    )
                }
                .graphicsLayer {
                    scaleX = 1.15f
                    scaleY = 1.15f
                    shadowElevation = 16f
                },
        ) {
            HomeFolderTile(
                folder = folder,
                appByPkg = appsByPkg,
                iconSizeDp = settings.iconSizeDp,
                settings = settings,
                onWallpaper = true,
                interactive = false,
                onClick = {},
            )
        }
        return
    }

    val pickerWidget = dragState.draggingPickerWidget
    val draggedWidgetId = dragState.draggingWidgetId
    val widgetSnapshot = dragState.draggingWidgetSnapshot
    if (draggedWidgetId != null && widgetSnapshot != null &&
        dragState.draggingWidgetViewWidthPx > 1f && dragState.draggingWidgetViewHeightPx > 1f
    ) {
        val density = LocalDensity.current
        val wDp = with(density) { dragState.draggingWidgetViewWidthPx.toDp() }
        val hDp = with(density) { dragState.draggingWidgetViewHeightPx.toDp() }
        val grab = dragState.draggingWidgetViewGrabPx
        val cornerShape = RoundedCornerShape(settings.widgetCornerRadiusDp.coerceIn(0f, 32f).dp)
        Box(
            modifier = Modifier
                .offset {
                    IntOffset(
                        (dragState.pointerInRoot.x - grab.x).roundToInt(),
                        (dragState.pointerInRoot.y - grab.y).roundToInt(),
                    )
                }
                .size(width = wDp, height = hDp)
                .graphicsLayer {
                    scaleX = 0.94f
                    scaleY = 0.94f
                    transformOrigin = TransformOrigin(
                        pivotFractionX = (grab.x / dragState.draggingWidgetViewWidthPx).coerceIn(0f, 1f),
                        pivotFractionY = (grab.y / dragState.draggingWidgetViewHeightPx).coerceIn(0f, 1f),
                    )
                    shadowElevation = 18f
                    shape = cornerShape
                    clip = settings.widgetRoundCorners
                },
        ) {
            Image(
                bitmap = widgetSnapshot,
                contentDescription = dragState.draggingWidgetLabel,
                contentScale = androidx.compose.ui.layout.ContentScale.FillBounds,
                modifier = Modifier.fillMaxSize(),
            )
        }
        return
    }

    if (draggedWidgetId != null || pickerWidget != null) {
        val density = LocalDensity.current
        val halfW = with(density) { 108.dp.toPx() }
        val halfH = with(density) { 30.dp.toPx() }
        Surface(
            shape = RoundedCornerShape(20.dp),
            color = MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.94f),
            tonalElevation = 8.dp,
            border = BorderStroke(1.5.dp, MaterialTheme.colorScheme.primary),
            modifier = Modifier
                .offset {
                    IntOffset(
                        (dragState.pointerInRoot.x - halfW).roundToInt(),
                        (dragState.pointerInRoot.y - halfH).roundToInt(),
                    )
                }
                .width(216.dp),
        ) {
            Row(
                modifier = Modifier.padding(horizontal = 14.dp, vertical = 12.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(10.dp),
            ) {
                Icon(
                    imageVector = Icons.Default.Widgets,
                    contentDescription = null,
                    tint = MaterialTheme.colorScheme.onPrimaryContainer,
                )
                Column {
                    Text(
                        text = pickerWidget?.label ?: dragState.draggingWidgetLabel,
                        style = MaterialTheme.typography.titleSmall,
                        fontWeight = FontWeight.SemiBold,
                        color = MaterialTheme.colorScheme.onPrimaryContainer,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                    )
                    val spanHint = pickerWidget?.spanText?.let { "$it • " }.orEmpty()
                    Text(
                        text = "${spanHint}Drop anywhere on page",
                        style = MaterialTheme.typography.labelSmall,
                        color = MaterialTheme.colorScheme.onPrimaryContainer.copy(alpha = 0.85f),
                    )
                }
            }
        }
    }
}

/**
 * Runs a folder tile [action] ([FolderGesture]): open the folder, launch the app at that position, or nothing.
 * Shared by Home folders and app drawer folders.
 */
internal fun runFolderAction(
    folder: HomeFolderEntry,
    action: Int,
    appByPkg: Map<String, AppInfo>,
    onOpenFolder: (HomeFolderEntry) -> Unit,
    onLaunchApp: (String) -> Unit,
) {
    when {
        action == FolderGesture.OPEN -> onOpenFolder(folder)
        action >= 0 -> {
            // A launch action on a folder whose app at that position is gone falls back to opening it.
            val pkg = FolderGestures.packageFor(folder, action) { it in appByPkg }
            if (pkg != null) onLaunchApp(pkg) else onOpenFolder(folder)
        }
    }
}

private fun Modifier.draggableFolderPointer(
    folder: HomeFolderEntry,
    inUnfolded: Boolean,
    canDrag: Boolean,
    dragHapticsEnabled: Boolean,
    haptics: HapticFeedback,
    boundsLookup: () -> Rect?,
    dragState: HomeDragState,
    onTap: () -> Unit,
    onShowMenu: () -> Unit,
    /** Called with true for a swipe up, false for a swipe down. Null = the folder doesn't own swipes. */
    onSwipe: ((up: Boolean) -> Unit)? = null,
    /** Set for a sub-folder dragged inside its open parent folder. */
    fromFolderId: String? = null,
    /** When set, a tap reports where it landed (and the tile size) instead of calling [onTap]. */
    onTapAt: ((position: Offset, size: IntSize) -> Unit)? = null,
): Modifier = this.pointerInput(folder.id, inUnfolded, canDrag, onSwipe != null, fromFolderId, onTapAt != null) {
    val touchSlop = viewConfiguration.touchSlop
    val longPressMs = viewConfiguration.longPressTimeoutMillis
    val swipeThresholdPx = 28.dp.toPx()
    awaitEachGesture {
        val down = awaitFirstDown(requireUnconsumed = false)
        val startPos = down.position
        val startTime = SystemClock.uptimeMillis()
        var longPressed = false

        while (true) {
            val remaining = (longPressMs - (SystemClock.uptimeMillis() - startTime)).coerceAtLeast(1L)
            val event = withTimeoutOrNull(remaining) {
                awaitPointerEvent()
            }
            if (event == null) {
                longPressed = true
                break
            }
            val change = event.changes.firstOrNull { it.id == down.id } ?: break
            if (!change.pressed) {
                if ((change.position - startPos).getDistance() <= touchSlop) {
                    change.consume()
                    if (onTapAt != null) onTapAt(startPos, size) else onTap()
                }
                return@awaitEachGesture
            }
            val moved = change.position - startPos
            if (moved.getDistance() > touchSlop) {
                // A quick vertical swipe on a folder with swipe actions is handled here (Home's own swipe
                // gestures skip touches that start on such a folder); anything else belongs to the parent.
                if (onSwipe == null || abs(moved.y) < abs(moved.x) * 1.2f) return@awaitEachGesture
                change.consume()
                while (true) {
                    val next = awaitPointerEvent()
                    val c = next.changes.firstOrNull { it.id == down.id } ?: return@awaitEachGesture
                    c.consume()
                    if (!c.pressed) {
                        val dy = c.position.y - startPos.y
                        if (abs(dy) >= swipeThresholdPx) onSwipe(dy < 0f)
                        return@awaitEachGesture
                    }
                }
            }
        }

        if (!longPressed) return@awaitEachGesture

        dragState.lastItemLongPressMs = SystemClock.uptimeMillis()
        if (dragHapticsEnabled) {
            haptics.performHapticFeedback(HapticFeedbackType.LongPress)
        }
        if (!canDrag) {
            onShowMenu()
            return@awaitEachGesture
        }

        // Wait after long-press: lifting finger opens Folder Context Menu; moving starts drag-and-drop!
        while (true) {
            val event = awaitPointerEvent()
            val change = event.changes.firstOrNull { it.id == down.id } ?: break
            if (!change.pressed) {
                change.consume()
                dragState.lastItemLongPressMs = SystemClock.uptimeMillis()
                onShowMenu()
                return@awaitEachGesture
            }
            if ((change.position - startPos).getDistance() > touchSlop) {
                change.consume()
                dragState.lastItemLongPressMs = SystemClock.uptimeMillis()
                val startRoot = boundsLookup()?.let { it.topLeft + change.position } ?: change.position
                dragState.startFolderDrag(
                    folderId = folder.id,
                    title = folder.title,
                    unfolded = inUnfolded,
                    startPosInRoot = startRoot,
                    fromFolderId = fromFolderId,
                )
                return@awaitEachGesture
            }
        }
    }
}

/** Folder icon background for the current design system (glass, frosted, accent, lite or solid). */
@Composable
private fun Modifier.folderPlate(shape: Shape, settings: LauncherSettings): Modifier {
    val spec = LocalThemeSpec.current
    val accent = rememberAccentColors()
    val isDarkFolder = MaterialTheme.colorScheme.surface.luminance() < 0.5f
    // Liquid Glass folders bend what's live behind them (the wallpaper); the tint then stays light.
    val homeBackdropHazeState = LocalHomeBackdropHazeState.current
    val refractWallpaper = spec.glass && homeBackdropHazeState != null
    // Frosted folders frost the live (scrolling) wallpaper instead of the fixed snapshot.
    val frostLiveWallpaper = spec.frosted && homeBackdropHazeState != null
    val bgColor = when {
        spec.glass -> {
            val liquidPlate = if (isDarkFolder) {
                lerp(Color(0xFF141C2B), MaterialTheme.colorScheme.primary, 0.16f)
            } else {
                lerp(Color(0xFFFFFFFF), MaterialTheme.colorScheme.primary, 0.10f)
            }
            if (refractWallpaper) {
                liquidPlate.copy(alpha = (settings.glassOpacity * 0.34f).coerceIn(0.08f, 0.24f))
            } else {
                liquidPlate.copy(alpha = (settings.glassOpacity * 0.72f).coerceIn(0.20f, 0.50f))
            }
        }
        spec.frosted -> {
            val frostPlate = if (isDarkFolder) {
                lerp(Color(0xFF282E3A), MaterialTheme.colorScheme.primary, 0.08f)
            } else {
                lerp(Color(0xFFF2F5FB), MaterialTheme.colorScheme.primary, 0.06f)
            }
            frostPlate.copy(alpha = (settings.glassOpacity + 0.08f).coerceIn(0.32f, 0.62f))
        }
        spec.accentChrome -> accent.panel.copy(alpha = 0.92f)
        spec.lite -> MaterialTheme.colorScheme.surfaceContainerHigh
        else -> MaterialTheme.colorScheme.surfaceContainerHigh.copy(alpha = 0.88f)
    }
    val borderColor = if (spec.accentChrome) {
        accent.onPanel.copy(alpha = 0.20f)
    } else {
        MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.48f)
    }
    return this
        .clip(shape)
        .liquidGlassHazeBackdrop(
            hazeState = homeBackdropHazeState,
            shape = shape,
            enabled = refractWallpaper,
            blurStrength = settings.glassBlurStrength,
            refractionStrength = settings.liquidRefractionStrength,
            specularStrength = settings.glassHighlightStrength,
            tintAlpha = 0.10f,
            liveBackdrop = true,
        )
        .material3FrostedBackdrop(
            hazeState = homeBackdropHazeState,
            enabled = frostLiveWallpaper,
            blurStrength = settings.glassBlurStrength,
            tintColor = if (isDarkFolder) Color(0xFF282E3A) else Color(0xFFF2F5FB),
            tintAlpha = (settings.glassOpacity + 0.08f).coerceIn(0.24f, 0.46f),
            noiseFactor = 0.05f,
        )
        .frostedWallpaperBackdrop(
            shape = shape,
            enabled = spec.frosted && !frostLiveWallpaper,
            dark = isDarkFolder,
            frostOpacity = (settings.glassOpacity + 0.08f).coerceIn(0.32f, 0.62f),
        )
        .background(if (spec.frosted) Color.Transparent else bgColor)
        .liquidGlassLensRim(
            shape = shape,
            enabled = spec.glass,
            dark = isDarkFolder,
            specStrength = (settings.glassHighlightStrength * 1.05f).coerceIn(0f, 1.5f),
            dispersion = settings.liquidRefractionStrength,
            rimAlpha = 0.28f,
        )
        .frostedAcrylicBevel(
            shape = shape,
            enabled = spec.frosted,
            dark = isDarkFolder,
            sheenStrength = settings.glassHighlightStrength,
        )
        .then(if (!spec.isTranslucent) Modifier.border(width = 1.dp, color = borderColor, shape = shape) else Modifier)
}

/** One app icon inside a folder icon, honouring the icon pack (themed / monochrome / custom). */
@Composable
private fun FolderAppIcon(app: AppInfo, settings: LauncherSettings, shape: Shape, size: Dp) {
    val needMono = settings.iconPackMode == IconPackOption.MATERIAL_YOU ||
        settings.iconPackMode == IconPackOption.MONOCHROME_INK
    val resolved = rememberResolvedAppIcon(
        packageName = app.packageName,
        customPackPkg = if (settings.iconPackMode == IconPackOption.CUSTOM_PACK) settings.customIconPackPackage else "",
        activityName = app.activityName,
        needMonochrome = needMono,
        customIconSpec = settings.customAppIcons[app.packageName].orEmpty(),
    )
    val monoTint = if (settings.iconPackMode == IconPackOption.MATERIAL_YOU) {
        MaterialTheme.colorScheme.onPrimaryContainer
    } else {
        MaterialTheme.colorScheme.onSurface
    }
    Box(
        modifier = Modifier
            .size(size)
            .clip(shape),
        contentAlignment = Alignment.Center,
    ) {
        when (settings.iconPackMode) {
            IconPackOption.MATERIAL_YOU, IconPackOption.MONOCHROME_INK -> {
                if (resolved?.monochromeBitmap != null) {
                    Image(
                        bitmap = resolved.monochromeBitmap,
                        contentDescription = app.label,
                        colorFilter = ColorFilter.tint(monoTint),
                        filterQuality = FilterQuality.Low,
                        modifier = Modifier.fillMaxSize(0.82f),
                    )
                } else if (resolved?.fullBitmap != null) {
                    Image(
                        bitmap = resolved.fullBitmap,
                        contentDescription = app.label,
                        colorFilter = GrayscaleColorFilter,
                        filterQuality = FilterQuality.Low,
                        modifier = Modifier.fillMaxSize(),
                    )
                }
            }
            else -> {
                resolved?.fullBitmap?.let { bmp ->
                    Image(
                        bitmap = bmp,
                        contentDescription = app.label,
                        filterQuality = FilterQuality.Low,
                        modifier = Modifier.fillMaxSize(),
                    )
                }
            }
        }
    }
}

/**
 * A large folder over its 2×2 cells: tap an app to launch it, tap the "+N" spot or the name to open
 * the folder; swipes, long-press menu and drag work like a normal folder.
 */
@Composable
private fun LargeFolderOverlay(
    folder: HomeFolderEntry,
    anchor: Rect,
    appByPkg: Map<String, AppInfo>,
    iconSizeDp: Float,
    settings: LauncherSettings,
    onWallpaper: Boolean,
    dragState: HomeDragState,
    canDrag: Boolean,
    showGridGuides: Boolean,
    isUnfoldedContext: Boolean,
    showMenu: Boolean,
    onShowMenu: () -> Unit,
    onDismissMenu: () -> Unit,
    onAppClick: (String) -> Unit,
    onOpenFolder: (HomeFolderEntry) -> Unit,
    onEditFolder: (HomeFolderEntry) -> Unit,
    onMoveFolderPage: (folderId: String, delta: Int) -> Unit,
    onDeleteFolder: (folderId: String) -> Unit,
) {
    val density = LocalDensity.current
    val haptics = LocalHapticFeedback.current
    val labelHeight = 20.dp
    val widthPx = anchor.width * 2f + with(density) { 6.dp.toPx() }
    val heightPx = anchor.height * 2f + with(density) { 14.dp.toPx() }
    val labelPx = with(density) { labelHeight.toPx() }
    val isDragged = dragState.draggingFolderId == folder.id
    val isHoveredTarget = dragState.hoveredTargetFolderId == folder.id && !dragState.hoveredOverRemove
    val visibleApps = remember(folder.packages, appByPkg) { folder.packages.filter { it in appByPkg } }
    val latestApps by rememberUpdatedState(visibleApps)
    val latestFolder by rememberUpdatedState(folder)
    Box(
        modifier = Modifier
            .offset { IntOffset(anchor.left.roundToInt(), anchor.top.roundToInt()) }
            .size(with(density) { widthPx.toDp() }, with(density) { heightPx.toDp() })
            .reportBoundsTo(dragState.folderItemBounds, folder.id)
            .draggableFolderPointer(
                folder = folder,
                inUnfolded = isUnfoldedContext,
                canDrag = canDrag,
                dragHapticsEnabled = settings.dragHapticsEnabled,
                haptics = haptics,
                boundsLookup = { dragState.folderItemBounds[folder.id] },
                dragState = dragState,
                onTap = {},
                onTapAt = { pos, size ->
                    val apps = latestApps
                    val spot = largeFolderSpotAt(pos.x, pos.y, size.width.toFloat(), size.height - labelPx)
                    val opensFolder = spot < 0 || (spot == 3 && apps.size > 4) || spot >= apps.size
                    if (opensFolder) onOpenFolder(latestFolder) else onAppClick(apps[spot])
                },
                onShowMenu = onShowMenu,
                onSwipe = if (folder.ownsSwipes && !showGridGuides) {
                    { up ->
                        val f = latestFolder
                        val action = if (up) f.effectiveSwipeUp else f.swipeDownAction
                        if (action != FolderGesture.NONE && settings.dragHapticsEnabled) {
                            haptics.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                        }
                        runFolderAction(f, action, appByPkg, onOpenFolder, onAppClick)
                    }
                } else {
                    null
                },
            )
            .then(
                when {
                    isHoveredTarget -> Modifier
                        .clip(RoundedCornerShape(26.dp))
                        .background(MaterialTheme.colorScheme.primary.copy(alpha = 0.24f))
                        .dashedSilhouetteBorder(
                            color = MaterialTheme.colorScheme.primary.copy(alpha = 0.92f),
                            cornerRadiusDp = 26.dp,
                        )
                    showGridGuides -> Modifier.border(1.dp, Color.White.copy(alpha = 0.16f), RoundedCornerShape(14.dp))
                    else -> Modifier
                },
            ),
    ) {
        LargeHomeFolderTile(
            folder = folder,
            appByPkg = appByPkg,
            iconSizeDp = iconSizeDp,
            settings = settings,
            onWallpaper = onWallpaper,
            labelHeight = labelHeight,
            modifier = Modifier
                .fillMaxSize()
                .padding(horizontal = 4.dp, vertical = 2.dp)
                .graphicsLayer { alpha = if (isDragged) 0.22f else 1f },
        )
        if (showMenu) {
            FolderContextDropdown(
                folder = folder,
                expanded = true,
                settings = settings,
                onDismiss = onDismissMenu,
                onOpenFolder = { onOpenFolder(folder) },
                onEditFolder = { onEditFolder(folder) },
                onMovePage = { delta -> onMoveFolderPage(folder.id, delta) },
                onDeleteFolder = { onDeleteFolder(folder.id) },
            )
        }
    }
}

/** Which of a large folder's four spots was tapped: 0..3 (row by row), or -1 for the name below them. */
internal fun largeFolderSpotAt(x: Float, y: Float, width: Float, plateHeight: Float): Int {
    if (width <= 0f || plateHeight <= 0f || y > plateHeight) return -1
    val col = if (x < width / 2f) 0 else 1
    val row = if (y < plateHeight / 2f) 0 else 1
    return row * 2 + col
}

/**
 * Large (2×2) folder: its first apps as four full-size icons on one folder plate, the folder name below.
 * With more than four apps the fourth spot previews the rest (small icons, or "+N").
 */
@Composable
private fun LargeHomeFolderTile(
    folder: HomeFolderEntry,
    appByPkg: Map<String, AppInfo>,
    iconSizeDp: Float,
    settings: LauncherSettings,
    onWallpaper: Boolean,
    labelHeight: Dp,
    modifier: Modifier = Modifier,
) {
    val spec = LocalThemeSpec.current
    val apps = remember(folder.packages, appByPkg) { folder.packages.mapNotNull { appByPkg[it] } }
    val plateShape = RoundedCornerShape(spec.uniformCorner ?: 26.dp)
    val iconShape = remember(settings.iconShape, spec.uniformCorner) {
        spec.uniformCorner?.let { RoundedCornerShape(it) } ?: settings.iconShape.toExpressiveShape()
    }
    val overflow = apps.size > 4
    Column(modifier = modifier, horizontalAlignment = Alignment.CenterHorizontally) {
        Box(
            modifier = Modifier
                .weight(1f)
                .fillMaxWidth()
                .folderPlate(plateShape, settings)
                .padding(10.dp),
        ) {
            Column(modifier = Modifier.fillMaxSize()) {
                for (row in 0 until 2) {
                    Row(modifier = Modifier.weight(1f).fillMaxWidth()) {
                        for (col in 0 until 2) {
                            val spot = row * 2 + col
                            Box(
                                modifier = Modifier.weight(1f).fillMaxSize(),
                                contentAlignment = Alignment.Center,
                            ) {
                                val app = apps.getOrNull(spot)
                                when {
                                    spot == 3 && overflow -> LargeFolderOverflowSpot(
                                        rest = apps.drop(3),
                                        settings = settings,
                                        shape = iconShape,
                                        size = (iconSizeDp * 0.9f).dp,
                                    )
                                    app != null -> FolderAppIcon(app, settings, iconShape, (iconSizeDp * 0.9f).dp)
                                }
                            }
                        }
                    }
                }
            }
        }
        if (labelHeight > 0.dp) {
            Box(modifier = Modifier.height(labelHeight), contentAlignment = Alignment.Center) {
                Text(
                    text = folder.title.ifBlank { "Folder" },
                    style = if (onWallpaper) {
                        TextStyle(color = Color.White, fontSize = 12.sp, shadow = WallpaperTextShadow)
                    } else {
                        TextStyle(color = MaterialTheme.colorScheme.onSurface, fontSize = 12.sp)
                    },
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                    textAlign = TextAlign.Center,
                )
            }
        }
    }
}

/** Fourth spot of a large folder with more than four apps: a mini 2×2 of the rest, "+N" in the last corner. */
@Composable
private fun LargeFolderOverflowSpot(rest: List<AppInfo>, settings: LauncherSettings, shape: Shape, size: Dp) {
    val mini = size * 0.42f
    val showCount = rest.size > 4
    Column(
        modifier = Modifier.size(size),
        verticalArrangement = Arrangement.SpaceEvenly,
        horizontalAlignment = Alignment.CenterHorizontally,
    ) {
        for (row in 0 until 2) {
            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceEvenly) {
                for (col in 0 until 2) {
                    val i = row * 2 + col
                    when {
                        i == 3 && showCount -> Box(modifier = Modifier.size(mini), contentAlignment = Alignment.Center) {
                            Text(
                                text = "+${rest.size - 3}",
                                style = MaterialTheme.typography.labelSmall,
                                fontWeight = FontWeight.SemiBold,
                                color = MaterialTheme.colorScheme.onSurface,
                                maxLines = 1,
                            )
                        }
                        i < rest.size -> FolderAppIcon(rest[i], settings, shape, mini)
                        else -> Spacer(modifier = Modifier.size(mini))
                    }
                }
            }
        }
    }
}

@Composable
internal fun HomeFolderTile(
    folder: HomeFolderEntry,
    appByPkg: Map<String, AppInfo>,
    iconSizeDp: Float,
    settings: LauncherSettings,
    onWallpaper: Boolean,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    interactive: Boolean = true,
) {
    val spec = LocalThemeSpec.current
    val installedApps = remember(folder.packages, appByPkg) { folder.packages.mapNotNull { appByPkg[it] } }
    // Folder preview: 2×2, 3×3 or Auto (2×2 up to 4 apps, 3×3 above).
    val previewCols = folder.previewColumns(installedApps.size)
    val previewApps = remember(installedApps, previewCols) { installedApps.take(previewCols * previewCols) }
    val previewGap = if (previewCols >= 3) 2.dp else 3.dp
    val miniSize = (iconSizeDp * if (previewCols >= 3) 0.24f else 0.36f).dp
    val shape = remember(settings.iconShape, spec.uniformCorner) {
        spec.uniformCorner?.let { RoundedCornerShape(it) } ?: settings.iconShape.toExpressiveShape()
    }
    Column(
        modifier = modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(14.dp))
            .then(if (interactive) Modifier.clickable(onClick = onClick) else Modifier)
            .padding(horizontal = 4.dp, vertical = 4.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
    ) {
        Box(
            modifier = Modifier
                .size(iconSizeDp.dp)
                .folderPlate(shape, settings)
                .padding(5.dp),
            contentAlignment = Alignment.Center,
        ) {
            Column(
                verticalArrangement = Arrangement.spacedBy(previewGap),
                horizontalAlignment = Alignment.CenterHorizontally,
            ) {
                for (row in 0 until previewCols) {
                    Row(
                        horizontalArrangement = Arrangement.spacedBy(previewGap),
                        verticalAlignment = Alignment.CenterVertically,
                    ) {
                        for (col in 0 until previewCols) {
                            val app = previewApps.getOrNull(row * previewCols + col)
                            if (app != null) {
                                FolderAppIcon(app = app, settings = settings, shape = shape, size = miniSize)
                            } else {
                                Spacer(modifier = Modifier.size(miniSize))
                            }
                        }
                    }
                }
            }
        }
        if (settings.showLabels) {
            Spacer(modifier = Modifier.height(6.dp))
            Text(
                text = folder.title.ifBlank { "Folder" },
                style = if (onWallpaper) {
                    TextStyle(
                        color = Color.White,
                        fontSize = 12.sp,
                        shadow = WallpaperTextShadow,
                    )
                } else {
                    TextStyle(
                        color = MaterialTheme.colorScheme.onSurface,
                        fontSize = 12.sp,
                    )
                },
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
                textAlign = TextAlign.Center,
            )
        }
    }
}

@Composable
fun HomeFolderPopupOverlay(
    folder: HomeFolderEntry,
    appByPkg: Map<String, AppInfo>,
    settings: LauncherSettings,
    isLargeScreen: Boolean,
    dragState: HomeDragState,
    onLaunchApp: (String) -> Unit,
    onEditFolder: () -> Unit,
    /** Null hides "Edit icon" (app drawer folders have no icon editor). */
    onEditAppIcon: ((AppInfo) -> Unit)?,
    onRemoveAppFromFolder: (String) -> Unit,
    onDeleteFolder: () -> Unit,
    onDismiss: () -> Unit,
    visible: Boolean = true,
    sourceBounds: Rect? = null,
    onToggleDockPin: (String) -> Unit = {},
    onToggleHomePin: ((String, Boolean) -> Unit)? = null,
    onHideApp: ((String) -> Unit)? = null,
    /** False for app drawer folders: their apps can't be dragged out onto Home from the popup. */
    allowDrag: Boolean = true,
    /** Folders nested in this one, shown in a row above its apps. */
    childFolders: List<HomeFolderEntry> = emptyList(),
    onOpenChildFolder: (HomeFolderEntry) -> Unit = {},
    /** Non-null for a nested folder: the back arrow returns to its parent. */
    onBack: (() -> Unit)? = null,
    onEditChildFolder: ((HomeFolderEntry) -> Unit)? = null,
    onMoveChildFolderOut: ((HomeFolderEntry) -> Unit)? = null,
) {
    val spec = LocalThemeSpec.current
    val accent = rememberAccentColors()
    val density = LocalDensity.current
    val haptics = LocalHapticFeedback.current
    val draggedChildId = dragState.draggingFolderId?.takeIf { id -> childFolders.any { it.id == id } }
    val isDraggingActive = dragState.isDraggingAnything && (dragState.draggingPkg != null || draggedChildId != null)
    val draggedPkg = if (isDraggingActive) dragState.draggingPkg?.takeIf { it in appByPkg } else null
    // Live reorder preview: while an app or sub-folder is dragged over the panel it is shown at the hovered
    // slot and the rest shift around it. NestedFolders.moveKey is the same function the drop uses.
    val previewSlot = if (visible && dragState.hoveredOverOpenFolder) dragState.hoveredFolderSlot else null

    // Apps and sub-folders in one list; sub-folders sit at their saved position (a newly dropped one goes
    // last). Slot indices count both, and the drop saves exactly this order.
    val folderEntries: List<Any> = remember(folder.packages, appByPkg, childFolders, draggedPkg, draggedChildId, previewSlot) {
        val visiblePkgs = folder.packages.filter { it in appByPkg && it != draggedPkg }
        val base = NestedFolders.mixedKeys(visiblePkgs, childFolders.filterNot { it.id == draggedChildId })
        val draggedKey = draggedPkg ?: draggedChildId?.let { NestedFolders.KEY_PREFIX + it }
        val keys = if (draggedKey == null) {
            base
        } else {
            // Not hovering: keep the dragged item at its current place (or after everything if it is new).
            val current = NestedFolders.mixedKeys(folder.packages.filter { it in appByPkg }, childFolders)
            NestedFolders.moveKey(base, draggedKey, previewSlot ?: current.indexOf(draggedKey).takeIf { it >= 0 })
        }
        val childById = childFolders.associateBy { it.id }
        keys.mapNotNull { key ->
            if (NestedFolders.isFolderKey(key)) childById[key.removePrefix(NestedFolders.KEY_PREFIX)] else appByPkg[key]
        }
    }
    var appMenuTarget by remember { mutableStateOf<AppInfo?>(null) }
    val shape = RoundedCornerShape(spec.uniformCorner ?: 30.dp)
    val maxCols = if (isLargeScreen) 4 else 3
    // Auto-size: the card's columns follow the folder's app count (2 for up to 4 apps, 3 up to 9, then max).
    val folderAppCount = folderEntries.size
    val cols = if (settings.folderAutoSize) FolderGestures.autoColumns(folderAppCount, maxCols) else maxCols
    val cardWidthFraction = if (isLargeScreen) {
        (0.56f * cols / maxCols).coerceAtLeast(0.32f)
    } else {
        (0.88f * cols / maxCols).coerceAtLeast(0.62f)
    }
    val rowsPerPage = 3
    val perPage = cols * rowsPerPage
    val pages = remember(folderEntries, perPage) {
        folderEntries.chunked(perPage).ifEmpty { listOf(emptyList()) }
    }
    val isPaginated = settings.folderPopupMode == FolderPopupMode.PAGINATED
    val pagerState = rememberPagerState(pageCount = { pages.size })

    // Hold a dragged app near the left/right edge of the folder panel to flip folder pages
    // (repeats while held, like Lawnchair). The pager itself can't be swiped during a drag.
    val pageFlipEdgePx = with(density) { 36.dp.toPx() }
    if (isPaginated) {
        LaunchedEffect(pagerState, visible) {
            if (!visible) return@LaunchedEffect
            snapshotFlow {
                val panel = dragState.openFolderPanelBounds
                // Apps and sub-folders being rearranged both flip pages at the panel edge.
                val draggingHere = dragState.draggingPkg != null ||
                    (dragState.draggingFolderId != null && dragState.draggingFromFolderId == folder.id)
                if (!draggingHere || !dragState.hoveredOverOpenFolder || panel == null) {
                    0
                } else {
                    val x = dragState.pointerInRoot.x
                    when {
                        x < panel.left + pageFlipEdgePx -> -1
                        x > panel.right - pageFlipEdgePx -> 1
                        else -> 0
                    }
                }
            }
                .distinctUntilChanged()
                .collectLatest { direction ->
                    if (direction == 0) return@collectLatest
                    while (true) {
                        delay(450L)
                        val target = pagerState.currentPage + direction
                        if (target !in 0 until pagerState.pageCount) break
                        if (settings.dragHapticsEnabled) haptics.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                        pagerState.animateScrollToPage(target)
                        // Pointer may not move after the flip: re-resolve the hovered slot on the new page.
                        if (dragState.draggingPkg != null || dragState.draggingFolderId != null) {
                            dragState.updatePointer(dragState.pointerInRoot)
                        }
                    }
                }
        }
    }

    // Morph styles grow the panel straight out of the tapped folder icon (and shrink back into it):
    // driven by the visibility transition below, so the panel is kept until it has fully shrunk back.
    val morphOpenSpec: FiniteAnimationSpec<Float>? = when (settings.folderOpenAnimation) {
        FolderOpenAnimation.ONE_UI_MORPH_ICON -> spring(dampingRatio = 0.82f, stiffness = 380f)
        FolderOpenAnimation.SPRING_ZOOM -> spring(dampingRatio = 0.62f, stiffness = Spring.StiffnessMediumLow)
        FolderOpenAnimation.MORPH_EXPAND -> spring(dampingRatio = 0.75f, stiffness = Spring.StiffnessMedium)
        else -> null
    }

    val cardEnter = when (settings.folderOpenAnimation) {
        FolderOpenAnimation.ONE_UI_MORPH_ICON,
        FolderOpenAnimation.SPRING_ZOOM,
        FolderOpenAnimation.MORPH_EXPAND,
        -> EnterTransition.None
        FolderOpenAnimation.SLIDE_UP -> fadeIn(tween(200)) + slideInVertically(
            animationSpec = spring(stiffness = Spring.StiffnessMediumLow),
            initialOffsetY = { it / 2 },
        )
        FolderOpenAnimation.FADE -> fadeIn(tween(250, easing = FastOutSlowInEasing))
        FolderOpenAnimation.INSTANT -> fadeIn(tween(20))
    }
    val cardExit = when (settings.folderOpenAnimation) {
        FolderOpenAnimation.ONE_UI_MORPH_ICON,
        FolderOpenAnimation.SPRING_ZOOM,
        FolderOpenAnimation.MORPH_EXPAND,
        -> ExitTransition.None
        FolderOpenAnimation.SLIDE_UP -> fadeOut(tween(140)) + slideOutVertically(
            animationSpec = tween(140),
        ) { it / 3 }
        FolderOpenAnimation.FADE -> fadeOut(tween(160, easing = FastOutLinearInEasing))
        FolderOpenAnimation.INSTANT -> fadeOut(tween(20))
    }

    // Expose the panel to the drag hit-testing only while the popup is actually shown.
    LaunchedEffect(visible) {
        if (!visible) {
            dragState.openFolderPanelBounds = null
            dragState.folderPopupSlotBounds.clear()
        }
    }

    val renderFolderTile: @Composable (AppInfo, Int) -> Unit = { app, slotIndex ->
        var tileBounds by remember(app.packageName) { mutableStateOf<Rect?>(null) }
        val isGhostTarget = app.packageName == dragState.draggingPkg
        DisposableEffect(slotIndex) {
            onDispose { dragState.folderPopupSlotBounds.remove(slotIndex) }
        }
        Box(
            modifier = Modifier
                .onGloballyPositioned {
                    val rect = it.boundsInRoot()
                    tileBounds = rect
                    if (visible && allowDrag) dragState.folderPopupSlotBounds[slotIndex] = rect
                }
                .then(
                    if (isGhostTarget) {
                        Modifier
                            .graphicsLayer { alpha = 0.50f }
                            .dashedSilhouetteBorder(
                                color = MaterialTheme.colorScheme.primary,
                                cornerRadiusDp = 16.dp,
                            )
                    } else {
                        Modifier
                    },
                )
                .draggableTilePointer(
                    packageName = app.packageName,
                    fromDock = false,
                    inUnfolded = isLargeScreen,
                    canDrag = allowDrag && !settings.lockDesktop && settings.allowMovableItems,
                    dragHapticsEnabled = settings.dragHapticsEnabled,
                    haptics = haptics,
                    boundsLookup = { tileBounds },
                    dragState = dragState,
                    onTap = { onLaunchApp(app.packageName) },
                    onShowMenu = { appMenuTarget = app },
                    onDragStart = { appMenuTarget = null },
                    onDrop = { _, _ -> },
                    fromFolderId = folder.id,
                ),
        ) {
            // Taps / long-presses are handled once by draggableTilePointer above (same as Dock tiles);
            // leaving the icon interactive too made a single tap launch the app twice.
            FastAppIconTile(
                app = app,
                iconSizeDp = settings.iconSizeDp,
                iconShape = settings.iconShape,
                showLabel = true,
                onWallpaper = false,
                onClick = {},
                onLongClick = null,
                interactive = false,
                iconPackMode = settings.iconPackMode,
                customIconPackPackage = settings.customIconPackPackage,
                customLabel = settings.customAppLabels[app.packageName],
                customIconSpec = settings.customAppIcons[app.packageName].orEmpty(),
            )
            AppContextDropdown(
                app = app,
                expanded = appMenuTarget?.packageName == app.packageName,
                settings = settings,
                isUnfoldedContext = isLargeScreen,
                onDismiss = { appMenuTarget = null },
                onToggleDockPin = { onToggleDockPin(app.packageName) },
                onToggleHomePin = onToggleHomePin?.let { cb -> { cb(app.packageName, isLargeScreen) } },
                onHideApp = onHideApp?.let { cb -> { cb(app.packageName) } },
                onEditIcon = onEditAppIcon?.let { cb -> { cb(app) } },
                onRemoveFromFolder = { onRemoveAppFromFolder(app.packageName) },
            )
        }
    }

    val folderState = remember { MutableTransitionState(false) }
    folderState.targetState = visible

    if (!folderState.currentState && !folderState.targetState) {
        return
    }

    val scrimAlpha by animateFloatAsState(
        targetValue = if (visible) 0.36f else 0f,
        animationSpec = tween(180),
        label = "FolderScrimAlpha",
    )

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(Color.Black.copy(alpha = scrimAlpha))
            .zIndex(30f)
            .clickable(
                interactionSource = remember { MutableInteractionSource() },
                indication = null,
                onClick = onDismiss,
            ),
        contentAlignment = Alignment.Center,
    ) {
        AnimatedVisibility(
            visibleState = folderState,
            enter = cardEnter,
            exit = cardExit,
        ) {
                // 0 = folder icon, 1 = full panel. Closing never bounces.
                val morph by transition.animateFloat(
                    transitionSpec = {
                        if (targetState == EnterExitState.Visible) {
                            morphOpenSpec ?: snap()
                        } else {
                            morphOpenSpec?.let { spring(dampingRatio = 1f, stiffness = 520f) } ?: snap()
                        }
                    },
                    label = "FolderMorph",
                ) { state -> if (state == EnterExitState.Visible || morphOpenSpec == null) 1f else 0f }
                var panelLayoutRect by remember { mutableStateOf<Rect?>(null) }
                val homeHazeState = LocalHomeHazeState.current
                ThemedPanel(
                    shape = shape,
                    settings = settings,
                    expressiveColor = if (spec.accentChrome) accent.panel else MaterialTheme.colorScheme.surfaceContainerHigh,
                    contentColor = if (spec.accentChrome) accent.onPanel else MaterialTheme.colorScheme.onSurface,
                    alphaOverride = when {
                        spec.frosted -> (settings.glassOpacity + 0.14f).coerceIn(0.30f, 0.64f)
                        spec.glass -> (settings.glassOpacity + 0.10f).coerceIn(0.26f, 0.58f)
                        else -> 0.98f
                    },
                    hazeState = if (spec.isTranslucent) homeHazeState else null,
                    modifier = Modifier
                        // Untransformed panel rect (measured outside the morph layer below).
                        .onGloballyPositioned { panelLayoutRect = it.boundsInRoot() }
                        .graphicsLayer {
                            if (morphOpenSpec == null) return@graphicsLayer
                            val panel = panelLayoutRect
                            val src = sourceBounds
                            val p = morph
                            if (panel == null || src == null || panel.width <= 0f || panel.height <= 0f) {
                                // No folder icon position known: plain zoom from the centre.
                                val s = 0.6f + 0.4f * p
                                scaleX = s
                                scaleY = s
                                alpha = p.coerceIn(0f, 1f)
                                return@graphicsLayer
                            }
                            // Start exactly over the folder icon (uniform scale keeps the content's
                            // proportions), then grow and travel into place.
                            val startScale = maxOf(src.width / panel.width, src.height / panel.height)
                                .coerceIn(0.05f, 1f)
                            val s = startScale + (1f - startScale) * p
                            scaleX = s
                            scaleY = s
                            transformOrigin = TransformOrigin.Center
                            translationX = (src.center.x - panel.center.x) * (1f - p)
                            translationY = (src.center.y - panel.center.y) * (1f - p)
                            alpha = (p * 2.5f).coerceIn(0f, 1f)
                        }
                        .fillMaxWidth(cardWidthFraction)
                        .heightIn(max = 500.dp)
                        .onGloballyPositioned {
                            // Only folders that accept drops expose their panel to drag hit-testing.
                            if (visible && allowDrag) dragState.openFolderPanelBounds = it.boundsInRoot()
                        }
                        .then(
                            if (!spec.isTranslucent) {
                                Modifier.border(
                                    width = 1.dp,
                                    color = if (spec.accentChrome) {
                                        accent.onPanel.copy(alpha = 0.16f)
                                    } else {
                                        MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.45f)
                                    },
                                    shape = shape,
                                )
                            } else {
                                Modifier
                            },
                        )
                        .clickable(
                            interactionSource = remember { MutableInteractionSource() },
                            indication = null,
                            onClick = {},
                        ),
                ) {
                    val contentColor = LocalContentColor.current
                    val isDarkPanel = contentColor.luminance() > 0.5f
                    val headerActionTint = if (spec.accentChrome) contentColor else MaterialTheme.colorScheme.primary
                    val headerDeleteTint = if (isDarkPanel) Color(0xFFFFB4AB) else MaterialTheme.colorScheme.error

                    Column(
                        modifier = Modifier.padding(horizontal = 18.dp, vertical = 18.dp),
                        verticalArrangement = Arrangement.spacedBy(12.dp),
                    ) {
                        val renderEntry: @Composable (Any, Int) -> Unit = { entry, slot ->
                            when (entry) {
                                is AppInfo -> renderFolderTile(entry, slot)
                                is HomeFolderEntry -> NestedFolderTile(
                                    child = entry,
                                    parentId = folder.id,
                                    slotIndex = slot,
                                    visible = visible,
                                    canDrag = allowDrag && !settings.lockDesktop && settings.allowMovableItems,
                                    appByPkg = appByPkg,
                                    settings = settings,
                                    isLargeScreen = isLargeScreen,
                                    dragState = dragState,
                                    onOpen = onOpenChildFolder,
                                    onLaunchApp = onLaunchApp,
                                    onEdit = onEditChildFolder,
                                    onMoveOut = onMoveChildFolderOut,
                                )
                            }
                        }
                        if (isPaginated) {
                            val rowPlaceholderHeight = (settings.iconSizeDp + 32f).dp
                            val visibleRows = if (pages.size > 1) {
                                rowsPerPage
                            } else {
                                ((folderEntries.size + cols - 1) / cols).coerceIn(1, rowsPerPage)
                            }

                            HorizontalPager(
                                state = pagerState,
                                beyondViewportPageCount = 1,
                                userScrollEnabled = !isDraggingActive,
                                modifier = Modifier.fillMaxWidth(),
                            ) { pageIdx ->
                                val pageApps = pages.getOrElse(pageIdx) { emptyList() }
                                Column(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .padding(bottom = 2.dp),
                                    verticalArrangement = Arrangement.spacedBy(14.dp),
                                ) {
                                    for (rowIndex in 0 until visibleRows) {
                                        val start = rowIndex * cols
                                        if (start < pageApps.size) {
                                            Row(
                                                modifier = Modifier.fillMaxWidth(),
                                                horizontalArrangement = Arrangement.spacedBy(10.dp),
                                                verticalAlignment = Alignment.Top,
                                            ) {
                                                for (colIndex in 0 until cols) {
                                                    val app = pageApps.getOrNull(start + colIndex)
                                                    if (app != null) {
                                                        Box(modifier = Modifier.weight(1f)) {
                                                            renderEntry(app, pageIdx * perPage + start + colIndex)
                                                        }
                                                    } else {
                                                        Spacer(modifier = Modifier.weight(1f))
                                                    }
                                                }
                                            }
                                        } else {
                                            Spacer(modifier = Modifier.height(rowPlaceholderHeight))
                                        }
                                    }
                                }
                            }
                        } else {
                            LazyVerticalGrid(
                                columns = GridCells.Fixed(cols),
                                contentPadding = PaddingValues(bottom = 4.dp),
                                verticalArrangement = Arrangement.spacedBy(12.dp),
                                horizontalArrangement = Arrangement.spacedBy(10.dp),
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .weight(1f, fill = false),
                            ) {
                                itemsIndexed(
                                    items = folderEntries,
                                    key = { _, entry ->
                                        when (entry) {
                                            is AppInfo -> entry.packageName
                                            is HomeFolderEntry -> "folder:" + entry.id
                                            else -> entry.hashCode()
                                        }
                                    },
                                    contentType = { _, entry -> if (entry is AppInfo) "folder_popup_app" else "folder_popup_folder" },
                                ) { index, entry ->
                                    renderEntry(entry, index)
                                }
                            }
                        }

                        // Lawnchair 16-dev bottom footer: clickable Folder Title on left + elongated pill page dots & subtle actions on right
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(top = 4.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.SpaceBetween,
                        ) {
                            if (onBack != null) {
                                IconButton(onClick = onBack, modifier = Modifier.size(32.dp)) {
                                    Icon(
                                        imageVector = Icons.AutoMirrored.Outlined.KeyboardArrowLeft,
                                        contentDescription = "Back to parent folder",
                                        tint = headerActionTint,
                                    )
                                }
                            }
                            Text(
                                text = folder.title.ifBlank { "Folder" },
                                style = MaterialTheme.typography.titleMedium,
                                fontWeight = if (spec.boldHeadlines) FontWeight.Bold else FontWeight.SemiBold,
                                color = contentColor,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis,
                                modifier = Modifier
                                    .weight(1f)
                                    .clip(RoundedCornerShape(10.dp))
                                    .then(
                                        if (!settings.lockDesktop) Modifier.clickable(onClick = onEditFolder)
                                        else Modifier,
                                    )
                                    .padding(horizontal = 4.dp, vertical = 4.dp),
                            )

                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(6.dp),
                            ) {
                                if (isPaginated && pages.size > 1) {
                                    Row(
                                        verticalAlignment = Alignment.CenterVertically,
                                        horizontalArrangement = Arrangement.spacedBy(2.dp),
                                    ) {
                                        repeat(pages.size) { idx ->
                                            ExpressivePageDot(
                                                selected = idx == pagerState.currentPage,
                                                activeColor = contentColor,
                                                inactiveColor = contentColor.copy(alpha = 0.35f),
                                            )
                                        }
                                    }
                                }
                                if (!settings.lockDesktop) {
                                    IconButton(
                                        onClick = onEditFolder,
                                        modifier = Modifier.size(32.dp),
                                    ) {
                                        Icon(
                                            imageVector = Icons.Default.Edit,
                                            contentDescription = "Edit folder",
                                            tint = headerActionTint,
                                            modifier = Modifier.size(18.dp),
                                        )
                                    }
                                    IconButton(
                                        onClick = onDeleteFolder,
                                        modifier = Modifier.size(32.dp),
                                    ) {
                                        Icon(
                                            imageVector = Icons.Default.Delete,
                                            contentDescription = "Delete folder",
                                            tint = headerDeleteTint,
                                            modifier = Modifier.size(18.dp),
                                        )
                                    }
                                }
                            }
                        }
                    }
                }
            }
        }
    }

@OptIn(ExperimentalFoundationApi::class)
@Composable
fun FastAppIconTile(
    app: AppInfo,
    iconSizeDp: Float,
    iconShape: IconShapeOption,
    showLabel: Boolean,
    onWallpaper: Boolean,
    onClick: () -> Unit,
    onLongClick: (() -> Unit)?,
    modifier: Modifier = Modifier,
    interactive: Boolean = true,
    iconPackMode: IconPackOption = IconPackOption.SYSTEM,
    customIconPackPackage: String = "",
    showGlassEdge: Boolean = false,
    customLabel: String? = null,
    customIconSpec: String = "",
    compactPadding: Boolean = false,
) {
    val spec = LocalThemeSpec.current
    val displayLabel = customLabel?.takeIf { it.isNotBlank() } ?: app.label
    val needMono = iconPackMode == IconPackOption.MATERIAL_YOU || iconPackMode == IconPackOption.MONOCHROME_INK
    val resolved = rememberResolvedAppIcon(
        packageName = app.packageName,
        customPackPkg = if (iconPackMode == IconPackOption.CUSTOM_PACK) customIconPackPackage else "",
        activityName = app.activityName,
        needMonochrome = needMono,
        customIconSpec = customIconSpec,
    )
    val shape: Shape = remember(iconShape) { iconShape.toExpressiveShape() }
    val grayscaleFilter = GrayscaleColorFilter

    val tileBg = when (iconPackMode) {
        IconPackOption.MATERIAL_YOU -> MaterialTheme.colorScheme.primaryContainer
        IconPackOption.MONOCHROME_INK -> MaterialTheme.colorScheme.surfaceContainerHighest
        else -> if (resolved?.fullBitmap == null) MaterialTheme.colorScheme.surfaceContainerHighest.copy(alpha = 0.5f) else Color.Transparent
    }

    Column(
        modifier = modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(14.dp))
            .then(
                when {
                    !interactive -> Modifier
                    onLongClick != null -> Modifier.combinedClickable(onClick = onClick, onLongClick = onLongClick)
                    else -> Modifier.clickable(onClick = onClick)
                },
            )
            .padding(
                horizontal = if (compactPadding) 2.dp else 4.dp,
                vertical = if (compactPadding) 0.dp else 4.dp,
            ),
        horizontalAlignment = Alignment.CenterHorizontally,
    ) {
        Box(
            modifier = Modifier
                .size(iconSizeDp.dp)
                .clip(shape)
                .background(tileBg)
                .then(
                    if (showGlassEdge && spec.glass) {
                        Modifier.glassEdge(shape = shape, enabled = true, strength = 0.55f, rimAlpha = 0.14f)
                    } else {
                        Modifier
                    },
                ),
            contentAlignment = Alignment.Center,
        ) {
            when (iconPackMode) {
                IconPackOption.MATERIAL_YOU, IconPackOption.MONOCHROME_INK -> {
                    val monoTint = if (iconPackMode == IconPackOption.MATERIAL_YOU) {
                        MaterialTheme.colorScheme.onPrimaryContainer
                    } else {
                        MaterialTheme.colorScheme.onSurface
                    }
                    if (resolved?.monochromeBitmap != null) {
                        Image(
                            bitmap = resolved.monochromeBitmap,
                            contentDescription = displayLabel,
                            colorFilter = ColorFilter.tint(monoTint),
                            filterQuality = FilterQuality.Medium,
                            modifier = Modifier.fillMaxSize(0.76f),
                        )
                    } else if (resolved?.fullBitmap != null) {
                        Image(
                            bitmap = resolved.fullBitmap,
                            contentDescription = displayLabel,
                            colorFilter = grayscaleFilter,
                            filterQuality = FilterQuality.Medium,
                            modifier = Modifier
                                .fillMaxSize(0.84f)
                                .clip(shape),
                        )
                    }
                }
                IconPackOption.SYSTEM, IconPackOption.CUSTOM_PACK -> {
                    if (resolved?.fullBitmap != null) {
                        Image(
                            bitmap = resolved.fullBitmap,
                            contentDescription = displayLabel,
                            filterQuality = FilterQuality.Medium,
                            modifier = Modifier.fillMaxSize(),
                        )
                    }
                }
            }
        }
        if (showLabel) {
            Spacer(modifier = Modifier.height(6.dp))
            Text(
                text = displayLabel,
                style = if (onWallpaper) {
                    TextStyle(
                        color = Color.White,
                        fontSize = 12.sp,
                        shadow = WallpaperTextShadow,
                    )
                } else {
                    TextStyle(
                        color = LocalContentColor.current,
                        fontSize = 12.sp,
                    )
                },
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
                textAlign = TextAlign.Center,
            )
        }
    }
}

/**
 * Design-system-aware floating context popup matching the active launcher design system:
 * - Liquid Glass: translucent frosted glass plate with specular corner rim & gloss
 * - Material 3 Expressive: tonal accent chrome, bold headers, generous corners & spring motion
 * - Material You Lite: crisp solid surface, uniform 16dp corners, zero shadows/blur
 */
@Composable
fun ThemedContextMenu(
    expanded: Boolean,
    settings: LauncherSettings,
    onDismiss: () -> Unit,
    headerTitle: String? = null,
    headerSubtitle: String? = null,
    alignment: Alignment = Alignment.TopStart,
    content: @Composable ColumnScope.() -> Unit,
) {
    if (!expanded) return
    val spec = LocalThemeSpec.current
    val accent = rememberAccentColors()
    val corner = spec.uniformCorner ?: spec.cardRadius
    val shape = RoundedCornerShape(corner)
    val panelColor = if (spec.accentChrome) accent.panel else MaterialTheme.colorScheme.surfaceContainerHigh
    val panelContentColor = if (spec.accentChrome) accent.onPanel else MaterialTheme.colorScheme.onSurface
    val glassAlpha = (settings.glassOpacity + 0.08f).coerceIn(0.24f, 0.56f)
    val borderColor = if (spec.accentChrome) {
        accent.onPanel.copy(alpha = 0.16f)
    } else {
        MaterialTheme.colorScheme.outlineVariant.copy(alpha = if (spec.lite) 0.55f else 0.42f)
    }

    Popup(
        alignment = alignment,
        onDismissRequest = onDismiss,
        properties = PopupProperties(focusable = true),
    ) {
        PopupWindowBlurEffect(
            blurBehindRadiusPx = FrostedGlassMath.computeWindowBlurBehindPx(
                progress = 1f,
                blurStrength = settings.glassBlurStrength,
                maxRadiusPx = 48,
            ),
            enabled = spec.isTranslucent,
        )
        var entered by remember { mutableStateOf(false) }
        LaunchedEffect(Unit) { entered = true }
        val animMode = settings.popupMenuAnimation
        val startScale = when (animMode) {
            PopupMenuAnimation.SPRING_POP -> 0.50f
            PopupMenuAnimation.GLIDE_REVEAL -> 0.90f
            PopupMenuAnimation.FADE, PopupMenuAnimation.INSTANT -> 1f
        }
        val startOffsetYPx = with(LocalDensity.current) {
            if (animMode == PopupMenuAnimation.GLIDE_REVEAL) 36.dp.toPx() else 0f
        }
        val scale by animateFloatAsState(
            targetValue = if (entered) 1f else startScale,
            animationSpec = when (animMode) {
                PopupMenuAnimation.SPRING_POP -> spring(stiffness = Spring.StiffnessMediumLow, dampingRatio = Spring.DampingRatioMediumBouncy)
                PopupMenuAnimation.GLIDE_REVEAL -> spring(stiffness = Spring.StiffnessMediumLow)
                PopupMenuAnimation.FADE -> tween(240, easing = LinearOutSlowInEasing)
                PopupMenuAnimation.INSTANT -> tween(20)
            },
            label = "ContextMenuScale",
        )
        val translateY by animateFloatAsState(
            targetValue = if (entered) 0f else startOffsetYPx,
            animationSpec = when (animMode) {
                PopupMenuAnimation.GLIDE_REVEAL -> spring(stiffness = Spring.StiffnessMediumLow)
                else -> tween(180)
            },
            label = "ContextMenuTranslateY",
        )
        val alpha by animateFloatAsState(
            targetValue = if (entered) 1f else 0f,
            animationSpec = when (animMode) {
                PopupMenuAnimation.INSTANT -> tween(20)
                PopupMenuAnimation.FADE -> tween(240, easing = LinearOutSlowInEasing)
                else -> tween(140)
            },
            label = "ContextMenuAlpha",
        )

        ThemedPanel(
            shape = shape,
            settings = settings,
            expressiveColor = panelColor,
            contentColor = panelContentColor,
            alphaOverride = when {
                spec.frosted -> (settings.glassOpacity + 0.18f).coerceIn(0.42f, 0.72f)
                spec.glass -> glassAlpha
                spec.lite -> 0.99f
                else -> 0.97f
            },
            modifier = Modifier
                .padding(6.dp)
                .width(236.dp)
                .graphicsLayer {
                    scaleX = scale
                    scaleY = scale
                    translationY = translateY
                    this.alpha = alpha
                }
                .then(
                    if (!spec.isTranslucent) {
                        Modifier.border(width = 1.dp, color = borderColor, shape = shape)
                    } else {
                        Modifier
                    },
                ),
        ) {
            Column(
                modifier = Modifier.padding(horizontal = 8.dp, vertical = 8.dp),
                verticalArrangement = Arrangement.spacedBy(2.dp),
            ) {
                if (!headerTitle.isNullOrBlank()) {
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 12.dp, vertical = 6.dp),
                    ) {
                        Text(
                            text = headerTitle,
                            style = MaterialTheme.typography.titleSmall,
                            fontWeight = if (spec.boldHeadlines) FontWeight.Bold else FontWeight.SemiBold,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis,
                        )
                        if (!headerSubtitle.isNullOrBlank()) {
                            Text(
                                text = headerSubtitle,
                                style = MaterialTheme.typography.labelSmall,
                                color = LocalContentColor.current.copy(alpha = 0.72f),
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis,
                            )
                        }
                    }
                    HorizontalDivider(
                        color = LocalContentColor.current.copy(alpha = 0.14f),
                        modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp),
                    )
                }
                content()
            }
        }
    }
}

@Composable
internal fun ThemedContextMenuRow(
    icon: ImageVector,
    label: String,
    onClick: () -> Unit,
    isDestructive: Boolean = false,
    // Position in the menu, so the icon hint gestures ripple down the list.
    gestureIndex: Int = 0,
) {
    val spec = LocalThemeSpec.current
    val haptics = LocalHapticFeedback.current
    val rowCorner = spec.uniformCorner?.let { (it - 4.dp).coerceAtLeast(10.dp) } ?: ExpressiveShapeMath.MENU_ITEM_OUTER_DP.dp
    val contentColor = LocalContentColor.current
    val isDarkPanel = contentColor.luminance() > 0.5f
    val accentTint = when {
        isDestructive -> if (isDarkPanel) Color(0xFFFFB4AB) else MaterialTheme.colorScheme.error
        spec.accentChrome -> contentColor
        else -> MaterialTheme.colorScheme.primary
    }
    val textColor = when {
        isDestructive -> if (isDarkPanel) Color(0xFFFFB4AB) else MaterialTheme.colorScheme.error
        else -> contentColor
    }
    val rowSurface = when {
        isDestructive -> MaterialTheme.colorScheme.errorContainer.copy(alpha = if (spec.isTranslucent) 0.24f else 0.35f)
        spec.isTranslucent -> contentColor.copy(alpha = 0.08f)
        spec.accentChrome -> contentColor.copy(alpha = 0.09f)
        else -> MaterialTheme.colorScheme.surfaceContainerHighest.copy(alpha = 0.55f)
    }

    Row(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(rowCorner))
            .background(rowSurface)
            .clickable {
                haptics.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                onClick()
            }
            .padding(horizontal = 12.dp, vertical = 11.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(12.dp),
    ) {
        Icon(
            imageVector = icon,
            contentDescription = label,
            tint = accentTint,
            modifier = Modifier.menuIconGesture(icon, gestureIndex).size(20.dp),
        )
        Text(
            text = label,
            color = textColor,
            style = MaterialTheme.typography.bodyMedium,
            fontWeight = if (spec.boldHeadlines) FontWeight.SemiBold else FontWeight.Medium,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis,
        )
    }
}

@Composable
fun AppContextDropdown(
    app: AppInfo,
    expanded: Boolean,
    settings: LauncherSettings,
    isUnfoldedContext: Boolean,
    onDismiss: () -> Unit,
    onToggleDockPin: () -> Unit,
    onToggleHomePin: (() -> Unit)?,
    onHideApp: (() -> Unit)?,
    onEditIcon: (() -> Unit)? = null,
    onRemoveFromFolder: (() -> Unit)? = null,
    alignment: Alignment = Alignment.TopStart,
    /** App drawer only: put this app into a drawer folder. */
    onAddToFolder: (() -> Unit)? = null,
) {
    val context = LocalContext.current
    val openAppWidgets = LocalOpenAppWidgets.current
    val isPinnedDock = settings.dockSlotsForScreen(isUnfoldedContext).contains(app.packageName)
    val isPinnedHome = if (isUnfoldedContext && settings.homeLayout == FoldHomeLayout.INDEPENDENT) {
        settings.unfoldedHomePackages.contains(app.packageName)
    } else {
        settings.coverHomePackages.contains(app.packageName)
    }
    val homePinTargetLabel = if (isUnfoldedContext && settings.homeLayout == FoldHomeLayout.INDEPENDENT) {
        "Unfolded Home"
    } else {
        "Home"
    }
    val shortcuts = rememberAppShortcuts(packageName = app.packageName, enabled = expanded, maxCount = 4)
    val hasWidgets = rememberHasAppWidgets(packageName = app.packageName, enabled = expanded)

    ThemedContextMenu(
        expanded = expanded,
        settings = settings,
        onDismiss = onDismiss,
        alignment = alignment,
    ) {
        val contentColor = LocalContentColor.current

        // Lawnchair 16-dev Tier 1: Compact horizontal quick-action icon row
        // [ App info | Uninstall | Customize | Open in store ]
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 10.dp, vertical = 4.dp),
            horizontalArrangement = Arrangement.SpaceEvenly,
            verticalAlignment = Alignment.CenterVertically,
        ) {
            IconButton(
                onClick = {
                    onDismiss()
                    val intent = Intent(Settings.ACTION_APPLICATION_DETAILS_SETTINGS).apply {
                        data = Uri.fromParts("package", app.packageName, null)
                    }
                    runCatching { context.startActivity(intent) }
                },
                modifier = Modifier.size(40.dp),
            ) {
                Icon(
                    imageVector = Icons.Outlined.Info,
                    contentDescription = stringResource(R.string.action_app_info),
                    tint = contentColor,
                    modifier = Modifier.menuIconGesture(Icons.Outlined.Info, 0).size(20.dp),
                )
            }
            IconButton(
                onClick = {
                    onDismiss()
                    val intent = Intent(Intent.ACTION_DELETE).apply {
                        data = Uri.fromParts("package", app.packageName, null)
                    }
                    runCatching { context.startActivity(intent) }
                },
                modifier = Modifier.size(40.dp),
            ) {
                Icon(
                    imageVector = Icons.Outlined.DeleteOutline,
                    contentDescription = stringResource(R.string.action_uninstall),
                    tint = contentColor,
                    modifier = Modifier.menuIconGesture(Icons.Outlined.DeleteOutline, 1).size(20.dp),
                )
            }
            if (onEditIcon != null && !settings.lockDesktop) {
                IconButton(
                    onClick = {
                        onDismiss()
                        onEditIcon()
                    },
                    modifier = Modifier.size(40.dp),
                ) {
                    Icon(
                        imageVector = Icons.Default.Edit,
                        contentDescription = stringResource(R.string.action_customize),
                        tint = contentColor,
                        modifier = Modifier.menuIconGesture(Icons.Default.Edit, 2).size(20.dp),
                    )
                }
            }
            IconButton(
                onClick = {
                    onDismiss()
                    val marketIntent = Intent(
                        Intent.ACTION_VIEW,
                        Uri.parse("market://details?id=${app.packageName}"),
                    ).addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
                    val webFallback = Intent(
                        Intent.ACTION_VIEW,
                        Uri.parse("https://play.google.com/store/apps/details?id=${app.packageName}"),
                    ).addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
                    runCatching { context.startActivity(marketIntent) }.onFailure {
                        runCatching { context.startActivity(webFallback) }
                    }
                },
                modifier = Modifier.size(40.dp),
            ) {
                Icon(
                    imageVector = Icons.Outlined.ShoppingBag,
                    contentDescription = stringResource(R.string.action_open_in_store),
                    tint = contentColor,
                    modifier = Modifier.menuIconGesture(Icons.Outlined.ShoppingBag, 3).size(20.dp),
                )
            }
        }

        HorizontalDivider(
            color = contentColor.copy(alpha = 0.14f),
            modifier = Modifier.padding(horizontal = 14.dp, vertical = 2.dp),
        )

        // Lawnchair 16-dev Tier 2: Contextual actions (Widgets, Dock, Home, Hide)
        if (hasWidgets && openAppWidgets != null) {
            ThemedContextMenuRow(
                icon = Icons.Outlined.Widgets,
                label = stringResource(R.string.overview_widgets),
                gestureIndex = 4,
                onClick = {
                    onDismiss()
                    openAppWidgets(app.packageName)
                },
            )
        }
        ThemedContextMenuRow(
            icon = Icons.Outlined.PushPin,
            label = stringResource(if (isPinnedDock) R.string.menu_unpin_dock else R.string.menu_pin_dock),
            gestureIndex = 5,
            onClick = {
                onDismiss()
                onToggleDockPin()
            },
        )
        if (onToggleHomePin != null && !settings.lockDesktop) {
            ThemedContextMenuRow(
                icon = if (isPinnedHome) Icons.Default.Close else Icons.Outlined.Home,
                label = stringResource(
                    if (isPinnedHome) R.string.menu_remove_from_target else R.string.menu_add_to_target,
                    homePinTargetLabel,
                ),
                gestureIndex = 6,
                onClick = {
                    onDismiss()
                    onToggleHomePin()
                },
            )
        }
        if (onHideApp != null) {
            ThemedContextMenuRow(
                icon = Icons.Outlined.VisibilityOff,
                label = stringResource(R.string.menu_hide_from_drawer),
                gestureIndex = 7,
                onClick = {
                    onDismiss()
                    onHideApp()
                },
            )
        }
        // Drawer folders don't touch the Home layout, so the Home layout lock doesn't hide this.
        if (onAddToFolder != null) {
            ThemedContextMenuRow(
                icon = Icons.Outlined.CreateNewFolder,
                label = stringResource(R.string.menu_add_to_drawer_folder),
                gestureIndex = 8,
                onClick = {
                    onDismiss()
                    onAddToFolder()
                },
            )
        }
        if (onRemoveFromFolder != null && !settings.lockDesktop) {
            ThemedContextMenuRow(
                icon = Icons.Outlined.FolderOpen,
                label = stringResource(R.string.menu_remove_from_folder),
                isDestructive = true,
                gestureIndex = 8,
                onClick = {
                    onDismiss()
                    onRemoveFromFolder()
                },
            )
        }

        // Lawnchair 16-dev Tier 3: Real Android App Shortcuts (e.g. "New tab", "Open dial pad")
        if (shortcuts.isNotEmpty()) {
            HorizontalDivider(
                color = contentColor.copy(alpha = 0.14f),
                modifier = Modifier.padding(horizontal = 14.dp, vertical = 4.dp),
            )
            shortcuts.forEach { shortcut ->
                AppShortcutMenuRow(
                    shortcut = shortcut,
                    onClick = {
                        onDismiss()
                        launchAppShortcut(context, shortcut)
                    },
                )
            }
        }

        // Tier 4: the app's notifications (opt-in; swipe a row away to dismiss it).
        NotificationPreviewSection(
            packageName = app.packageName,
            enabled = settings.notificationPreviews,
            contentColor = contentColor,
            onOpened = onDismiss,
        )
    }
}

/** Menus play their icon hints soon after opening, with a tighter ripple than the settings list. */
private const val MENU_GESTURE_DELAY_MS = 220
private const val MENU_GESTURE_STAGGER_MS = 70

@Composable
private fun Modifier.menuIconGesture(icon: ImageVector, index: Int): Modifier =
    iconGesture(IconGesture.forIcon(icon), index, firstDelayMs = MENU_GESTURE_DELAY_MS, staggerMs = MENU_GESTURE_STAGGER_MS)

@Composable
private fun AppShortcutMenuRow(
    shortcut: AppShortcutItem,
    onClick: () -> Unit,
) {
    val contentColor = LocalContentColor.current
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .clickable(onClick = onClick)
            .padding(horizontal = 16.dp, vertical = 10.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(12.dp),
    ) {
        Surface(
            shape = CircleShape,
            color = contentColor.copy(alpha = 0.12f),
            modifier = Modifier.size(28.dp),
        ) {
            Box(contentAlignment = Alignment.Center, modifier = Modifier.fillMaxSize()) {
                if (shortcut.icon != null) {
                    Image(
                        bitmap = shortcut.icon,
                        contentDescription = shortcut.label,
                        modifier = Modifier
                            .size(22.dp)
                            .clip(CircleShape),
                    )
                } else {
                    Icon(
                        imageVector = Icons.Default.Add,
                        contentDescription = null,
                        tint = contentColor,
                        modifier = Modifier.size(16.dp),
                    )
                }
            }
        }
        Text(
            text = shortcut.label,
            style = MaterialTheme.typography.bodyMedium,
            fontWeight = FontWeight.Medium,
            color = contentColor,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis,
        )
    }
}

/**
 * A sub-folder inside an open folder, placed after its apps. It keeps its own tap and swipe gestures
 * (cover mode launches its first app); long-press shows Open / Edit / Move out to Home.
 */
@Composable
private fun NestedFolderTile(
    child: HomeFolderEntry,
    parentId: String,
    /** Position in the parent's mixed list of apps and sub-folders (drop slot for drag & drop). */
    slotIndex: Int,
    visible: Boolean,
    canDrag: Boolean,
    appByPkg: Map<String, AppInfo>,
    settings: LauncherSettings,
    isLargeScreen: Boolean,
    dragState: HomeDragState,
    onOpen: (HomeFolderEntry) -> Unit,
    onLaunchApp: (String) -> Unit,
    onEdit: ((HomeFolderEntry) -> Unit)?,
    onMoveOut: ((HomeFolderEntry) -> Unit)?,
) {
    val haptics = LocalHapticFeedback.current
    val labelled = remember(settings) { settings.copy(showLabels = true) }
    var showMenu by remember(child.id) { mutableStateOf(false) }
    var bounds by remember(child.id) { mutableStateOf<Rect?>(null) }
    val runAction: (Int) -> Unit = { action ->
        runFolderAction(child, action, appByPkg, onOpenFolder = onOpen, onLaunchApp = onLaunchApp)
    }
    val isGhost = dragState.draggingFolderId == child.id
    DisposableEffect(slotIndex) {
        onDispose { dragState.folderPopupSlotBounds.remove(slotIndex) }
    }
    Box(
        modifier = Modifier
            .fillMaxWidth()
            .onGloballyPositioned {
                val rect = it.boundsInRoot()
                bounds = rect
                // Same slot registry as the app tiles, so apps and sub-folders can be dropped around it.
                if (visible && canDrag) dragState.folderPopupSlotBounds[slotIndex] = rect
            }
            .then(
                if (isGhost) {
                    Modifier
                        .graphicsLayer { alpha = 0.50f }
                        .dashedSilhouetteBorder(color = MaterialTheme.colorScheme.primary, cornerRadiusDp = 16.dp)
                } else {
                    Modifier
                },
            )
            .draggableFolderPointer(
                folder = child,
                inUnfolded = isLargeScreen,
                canDrag = canDrag,
                fromFolderId = parentId,
                dragHapticsEnabled = settings.dragHapticsEnabled,
                haptics = haptics,
                boundsLookup = { bounds },
                dragState = dragState,
                onTap = { runAction(child.tapAction) },
                onShowMenu = { showMenu = true },
                onSwipe = if (child.ownsSwipes) {
                    { up -> runAction(if (up) child.effectiveSwipeUp else child.swipeDownAction) }
                } else {
                    null
                },
            ),
    ) {
        HomeFolderTile(
            folder = child,
            appByPkg = appByPkg,
            iconSizeDp = settings.iconSizeDp,
            settings = labelled,
            onWallpaper = false,
            onClick = {},
            interactive = false,
        )
        ThemedContextMenu(
            expanded = showMenu,
            settings = settings,
            onDismiss = { showMenu = false },
            headerTitle = child.title.ifBlank { stringResource(R.string.label_folder_default) },
            headerSubtitle = stringResource(R.string.label_apps_count, child.packages.count { it in appByPkg }),
        ) {
            ThemedContextMenuRow(
                icon = Icons.Outlined.FolderOpen,
                label = stringResource(R.string.menu_open_folder),
                onClick = {
                    showMenu = false
                    onOpen(child)
                },
            )
            if (!settings.lockDesktop) {
                onEdit?.let { edit ->
                    ThemedContextMenuRow(
                        icon = Icons.Default.Edit,
                        label = stringResource(R.string.menu_edit_folder),
                        onClick = {
                            showMenu = false
                            edit(child)
                        },
                    )
                }
                onMoveOut?.let { moveOut ->
                    ThemedContextMenuRow(
                        icon = Icons.AutoMirrored.Outlined.KeyboardArrowLeft,
                        label = stringResource(R.string.menu_move_out_home),
                        onClick = {
                            showMenu = false
                            moveOut(child)
                        },
                    )
                }
            }
        }
    }
}

@Composable
private fun FolderContextDropdown(
    folder: HomeFolderEntry,
    expanded: Boolean,
    settings: LauncherSettings,
    onDismiss: () -> Unit,
    onOpenFolder: () -> Unit,
    onEditFolder: () -> Unit,
    onMovePage: (delta: Int) -> Unit,
    onDeleteFolder: () -> Unit,
) {
    ThemedContextMenu(
        expanded = expanded,
        settings = settings,
        onDismiss = onDismiss,
        headerTitle = folder.title.ifBlank { stringResource(R.string.label_folder_default) },
        headerSubtitle = stringResource(R.string.label_apps_count, folder.packages.size),
    ) {
        if (!settings.lockDesktop) {
            ThemedContextMenuRow(
                icon = Icons.Default.Edit,
                label = stringResource(R.string.menu_edit_folder),
                onClick = {
                    onDismiss()
                    onEditFolder()
                },
            )
            if (settings.allowMovableItems) {
                ThemedContextMenuRow(
                    icon = Icons.AutoMirrored.Outlined.KeyboardArrowRight,
                    label = stringResource(R.string.menu_move_next_page),
                    onClick = {
                        onDismiss()
                        onMovePage(+1)
                    },
                )
                if (folder.pageIndex > 0) {
                    ThemedContextMenuRow(
                        icon = Icons.AutoMirrored.Outlined.KeyboardArrowLeft,
                        label = stringResource(R.string.menu_move_prev_page),
                        onClick = {
                            onDismiss()
                            onMovePage(-1)
                        },
                    )
                }
            }
            ThemedContextMenuRow(
                icon = Icons.Outlined.DeleteOutline,
                label = stringResource(R.string.menu_remove_folder),
                isDestructive = true,
                onClick = {
                    onDismiss()
                    onDeleteFolder()
                },
            )
        } else {
            ThemedContextMenuRow(
                icon = Icons.Outlined.FolderOpen,
                label = stringResource(R.string.menu_open_folder),
                onClick = {
                    onDismiss()
                    onOpenFolder()
                },
            )
        }
    }
}

private fun Modifier.draggableTilePointer(
    packageName: String,
    fromDock: Boolean,
    inUnfolded: Boolean,
    canDrag: Boolean,
    dragHapticsEnabled: Boolean,
    haptics: HapticFeedback,
    boundsLookup: () -> Rect?,
    dragState: HomeDragState,
    onTap: () -> Unit,
    onShowMenu: () -> Unit,
    onDrop: (targetPkg: String?, toDock: Boolean) -> Unit,
    onDragStart: () -> Unit = {},
    fromFolderId: String? = null,
): Modifier = this.pointerInput(packageName, fromDock, inUnfolded, canDrag, fromFolderId) {
    val touchSlop = viewConfiguration.touchSlop
    val longPressMs = viewConfiguration.longPressTimeoutMillis
    awaitEachGesture {
        val down = awaitFirstDown(requireUnconsumed = false)
        val startPos = down.position
        val startTime = SystemClock.uptimeMillis()
        var longPressed = false

        while (true) {
            val remaining = (longPressMs - (SystemClock.uptimeMillis() - startTime)).coerceAtLeast(1L)
            val event = withTimeoutOrNull(remaining) {
                awaitPointerEvent()
            }
            if (event == null) {
                longPressed = true
                break
            }
            val change = event.changes.firstOrNull { it.id == down.id } ?: break
            if (!change.pressed) {
                if ((change.position - startPos).getDistance() <= touchSlop) {
                    change.consume()
                    onTap()
                }
                return@awaitEachGesture
            }
            if ((change.position - startPos).getDistance() > touchSlop) {
                return@awaitEachGesture
            }
        }

        if (!longPressed) return@awaitEachGesture

        dragState.lastItemLongPressMs = SystemClock.uptimeMillis()
        if (!canDrag) {
            if (dragHapticsEnabled) haptics.performHapticFeedback(HapticFeedbackType.LongPress)
            onShowMenu()
            return@awaitEachGesture
        }

        if (dragHapticsEnabled) {
            haptics.performHapticFeedback(HapticFeedbackType.LongPress)
        }

        while (true) {
            val event = awaitPointerEvent()
            val change = event.changes.firstOrNull { it.id == down.id } ?: break
            if (!change.pressed) {
                change.consume()
                dragState.lastItemLongPressMs = SystemClock.uptimeMillis()
                onShowMenu()
                return@awaitEachGesture
            }
            if ((change.position - startPos).getDistance() > touchSlop) {
                change.consume()
                dragState.lastItemLongPressMs = SystemClock.uptimeMillis()
                onDragStart()
                val itemBounds = boundsLookup()
                val startRoot = if (itemBounds != null) itemBounds.topLeft + change.position else change.position
                dragState.startDrag(
                    packageName = packageName,
                    fromDock = fromDock,
                    fromDrawer = false,
                    unfolded = inUnfolded,
                    startPosInRoot = startRoot,
                    fromFolderId = fromFolderId,
                )
                // Root pointerInput(Unit) in MainActivity now tracks & finalizes the drop across page flips.
                return@awaitEachGesture
            }
        }
    }
}
