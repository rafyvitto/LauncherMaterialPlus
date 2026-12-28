package com.rafyvitto.MotoFoldcher.ui.fold

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.items
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Check
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.Refresh
import androidx.compose.material.icons.filled.Search
import androidx.compose.material3.Button
import androidx.compose.material3.Checkbox
import androidx.compose.material3.Switch
import androidx.compose.material3.FilterChip
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.RadioButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.produceState
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.FilterQuality
import androidx.compose.ui.graphics.ImageBitmap
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.window.Dialog
import androidx.compose.ui.window.DialogProperties
import androidx.compose.ui.res.stringResource
import com.rafyvitto.MotoFoldcher.R
import com.rafyvitto.MotoFoldcher.fold.AppIconCache
import com.rafyvitto.MotoFoldcher.fold.AppInfo
import com.rafyvitto.MotoFoldcher.fold.FolderGesture
import com.rafyvitto.MotoFoldcher.fold.FolderPopupMode
import com.rafyvitto.MotoFoldcher.fold.FolderPreviewGrid
import com.rafyvitto.MotoFoldcher.fold.HomeFolderEntry
import com.rafyvitto.MotoFoldcher.fold.IconPackOption
import com.rafyvitto.MotoFoldcher.fold.InstalledIconPack
import com.rafyvitto.MotoFoldcher.fold.LauncherSettings
import com.rafyvitto.MotoFoldcher.fold.rememberResolvedAppIcon
import com.rafyvitto.MotoFoldcher.ui.theme.ExpressiveButtonGroupItem
import com.rafyvitto.MotoFoldcher.ui.theme.ExpressiveConnectedButtonGroup
import com.rafyvitto.MotoFoldcher.ui.theme.LocalThemeSpec
import com.rafyvitto.MotoFoldcher.ui.theme.ThemedPanel
import com.rafyvitto.MotoFoldcher.ui.theme.rememberAccentColors
import com.rafyvitto.MotoFoldcher.ui.theme.toExpressiveShape
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext

/**
 * Material 3 Expressive dialog for editing a Home/Dock app icon:
 * rename its display label, pick an alternate icon from any installed icon pack, or reset to default.
 */
