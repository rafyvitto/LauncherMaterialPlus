package com.rafyvitto.MotoFoldcher.ui.fold

import android.app.role.RoleManager
import android.content.Context
import android.content.Intent
import android.content.pm.PackageManager
import android.provider.Settings
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.annotation.StringRes
import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.slideInHorizontally
import androidx.compose.animation.slideOutHorizontally
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ColumnScope
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.systemBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.selection.selectable
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.automirrored.filled.ArrowForward
import androidx.compose.material.icons.filled.AutoAwesome
import androidx.compose.material.icons.filled.BlurLinear
import androidx.compose.material.icons.filled.BlurOn
import androidx.compose.material.icons.filled.Bolt
import androidx.compose.material.icons.filled.Check
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.DevicesFold
import androidx.compose.material.icons.filled.Home
import androidx.compose.material.icons.filled.Palette
import androidx.compose.material.icons.filled.Search
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.LifecycleEventObserver
import androidx.lifecycle.compose.LocalLifecycleOwner
import com.rafyvitto.MotoFoldcher.R
import com.rafyvitto.MotoFoldcher.fold.AppIconCache
import com.rafyvitto.MotoFoldcher.fold.AppInfo
import com.rafyvitto.MotoFoldcher.fold.FoldDrawerLayout
import com.rafyvitto.MotoFoldcher.fold.FoldHomeLayout
import com.rafyvitto.MotoFoldcher.fold.FoldScreenState
import com.rafyvitto.MotoFoldcher.fold.IconPackOption
import com.rafyvitto.MotoFoldcher.fold.IconShapeOption
import com.rafyvitto.MotoFoldcher.fold.InstalledIconPack
import com.rafyvitto.MotoFoldcher.fold.LauncherSettings
import com.rafyvitto.MotoFoldcher.fold.LauncherStyle
import com.rafyvitto.MotoFoldcher.fold.SearchBarPlacement
import com.rafyvitto.MotoFoldcher.fold.SearchBarProvider
import com.rafyvitto.MotoFoldcher.ui.theme.ExpressiveButton
import com.rafyvitto.MotoFoldcher.ui.theme.ExpressiveButtonSize
import com.rafyvitto.MotoFoldcher.ui.theme.ExpressiveButtonVariant
import com.rafyvitto.MotoFoldcher.ui.theme.ExpressiveHeroBadge
import com.rafyvitto.MotoFoldcher.ui.theme.M3ExpressiveMotion
import com.rafyvitto.MotoFoldcher.ui.theme.M3ExpressivePolygons

