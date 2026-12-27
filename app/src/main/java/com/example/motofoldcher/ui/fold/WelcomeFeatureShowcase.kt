package com.rafyvitto.MotoFoldcher.ui.fold

import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateDpAsState
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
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
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.offset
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
import androidx.compose.material.icons.filled.Check
import androidx.compose.material.icons.filled.DevicesFold
import androidx.compose.material.icons.filled.FolderCopy
import androidx.compose.material.icons.filled.Notifications
import androidx.compose.material.icons.filled.Pause
import androidx.compose.material.icons.filled.PlayArrow
import androidx.compose.material.icons.filled.Search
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
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.clipToBounds
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.PathEffect
import androidx.compose.ui.graphics.Shape
import androidx.compose.ui.graphics.TransformOrigin
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.semantics.CustomAccessibilityAction
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.customActions
import androidx.compose.ui.semantics.selected
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.IntOffset
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.rafyvitto.MotoFoldcher.ui.theme.ExpressiveHeroBadge
import com.rafyvitto.MotoFoldcher.ui.theme.M3ExpressiveMotion
import com.rafyvitto.MotoFoldcher.ui.theme.M3ExpressivePolygons
import com.rafyvitto.MotoFoldcher.ui.theme.rememberReducedMotion
import com.rafyvitto.MotoFoldcher.ui.theme.withTabularNumerals
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch
import kotlin.math.PI
import kotlin.math.cos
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
            chipLabel = "Glass & Frost",
            eyebrow = "DESIGN SYSTEMS",
            title = "Liquid Glass & M3 Frosted",
            description = "AGSL refractive rims that react as you tilt your phone, silky Haze 2 wallpaper blur, and tight-bounds widget glass.",
            badgeIcon = Icons.Default.BlurOn,
            badgeShape = M3ExpressivePolygons.Cookie9Sided,
            highlights = listOf("AGSL Refraction", "Haze 2 Blur", "Tilt Specular Rim"),
        ),
        if (isFoldableDevice) {
            WelcomeShowcaseFeature(
                id = WelcomeShowcaseFeatureId.FOLDABLE_OR_WIDGETS,
                chipLabel = "Foldable",
                eyebrow = "FOLDABLE ARCHITECTURE",
                title = "Dual-Pane & Hinge Blur",
                description = "Live hinge-angle projection clears smoothly as you unfold into Two Pages, Expand, Mirror, or Independent layouts.",
                badgeIcon = Icons.Default.DevicesFold,
                badgeShape = M3ExpressivePolygons.Sunny,
                highlights = listOf("Hinge Blur Unfold", "4 Unfolded Modes", "Merged Dock"),
            )
        } else {
            WelcomeShowcaseFeature(
                id = WelcomeShowcaseFeatureId.FOLDABLE_OR_WIDGETS,
                chipLabel = "Widgets",
                eyebrow = "WIDGET ENGINE",
                title = "Tight Glass & Live Resize",
                description = "Snap widgets anywhere, resize with non-crushing bounds, and frame compact clocks cleanly in glass.",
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
            description = "Keep gaps in your Home layout, nest folders inside folders, use 2×2 large folders, and peek notification previews.",
            badgeIcon = Icons.Default.FolderCopy,
            badgeShape = M3ExpressivePolygons.Clover4Leaf,
            highlights = listOf("Large 2×2 & Nested", "Notification Previews", "Free-Gap Snapping"),
        ),
        WelcomeShowcaseFeature(
            id = WelcomeShowcaseFeatureId.DRAWER_GLASS_SETTINGS,
            chipLabel = "Drawer & UI",
            eyebrow = "APP DRAWER & SETTINGS",
            title = "Categorized Drawer & Glass UI",
            description = "Filter apps by category chip, browse drawer folders with an auto-fading search pill, and style Settings on blurred wallpaper.",
            badgeIcon = Icons.Default.Apps,
            badgeShape = M3ExpressivePolygons.Cookie12Sided,
            highlights = listOf("Category Chips", "Drawer Folders", "Glass Settings"),
        ),
        WelcomeShowcaseFeature(
            id = WelcomeShowcaseFeatureId.PERSISTENT_TASKBAR,
            chipLabel = "Taskbar",
            eyebrow = "EXPERIMENTAL TASKBAR",
            title = "One UI-Style Floating Taskbar",
            description = "Pinned dock apps, live recent switches, and a blurred in-app drawer hover over open apps—auto-hidden on Home & Lock.",
            badgeIcon = Icons.Default.ViewCarousel,
            badgeShape = M3ExpressivePolygons.Gem,
            highlights = listOf("Live Recents", "Blurred In-App Drawer", "Lock & Cover Guard"),
        ),
        WelcomeShowcaseFeature(
            id = WelcomeShowcaseFeatureId.M3_EXPRESSIVE_MOTION,
            chipLabel = "M3 Expressive",
            eyebrow = "MATERIAL 3 1.5.0",
            title = "Expressive Controls & Physics",
            description = "Canonical 6-spring Spatial & Effects motion, RoundedPolygon badges, thick pill sliders, and morphing switches.",
            badgeIcon = Icons.Default.AutoAwesome,
            badgeShape = M3ExpressivePolygons.SoftBurst,
            highlights = listOf("6-Spring Physics", "Pill Sliders", "Connected Buttons"),
        ),
    )
}

