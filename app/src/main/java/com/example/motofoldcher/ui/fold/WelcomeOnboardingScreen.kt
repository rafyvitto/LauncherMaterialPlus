package com.rafyvitto.MotoFoldcher.ui.fold

import android.content.Intent
import android.provider.Settings
import androidx.compose.animation.AnimatedContent
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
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
import androidx.compose.material.icons.filled.BlurOn
import androidx.compose.material.icons.filled.Bolt
import androidx.compose.material.icons.filled.Check
import androidx.compose.material.icons.filled.DevicesFold
import androidx.compose.material.icons.filled.Palette
import androidx.compose.material.icons.filled.Search
import androidx.compose.material3.Button
import androidx.compose.material3.FilterChip
import androidx.compose.material3.Icon
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.RadioButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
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
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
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
import com.rafyvitto.MotoFoldcher.ui.theme.LocalThemeSpec
import com.rafyvitto.MotoFoldcher.ui.theme.ThemedPanel

private enum class WelcomeStep(
    val title: String,
    val subtitle: String,
) {
    VISUAL_STYLE(
        title = "Welcome to MotoFoldcher",
        subtitle = "Choose your launcher design system: Material You or Liquid Glass.",
    ),
    ICON_PACK(
        title = "Choose Icon Pack",
        subtitle = "Preview and pick Material You themed icons, default icons, or an installed icon pack.",
    ),
    DRAWER_LAYOUT(
        title = "App Drawer Layout",
        subtitle = "Pick how the app drawer adapts when your foldable opens.",
    ),
    FOLDABLE_HOME(
        title = "Foldable Home & Search",
        subtitle = "Choose your foldable home layout and home screen search bar provider.",
    ),
}