private enum class WelcomeStep(
    @StringRes val tagRes: Int,
    @StringRes val titleRes: Int,
    @StringRes val subtitleRes: Int,
) {
    FEATURE_TOUR(
        tagRes = R.string.welcome_tag_tour,
        titleRes = R.string.welcome_title_tour,
        subtitleRes = R.string.welcome_subtitle_tour,
    ),
    VISUAL_STYLE(
        tagRes = R.string.welcome_tag_style,
        titleRes = R.string.welcome_title_style,
        subtitleRes = R.string.welcome_subtitle_style,
    ),
    ICON_PACK(
        tagRes = R.string.welcome_tag_icons,
        titleRes = R.string.welcome_title_icons,
        subtitleRes = R.string.welcome_subtitle_icons,
    ),
    DRAWER_LAYOUT(
        tagRes = R.string.welcome_tag_drawer,
        titleRes = R.string.welcome_title_drawer,
        subtitleRes = R.string.welcome_subtitle_drawer_fold,
    ),
    FOLDABLE_HOME(
        tagRes = R.string.welcome_tag_home,
        titleRes = R.string.welcome_title_home_fold,
        subtitleRes = R.string.welcome_subtitle_home_fold,
    ),
    DEFAULT_LAUNCHER(
        tagRes = R.string.welcome_tag_default_home,
        titleRes = R.string.welcome_title_default_home,
        subtitleRes = R.string.welcome_subtitle_default_home,
    ),
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun WelcomeOnboardingScreen(
    settings: LauncherSettings,
    apps: List<AppInfo>,
    screenState: FoldScreenState,
    onUpdate: ((LauncherSettings) -> LauncherSettings) -> Unit,
    onComplete: () -> Unit,
    modifier: Modifier = Modifier,
    isFoldableDevice: Boolean = screenState.isDeviceFoldable,
) {
    var stepIndex by remember { mutableIntStateOf(0) }
    val steps = WelcomeStep.entries
    val currentStep = steps[stepIndex]
    val previewTime = if (isFoldableDevice) rememberFoldPreviewTime() else null
    val cs = MaterialTheme.colorScheme

    Surface(
        modifier = modifier.fillMaxSize(),
        color = cs.surface,
        contentColor = cs.onSurface,
    ) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .systemBarsPadding(),
            horizontalAlignment = Alignment.CenterHorizontally,
        ) {
            // Centered readable column (Foldate PageColumn discipline on wide unfolded screens)
            Column(
                modifier = Modifier
                    .weight(1f)
                    .widthIn(max = 720.dp)
                    .fillMaxWidth()
                    .padding(
                        horizontal = if (screenState.isLargeScreen) 28.dp else 20.dp,
                        vertical = 14.dp,
                    ),
            ) {
                // Quiet Foldate-style Step Eyebrow + Skip Pill
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                    ) {
                        Box(
                            modifier = Modifier
                                .size(28.dp)
                                .clip(RoundedCornerShape(9.dp))
                                .background(cs.primary.copy(alpha = 0.15f)),
                            contentAlignment = Alignment.Center,
                        ) {
                            Icon(
                                imageVector = if (isFoldableDevice) Icons.Default.DevicesFold else Icons.Default.AutoAwesome,
                                contentDescription = null,
                                tint = cs.primary,
                                modifier = Modifier.size(16.dp),
                            )
                        }
                        Text(
                            text = stringResource(
                                R.string.welcome_step_indicator,
                                stepIndex + 1,
                                steps.size,
                                stringResource(currentStep.tagRes),
                            ).uppercase(),
                            style = MaterialTheme.typography.labelSmall,
                            fontFamily = FontFamily.Monospace,
                            fontWeight = FontWeight.Bold,
                            letterSpacing = 0.8.sp,
                            color = cs.primary,
                        )
                    }

                    TextButton(onClick = onComplete) {
                        Text(
                            text = stringResource(R.string.action_skip),
                            style = MaterialTheme.typography.labelLarge,
                            fontWeight = FontWeight.SemiBold,
                            color = cs.onSurfaceVariant,
                        )
                    }
                }

                Spacer(modifier = Modifier.height(10.dp))

                // 6-Segment Pill Step Progress Track
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(6.dp),
                ) {
                    steps.forEachIndexed { idx, _ ->
                        val reached = idx <= stepIndex
                        val pillColor by animateColorAsState(
                            targetValue = if (reached) cs.primary else cs.surfaceContainerHighest,
                            animationSpec = tween(220),
                            label = "WelcomeStepPill_$idx",
                        )
                        Box(
                            modifier = Modifier
                                .weight(1f)
                                .height(4.dp)
                                .clip(CircleShape)
                                .background(pillColor),
                        )
                    }
                }

                Spacer(modifier = Modifier.height(18.dp))

                val stepTitle = stringResource(
                    when {
                        !isFoldableDevice && currentStep == WelcomeStep.FOLDABLE_HOME -> R.string.welcome_title_home_phone
                        else -> currentStep.titleRes
                    },
                )
                val stepSubtitle = stringResource(
                    when {
                        !isFoldableDevice && currentStep == WelcomeStep.DRAWER_LAYOUT -> R.string.welcome_subtitle_drawer_phone
                        !isFoldableDevice && currentStep == WelcomeStep.FOLDABLE_HOME -> R.string.welcome_subtitle_home_phone
                        else -> currentStep.subtitleRes
                    },
                )
                Text(
                    text = stepTitle,
                    style = MaterialTheme.typography.headlineMedium,
                    fontSize = 28.sp,
                    lineHeight = 33.sp,
                    letterSpacing = (-0.5).sp,
                    fontWeight = FontWeight.Bold,
                    color = cs.onSurface,
                )
                Spacer(modifier = Modifier.height(5.dp))
                Text(
                    text = stepSubtitle,
                    style = MaterialTheme.typography.bodyMedium,
                    color = cs.onSurfaceVariant,
                )
                Spacer(modifier = Modifier.height(18.dp))

                AnimatedContent(
                    targetState = currentStep,
                    transitionSpec = {
                        val forward = targetState.ordinal >= initialState.ordinal
                        val slideIn = slideInHorizontally(
                            animationSpec = M3ExpressiveMotion.defaultSpatial(),
                        ) { fullWidth -> if (forward) fullWidth / 4 else -fullWidth / 4 }
                        val slideOut = slideOutHorizontally(
                            animationSpec = M3ExpressiveMotion.fastSpatial(),
                        ) { fullWidth -> if (forward) -fullWidth / 4 else fullWidth / 4 }
                        (slideIn + fadeIn(animationSpec = M3ExpressiveMotion.defaultEffects()))
                            .togetherWith(slideOut + fadeOut(animationSpec = M3ExpressiveMotion.fastEffects()))
                    },
                    label = "WelcomeStepContent",
                    modifier = Modifier.weight(1f),
                ) { step ->
                    Column(
                        modifier = Modifier
                            .fillMaxSize()
                            .verticalScroll(rememberScrollState()),
                        verticalArrangement = Arrangement.spacedBy(16.dp),
                    ) {
                        when (step) {
                            WelcomeStep.FEATURE_TOUR -> {
                                WelcomeFeatureShowcaseCard(
                                    isFoldableDevice = isFoldableDevice,
                                    isLargeScreen = screenState.isLargeScreen,
                                )
                            }

                            WelcomeStep.VISUAL_STYLE -> WelcomeStyleStep(settings = settings, onUpdate = onUpdate)

                            WelcomeStep.ICON_PACK -> WelcomeIconPackStep(
                                settings = settings,
                                apps = apps,
                                onUpdate = onUpdate,
                            )

                            WelcomeStep.DRAWER_LAYOUT -> {
                                if (isFoldableDevice && previewTime != null) {
                                    WelcomeSectionCard(title = stringResource(R.string.welcome_unfolded_drawer_layout)) {
                                        Box(modifier = Modifier.padding(14.dp)) {
                                            FoldOptionGridPicker(
                                                title = "",
                                                options = FoldDrawerLayout.entries,
                                                selected = settings.drawerLayout,
                                                previewAnimation = null,
                                                previewTime = previewTime,
                                                onSelect = { selected -> onUpdate { it.copy(drawerLayout = selected) } },
                                            )
                                        }
                                    }
                                }

                                WelcomeSectionCard {
                                    Box(modifier = Modifier.padding(horizontal = 16.dp, vertical = 12.dp)) {
                                        SwitchPreferenceRow(
                                            title = stringResource(R.string.welcome_bottom_search_bar),
                                            subtitle = stringResource(R.string.welcome_bottom_search_bar_desc),
                                            checked = settings.drawerSearchAtBottom,
                                            onCheckedChange = { checked ->
                                                onUpdate { it.copy(drawerSearchAtBottom = checked) }
                                            },
                                        )
                                    }
                                    HorizontalDivider(
                                        modifier = Modifier.padding(start = 16.dp),
                                        color = cs.outlineVariant.copy(alpha = 0.5f),
                                    )
                                    Box(modifier = Modifier.padding(horizontal = 16.dp, vertical = 12.dp)) {
                                        SwitchPreferenceRow(
                                            title = stringResource(R.string.welcome_app_suggestions),
                                            subtitle = stringResource(R.string.welcome_app_suggestions_desc),
                                            checked = settings.drawerShowSuggestions,
                                            onCheckedChange = { checked ->
                                                onUpdate { it.copy(drawerShowSuggestions = checked) }
                                            },
                                        )
                                    }
                                }
                            }

                            WelcomeStep.FOLDABLE_HOME -> {
                                if (isFoldableDevice && previewTime != null) {
                                    WelcomeSectionCard(title = stringResource(R.string.welcome_unfolded_home_layout)) {
                                        Box(modifier = Modifier.padding(14.dp)) {
                                            FoldOptionGridPicker(
                                                title = "",
                                                options = FoldHomeLayout.entries,
                                                selected = settings.homeLayout,
                                                previewAnimation = settings.transitionStyle,
                                                previewTime = previewTime,
                                                onSelect = { selected -> onUpdate { it.withHomeLayout(selected) } },
                                            )
                                        }
                                    }
                                }

                                WelcomeSectionCard(title = stringResource(R.string.welcome_search_provider)) {
                                    SearchBarProvider.entries.forEachIndexed { idx, provider ->
                                        if (idx > 0) {
                                            HorizontalDivider(
                                                modifier = Modifier.padding(start = 62.dp),
                                                color = cs.outlineVariant.copy(alpha = 0.45f),
                                            )
                                        }
                                        WelcomeGroupedOptionRow(
                                            title = provider.label,
                                            subtitle = provider.subtitle,
                                            icon = Icons.Default.Search,
                                            selected = settings.searchBarProvider == provider,
                                            onClick = {
                                                onUpdate {
                                                    it.copy(
                                                        showSearchBar = true,
                                                        searchBarProvider = provider,
                                                    )
                                                }
                                            },
                                        )
                                    }
                                }

                                WelcomeSectionCard(title = stringResource(R.string.welcome_search_placement)) {
                                    Box(modifier = Modifier.padding(14.dp)) {
                                        WelcomeSegmentedTrack(
                                            options = SearchBarPlacement.entries,
                                            selected = settings.searchBarPlacement,
                                            label = { placement ->
                                                stringResource(
                                                    when (placement) {
                                                        SearchBarPlacement.ABOVE_DOCK -> R.string.welcome_placement_above_dock
                                                        SearchBarPlacement.BELOW_DOCK -> R.string.welcome_placement_below_dock
                                                        SearchBarPlacement.TOP -> R.string.welcome_placement_top
                                                    },
                                                )
                                            },
                                            onSelect = { placement ->
                                                onUpdate { it.copy(searchBarPlacement = placement) }
                                            },
                                        )
                                    }
                                }
                            }

                            WelcomeStep.DEFAULT_LAUNCHER -> WelcomeDefaultLauncherStep()
                        }
                        Spacer(modifier = Modifier.height(8.dp))
                    }
                }
            }

            // Clean bottom bar with subtle hairline divider
            HorizontalDivider(color = cs.outlineVariant.copy(alpha = 0.35f))
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .background(cs.surface),
                contentAlignment = Alignment.Center,
            ) {
                Row(
                    modifier = Modifier
                        .widthIn(max = 720.dp)
                        .fillMaxWidth()
                        .padding(
                            horizontal = if (screenState.isLargeScreen) 28.dp else 20.dp,
                            vertical = 14.dp,
                        ),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    if (stepIndex > 0) {
                        ExpressiveButton(
                            onClick = { stepIndex -= 1 },
                            size = ExpressiveButtonSize.M,
                            variant = ExpressiveButtonVariant.TONAL,
                        ) {
                            Icon(
                                Icons.AutoMirrored.Filled.ArrowBack,
                                contentDescription = null,
                                modifier = Modifier.size(18.dp),
                            )
                            Spacer(modifier = Modifier.width(6.dp))
                            Text(stringResource(R.string.action_back), style = MaterialTheme.typography.labelLarge)
                        }
                    } else {
                        Spacer(modifier = Modifier.width(4.dp))
                    }

                    val isLast = stepIndex == steps.lastIndex
                    ExpressiveButton(
                        onClick = {
                            if (isLast) onComplete() else stepIndex += 1
                        },
                        size = ExpressiveButtonSize.M,
                        variant = ExpressiveButtonVariant.FILLED,
                    ) {
                        Text(
                            text = stringResource(if (isLast) R.string.action_finish_launch else R.string.action_continue),
                            style = MaterialTheme.typography.labelLarge,
                            fontWeight = FontWeight.Bold,
                        )
                        Spacer(modifier = Modifier.width(8.dp))
                        Icon(
                            imageVector = if (isLast) Icons.Default.Check else Icons.AutoMirrored.Filled.ArrowForward,
                            contentDescription = null,
                            modifier = Modifier.size(18.dp),
                        )
                    }
                }
            }
        }
    }
}