/**
 * Interactive Material 3 Expressive feature tour card embedded in [WelcomeOnboardingScreen].
 * Auto-advances smoothly through all major launcher capabilities, supports swipe & chip jumps,
 * and pauses automatically when the user taps pause or interacts manually.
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

    // Shared 0..1 sawtooth phase for silky continuous Compose animations inside whichever page is visible
    val loopPhase = if (reducedMotion) {
        0.28f
    } else {
        val infiniteTransition = rememberInfiniteTransition(label = "WelcomeShowcaseClock")
        infiniteTransition.animateFloat(
            initialValue = 0f,
            targetValue = 1f,
            animationSpec = infiniteRepeatable(
                animation = tween(durationMillis = 3600, easing = LinearEasing),
                repeatMode = RepeatMode.Restart,
            ),
            label = "WelcomeShowcasePhase",
        ).value
    }

    val spatialSlowSpec = if (reducedMotion) snap<Float>() else MaterialTheme.motionScheme.slowSpatialSpec()
    val spatialDefaultSpec = if (reducedMotion) snap<Float>() else MaterialTheme.motionScheme.defaultSpatialSpec()
    val cornerChipSpec = if (reducedMotion) snap<Dp>() else MaterialTheme.motionScheme.fastSpatialSpec()
    val effectsSpec = MaterialTheme.motionScheme.fastEffectsSpec<Color>()
    val contentFadeSpec = MaterialTheme.motionScheme.fastEffectsSpec<Float>()

    // Auto-advance slides cleanly every ~4.0 seconds while autoPlay is on and user isn't dragging
    LaunchedEffect(reducedMotion, autoPlay, pagerState.currentPage, pagerState.isScrollInProgress, features.size) {
        if (reducedMotion || !autoPlay || pagerState.isScrollInProgress) return@LaunchedEffect
        delay(4000L)
        if (!pagerState.isScrollInProgress && autoPlay) {
            val next = (pagerState.currentPage + 1) % features.size
            pagerState.animateScrollToPage(next, animationSpec = spatialSlowSpec)
        }
    }

    val cs = MaterialTheme.colorScheme
    val activeFeature = features[pagerState.currentPage]

    Surface(
        shape = RoundedCornerShape(28.dp),
        color = cs.surfaceContainerLow,
        border = BorderStroke(1.dp, cs.outlineVariant.copy(alpha = 0.55f)),
        modifier = modifier.fillMaxWidth(),
    ) {
        Column(
            modifier = Modifier.padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp),
        ) {
            // Top bar: horizontal quick-jump M3E chips (48dp touch target) + pause/play toggle (48dp touch target)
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
                        val chipBg by animateColorAsState(
                            targetValue = if (isSelected) cs.primary else cs.surfaceContainerHigh,
                            animationSpec = effectsSpec,
                            label = "TourChipBg_$idx",
                        )
                        val chipFg by animateColorAsState(
                            targetValue = if (isSelected) cs.onPrimary else cs.onSurfaceVariant,
                            animationSpec = effectsSpec,
                            label = "TourChipFg_$idx",
                        )
                        val corner by animateDpAsState(
                            targetValue = if (isSelected) 16.dp else 10.dp,
                            animationSpec = cornerChipSpec,
                            label = "TourChipCorner_$idx",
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
                                shape = RoundedCornerShape(corner),
                                color = chipBg,
                                contentColor = chipFg,
                                modifier = Modifier.clip(RoundedCornerShape(corner)),
                            ) {
                                Text(
                                    text = feature.chipLabel,
                                    style = MaterialTheme.typography.labelMedium,
                                    fontWeight = if (isSelected) FontWeight.Bold else FontWeight.Medium,
                                    maxLines = 1,
                                    modifier = Modifier.padding(horizontal = 11.dp, vertical = 6.dp),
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

            // Animated M3 Expressive Render Stage inside HorizontalPager with screen-reader actions
            HorizontalPager(
                state = pagerState,
                modifier = Modifier
                    .fillMaxWidth()
                    .height(if (isLargeScreen) 236.dp else 214.dp)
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
                Surface(
                    shape = RoundedCornerShape(24.dp),
                    color = cs.surfaceContainerLowest,
                    border = BorderStroke(1.dp, cs.outlineVariant.copy(alpha = 0.45f)),
                    modifier = Modifier.fillMaxSize(),
                ) {
                    Box(
                        modifier = Modifier
                            .fillMaxSize()
                            .background(
                                Brush.linearGradient(
                                    colors = listOf(
                                        cs.primaryContainer.copy(alpha = 0.45f),
                                        cs.surfaceContainerLow,
                                        cs.tertiaryContainer.copy(alpha = 0.36f),
                                    ),
                                ),
                            ),
                        contentAlignment = Alignment.Center,
                    ) {
                        ShowcaseVisualStage(
                            featureId = feature.id,
                            isFoldableDevice = isFoldableDevice,
                            phase = loopPhase,
                        )
                    }
                }
            }

            // Active Feature Copy + Contrasting Polygon Hero Badge
            AnimatedContent(
                targetState = activeFeature,
                transitionSpec = {
                    fadeIn(contentFadeSpec) togetherWith fadeOut(contentFadeSpec)
                },
                label = "ShowcaseFeatureCopy",
            ) { feature ->
                Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(12.dp),
                    ) {
                        ExpressiveHeroBadge(
                            icon = feature.badgeIcon,
                            shape = feature.badgeShape,
                            size = 46.dp,
                            iconSize = 22.dp,
                            containerColor = cs.primaryContainer,
                            contentColor = cs.onPrimaryContainer,
                        )
                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                text = "${pagerState.currentPage + 1}/${features.size} • ${feature.eyebrow}",
                                style = MaterialTheme.typography.labelSmall.withTabularNumerals(),
                                fontFamily = FontFamily.Monospace,
                                fontWeight = FontWeight.Bold,
                                color = cs.primary,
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
                    )

                    FlowRow(
                        horizontalArrangement = Arrangement.spacedBy(6.dp),
                        verticalArrangement = Arrangement.spacedBy(6.dp),
                    ) {
                        feature.highlights.forEachIndexed { hIdx, label ->
                            Surface(
                                shape = CircleShape,
                                color = if (hIdx == 0) cs.secondaryContainer else cs.surfaceContainerHigh,
                                contentColor = if (hIdx == 0) cs.onSecondaryContainer else cs.onSurfaceVariant,
                            ) {
                                Text(
                                    text = label,
                                    style = MaterialTheme.typography.labelSmall,
                                    fontWeight = FontWeight.SemiBold,
                                    modifier = Modifier.padding(horizontal = 10.dp, vertical = 5.dp),
                                )
                            }
                        }
                    }
                }
            }

            // M3E ExpressivePageDot indicator row (visual state mirrored for TalkBack; quick-jump chips handle single-tap)
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .semantics(mergeDescendants = true) {
                        contentDescription = "Feature ${pagerState.currentPage + 1} of ${features.size}: ${activeFeature.title}"
                    },
                horizontalArrangement = Arrangement.Center,
                verticalAlignment = Alignment.CenterVertically,
            ) {
                repeat(features.size) { idx ->
                    ExpressivePageDot(
                        selected = pagerState.currentPage == idx,
                        activeColor = cs.primary,
                        inactiveColor = cs.outlineVariant,
                        activeWidthDp = 22.dp,
                        inactiveWidthDp = 7.dp,
                        dotHeightDp = 7.dp,
                    )
                }
            }
        }
    }
}

@Composable
private fun ShowcaseVisualStage(
    featureId: WelcomeShowcaseFeatureId,
    isFoldableDevice: Boolean,
    phase: Float,
) {
    when (featureId) {
        WelcomeShowcaseFeatureId.DESIGN_SYSTEMS -> DesignSystemsRender(phase)
        WelcomeShowcaseFeatureId.FOLDABLE_OR_WIDGETS -> {
            if (isFoldableDevice) FoldableHingeBlurRender(phase) else TightWidgetResizeRender(phase)
        }
        WelcomeShowcaseFeatureId.FOLDERS_FREE_GRID -> SupernovaFoldersRender(phase)
        WelcomeShowcaseFeatureId.DRAWER_GLASS_SETTINGS -> CategorizedDrawerRender(phase)
        WelcomeShowcaseFeatureId.PERSISTENT_TASKBAR -> PersistentTaskbarRender(phase)
        WelcomeShowcaseFeatureId.M3_EXPRESSIVE_MOTION -> M3ExpressiveControlsRender(phase)
    }
}

/** Smooth 0->1->0 ping-pong wave. */
private fun pingPong(phase: Float): Float = (0.5f - 0.5f * cos(phase * 2f * PI.toFloat()))

