package com.rafyvitto.MotoFoldcher.ui.fold

import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateDpAsState
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.snap
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxScope
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.pager.HorizontalPager
import androidx.compose.foundation.pager.rememberPagerState
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Apps
import androidx.compose.material.icons.filled.AutoAwesome
import androidx.compose.material.icons.filled.BlurOn
import androidx.compose.material.icons.filled.DevicesFold
import androidx.compose.material.icons.filled.FolderCopy
import androidx.compose.material.icons.filled.Pause
import androidx.compose.material.icons.filled.PlayArrow
import androidx.compose.material.icons.filled.ViewCarousel
import androidx.compose.material.icons.filled.Widgets
import androidx.compose.material3.ExperimentalMaterial3ExpressiveApi
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.minimumInteractiveComponentSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.Immutable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Rect
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.PathEffect
import androidx.compose.ui.graphics.PathFillType
import androidx.compose.ui.graphics.Shape
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.drawscope.clipPath
import androidx.compose.ui.graphics.lerp
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.semantics.CustomAccessibilityAction
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.customActions
import androidx.compose.ui.semantics.selected
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.rafyvitto.MotoFoldcher.ui.theme.AuroraPalette
import com.rafyvitto.MotoFoldcher.ui.theme.ExpressiveHeroBadge
import com.rafyvitto.MotoFoldcher.ui.theme.M3ExpressivePolygons
import com.rafyvitto.MotoFoldcher.ui.theme.rememberReducedMotion
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch
import kotlin.math.PI
import kotlin.math.cos
import kotlin.math.hypot
import kotlin.math.roundToInt
import kotlin.math.sin

internal enum class WelcomeShowcaseFeatureId {
    DESIGN_SYSTEMS,
    FOLDABLE_OR_WIDGETS,
    FOLDERS_FREE_GRID,
    DRAWER_GLASS_SETTINGS,
    PERSISTENT_TASKBAR,
    M3_EXPRESSIVE_MOTION,
}

@Immutable
internal data class WelcomeShowcaseFeature(
    val id: WelcomeShowcaseFeatureId,
    val chipLabel: String,
    val eyebrow: String,
    val title: String,
    val description: String,
    val badgeIcon: ImageVector,
    val badgeShape: Shape,
    val highlights: List<String>,
)

internal object WelcomeFeatureShowcaseCatalog {
    fun buildFeatures(isFoldableDevice: Boolean): List<WelcomeShowcaseFeature> = listOf(
        WelcomeShowcaseFeature(
            id = WelcomeShowcaseFeatureId.DESIGN_SYSTEMS,
            chipLabel = "Themes",
            eyebrow = "FIVE DESIGN SYSTEMS",
            title = "Aurora, Liquid Glass & Frost",
            description = "Switch effortlessly between Aurora Expressive orchid-to-cyan rims, AGSL refractive Liquid Glass, and Haze 2 Material 3 Frosted.",
            badgeIcon = Icons.Default.BlurOn,
            badgeShape = M3ExpressivePolygons.Cookie10Sided,
            highlights = listOf("Aurora Expressive", "AGSL Refraction", "Haze 2 Frosted"),
        ),
        if (isFoldableDevice) {
            WelcomeShowcaseFeature(
                id = WelcomeShowcaseFeatureId.FOLDABLE_OR_WIDGETS,
                chipLabel = "Foldable",
                eyebrow = "FOLDABLE ARCHITECTURE",
                title = "Unfold Reveals & Dual-Pane",
                description = "Silky hinge-paced Doors, Stretch, Curtain, Iris, Blinds & Hinge Blur reveals opening into Two Pages, Expand, Mirror, or Independent layouts.",
                badgeIcon = Icons.Default.DevicesFold,
                badgeShape = M3ExpressivePolygons.Sunny,
                highlights = listOf("10 Unfold Styles", "Speed Slider", "Dual-Pane Spread"),
            )
        } else {
            WelcomeShowcaseFeature(
                id = WelcomeShowcaseFeatureId.FOLDABLE_OR_WIDGETS,
                chipLabel = "Widgets",
                eyebrow = "WIDGET ENGINE",
                title = "Tight Glass & Live Resize",
                description = "Snap widgets anywhere, resize with non-crushing bounds, and frame compact clocks cleanly in glass or Aurora rims.",
                badgeIcon = Icons.Default.Widgets,
                badgeShape = M3ExpressivePolygons.Sunny,
                highlights = listOf("Tight 7dp Cushion", "Non-Crushing Resize", "Rounded Corners"),
            )
        },
        WelcomeShowcaseFeature(
            id = WelcomeShowcaseFeatureId.FOLDERS_FREE_GRID,
            chipLabel = "Folders",
            eyebrow = "WORKSPACE & FOLDERS",
            title = "Supernova Folders & Free Grid",
            description = "Keep gaps in your Home layout, morph 3×3 folders straight out of their icon, nest folders, and peek notification previews.",
            badgeIcon = Icons.Default.FolderCopy,
            badgeShape = M3ExpressivePolygons.Clover4Leaf,
            highlights = listOf("In-Place Morph", "Large 2×2 & Nested", "Free-Gap Grid"),
        ),
        WelcomeShowcaseFeature(
            id = WelcomeShowcaseFeatureId.DRAWER_GLASS_SETTINGS,
            chipLabel = "Drawer & UI",
            eyebrow = "APP DRAWER & SETTINGS",
            title = "Categorized Drawer & Glass UI",
            description = "Filter apps with expressive category pills, browse drawer folders with an auto-fading search bar, and style Settings on blurred wallpaper.",
            badgeIcon = Icons.Default.Apps,
            badgeShape = M3ExpressivePolygons.Cookie12Sided,
            highlights = listOf("Category Pills", "Drawer Folders", "Glass Settings"),
        ),
        WelcomeShowcaseFeature(
            id = WelcomeShowcaseFeatureId.PERSISTENT_TASKBAR,
            chipLabel = "Taskbar",
            eyebrow = "EXPERIMENTAL TASKBAR",
            title = "One UI-Style Floating Taskbar",
            description = "Pinned dock apps, live recent switches, and a blurred in-app drawer float cleanly over open apps—auto-hidden on Home & Lock.",
            badgeIcon = Icons.Default.ViewCarousel,
            badgeShape = M3ExpressivePolygons.Gem,
            highlights = listOf("Live Recents", "Blurred In-App Drawer", "Lock & Cover Guard"),
        ),
        WelcomeShowcaseFeature(
            id = WelcomeShowcaseFeatureId.M3_EXPRESSIVE_MOTION,
            chipLabel = "M3 Expressive",
            eyebrow = "MATERIAL 3 1.5.0",
            title = "Expressive Controls & Physics",
            description = "Canonical 6-spring Spatial & Effects motion, scalloped RoundedPolygon badges, raised segmented tracks, and pill sliders.",
            badgeIcon = Icons.Default.AutoAwesome,
            badgeShape = M3ExpressivePolygons.SoftBurst,
            highlights = listOf("6-Spring Physics", "Segmented Tracks", "Scalloped Shapes"),
        ),
    )
}

/**
 * Interactive Foldate-inspired studio showcase card embedded in [WelcomeOnboardingScreen].
 * Renders realistic mini-device animations on a quiet obsidian studio stage, supports swipe & pill
 * jumps, and respects reduced-motion preferences.
 */