/** Foldate-style quiet grouped 24dp section card with optional uppercase kicker above. */
@Composable
private fun WelcomeSectionCard(
    title: String? = null,
    modifier: Modifier = Modifier,
    content: @Composable ColumnScope.() -> Unit,
) {
    val cs = MaterialTheme.colorScheme
    Column(
        modifier = modifier.fillMaxWidth(),
        verticalArrangement = Arrangement.spacedBy(8.dp),
    ) {
        if (!title.isNullOrBlank()) {
            Text(
                text = title.uppercase(),
                style = MaterialTheme.typography.labelSmall,
                fontWeight = FontWeight.Bold,
                letterSpacing = 0.7.sp,
                color = cs.onSurfaceVariant,
                modifier = Modifier.padding(start = 14.dp),
            )
        }
        Surface(
            shape = RoundedCornerShape(24.dp),
            color = cs.surfaceContainerLow,
            contentColor = cs.onSurface,
            modifier = Modifier.fillMaxWidth(),
        ) {
            Column(
                modifier = Modifier.fillMaxWidth(),
                content = content,
            )
        }
    }
}

/** Foldate-style selectable row inside a grouped card with a tinted 34dp IconTile and check badge. */
@Composable
private fun WelcomeGroupedOptionRow(
    title: String,
    subtitle: String,
    icon: ImageVector?,
    selected: Boolean,
    onClick: () -> Unit,
) {
    val cs = MaterialTheme.colorScheme
    val rowBg by animateColorAsState(
        targetValue = if (selected) cs.primary.copy(alpha = 0.12f) else Color.Transparent,
        animationSpec = tween(180),
        label = "WelcomeRowBg",
    )
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .background(rowBg)
            .clickable(role = Role.RadioButton, onClick = onClick)
            .heightIn(min = 58.dp)
            .padding(horizontal = 16.dp, vertical = 12.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(14.dp),
    ) {
        if (icon != null) {
            Box(
                modifier = Modifier
                    .size(34.dp)
                    .clip(RoundedCornerShape(10.dp))
                    .background(
                        if (selected) cs.primary.copy(alpha = 0.22f) else cs.primary.copy(alpha = 0.12f),
                    ),
                contentAlignment = Alignment.Center,
            ) {
                Icon(
                    imageVector = icon,
                    contentDescription = null,
                    tint = cs.primary,
                    modifier = Modifier.size(19.dp),
                )
            }
        }
        Column(
            modifier = Modifier.weight(1f),
            verticalArrangement = Arrangement.spacedBy(2.dp),
        ) {
            Text(
                text = title,
                style = MaterialTheme.typography.bodyLarge,
                fontWeight = if (selected) FontWeight.Bold else FontWeight.Medium,
                color = if (selected) cs.primary else cs.onSurface,
            )
            Text(
                text = subtitle,
                style = MaterialTheme.typography.bodySmall,
                color = cs.onSurfaceVariant,
            )
        }
        Box(
            modifier = Modifier
                .size(22.dp)
                .clip(CircleShape)
                .background(if (selected) cs.primary else cs.surfaceContainerHighest),
            contentAlignment = Alignment.Center,
        ) {
            if (selected) {
                Icon(
                    imageVector = Icons.Default.Check,
                    contentDescription = null,
                    tint = cs.onPrimary,
                    modifier = Modifier.size(14.dp),
                )
            }
        }
    }
}

