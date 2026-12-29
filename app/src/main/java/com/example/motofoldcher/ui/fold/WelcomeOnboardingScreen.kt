package com.rafyvitto.MotoFoldcher.ui.fold

import android.app.role.RoleManager
import android.content.Context
import android.content.Intent
import android.content.pm.PackageManager
import android.provider.Settings
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.slideInHorizontally
import androidx.compose.animation.slideOutHorizontally
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.systemBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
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
import androidx.compose.material3.Button
import androidx.compose.material3.FilterChip
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.RadioButton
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
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.LifecycleEventObserver
import androidx.lifecycle.compose.LocalLifecycleOwner
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.annotation.StringRes
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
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

    // Solid opaque Material You surface so text and cards always have crisp contrast
    Surface(
        modifier = modifier.fillMaxSize(),
        color = MaterialTheme.colorScheme.surface,
        contentColor = MaterialTheme.colorScheme.onSurface,
    ) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .systemBarsPadding(),
        ) {
            Column(
                modifier = Modifier
                    .weight(1f)
                    .padding(
                        horizontal = if (screenState.isLargeScreen) 32.dp else 20.dp,
                        vertical = 16.dp,
                    ),
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    Surface(
                        shape = CircleShape,
                        color = MaterialTheme.colorScheme.secondaryContainer,
                        contentColor = MaterialTheme.colorScheme.onSecondaryContainer,
                    ) {
                        Row(
                            modifier = Modifier.padding(horizontal = 12.dp, vertical = 6.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(6.dp),
                        ) {
                            Icon(
                                imageVector = if (isFoldableDevice) Icons.Default.DevicesFold else Icons.Default.AutoAwesome,
                                contentDescription = null,
                                modifier = Modifier.size(16.dp),
                            )
                            Text(
                                text = stringResource(
                                    R.string.welcome_step_indicator,
                                    stepIndex + 1,
                                    steps.size,
                                    stringResource(currentStep.tagRes),
                                ),
                                style = MaterialTheme.typography.labelLarge,
                                fontWeight = FontWeight.SemiBold,
                            )
                        }
                    }
                    TextButton(onClick = onComplete) {
                        Text(stringResource(R.string.action_skip), fontWeight = FontWeight.SemiBold)
                    }
                }

                Spacer(modifier = Modifier.height(12.dp))
                LinearProgressIndicator(
                    progress = { (stepIndex + 1f) / steps.size },
                    color = MaterialTheme.colorScheme.primary,
                    trackColor = MaterialTheme.colorScheme.surfaceContainerHighest,
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(6.dp)
                        .clip(CircleShape),
                )

                Spacer(modifier = Modifier.height(20.dp))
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
                    fontWeight = FontWeight.Bold,
                    color = MaterialTheme.colorScheme.onSurface,
                )
                Spacer(modifier = Modifier.height(6.dp))
                Text(
                    text = stepSubtitle,
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
                Spacer(modifier = Modifier.height(18.dp))

                AnimatedContent(
                    targetState = currentStep,
                    transitionSpec = {
                        val forward = targetState.ordinal >= initialState.ordinal
                        (slideInHorizontally(M3ExpressiveMotion.defaultSpatial()) { if (forward) it / 4 else -it / 4 } +
                            fadeIn(M3ExpressiveMotion.defaultEffects())) togetherWith
                            (slideOutHorizontally(M3ExpressiveMotion.fastSpatial()) { if (forward) -it / 5 else it / 5 } +
                                fadeOut(M3ExpressiveMotion.fastEffects()))
                    },
                    modifier = Modifier.weight(1f),
                    label = "WelcomeStepContent",
                ) { step ->
                    Column(
                        modifier = Modifier
                            .fillMaxSize()
                            .verticalScroll(rememberScrollState()),
                        verticalArrangement = Arrangement.spacedBy(12.dp),
                    ) {
                        when (step) {
                            WelcomeStep.FEATURE_TOUR -> {
                                WelcomeFeatureShowcaseCard(
                                    isFoldableDevice = isFoldableDevice,
                                    isLargeScreen = screenState.isLargeScreen,
                                )
                            }
                            WelcomeStep.VISUAL_STYLE -> WelcomeStyleStep(settings = settings, onUpdate = onUpdate)
                            WelcomeStep.ICON_PACK -> WelcomeIconPackStep(settings = settings, apps = apps, onUpdate = onUpdate)
                            WelcomeStep.DRAWER_LAYOUT -> {
                                if (isFoldableDevice && previewTime != null) {
                                    Surface(
                                        shape = RoundedCornerShape(20.dp),
                                        color = MaterialTheme.colorScheme.surfaceContainerLow,
                                        contentColor = MaterialTheme.colorScheme.onSurface,
                                        modifier = Modifier.fillMaxWidth(),
                                    ) {
                                        Column(modifier = Modifier.padding(14.dp)) {
                                            FoldOptionGridPicker(
                                                title = stringResource(R.string.welcome_unfolded_drawer_layout),
                                                options = FoldDrawerLayout.entries,
                                                selected = settings.drawerLayout,
                                                previewAnimation = null,
                                                previewTime = previewTime,
                                                onSelect = { selected -> onUpdate { it.copy(drawerLayout = selected) } },
                                            )
                                        }
                                    }
                                }
                                Surface(
                                    shape = RoundedCornerShape(20.dp),
                                    color = MaterialTheme.colorScheme.surfaceContainerLow,
                                    contentColor = MaterialTheme.colorScheme.onSurface,
                                    modifier = Modifier.fillMaxWidth(),
                                ) {
                                    Column(
                                        modifier = Modifier.padding(14.dp),
                                        verticalArrangement = Arrangement.spacedBy(10.dp),
                                    ) {
                                        SwitchPreferenceRow(
                                            title = stringResource(R.string.welcome_bottom_search_bar),
                                            subtitle = stringResource(R.string.welcome_bottom_search_bar_desc),
                                            checked = settings.drawerSearchAtBottom,
                                            onCheckedChange = { checked ->
                                                onUpdate { it.copy(drawerSearchAtBottom = checked) }
                                            },
                                        )
                                        HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant)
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
                                    Surface(
                                        shape = RoundedCornerShape(20.dp),
                                        color = MaterialTheme.colorScheme.surfaceContainerLow,
                                        contentColor = MaterialTheme.colorScheme.onSurface,
                                        modifier = Modifier.fillMaxWidth(),
                                    ) {
                                        Column(modifier = Modifier.padding(14.dp)) {
                                            FoldOptionGridPicker(
                                                title = stringResource(R.string.welcome_unfolded_home_layout),
                                                options = FoldHomeLayout.entries,
                                                selected = settings.homeLayout,
                                                previewAnimation = settings.transitionStyle,
                                                previewTime = previewTime,
                                                onSelect = { selected -> onUpdate { it.withHomeLayout(selected) } },
                                            )
                                        }
                                    }
                                }

                                Text(
                                    text = stringResource(R.string.welcome_search_provider),
                                    style = MaterialTheme.typography.titleMedium,
                                    fontWeight = FontWeight.Bold,
                                    color = MaterialTheme.colorScheme.onSurface,
                                )
                                SearchBarProvider.entries.forEach { provider ->
                                    val selected = settings.searchBarProvider == provider
                                    WelcomeOptionCard(
                                        title = provider.label,
                                        subtitle = provider.subtitle,
                                        icon = Icons.Default.Search,
                                        selected = selected,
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

                                Text(
                                    text = stringResource(R.string.welcome_search_placement),
                                    style = MaterialTheme.typography.titleSmall,
                                    fontWeight = FontWeight.SemiBold,
                                    color = MaterialTheme.colorScheme.onSurface,
                                )
                                FlowRow(
                                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                                    verticalArrangement = Arrangement.spacedBy(6.dp),
                                ) {
                                    SearchBarPlacement.entries.forEach { placement ->
                                        FilterChip(
                                            selected = settings.searchBarPlacement == placement,
                                            onClick = { onUpdate { it.copy(searchBarPlacement = placement) } },
                                            label = {
                                                Text(
                                                    text = stringResource(
                                                        when (placement) {
                                                            SearchBarPlacement.ABOVE_DOCK -> R.string.welcome_placement_above_dock
                                                            SearchBarPlacement.BELOW_DOCK -> R.string.welcome_placement_below_dock
                                                            SearchBarPlacement.TOP -> R.string.welcome_placement_top
                                                        },
                                                    ),
                                                    maxLines = 1,
                                                )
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

            // Solid Material You bottom navigation bar
            Surface(
                color = MaterialTheme.colorScheme.surfaceContainerLow,
                contentColor = MaterialTheme.colorScheme.onSurface,
                tonalElevation = 2.dp,
                modifier = Modifier.fillMaxWidth(),
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(
                            horizontal = if (screenState.isLargeScreen) 32.dp else 20.dp,
                            vertical = 14.dp,
                        ),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    if (stepIndex > 0) {
                        ExpressiveButton(
                            onClick = { stepIndex -= 1 },
                            size = ExpressiveButtonSize.M,
                            variant = ExpressiveButtonVariant.OUTLINED,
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
                        Spacer(modifier = Modifier.width(8.dp))
                    }

                    if (stepIndex < steps.lastIndex) {
                        ExpressiveButton(
                            onClick = { stepIndex += 1 },
                            size = ExpressiveButtonSize.L,
                            variant = ExpressiveButtonVariant.FILLED,
                        ) {
                            Text(
                                text = stringResource(if (stepIndex == 0) R.string.action_get_started else R.string.action_continue),
                                style = MaterialTheme.typography.labelLarge,
                                fontWeight = FontWeight.Bold,
                            )
                            Spacer(modifier = Modifier.width(6.dp))
                            Icon(
                                Icons.AutoMirrored.Filled.ArrowForward,
                                contentDescription = null,
                                modifier = Modifier.size(20.dp),
                            )
                        }
                    } else {
                        ExpressiveButton(
                            onClick = onComplete,
                            size = ExpressiveButtonSize.L,
                            variant = ExpressiveButtonVariant.FILLED,
                        ) {
                            Icon(
                                Icons.Default.Check,
                                contentDescription = null,
                                modifier = Modifier.size(20.dp),
                            )
                            Spacer(modifier = Modifier.width(6.dp))
                            Text(stringResource(R.string.action_finish_launch), style = MaterialTheme.typography.labelLarge, fontWeight = FontWeight.Bold)
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun WelcomeOptionCard(
    title: String,
    subtitle: String,
    icon: androidx.compose.ui.graphics.vector.ImageVector?,
    selected: Boolean,
    onClick: () -> Unit,
) {
    val containerColor = if (selected) {
        MaterialTheme.colorScheme.primaryContainer
    } else {
        MaterialTheme.colorScheme.surfaceContainerLow
    }
    val primaryTextColor = if (selected) {
        MaterialTheme.colorScheme.onPrimaryContainer
    } else {
        MaterialTheme.colorScheme.onSurface
    }
    val secondaryTextColor = if (selected) {
        MaterialTheme.colorScheme.onPrimaryContainer.copy(alpha = 0.82f)
    } else {
        MaterialTheme.colorScheme.onSurfaceVariant
    }

    Surface(
        shape = RoundedCornerShape(18.dp),
        color = containerColor,
        contentColor = primaryTextColor,
        border = if (selected) {
            BorderStroke(1.5.dp, MaterialTheme.colorScheme.primary)
        } else {
            BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.5f))
        },
        modifier = Modifier
            .fillMaxWidth()
            .clickable(onClick = onClick),
    ) {
        Row(
            modifier = Modifier.padding(horizontal = 16.dp, vertical = 14.dp),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            if (icon != null) {
                ExpressiveHeroBadge(
                    icon = icon,
                    size = 44.dp,
                    iconSize = 22.dp,
                    shape = if (selected) M3ExpressivePolygons.Cookie9Sided else RoundedCornerShape(14.dp),
                    containerColor = if (selected) {
                        MaterialTheme.colorScheme.primary
                    } else {
                        MaterialTheme.colorScheme.surfaceContainerHighest
                    },
                    contentColor = if (selected) {
                        MaterialTheme.colorScheme.onPrimary
                    } else {
                        MaterialTheme.colorScheme.onSurfaceVariant
                    },
                )
                Spacer(modifier = Modifier.width(14.dp))
            }
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = title,
                    style = MaterialTheme.typography.titleSmall,
                    fontWeight = FontWeight.Bold,
                    color = primaryTextColor,
                )
                Spacer(modifier = Modifier.height(2.dp))
                Text(
                    text = subtitle,
                    style = MaterialTheme.typography.bodySmall,
                    color = secondaryTextColor,
                )
            }
            Spacer(modifier = Modifier.width(8.dp))
            RadioButton(
                selected = selected,
                onClick = onClick,
            )
        }
    }
}

@Composable
private fun WelcomeStyleStep(
    settings: LauncherSettings,
    onUpdate: ((LauncherSettings) -> LauncherSettings) -> Unit,
) {
    val activeStyleTitle = when (settings.launcherStyle) {
        LauncherStyle.AURORA_EXPRESSIVE -> "Aurora Expressive"
        LauncherStyle.EXPRESSIVE -> "Material You (Expressive)"
        LauncherStyle.LIQUID_GLASS -> "Liquid Glass"
        LauncherStyle.FROSTED_GLASS -> "Material 3 Frosted"
        LauncherStyle.LITE -> "Material You Lite"
    }

    // Solid Material You summary banner
    Surface(
        shape = RoundedCornerShape(24.dp),
        color = MaterialTheme.colorScheme.secondaryContainer,
        contentColor = MaterialTheme.colorScheme.onSecondaryContainer,
        modifier = Modifier.fillMaxWidth(),
    ) {
        Row(
            modifier = Modifier.padding(16.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(14.dp),
        ) {
            Surface(
                shape = if (settings.launcherStyle == LauncherStyle.AURORA_EXPRESSIVE) {
                    M3ExpressivePolygons.Cookie10Sided
                } else {
                    RoundedCornerShape(16.dp)
                },
                color = MaterialTheme.colorScheme.primary,
                contentColor = MaterialTheme.colorScheme.onPrimary,
                modifier = Modifier.size(46.dp),
            ) {
                Box(contentAlignment = Alignment.Center) {
                    Icon(
                        imageVector = when (settings.launcherStyle) {
                            LauncherStyle.AURORA_EXPRESSIVE -> Icons.Default.Home
                            LauncherStyle.LIQUID_GLASS -> Icons.Default.BlurOn
                            LauncherStyle.FROSTED_GLASS -> Icons.Default.BlurLinear
                            else -> Icons.Default.Palette
                        },
                        contentDescription = null,
                        modifier = Modifier.size(24.dp),
                    )
                }
            }
            Column {
                Text(
                    text = stringResource(R.string.welcome_selected_style, activeStyleTitle),
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.Bold,
                    color = MaterialTheme.colorScheme.onSecondaryContainer,
                )
                Spacer(modifier = Modifier.height(2.dp))
                Text(
                    text = settings.launcherStyle.tagline,
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSecondaryContainer.copy(alpha = 0.85f),
                )
            }
        }
    }

    LauncherStyle.entries.forEach { style ->
        val selected = settings.launcherStyle == style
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
        WelcomeOptionCard(
            title = title,
            subtitle = style.tagline,
            icon = icon,
            selected = selected,
            onClick = { onUpdate { it.withLauncherStyle(style) } },
        )
    }

    Surface(
        shape = RoundedCornerShape(18.dp),
        color = MaterialTheme.colorScheme.surfaceContainerLow,
        contentColor = MaterialTheme.colorScheme.onSurface,
        modifier = Modifier.fillMaxWidth(),
    ) {
        Box(modifier = Modifier.padding(14.dp)) {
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
    var installedPacks by remember { mutableStateOf<List<InstalledIconPack>>(emptyList()) }
    LaunchedEffect(Unit) {
        installedPacks = AppIconCache.discoverInstalledIconPacks(context)
    }

    val previewApps = remember(apps) { apps.take(5) }
    if (previewApps.isNotEmpty()) {
        Surface(
            shape = RoundedCornerShape(22.dp),
            color = MaterialTheme.colorScheme.surfaceContainerHigh,
            contentColor = MaterialTheme.colorScheme.onSurface,
            modifier = Modifier.fillMaxWidth(),
        ) {
            Column(
                modifier = Modifier.padding(14.dp),
                verticalArrangement = Arrangement.spacedBy(10.dp),
            ) {
                Text(
                    text = stringResource(R.string.welcome_live_icon_preview),
                    style = MaterialTheme.typography.labelLarge,
                    fontWeight = FontWeight.SemiBold,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
                Row(
                    modifier = Modifier.fillMaxWidth(),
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
    }

    IconPackOption.entries
        .filter { (it != IconPackOption.CUSTOM_PACK) || installedPacks.isNotEmpty() }
        .forEach { packMode ->
            WelcomeOptionCard(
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

    if (settings.iconPackMode == IconPackOption.CUSTOM_PACK && installedPacks.isNotEmpty()) {
        Surface(
            shape = RoundedCornerShape(18.dp),
            color = MaterialTheme.colorScheme.surfaceContainerLow,
            contentColor = MaterialTheme.colorScheme.onSurface,
            modifier = Modifier.fillMaxWidth(),
        ) {
            Column(
                modifier = Modifier.padding(14.dp),
                verticalArrangement = Arrangement.spacedBy(6.dp),
            ) {
                Text(
                    text = stringResource(R.string.welcome_installed_icon_packs),
                    style = MaterialTheme.typography.labelLarge,
                    color = MaterialTheme.colorScheme.primary,
                    fontWeight = FontWeight.SemiBold,
                )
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

    Text(
        text = stringResource(R.string.welcome_icon_shape),
        style = MaterialTheme.typography.titleSmall,
        fontWeight = FontWeight.SemiBold,
        color = MaterialTheme.colorScheme.onSurface,
    )
    FlowRow(
        horizontalArrangement = Arrangement.spacedBy(8.dp),
        verticalArrangement = Arrangement.spacedBy(6.dp),
    ) {
        listOf(
            IconShapeOption.ROUNDED_SQUARE,
            IconShapeOption.SQUIRCLE,
            IconShapeOption.CIRCLE,
            IconShapeOption.CLOVER,
        ).forEach { shape ->
            FilterChip(
                selected = settings.iconShape == shape,
                onClick = { onUpdate { it.copy(iconShape = shape) } },
                label = { Text(shape.label, maxLines = 1) },
            )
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
        shape = RoundedCornerShape(24.dp),
        color = if (isDefault) {
            MaterialTheme.colorScheme.primaryContainer
        } else {
            MaterialTheme.colorScheme.surfaceContainerLow
        },
        contentColor = if (isDefault) {
            MaterialTheme.colorScheme.onPrimaryContainer
        } else {
            MaterialTheme.colorScheme.onSurface
        },
        border = BorderStroke(
            width = if (isDefault) 1.5.dp else 1.dp,
            color = if (isDefault) {
                MaterialTheme.colorScheme.primary
            } else {
                MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.5f)
            },
        ),
        modifier = Modifier.fillMaxWidth(),
    ) {
        Column(
            modifier = Modifier.padding(20.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
        ) {
            ExpressiveHeroBadge(
                icon = if (isDefault) Icons.Default.CheckCircle else Icons.Default.Home,
                size = 64.dp,
                iconSize = 32.dp,
                shape = M3ExpressivePolygons.Cookie10Sided,
                containerColor = if (isDefault) {
                    MaterialTheme.colorScheme.primary
                } else {
                    MaterialTheme.colorScheme.secondaryContainer
                },
                contentColor = if (isDefault) {
                    MaterialTheme.colorScheme.onPrimary
                } else {
                    MaterialTheme.colorScheme.onSecondaryContainer
                },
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
                )
                Text(
                    text = stringResource(
                        if (isDefault) R.string.welcome_default_home_active_desc else R.string.welcome_default_home_prompt_desc,
                    ),
                    style = MaterialTheme.typography.bodyMedium,
                    color = if (isDefault) {
                        MaterialTheme.colorScheme.onPrimaryContainer.copy(alpha = 0.85f)
                    } else {
                        MaterialTheme.colorScheme.onSurfaceVariant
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