@Composable
fun EditAppIconDialog(
    app: AppInfo,
    settings: LauncherSettings,
    onSave: (customLabel: String?, customIconSpec: String?) -> Unit,
    onDismiss: () -> Unit,
) {
    val context = LocalContext.current
    val initialCustomLabel = settings.customAppLabels[app.packageName].orEmpty()
    val initialCustomIcon = settings.customAppIcons[app.packageName].orEmpty()

    var labelText by remember(app.packageName) {
        mutableStateOf(initialCustomLabel.ifBlank { app.label })
    }
    var selectedIconSpec by remember(app.packageName) { mutableStateOf(initialCustomIcon) }

    var installedPacks by remember { mutableStateOf<List<InstalledIconPack>>(emptyList()) }
    var selectedPackPkg by remember {
        mutableStateOf(
            initialCustomIcon.substringBefore('|', "").ifBlank { settings.customIconPackPackage },
        )
    }
    var packDrawables by remember { mutableStateOf<List<String>>(emptyList()) }
    var iconQuery by remember(app.packageName) { mutableStateOf("") }

    LaunchedEffect(Unit) {
        val packs = withContext(Dispatchers.IO) {
            AppIconCache.discoverInstalledIconPacks(context)
        }
        installedPacks = packs
        if (selectedPackPkg.isBlank() || packs.none { it.packageName == selectedPackPkg }) {
            selectedPackPkg = packs.firstOrNull()?.packageName.orEmpty()
        }
    }

    LaunchedEffect(selectedPackPkg) {
        packDrawables = if (selectedPackPkg.isNotBlank()) {
            AppIconCache.listIconPackDrawables(context, selectedPackPkg)
        } else {
            emptyList()
        }
    }

    val filteredDrawables = remember(packDrawables, iconQuery, app.label) {
        val q = iconQuery.trim().lowercase()
        val list = if (q.isEmpty()) {
            // Prioritize icons loosely matching the app's name first so relevant picks appear at top!
            val hint = app.label.lowercase().replace(" ", "")
            val matching = packDrawables.filter { it.lowercase().contains(hint.take(4)) }
            (matching + packDrawables).distinct()
        } else {
            packDrawables.filter { it.lowercase().contains(q) }
        }
        list.take(120)
    }

    val previewShape = remember(settings.iconShape) { settings.iconShape.toExpressiveShape() }
    val needMono = settings.iconPackMode == IconPackOption.MATERIAL_YOU ||
        settings.iconPackMode == IconPackOption.MONOCHROME_INK
    val previewResolved = rememberResolvedAppIcon(
        packageName = app.packageName,
        customPackPkg = if (settings.iconPackMode == IconPackOption.CUSTOM_PACK) settings.customIconPackPackage else "",
        activityName = app.activityName,
        needMonochrome = needMono,
        customIconSpec = selectedIconSpec,
    )

    val spec = LocalThemeSpec.current
    val accent = rememberAccentColors()
    val dialogShape = RoundedCornerShape(spec.uniformCorner ?: 28.dp)

    Dialog(
        onDismissRequest = onDismiss,
        properties = DialogProperties(usePlatformDefaultWidth = false),
    ) {
        ThemedPanel(
            shape = dialogShape,
            settings = settings,
            expressiveColor = if (spec.accentChrome) accent.sheet else MaterialTheme.colorScheme.surfaceContainerHigh,
            contentColor = if (spec.accentChrome) accent.onSheet else MaterialTheme.colorScheme.onSurface,
            alphaOverride = when {
                spec.frosted -> (settings.glassOpacity + 0.24f).coerceIn(0.48f, 0.78f)
                spec.glass -> (settings.glassOpacity + 0.50f).coerceIn(0.72f, 0.94f)
                else -> 0.98f
            },
            modifier = Modifier
                .fillMaxWidth(0.92f)
                .heightIn(max = 620.dp)
                .then(
                    if (!spec.isTranslucent) {
                        Modifier.border(
                            width = 1.dp,
                            color = MaterialTheme.colorScheme.outlineVariant.copy(alpha = if (spec.lite) 0.55f else 0.35f),
                            shape = dialogShape,
                        )
                    } else {
                        Modifier
                    },
                ),
        ) {
            Column(
                modifier = Modifier.padding(20.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp),
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween,
                ) {
                    Text(
                        text = stringResource(R.string.editor_edit_icon),
                        style = MaterialTheme.typography.titleLarge,
                        fontWeight = if (spec.boldHeadlines) FontWeight.ExtraBold else FontWeight.SemiBold,
                    )
                    IconButton(onClick = onDismiss) {
                        Icon(Icons.Default.Close, contentDescription = stringResource(R.string.action_close))
                    }
                }

                // Live Preview + Label editor
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(14.dp),
                ) {
                    Box(
                        modifier = Modifier
                            .size(60.dp)
                            .clip(previewShape)
                            .background(MaterialTheme.colorScheme.surfaceContainerHighest)
                            .border(1.5.dp, MaterialTheme.colorScheme.primary, previewShape),
                        contentAlignment = Alignment.Center,
                    ) {
                        previewResolved?.fullBitmap?.let { bmp ->
                            Image(
                                bitmap = bmp,
                                contentDescription = labelText,
                                filterQuality = FilterQuality.Medium,
                                modifier = Modifier.fillMaxSize(),
                            )
                        }
                    }

                    OutlinedTextField(
                        value = labelText,
                        onValueChange = { labelText = it },
                        label = { Text(stringResource(R.string.editor_app_label)) },
                        singleLine = true,
                        trailingIcon = if (labelText != app.label) {
                            {
                                IconButton(onClick = { labelText = app.label }) {
                                    Icon(Icons.Default.Refresh, contentDescription = stringResource(R.string.editor_reset_label_cd))
                                }
                            }
                        } else null,
                        modifier = Modifier.weight(1f),
                    )
                }

                HorizontalDivider()

                // Custom icon pack picker
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween,
                ) {
                    Text(
                        text = stringResource(R.string.editor_custom_icon),
                        style = MaterialTheme.typography.titleSmall,
                        fontWeight = FontWeight.SemiBold,
                    )
                    if (selectedIconSpec.isNotBlank()) {
                        TextButton(onClick = { selectedIconSpec = "" }) {
                            Icon(Icons.Default.Refresh, contentDescription = null, modifier = Modifier.size(16.dp))
                            Spacer(modifier = Modifier.width(4.dp))
                            Text(stringResource(R.string.editor_default_icon))
                        }
                    }
                }

                if (installedPacks.isNotEmpty()) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .horizontalScroll(rememberScrollState()),
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                    ) {
                        installedPacks.forEach { pack ->
                            FilterChip(
                                selected = selectedPackPkg == pack.packageName,
                                onClick = { selectedPackPkg = pack.packageName },
                                label = { Text(pack.label, maxLines = 1, overflow = TextOverflow.Ellipsis) },
                            )
                        }
                    }

                    OutlinedTextField(
                        value = iconQuery,
                        onValueChange = { iconQuery = it },
                        placeholder = { Text(stringResource(R.string.editor_search_pack_icons)) },
                        leadingIcon = { Icon(Icons.Default.Search, contentDescription = null) },
                        trailingIcon = if (iconQuery.isNotEmpty()) {
                            {
                                IconButton(onClick = { iconQuery = "" }) {
                                    Icon(Icons.Default.Close, contentDescription = stringResource(R.string.action_clear))
                                }
                            }
                        } else null,
                        singleLine = true,
                        modifier = Modifier.fillMaxWidth(),
                    )

                    LazyVerticalGrid(
                        columns = GridCells.Fixed(5),
                        contentPadding = PaddingValues(vertical = 4.dp),
                        verticalArrangement = Arrangement.spacedBy(10.dp),
                        horizontalArrangement = Arrangement.spacedBy(10.dp),
                        modifier = Modifier
                            .fillMaxWidth()
                            .weight(1f, fill = false)
                            .heightIn(min = 120.dp, max = 220.dp),
                    ) {
                        items(
                            items = filteredDrawables,
                            key = { "$selectedPackPkg|$it" },
                            contentType = { "pack_drawable_preview" },
                        ) { drawableName ->
                            val spec = "$selectedPackPkg|$drawableName"
                            val isSelected = selectedIconSpec == spec
                            IconPackChoiceCell(
                                packPkg = selectedPackPkg,
                                drawableName = drawableName,
                                selected = isSelected,
                                onClick = { selectedIconSpec = spec },
                            )
                        }
                    }
                } else {
                    Text(
                        text = stringResource(R.string.editor_no_icon_packs),
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                    )
                }

                // Actions
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    TextButton(
                        onClick = {
                            onSave(null, null)
                        },
                    ) {
                        Text(stringResource(R.string.action_reset_all))
                    }
                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        OutlinedButton(onClick = onDismiss) {
                            Text(stringResource(R.string.action_cancel))
                        }
                        Button(
                            onClick = {
                                val trimmed = labelText.trim()
                                val finalLabel = if (trimmed.isEmpty() || trimmed == app.label) null else trimmed
                                val finalIcon = selectedIconSpec.ifBlank { null }
                                onSave(finalLabel, finalIcon)
                            },
                        ) {
                            Text(stringResource(R.string.action_save))
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun IconPackChoiceCell(
    packPkg: String,
    drawableName: String,
    selected: Boolean,
    onClick: () -> Unit,
) {
    val context = LocalContext.current
    val bmp by produceState<ImageBitmap?>(initialValue = null, packPkg, drawableName) {
        value = AppIconCache.loadIconPackDrawableBitmap(context, packPkg, drawableName)
    }

    Box(
        modifier = Modifier
            .size(48.dp)
            .clip(RoundedCornerShape(14.dp))
            .background(
                if (selected) MaterialTheme.colorScheme.primaryContainer
                else MaterialTheme.colorScheme.surfaceContainerLow,
            )
            .border(
                width = if (selected) 2.dp else 1.dp,
                color = if (selected) MaterialTheme.colorScheme.primary
                else MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.4f),
                shape = RoundedCornerShape(14.dp),
            )
            .clickable(onClick = onClick)
            .padding(6.dp),
        contentAlignment = Alignment.Center,
    ) {
        bmp?.let {
            Image(
                bitmap = it,
                contentDescription = drawableName,
                filterQuality = FilterQuality.Low,
                modifier = Modifier.fillMaxSize(),
            )
        }
        if (selected) {
            Box(
                modifier = Modifier
                    .align(Alignment.BottomEnd)
                    .size(16.dp)
                    .clip(CircleShape)
                    .background(MaterialTheme.colorScheme.primary),
                contentAlignment = Alignment.Center,
            ) {
                Icon(
                    imageVector = Icons.Default.Check,
                    contentDescription = null,
                    tint = MaterialTheme.colorScheme.onPrimary,
                    modifier = Modifier.size(11.dp),
                )
            }
        }
    }
}