@OptIn(ExperimentalLayoutApi::class, ExperimentalMaterial3ExpressiveApi::class)
@Composable
fun WelcomeFeatureShowcaseCard(
    isFoldableDevice: Boolean,
    modifier: Modifier = Modifier,
    isLargeScreen: Boolean = false,
) {
    val features = remember(isFoldableDevice) {
        WelcomeFeatureShowcaseCatalog.buildFeatures(isFoldableDevice)
    }
    val pagerState = rememberPagerState(initialPage = 0, pageCount = { features.size })
    val scope = rememberCoroutineScope()
    val reducedMotion = rememberReducedMotion()
    var autoPlay by remember(reducedMotion) { mutableStateOf(!reducedMotion) }

    // Longer 12s master clock so multi-style showcases (e.g. Doors -> Stretch -> Iris -> Blinds,
    // Aurora -> Glass -> Frosted) cycle cleanly without feeling rushed.
    val masterPhase = if (reducedMotion) {
        0.32f
    } else {
        val infiniteTransition = rememberInfiniteTransition(label = "WelcomeStudioClock")
        infiniteTransition.animateFloat(
            initialValue = 0f,
            targetValue = 1f,
            animationSpec = infiniteRepeatable(
                animation = tween(durationMillis = 12000, easing = LinearEasing),
                repeatMode = RepeatMode.Restart,
            ),
            label = "WelcomeStudioPhase",
        ).value
    }

    val spatialSlowSpec = if (reducedMotion) snap<Float>() else MaterialTheme.motionScheme.slowSpatialSpec()
    val spatialDefaultSpec = if (reducedMotion) snap<Float>() else MaterialTheme.motionScheme.defaultSpatialSpec()
    val effectsSpec = MaterialTheme.motionScheme.fastEffectsSpec<Color>()
    val contentFadeSpec = MaterialTheme.motionScheme.fastEffectsSpec<Float>()

    LaunchedEffect(reducedMotion, autoPlay, pagerState.currentPage, pagerState.isScrollInProgress, features.size) {
        if (reducedMotion || !autoPlay || pagerState.isScrollInProgress) return@LaunchedEffect
        delay(5600L)
        if (!pagerState.isScrollInProgress && autoPlay) {
            val next = (pagerState.currentPage + 1) % features.size
            pagerState.animateScrollToPage(next, animationSpec = spatialSlowSpec)
        }
    }

    val cs = MaterialTheme.colorScheme
    val activeFeature = features[pagerState.currentPage]

    Surface(
        shape = RoundedCornerShape(26.dp),
        color = cs.surfaceContainerLow,
        border = BorderStroke(1.dp, cs.outlineVariant.copy(alpha = 0.42f)),
        modifier = modifier.fillMaxWidth(),
    ) {
        Column(
            modifier = Modifier.padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(14.dp),
        ) {
            // Top bar: Foldate-style crisp pill tabs + pause/play toggle
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(8.dp),
            ) {
                Row(
                    modifier = Modifier
                        .weight(1f)
                        .horizontalScroll(rememberScrollState()),
                    horizontalArrangement = Arrangement.spacedBy(6.dp),
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    features.forEachIndexed { idx, feature ->
                        val isSelected = pagerState.currentPage == idx
                        val pillBg by animateColorAsState(
                            targetValue = if (isSelected) cs.primary else cs.surfaceContainerHigh,
                            animationSpec = effectsSpec,
                            label = "StudioPillBg_$idx",
                        )
                        val pillFg by animateColorAsState(
                            targetValue = if (isSelected) cs.onPrimary else cs.onSurfaceVariant,
                            animationSpec = effectsSpec,
                            label = "StudioPillFg_$idx",
                        )
                        Box(
                            modifier = Modifier
                                .minimumInteractiveComponentSize()
                                .semantics { selected = isSelected }
                                .clickable(
                                    role = Role.Tab,
                                    onClick = {
                                        autoPlay = false
                                        scope.launch {
                                            pagerState.animateScrollToPage(
                                                idx,
                                                animationSpec = spatialDefaultSpec,
                                            )
                                        }
                                    },
                                ),
                            contentAlignment = Alignment.Center,
                        ) {
                            Surface(
                                shape = CircleShape,
                                color = pillBg,
                                contentColor = pillFg,
                            ) {
                                Text(
                                    text = feature.chipLabel,
                                    style = MaterialTheme.typography.labelMedium,
                                    fontWeight = if (isSelected) FontWeight.Bold else FontWeight.SemiBold,
                                    maxLines = 1,
                                    modifier = Modifier.padding(horizontal = 13.dp, vertical = 7.dp),
                                )
                            }
                        }
                    }
                }

                IconButton(
                    onClick = { if (!reducedMotion) autoPlay = !autoPlay },
                    enabled = !reducedMotion,
                    modifier = Modifier.minimumInteractiveComponentSize(),
                ) {
                    Box(
                        modifier = Modifier
                            .size(34.dp)
                            .clip(CircleShape)
                            .background(cs.surfaceContainerHigh),
                        contentAlignment = Alignment.Center,
                    ) {
                        Icon(
                            imageVector = if (autoPlay && !reducedMotion) Icons.Default.Pause else Icons.Default.PlayArrow,
                            contentDescription = if (autoPlay && !reducedMotion) "Pause showcase" else "Play showcase",
                            tint = if (!reducedMotion) cs.primary else cs.onSurfaceVariant.copy(alpha = 0.38f),
                            modifier = Modifier.size(18.dp),
                        )
                    }
                }
            }

            // Studio-Grade Animated Render Stage (Foldate-inspired dark obsidian canvas)
            HorizontalPager(
                state = pagerState,
                modifier = Modifier
                    .fillMaxWidth()
                    .height(if (isLargeScreen) 276.dp else 244.dp)
                    .semantics {
                        customActions = listOf(
                            CustomAccessibilityAction("Previous feature") {
                                autoPlay = false
                                val prev = (pagerState.currentPage - 1 + features.size) % features.size
                                scope.launch { pagerState.animateScrollToPage(prev, animationSpec = spatialDefaultSpec) }
                                true
                            },
                            CustomAccessibilityAction("Next feature") {
                                autoPlay = false
                                val next = (pagerState.currentPage + 1) % features.size
                                scope.launch { pagerState.animateScrollToPage(next, animationSpec = spatialDefaultSpec) }
                                true
                            },
                        )
                    },
                pageSpacing = 12.dp,
            ) { page ->
                val feature = features[page]
                StudioStageFrame(accentPrimary = cs.primary, accentTertiary = cs.tertiary) {
                    ShowcaseVisualStage(
                        featureId = feature.id,
                        isFoldableDevice = isFoldableDevice,
                        masterPhase = masterPhase,
                    )
                }
            }

            // Clean Feature Caption + Highlight Pills
            AnimatedContent(
                targetState = activeFeature,
                transitionSpec = { fadeIn(contentFadeSpec) togetherWith fadeOut(contentFadeSpec) },
                label = "WelcomeStudioCaption",
            ) { feature ->
                Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(12.dp),
                    ) {
                        ExpressiveHeroBadge(
                            icon = feature.badgeIcon,
                            size = 44.dp,
                            iconSize = 21.dp,
                            shape = feature.badgeShape,
                            containerColor = cs.primary.copy(alpha = 0.16f),
                            contentColor = cs.primary,
                        )
                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                text = feature.eyebrow,
                                style = MaterialTheme.typography.labelSmall,
                                fontFamily = FontFamily.Monospace,
                                color = cs.primary,
                                fontWeight = FontWeight.Bold,
                                letterSpacing = 0.8.sp,
                            )
                            Text(
                                text = feature.title,
                                style = MaterialTheme.typography.titleMedium,
                                fontWeight = FontWeight.Bold,
                                color = cs.onSurface,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis,
                            )
                        }
                    }

                    Text(
                        text = feature.description,
                        style = MaterialTheme.typography.bodySmall,
                        color = cs.onSurfaceVariant,
                        lineHeight = 19.sp,
                    )

                    FlowRow(
                        horizontalArrangement = Arrangement.spacedBy(6.dp),
                        verticalArrangement = Arrangement.spacedBy(6.dp),
                    ) {
                        feature.highlights.forEach { tag ->
                            Surface(
                                shape = CircleShape,
                                color = cs.surfaceContainerHigh,
                            ) {
                                Text(
                                    text = tag,
                                    style = MaterialTheme.typography.labelSmall,
                                    fontWeight = FontWeight.SemiBold,
                                    color = cs.onSurfaceVariant,
                                    modifier = Modifier.padding(horizontal = 10.dp, vertical = 5.dp),
                                )
                            }
                        }
                    }
                }
            }

            // Bottom animated pill pager indicator
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.Center,
                verticalAlignment = Alignment.CenterVertically,
            ) {
                features.forEachIndexed { idx, _ ->
                    val selected = pagerState.currentPage == idx
                    val dotWidth by animateDpAsState(
                        targetValue = if (selected) 24.dp else 7.dp,
                        animationSpec = if (reducedMotion) snap() else MaterialTheme.motionScheme.fastSpatialSpec(),
                        label = "StudioDot_$idx",
                    )
                    val dotColor by animateColorAsState(
                        targetValue = if (selected) cs.primary else cs.outlineVariant,
                        animationSpec = effectsSpec,
                        label = "StudioDotColor_$idx",
                    )
                    Box(
                        modifier = Modifier
                            .padding(horizontal = 3.dp)
                            .height(7.dp)
                            .width(dotWidth)
                            .clip(CircleShape)
                            .background(dotColor)
                            .clickable {
                                autoPlay = false
                                scope.launch {
                                    pagerState.animateScrollToPage(idx, animationSpec = spatialDefaultSpec)
                                }
                            },
                    )
                }
            }
        }
    }
}

