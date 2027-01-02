package com.rafyvitto.MotoFoldcher.ui.fold

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.Info
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.RadioButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import com.rafyvitto.MotoFoldcher.ui.theme.ExpressiveSlider as Slider
import com.rafyvitto.MotoFoldcher.ui.theme.ExpressiveSwitch as Switch
import androidx.compose.runtime.Composable
import androidx.compose.runtime.State
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.rafyvitto.MotoFoldcher.fold.FlexStandByClockStyle
import com.rafyvitto.MotoFoldcher.fold.FlexStandByMode
import com.rafyvitto.MotoFoldcher.fold.FlexStandByScene
import com.rafyvitto.MotoFoldcher.fold.FoldAfterFold
import com.rafyvitto.MotoFoldcher.fold.FoldDockMode
import com.rafyvitto.MotoFoldcher.fold.FoldDrawerLayout
import com.rafyvitto.MotoFoldcher.fold.FoldHomeLayout
import com.rafyvitto.MotoFoldcher.fold.FoldOption
import com.rafyvitto.MotoFoldcher.fold.FoldPageOrder
import com.rafyvitto.MotoFoldcher.fold.FoldTransitionMath
import com.rafyvitto.MotoFoldcher.fold.FoldTransitionStyle
import com.rafyvitto.MotoFoldcher.fold.FoldTunables
import com.rafyvitto.MotoFoldcher.fold.HingeAngleState
import com.rafyvitto.MotoFoldcher.fold.LauncherSettings
import kotlin.math.roundToInt