/** Foldate-style raised segmented pill track for 2–3 concise choices. */
@Composable
private fun <T> WelcomeSegmentedTrack(
    options: List<T>,
    selected: T,
    label: @Composable (T) -> String,
    onSelect: (T) -> Unit,
) {
    val cs = MaterialTheme.colorScheme
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .clip(CircleShape)
            .background(cs.surfaceContainerHigh)
            .padding(3.dp),
    ) {
        options.forEach { option ->
            val on = option == selected
            val bg by animateColorAsState(
                targetValue = if (on) cs.primary else Color.Transparent,
                animationSpec = tween(180),
                label = "WelcomeSegBg",
            )
            val fg by animateColorAsState(
                targetValue = if (on) cs.onPrimary else cs.onSurfaceVariant,
                animationSpec = tween(180),
                label = "WelcomeSegFg",
            )
            Box(
                modifier = Modifier
                    .weight(1f)
                    .clip(CircleShape)
                    .background(bg)
                    .selectable(selected = on, role = Role.RadioButton) { onSelect(option) }
                    .padding(vertical = 9.dp, horizontal = 8.dp),
                contentAlignment = Alignment.Center,
            ) {
                Text(
                    text = label(option),
                    style = MaterialTheme.typography.labelLarge,
                    fontWeight = if (on) FontWeight.Bold else FontWeight.Medium,
                    color = fg,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                    textAlign = TextAlign.Center,
                )
            }
        }
    }
}