/**
 * Quiet dark-obsidian studio container modeled on Foldate's showcase cards, softly bloomed with the
 * active theme's primary/tertiary accents so every mini-device render pops with crisp contrast.
 */
@Composable
private fun StudioStageFrame(
    accentPrimary: Color,
    accentTertiary: Color,
    content: @Composable BoxScope.() -> Unit,
) {
    val stageShape = RoundedCornerShape(22.dp)
    Box(
        modifier = Modifier
            .fillMaxSize()
            .clip(stageShape)
            .background(Color(0xFF0A0B14))
            .background(
                Brush.radialGradient(
                    colors = listOf(accentPrimary.copy(alpha = 0.22f), Color.Transparent),
                    center = Offset(120f, 80f),
                    radius = 420f,
                ),
            )
            .background(
                Brush.radialGradient(
                    colors = listOf(accentTertiary.copy(alpha = 0.18f), Color.Transparent),
                    center = Offset(640f, 440f),
                    radius = 440f,
                ),
            )
            .border(1.dp, Color.White.copy(alpha = 0.10f), stageShape),
        content = content,
    )
}

@Composable
private fun ShowcaseVisualStage(
    featureId: WelcomeShowcaseFeatureId,
    isFoldableDevice: Boolean,
    masterPhase: Float,
) {
    val fastPhase = (masterPhase * 3f) % 1f
    when (featureId) {
        WelcomeShowcaseFeatureId.DESIGN_SYSTEMS -> DesignSystemsStudioRender(masterPhase)
        WelcomeShowcaseFeatureId.FOLDABLE_OR_WIDGETS -> {
            if (isFoldableDevice) {
                FoldableStudioUnfoldRender(masterPhase)
            } else {
                WidgetResizeStudioRender(fastPhase)
            }
        }
        WelcomeShowcaseFeatureId.FOLDERS_FREE_GRID -> SupernovaFolderStudioRender(fastPhase)
        WelcomeShowcaseFeatureId.DRAWER_GLASS_SETTINGS -> DrawerGlassStudioRender(fastPhase)
        WelcomeShowcaseFeatureId.PERSISTENT_TASKBAR -> TaskbarStudioRender(fastPhase)
        WelcomeShowcaseFeatureId.M3_EXPRESSIVE_MOTION -> ExpressiveControlsStudioRender(fastPhase)
    }
}

private fun pingPong(phase: Float): Float = (0.5f - 0.5f * cos(phase * 2f * PI.toFloat()))
private fun easeInOutCubic(t: Float): Float {
    val x = t.coerceIn(0f, 1f)
    return if (x < 0.5f) 4f * x * x * x else 1f - (-2f * x + 2f).let { it * it * it } / 2f
}

/**
 * Draws a rich, recognizable miniature Android launcher screen inside [rect] on a Compose Canvas:
 * abstract wallpaper bloom, status bar, weather/clock widget, colorful icon tiles with crisp
 * glyph details, search pill, dock, and optional dual-pane center hinge crease.
 */