@Composable
fun FoldableSettingsSheet(
    settings: LauncherSettings,
    hingeAngleState: HingeAngleState,
    onUpdate: ((LauncherSettings) -> LauncherSettings) -> Unit,
    onTryAnimation: () -> Unit,
    modifier: Modifier = Modifier,
    includeGridSliders: Boolean = true,
) {
    val previewTime = rememberFoldPreviewTime(animationSpeed = settings.foldAnimationSpeed)
    val scrollState = rememberScrollState()

    Column(
        modifier = modifier
            .fillMaxWidth()
            .verticalScroll(scrollState)
            .padding(horizontal = 20.dp, vertical = 12.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp),
    ) {
        Text(
            text = "Foldable screen",
            style = MaterialTheme.typography.headlineSmall,
            fontWeight = FontWeight.Bold,
        )

        FoldPreviewHeader(
            homeLayout = settings.homeLayout,
            transitionStyle = settings.transitionStyle,
            onTryOnHome = onTryAnimation,
            previewTime = previewTime,
        )

        SectionHeading("Large screen")

        FoldOptionGridPicker(
            title = "Home screen",
            options = FoldHomeLayout.entries,
            selected = settings.homeLayout,
            previewAnimation = settings.transitionStyle,
            previewTime = previewTime,
            onSelect = { selected -> onUpdate { it.withHomeLayout(selected) } },
        )

        val showPageOrder = settings.homeLayout == FoldHomeLayout.PAGES ||
            settings.homeLayout == FoldHomeLayout.EXPAND ||
            settings.homeLayout == FoldHomeLayout.INDEPENDENT ||
            settings.drawerLayout == FoldDrawerLayout.PAGES
        AnimatedVisibility(visible = showPageOrder) {
            FoldOptionGridPicker(
                title = "Page order",
                options = FoldPageOrder.entries,
                selected = settings.pageOrder,
                previewAnimation = null,
                previewTime = previewTime,
                onSelect = { selected -> onUpdate { it.copy(pageOrder = selected) } },
            )
        }

        FoldOptionGridPicker(
            title = "Dock",
            options = FoldDockMode.entries,
            selected = settings.dockMode,
            previewAnimation = null,
            previewTime = previewTime,
            onSelect = { selected -> onUpdate { it.copy(dockMode = selected) } },
        )

        FoldInfoBanner(
            text = "Extra dock icons are hidden on the cover screen and come back when you unfold. Nothing is deleted when you fold.",
        )

        FoldOptionGridPicker(
            title = "App drawer",
            options = FoldDrawerLayout.entries,
            selected = settings.drawerLayout,
            previewAnimation = null,
            previewTime = previewTime,
            onSelect = { selected -> onUpdate { it.copy(drawerLayout = selected) } },
        )

        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 4.dp, vertical = 6.dp),
            verticalArrangement = Arrangement.spacedBy(4.dp),
        ) {
            Text(
                text = "Expanded drawer columns: ${settings.drawerExpandedColumns}",
                style = MaterialTheme.typography.bodyMedium,
                fontWeight = FontWeight.SemiBold,
            )
            Text(
                text = "App columns in the unfolded Expanded drawer and the taskbar app drawer",
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
            )
            Slider(
                value = settings.drawerExpandedColumns.toFloat(),
                onValueChange = { value -> onUpdate { it.copy(drawerExpandedColumns = value.roundToInt().coerceIn(5, 8)) } },
                valueRange = 5f..8f,
                steps = 2,
            )
        }

        if (settings.drawerLayout == FoldDrawerLayout.PAGES) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 4.dp, vertical = 6.dp),
                verticalArrangement = Arrangement.spacedBy(4.dp),
            ) {
                Text(
                    text = "Two pages drawer rows: ${settings.unfoldedDrawerPagesRows}",
                    style = MaterialTheme.typography.bodyMedium,
                    fontWeight = FontWeight.SemiBold,
                )
                Text(
                    text = "Number of icon rows per page spread when unfolded",
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
                Slider(
                    value = settings.unfoldedDrawerPagesRows.toFloat(),
                    onValueChange = { value -> onUpdate { it.copy(unfoldedDrawerPagesRows = value.roundToInt().coerceIn(3, 7)) } },
                    valueRange = 3f..7f,
                    steps = 3,
                )
            }
        }

        HorizontalDivider()
        SectionHeading("Transition")

        FoldOptionGridPicker(
            title = "Animation",
            options = FoldTransitionStyle.entries,
            selected = settings.transitionStyle,
            previewAnimation = null,
            previewTime = previewTime,
            onSelect = { selected -> onUpdate { it.copy(transitionStyle = selected) } },
        )

        val effectiveUnfoldMs = FoldTransitionMath.scaledDurationMillis(
            FoldTunables.UNFOLD_DURATION_MILLIS,
            settings.foldAnimationSpeed,
        )
        Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Text(
                    text = "Animation speed",
                    style = MaterialTheme.typography.titleSmall,
                    fontWeight = FontWeight.SemiBold,
                )
                Text(
                    text = String.format(
                        java.util.Locale.US,
                        "%.2f× (%d ms)",
                        settings.foldAnimationSpeed,
                        effectiveUnfoldMs,
                    ),
                    style = MaterialTheme.typography.labelLarge,
                    color = MaterialTheme.colorScheme.primary,
                    fontWeight = FontWeight.SemiBold,
                )
            }
            Slider(
                value = settings.foldAnimationSpeed,
                onValueChange = { raw ->
                    val snapped = ((raw / 0.25f).roundToInt() * 0.25f)
                        .coerceIn(FoldTunables.MIN_ANIMATION_SPEED, FoldTunables.MAX_ANIMATION_SPEED)
                    onUpdate { it.copy(foldAnimationSpeed = snapped) }
                },
                valueRange = FoldTunables.MIN_ANIMATION_SPEED..FoldTunables.MAX_ANIMATION_SPEED,
                steps = 6,
            )
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
            ) {
                Text(
                    text = "Slower",
                    style = MaterialTheme.typography.labelSmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
                Text(
                    text = "Default (1.0×)",
                    style = MaterialTheme.typography.labelSmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
                Text(
                    text = "Faster",
                    style = MaterialTheme.typography.labelSmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
            }
        }

        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Column(modifier = Modifier.weight(1f).padding(end = 12.dp)) {
                Text(
                    text = "Follow hinge angle",
                    style = MaterialTheme.typography.titleSmall,
                    fontWeight = FontWeight.SemiBold,
                )
                Text(
                    text = when {
                        !hingeAngleState.hasSensor ->
                            "No hardware hinge sensor detected; transitions play on a ${effectiveUnfoldMs}ms timer."
                        hingeAngleState.isPostureOnly ->
                            "This device's hinge sensor reports only open and closed, so the animation plays on a timer."
                        else ->
                            "The animation follows your hand and stops when you pause."
                    },
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
            }
            Switch(
                checked = settings.trackHingeAngle,
                enabled = hingeAngleState.hasSensor && !hingeAngleState.isPostureOnly,
                onCheckedChange = { checked -> onUpdate { it.copy(trackHingeAngle = checked) } },
            )
        }

        HorizontalDivider()
        SectionHeading("Flex / Tabletop StandBy")
        StandByDeskSettingsSection(
            settings = settings,
            isFoldableDevice = true,
            onUpdate = onUpdate,
        )

        HorizontalDivider()
        SectionHeading("After folding")

        Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
            Text(
                text = "Cover screen opens on",
                style = MaterialTheme.typography.titleSmall,
                fontWeight = FontWeight.SemiBold,
            )
            FoldAfterFold.entries.forEach { option ->
                val isSelected = option == settings.afterFold
                Surface(
                    shape = RoundedCornerShape(14.dp),
                    color = if (isSelected) {
                        MaterialTheme.colorScheme.secondaryContainer.copy(alpha = 0.6f)
                    } else {
                        MaterialTheme.colorScheme.surfaceContainerLow
                    },
                    modifier = Modifier
                        .fillMaxWidth()
                        .clickable { onUpdate { it.copy(afterFold = option) } },
                ) {
                    Row(
                        modifier = Modifier.padding(horizontal = 12.dp, vertical = 10.dp),
                        verticalAlignment = Alignment.CenterVertically,
                    ) {
                        RadioButton(
                            selected = isSelected,
                            onClick = { onUpdate { it.copy(afterFold = option) } },
                        )
                        Column(modifier = Modifier.padding(start = 6.dp)) {
                            Text(option.label, style = MaterialTheme.typography.bodyMedium, fontWeight = FontWeight.Medium)
                            Text(
                                option.description,
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant,
                            )
                        }
                    }
                }
            }
        }

        if (includeGridSliders) {
            HorizontalDivider()
            SectionHeading("Grid & icons")

            Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                Text("Icon size: ${settings.iconSizeDp.roundToInt()}dp", style = MaterialTheme.typography.bodyMedium)
                Slider(
                    value = settings.iconSizeDp,
                    onValueChange = { value -> onUpdate { it.copy(iconSizeDp = value) } },
                    valueRange = 40f..68f,
                )

                Text("Cover screen columns: ${settings.coverColumns}", style = MaterialTheme.typography.bodyMedium)
                Slider(
                    value = settings.coverColumns.toFloat(),
                    onValueChange = { value -> onUpdate { it.withCoverGrid(newColumns = value.roundToInt()) } },
                    valueRange = 3f..6f,
                    steps = 2,
                )

                Text("Unfolded columns (per pane): ${settings.unfoldedColumns}", style = MaterialTheme.typography.bodyMedium)
                Slider(
                    value = settings.unfoldedColumns.toFloat(),
                    onValueChange = { value -> onUpdate { it.withUnfoldedGrid(newColumns = value.roundToInt()) } },
                    valueRange = 3f..6f,
                    steps = 2,
                )

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    Text("Show app labels", style = MaterialTheme.typography.bodyMedium)
                    Switch(
                        checked = settings.showLabels,
                        onCheckedChange = { checked -> onUpdate { it.copy(showLabels = checked) } },
                    )
                }
            }
        }

        Spacer(modifier = Modifier.height(20.dp))
    }
}