/** Foldate-style wrap choice pill. */
@Composable
private fun WelcomeChoicePill(
    text: String,
    selected: Boolean,
    onClick: () -> Unit,
) {
    val cs = MaterialTheme.colorScheme
    val bg by animateColorAsState(
        targetValue = if (selected) cs.primary else cs.surfaceContainerHigh,
        animationSpec = tween(180),
        label = "WelcomePillBg",
    )
    val fg by animateColorAsState(
        targetValue = if (selected) cs.onPrimary else cs.onSurface,
        animationSpec = tween(180),
        label = "WelcomePillFg",
    )
    Row(
        modifier = Modifier
            .clip(CircleShape)
            .background(bg)
            .selectable(selected = selected, role = Role.RadioButton, onClick = onClick)
            .heightIn(min = 38.dp)
            .padding(horizontal = 16.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Text(
            text = text,
            style = MaterialTheme.typography.labelLarge,
            fontWeight = if (selected) FontWeight.Bold else FontWeight.Medium,
            color = fg,
            maxLines = 1,
        )
    }
}

@Composable
private fun WelcomeStyleStep(
    settings: LauncherSettings,
    onUpdate: ((LauncherSettings) -> LauncherSettings) -> Unit,
) {
    val cs = MaterialTheme.colorScheme
    val activeStyleTitle = when (settings.launcherStyle) {
        LauncherStyle.AURORA_EXPRESSIVE -> "Aurora Expressive"
        LauncherStyle.EXPRESSIVE -> "Material You (Expressive)"
        LauncherStyle.LIQUID_GLASS -> "Liquid Glass"
        LauncherStyle.FROSTED_GLASS -> "Material 3 Frosted"
        LauncherStyle.LITE -> "Material You Lite"
    }

    // One signature gradient hero banner (Foldate brandBrush aesthetic adapted to active style)
    val heroBrush = when (settings.launcherStyle) {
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
            listOf(cs.primary.copy(alpha = 0.85f), cs.tertiary.copy(alpha = 0.85f)),
        )
    }

    Box(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(24.dp))
            .background(heroBrush)
            .padding(18.dp),
    ) {
        Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(14.dp),
        ) {
            Box(
                modifier = Modifier
                    .size(48.dp)
                    .clip(
                        if (settings.launcherStyle == LauncherStyle.AURORA_EXPRESSIVE) {
                            M3ExpressivePolygons.Cookie10Sided
                        } else {
                            RoundedCornerShape(15.dp)
                        },
                    )
                    .background(Color.White.copy(alpha = 0.18f)),
                contentAlignment = Alignment.Center,
            ) {
                Icon(
                    imageVector = when (settings.launcherStyle) {
                        LauncherStyle.AURORA_EXPRESSIVE -> Icons.Default.Home
                        LauncherStyle.LIQUID_GLASS -> Icons.Default.BlurOn
                        LauncherStyle.FROSTED_GLASS -> Icons.Default.BlurLinear
                        LauncherStyle.LITE -> Icons.Default.Bolt
                        LauncherStyle.EXPRESSIVE -> Icons.Default.Palette
                    },
                    contentDescription = null,
                    tint = Color.White,
                    modifier = Modifier.size(24.dp),
                )
            }
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = stringResource(R.string.welcome_selected_style, activeStyleTitle),
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.Bold,
                    color = Color.White,
                )
                Spacer(modifier = Modifier.height(2.dp))
                Text(
                    text = settings.launcherStyle.tagline,
                    style = MaterialTheme.typography.bodySmall,
                    color = Color.White.copy(alpha = 0.86f),
                )
            }
        }
    }

    WelcomeSectionCard(title = "Design system") {
        LauncherStyle.entries.forEachIndexed { idx, style ->
            if (idx > 0) {
                HorizontalDivider(
                    modifier = Modifier.padding(start = 62.dp),
                    color = cs.outlineVariant.copy(alpha = 0.45f),
                )
            }
            val icon = when (style) {
                LauncherStyle.AURORA_EXPRESSIVE -> Icons.Default.Home
                LauncherStyle.EXPRESSIVE -> Icons.Default.AutoAwesome
                LauncherStyle.LIQUID_GLASS -> Icons.Default.BlurOn
                LauncherStyle.FROSTED_GLASS -> Icons.Default.BlurLinear
                LauncherStyle.LITE -> Icons.Default.Bolt
            }
            val title = when (style) {
                LauncherStyle.AURORA_EXPRESSIVE -> "Aurora Expressive"
                LauncherStyle.EXPRESSIVE -> "Material You (Expressive)"
                LauncherStyle.LIQUID_GLASS -> "Liquid Glass"
                LauncherStyle.FROSTED_GLASS -> "Material 3 Frosted"
                LauncherStyle.LITE -> "Material You Lite"
            }
            WelcomeGroupedOptionRow(
                title = title,
                subtitle = style.tagline,
                icon = icon,
                selected = settings.launcherStyle == style,
                onClick = { onUpdate { it.withLauncherStyle(style) } },
            )
        }
    }

    WelcomeSectionCard {
        Box(modifier = Modifier.padding(horizontal = 16.dp, vertical = 12.dp)) {
            SwitchPreferenceRow(
                title = stringResource(R.string.welcome_dynamic_colors),
                subtitle = stringResource(R.string.welcome_dynamic_colors_desc),
                checked = settings.useDynamicColors,
                onCheckedChange = { checked -> onUpdate { it.copy(useDynamicColors = checked) } },
            )
        }
    }
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
private fun WelcomeIconPackStep(
    settings: LauncherSettings,
    apps: List<AppInfo>,
    onUpdate: ((LauncherSettings) -> LauncherSettings) -> Unit,
) {
    val context = LocalContext.current
    val cs = MaterialTheme.colorScheme
    var installedPacks by remember { mutableStateOf<List<InstalledIconPack>>(emptyList()) }
    LaunchedEffect(context) {
        installedPacks = AppIconCache.discoverInstalledIconPacks(context)
    }

    val previewApps = remember(apps) { apps.take(5) }
    if (previewApps.isNotEmpty()) {
        WelcomeSectionCard(title = stringResource(R.string.welcome_live_icon_preview)) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 14.dp, vertical = 16.dp),
                horizontalArrangement = Arrangement.SpaceEvenly,
            ) {
                previewApps.forEach { app ->
                    Box(modifier = Modifier.weight(1f)) {
                        FastAppIconTile(
                            app = app,
                            iconSizeDp = 48f,
                            iconShape = settings.iconShape,
                            showLabel = false,
                            onWallpaper = false,
                            onClick = {},
                            onLongClick = null,
                            interactive = false,
                            iconPackMode = settings.iconPackMode,
                            customIconPackPackage = settings.customIconPackPackage,
                        )
                    }
                }
            }
        }
    }

    val packModes = IconPackOption.entries
        .filter { (it != IconPackOption.CUSTOM_PACK) || installedPacks.isNotEmpty() }

    WelcomeSectionCard(title = "Icon pack") {
        packModes.forEachIndexed { idx, packMode ->
            if (idx > 0) {
                HorizontalDivider(
                    modifier = Modifier.padding(start = 16.dp),
                    color = cs.outlineVariant.copy(alpha = 0.45f),
                )
            }
            WelcomeGroupedOptionRow(
                title = packMode.label,
                subtitle = packMode.description,
                icon = null,
                selected = settings.iconPackMode == packMode,
                onClick = {
                    onUpdate { cur ->
                        val firstPack = if (packMode == IconPackOption.CUSTOM_PACK && cur.customIconPackPackage.isBlank()) {
                            installedPacks.firstOrNull()?.packageName.orEmpty()
                        } else {
                            cur.customIconPackPackage
                        }
                        cur.copy(iconPackMode = packMode, customIconPackPackage = firstPack)
                    }
                },
            )
        }
    }

    if (settings.iconPackMode == IconPackOption.CUSTOM_PACK && installedPacks.isNotEmpty()) {
        WelcomeSectionCard(title = stringResource(R.string.welcome_installed_icon_packs)) {
            Column(
                modifier = Modifier.padding(horizontal = 14.dp, vertical = 8.dp),
                verticalArrangement = Arrangement.spacedBy(4.dp),
            ) {
                installedPacks.forEach { pack ->
                    RadioOptionRow(
                        label = pack.label,
                        selected = settings.customIconPackPackage == pack.packageName,
                        onClick = {
                            onUpdate {
                                it.copy(
                                    iconPackMode = IconPackOption.CUSTOM_PACK,
                                    customIconPackPackage = pack.packageName,
                                )
                            }
                        },
                    )
                }
            }
        }
    }

    WelcomeSectionCard(title = stringResource(R.string.welcome_icon_shape)) {
        FlowRow(
            modifier = Modifier.padding(14.dp),
            horizontalArrangement = Arrangement.spacedBy(8.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp),
        ) {
            listOf(
                IconShapeOption.ROUNDED_SQUARE,
                IconShapeOption.SQUIRCLE,
                IconShapeOption.CIRCLE,
                IconShapeOption.CLOVER,
            ).forEach { shape ->
                WelcomeChoicePill(
                    text = shape.label,
                    selected = settings.iconShape == shape,
                    onClick = { onUpdate { it.copy(iconShape = shape) } },
                )
            }
        }
    }
}