@Composable
fun WelcomeOnboardingScreen(
    settings: LauncherSettings,
    apps: List<AppInfo>,
    screenState: FoldScreenState,
    onUpdate: ((LauncherSettings) -> LauncherSettings) -> Unit,
    onComplete: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val context = LocalContext.current
    val spec = LocalThemeSpec.current
    var stepIndex by remember { mutableIntStateOf(0) }
    val steps = WelcomeStep.entries
    val currentStep = steps[stepIndex]
    val previewTime = rememberFoldPreviewTime()

    Surface(
        modifier = modifier.fillMaxSize(),
        color = MaterialTheme.colorScheme.surface.copy(
            alpha = if (spec.glass) 0.90f else 0.98f,
        ),
    ) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .systemBarsPadding()
                .padding(horizontal = if (screenState.isLargeScreen) 32.dp else 20.dp, vertical = 16.dp),
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                ) {
                    Icon(
                        imageVector = Icons.Default.DevicesFold,
                        contentDescription = null,
                        tint = MaterialTheme.colorScheme.primary,
                    )
                    Text(
                        text = "Setup (${stepIndex + 1}/${steps.size})",
                        style = MaterialTheme.typography.labelLarge,
                        color = MaterialTheme.colorScheme.primary,
                        fontWeight = FontWeight.SemiBold,
                    )
                }
                TextButton(onClick = onComplete) {
                    Text("Skip")
                }
            }

            Spacer(modifier = Modifier.height(6.dp))
            LinearProgressIndicator(
                progress = { (stepIndex + 1f) / steps.size },
                modifier = Modifier
                    .fillMaxWidth()
                    .height(6.dp)
                    .clip(CircleShape),
            )

            Spacer(modifier = Modifier.height(18.dp))
            Text(
                text = currentStep.title,
                style = MaterialTheme.typography.headlineSmall,
                fontWeight = FontWeight.Bold,
            )
            Spacer(modifier = Modifier.height(4.dp))
            Text(
                text = currentStep.subtitle,
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
            )
            Spacer(modifier = Modifier.height(16.dp))

            AnimatedContent(
                targetState = currentStep,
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
                        WelcomeStep.VISUAL_STYLE -> WelcomeStyleStep(settings = settings, onUpdate = onUpdate)
                        WelcomeStep.ICON_PACK -> WelcomeIconPackStep(settings = settings, apps = apps, onUpdate = onUpdate)
                        WelcomeStep.DRAWER_LAYOUT -> {
                            FoldOptionGridPicker(
                                title = "Unfolded app drawer layout",
                                options = FoldDrawerLayout.entries,
                                selected = settings.drawerLayout,
                                previewAnimation = null,
                                previewTime = previewTime,
                                onSelect = { selected -> onUpdate { it.copy(drawerLayout = selected) } },
                            )
                            SwitchPreferenceRow(
                                title = "Bottom search bar in drawer",
                                subtitle = "Anchor search field near the thumb at the bottom",
                                checked = settings.drawerSearchAtBottom,
                                onCheckedChange = { checked ->
                                    onUpdate { it.copy(drawerSearchAtBottom = checked) }
                                },
                            )
                            SwitchPreferenceRow(
                                title = "App suggestions row",
                                subtitle = "Pin recently opened apps at the top of the drawer",
                                checked = settings.drawerShowSuggestions,
                                onCheckedChange = { checked ->
                                    onUpdate { it.copy(drawerShowSuggestions = checked) }
                                },
                            )
                        }
                        WelcomeStep.FOLDABLE_HOME -> {
                            FoldOptionGridPicker(
                                title = "Unfolded home layout",
                                options = FoldHomeLayout.entries,
                                selected = settings.homeLayout,
                                previewAnimation = settings.transitionStyle,
                                previewTime = previewTime,
                                onSelect = { selected -> onUpdate { it.copy(homeLayout = selected) } },
                            )
                            Spacer(modifier = Modifier.height(4.dp))
                            Text(
                                text = "Home screen search bar",
                                style = MaterialTheme.typography.titleMedium,
                                fontWeight = FontWeight.Bold,
                            )
                            SearchBarProvider.entries.forEach { provider ->
                                val selected = settings.searchBarProvider == provider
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
                                        .clickable {
                                            onUpdate {
                                                it.copy(
                                                    showSearchBar = true,
                                                    searchBarProvider = provider,
                                                )
                                            }
                                        },
                                ) {
                                    Row(
                                        modifier = Modifier.padding(12.dp),
                                        verticalAlignment = Alignment.CenterVertically,
                                    ) {
                                        Icon(
                                            imageVector = Icons.Default.Search,
                                            contentDescription = null,
                                            tint = if (selected) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.onSurfaceVariant,
                                        )
                                        Spacer(modifier = Modifier.width(12.dp))
                                        Column(modifier = Modifier.weight(1f)) {
                                            Text(provider.label, fontWeight = FontWeight.SemiBold)
                                            Text(
                                                provider.subtitle,
                                                style = MaterialTheme.typography.bodySmall,
                                                color = MaterialTheme.colorScheme.onSurfaceVariant,
                                            )
                                        }
                                        RadioButton(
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
                                }
                            }
                            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                                SearchBarPlacement.entries.forEach { placement ->
                                    FilterChip(
                                        selected = settings.searchBarPlacement == placement,
                                        onClick = { onUpdate { it.copy(searchBarPlacement = placement) } },
                                        label = {
                                            Text(
                                                when (placement) {
                                                    SearchBarPlacement.ABOVE_DOCK -> "Right / Above dock"
                                                    SearchBarPlacement.BELOW_DOCK -> "Below dock"
                                                    SearchBarPlacement.TOP -> "Top"
                                                },
                                            )
                                        },
                                    )
                                }
                            }
                            OutlinedButton(
                                onClick = {
                                    runCatching { context.startActivity(Intent(Settings.ACTION_HOME_SETTINGS)) }
                                },
                                modifier = Modifier.fillMaxWidth(),
                            ) {
                                Text("Set MotoFoldcher as Default Home App")
                            }
                        }
                    }
                }
            }

            Spacer(modifier = Modifier.height(14.dp))
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically,
            ) {
                if (stepIndex > 0) {
                    OutlinedButton(onClick = { stepIndex -= 1 }) {
                        Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = null, modifier = Modifier.size(18.dp))
                        Spacer(modifier = Modifier.width(6.dp))
                        Text("Back")
                    }
                } else {
                    Spacer(modifier = Modifier.width(8.dp))
                }

                if (stepIndex < steps.lastIndex) {
                    Button(onClick = { stepIndex += 1 }) {
                        Text("Next")
                        Spacer(modifier = Modifier.width(6.dp))
                        Icon(Icons.AutoMirrored.Filled.ArrowForward, contentDescription = null, modifier = Modifier.size(18.dp))
                    }
                } else {
                    Button(onClick = onComplete) {
                        Icon(Icons.Default.Check, contentDescription = null, modifier = Modifier.size(18.dp))
                        Spacer(modifier = Modifier.width(6.dp))
                        Text("Start Launcher")
                    }
                }
            }
        }
    }
}