@Composable
private fun DesignSystemsRender(phase: Float) {
    val cs = MaterialTheme.colorScheme
    val sweep = pingPong(phase)
    val tiltX = sin(phase * 2f * PI.toFloat()) * 14f

    Row(
        modifier = Modifier
            .fillMaxSize()
            .padding(horizontal = 18.dp, vertical = 14.dp),
        horizontalArrangement = Arrangement.spacedBy(12.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        // Liquid Glass Card with sweeping specular corner sheen
        Box(
            modifier = Modifier
                .weight(1f)
                .fillMaxHeight()
                .clip(RoundedCornerShape(22.dp))
                .background(
                    Brush.linearGradient(
                        colors = listOf(
                            cs.primary.copy(alpha = 0.24f),
                            cs.tertiary.copy(alpha = 0.14f),
                        ),
                        start = Offset(sweep * 180f, 0f),
                        end = Offset(180f + sweep * 120f, 220f),
                    ),
                )
                .border(
                    width = 1.4.dp,
                    brush = Brush.linearGradient(
                        colors = listOf(
                            Color.White.copy(alpha = 0.78f),
                            Color.White.copy(alpha = 0.18f),
                            cs.primary.copy(alpha = 0.55f),
                        ),
                        start = Offset(tiltX * 3f, 0f),
                        end = Offset(160f + tiltX * 4f, 180f),
                    ),
                    shape = RoundedCornerShape(22.dp),
                )
                .padding(12.dp),
        ) {
            Column(
                modifier = Modifier.fillMaxSize(),
                verticalArrangement = Arrangement.SpaceBetween,
            ) {
                Surface(
                    shape = CircleShape,
                    color = cs.primaryContainer.copy(alpha = 0.85f),
                ) {
                    Text(
                        text = "Liquid Glass",
                        style = MaterialTheme.typography.labelSmall,
                        fontWeight = FontWeight.Bold,
                        color = cs.onPrimaryContainer,
                        modifier = Modifier.padding(horizontal = 9.dp, vertical = 4.dp),
                    )
                }
                // Mini clock pill inside tight glass cushion
                Surface(
                    shape = RoundedCornerShape(16.dp),
                    color = Color.White.copy(alpha = 0.16f),
                    border = BorderStroke(1.dp, Color.White.copy(alpha = 0.45f)),
                    modifier = Modifier.fillMaxWidth(),
                ) {
                    Row(
                        modifier = Modifier.padding(horizontal = 10.dp, vertical = 8.dp),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically,
                    ) {
                        Box(
                            modifier = Modifier
                                .clip(CircleShape)
                                .background(cs.primary)
                                .padding(horizontal = 8.dp, vertical = 3.dp),
                        ) {
                            Text("11:24", fontSize = 11.sp, fontWeight = FontWeight.Bold, color = cs.onPrimary)
                        }
                        Text("73°", fontSize = 12.sp, fontWeight = FontWeight.SemiBold, color = cs.onSurface)
                    }
                }
                // Glass Dock Pill
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(30.dp)
                        .clip(CircleShape)
                        .background(Color.White.copy(alpha = 0.18f))
                        .border(1.dp, Color.White.copy(alpha = 0.50f), CircleShape),
                ) {
                    Row(
                        modifier = Modifier.fillMaxSize(),
                        horizontalArrangement = Arrangement.SpaceEvenly,
                        verticalAlignment = Alignment.CenterVertically,
                    ) {
                        listOf(cs.primary, cs.secondary, cs.tertiary, cs.primaryContainer).forEach { c ->
                            Box(
                                modifier = Modifier
                                    .size(16.dp)
                                    .clip(RoundedCornerShape(5.dp))
                                    .background(c),
                            )
                        }
                    }
                }
            }
        }

        // Material 3 Frosted acrylic bevel card
        Box(
            modifier = Modifier
                .weight(1f)
                .fillMaxHeight()
                .clip(RoundedCornerShape(22.dp))
                .background(cs.surfaceContainerHigh.copy(alpha = 0.86f))
                .border(
                    width = 1.2.dp,
                    brush = Brush.verticalGradient(
                        listOf(
                            Color.White.copy(alpha = 0.65f),
                            cs.outlineVariant.copy(alpha = 0.30f),
                        ),
                    ),
                    shape = RoundedCornerShape(22.dp),
                )
                .padding(12.dp),
        ) {
            Column(
                modifier = Modifier.fillMaxSize(),
                verticalArrangement = Arrangement.SpaceBetween,
            ) {
                Surface(
                    shape = CircleShape,
                    color = cs.secondaryContainer,
                ) {
                    Text(
                        text = "M3 Frosted",
                        style = MaterialTheme.typography.labelSmall,
                        fontWeight = FontWeight.Bold,
                        color = cs.onSecondaryContainer,
                        modifier = Modifier.padding(horizontal = 9.dp, vertical = 4.dp),
                    )
                }
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                ) {
                    repeat(2) { idx ->
                        Surface(
                            shape = RoundedCornerShape(12.dp),
                            color = cs.surfaceContainerHighest.copy(alpha = 0.85f),
                            border = BorderStroke(0.8.dp, Color.White.copy(alpha = 0.32f)),
                            modifier = Modifier
                                .weight(1f)
                                .height(42.dp),
                        ) {
                            Box(contentAlignment = Alignment.Center) {
                                Box(
                                    modifier = Modifier
                                        .size(20.dp)
                                        .clip(if (idx == 0) M3ExpressivePolygons.Clover4Leaf else CircleShape)
                                        .background(if (idx == 0) cs.secondary else cs.tertiary),
                                )
                            }
                        }
                    }
                }
                // Frosted Search pill
                Surface(
                    shape = CircleShape,
                    color = cs.surfaceContainerHighest.copy(alpha = 0.90f),
                    border = BorderStroke(0.8.dp, Color.White.copy(alpha = 0.38f)),
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(30.dp),
                ) {
                    Row(
                        modifier = Modifier.padding(horizontal = 10.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(6.dp),
                    ) {
                        Icon(Icons.Default.Search, contentDescription = null, modifier = Modifier.size(14.dp), tint = cs.primary)
                        Text("Search Google", fontSize = 10.sp, color = cs.onSurfaceVariant)
                    }
                }
            }
        }
    }
}