@Composable
private fun SectionHeading(text: String) {
    Text(
        text = text,
        style = MaterialTheme.typography.labelLarge,
        color = MaterialTheme.colorScheme.primary,
        fontWeight = FontWeight.SemiBold,
    )
}

@Composable
private fun FoldInfoBanner(text: String) {
    Surface(
        shape = RoundedCornerShape(12.dp),
        color = MaterialTheme.colorScheme.surfaceContainerLow,
        modifier = Modifier.fillMaxWidth(),
    ) {
        Row(
            modifier = Modifier.padding(12.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(10.dp),
        ) {
            Icon(
                imageVector = Icons.Outlined.Info,
                contentDescription = null,
                tint = MaterialTheme.colorScheme.primary,
                modifier = Modifier.size(18.dp),
            )
            Text(
                text = text,
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
            )
        }
    }
}

@Composable
internal fun <T : FoldOption> FoldOptionGridPicker(
    title: String,
    options: List<T>,
    selected: T,
    previewAnimation: FoldTransitionStyle?,
    previewTime: State<Float>,
    onSelect: (T) -> Unit,
) {
    Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
        Text(
            text = "$title: ${selected.label}",
            style = MaterialTheme.typography.titleSmall,
            fontWeight = FontWeight.SemiBold,
        )
        Text(
            text = selected.description,
            style = MaterialTheme.typography.bodySmall,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
        )

        val rows = options.chunked(2)
        rows.forEach { pair ->
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(10.dp),
            ) {
                pair.forEach { option ->
                    val isSelected = option == selected
                    Surface(
                        shape = RoundedCornerShape(16.dp),
                        color = if (isSelected) {
                            MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.55f)
                        } else {
                            MaterialTheme.colorScheme.surfaceContainerLow
                        },
                        border = if (isSelected) {
                            BorderStroke(1.5.dp, MaterialTheme.colorScheme.primary)
                        } else {
                            BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.35f))
                        },
                        modifier = Modifier
                            .weight(1f)
                            .clickable { onSelect(option) },
                    ) {
                        Column(
                            modifier = Modifier.padding(10.dp),
                            horizontalAlignment = Alignment.CenterHorizontally,
                        ) {
                            FoldPreview(
                                option = option,
                                animation = previewAnimation,
                                timeProvider = { previewTime.value },
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .aspectRatio(1.45f),
                            )
                            Spacer(modifier = Modifier.height(6.dp))
                            Text(
                                text = option.label,
                                style = MaterialTheme.typography.labelMedium,
                                fontWeight = if (isSelected) FontWeight.Bold else FontWeight.Medium,
                                color = if (isSelected) {
                                    MaterialTheme.colorScheme.onPrimaryContainer
                                } else {
                                    MaterialTheme.colorScheme.onSurface
                                },
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis,
                            )
                        }
                    }
                }
                if (pair.size == 1) {
                    Spacer(modifier = Modifier.weight(1f))
                }
            }
        }
    }
}

