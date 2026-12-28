package com.rafyvitto.MotoFoldcher.ui.fold

import android.os.SystemClock
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.gestures.awaitEachGesture
import androidx.compose.foundation.gestures.awaitFirstDown
import androidx.compose.foundation.gestures.detectDragGesturesAfterLongPress
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ColumnScope
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.DragHandle
import androidx.compose.material.icons.outlined.CreateNewFolder
import androidx.compose.material.icons.outlined.Delete
import androidx.compose.material.icons.outlined.Edit
import androidx.compose.material.icons.outlined.Folder
import androidx.compose.material3.Button
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.hapticfeedback.HapticFeedback
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.window.Dialog
import androidx.compose.ui.window.DialogProperties
import androidx.compose.foundation.gestures.scrollBy
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.ui.res.stringResource
import com.rafyvitto.MotoFoldcher.R
import com.rafyvitto.MotoFoldcher.fold.AppInfo
import com.rafyvitto.MotoFoldcher.fold.DrawerItem
import com.rafyvitto.MotoFoldcher.fold.HomeFolderEntry
import com.rafyvitto.MotoFoldcher.fold.LauncherSettings
import com.rafyvitto.MotoFoldcher.ui.theme.LocalThemeSpec
import com.rafyvitto.MotoFoldcher.ui.theme.ThemedPanel
import com.rafyvitto.MotoFoldcher.ui.theme.rememberAccentColors
import com.rafyvitto.MotoFoldcher.fold.DrawerFolders
import com.rafyvitto.MotoFoldcher.fold.DrawerSortMode
import com.rafyvitto.MotoFoldcher.fold.FoldScreenState
import com.rafyvitto.MotoFoldcher.fold.HomeDragState
import kotlinx.coroutines.delay

/** Callbacks the drawer grid uses for drawer folder cells and the "Add to drawer folder" menu row. */
internal class DrawerFolderActions(
    val appByPkg: Map<String, AppInfo>,
    val onOpen: (folderId: String) -> Unit,
    val onOpenMenu: (itemKey: String) -> Unit,
    val onDismissMenu: () -> Unit,
    val onEdit: (folderId: String) -> Unit,
    val onDelete: (folderId: String) -> Unit,
    /** Null when drawer folders are unavailable. */
    val onAddToFolder: ((pkg: String) -> Unit)?,
)

/**
 * Everything drawn on top of the drawer for drawer folders: the open folder popup, the folder edit
 * dialog, the "Add to drawer folder" picker and the Arrange screen.
 */