@Composable
private fun FoldableHingeBlurRender(phase: Float) {
    val cs = MaterialTheme.colorScheme
    val unfold = pingPong(phase)
    val leftRotY = (1f - unfold) * 44f
    val rightRotY = (1f - unfold) * -44f
    val deg = (40 + unfold * 140).roundToInt()

    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(14.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.SpaceBetween,
    ) {
        Surface(
            shape = CircleShape,
            color = cs.primaryContainer,
        ) {
            Text(
                text = "Hinge Angle: $deg° • ${if (unfold > 0.72f) "Dual-Pane Spread" else "Hinge Blur"}",
                style = MaterialTheme.typography.labelSmall,
                fontWeight = FontWeight.Bold,
                color = cs.onPrimaryContainer,
                modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp),
            )
        }

        Row(
            modifier = Modifier
                .weight(1f)
                .padding(top = 8.dp),
            horizontalArrangement = Arrangement.Center,
            verticalAlignment = Alignment.CenterVertically,
        ) {
            // Left pane
            Box(
                modifier = Modifier
                    .width((82 + 24 * unfold).dp)
                    .fillMaxHeight()
                    .graphicsLayer {
                        rotationY = leftRotY
                        transformOrigin = TransformOrigin(1f, 0.5f)
                        cameraDistance = 12f * density
                    }
                    .clip(RoundedCornerShape(topStart = 18.dp, bottomStart = 18.dp, topEnd = 4.dp, bottomEnd = 4.dp))
                    .background(cs.surfaceContainerHigh)
                    .border(
                        1.dp,
                        cs.outlineVariant,
                        RoundedCornerShape(topStart = 18.dp, bottomStart = 18.dp, topEnd = 4.dp, bottomEnd = 4.dp),
                    )
                    .padding(10.dp),
            ) {
                Column(verticalArrangement = Arrangement.SpaceBetween, modifier = Modifier.fillMaxSize()) {
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(34.dp)
                            .clip(RoundedCornerShape(10.dp))
                            .background(cs.primary.copy(alpha = 0.25f)),
                    )
                    Row(horizontalArrangement = Arrangement.SpaceBetween, modifier = Modifier.fillMaxWidth()) {
                        repeat(3) { i ->
                            Box(
                                modifier = Modifier
                                    .size(18.dp)
                                    .clip(RoundedCornerShape(6.dp))
                                    .background(if (i == 0) cs.primary else if (i == 1) cs.secondary else cs.tertiary),
                            )
                        }
                    }
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(18.dp)
                            .clip(CircleShape)
                            .background(cs.primaryContainer),
                    )
                }
            }

            Box(
                modifier = Modifier
                    .width(3.dp)
                    .fillMaxHeight(0.92f)
                    .background(cs.outlineVariant.copy(alpha = 0.8f)),
            )

            // Opening right pane with crease shadow clearing as unfold -> 1
            Box(
                modifier = Modifier
                    .width((82 + 24 * unfold).dp)
                    .fillMaxHeight()
                    .graphicsLayer {
                        rotationY = rightRotY
                        transformOrigin = TransformOrigin(0f, 0.5f)
                        cameraDistance = 12f * density
                    }
                    .clip(RoundedCornerShape(topStart = 4.dp, bottomStart = 4.dp, topEnd = 18.dp, bottomEnd = 18.dp))
                    .background(cs.surfaceContainer)
                    .border(
                        1.dp,
                        cs.outlineVariant,
                        RoundedCornerShape(topStart = 4.dp, bottomStart = 4.dp, topEnd = 18.dp, bottomEnd = 18.dp),
                    ),
            ) {
                Column(
                    modifier = Modifier
                        .fillMaxSize()
                        .padding(10.dp),
                    verticalArrangement = Arrangement.SpaceBetween,
                ) {
                    Row(horizontalArrangement = Arrangement.SpaceBetween, modifier = Modifier.fillMaxWidth()) {
                        repeat(3) { i ->
                            Box(
                                modifier = Modifier
                                    .size(18.dp)
                                    .clip(CircleShape)
                                    .background(if (i == 0) cs.tertiary else cs.secondary),
                            )
                        }
                    }
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(42.dp)
                            .clip(RoundedCornerShape(10.dp))
                            .background(cs.tertiaryContainer.copy(alpha = 0.85f)),
                    )
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(18.dp)
                            .clip(CircleShape)
                            .background(cs.surfaceContainerHighest),
                    )
                }
                // Hinge crease dimming that clears cleanly at 180°
                Box(
                    modifier = Modifier
                        .fillMaxSize()
                        .background(
                            Brush.horizontalGradient(
                                listOf(
                                    Color.Black.copy(alpha = (1f - unfold) * 0.45f),
                                    Color.Transparent,
                                ),
                            ),
                        ),
                )
            }
        }
    }
}