/**
 * Shared StandBy Desk Mode configuration card used by both the dedicated StandBy Desk Mode
 * settings screen (all phones + foldables) and the Foldable screen page.
 */
@Composable
internal fun StandByDeskSettingsSection(
    settings: LauncherSettings,
    isFoldableDevice: Boolean,
    onUpdate: ((LauncherSettings) -> LauncherSettings) -> Unit,
) {
    val ctx = androidx.compose.ui.platform.LocalContext.current
    SettingsSectionGroup(
        footer = if (isFoldableDevice) {
            "Triggers split Tabletop StandBy when half-opened horizontally, or Panoramic StandBy when charging sideways on the cover screen."
        } else {
            "Automatically turns your phone into a 20:9 Panoramic StandBy desk clock, weather, calendar, and live media hub when charging sideways — even with Auto-Rotate off."
        },
    ) {
        Box(modifier = Modifier.padding(horizontal = 16.dp, vertical = 10.dp)) {
            SwitchPreferenceRow(
                title = if (isFoldableDevice) "StandBy Desk Mode" else "Panoramic StandBy Mode",
                subtitle = if (isFoldableDevice) {
                    "Enable Tabletop & Panoramic desk clock with weather, events & media deck"
                } else {
                    "Full-screen landscape desk clock, weather, calendar & live media deck"
                },
                checked = settings.flexStandByEnabled,
                onCheckedChange = { checked -> onUpdate { it.copy(flexStandByEnabled = checked) } },
            )
        }
        SettingsRowDivider(inset = 16.dp)
        Box(modifier = Modifier.padding(horizontal = 16.dp, vertical = 10.dp)) {
            SwitchPreferenceRow(
                title = "Auto-launch when charging sideways",
                subtitle = "Opens Panoramic StandBy when plugged in horizontally on Home (works with Auto-Rotate off)",
                checked = settings.phoneStandByAutoChargingLandscape,
                onCheckedChange = { checked ->
                    onUpdate { it.copy(phoneStandByAutoChargingLandscape = checked) }
                },
            )
        }
        SettingsRowDivider(inset = 16.dp)
        Column(
            modifier = Modifier.padding(horizontal = 16.dp, vertical = 12.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp),
        ) {
            Text(
                text = "StandBy look",
                style = MaterialTheme.typography.titleSmall,
                fontWeight = FontWeight.SemiBold,
            )
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp),
            ) {
                FlexStandByMode.entries.forEach { mode ->
                    val selected = mode == settings.flexStandByMode
                    Surface(
                        shape = RoundedCornerShape(14.dp),
                        color = if (selected) {
                            MaterialTheme.colorScheme.secondaryContainer.copy(alpha = 0.72f)
                        } else {
                            MaterialTheme.colorScheme.surfaceContainerLow
                        },
                        border = BorderStroke(
                            width = if (selected) 1.5.dp else 1.dp,
                            color = if (selected) {
                                MaterialTheme.colorScheme.primary
                            } else {
                                MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.45f)
                            },
                        ),
                        modifier = Modifier
                            .weight(1f)
                            .clip(RoundedCornerShape(14.dp))
                            .clickable { onUpdate { it.copy(flexStandByMode = mode) } },
                    ) {
                        Column(
                            modifier = Modifier.padding(horizontal = 10.dp, vertical = 9.dp),
                            verticalArrangement = Arrangement.spacedBy(2.dp),
                        ) {
                            Text(
                                text = mode.label,
                                style = MaterialTheme.typography.labelLarge,
                                fontWeight = FontWeight.SemiBold,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis,
                            )
                            Text(
                                text = if (mode == FlexStandByMode.SIMPLE) "Clean OLED desk glow" else "Foldate scenes + clocks",
                                style = MaterialTheme.typography.labelSmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis,
                            )
                        }
                    }
                }
            }

            AnimatedVisibility(visible = settings.flexStandByMode == FlexStandByMode.ANIMATED) {
                Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    Text(
                        text = "Animated background (Foldate)",
                        style = MaterialTheme.typography.labelMedium,
                        fontWeight = FontWeight.SemiBold,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                    )
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .horizontalScroll(rememberScrollState()),
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                    ) {
                        FlexStandByScene.entries.forEach { scene ->
                            val selected = scene == settings.flexStandByScene
                            val swatch = Color(scene.swatchArgb)
                            Column(
                                horizontalAlignment = Alignment.CenterHorizontally,
                                verticalArrangement = Arrangement.spacedBy(4.dp),
                                modifier = Modifier
                                    .width(74.dp)
                                    .clip(RoundedCornerShape(14.dp))
                                    .clickable { onUpdate { it.copy(flexStandByScene = scene) } },
                            ) {
                                Surface(
                                    shape = RoundedCornerShape(14.dp),
                                    border = BorderStroke(
                                        width = if (selected) 2.dp else 1.dp,
                                        color = if (selected) swatch else MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.4f),
                                    ),
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .height(50.dp),
                                ) {
                                    FoldateStandByBackdrop(
                                        scene = scene,
                                        modifier = Modifier.fillMaxSize(),
                                    )
                                }
                                Text(
                                    text = scene.label,
                                    style = MaterialTheme.typography.labelSmall,
                                    fontWeight = if (selected) FontWeight.Bold else FontWeight.Normal,
                                    color = if (selected) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.onSurfaceVariant,
                                    maxLines = 1,
                                )
                            }
                        }
                    }

                    Text(
                        text = "Clock style",
                        style = MaterialTheme.typography.labelMedium,
                        fontWeight = FontWeight.SemiBold,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                    )
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .horizontalScroll(rememberScrollState()),
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                    ) {
                        FlexStandByClockStyle.entries.forEach { style ->
                            val selected = style == settings.flexStandByClockStyle
                            Surface(
                                shape = CircleShape,
                                color = if (selected) {
                                    MaterialTheme.colorScheme.secondaryContainer
                                } else {
                                    MaterialTheme.colorScheme.surfaceContainerLow
                                },
                                border = BorderStroke(
                                    width = if (selected) 1.5.dp else 1.dp,
                                    color = if (selected) {
                                        MaterialTheme.colorScheme.primary
                                    } else {
                                        MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.45f)
                                    },
                                ),
                                modifier = Modifier
                                    .clip(CircleShape)
                                    .clickable { onUpdate { it.copy(flexStandByClockStyle = style) } },
                            ) {
                                Text(
                                    text = style.label,
                                    style = MaterialTheme.typography.labelMedium,
                                    fontWeight = if (selected) FontWeight.Bold else FontWeight.Medium,
                                    modifier = Modifier.padding(horizontal = 12.dp, vertical = 6.dp),
                                )
                            }
                        }
                    }
                }
            }
        }
        SettingsRowDivider(inset = 16.dp)
        Box(modifier = Modifier.padding(horizontal = 16.dp, vertical = 10.dp)) {
            SwitchPreferenceRow(
                title = "Show seconds on clock",
                subtitle = "Display live ticking seconds on the StandBy desk clock",
                checked = settings.flexStandByShowSeconds,
                onCheckedChange = { checked -> onUpdate { it.copy(flexStandByShowSeconds = checked) } },
            )
        }
        SettingsRowDivider(inset = 16.dp)
        SettingsMenuRow(
            title = if (isFoldableDevice) "Preview StandBy Mode" else "Launch Panoramic StandBy",
            icon = Icons.Outlined.Info,
            value = "Try now",
            onClick = {
                ctx.startActivity(
                    com.rafyvitto.MotoFoldcher.MainActivity.previewFlexStandByIntent(ctx),
                )
            },
        )
        SettingsRowDivider(inset = 16.dp)
        SettingsMenuRow(
            title = "Lock-screen Screen Saver",
            icon = Icons.Outlined.Info,
            value = "Android settings",
            onClick = {
                val dreamIntent = android.content.Intent(android.provider.Settings.ACTION_DREAM_SETTINGS)
                    .addFlags(android.content.Intent.FLAG_ACTIVITY_NEW_TASK)
                val opened = runCatching { ctx.startActivity(dreamIntent); true }.getOrDefault(false)
                if (!opened) {
                    runCatching {
                        ctx.startActivity(
                            android.content.Intent(android.provider.Settings.ACTION_DISPLAY_SETTINGS)
                                .addFlags(android.content.Intent.FLAG_ACTIVITY_NEW_TASK),
                        )
                    }
                }
            },
        )
    }
}