@Composable
internal fun DrawerFolderOverlays(
    settings: LauncherSettings,
    screenState: FoldScreenState,
    dragState: HomeDragState,
    visibleApps: List<AppInfo>,
    appByPkg: Map<String, AppInfo>,
    drawerItems: List<DrawerItem>,
    haptics: HapticFeedback,
    openFolderId: String?,
    editingFolderId: String?,
    /** Unsaved folder from "New drawer folder"; added to the settings on Save. */
    draftFolder: HomeFolderEntry?,
    onClearDraft: () -> Unit,
    addToFolderPkg: String?,
    showArrange: Boolean,
    onUpdateSettings: (((LauncherSettings) -> LauncherSettings) -> Unit)?,
    onAppClick: (String) -> Unit,
    onToggleDockPin: (String) -> Unit,
    onToggleHomePin: ((String, Boolean) -> Unit)?,
    onHideApp: ((String) -> Unit)?,
    onSetOpenFolder: (String?) -> Unit,
    onSetEditingFolder: (String?) -> Unit,
    onSetAddToFolderPkg: (String?) -> Unit,
    onSetShowArrange: (Boolean) -> Unit,
) {
    val update = onUpdateSettings ?: return

    val openFolder = openFolderId?.let { id -> settings.drawerFolders.firstOrNull { it.id == id } }
    if (openFolderId != null && openFolder == null) {
        // The folder was deleted (or emptied) while open.
        LaunchedEffect(openFolderId) { onSetOpenFolder(null) }
    }
    if (openFolder != null) {
        HomeFolderPopupOverlay(
            folder = openFolder,
            appByPkg = appByPkg,
            settings = settings,
            isLargeScreen = screenState.isLargeScreen,
            dragState = dragState,
            onLaunchApp = { pkg ->
                onSetOpenFolder(null)
                onAppClick(pkg)
            },
            onEditFolder = { onSetEditingFolder(openFolder.id) },
            onEditAppIcon = null,
            onRemoveAppFromFolder = { pkg ->
                update { s -> s.copy(drawerFolders = DrawerFolders.removeFromFolder(s.drawerFolders, openFolder.id, pkg)) }
            },
            onDeleteFolder = {
                onSetOpenFolder(null)
                update { s -> s.copy(drawerFolders = s.drawerFolders.filterNot { it.id == openFolder.id }) }
            },
            onDismiss = { onSetOpenFolder(null) },
            onToggleDockPin = onToggleDockPin,
            onToggleHomePin = onToggleHomePin,
            onHideApp = onHideApp,
            allowDrag = false,
        )
    }

    val editingFolder = editingFolderId?.let { id ->
        settings.drawerFolders.firstOrNull { it.id == id } ?: draftFolder?.takeIf { it.id == id }
    }
    if (editingFolder != null) {
        EditFolderDialog(
            folder = editingFolder,
            allApps = visibleApps,
            settings = settings,
            showGestures = false,
            onSave = { edited, popupMode ->
                update { s ->
                    val pkgs = edited.packages.distinct()
                    // An app lives in one drawer folder at a time: take the chosen apps out of the others.
                    val others = s.drawerFolders
                        .filterNot { it.id == editingFolder.id }
                        .map { it.copy(packages = it.packages - pkgs.toSet()) }
                    val updated = if (pkgs.isEmpty()) {
                        others.filter { it.packages.isNotEmpty() }
                    } else {
                        val index = s.drawerFolders.indexOfFirst { it.id == editingFolder.id }
                        val saved = edited.copy(packages = pkgs)
                        val keep = others.filter { it.packages.isNotEmpty() }.toMutableList()
                        // Keep the folder's position in the list (index among the remaining folders).
                        keep.add(index.coerceIn(0, keep.size), saved)
                        keep
                    }
                    s.copy(drawerFolders = updated, folderPopupMode = popupMode)
                }
                onSetEditingFolder(null)
                onClearDraft()
            },
            onDelete = {
                update { s -> s.copy(drawerFolders = s.drawerFolders.filterNot { it.id == editingFolder.id }) }
                onSetEditingFolder(null)
                onSetOpenFolder(null)
                onClearDraft()
            },
            onDismiss = {
                onSetEditingFolder(null)
                onClearDraft()
            },
        )
    }
    // (No auto-clear when the folder is missing: a just-created folder appears a frame after the id is set.)

    if (addToFolderPkg != null) {
        val app = appByPkg[addToFolderPkg]
        AddToDrawerFolderDialog(
            appLabel = app?.let { settings.customAppLabels[it.packageName] ?: it.label }.orEmpty(),
            folders = settings.drawerFolders,
            settings = settings,
            onPickFolder = { folderId ->
                update { s -> s.copy(drawerFolders = DrawerFolders.addToFolder(s.drawerFolders, folderId, addToFolderPkg)) }
                onSetAddToFolderPkg(null)
            },
            onCreateFolder = {
                val newId = DrawerFolders.ID_PREFIX + System.currentTimeMillis()
                update { s ->
                    s.copy(drawerFolders = DrawerFolders.createFolder(s.drawerFolders, addToFolderPkg, "Folder", newId))
                }
                onSetAddToFolderPkg(null)
                // Straight into the edit dialog to name it and add more apps.
                onSetEditingFolder(newId)
            },
            onDismiss = { onSetAddToFolderPkg(null) },
        )
    }

    if (showArrange) {
        ArrangeDrawerDialog(
            items = drawerItems,
            appByPkg = appByPkg,
            settings = settings,
            haptics = haptics,
            onSave = { order ->
                update { s -> s.copy(drawerSortMode = DrawerSortMode.CUSTOM, drawerOrder = order) }
                onSetShowArrange(false)
            },
            onResetAlphabetical = {
                update { s -> s.copy(drawerSortMode = DrawerSortMode.ALPHABETICAL) }
                onSetShowArrange(false)
            },
            onDismiss = { onSetShowArrange(false) },
        )
    }
}

/**
 * A folder cell in the app drawer grid. Tap opens the folder popup; long press opens a small menu
 * (Edit / Delete). Drawer folders have no swipe gestures: the drawer itself scrolls vertically.
 */