@Composable
private fun TightWidgetResizeRender(phase: Float) {
    val cs = MaterialTheme.colorScheme
    val resize = pingPong(phase)
    val cardW = 148.dp + (resize * 76f).dp
    val cardH = 74.dp + (resize * 34f).dp

    Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
        Box(
            modifier = Modifier
                .size(width = cardW, height = cardH)
                .clip(RoundedCornerShape(22.dp))
                .background(cs.surfaceContainerHigh)
                .border(2.dp, cs.primary, RoundedCornerShape(22.dp))
                .padding(12.dp),
        ) {
            Column(
                modifier = Modifier.fillMaxSize(),
                verticalArrangement = Arrangement.SpaceBetween,
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    Text(
                        text = if (resize > 0.5f) "4 × 2 Span" else "2 × 1 Span",
                        style = MaterialTheme.typography.labelSmall,
                        fontWeight = FontWeight.Bold,
                        color = cs.primary,
                    )
                    Box(
                        modifier = Modifier
                            .size(10.dp)
                            .clip(CircleShape)
                            .background(cs.primary),
                    )
                }
                Box(
                    modifier = Modifier
                        .fillMaxWidth(0.72f)
                        .height(10.dp)
                        .clip(CircleShape)
                        .background(cs.secondaryContainer),
                )
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(14.dp)
                        .clip(CircleShape)
                        .background(cs.primaryContainer),
                )
            }
        }
    }
}