private fun DrawScope.drawMiniLauncherScreen(
    rect: Rect,
    dualPane: Boolean,
    rimBrush: Brush? = null,
    surfaceTint: Color = Color(0xFF211A3A),
    surfaceAlpha: Float = 0.84f,
    highlightAccent: Color = AuroraPalette.OrchidSoft,
    secondaryAccent: Color = AuroraPalette.CyanSoft,
    cornerRadius: Float = rect.height * 0.085f,
    dimAlpha: Float = 0f,
    drawContentOverlay: (DrawScope.(Rect) -> Unit)? = null,
) {
    val screenPath = Path().apply {
        addRoundRect(
            androidx.compose.ui.geometry.RoundRect(
                rect = rect,
                cornerRadius = CornerRadius(cornerRadius, cornerRadius),
            ),
        )
    }

    // Outer subtle metallic bezel glow
    drawRoundRect(
        brush = Brush.linearGradient(
            listOf(Color.White.copy(alpha = 0.28f), Color.White.copy(alpha = 0.06f), secondaryAccent.copy(alpha = 0.25f)),
            start = rect.topLeft,
            end = rect.bottomRight,
        ),
        topLeft = Offset(rect.left - 2.5f, rect.top - 2.5f),
        size = Size(rect.width + 5f, rect.height + 5f),
        cornerRadius = CornerRadius(cornerRadius + 2.5f, cornerRadius + 2.5f),
    )

    clipPath(screenPath) {
        // Rich dark abstract wallpaper
        drawRect(
            brush = Brush.linearGradient(
                colors = listOf(Color(0xFF20133D), Color(0xFF121024), Color(0xFF0D2138)),
                start = rect.topLeft,
                end = rect.bottomRight,
            ),
            topLeft = rect.topLeft,
            size = rect.size,
        )
        drawCircle(
            brush = Brush.radialGradient(
                colors = listOf(highlightAccent.copy(alpha = 0.34f), Color.Transparent),
                center = Offset(rect.left + rect.width * 0.78f, rect.top + rect.height * 0.24f),
                radius = rect.width * 0.45f,
            ),
            radius = rect.width * 0.45f,
            center = Offset(rect.left + rect.width * 0.78f, rect.top + rect.height * 0.24f),
        )
        drawCircle(
            brush = Brush.radialGradient(
                colors = listOf(secondaryAccent.copy(alpha = 0.28f), Color.Transparent),
                center = Offset(rect.left + rect.width * 0.22f, rect.top + rect.height * 0.74f),
                radius = rect.width * 0.45f,
            ),
            radius = rect.width * 0.45f,
            center = Offset(rect.left + rect.width * 0.22f, rect.top + rect.height * 0.74f),
        )

        val padX = rect.width * (if (dualPane) 0.055f else 0.08f)
        val padTop = rect.height * 0.08f

        // Subtle status bar pills
        drawRoundRect(
            color = Color.White.copy(alpha = 0.55f),
            topLeft = Offset(rect.left + padX, rect.top + padTop * 0.45f),
            size = Size(rect.width * 0.11f, rect.height * 0.022f),
            cornerRadius = CornerRadius(4f, 4f),
        )
        drawRoundRect(
            color = Color.White.copy(alpha = 0.45f),
            topLeft = Offset(rect.right - padX - rect.width * 0.10f, rect.top + padTop * 0.45f),
            size = Size(rect.width * 0.10f, rect.height * 0.022f),
            cornerRadius = CornerRadius(4f, 4f),
        )

        val iconPalette = listOf(
            Color(0xFF7B61FF),
            Color(0xFF2CCCE4),
            Color(0xFFFF72D2),
            Color(0xFF4ADE80),
            Color(0xFFFBBF24),
            Color(0xFF60A5FA),
            Color(0xFFA78BFA),
            Color(0xFF38BDF8),
        )

        if (dualPane) {
            val midX = rect.left + rect.width * 0.5f
            val paneW = rect.width * 0.5f - padX * 1.45f

            // Left pane: Weather/Clock glass widget + 4 app icons
            val widgetRect = Rect(
                left = rect.left + padX,
                top = rect.top + padTop * 1.45f,
                right = rect.left + padX + paneW,
                bottom = rect.top + rect.height * 0.44f,
            )
            drawMiniGlassSurface(widgetRect, surfaceTint.copy(alpha = surfaceAlpha), rimBrush, widgetRect.height * 0.28f)
            // Clock pill & sun medallion inside widget
            drawCircle(
                color = highlightAccent,
                radius = widgetRect.height * 0.22f,
                center = Offset(widgetRect.left + widgetRect.height * 0.36f, widgetRect.center.y),
            )
            drawRoundRect(
                color = Color.White.copy(alpha = 0.90f),
                topLeft = Offset(widgetRect.left + widgetRect.height * 0.72f, widgetRect.top + widgetRect.height * 0.28f),
                size = Size(widgetRect.width * 0.38f, widgetRect.height * 0.20f),
                cornerRadius = CornerRadius(6f, 6f),
            )
            drawRoundRect(
                color = Color.White.copy(alpha = 0.45f),
                topLeft = Offset(widgetRect.left + widgetRect.height * 0.72f, widgetRect.top + widgetRect.height * 0.58f),
                size = Size(widgetRect.width * 0.28f, widgetRect.height * 0.13f),
                cornerRadius = CornerRadius(4f, 4f),
            )

            // Left pane 4x1 icons
            val iconSize = (paneW / 4.9f).coerceAtLeast(10f)
            val gapX = (paneW - iconSize * 4f) / 3f
            val row1Y = rect.top + rect.height * 0.53f
            val row2Y = row1Y + iconSize + rect.height * 0.07f
            for (c in 0 until 4) {
                val x = rect.left + padX + c * (iconSize + gapX)
                drawMiniAppTile(Offset(x, row1Y), iconSize, iconPalette[c], isFolder = c == 0)
            }
            // Right pane: 2 rows of 4 icons + search bar
            val rightStart = midX + padX * 0.45f
            for (r in 0 until 2) {
                val y = rect.top + padTop * 1.65f + r * (iconSize + rect.height * 0.085f)
                for (c in 0 until 4) {
                    val x = rightStart + c * (iconSize + gapX)
                    drawMiniAppTile(Offset(x, y), iconSize, iconPalette[(r * 4 + c) % iconPalette.size])
                }
            }
            val searchRect = Rect(
                left = rightStart,
                top = row2Y - rect.height * 0.02f,
                right = rightStart + paneW,
                bottom = row2Y + iconSize * 0.82f,
            )
            drawMiniGlassSurface(searchRect, surfaceTint.copy(alpha = surfaceAlpha), rimBrush, searchRect.height * 0.5f)
            drawCircle(
                color = secondaryAccent,
                radius = searchRect.height * 0.24f,
                center = Offset(searchRect.left + searchRect.height * 0.5f, searchRect.center.y),
            )

            // Center-bottom floating Dock across both halves
            val dockW = rect.width * 0.56f
            val dockH = rect.height * 0.145f
            val dockRect = Rect(
                left = midX - dockW * 0.5f,
                top = rect.bottom - dockH - rect.height * 0.055f,
                right = midX + dockW * 0.5f,
                bottom = rect.bottom - rect.height * 0.055f,
            )
            drawMiniGlassSurface(dockRect, surfaceTint.copy(alpha = surfaceAlpha), rimBrush, dockH * 0.5f)
            val dockIcon = dockH * 0.58f
            val dockStep = (dockRect.width - dockIcon * 5f) / 6f
            for (i in 0 until 5) {
                drawMiniAppTile(
                    Offset(dockRect.left + dockStep + i * (dockIcon + dockStep), dockRect.center.y - dockIcon * 0.5f),
                    dockIcon,
                    iconPalette[(i + 2) % iconPalette.size],
                )
            }

            // Center hinge crease subtle highlight
            drawLine(
                color = Color.Black.copy(alpha = 0.45f),
                start = Offset(midX, rect.top),
                end = Offset(midX, rect.bottom),
                strokeWidth = 2.2f,
            )
            drawLine(
                color = Color.White.copy(alpha = 0.12f),
                start = Offset(midX + 1.5f, rect.top),
                end = Offset(midX + 1.5f, rect.bottom),
                strokeWidth = 1f,
            )
        } else {
            val contentW = rect.width - padX * 2f
            // Widget card
            val widgetRect = Rect(
                left = rect.left + padX,
                top = rect.top + padTop * 1.5f,
                right = rect.right - padX,
                bottom = rect.top + rect.height * 0.37f,
            )
            drawMiniGlassSurface(widgetRect, surfaceTint.copy(alpha = surfaceAlpha), rimBrush, widgetRect.height * 0.28f)
            drawCircle(
                color = highlightAccent,
                radius = widgetRect.height * 0.22f,
                center = Offset(widgetRect.left + widgetRect.height * 0.36f, widgetRect.center.y),
            )
            drawRoundRect(
                color = Color.White.copy(alpha = 0.90f),
                topLeft = Offset(widgetRect.left + widgetRect.height * 0.72f, widgetRect.top + widgetRect.height * 0.26f),
                size = Size(widgetRect.width * 0.42f, widgetRect.height * 0.20f),
                cornerRadius = CornerRadius(6f, 6f),
            )
            drawRoundRect(
                color = Color.White.copy(alpha = 0.45f),
                topLeft = Offset(widgetRect.left + widgetRect.height * 0.72f, widgetRect.top + widgetRect.height * 0.56f),
                size = Size(widgetRect.width * 0.30f, widgetRect.height * 0.14f),
                cornerRadius = CornerRadius(4f, 4f),
            )

            // 2 rows of 4 icons
            val iconSize = (contentW / 4.8f).coerceAtLeast(10f)
            val gapX = (contentW - iconSize * 4f) / 3f
            for (r in 0 until 2) {
                val y = rect.top + rect.height * 0.44f + r * (iconSize + rect.height * 0.06f)
                for (c in 0 until 4) {
                    val x = rect.left + padX + c * (iconSize + gapX)
                    drawMiniAppTile(Offset(x, y), iconSize, iconPalette[(r * 4 + c) % iconPalette.size], isFolder = r == 0 && c == 0)
                }
            }

            // Bottom Dock pill
            val dockH = rect.height * 0.15f
            val dockRect = Rect(
                left = rect.left + padX,
                top = rect.bottom - dockH - rect.height * 0.055f,
                right = rect.right - padX,
                bottom = rect.bottom - rect.height * 0.055f,
            )
            drawMiniGlassSurface(dockRect, surfaceTint.copy(alpha = surfaceAlpha), rimBrush, dockH * 0.5f)
            val dockIcon = dockH * 0.58f
            val dockStep = (dockRect.width - dockIcon * 4f) / 5f
            for (i in 0 until 4) {
                drawMiniAppTile(
                    Offset(dockRect.left + dockStep + i * (dockIcon + dockStep), dockRect.center.y - dockIcon * 0.5f),
                    dockIcon,
                    iconPalette[(i + 1) % iconPalette.size],
                )
            }
        }

        if (dimAlpha > 0.01f) {
            drawRect(color = Color.Black.copy(alpha = dimAlpha), topLeft = rect.topLeft, size = rect.size)
        }

        drawContentOverlay?.invoke(this, rect)
    }
}

private fun DrawScope.drawMiniGlassSurface(
    rect: Rect,
    fillColor: Color,
    rimBrush: Brush?,
    radius: Float,
) {
    drawRoundRect(
        color = fillColor,
        topLeft = rect.topLeft,
        size = rect.size,
        cornerRadius = CornerRadius(radius, radius),
    )
    if (rimBrush != null) {
        drawRoundRect(
            brush = rimBrush,
            topLeft = rect.topLeft,
            size = rect.size,
            cornerRadius = CornerRadius(radius, radius),
            style = Stroke(width = 2.0f),
        )
    } else {
        drawRoundRect(
            color = Color.White.copy(alpha = 0.18f),
            topLeft = rect.topLeft,
            size = rect.size,
            cornerRadius = CornerRadius(radius, radius),
            style = Stroke(width = 1.2f),
        )
    }
}