@Composable
internal fun DrawerFolderTileHost(
    item: DrawerItem.Folder,
    appByPkg: Map<String, AppInfo>,
    iconSizeDp: Float,
    settings: LauncherSettings,
    isMenuOpen: Boolean,
    haptics: HapticFeedback,
    onOpen: () -> Unit,
    onOpenMenu: () -> Unit,
    onDismissMenu: () -> Unit,
    onEdit: () -> Unit,
    onDelete: () -> Unit,
    modifier: Modifier = Modifier,
) {
    // Drawer tiles always show their label, whatever the Home label setting is.
    val tileSettings = remember(settings) { if (settings.showLabels) settings else settings.copy(showLabels = true) }
    Box(
        modifier = modifier.pointerInput(item.key) {
            val touchSlop = viewConfiguration.touchSlop
            val longPressMs = viewConfiguration.longPressTimeoutMillis
            awaitEachGesture {
                val down = awaitFirstDown(requireUnconsumed = false)
                val start = SystemClock.uptimeMillis()
                while (true) {
                    val remaining = (longPressMs - (SystemClock.uptimeMillis() - start)).coerceAtLeast(1L)
                    val event = withTimeoutOrNull(remaining) { awaitPointerEvent() }
                    if (event == null) {
                        if (settings.dragHapticsEnabled) haptics.performHapticFeedback(HapticFeedbackType.LongPress)
                        onOpenMenu()
                        return@awaitEachGesture
                    }
                    val change = event.changes.firstOrNull { it.id == down.id } ?: return@awaitEachGesture
                    if (!change.pressed) {
                        if ((change.position - down.position).getDistance() <= touchSlop) {
                            change.consume()
                            onOpen()
                        }
                        return@awaitEachGesture
                    }
                    if ((change.position - down.position).getDistance() > touchSlop) return@awaitEachGesture
                }
            }
        },
    ) {
        HomeFolderTile(
            folder = item.folder,
            appByPkg = appByPkg,
            iconSizeDp = iconSizeDp,
            settings = tileSettings,
            onWallpaper = false,
            onClick = {},
            interactive = false,
        )
        if (isMenuOpen) {
            ThemedContextMenu(
                expanded = true,
                settings = settings,
                onDismiss = onDismissMenu,
                headerTitle = item.folder.title.ifBlank { stringResource(R.string.label_folder_default) },
                headerSubtitle = stringResource(R.string.label_apps_count, item.apps.size),
            ) {
                ThemedContextMenuRow(
                    icon = Icons.Outlined.Edit,
                    label = stringResource(R.string.menu_edit_folder),
                    onClick = { onDismissMenu(); onEdit() },
                    gestureIndex = 0,
                )
                ThemedContextMenuRow(
                    icon = Icons.Outlined.Delete,
                    label = stringResource(R.string.menu_delete_folder),
                    onClick = { onDismissMenu(); onDelete() },
                    isDestructive = true,
                    gestureIndex = 1,
                )
            }
        }
    }
}

/** Shared themed dialog frame for the drawer folder dialogs (same look as the folder edit dialog). */
@Composable
private fun DrawerDialogShell(
    title: String,
    subtitle: String?,
    settings: LauncherSettings,
    onDismiss: () -> Unit,
    content: @Composable ColumnScope.() -> Unit,
) {
    val spec = LocalThemeSpec.current
    val accent = rememberAccentColors()
    val shape = RoundedCornerShape(spec.uniformCorner ?: 28.dp)
    Dialog(onDismissRequest = onDismiss, properties = DialogProperties(usePlatformDefaultWidth = false)) {
        ThemedPanel(
            shape = shape,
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
                            shape = shape,
                        )
                    } else {
                        Modifier
                    },
                ),
        ) {
            Column(modifier = Modifier.padding(20.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = title,
                            style = MaterialTheme.typography.titleLarge,
                            fontWeight = if (spec.boldHeadlines) FontWeight.ExtraBold else FontWeight.SemiBold,
                        )
                        if (subtitle != null) {
                            Text(
                                text = subtitle,
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant,
                            )
                        }
                    }
                    IconButton(onClick = onDismiss) { Icon(Icons.Default.Close, contentDescription = stringResource(R.string.action_close)) }
                }
                content()
            }
        }
    }
}