/**
 * Material 3 Expressive dialog for editing a Home Screen folder:
 * rename folder, toggle paginated vs scrolling folder window, add/remove apps, or delete folder.
 */
@Composable
fun EditFolderDialog(
    folder: HomeFolderEntry,
    allApps: List<AppInfo>,
    settings: LauncherSettings,
    /** [edited] carries the new title, apps, gestures and preview; [popupMode] is the global window layout. */
    onSave: (edited: HomeFolderEntry, popupMode: FolderPopupMode) -> Unit,
    onDelete: () -> Unit,
    onDismiss: () -> Unit,
    /** Tap / swipe gestures only exist on Home folder icons (the drawer scrolls vertically). */
    showGestures: Boolean = true,
    /** Folders this one can be moved into ("Location"); empty hides the choice unless it is nested already. */
    locationOptions: List<HomeFolderEntry> = emptyList(),
) {
    var titleText by remember(folder.id) { mutableStateOf(folder.title) }
    var selectedPackages by remember(folder.id) { mutableStateOf(folder.packages.toList()) }
    var popupMode by remember(folder.id, settings.folderPopupMode) { mutableStateOf(settings.folderPopupMode) }
    var appQuery by remember(folder.id) { mutableStateOf("") }
    var coverMode by remember(folder.id) { mutableStateOf(folder.coverMode) }
    var swipeUp by remember(folder.id) { mutableStateOf(folder.swipeUpAction) }
    var swipeDown by remember(folder.id) { mutableStateOf(folder.swipeDownAction) }
    var previewGrid by remember(folder.id) { mutableStateOf(folder.previewGrid) }
    var showOptionsTab by remember(folder.id) { mutableStateOf(false) }
    var parentId by remember(folder.id) { mutableStateOf(folder.parentId) }
    var large by remember(folder.id) { mutableStateOf(folder.large) }

    val selectedSet = remember(selectedPackages) { selectedPackages.toSet() }
    val sortedApps = remember(allApps, appQuery, selectedSet) {
        val q = appQuery.trim().lowercase()
        val matching = if (q.isEmpty()) {
            allApps
        } else {
            allApps.filter {
                it.label.lowercase().contains(q) ||
                    settings.customAppLabels[it.packageName]?.lowercase()?.contains(q) == true
            }
        }
        matching.sortedWith(
            compareByDescending<AppInfo> { selectedSet.contains(it.packageName) }
                .thenBy { (settings.customAppLabels[it.packageName] ?: it.label).lowercase() },
        )
    }

    val spec = LocalThemeSpec.current
    val accent = rememberAccentColors()
    val dialogShape = RoundedCornerShape(spec.uniformCorner ?: 28.dp)
    val modeCardShape = RoundedCornerShape(spec.uniformCorner?.let { (it - 2.dp).coerceAtLeast(10.dp) } ?: 14.dp)

    Dialog(
        onDismissRequest = onDismiss,
        properties = DialogProperties(usePlatformDefaultWidth = false),
    ) {
        ThemedPanel(
            shape = dialogShape,
            settings = settings,
            expressiveColor = if (spec.accentChrome) accent.sheet else MaterialTheme.colorScheme.surfaceContainerHigh,
            contentColor = if (spec.accentChrome) accent.onSheet else MaterialTheme.colorScheme.onSurface,
            alphaOverride = when {
                spec.frosted -> (settings.glassOpacity + 0.24f).coerceIn(0.48f, 0.78f)
                spec.glass -> (settings.glassOpacity + 0.50f).coerceIn(0.72f, 0.94f)
                else -> 0.98f
            },
            modifier = Modifier
                .fillMaxWidth(0.92f)
                .heightIn(max = 640.dp)
                .then(
                    if (!spec.isTranslucent) {
                        Modifier.border(
                            width = 1.dp,
                            color = MaterialTheme.colorScheme.outlineVariant.copy(alpha = if (spec.lite) 0.55f else 0.35f),
                            shape = dialogShape,
                        )
                    } else {
                        Modifier
                    },
                ),
        ) {
            Column(
                modifier = Modifier.padding(20.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp),
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween,
                ) {
                    Column {
                        Text(
                            text = stringResource(R.string.menu_edit_folder),
                            style = MaterialTheme.typography.titleLarge,
                            fontWeight = if (spec.boldHeadlines) FontWeight.ExtraBold else FontWeight.SemiBold,
                        )
                        Text(
                            text = stringResource(R.string.label_apps_selected, selectedPackages.size),
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                        )
                    }
                    Row {
                        IconButton(onClick = onDelete) {
                            Icon(
                                imageVector = Icons.Default.Delete,
                                contentDescription = stringResource(R.string.menu_delete_folder),
                                tint = MaterialTheme.colorScheme.error,
                            )
                        }
                        IconButton(onClick = onDismiss) {
                            Icon(Icons.Default.Close, contentDescription = stringResource(R.string.action_close))
                        }
                    }
                }

                OutlinedTextField(
                    value = titleText,
                    onValueChange = { titleText = it },
                    label = { Text(stringResource(R.string.editor_folder_name)) },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth(),
                )

                ExpressiveConnectedButtonGroup(
                    items = listOf(
                        ExpressiveButtonGroupItem(false, stringResource(R.string.editor_tab_apps)),
                        ExpressiveButtonGroupItem(
                            true,
                            stringResource(if (showGestures) R.string.editor_tab_gestures_look else R.string.editor_tab_look),
                        ),
                    ),
                    selectedValue = showOptionsTab,
                    onSelect = { showOptionsTab = it },
                    height = 40.dp,
                )

                if (showOptionsTab) {
                    FolderOptionsSection(
                        popupMode = popupMode,
                        onPopupMode = { popupMode = it },
                        previewGrid = previewGrid,
                        onPreviewGrid = { previewGrid = it },
                        showGestures = showGestures,
                        coverMode = coverMode,
                        onCoverMode = { coverMode = it },
                        swipeUp = swipeUp,
                        onSwipeUp = { swipeUp = it },
                        swipeDown = swipeDown,
                        onSwipeDown = { swipeDown = it },
                        locationOptions = if (locationOptions.isNotEmpty() || folder.parentId != null) locationOptions else null,
                        parentId = parentId,
                        onParentId = { parentId = it },
                        // Only folders placed on Home can be large.
                        large = if (showGestures && parentId == null) large else null,
                        onLarge = { large = it },
                        modifier = Modifier.weight(1f, fill = false),
                    )
                }

                if (!showOptionsTab) {
                OutlinedTextField(
                    value = appQuery,
                    onValueChange = { appQuery = it },
                    placeholder = { Text(stringResource(R.string.editor_search_apps_folder)) },
                    leadingIcon = { Icon(Icons.Default.Search, contentDescription = null) },
                    trailingIcon = if (appQuery.isNotEmpty()) {
                        {
                            IconButton(onClick = { appQuery = "" }) {
                                Icon(Icons.Default.Close, contentDescription = stringResource(R.string.action_clear))
                            }
                        }
                    } else null,
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth(),
                )

                LazyColumn(
                    verticalArrangement = Arrangement.spacedBy(4.dp),
                    modifier = Modifier
                        .fillMaxWidth()
                        .weight(1f, fill = false)
                        .heightIn(min = 140.dp, max = 260.dp),
                ) {
                    items(
                        items = sortedApps,
                        key = { it.packageName },
                        contentType = { "edit_folder_app_row" },
                    ) { app ->
                        val checked = selectedSet.contains(app.packageName)
                        val displayLabel = settings.customAppLabels[app.packageName] ?: app.label
                        val customIcon = settings.customAppIcons[app.packageName].orEmpty()
                        val resolved = rememberResolvedAppIcon(
                            packageName = app.packageName,
                            customPackPkg = if (settings.iconPackMode == IconPackOption.CUSTOM_PACK) settings.customIconPackPackage else "",
                            activityName = app.activityName,
                            customIconSpec = customIcon,
                        )
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .clip(RoundedCornerShape(12.dp))
                                .clickable {
                                    selectedPackages = if (checked) {
                                        selectedPackages.filterNot { it == app.packageName }
                                    } else {
                                        selectedPackages + app.packageName
                                    }
                                }
                                .padding(horizontal = 8.dp, vertical = 6.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(12.dp),
                        ) {
                            Box(
                                modifier = Modifier
                                    .size(34.dp)
                                    .clip(RoundedCornerShape(10.dp))
                                    .background(MaterialTheme.colorScheme.surfaceContainerHighest),
                                contentAlignment = Alignment.Center,
                            ) {
                                resolved?.fullBitmap?.let { bmp ->
                                    Image(
                                        bitmap = bmp,
                                        contentDescription = displayLabel,
                                        filterQuality = FilterQuality.Low,
                                        modifier = Modifier.fillMaxSize(),
                                    )
                                }
                            }
                            Text(
                                text = displayLabel,
                                style = MaterialTheme.typography.bodyMedium,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis,
                                modifier = Modifier.weight(1f),
                            )
                            Checkbox(
                                checked = checked,
                                onCheckedChange = { nowChecked ->
                                    selectedPackages = if (nowChecked) {
                                        if (selectedSet.contains(app.packageName)) selectedPackages else selectedPackages + app.packageName
                                    } else {
                                        selectedPackages.filterNot { it == app.packageName }
                                    }
                                },
                            )
                        }
                    }
                }
                } // Apps tab

                val defaultFolderTitle = stringResource(R.string.label_folder_default)
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.End,
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    OutlinedButton(onClick = onDismiss) {
                        Text(stringResource(R.string.action_cancel))
                    }
                    Spacer(modifier = Modifier.width(8.dp))
                    Button(
                        enabled = selectedPackages.isNotEmpty(),
                        onClick = {
                            onSave(
                                folder.copy(
                                    title = titleText.trim().ifBlank { defaultFolderTitle },
                                    packages = selectedPackages.distinct(),
                                    coverMode = coverMode,
                                    swipeUpAction = swipeUp,
                                    // Cover mode already opens on swipe up; a second "open" on swipe down is dropped.
                                    swipeDownAction = if (coverMode && swipeDown == FolderGesture.OPEN) FolderGesture.NONE else swipeDown,
                                    previewGrid = previewGrid,
                                    parentId = parentId,
                                    large = large && parentId == null && showGestures,
                                ),
                                popupMode,
                            )
                        },
                    ) {
                        Text(stringResource(R.string.action_save))
                    }
                }
            }
        }
    }
}