@Composable
private fun SupernovaFoldersRender(phase: Float) {
    val cs = MaterialTheme.colorScheme
    val folderOpen = ((phase - 0.32f) / 0.32f).coerceIn(0f, 1f) *
        (if (phase > 0.85f) (1f - (phase - 0.85f) / 0.15f) else 1f)
    val iconDrop = (phase / 0.30f).coerceIn(0f, 1f)
    val notifVis = ((phase - 0.58f) / 0.18f).coerceIn(0f, 1f) *
        (if (phase > 0.88f) (1f - (phase - 0.88f) / 0.12f) else 1f)

    Box(
        modifier = Modifier
            .fillMaxSize()
            .padding(horizontal = 24.dp, vertical = 14.dp),
    ) {
        // Left: Large 2x2 Folder + Free-gap cell with landing icon
        Row(
            modifier = Modifier.fillMaxSize(),
            horizontalArrangement = Arrangement.spacedBy(16.dp),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            // 2x2 Large Folder
            Surface(
                shape = RoundedCornerShape(22.dp),
                color = cs.surfaceContainerHigh,
                border = BorderStroke(1.dp, cs.outlineVariant.copy(alpha = 0.6f)),
                modifier = Modifier.size(108.dp),
            ) {
                Column(
                    modifier = Modifier.padding(10.dp),
                    verticalArrangement = Arrangement.spacedBy(8.dp),
                ) {
                    repeat(2) { r ->
                        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                            repeat(2) { c ->
                                Box(
                                    modifier = Modifier
                                        .size(40.dp)
                                        .clip(RoundedCornerShape(11.dp))
                                        .background(
                                            when (r * 2 + c) {
                                                0 -> cs.primary
                                                1 -> cs.secondary
                                                2 -> cs.tertiary
                                                else -> cs.primaryContainer
                                            },
                                        ),
                                )
                            }
                        }
                    }
                }
            }

            // Right side: Free-gap grid + dragging icon
            Column(
                modifier = Modifier.weight(1f),
                verticalArrangement = Arrangement.spacedBy(10.dp),
                horizontalAlignment = Alignment.CenterHorizontally,
            ) {
                Row(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                    // Empty dashed cell showing preserved gap
                    Box(
                        modifier = Modifier
                            .size(42.dp),
                    ) {
                        Canvas(modifier = Modifier.fillMaxSize()) {
                            drawRoundRect(
                                color = cs.primary.copy(alpha = 0.55f),
                                cornerRadius = CornerRadius(12.dp.toPx(), 12.dp.toPx()),
                                style = Stroke(
                                    width = 1.5.dp.toPx(),
                                    pathEffect = PathEffect.dashPathEffect(floatArrayOf(8f, 6f)),
                                ),
                            )
                        }
                    }
                    // Dropped icon snapping cleanly into place
                    Box(
                        modifier = Modifier
                            .size(42.dp)
                            .offset {
                                IntOffset(
                                    x = ((1f - iconDrop) * -36f).roundToInt(),
                                    y = ((1f - iconDrop) * -18f).roundToInt(),
                                )
                            }
                            .clip(RoundedCornerShape(12.dp))
                            .background(cs.tertiary),
                    )
                }

                // Notification preview pill popping up below
                Surface(
                    shape = RoundedCornerShape(16.dp),
                    color = cs.secondaryContainer,
                    border = BorderStroke(1.dp, cs.primary.copy(alpha = 0.35f)),
                    modifier = Modifier
                        .fillMaxWidth()
                        .alpha(notifVis)
                        .graphicsLayer {
                            translationY = (1f - notifVis) * 16f
                        },
                ) {
                    Row(
                        modifier = Modifier.padding(horizontal = 10.dp, vertical = 8.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                    ) {
                        Icon(
                            Icons.Default.Notifications,
                            contentDescription = null,
                            tint = cs.primary,
                            modifier = Modifier.size(16.dp),
                        )
                        Text(
                            text = "Notification Preview",
                            style = MaterialTheme.typography.labelSmall,
                            fontWeight = FontWeight.SemiBold,
                            color = cs.onSecondaryContainer,
                            maxLines = 1,
                        )
                    }
                }
            }
        }

        // Morphing Nested Folder overlay
        if (folderOpen > 0.05f) {
            Surface(
                shape = RoundedCornerShape(22.dp),
                color = cs.surfaceContainerHighest,
                tonalElevation = 6.dp,
                shadowElevation = 10.dp,
                border = BorderStroke(1.2.dp, cs.primary.copy(alpha = 0.5f)),
                modifier = Modifier
                    .align(Alignment.Center)
                    .width(196.dp)
                    .graphicsLayer {
                        val s = 0.55f + 0.45f * folderOpen
                        scaleX = s
                        scaleY = s
                        alpha = folderOpen
                    },
            ) {
                Column(
                    modifier = Modifier.padding(12.dp),
                    verticalArrangement = Arrangement.spacedBy(8.dp),
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically,
                    ) {
                        Text("Work", style = MaterialTheme.typography.labelLarge, fontWeight = FontWeight.Bold)
                        Surface(shape = CircleShape, color = cs.primaryContainer) {
                            Text(
                                "Nested",
                                style = MaterialTheme.typography.labelSmall,
                                color = cs.onPrimaryContainer,
                                modifier = Modifier.padding(horizontal = 7.dp, vertical = 2.dp),
                            )
                        }
                    }
                    Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                        // Mini nested folder icon
                        Surface(
                            shape = RoundedCornerShape(10.dp),
                            color = cs.surfaceContainerLow,
                            modifier = Modifier.size(36.dp),
                        ) {
                            Column(
                                modifier = Modifier.padding(5.dp),
                                verticalArrangement = Arrangement.spacedBy(3.dp),
                            ) {
                                Row(horizontalArrangement = Arrangement.spacedBy(3.dp)) {
                                    Box(Modifier.size(11.dp).clip(RoundedCornerShape(3.dp)).background(cs.primary))
                                    Box(Modifier.size(11.dp).clip(RoundedCornerShape(3.dp)).background(cs.secondary))
                                }
                                Row(horizontalArrangement = Arrangement.spacedBy(3.dp)) {
                                    Box(Modifier.size(11.dp).clip(RoundedCornerShape(3.dp)).background(cs.tertiary))
                                    Box(Modifier.size(11.dp).clip(RoundedCornerShape(3.dp)).background(cs.primaryContainer))
                                }
                            }
                        }
                        Box(Modifier.size(36.dp).clip(RoundedCornerShape(10.dp)).background(cs.primary))
                        Box(Modifier.size(36.dp).clip(RoundedCornerShape(10.dp)).background(cs.secondary))
                        Box(Modifier.size(36.dp).clip(RoundedCornerShape(10.dp)).background(cs.tertiary))
                    }
                }
            }
        }
    }
}