private fun DrawScope.drawMiniAppTile(
    topLeft: Offset,
    sizePx: Float,
    tint: Color,
    isFolder: Boolean = false,
) {
    val r = sizePx * 0.28f
    drawRoundRect(
        color = tint.copy(alpha = if (isFolder) 0.34f else 0.92f),
        topLeft = topLeft,
        size = Size(sizePx, sizePx),
        cornerRadius = CornerRadius(r, r),
    )
    if (isFolder) {
        drawRoundRect(
            color = Color.White.copy(alpha = 0.35f),
            topLeft = topLeft,
            size = Size(sizePx, sizePx),
            cornerRadius = CornerRadius(r, r),
            style = Stroke(width = 1.2f),
        )
        val dot = sizePx * 0.26f
        val inset = sizePx * 0.18f
        val step = sizePx * 0.36f
        val miniColors = listOf(AuroraPalette.Orchid, AuroraPalette.CyanSoft, Color(0xFF818CF8), Color(0xFF4ADE80))
        for (idx in 0 until 4) {
            drawRoundRect(
                color = miniColors[idx],
                topLeft = Offset(topLeft.x + inset + (idx % 2) * step, topLeft.y + inset + (idx / 2) * step),
                size = Size(dot, dot),
                cornerRadius = CornerRadius(dot * 0.35f, dot * 0.35f),
            )
        }
    } else {
        // Subtle crisp white inner glyph pill so icons read as real apps
        drawCircle(
            color = Color.White.copy(alpha = 0.85f),
            radius = sizePx * 0.21f,
            center = Offset(topLeft.x + sizePx * 0.5f, topLeft.y + sizePx * 0.5f),
        )
    }
}

/**
 * Render 1: Five Design Systems studio showcase smoothly morphing a realistic mini-phone between
 * Aurora Expressive (orchid→cyan luminous rim), Liquid Glass (specular sweep), and M3 Frosted.
 */
@Composable
private fun DesignSystemsStudioRender(masterPhase: Float) {
    val styleCount = 3
    val scaled = masterPhase * styleCount
    val activeIdx = scaled.toInt().coerceIn(0, styleCount - 1)
    val localT = scaled - activeIdx
    val styleLabels = listOf("Aurora Expressive", "Liquid Glass", "M3 Frosted")

    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(horizontal = 16.dp, vertical = 12.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.SpaceBetween,
    ) {
        // Top Foldate-style active style strip
        Row(
            horizontalArrangement = Arrangement.spacedBy(6.dp),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            styleLabels.forEachIndexed { idx, label ->
                val active = idx == activeIdx
                Surface(
                    shape = CircleShape,
                    color = if (active) {
                        when (idx) {
                            0 -> AuroraPalette.OrchidSoft.copy(alpha = 0.26f)
                            1 -> Color.White.copy(alpha = 0.20f)
                            else -> AuroraPalette.CyanSoft.copy(alpha = 0.24f)
                        }
                    } else {
                        Color.White.copy(alpha = 0.06f)
                    },
                    border = if (active) BorderStroke(1.dp, Color.White.copy(alpha = 0.45f)) else null,
                ) {
                    Text(
                        text = label,
                        fontSize = 10.sp,
                        fontWeight = if (active) FontWeight.Bold else FontWeight.Medium,
                        color = if (active) Color.White else Color.White.copy(alpha = 0.55f),
                        modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp),
                    )
                }
            }
        }

        // Dual realistic mini-devices: Cover Phone + Compact Card reacting to active style
        Canvas(
            modifier = Modifier
                .fillMaxWidth()
                .weight(1f)
                .padding(top = 10.dp),
        ) {
            val w = size.width
            val h = size.height
            val sweepX = pingPong(localT) * w

            val (surfaceTint, surfaceAlpha, rimBrush, hiAccent, secAccent) = when (activeIdx) {
                0 -> StyleVisualSpec(
                    tint = Color(0xFF231A3E),
                    alpha = 0.88f,
                    rim = Brush.linearGradient(
                        listOf(AuroraPalette.Orchid, AuroraPalette.Iris, AuroraPalette.Cyan),
                        start = Offset(sweepX * 0.25f, 0f),
                        end = Offset(w, h),
                    ),
                    primary = AuroraPalette.OrchidSoft,
                    secondary = AuroraPalette.CyanSoft,
                )
                1 -> StyleVisualSpec(
                    tint = Color(0xFFFFFFFF),
                    alpha = 0.16f,
                    rim = Brush.linearGradient(
                        listOf(
                            Color.White.copy(alpha = 0.92f),
                            Color.White.copy(alpha = 0.20f),
                            AuroraPalette.Cyan.copy(alpha = 0.72f),
                        ),
                        start = Offset(sweepX * 0.6f, 0f),
                        end = Offset(sweepX * 0.6f + w * 0.45f, h),
                    ),
                    primary = Color(0xFF9CEBFF),
                    secondary = Color(0xFFE0C3FF),
                )
                else -> StyleVisualSpec(
                    tint = Color(0xFF2B2F40),
                    alpha = 0.74f,
                    rim = Brush.linearGradient(
                        listOf(Color.White.copy(alpha = 0.34f), Color.White.copy(alpha = 0.10f)),
                    ),
                    primary = Color(0xFFAFB8FF),
                    secondary = Color(0xFF72D8EB),
                )
            }

            // Main wide mini-launcher frame centered
            val devH = h * 0.94f
            val devW = (devH * 1.48f).coerceAtMost(w * 0.88f)
            val rect = Rect(
                left = (w - devW) * 0.5f,
                top = (h - devH) * 0.5f,
                right = (w + devW) * 0.5f,
                bottom = (h + devH) * 0.5f,
            )
            drawMiniLauncherScreen(
                rect = rect,
                dualPane = true,
                rimBrush = rimBrush,
                surfaceTint = surfaceTint,
                surfaceAlpha = surfaceAlpha,
                highlightAccent = hiAccent,
                secondaryAccent = secAccent,
            ) { inner ->
                // Subtle diagonal glass specular reflection band for Liquid Glass
                if (activeIdx == 1) {
                    val bandX = inner.left + (inner.width + inner.height) * localT - inner.height * 0.5f
                    drawLine(
                        brush = Brush.linearGradient(
                            listOf(Color.Transparent, Color.White.copy(alpha = 0.26f), Color.Transparent),
                            start = Offset(bandX - 40f, inner.top),
                            end = Offset(bandX + 40f, inner.bottom),
                        ),
                        start = Offset(bandX, inner.top - 20f),
                        end = Offset(bandX - inner.height * 0.45f, inner.bottom + 20f),
                        strokeWidth = inner.width * 0.16f,
                    )
                }
            }
        }
    }
}

private data class StyleVisualSpec(
    val tint: Color,
    val alpha: Float,
    val rim: Brush,
    val primary: Color,
    val secondary: Color,
)

/**
 * Render 2 (Foldables): Foldate-inspired unfold animation showcase!
 * Displays an animated hinge-angle arm diagram (30° → 90° → 180°), active animation pill cycling
 * through Doors, Stretch, Iris & Blinds, and a crisp unfolded dual-pane Home screen revealed by
 * the real geometric veil animation on Canvas.
 */