private fun isDefaultHomeApp(context: Context): Boolean {
    val roleManager = context.getSystemService(RoleManager::class.java)
    if (roleManager != null && roleManager.isRoleAvailable(RoleManager.ROLE_HOME)) {
        return roleManager.isRoleHeld(RoleManager.ROLE_HOME)
    }
    val homeIntent = Intent(Intent.ACTION_MAIN).addCategory(Intent.CATEGORY_HOME)
    val resolved = context.packageManager.resolveActivity(homeIntent, PackageManager.MATCH_DEFAULT_ONLY)
    return resolved?.activityInfo?.packageName == context.packageName
}

@Composable
private fun WelcomeDefaultLauncherStep() {
    val context = LocalContext.current
    val lifecycleOwner = LocalLifecycleOwner.current
    val cs = MaterialTheme.colorScheme
    var isDefault by remember { mutableStateOf(isDefaultHomeApp(context)) }

    val roleLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.StartActivityForResult(),
    ) {
        isDefault = isDefaultHomeApp(context)
    }

    DisposableEffect(lifecycleOwner) {
        val observer = LifecycleEventObserver { _, event ->
            if (event == Lifecycle.Event.ON_RESUME) {
                isDefault = isDefaultHomeApp(context)
            }
        }
        lifecycleOwner.lifecycle.addObserver(observer)
        onDispose { lifecycleOwner.lifecycle.removeObserver(observer) }
    }

    Surface(
        shape = RoundedCornerShape(26.dp),
        color = if (isDefault) cs.primaryContainer else cs.surfaceContainerLow,
        contentColor = if (isDefault) cs.onPrimaryContainer else cs.onSurface,
        border = BorderStroke(
            width = if (isDefault) 1.5.dp else 1.dp,
            color = if (isDefault) cs.primary else cs.outlineVariant.copy(alpha = 0.42f),
        ),
        modifier = Modifier.fillMaxWidth(),
    ) {
        Column(
            modifier = Modifier.padding(22.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
        ) {
            ExpressiveHeroBadge(
                icon = if (isDefault) Icons.Default.CheckCircle else Icons.Default.Home,
                size = 64.dp,
                iconSize = 32.dp,
                shape = M3ExpressivePolygons.Cookie10Sided,
                containerColor = if (isDefault) cs.primary else cs.primary.copy(alpha = 0.16f),
                contentColor = if (isDefault) cs.onPrimary else cs.primary,
            )

            Column(
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.spacedBy(6.dp),
            ) {
                Text(
                    text = stringResource(
                        if (isDefault) R.string.welcome_default_home_active_title else R.string.welcome_default_home_prompt_title,
                    ),
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.Bold,
                    textAlign = TextAlign.Center,
                )
                Text(
                    text = stringResource(
                        if (isDefault) R.string.welcome_default_home_active_desc else R.string.welcome_default_home_prompt_desc,
                    ),
                    style = MaterialTheme.typography.bodyMedium,
                    textAlign = TextAlign.Center,
                    color = if (isDefault) {
                        cs.onPrimaryContainer.copy(alpha = 0.85f)
                    } else {
                        cs.onSurfaceVariant
                    },
                )
            }

            if (!isDefault) {
                ExpressiveButton(
                    onClick = {
                        val rm = context.getSystemService(RoleManager::class.java)
                        val roleIntent = if (rm != null && rm.isRoleAvailable(RoleManager.ROLE_HOME) && !rm.isRoleHeld(RoleManager.ROLE_HOME)) {
                            rm.createRequestRoleIntent(RoleManager.ROLE_HOME)
                        } else {
                            null
                        }
                        if (roleIntent != null) {
                            runCatching { roleLauncher.launch(roleIntent) }.onFailure {
                                runCatching { context.startActivity(Intent(Settings.ACTION_HOME_SETTINGS)) }
                            }
                        } else {
                            runCatching { context.startActivity(Intent(Settings.ACTION_HOME_SETTINGS)) }
                        }
                    },
                    size = ExpressiveButtonSize.L,
                    variant = ExpressiveButtonVariant.FILLED,
                    modifier = Modifier.fillMaxWidth(),
                ) {
                    Icon(
                        imageVector = Icons.Default.Home,
                        contentDescription = null,
                        modifier = Modifier.size(20.dp),
                    )
                    Spacer(modifier = Modifier.width(8.dp))
                    Text(
                        text = stringResource(R.string.welcome_set_default_home),
                        style = MaterialTheme.typography.labelLarge,
                        fontWeight = FontWeight.Bold,
                    )
                }
            }

            OutlinedButton(
                onClick = {
                    runCatching { context.startActivity(Intent(Settings.ACTION_HOME_SETTINGS)) }
                },
                modifier = Modifier.fillMaxWidth(),
            ) {
                Text(stringResource(R.string.welcome_open_home_settings))
            }
        }
    }
}