/** "Add to drawer folder": pick an existing drawer folder or create a new one. */
@Composable
internal fun AddToDrawerFolderDialog(
    appLabel: String,
    folders: List<HomeFolderEntry>,
    settings: LauncherSettings,
    onPickFolder: (String) -> Unit,
    onCreateFolder: () -> Unit,
    onDismiss: () -> Unit,
) {
    DrawerDialogShell(
        title = stringResource(R.string.drawer_add_to_folder_title),
        subtitle = appLabel,
        settings = settings,
        onDismiss = onDismiss,
    ) {
        val rowShape = RoundedCornerShape(14.dp)
        LazyColumn(modifier = Modifier.heightIn(max = 420.dp), verticalArrangement = Arrangement.spacedBy(4.dp)) {
            itemsIndexed(folders, key = { _, f -> f.id }) { _, folder ->
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(rowShape)
                        .clickable { onPickFolder(folder.id) }
                        .padding(horizontal = 12.dp, vertical = 12.dp),
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    Icon(Icons.Outlined.Folder, contentDescription = null, tint = MaterialTheme.colorScheme.primary)
                    Spacer(Modifier.width(14.dp))
                    Text(
                        text = folder.title.ifBlank { stringResource(R.string.label_folder_default) },
                        style = MaterialTheme.typography.bodyLarge,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                        modifier = Modifier.weight(1f),
                    )
                    Text(
                        text = "${folder.packages.size}",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                    )
                }
            }
            item(key = "new_folder") {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(rowShape)
                        .clickable(onClick = onCreateFolder)
                        .padding(horizontal = 12.dp, vertical = 12.dp),
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    Icon(Icons.Outlined.CreateNewFolder, contentDescription = null, tint = MaterialTheme.colorScheme.primary)
                    Spacer(Modifier.width(14.dp))
                    Text(
                        text = stringResource(R.string.label_new_folder),
                        style = MaterialTheme.typography.bodyLarge,
                        fontWeight = FontWeight.SemiBold,
                        color = MaterialTheme.colorScheme.primary,
                    )
                }
            }
        }
    }
}

/**
 * Arrange the drawer by hand: long-press a row (or drag its handle) and move it up or down. Saving
 * stores the order and switches the drawer to Custom order.
 */