@Composable
private fun FoldableStudioUnfoldRender(masterPhase: Float) {
    val styles = listOf("Doors", "Stretch", "Iris", "Blinds")
    val scaled = masterPhase * styles.size
    val styleIdx = scaled.toInt().coerceIn(0, styles.size - 1)
    val localT = scaled - styleIdx
    // Smooth unfold ramp: 0..0.14 closed hold, 0.14..0.72 smooth unfold, 0.72..1.0 open admire
    val progress = when {
        localT < 0.12f -> 0f
        localT < 0.74f -> easeInOutCubic((localT - 0.12f) / 0.62f)
        else -> 1f
    }
    val hingeDeg = (30f + progress * 150f).roundToInt()

    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(horizontal = 16.dp, vertical = 12.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.SpaceBetween,
    ) {
        // Foldate-style Hinge Angle + Unfold Style header strip
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(8.dp),
            ) {
                // Live mini hinge arm diagram (just like Foldate's flow.png!)
                Canvas(modifier = Modifier.size(width = 34.dp, height = 20.dp)) {
                    val cx = size.width * 0.5f
                    val cy = size.height * 0.82f
                    val armLen = size.width * 0.42f
                    val rad = (hingeDeg.toFloat() * PI.toFloat() / 180f)
                    // Base left half lies flat
                    drawLine(
                        color = Color(0xFF8B95B8),
                        start = Offset(cx - armLen, cy),
                        end = Offset(cx, cy),
                        strokeWidth = 4.2f,
                        cap = StrokeCap.Round,
                    )
                    // Opening right half pivots by hingeDeg from left arm
                    val endX = cx - cos(rad) * armLen
                    val endY = cy - sin(rad) * armLen
                    drawLine(
                        color = AuroraPalette.CyanSoft,
                        start = Offset(cx, cy),
                        end = Offset(endX, endY),
                        strokeWidth = 4.2f,
                        cap = StrokeCap.Round,
                    )
                    drawCircle(color = Color.White, radius = 3.2f, center = Offset(cx, cy))
                }
                Text(
                    text = "${hingeDeg}°",
                    style = MaterialTheme.typography.labelMedium,
                    fontFamily = FontFamily.Monospace,
                    fontWeight = FontWeight.Bold,
                    color = Color.White,
                )
            }

            Row(horizontalArrangement = Arrangement.spacedBy(5.dp)) {
                styles.forEachIndexed { idx, name ->
                    val active = idx == styleIdx
                    Surface(
                        shape = CircleShape,
                        color = if (active) Color(0xFF3B4CE0) else Color.White.copy(alpha = 0.08f),
                    ) {
                        Text(
                            text = name,
                            fontSize = 10.sp,
                            fontWeight = if (active) FontWeight.Bold else FontWeight.Medium,
                            color = if (active) Color.White else Color.White.copy(alpha = 0.55f),
                            modifier = Modifier.padding(horizontal = 8.dp, vertical = 3.dp),
                        )
                    }
                }
            }
        }

        // Wide Dual-Pane Foldable Device with Live Foldate Veil Reveal
        Canvas(
            modifier = Modifier
                .fillMaxWidth()
                .weight(1f)
                .padding(top = 10.dp),
        ) {
            val w = size.width
            val h = size.height
            val devH = h * 0.94f
            val devW = (devH * 1.48f).coerceAtMost(w * 0.92f)
            val rect = Rect(
                left = (w - devW) * 0.5f,
                top = (h - devH) * 0.5f,
                right = (w + devW) * 0.5f,
                bottom = (h + devH) * 0.5f,
            )

            drawMiniLauncherScreen(
                rect = rect,
                dualPane = true,
                rimBrush = Brush.linearGradient(listOf(AuroraPalette.Orchid, AuroraPalette.Cyan)),
            ) { inner ->
                if (progress < 0.995f) {
                    val veilAlpha = (1f - ((progress - 0.84f) / 0.16f).coerceIn(0f, 1f)) * 0.94f
                    val veilBrush = Brush.linearGradient(
                        colors = listOf(
                            Color(0xFF2834B8).copy(alpha = veilAlpha),
                            Color(0xFF3F2378).copy(alpha = veilAlpha),
                            Color(0xFF0E6E82).copy(alpha = veilAlpha),
                        ),
                        start = inner.topLeft,
                        end = inner.bottomRight,
                    )
                    val glowColor = AuroraPalette.Cyan.copy(alpha = 0.80f * (1f - progress * 0.65f))

                    when (styleIdx) {
                        0 -> {
                            // DOORS: two glass halves parting cleanly from center crease
                            val halfW = inner.width * 0.5f
                            val panelW = halfW * (1f - progress)
                            if (panelW > 1f) {
                                drawRect(veilBrush, inner.topLeft, Size(panelW, inner.height))
                                drawRect(
                                    veilBrush,
                                    Offset(inner.right - panelW, inner.top),
                                    Size(panelW, inner.height),
                                )
                                drawLine(
                                    color = glowColor,
                                    start = Offset(inner.left + panelW, inner.top),
                                    end = Offset(inner.left + panelW, inner.bottom),
                                    strokeWidth = 2.6f,
                                )
                                drawLine(
                                    color = glowColor,
                                    start = Offset(inner.right - panelW, inner.top),
                                    end = Offset(inner.right - panelW, inner.bottom),
                                    strokeWidth = 2.6f,
                                )
                            }
                        }
                        1 -> {
                            // STRETCH: curved elastic lens parting from the center crease
                            val midX = inner.center.x
                            val openHalf = inner.width * 0.58f * progress
                            val bulge = inner.width * 0.22f * sin(progress * PI.toFloat())
                            val veilPath = Path().apply {
                                fillType = PathFillType.EvenOdd
                                addRect(inner)
                                moveTo(midX, inner.top)
                                cubicTo(
                                    midX - openHalf - bulge, inner.top + inner.height * 0.28f,
                                    midX - openHalf - bulge, inner.top + inner.height * 0.72f,
                                    midX, inner.bottom,
                                )
                                cubicTo(
                                    midX + openHalf + bulge, inner.top + inner.height * 0.72f,
                                    midX + openHalf + bulge, inner.top + inner.height * 0.28f,
                                    midX, inner.top,
                                )
                                close()
                            }
                            drawPath(veilPath, veilBrush)
                        }
                        2 -> {
                            // IRIS: luminous circular aperture opening from the center
                            val maxR = hypot(inner.width * 0.5f, inner.height * 0.5f) * 1.05f
                            val radius = maxR * progress
                            val holePath = Path().apply {
                                fillType = PathFillType.EvenOdd
                                addRect(inner)
                                addOval(
                                    Rect(
                                        left = inner.center.x - radius,
                                        top = inner.center.y - radius,
                                        right = inner.center.x + radius,
                                        bottom = inner.center.y + radius,
                                    ),
                                )
                            }
                            drawPath(holePath, veilBrush)
                            if (radius > 2f) {
                                drawCircle(
                                    color = glowColor,
                                    radius = radius,
                                    center = inner.center,
                                    style = Stroke(width = 2.4f),
                                )
                            }
                        }
                        else -> {
                            // BLINDS: 7 crisp louvers parting across the unfolded spread
                            val slats = 7
                            val slatW = inner.width / slats
                            for (i in 0 until slats) {
                                val distFromCenter = kotlin.math.abs((i + 0.5f) / slats - 0.5f) * 2f
                                val localOpen = ((progress * 1.35f) - distFromCenter * 0.35f).coerceIn(0f, 1f)
                                val wNow = slatW * (1f - localOpen)
                                if (wNow > 0.8f) {
                                    val x = inner.left + i * slatW + (slatW - wNow) * 0.5f
                                    drawRect(veilBrush, Offset(x, inner.top), Size(wNow, inner.height))
                                    drawLine(
                                        color = glowColor.copy(alpha = 0.45f),
                                        start = Offset(x, inner.top),
                                        end = Offset(x, inner.bottom),
                                        strokeWidth = 1.2f,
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

/** Render 2 (Standard Phones): Live non-crushing widget resize with crisp white circular handles. */
@Composable
private fun WidgetResizeStudioRender(phase: Float) {
    val expand = easeInOutCubic(pingPong(phase))
    Box(
        modifier = Modifier
            .fillMaxSize()
            .padding(14.dp),
        contentAlignment = Alignment.Center,
    ) {
        Canvas(modifier = Modifier.fillMaxSize()) {
            val devH = size.height * 0.96f
            val devW = (devH * 0.56f).coerceAtMost(size.width * 0.64f)
            val rect = Rect(
                left = (size.width - devW) * 0.5f,
                top = (size.height - devH) * 0.5f,
                right = (size.width + devW) * 0.5f,
                bottom = (size.height + devH) * 0.5f,
            )
            drawMiniLauncherScreen(rect = rect, dualPane = false) { inner ->
                val pad = inner.width * 0.08f
                val wRect = Rect(
                    left = inner.left + pad,
                    top = inner.top + inner.height * 0.12f,
                    right = inner.left + pad + (inner.width - pad * 2f) * (0.58f + 0.42f * expand),
                    bottom = inner.top + inner.height * (0.34f + 0.14f * expand),
                )
                drawMiniGlassSurface(
                    rect = wRect,
                    fillColor = Color(0xFF281F4A).copy(alpha = 0.94f),
                    rimBrush = Brush.linearGradient(listOf(AuroraPalette.Orchid, AuroraPalette.Cyan)),
                    radius = 14f,
                )
                // Crisp white circular resize handles (left/right/top/bottom midpoints)
                listOf(
                    Offset(wRect.center.x, wRect.top),
                    Offset(wRect.center.x, wRect.bottom),
                    Offset(wRect.left, wRect.center.y),
                    Offset(wRect.right, wRect.center.y),
                ).forEach { handle ->
                    drawCircle(color = Color.White, radius = 5.5f, center = handle)
                    drawCircle(color = Color(0xFF3B4CE0), radius = 2.5f, center = handle)
                }
            }
        }
    }
}

/** Render 3: Supernova folder morphing straight out of its 2×2 cover icon into an elevated 3×3 panel. */
@Composable
private fun SupernovaFolderStudioRender(phase: Float) {
    val open = easeInOutCubic(pingPong(phase))
    Box(
        modifier = Modifier
            .fillMaxSize()
            .padding(14.dp),
        contentAlignment = Alignment.Center,
    ) {
        Canvas(modifier = Modifier.fillMaxSize()) {
            val devH = size.height * 0.96f
            val devW = (devH * 0.58f).coerceAtMost(size.width * 0.66f)
            val rect = Rect(
                left = (size.width - devW) * 0.5f,
                top = (size.height - devH) * 0.5f,
                right = (size.width + devW) * 0.5f,
                bottom = (size.height + devH) * 0.5f,
            )

            drawMiniLauncherScreen(
                rect = rect,
                dualPane = false,
                dimAlpha = 0.45f * open,
            ) { inner ->
                val closedRect = Rect(
                    left = inner.left + inner.width * 0.08f,
                    top = inner.top + inner.height * 0.44f,
                    right = inner.left + inner.width * 0.27f,
                    bottom = inner.top + inner.height * 0.44f + inner.width * 0.19f,
                )
                val openW = inner.width * 0.80f
                val openRect = Rect(
                    left = inner.center.x - openW * 0.5f,
                    top = inner.center.y - openW * 0.56f,
                    right = inner.center.x + openW * 0.5f,
                    bottom = inner.center.y + openW * 0.56f,
                )
                val cur = Rect(
                    left = lerp(closedRect.left, openRect.left, open),
                    top = lerp(closedRect.top, openRect.top, open),
                    right = lerp(closedRect.right, openRect.right, open),
                    bottom = lerp(closedRect.bottom, openRect.bottom, open),
                )
                drawMiniGlassSurface(
                    rect = cur,
                    fillColor = Color(0xFF221B3E).copy(alpha = 0.92f),
                    rimBrush = Brush.linearGradient(listOf(AuroraPalette.Orchid, AuroraPalette.Cyan)),
                    radius = lerp(8f, 20f, open),
                )
                if (open > 0.18f) {
                    val gridPad = cur.width * 0.12f
                    val gridW = cur.width - gridPad * 2f
                    val tile = gridW / 3.5f
                    val gap = (gridW - tile * 3f) / 2f
                    val colors = listOf(
                        Color(0xFF7B61FF), Color(0xFF2CCCE4), Color(0xFFFF72D2),
                        Color(0xFF4ADE80), Color(0xFFFBBF24), Color(0xFF60A5FA),
                        Color(0xFFA78BFA), Color(0xFF38BDF8), Color(0xFFF472B6),
                    )
                    for (r in 0 until 3) {
                        for (c in 0 until 3) {
                            drawMiniAppTile(
                                Offset(cur.left + gridPad + c * (tile + gap), cur.top + gridPad + r * (tile + gap)),
                                tile,
                                colors[r * 3 + c].copy(alpha = ((open - 0.18f) / 0.82f).coerceIn(0f, 1f)),
                            )
                        }
                    }
                    // Bottom pill page dots
                    val dotY = cur.bottom - cur.height * 0.09f
                    drawRoundRect(
                        color = AuroraPalette.CyanSoft.copy(alpha = open),
                        topLeft = Offset(cur.center.x - 10f, dotY),
                        size = Size(14f, 4f),
                        cornerRadius = CornerRadius(4f, 4f),
                    )
                    drawCircle(
                        color = Color.White.copy(alpha = 0.35f * open),
                        radius = 2f,
                        center = Offset(cur.center.x + 10f, dotY + 2f),
                    )
                }
            }
        }
    }
}

/** Render 4: Categorized frosted App Drawer sheet gliding smoothly over blurred Home wallpaper. */
@Composable
private fun DrawerGlassStudioRender(phase: Float) {
    val lift = easeInOutCubic(pingPong(phase))
    Box(
        modifier = Modifier
            .fillMaxSize()
            .padding(14.dp),
        contentAlignment = Alignment.Center,
    ) {
        Canvas(modifier = Modifier.fillMaxSize()) {
            val devH = size.height * 0.96f
            val devW = (devH * 1.46f).coerceAtMost(size.width * 0.90f)
            val rect = Rect(
                left = (size.width - devW) * 0.5f,
                top = (size.height - devH) * 0.5f,
                right = (size.width + devW) * 0.5f,
                bottom = (size.height + devH) * 0.5f,
            )

            drawMiniLauncherScreen(rect = rect, dualPane = true, dimAlpha = 0.35f * lift) { inner ->
                val sheetTop = lerp(inner.bottom - inner.height * 0.14f, inner.top + inner.height * 0.14f, lift)
                val sheetRect = Rect(
                    left = inner.left + inner.width * 0.04f,
                    top = sheetTop,
                    right = inner.right - inner.width * 0.04f,
                    bottom = inner.bottom - inner.height * 0.04f,
                )
                drawMiniGlassSurface(
                    rect = sheetRect,
                    fillColor = Color(0xFF1A162D).copy(alpha = 0.94f),
                    rimBrush = Brush.linearGradient(listOf(AuroraPalette.Iris, AuroraPalette.CyanSoft)),
                    radius = 16f,
                )
                // Category chips row
                val chipY = sheetRect.top + 12f
                var chipX = sheetRect.left + 14f
                val chipWidths = listOf(34f, 44f, 42f, 46f)
                chipWidths.forEachIndexed { idx, cw ->
                    val active = idx == ((phase * 3f).toInt() % 3)
                    drawRoundRect(
                        color = if (active) AuroraPalette.OrchidSoft else Color.White.copy(alpha = 0.12f),
                        topLeft = Offset(chipX, chipY),
                        size = Size(cw, 11f),
                        cornerRadius = CornerRadius(6f, 6f),
                    )
                    chipX += cw + 8f
                }
                // Categorized 6x2 icon grid
                val gridPad = 14f
                val cols = 6
                val tile = ((sheetRect.width - gridPad * 2f) / 7.4f).coerceAtLeast(8f)
                val gap = (sheetRect.width - gridPad * 2f - tile * cols) / (cols - 1)
                val palette = listOf(
                    Color(0xFF7B61FF), Color(0xFF2CCCE4), Color(0xFFFF72D2),
                    Color(0xFF4ADE80), Color(0xFFFBBF24), Color(0xFF60A5FA),
                )
                for (r in 0 until 2) {
                    val y = chipY + 22f + r * (tile + 12f)
                    if (y + tile < sheetRect.bottom - 10f) {
                        for (c in 0 until cols) {
                            drawMiniAppTile(
                                Offset(sheetRect.left + gridPad + c * (tile + gap), y),
                                tile,
                                palette[(r * 3 + c) % palette.size],
                            )
                        }
                    }
                }
            }
        }
    }
}

/** Render 5: One UI-style floating Taskbar hovering over an open app with blurred drawer pop-up. */
@Composable
private fun TaskbarStudioRender(phase: Float) {
    val rise = easeInOutCubic(pingPong(phase))
    Box(
        modifier = Modifier
            .fillMaxSize()
            .padding(14.dp),
        contentAlignment = Alignment.Center,
    ) {
        Canvas(modifier = Modifier.fillMaxSize()) {
            val devH = size.height * 0.96f
            val devW = (devH * 1.48f).coerceAtMost(size.width * 0.90f)
            val rect = Rect(
                left = (size.width - devW) * 0.5f,
                top = (size.height - devH) * 0.5f,
                right = (size.width + devW) * 0.5f,
                bottom = (size.height + devH) * 0.5f,
            )

            // Draw an OPEN APP inside the unfolded device (not Home) so taskbar-over-apps is crystal clear!
            val cr = rect.height * 0.085f
            val clip = Path().apply {
                addRoundRect(androidx.compose.ui.geometry.RoundRect(rect, CornerRadius(cr, cr)))
            }
            drawRoundRect(
                color = Color.White.copy(alpha = 0.22f),
                topLeft = Offset(rect.left - 2f, rect.top - 2f),
                size = Size(rect.width + 4f, rect.height + 4f),
                cornerRadius = CornerRadius(cr + 2f, cr + 2f),
            )
            clipPath(clip) {
                drawRect(Color(0xFF141622), rect.topLeft, rect.size)
                // Simulated open browser/notes split-pane app chrome
                val pad = rect.width * 0.06f
                drawRoundRect(
                    color = Color(0xFF222536),
                    topLeft = Offset(rect.left + pad, rect.top + rect.height * 0.10f),
                    size = Size(rect.width * 0.36f, rect.height * 0.58f),
                    cornerRadius = CornerRadius(12f, 12f),
                )
                drawRoundRect(
                    color = Color(0xFF1E2232),
                    topLeft = Offset(rect.left + pad + rect.width * 0.40f, rect.top + rect.height * 0.10f),
                    size = Size(rect.width * 0.48f, rect.height * 0.58f),
                    cornerRadius = CornerRadius(12f, 12f),
                )
                // Simulated text lines inside open app
                for (i in 0 until 4) {
                    drawRoundRect(
                        color = Color.White.copy(alpha = if (i == 0) 0.35f else 0.14f),
                        topLeft = Offset(rect.left + pad + rect.width * 0.45f, rect.top + rect.height * (0.18f + i * 0.10f)),
                        size = Size(rect.width * (if (i == 0) 0.28f else 0.36f), 6f),
                        cornerRadius = CornerRadius(3f, 3f),
                    )
                }

                // Floating Aurora/Glass Taskbar pill gliding up at the bottom
                val barW = rect.width * 0.72f
                val barH = rect.height * 0.175f
                val barY = lerp(rect.bottom + 4f, rect.bottom - barH - rect.height * 0.06f, rise)
                val barRect = Rect(
                    left = rect.center.x - barW * 0.5f,
                    top = barY,
                    right = rect.center.x + barW * 0.5f,
                    bottom = barY + barH,
                )
                drawMiniGlassSurface(
                    rect = barRect,
                    fillColor = Color(0xFF221B3E).copy(alpha = 0.94f),
                    rimBrush = Brush.linearGradient(listOf(AuroraPalette.Orchid, AuroraPalette.Cyan)),
                    radius = barH * 0.5f,
                )
                val iconSz = barH * 0.56f
                val count = 6
                val step = (barRect.width - iconSz * count) / (count + 1)
                val palette = listOf(
                    AuroraPalette.OrchidSoft, Color(0xFF60A5FA), Color(0xFF4ADE80),
                    Color(0xFFFBBF24), Color(0xFFFF72D2), AuroraPalette.CyanSoft,
                )
                for (i in 0 until count) {
                    val x = barRect.left + step + i * (iconSz + step)
                    drawMiniAppTile(Offset(x, barRect.center.y - iconSz * 0.5f), iconSz, palette[i])
                    if (i == 4) {
                        // Active recent app indicator dot
                        drawCircle(
                            color = AuroraPalette.Cyan,
                            radius = 2.4f,
                            center = Offset(x + iconSz * 0.5f, barRect.bottom - 4f),
                        )
                    }
                }
            }
        }
    }
}

/** Render 6: Material 3 Expressive + Foldate living controls (scalloped polygons, segmented track, switch & slider). */
@Composable
private fun ExpressiveControlsStudioRender(phase: Float) {
    val cs = MaterialTheme.colorScheme
    val slide = pingPong(phase)
    val segIndex = ((phase * 3f).toInt() % 3)
    val switchOn = slide > 0.45f

    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(horizontal = 20.dp, vertical = 16.dp),
        verticalArrangement = Arrangement.SpaceBetween,
        horizontalAlignment = Alignment.CenterHorizontally,
    ) {
        // Row 1: Scalloped M3 Expressive Polygon Badges
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceEvenly,
            verticalAlignment = Alignment.CenterVertically,
        ) {
            listOf(
                Triple(M3ExpressivePolygons.Cookie10Sided, AuroraPalette.OrchidSoft, "Cookie"),
                Triple(M3ExpressivePolygons.Sunny, AuroraPalette.CyanSoft, "Sunny"),
                Triple(M3ExpressivePolygons.Clover4Leaf, AuroraPalette.Iris, "Clover"),
            ).forEachIndexed { idx, (shape, tint, label) ->
                val active = idx == segIndex
                Column(
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.spacedBy(5.dp),
                ) {
                    Box(
                        modifier = Modifier
                            .size(if (active) 54.dp else 46.dp)
                            .clip(shape)
                            .background(tint.copy(alpha = if (active) 0.92f else 0.25f)),
                        contentAlignment = Alignment.Center,
                    ) {
                        Icon(
                            imageVector = Icons.Default.AutoAwesome,
                            contentDescription = null,
                            tint = if (active) Color(0xFF170D2E) else tint,
                            modifier = Modifier.size(22.dp),
                        )
                    }
                    Text(
                        text = label,
                        fontSize = 10.sp,
                        fontWeight = if (active) FontWeight.Bold else FontWeight.Medium,
                        color = if (active) Color.White else Color.White.copy(alpha = 0.55f),
                    )
                }
            }
        }

        // Row 2: Foldate Raised Segmented Pill Track
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .clip(CircleShape)
                .background(Color(0xFF1C1E2B))
                .padding(4.dp),
        ) {
            listOf("System", "Dark", "Light").forEachIndexed { idx, label ->
                val on = idx == segIndex
                Box(
                    modifier = Modifier
                        .weight(1f)
                        .clip(CircleShape)
                        .background(if (on) Color(0xFF2F3347) else Color.Transparent)
                        .padding(vertical = 8.dp),
                    contentAlignment = Alignment.Center,
                ) {
                    Text(
                        text = label,
                        fontSize = 12.sp,
                        fontWeight = if (on) FontWeight.Bold else FontWeight.Medium,
                        color = if (on) Color.White else Color.White.copy(alpha = 0.55f),
                    )
                }
            }
        }

        // Row 3: Live Gradient Slider + Spring Switch Pill
        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(14.dp),
        ) {
            Canvas(
                modifier = Modifier
                    .weight(1f)
                    .height(22.dp),
            ) {
                val cy = size.height * 0.5f
                val fillW = size.width * (0.18f + 0.72f * slide)
                drawRoundRect(
                    color = Color(0xFF242738),
                    topLeft = Offset(0f, cy - 4f),
                    size = Size(size.width, 8f),
                    cornerRadius = CornerRadius(8f, 8f),
                )
                drawRoundRect(
                    brush = Brush.linearGradient(listOf(AuroraPalette.Orchid, AuroraPalette.Cyan)),
                    topLeft = Offset(0f, cy - 4f),
                    size = Size(fillW, 8f),
                    cornerRadius = CornerRadius(8f, 8f),
                )
                drawCircle(color = Color.White, radius = 9f, center = Offset(fillW, cy))
            }

            // Animated Switch Pill
            Box(
                modifier = Modifier
                    .width(48.dp)
                    .height(28.dp)
                    .clip(CircleShape)
                    .background(if (switchOn) cs.primary else Color(0xFF2A2D3D))
                    .padding(3.dp),
                contentAlignment = if (switchOn) Alignment.CenterEnd else Alignment.CenterStart,
            ) {
                Box(
                    modifier = Modifier
                        .size(22.dp)
                        .clip(CircleShape)
                        .background(if (switchOn) cs.onPrimary else Color(0xFF8C90A6)),
                )
            }
        }
    }
}

private fun lerp(start: Float, stop: Float, fraction: Float): Float =
    start + (stop - start) * fraction