@Composable
private fun CategorizedDrawerRender(phase: Float) {
    val cs = MaterialTheme.colorScheme
    val activeChip = when {
        phase < 0.33f -> 0
        phase < 0.66f -> 1
        else -> 2
    }
    val chips = listOf("All Apps", "Games", "Social")
    val scrollY = pingPong(phase) * 32f
    val searchAlpha = 1f - pingPong(phase) * 0.55f

    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(horizontal = 20.dp, vertical = 12.dp),
        verticalArrangement = Arrangement.spacedBy(10.dp),
    ) {
        // Frosted auto-fading search pill
        Surface(
            shape = CircleShape,
            color = cs.surfaceContainerHigh.copy(alpha = searchAlpha),
            border = BorderStroke(1.dp, cs.outlineVariant.copy(alpha = 0.5f)),
            modifier = Modifier
                .fillMaxWidth()
                .height(34.dp)
                .alpha(0.55f + 0.45f * searchAlpha),
        ) {
            Row(
                modifier = Modifier.padding(horizontal = 12.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(8.dp),
            ) {
                Icon(Icons.Default.Search, contentDescription = null, modifier = Modifier.size(16.dp), tint = cs.primary)
                Text("Search apps...", style = MaterialTheme.typography.labelMedium, color = cs.onSurfaceVariant)
            }
        }

        // Pinned Category Chips
        Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
            chips.forEachIndexed { idx, label ->
                val sel = idx == activeChip
                Surface(
                    shape = CircleShape,
                    color = if (sel) cs.primary else cs.surfaceContainerHigh,
                    contentColor = if (sel) cs.onPrimary else cs.onSurfaceVariant,
                ) {
                    Text(
                        text = label,
                        style = MaterialTheme.typography.labelSmall,
                        fontWeight = FontWeight.Bold,
                        modifier = Modifier.padding(horizontal = 10.dp, vertical = 5.dp),
                    )
                }
            }
        }

        // Scrolling mini icon grid
        Box(
            modifier = Modifier
                .weight(1f)
                .fillMaxWidth()
                .clipToBounds(),
        ) {
            Column(
                modifier = Modifier.graphicsLayer { translationY = -scrollY },
                verticalArrangement = Arrangement.spacedBy(10.dp),
            ) {
                repeat(3) { r ->
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                    ) {
                        repeat(5) { c ->
                            val cIdx = (r * 5 + c + activeChip) % 3
                            val bg = when (cIdx) {
                                0 -> cs.primaryContainer
                                1 -> cs.secondaryContainer
                                else -> cs.tertiaryContainer
                            }
                            val fg = when (cIdx) {
                                0 -> cs.primary
                                1 -> cs.secondary
                                else -> cs.tertiary
                            }
                            Box(
                                modifier = Modifier
                                    .size(34.dp)
                                    .clip(RoundedCornerShape(10.dp))
                                    .background(bg),
                                contentAlignment = Alignment.Center,
                            ) {
                                Box(
                                    modifier = Modifier
                                        .size(14.dp)
                                        .clip(if (c == 0 && r == 0) RoundedCornerShape(4.dp) else CircleShape)
                                        .background(fg),
                                )
                            }
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun PersistentTaskbarRender(phase: Float) {
    val cs = MaterialTheme.colorScheme
    val barSlide = (phase / 0.25f).coerceIn(0f, 1f)
    val drawerPop = ((phase - 0.35f) / 0.25f).coerceIn(0f, 1f) *
        (if (phase > 0.85f) (1f - (phase - 0.85f) / 0.15f) else 1f)

    Box(
        modifier = Modifier
            .fillMaxSize()
            .padding(14.dp),
    ) {
        // Running app window mock
        Surface(
            shape = RoundedCornerShape(20.dp),
            color = cs.surfaceContainerHigh.copy(alpha = 0.72f),
            border = BorderStroke(1.dp, cs.outlineVariant.copy(alpha = 0.45f)),
            modifier = Modifier.fillMaxSize(),
        ) {
            Column(
                modifier = Modifier.padding(14.dp),
                verticalArrangement = Arrangement.spacedBy(8.dp),
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    Box(Modifier.width(96.dp).height(10.dp).clip(CircleShape).background(cs.primary.copy(alpha = 0.45f)))
                    Text("Open App", style = MaterialTheme.typography.labelSmall, color = cs.onSurfaceVariant)
                }
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(52.dp)
                        .clip(RoundedCornerShape(14.dp))
                        .background(cs.primaryContainer.copy(alpha = 0.45f)),
                )
            }
        }

        // Blurred in-app taskbar drawer card
        if (drawerPop > 0.04f) {
            Surface(
                shape = RoundedCornerShape(18.dp),
                color = cs.surfaceContainerHighest.copy(alpha = 0.96f),
                shadowElevation = 8.dp,
                border = BorderStroke(1.dp, cs.primary.copy(alpha = 0.4f)),
                modifier = Modifier
                    .align(Alignment.TopCenter)
                    .padding(top = 10.dp)
                    .fillMaxWidth(0.84f)
                    .height(106.dp)
                    .graphicsLayer {
                        alpha = drawerPop
                        val s = 0.84f + 0.16f * drawerPop
                        scaleX = s
                        scaleY = s
                        translationY = (1f - drawerPop) * 18f
                    },
            ) {
                Column(
                    modifier = Modifier.padding(12.dp),
                    verticalArrangement = Arrangement.SpaceBetween,
                ) {
                    Text(
                        "Floating App Drawer",
                        style = MaterialTheme.typography.labelMedium,
                        fontWeight = FontWeight.Bold,
                        color = cs.onSurface,
                    )
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                    ) {
                        listOf(cs.primary, cs.secondary, cs.tertiary, cs.primaryContainer, cs.secondaryContainer).forEach { col ->
                            Box(
                                modifier = Modifier
                                    .size(28.dp)
                                    .clip(RoundedCornerShape(9.dp))
                                    .background(col),
                            )
                        }
                    }
                }
            }
        }

        // Floating Taskbar Pill
        Surface(
            shape = CircleShape,
            color = cs.surfaceContainerHighest,
            tonalElevation = 6.dp,
            shadowElevation = 8.dp,
            border = BorderStroke(1.dp, Color.White.copy(alpha = 0.35f)),
            modifier = Modifier
                .align(Alignment.BottomCenter)
                .padding(bottom = 6.dp)
                .graphicsLayer {
                    translationY = (1f - barSlide) * 32f
                },
        ) {
            Row(
                modifier = Modifier.padding(horizontal = 12.dp, vertical = 7.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(8.dp),
            ) {
                Surface(
                    shape = RoundedCornerShape(8.dp),
                    color = cs.primaryContainer,
                    modifier = Modifier.size(24.dp),
                ) {
                    Box(contentAlignment = Alignment.Center) {
                        Icon(Icons.Default.Apps, contentDescription = null, modifier = Modifier.size(15.dp), tint = cs.onPrimaryContainer)
                    }
                }
                Box(Modifier.size(24.dp).clip(RoundedCornerShape(8.dp)).background(cs.primary))
                Box(Modifier.size(24.dp).clip(RoundedCornerShape(8.dp)).background(cs.secondary))
                Box(Modifier.width(1.dp).height(18.dp).background(cs.outlineVariant))
                Column(horizontalAlignment = Alignment.CenterHorizontally, verticalArrangement = Arrangement.spacedBy(2.dp)) {
                    Box(Modifier.size(22.dp).clip(RoundedCornerShape(7.dp)).background(cs.tertiary))
                    Box(Modifier.size(4.dp).clip(CircleShape).background(cs.primary))
                }
                Column(horizontalAlignment = Alignment.CenterHorizontally, verticalArrangement = Arrangement.spacedBy(2.dp)) {
                    Box(Modifier.size(22.dp).clip(RoundedCornerShape(7.dp)).background(cs.secondaryContainer))
                    Box(Modifier.size(4.dp).clip(CircleShape).background(cs.primary))
                }
            }
        }
    }
}

@Composable
private fun M3ExpressiveControlsRender(phase: Float) {
    val cs = MaterialTheme.colorScheme
    val wave = pingPong(phase)
    val switchOn = phase > 0.25f && phase < 0.78f
    val thumbOffset by animateDpAsState(
        targetValue = if (switchOn) 24.dp else 4.dp,
        animationSpec = M3ExpressiveMotion.fastSpatial(),
        label = "ShowcaseSwitchThumb",
    )
    val selectedSeg = when {
        phase < 0.34f -> 0
        phase < 0.67f -> 1
        else -> 2
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(horizontal = 20.dp, vertical = 14.dp),
        verticalArrangement = Arrangement.SpaceBetween,
    ) {
        // Row 1: Contrasting RoundedPolygon Hero Badges rotating smoothly
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically,
        ) {
            listOf(
                Triple(M3ExpressivePolygons.Cookie9Sided, cs.primaryContainer, cs.onPrimaryContainer),
                Triple(M3ExpressivePolygons.Clover4Leaf, cs.secondaryContainer, cs.onSecondaryContainer),
                Triple(M3ExpressivePolygons.Sunny, cs.tertiaryContainer, cs.onTertiaryContainer),
                Triple(M3ExpressivePolygons.SoftBurst, cs.primary, cs.onPrimary),
            ).forEachIndexed { i, (shape, bg, fg) ->
                val spin = phase * 360f * (if (i % 2 == 0) 0.25f else -0.25f)
                Box(
                    modifier = Modifier
                        .size(46.dp)
                        .graphicsLayer { rotationZ = spin }
                        .clip(shape)
                        .background(bg),
                    contentAlignment = Alignment.Center,
                ) {
                    Box(
                        modifier = Modifier
                            .size(10.dp)
                            .clip(CircleShape)
                            .background(fg),
                    )
                }
            }

            // Morphing ExpressiveSwitch
            Box(
                modifier = Modifier
                    .size(width = 50.dp, height = 30.dp)
                    .clip(CircleShape)
                    .background(if (switchOn) cs.primary else cs.surfaceContainerHighest)
                    .border(1.5.dp, if (switchOn) cs.primary else cs.outline, CircleShape),
                contentAlignment = Alignment.CenterStart,
            ) {
                Box(
                    modifier = Modifier
                        .offset { IntOffset(thumbOffset.roundToPx(), 0) }
                        .size(if (switchOn) 22.dp else 16.dp)
                        .clip(CircleShape)
                        .background(if (switchOn) cs.onPrimary else cs.outline),
                    contentAlignment = Alignment.Center,
                ) {
                    if (switchOn) {
                        Icon(Icons.Default.Check, contentDescription = null, tint = cs.primary, modifier = Modifier.size(14.dp))
                    }
                }
            }
        }

        // Row 2: 16dp Thick Pill ExpressiveSlider
        val sliderFrac = 0.22f + 0.62f * wave
        Canvas(
            modifier = Modifier
                .fillMaxWidth()
                .height(34.dp),
        ) {
            val trackH = 14.dp.toPx()
            val trackY = (size.height - trackH) / 2f
            val handleW = 4.dp.toPx()
            val handleH = 30.dp.toPx()
            val gap = 5.dp.toPx()
            val handleX = size.width * sliderFrac
            val cr = CornerRadius(trackH / 2f, trackH / 2f)

            val activeEnd = (handleX - handleW / 2f - gap).coerceAtLeast(0f)
            if (activeEnd > 2f) {
                drawRoundRect(cs.primary, Offset(0f, trackY), Size(activeEnd, trackH), cr)
            }
            val inStart = (handleX + handleW / 2f + gap).coerceAtMost(size.width)
            if (size.width - inStart > 2f) {
                drawRoundRect(cs.secondaryContainer, Offset(inStart, trackY), Size(size.width - inStart, trackH), cr)
            }
            drawRoundRect(
                color = cs.primary,
                topLeft = Offset(handleX - handleW / 2f, (size.height - handleH) / 2f),
                size = Size(handleW, handleH),
                cornerRadius = CornerRadius(handleW / 2f, handleW / 2f),
            )
        }

        // Row 3: Connected Button Group morphing segment corners
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(3.dp),
        ) {
            listOf("Spatial", "Spring", "Effects").forEachIndexed { idx, label ->
                val sel = idx == selectedSeg
                val weight by animateFloatAsState(
                    targetValue = if (sel) 1.24f else 1f,
                    animationSpec = M3ExpressiveMotion.fastSpatial(),
                    label = "ShowcaseSegW_$idx",
                )
                val segShape = RoundedCornerShape(
                    topStart = if (idx == 0 || sel) 20.dp else 8.dp,
                    bottomStart = if (idx == 0 || sel) 20.dp else 8.dp,
                    topEnd = if (idx == 2 || sel) 20.dp else 8.dp,
                    bottomEnd = if (idx == 2 || sel) 20.dp else 8.dp,
                )
                Surface(
                    shape = segShape,
                    color = if (sel) cs.primary else cs.surfaceContainerHigh,
                    contentColor = if (sel) cs.onPrimary else cs.onSurfaceVariant,
                    modifier = Modifier
                        .weight(weight)
                        .heightIn(min = 34.dp),
                ) {
                    Box(
                        contentAlignment = Alignment.Center,
                        modifier = Modifier.padding(horizontal = 6.dp, vertical = 4.dp),
                    ) {
                        Text(label, style = MaterialTheme.typography.labelMedium, fontWeight = FontWeight.Bold)
                    }
                }
            }
        }
    }
}