@Composable
internal fun ArrangeDrawerDialog(
    items: List<DrawerItem>,
    appByPkg: Map<String, AppInfo>,
    settings: LauncherSettings,
    haptics: HapticFeedback,
    onSave: (List<String>) -> Unit,
    onResetAlphabetical: () -> Unit,
    onDismiss: () -> Unit,
) {
    var order by remember(items) { mutableStateOf(items) }
    var draggingKey by remember { mutableStateOf<String?>(null) }
    var dragOffset by remember { mutableFloatStateOf(0f) }
    // Auto-scroll speed while a row is held near the top / bottom edge of the list (px per frame).
    var edgeScroll by remember { mutableFloatStateOf(0f) }
    val listState = rememberLazyListState()
    val rowHeightPx = with(LocalDensity.current) { 60.dp.toPx() }
    val edgePx = with(LocalDensity.current) { 56.dp.toPx() }

    LaunchedEffect(draggingKey) {
        while (draggingKey != null) {
            if (edgeScroll != 0f) {
                val consumed = listState.scrollBy(edgeScroll)
                // Keep the held row under the finger while the list scrolls beneath it.
                dragOffset += consumed
                val key = draggingKey
                if (key != null) {
                    val idx = order.indexOfFirst { it.key == key }
                    val steps = (dragOffset / rowHeightPx).toInt()
                    if (idx >= 0 && steps != 0) {
                        val target = (idx + steps).coerceIn(0, order.lastIndex)
                        if (target != idx) {
                            order = order.toMutableList().apply { add(target, removeAt(idx)) }
                            dragOffset -= (target - idx) * rowHeightPx
                        }
                    }
                }
            }
            delay(16)
        }
    }

    DrawerDialogShell(
        title = stringResource(R.string.drawer_menu_arrange),
        subtitle = stringResource(R.string.drawer_arrange_subtitle),
        settings = settings,
        onDismiss = onDismiss,
    ) {
        LazyColumn(
            state = listState,
            modifier = Modifier
                .fillMaxWidth()
                .weight(1f, fill = false)
                .heightIn(max = 460.dp),
        ) {
            itemsIndexed(order, key = { _, item -> item.key }) { _, item ->
                val isDragging = draggingKey == item.key
                Row(
                    modifier = Modifier
                        .then(if (isDragging) Modifier else Modifier.animateItem())
                        .fillMaxWidth()
                        .height(60.dp)
                        .graphicsLayer {
                            if (isDragging) {
                                translationY = dragOffset
                                scaleX = 1.03f
                                scaleY = 1.03f
                                shadowElevation = 12f
                            }
                        }
                        .clip(RoundedCornerShape(14.dp))
                        .pointerInput(item.key) {
                            detectDragGesturesAfterLongPress(
                                onDragStart = {
                                    haptics.performHapticFeedback(HapticFeedbackType.LongPress)
                                    draggingKey = item.key
                                    dragOffset = 0f
                                },
                                onDragEnd = { draggingKey = null; dragOffset = 0f; edgeScroll = 0f },
                                onDragCancel = { draggingKey = null; dragOffset = 0f; edgeScroll = 0f },
                                onDrag = { change, amount ->
                                    change.consume()
                                    dragOffset += amount.y
                                    val idx = order.indexOfFirst { it.key == item.key }
                                    if (idx < 0) return@detectDragGesturesAfterLongPress
                                    val steps = (dragOffset / rowHeightPx).let { if (it > 0) (it + 0.5f).toInt() else (it - 0.5f).toInt() }
                                    if (steps != 0) {
                                        val target = (idx + steps).coerceIn(0, order.lastIndex)
                                        if (target != idx) {
                                            order = order.toMutableList().apply { add(target, removeAt(idx)) }
                                            dragOffset -= (target - idx) * rowHeightPx
                                        }
                                    }
                                    // Row position inside the viewport decides the edge auto-scroll.
                                    val info = listState.layoutInfo
                                    val rowInfo = info.visibleItemsInfo.firstOrNull { it.key == item.key }
                                    edgeScroll = if (rowInfo == null) 0f else {
                                        val top = rowInfo.offset + dragOffset
                                        val bottom = top + rowInfo.size
                                        when {
                                            top < info.viewportStartOffset + edgePx -> -12f
                                            bottom > info.viewportEndOffset - edgePx -> 12f
                                            else -> 0f
                                        }
                                    }
                                },
                            )
                        }
                        .padding(horizontal = 8.dp),
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    Box(modifier = Modifier.size(44.dp), contentAlignment = Alignment.Center) {
                        when (item) {
                            is DrawerItem.App -> FastAppIconTile(
                                app = item.app,
                                iconSizeDp = 36f,
                                iconShape = settings.iconShape,
                                showLabel = false,
                                onWallpaper = false,
                                onClick = {},
                                onLongClick = null,
                                interactive = false,
                                iconPackMode = settings.iconPackMode,
                                customIconPackPackage = settings.customIconPackPackage,
                                customLabel = settings.customAppLabels[item.app.packageName],
                                customIconSpec = settings.customAppIcons[item.app.packageName].orEmpty(),
                            )
                            is DrawerItem.Folder -> HomeFolderTile(
                                folder = item.folder,
                                appByPkg = appByPkg,
                                iconSizeDp = 36f,
                                settings = remember(settings) { settings.copy(showLabels = false) },
                                onWallpaper = false,
                                onClick = {},
                                interactive = false,
                            )
                        }
                    }
                    Spacer(Modifier.width(14.dp))
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = when (item) {
                                is DrawerItem.App -> settings.customAppLabels[item.app.packageName] ?: item.app.label
                                is DrawerItem.Folder -> item.folder.title.ifBlank { stringResource(R.string.label_folder_default) }
                            },
                            style = MaterialTheme.typography.bodyLarge,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis,
                        )
                        if (item is DrawerItem.Folder) {
                            Text(
                                text = stringResource(R.string.drawer_folder_apps_meta, item.apps.size),
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant,
                            )
                        }
                    }
                    Icon(
                        imageVector = Icons.Default.DragHandle,
                        contentDescription = stringResource(R.string.drawer_drag_to_reorder),
                        tint = MaterialTheme.colorScheme.onSurfaceVariant,
                        modifier = Modifier.fillMaxHeight().padding(horizontal = 8.dp),
                    )
                }
            }
        }
        Row(modifier = Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically) {
            TextButton(onClick = onResetAlphabetical) { Text(stringResource(R.string.action_reset_az)) }
            Spacer(Modifier.weight(1f))
            TextButton(onClick = onDismiss) { Text(stringResource(R.string.action_cancel)) }
            Spacer(Modifier.width(8.dp))
            Button(onClick = { onSave(order.map { it.key }) }) { Text(stringResource(R.string.action_save)) }
        }
    }
}