@Composable
private fun WelcomeStyleStep(
    settings: LauncherSettings,
    onUpdate: ((LauncherSettings) -> LauncherSettings) -> Unit,
) {
    // Live visual sample strip showcasing Material You vs Liquid Glass
    Box(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(24.dp))
            .background(
                Brush.linearGradient(
                    listOf(
                        MaterialTheme.colorScheme.primaryContainer,
                        MaterialTheme.colorScheme.tertiaryContainer,
                        MaterialTheme.colorScheme.secondaryContainer,
                    ),
                ),
            )
            .padding(16.dp),
    ) {
        ThemedPanel(
            shape = RoundedCornerShape(20.dp),
            settings = settings,
            expressiveColor = MaterialTheme.colorScheme.surfaceContainerHigh,
            contentColor = MaterialTheme.colorScheme.onSurface,
            modifier = Modifier.fillMaxWidth(),
        ) {
            Row(
                modifier = Modifier.padding(14.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(12.dp),
            ) {
                Icon(
                    imageVector = if (settings.launcherStyle == LauncherStyle.LIQUID_GLASS) {
                        Icons.Default.BlurOn
                    } else {
                        Icons.Default.Palette
                    },
                    contentDescription = null,
                    tint = MaterialTheme.colorScheme.primary,
                    modifier = Modifier.size(28.dp),
                )
                Column {
                    Text(
                        text = settings.launcherStyle.label,
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.Bold,
                    )
                    Text(
                        text = settings.launcherStyle.tagline,
                        style = MaterialTheme.typography.bodySmall,
                    )
                }
            }
        }
    }

    LauncherStyle.entries.forEach { style ->
        val selected = settings.launcherStyle == style
        val icon = when (style) {
            LauncherStyle.EXPRESSIVE -> Icons.Default.AutoAwesome
            LauncherStyle.LIQUID_GLASS -> Icons.Default.BlurOn
            LauncherStyle.LITE -> Icons.Default.Bolt
        }
        val title = when (style) {
            LauncherStyle.EXPRESSIVE -> "Material You (Expressive)"
            LauncherStyle.LIQUID_GLASS -> "Liquid Glass"
            LauncherStyle.LITE -> "Material You Lite"
        }
        Surface(
            shape = RoundedCornerShape(18.dp),
            color = if (selected) {
                MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.7f)
            } else {
                MaterialTheme.colorScheme.surfaceContainerLow
            },
            border = if (selected) BorderStroke(1.5.dp, MaterialTheme.colorScheme.primary) else null,
            modifier = Modifier
                .fillMaxWidth()
                .clickable { onUpdate { it.copy(launcherStyle = style) } },
        ) {
            Row(
                modifier = Modifier.padding(14.dp),
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Icon(
                    imageVector = icon,
                    contentDescription = null,
                    tint = if (selected) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.onSurfaceVariant,
                )
                Spacer(modifier = Modifier.width(12.dp))
                Column(modifier = Modifier.weight(1f)) {
                    Text(title, style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.SemiBold)
                    Text(style.tagline, style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                }
                RadioButton(
                    selected = selected,
                    onClick = { onUpdate { it.copy(launcherStyle = style) } },
                )
            }
        }
    }

    SwitchPreferenceRow(
        title = "Wallpaper dynamic colors (Material You)",
        subtitle = "Adapt clock, icon tiles & search bar from wallpaper",
        checked = settings.useDynamicColors,
        onCheckedChange = { checked -> onUpdate { it.copy(useDynamicColors = checked) } },
    )
}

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
            modifier = Modifier.fillMaxWidth(),
        ) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(vertical = 14.dp, horizontal = 8.dp),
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

    IconPackOption.entries
        .filter { it != IconPackOption.CUSTOM_PACK || installedPacks.isNotEmpty() }
        .forEach { packMode ->
            val selected = settings.iconPackMode == packMode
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
                    .clickable {
                        onUpdate { cur ->
                            val firstPack = if (packMode == IconPackOption.CUSTOM_PACK && cur.customIconPackPackage.isBlank()) {
                                installedPacks.firstOrNull()?.packageName.orEmpty()
                            } else {
                                cur.customIconPackPackage
                            }
                            cur.copy(iconPackMode = packMode, customIconPackPackage = firstPack)
                        }
                    },
            ) {
                Row(
                    modifier = Modifier.padding(14.dp),
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    Column(modifier = Modifier.weight(1f)) {
                        Text(packMode.label, fontWeight = FontWeight.SemiBold)
                        Text(
                            packMode.description,
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                        )
                    }
                    RadioButton(
                        selected = selected,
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
        }

    if (settings.iconPackMode == IconPackOption.CUSTOM_PACK && installedPacks.isNotEmpty()) {
        installedPacks.forEach { pack ->
            RadioOptionRow(
                label = "Use pack: ${pack.label}",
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

    Text("Icon shape", style = MaterialTheme.typography.labelLarge, color = MaterialTheme.colorScheme.primary)
    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
        listOf(
            IconShapeOption.ROUNDED_SQUARE,
            IconShapeOption.SQUIRCLE,
            IconShapeOption.CIRCLE,
            IconShapeOption.CLOVER,
        ).forEach { shape ->
            FilterChip(
                selected = settings.iconShape == shape,
                onClick = { onUpdate { it.copy(iconShape = shape) } },
                label = { Text(shape.label) },
            )
        }
    }
}