/** Labels for the [FolderGesture] values offered in the folder edit dialog. */
private fun folderGestureItems(includeOpen: Boolean): List<ExpressiveButtonGroupItem<Int>> = buildList {
    add(ExpressiveButtonGroupItem(FolderGesture.NONE, "None"))
    add(ExpressiveButtonGroupItem(0, "1st app"))
    add(ExpressiveButtonGroupItem(1, "2nd app"))
    if (includeOpen) add(ExpressiveButtonGroupItem(FolderGesture.OPEN, "Open"))
}

/** "Gestures & look" tab of the folder edit dialog. */
@Composable
private fun FolderOptionsSection(
    popupMode: FolderPopupMode,
    onPopupMode: (FolderPopupMode) -> Unit,
    previewGrid: FolderPreviewGrid,
    onPreviewGrid: (FolderPreviewGrid) -> Unit,
    showGestures: Boolean,
    coverMode: Boolean,
    onCoverMode: (Boolean) -> Unit,
    swipeUp: Int,
    onSwipeUp: (Int) -> Unit,
    swipeDown: Int,
    onSwipeDown: (Int) -> Unit,
    /** Null hides the "Location" choice. */
    locationOptions: List<HomeFolderEntry>?,
    parentId: String?,
    onParentId: (String?) -> Unit,
    /** Null hides the "Large folder" switch. */
    large: Boolean?,
    onLarge: (Boolean) -> Unit,
    modifier: Modifier = Modifier,
) {
    @Composable
    fun Label(text: String, hint: String? = null) {
        Column {
            Text(text = text, style = MaterialTheme.typography.labelLarge, fontWeight = FontWeight.SemiBold)
            if (hint != null) {
                Text(
                    text = hint,
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
            }
        }
    }

    Column(
        modifier = modifier.verticalScroll(rememberScrollState()),
        verticalArrangement = Arrangement.spacedBy(12.dp),
    ) {
        if (large != null) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Box(modifier = Modifier.weight(1f).padding(end = 12.dp)) {
                    Label(stringResource(R.string.editor_large_folder), stringResource(R.string.editor_large_folder_hint))
                }
                Switch(checked = large, onCheckedChange = onLarge)
            }
        }

        if (showGestures) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Box(modifier = Modifier.weight(1f).padding(end = 12.dp)) {
                    Label(stringResource(R.string.editor_cover_mode), stringResource(R.string.editor_cover_mode_hint))
                }
                Switch(checked = coverMode, onCheckedChange = onCoverMode)
            }

            Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                Label(
                    stringResource(R.string.editor_swipe_up_icon),
                    if (coverMode) stringResource(R.string.editor_swipe_up_cover_hint) else null,
                )
                if (!coverMode) {
                    ExpressiveConnectedButtonGroup(
                        items = folderGestureItems(includeOpen = true),
                        selectedValue = swipeUp,
                        onSelect = onSwipeUp,
                        height = 40.dp,
                    )
                }
            }

            Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                Label(stringResource(R.string.editor_swipe_down_icon))
                ExpressiveConnectedButtonGroup(
                    items = folderGestureItems(includeOpen = !coverMode),
                    selectedValue = if (coverMode && swipeDown == FolderGesture.OPEN) FolderGesture.NONE else swipeDown,
                    onSelect = onSwipeDown,
                    height = 40.dp,
                )
            }
            HorizontalDivider()
        }

        if (locationOptions != null) {
            val defaultFolderTitle = stringResource(R.string.label_folder_default)
            Column(verticalArrangement = Arrangement.spacedBy(2.dp)) {
                Label(stringResource(R.string.editor_location), stringResource(R.string.editor_location_hint))
                @Composable
                fun LocationRow(id: String?, title: String) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clip(RoundedCornerShape(12.dp))
                            .clickable { onParentId(id) }
                            .padding(horizontal = 4.dp, vertical = 2.dp),
                        verticalAlignment = Alignment.CenterVertically,
                    ) {
                        RadioButton(selected = parentId == id, onClick = { onParentId(id) })
                        Text(text = title, style = MaterialTheme.typography.bodyMedium, maxLines = 1, overflow = TextOverflow.Ellipsis)
                    }
                }
                LocationRow(null, stringResource(R.string.editor_location_home))
                locationOptions.forEach { option ->
                    LocationRow(
                        option.id,
                        stringResource(R.string.editor_location_inside, option.title.ifBlank { defaultFolderTitle }),
                    )
                }
            }
            HorizontalDivider()
        }

        Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
            Label(stringResource(R.string.editor_folder_preview), stringResource(R.string.editor_folder_preview_hint))
            ExpressiveConnectedButtonGroup(
                items = FolderPreviewGrid.entries.map { ExpressiveButtonGroupItem(it, it.label) },
                selectedValue = previewGrid,
                onSelect = onPreviewGrid,
                height = 40.dp,
            )
        }

        Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
            Label(stringResource(R.string.editor_folder_window_layout), stringResource(R.string.editor_folder_window_layout_hint))
            ExpressiveConnectedButtonGroup(
                items = FolderPopupMode.entries.map { ExpressiveButtonGroupItem(it, it.label) },
                selectedValue = popupMode,
                onSelect = onPopupMode,
                height = 40.dp,
            )
        }
    }
}
