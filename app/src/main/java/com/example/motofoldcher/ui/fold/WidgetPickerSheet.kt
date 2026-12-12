package com.rafyvitto.MotoFoldcher.ui.fold

import android.app.Activity
import android.appwidget.AppWidgetHost
import android.appwidget.AppWidgetHostView
import android.appwidget.AppWidgetManager
import android.appwidget.AppWidgetProviderInfo
import android.content.ComponentName
import android.content.Context
import android.content.Intent
import android.net.Uri
import android.os.Build
import android.os.Bundle
import android.os.SystemClock
import android.provider.Settings
import android.util.LruCache
import android.view.MotionEvent
import android.view.ViewConfiguration
import android.widget.Toast
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.gestures.awaitEachGesture
import androidx.compose.foundation.gestures.awaitFirstDown
import androidx.compose.foundation.gestures.detectDragGestures
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.ArrowDownward
import androidx.compose.material.icons.filled.ArrowUpward
import androidx.compose.material.icons.filled.AspectRatio
import androidx.compose.material.icons.filled.Check
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.DragIndicator
import androidx.compose.material.icons.filled.ExpandLess
import androidx.compose.material.icons.filled.ExpandMore
import androidx.compose.material.icons.filled.Info
import androidx.compose.material.icons.filled.Remove
import androidx.compose.material.icons.filled.Search
import androidx.compose.material.icons.filled.Settings
import androidx.compose.material.icons.filled.SwapHoriz
import androidx.compose.material.icons.filled.Widgets
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.Immutable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.Stable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateMapOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.produceState
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberUpdatedState
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Rect
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.ImageBitmap
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.ui.input.pointer.PointerEventPass
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.layout.boundsInRoot
import androidx.compose.ui.layout.onGloballyPositioned
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.platform.LocalHapticFeedback
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.viewinterop.AndroidView
import androidx.compose.ui.window.Popup
import androidx.compose.ui.window.PopupProperties
import androidx.core.graphics.drawable.toBitmap
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.LifecycleEventObserver
import androidx.lifecycle.compose.LocalLifecycleOwner
import com.rafyvitto.MotoFoldcher.fold.HomeDragState
import com.rafyvitto.MotoFoldcher.fold.PinnedWidgetEntry
import com.rafyvitto.MotoFoldcher.fold.rememberAppIconBitmap
import com.rafyvitto.MotoFoldcher.ui.theme.LocalThemeSpec
import com.rafyvitto.MotoFoldcher.ui.theme.glassEdge
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import kotlin.math.ceil
import kotlin.math.roundToInt

private const val LAUNCHER_APPWIDGET_HOST_ID = 1024

@Immutable
data class AvailableWidgetItem(
    val providerInfo: AppWidgetProviderInfo,
    val label: String,
    val appLabel: String,
    val packageName: String,
    val spanText: String,
    val defaultHeightDp: Int,
    val defaultCols: Int = 4,
    val defaultRows: Int = 2,
)

@Immutable
data class WidgetAppGroup(
    val packageName: String,
    val appLabel: String,
    val widgets: List<AvailableWidgetItem>,
)

/**
 * Custom [AppWidgetHostView] (standard Launcher3/Lawnchair pattern) that intercepts long-press
 * gestures before child RemoteViews can swallow them, enabling reliable drag-and-drop movement
 * without breaking normal widget taps or scrolls.
 */
class LauncherAppWidgetHostView(context: Context) : AppWidgetHostView(context) {
    private val touchSlop = ViewConfiguration.get(context).scaledTouchSlop.toFloat()
    private val longPressTimeout = ViewConfiguration.getLongPressTimeout().toLong()

    private var downX = 0f
    private var downY = 0f
    private var hasLongPressed = false
    private var draggedBeyondSlop = false

    var onLongPressHaptic: (() -> Unit)? = null
    var onDragStart: ((Offset) -> Unit)? = null
    var onDragMove: ((Offset) -> Unit)? = null
    var onDragFinish: ((wasDragged: Boolean) -> Unit)? = null
    var allowInterceptLongPress: Boolean = true

    private val longPressRunnable = Runnable {
        if (!allowInterceptLongPress) return@Runnable
        hasLongPressed = true
        draggedBeyondSlop = false
        parent?.requestDisallowInterceptTouchEvent(false)
        onLongPressHaptic?.invoke()
    }

    private fun toWindowOffset(localX: Float, localY: Float): Offset {
        val loc = IntArray(2)
        getLocationInWindow(loc)
        return Offset(loc[0] + localX, loc[1] + localY)
    }

    override fun onInterceptTouchEvent(ev: MotionEvent): Boolean {
        if (!allowInterceptLongPress) return super.onInterceptTouchEvent(ev)
        if (hasLongPressed) return true
        when (ev.actionMasked) {
            MotionEvent.ACTION_DOWN -> {
                hasLongPressed = false
                draggedBeyondSlop = false
                downX = ev.x
                downY = ev.y
                removeCallbacks(longPressRunnable)
                postDelayed(longPressRunnable, longPressTimeout)
            }
            MotionEvent.ACTION_MOVE -> {
                val dx = ev.x - downX
                val dy = ev.y - downY
                if (dx * dx + dy * dy > touchSlop * touchSlop) {
                    removeCallbacks(longPressRunnable)
                }
            }
            MotionEvent.ACTION_UP, MotionEvent.ACTION_CANCEL -> {
                removeCallbacks(longPressRunnable)
                hasLongPressed = false
            }
        }
        return hasLongPressed
    }

    override fun onTouchEvent(ev: MotionEvent): Boolean {
        if (!hasLongPressed) return super.onTouchEvent(ev)
        when (ev.actionMasked) {
            MotionEvent.ACTION_MOVE -> {
                val pos = toWindowOffset(ev.x, ev.y)
                if (!draggedBeyondSlop) {
                    val dx = ev.x - downX
                    val dy = ev.y - downY
                    if (dx * dx + dy * dy > touchSlop * touchSlop) {
                        draggedBeyondSlop = true
                        onDragStart?.invoke(pos)
                    }
                } else {
                    onDragMove?.invoke(pos)
                }
                return true
            }
            MotionEvent.ACTION_UP -> {
                removeCallbacks(longPressRunnable)
                val wasDragged = draggedBeyondSlop
                hasLongPressed = false
                draggedBeyondSlop = false
                onDragFinish?.invoke(wasDragged)
                return true
            }
            MotionEvent.ACTION_CANCEL -> {
                removeCallbacks(longPressRunnable)
                val wasDragged = draggedBeyondSlop
                hasLongPressed = false
                draggedBeyondSlop = false
                if (!wasDragged) {
                    onDragFinish?.invoke(false)
                }
                return true
            }
        }
        return true
    }

    override fun performClick(): Boolean = super.performClick()

    override fun cancelLongPress() {
        super.cancelLongPress()
        removeCallbacks(longPressRunnable)
    }
}

class LauncherAppWidgetHost(
    context: Context,
    hostId: Int,
) : AppWidgetHost(context, hostId) {
    override fun onCreateView(
        context: Context,
        appWidgetId: Int,
        appWidget: AppWidgetProviderInfo?,
    ): AppWidgetHostView = LauncherAppWidgetHostView(context)
}

@Stable
class LauncherWidgetController(context: Context) {
    private val appContext = context.applicationContext
    val appWidgetManager: AppWidgetManager = AppWidgetManager.getInstance(appContext)
    val appWidgetHost: AppWidgetHost = LauncherAppWidgetHost(appContext, LAUNCHER_APPWIDGET_HOST_ID)

    fun startListening() {
        try {
            appWidgetHost.startListening()
        } catch (_: Exception) {
        }
    }

    fun stopListening() {
        try {
            appWidgetHost.stopListening()
        } catch (_: Exception) {
        }
    }

    fun allocateId(): Int = appWidgetHost.allocateAppWidgetId()

    fun deleteId(appWidgetId: Int) {
        try {
            appWidgetHost.deleteAppWidgetId(appWidgetId)
        } catch (_: Exception) {
        }
    }

    @Volatile
    var cachedWidgetGroups: List<WidgetAppGroup> = emptyList()
        private set

    private val previewCache = LruCache<String, ImageBitmap>(64)

    /**
     * Loads lightweight widget metadata off the main thread without decoding heavy preview drawables.
     * Previews are decoded lazily on [Dispatchers.IO] only when a user expands an app group.
     */
    suspend fun loadWidgetGroupsAsync(forceRefresh: Boolean = false): List<WidgetAppGroup> {
        if (!forceRefresh && cachedWidgetGroups.isNotEmpty()) return cachedWidgetGroups
        return withContext(Dispatchers.IO) {
            val pm = appContext.packageManager
            val providers = try {
                appWidgetManager.installedProviders
            } catch (_: Exception) {
                emptyList()
            }

            val appLabelCache = HashMap<String, String>()
            val items = providers.mapNotNull { info ->
                val pkg = info.provider.packageName
                val appLabel = appLabelCache.getOrPut(pkg) {
                    try {
                        val appInfo = pm.getApplicationInfo(pkg, 0)
                        pm.getApplicationLabel(appInfo).toString()
                    } catch (_: Exception) {
                        pkg
                    }
                }
                val label = try {
                    info.loadLabel(pm).ifBlank { appLabel }
                } catch (_: Exception) {
                    appLabel
                }
                val cols = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.S && info.targetCellWidth > 0) {
                    info.targetCellWidth.coerceIn(1, 5)
                } else {
                    ceil((info.minWidth + 30f) / 70f).toInt().coerceIn(1, 5)
                }
                val rows = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.S && info.targetCellHeight > 0) {
                    info.targetCellHeight.coerceIn(1, 5)
                } else {
                    ceil((info.minHeight + 30f) / 70f).toInt().coerceIn(1, 5)
                }
                val estHeight = (rows * 84).coerceIn(96, 360)

                AvailableWidgetItem(
                    providerInfo = info,
                    label = label,
                    appLabel = appLabel,
                    packageName = pkg,
                    spanText = "${cols}×${rows}",
                    defaultHeightDp = estHeight,
                    defaultCols = cols,
                    defaultRows = rows,
                )
            }

            val grouped = items
                .groupBy { it.packageName }
                .map { (pkg, list) ->
                    WidgetAppGroup(
                        packageName = pkg,
                        appLabel = list.first().appLabel,
                        widgets = list.sortedBy { it.label.lowercase() },
                    )
                }
                .sortedBy { it.appLabel.lowercase() }

            cachedWidgetGroups = grouped
            grouped
        }
    }

    suspend fun loadWidgetPreviewBitmap(info: AppWidgetProviderInfo): ImageBitmap? {
        val key = info.provider.flattenToString()
        previewCache.get(key)?.let { return it }
        return withContext(Dispatchers.IO) {
            previewCache.get(key)?.let { return@withContext it }
            val drawable = runCatching {
                info.loadPreviewImage(appContext, 0) ?: info.loadIcon(appContext, 0)
            }.getOrNull() ?: return@withContext null
            val bmp = runCatching {
                drawable.toBitmap(320, 160).asImageBitmap()
            }.getOrNull() ?: return@withContext null
            previewCache.put(key, bmp)
            bmp
        }
    }
}

@Composable
fun rememberLauncherWidgetController(): LauncherWidgetController {
    val context = LocalContext.current
    val lifecycleOwner = LocalLifecycleOwner.current
    val controller = remember(context) { LauncherWidgetController(context) }

    DisposableEffect(lifecycleOwner, controller) {
        val observer = LifecycleEventObserver { _, event ->
            when (event) {
                Lifecycle.Event.ON_START -> controller.startListening()
                Lifecycle.Event.ON_STOP -> controller.stopListening()
                else -> Unit
            }
        }
        if (lifecycleOwner.lifecycle.currentState.isAtLeast(Lifecycle.State.STARTED)) {
            controller.startListening()
        }
        lifecycleOwner.lifecycle.addObserver(observer)
        onDispose {
            lifecycleOwner.lifecycle.removeObserver(observer)
            controller.stopListening()
        }
    }
    return controller
}

@Composable
fun rememberWidgetAdder(
    controller: LauncherWidgetController,
    onWidgetPinned: (PinnedWidgetEntry) -> Unit,
): (AvailableWidgetItem, Int, Int, Boolean) -> Unit {
    val context = LocalContext.current
    val latestOnWidgetPinned by rememberUpdatedState(onWidgetPinned)
    var pendingItem by remember { mutableStateOf<AvailableWidgetItem?>(null) }
    var pendingWidgetId by remember { mutableStateOf(-1) }
    var pendingPage by remember { mutableIntStateOf(0) }
    var pendingPane by remember { mutableIntStateOf(0) }
    var pendingBottom by remember { mutableStateOf(false) }

    fun finalize(item: AvailableWidgetItem, widgetId: Int, page: Int, pane: Int, bottom: Boolean) {
        latestOnWidgetPinned(
            PinnedWidgetEntry(
                appWidgetId = widgetId,
                providerComponent = item.providerInfo.provider.flattenToString(),
                label = item.label,
                heightDp = item.defaultHeightDp,
                paneIndex = pane.coerceIn(0, 1),
                pageIndex = page.coerceAtLeast(0),
                placeAtBottom = bottom,
                spanCols = item.defaultCols.coerceIn(1, 8),
                spanRows = item.defaultRows.coerceIn(1, 5),
            ),
        )
    }

    val bindLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.StartActivityForResult(),
    ) { result ->
        val item = pendingItem
        val id = pendingWidgetId
        val page = pendingPage
        val pane = pendingPane
        val bottom = pendingBottom
        pendingItem = null
        pendingWidgetId = -1
        if (item == null || id == -1) return@rememberLauncherForActivityResult

        if (result.resultCode == Activity.RESULT_OK) {
            finalize(item, id, page, pane, bottom)
        } else {
            controller.deleteId(id)
            Toast.makeText(context, "Widget permission denied", Toast.LENGTH_SHORT).show()
        }
    }

    return remember(controller, bindLauncher) {
        { item: AvailableWidgetItem, targetPage: Int, targetPane: Int, placeAtBottom: Boolean ->
            val widgetId = controller.allocateId()
            val bound = try {
                controller.appWidgetManager.bindAppWidgetIdIfAllowed(
                    widgetId,
                    item.providerInfo.provider,
                )
            } catch (_: SecurityException) {
                false
            }

            if (bound) {
                finalize(item, widgetId, targetPage, targetPane, placeAtBottom)
            } else {
                pendingItem = item
                pendingWidgetId = widgetId
                pendingPage = targetPage
                pendingPane = targetPane
                pendingBottom = placeAtBottom
                val bindIntent = Intent(AppWidgetManager.ACTION_APPWIDGET_BIND).apply {
                    putExtra(AppWidgetManager.EXTRA_APPWIDGET_ID, widgetId)
                    putExtra(AppWidgetManager.EXTRA_APPWIDGET_PROVIDER, item.providerInfo.provider)
                    putExtra(AppWidgetManager.EXTRA_APPWIDGET_OPTIONS, Bundle())
                }
                try {
                    bindLauncher.launch(bindIntent)
                } catch (_: Exception) {
                    controller.deleteId(widgetId)
                    pendingItem = null
                    pendingWidgetId = -1
                    Toast.makeText(context, "Unable to bind widget on this device", Toast.LENGTH_SHORT).show()
                }
            }
        }
    }
}

/**
 * Renders a directly movable & interactively grid-resizable Android AppWidget on the home screen,
 * with a Lawnchair 16-dev style floating Material 3 Expressive long-press menu.
 */
@Composable
fun HostedWidgetCard(
    entry: PinnedWidgetEntry,
    controller: LauncherWidgetController,
    dragState: HomeDragState,
    isEditMode: Boolean,
    allowMove: Boolean,
    allowResize: Boolean,
    dragHapticsEnabled: Boolean,
    isUnfoldedSplit: Boolean,
    onEnterEditMode: () -> Unit,
    onDropWidget: (widgetId: Int, targetPane: Int, placeAtBottom: Boolean) -> Unit,
    onMoveOrder: (Int) -> Unit,
    onToggleTopBottom: () -> Unit,
    onMovePage: (Int) -> Unit,
    onSwapPane: () -> Unit,
    onResize: (Int) -> Unit,
    onRemove: () -> Unit,
    modifier: Modifier = Modifier,
    maxCols: Int = 4,
    maxRows: Int = 5,
    cellRowHeightDp: Int = 88,
    isResizing: Boolean = false,
    onStartResize: () -> Unit = {},
    onFinishResize: () -> Unit = {},
    onResizeGrid: (spanCols: Int, spanRows: Int, heightDp: Int) -> Unit = { _, _, h -> onResize(h) },
) {
    val context = LocalContext.current
    val density = LocalDensity.current
    val spec = LocalThemeSpec.current
    val haptics = LocalHapticFeedback.current
    var showMenu by remember { mutableStateOf(false) }
    var cardBounds by remember { mutableStateOf<Rect?>(null) }

    val latestAllowMove by rememberUpdatedState(allowMove)
    val latestDragHaptics by rememberUpdatedState(dragHapticsEnabled)
    val latestUnfoldedSplit by rememberUpdatedState(isUnfoldedSplit)
    val latestOnDropWidget by rememberUpdatedState(onDropWidget)
    val latestIsResizing by rememberUpdatedState(isResizing)

    val providerInfo = remember(entry.appWidgetId, entry.providerComponent) {
        controller.appWidgetManager.getAppWidgetInfo(entry.appWidgetId)
            ?: ComponentName.unflattenFromString(entry.providerComponent)?.let { cn ->
                controller.appWidgetManager.installedProviders.firstOrNull { it.provider == cn }
            }
    }

    val safeMaxCols = maxCols.coerceAtLeast(1)
    val safeMaxRows = maxRows.coerceAtLeast(2)
    val safeRowHeight = cellRowHeightDp.coerceIn(72, 120)

    val minCols = remember(providerInfo, safeMaxCols) {
        val rawMinW = providerInfo?.minResizeWidth?.takeIf { it > 0 } ?: 70
        ceil((rawMinW + 24f) / 74f).toInt().coerceIn(1, safeMaxCols)
    }
    val minRows = remember(providerInfo, safeMaxRows) {
        val rawMinH = providerInfo?.minResizeHeight?.takeIf { it > 0 } ?: 70
        ceil((rawMinH + 24f) / 74f).toInt().coerceIn(1, safeMaxRows)
    }

    var liveCols by remember(entry.appWidgetId, entry.spanCols, safeMaxCols) {
        mutableIntStateOf(entry.spanCols.coerceIn(minCols, safeMaxCols))
    }
    var liveRows by remember(entry.appWidgetId, entry.spanRows, safeMaxRows) {
        mutableIntStateOf(entry.spanRows.coerceIn(minRows, safeMaxRows))
    }

    val displayCols = liveCols.coerceIn(minCols, safeMaxCols)
    val displayRows = liveRows.coerceIn(minRows, safeMaxRows)
    val widthFraction = (displayCols.toFloat() / safeMaxCols.toFloat()).coerceIn(0.25f, 1f)
    val targetHeightDp = (displayRows * safeRowHeight).coerceIn(72, (safeMaxRows * safeRowHeight).coerceAtMost(520))

    val shape = RoundedCornerShape(spec.cardRadius)
    val isBeingDragged = dragState.draggingWidgetId == entry.appWidgetId

    Box(
        modifier = modifier
            .fillMaxWidth()
            .onGloballyPositioned { coords -> cardBounds = coords.boundsInRoot() }
            .then(
                if (providerInfo == null && !isResizing) {
                    Modifier.pointerInput(entry.appWidgetId, allowMove, isUnfoldedSplit) {
                        val touchSlop = viewConfiguration.touchSlop
                        val longPressMs = viewConfiguration.longPressTimeoutMillis
                        awaitEachGesture {
                            val down = awaitFirstDown(requireUnconsumed = false, pass = PointerEventPass.Initial)
                            val startPos = down.position
                            val startTime = SystemClock.uptimeMillis()
                            var longPressed = false
                            while (true) {
                                val remaining = (longPressMs - (SystemClock.uptimeMillis() - startTime)).coerceAtLeast(1L)
                                val event = withTimeoutOrNull(remaining) {
                                    awaitPointerEvent(PointerEventPass.Initial)
                                }
                                if (event == null) {
                                    longPressed = true
                                    break
                                }
                                val change = event.changes.firstOrNull { it.id == down.id } ?: break
                                if (!change.pressed) return@awaitEachGesture
                                if ((change.position - startPos).getDistance() > touchSlop) return@awaitEachGesture
                            }
                            if (!longPressed) return@awaitEachGesture
                            if (!allowMove) {
                                if (dragHapticsEnabled) haptics.performHapticFeedback(HapticFeedbackType.LongPress)
                                showMenu = true
                                return@awaitEachGesture
                            }
                            val startRoot = cardBounds?.let { it.topLeft + startPos } ?: startPos
                            dragState.startWidgetDrag(entry.appWidgetId, entry.label, isUnfoldedSplit, startRoot)
                            if (dragHapticsEnabled) haptics.performHapticFeedback(HapticFeedbackType.LongPress)
                        }
                    }
                } else {
                    Modifier
                },
            ),
    ) {
        val availableWidthPx = cardBounds?.width?.takeIf { it > 40f } ?: with(density) { 320.dp.toPx() }
        val availableWidthDp = with(density) { availableWidthPx.toDp() }
        val widgetWidthDp = availableWidthDp * widthFraction
        val cellWidthPx = (availableWidthPx / safeMaxCols).coerceAtLeast(48f)
        val cellHeightPx = with(density) { safeRowHeight.dp.toPx().coerceAtLeast(64f) }

        fun commitGridSpan(newCols: Int, newRows: Int) {
            val clampedCols = newCols.coerceIn(minCols, safeMaxCols)
            val clampedRows = newRows.coerceIn(minRows, safeMaxRows)
            if (clampedCols != liveCols || clampedRows != liveRows) {
                liveCols = clampedCols
                liveRows = clampedRows
                if (dragHapticsEnabled) {
                    haptics.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                }
                val newH = (clampedRows * safeRowHeight).coerceIn(72, (safeMaxRows * safeRowHeight).coerceAtMost(520))
                onResizeGrid(clampedCols, clampedRows, newH)
            }
        }

        Column(
            modifier = Modifier.fillMaxWidth(),
            horizontalAlignment = Alignment.Start,
        ) {
            if (isResizing) {
                // Grid snap status & Done bar above widget
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(bottom = 6.dp),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    Surface(
                        shape = CircleShape,
                        color = MaterialTheme.colorScheme.primaryContainer,
                        tonalElevation = 4.dp,
                    ) {
                        Text(
                            text = "Grid ${displayCols}×${displayRows}  •  Max ${safeMaxCols}×${safeMaxRows}",
                            style = MaterialTheme.typography.labelMedium,
                            fontWeight = FontWeight.SemiBold,
                            color = MaterialTheme.colorScheme.onPrimaryContainer,
                            modifier = Modifier.padding(horizontal = 12.dp, vertical = 5.dp),
                        )
                    }
                    Surface(
                        shape = CircleShape,
                        color = MaterialTheme.colorScheme.primary,
                        modifier = Modifier.clickable { onFinishResize() },
                    ) {
                        Row(
                            modifier = Modifier.padding(horizontal = 12.dp, vertical = 5.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(4.dp),
                        ) {
                            Icon(
                                imageVector = Icons.Default.Check,
                                contentDescription = null,
                                tint = MaterialTheme.colorScheme.onPrimary,
                                modifier = Modifier.size(15.dp),
                            )
                            Text(
                                text = "Done",
                                style = MaterialTheme.typography.labelMedium,
                                fontWeight = FontWeight.SemiBold,
                                color = MaterialTheme.colorScheme.onPrimary,
                            )
                        }
                    }
                }
            }

            Box(
                modifier = Modifier
                    .fillMaxWidth(widthFraction)
                    .height(targetHeightDp.dp),
            ) {
                Surface(
                    shape = shape,
                    color = when {
                        isResizing -> MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.16f)
                        spec.glass -> Color.White.copy(alpha = 0.14f)
                        else -> Color.Transparent
                    },
                    border = when {
                        isResizing -> BorderStroke(2.5.dp, MaterialTheme.colorScheme.primary)
                        isEditMode || isBeingDragged -> BorderStroke(1.5.dp, MaterialTheme.colorScheme.primary)
                        else -> null
                    },
                    modifier = Modifier
                        .fillMaxSize()
                        .alpha(if (isBeingDragged) 0.28f else 1f)
                        .clip(shape)
                        .glassEdge(shape = shape, enabled = spec.glass && !isResizing, strength = 0.7f, rimAlpha = 0.2f),
                ) {
                    if (providerInfo != null) {
                        val widthDpInt = widgetWidthDp.value.roundToInt().coerceAtLeast(72)
                        AndroidView(
                            factory = { ctx ->
                                controller.appWidgetHost.createView(ctx, entry.appWidgetId, providerInfo).apply {
                                    setAppWidget(entry.appWidgetId, providerInfo)
                                }
                            },
                            update = { hostView: AppWidgetHostView ->
                                val opts = Bundle().apply {
                                    putInt(AppWidgetManager.OPTION_APPWIDGET_MIN_WIDTH, widthDpInt)
                                    putInt(AppWidgetManager.OPTION_APPWIDGET_MAX_WIDTH, widthDpInt)
                                    putInt(AppWidgetManager.OPTION_APPWIDGET_MIN_HEIGHT, targetHeightDp)
                                    putInt(AppWidgetManager.OPTION_APPWIDGET_MAX_HEIGHT, targetHeightDp)
                                }
                                hostView.updateAppWidgetOptions(opts)
                                (hostView as? LauncherAppWidgetHostView)?.apply {
                                    allowInterceptLongPress = !latestIsResizing
                                    onLongPressHaptic = {
                                        if (latestDragHaptics) {
                                            haptics.performHapticFeedback(HapticFeedbackType.LongPress)
                                        }
                                        if (!latestAllowMove) {
                                            showMenu = true
                                        }
                                    }
                                    onDragStart = { startWindowPos ->
                                        if (latestAllowMove && !latestIsResizing) {
                                            dragState.startWidgetDrag(
                                                widgetId = entry.appWidgetId,
                                                label = entry.label,
                                                unfolded = latestUnfoldedSplit,
                                                startPosInRoot = startWindowPos,
                                            )
                                        }
                                    }
                                    onDragMove = null
                                    onDragFinish = { wasDragged ->
                                        if (!wasDragged) {
                                            if (dragState.draggingWidgetId == entry.appWidgetId) {
                                                dragState.clear()
                                            }
                                            showMenu = true
                                        } else if (dragState.draggingWidgetId == entry.appWidgetId) {
                                            val dropPane = dragState.hoveredPaneIndex
                                            val dropBottom = dragState.hoveredPlaceAtBottom
                                            dragState.clear()
                                            latestOnDropWidget(entry.appWidgetId, dropPane, dropBottom)
                                            if (latestDragHaptics) {
                                                haptics.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                                            }
                                        }
                                    }
                                }
                            },
                            modifier = Modifier.fillMaxSize(),
                        )
                    } else {
                        Surface(
                            color = MaterialTheme.colorScheme.surfaceContainerLow.copy(alpha = 0.7f),
                            shape = shape,
                            modifier = Modifier.fillMaxSize(),
                        ) {
                            Column(
                                modifier = Modifier
                                    .fillMaxSize()
                                    .padding(16.dp),
                                verticalArrangement = Arrangement.Center,
                                horizontalAlignment = Alignment.CenterHorizontally,
                            ) {
                                Icon(
                                    imageVector = Icons.Default.Widgets,
                                    contentDescription = null,
                                    tint = MaterialTheme.colorScheme.onSurfaceVariant,
                                )
                                Spacer(modifier = Modifier.height(6.dp))
                                Text(
                                    text = "${entry.label} unavailable",
                                    style = MaterialTheme.typography.bodySmall,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                                )
                            }
                        }
                    }
                }

                // Lawnchair 16 expressive 4-edge draggable resize handles (grid-snapped to active columns & rows)
                if (isResizing && allowResize) {
                    var rightDragAccum by remember(entry.appWidgetId) { mutableFloatStateOf(0f) }
                    var leftDragAccum by remember(entry.appWidgetId) { mutableFloatStateOf(0f) }
                    var bottomDragAccum by remember(entry.appWidgetId) { mutableFloatStateOf(0f) }
                    var topDragAccum by remember(entry.appWidgetId) { mutableFloatStateOf(0f) }

                    WidgetResizeHandle(
                        isVerticalEdge = true,
                        modifier = Modifier
                            .align(Alignment.CenterEnd)
                            .pointerInput(entry.appWidgetId, cellWidthPx, safeMaxCols, minCols) {
                                detectDragGestures(
                                    onDragEnd = { rightDragAccum = 0f },
                                    onDragCancel = { rightDragAccum = 0f },
                                ) { change, dragAmount ->
                                    change.consume()
                                    rightDragAccum += dragAmount.x
                                    val step = (rightDragAccum / cellWidthPx).toInt()
                                    if (step != 0) {
                                        rightDragAccum -= step * cellWidthPx
                                        commitGridSpan(liveCols + step, liveRows)
                                    }
                                }
                            },
                    )
                    WidgetResizeHandle(
                        isVerticalEdge = true,
                        modifier = Modifier
                            .align(Alignment.CenterStart)
                            .pointerInput(entry.appWidgetId, cellWidthPx, safeMaxCols, minCols) {
                                detectDragGestures(
                                    onDragEnd = { leftDragAccum = 0f },
                                    onDragCancel = { leftDragAccum = 0f },
                                ) { change, dragAmount ->
                                    change.consume()
                                    leftDragAccum -= dragAmount.x
                                    val step = (leftDragAccum / cellWidthPx).toInt()
                                    if (step != 0) {
                                        leftDragAccum -= step * cellWidthPx
                                        commitGridSpan(liveCols + step, liveRows)
                                    }
                                }
                            },
                    )
                    WidgetResizeHandle(
                        isVerticalEdge = false,
                        modifier = Modifier
                            .align(Alignment.BottomCenter)
                            .pointerInput(entry.appWidgetId, cellHeightPx, safeMaxRows, minRows) {
                                detectDragGestures(
                                    onDragEnd = { bottomDragAccum = 0f },
                                    onDragCancel = { bottomDragAccum = 0f },
                                ) { change, dragAmount ->
                                    change.consume()
                                    bottomDragAccum += dragAmount.y
                                    val step = (bottomDragAccum / cellHeightPx).toInt()
                                    if (step != 0) {
                                        bottomDragAccum -= step * cellHeightPx
                                        commitGridSpan(liveCols, liveRows + step)
                                    }
                                }
                            },
                    )
                    WidgetResizeHandle(
                        isVerticalEdge = false,
                        modifier = Modifier
                            .align(Alignment.TopCenter)
                            .pointerInput(entry.appWidgetId, cellHeightPx, safeMaxRows, minRows) {
                                detectDragGestures(
                                    onDragEnd = { topDragAccum = 0f },
                                    onDragCancel = { topDragAccum = 0f },
                                ) { change, dragAmount ->
                                    change.consume()
                                    topDragAccum -= dragAmount.y
                                    val step = (topDragAccum / cellHeightPx).toInt()
                                    if (step != 0) {
                                        topDragAccum -= step * cellHeightPx
                                        commitGridSpan(liveCols, liveRows + step)
                                    }
                                }
                            },
                    )
                }
            }

            if (isEditMode && !isResizing && (allowMove || allowResize)) {
                Surface(
                    shape = CircleShape,
                    color = MaterialTheme.colorScheme.surfaceContainerHigh.copy(alpha = 0.94f),
                    tonalElevation = 4.dp,
                    modifier = Modifier
                        .align(Alignment.CenterHorizontally)
                        .padding(top = 6.dp),
                ) {
                    Row(
                        modifier = Modifier.padding(horizontal = 6.dp, vertical = 2.dp),
                        verticalAlignment = Alignment.CenterVertically,
                    ) {
                        if (allowResize) {
                            IconButton(
                                onClick = onStartResize,
                                modifier = Modifier.size(32.dp),
                            ) {
                                Icon(Icons.Default.AspectRatio, contentDescription = "Resize widget", modifier = Modifier.size(16.dp))
                            }
                        }
                        if (allowMove) {
                            IconButton(onClick = onToggleTopBottom, modifier = Modifier.size(32.dp)) {
                                Icon(
                                    imageVector = if (entry.placeAtBottom) Icons.Default.ArrowUpward else Icons.Default.ArrowDownward,
                                    contentDescription = if (entry.placeAtBottom) "Move to top" else "Move to bottom",
                                    modifier = Modifier.size(16.dp),
                                )
                            }
                            if (isUnfoldedSplit) {
                                IconButton(onClick = onSwapPane, modifier = Modifier.size(32.dp)) {
                                    Icon(Icons.Default.SwapHoriz, contentDescription = "Move to other half", modifier = Modifier.size(16.dp))
                                }
                            }
                        }
                        if (allowResize) {
                            IconButton(
                                onClick = { commitGridSpan(liveCols, liveRows - 1) },
                                modifier = Modifier.size(32.dp),
                            ) {
                                Icon(Icons.Default.Remove, contentDescription = "Shorter", modifier = Modifier.size(16.dp))
                            }
                            IconButton(
                                onClick = { commitGridSpan(liveCols, liveRows + 1) },
                                modifier = Modifier.size(32.dp),
                            ) {
                                Icon(Icons.Default.Add, contentDescription = "Taller", modifier = Modifier.size(16.dp))
                            }
                        }
                        IconButton(
                            onClick = {
                                controller.deleteId(entry.appWidgetId)
                                onRemove()
                                Toast.makeText(context, "Widget removed", Toast.LENGTH_SHORT).show()
                            },
                            modifier = Modifier.size(32.dp),
                        ) {
                            Icon(
                                Icons.Default.Delete,
                                contentDescription = "Remove widget",
                                tint = MaterialTheme.colorScheme.error,
                                modifier = Modifier.size(16.dp),
                            )
                        }
                    }
                }
            }
        }

        // Lawnchair 16-dev Style Floating Expressive Widget Long-Press Menu
        if (showMenu) {
            val widgetPkg = providerInfo?.provider?.packageName
                ?: ComponentName.unflattenFromString(entry.providerComponent)?.packageName
            val configureComponent = providerInfo?.configure

            Popup(
                alignment = Alignment.TopCenter,
                onDismissRequest = { showMenu = false },
                properties = PopupProperties(focusable = true),
            ) {
                Surface(
                    shape = RoundedCornerShape(26.dp),
                    color = MaterialTheme.colorScheme.surfaceContainerHigh,
                    tonalElevation = 8.dp,
                    shadowElevation = 12.dp,
                    border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.45f)),
                    modifier = Modifier
                        .width(292.dp)
                        .padding(vertical = 4.dp),
                ) {
                    Column(
                        modifier = Modifier.padding(14.dp),
                        verticalArrangement = Arrangement.spacedBy(10.dp),
                    ) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(10.dp),
                        ) {
                            Surface(
                                shape = RoundedCornerShape(12.dp),
                                color = MaterialTheme.colorScheme.primaryContainer,
                                modifier = Modifier.size(34.dp),
                            ) {
                                Box(contentAlignment = Alignment.Center) {
                                    Icon(
                                        imageVector = Icons.Default.Widgets,
                                        contentDescription = null,
                                        tint = MaterialTheme.colorScheme.onPrimaryContainer,
                                        modifier = Modifier.size(18.dp),
                                    )
                                }
                            }
                            Column(modifier = Modifier.weight(1f)) {
                                Text(
                                    text = entry.label,
                                    style = MaterialTheme.typography.titleSmall,
                                    fontWeight = FontWeight.Bold,
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis,
                                )
                                Text(
                                    text = "Page ${entry.pageIndex + 1}  •  ${displayCols}×${displayRows} cells",
                                    style = MaterialTheme.typography.labelSmall,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                                )
                            }
                        }

                        // Lawnchair 16-dev Quick Action Pill Row
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(8.dp),
                        ) {
                            if (allowResize) {
                                Lawnchair16ActionPill(
                                    icon = Icons.Default.AspectRatio,
                                    label = "Resize",
                                    containerColor = MaterialTheme.colorScheme.primaryContainer,
                                    contentColor = MaterialTheme.colorScheme.onPrimaryContainer,
                                    onClick = {
                                        showMenu = false
                                        onStartResize()
                                    },
                                    modifier = Modifier.weight(1f),
                                )
                            }
                            if (configureComponent != null) {
                                Lawnchair16ActionPill(
                                    icon = Icons.Default.Settings,
                                    label = "Config",
                                    containerColor = MaterialTheme.colorScheme.secondaryContainer,
                                    contentColor = MaterialTheme.colorScheme.onSecondaryContainer,
                                    onClick = {
                                        showMenu = false
                                        try {
                                            val intent = Intent(AppWidgetManager.ACTION_APPWIDGET_CONFIGURE).apply {
                                                component = configureComponent
                                                putExtra(AppWidgetManager.EXTRA_APPWIDGET_ID, entry.appWidgetId)
                                                addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
                                            }
                                            context.startActivity(intent)
                                        } catch (_: Exception) {
                                            Toast.makeText(context, "Unable to open widget settings", Toast.LENGTH_SHORT).show()
                                        }
                                    },
                                    modifier = Modifier.weight(1f),
                                )
                            }
                            if (!widgetPkg.isNullOrBlank()) {
                                Lawnchair16ActionPill(
                                    icon = Icons.Default.Info,
                                    label = "App info",
                                    containerColor = MaterialTheme.colorScheme.surfaceContainerHighest,
                                    contentColor = MaterialTheme.colorScheme.onSurface,
                                    onClick = {
                                        showMenu = false
                                        try {
                                            context.startActivity(
                                                Intent(Settings.ACTION_APPLICATION_DETAILS_SETTINGS).apply {
                                                    data = Uri.fromParts("package", widgetPkg, null)
                                                    addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
                                                },
                                            )
                                        } catch (_: Exception) {
                                        }
                                    },
                                    modifier = Modifier.weight(1f),
                                )
                            }
                            Lawnchair16ActionPill(
                                icon = Icons.Default.Delete,
                                label = "Remove",
                                containerColor = MaterialTheme.colorScheme.errorContainer,
                                contentColor = MaterialTheme.colorScheme.onErrorContainer,
                                onClick = {
                                    showMenu = false
                                    onFinishResize()
                                    controller.deleteId(entry.appWidgetId)
                                    onRemove()
                                    Toast.makeText(context, "Widget removed", Toast.LENGTH_SHORT).show()
                                },
                                modifier = Modifier.weight(1f),
                            )
                        }

                        if (allowMove) {
                            HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.45f))
                            Column(verticalArrangement = Arrangement.spacedBy(2.dp)) {
                                Lawnchair16MenuRow(
                                    icon = if (entry.placeAtBottom) Icons.Default.ArrowUpward else Icons.Default.ArrowDownward,
                                    label = if (entry.placeAtBottom) "Move to top of page" else "Move to bottom of page",
                                    onClick = {
                                        showMenu = false
                                        onToggleTopBottom()
                                    },
                                )
                                if (isUnfoldedSplit) {
                                    Lawnchair16MenuRow(
                                        icon = Icons.Default.SwapHoriz,
                                        label = "Move to other screen half",
                                        onClick = {
                                            showMenu = false
                                            onSwapPane()
                                        },
                                    )
                                }
                                Lawnchair16MenuRow(
                                    icon = Icons.Default.SwapHoriz,
                                    label = "Move to next page",
                                    onClick = {
                                        showMenu = false
                                        onMovePage(1)
                                    },
                                )
                                if (entry.pageIndex > 0) {
                                    Lawnchair16MenuRow(
                                        icon = Icons.Default.SwapHoriz,
                                        label = "Move to previous page",
                                        onClick = {
                                            showMenu = false
                                            onMovePage(-1)
                                        },
                                    )
                                }
                                Lawnchair16MenuRow(
                                    icon = Icons.Default.Widgets,
                                    label = "Edit home screen",
                                    onClick = {
                                        showMenu = false
                                        onEnterEditMode()
                                    },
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
private fun WidgetResizeHandle(
    isVerticalEdge: Boolean,
    modifier: Modifier = Modifier,
) {
    Box(
        modifier = modifier
            .size(if (isVerticalEdge) 34.dp else 48.dp, if (isVerticalEdge) 48.dp else 34.dp),
        contentAlignment = Alignment.Center,
    ) {
        Surface(
            shape = CircleShape,
            color = MaterialTheme.colorScheme.primary,
            border = BorderStroke(2.dp, MaterialTheme.colorScheme.surface),
            shadowElevation = 4.dp,
            modifier = Modifier.size(
                width = if (isVerticalEdge) 10.dp else 34.dp,
                height = if (isVerticalEdge) 34.dp else 10.dp,
            ),
        ) {}
    }
}

@Composable
private fun Lawnchair16ActionPill(
    icon: ImageVector,
    label: String,
    containerColor: Color,
    contentColor: Color,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
) {
    Surface(
        shape = RoundedCornerShape(16.dp),
        color = containerColor,
        modifier = modifier
            .clip(RoundedCornerShape(16.dp))
            .clickable(onClick = onClick),
    ) {
        Column(
            modifier = Modifier.padding(vertical = 10.dp, horizontal = 4.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(4.dp),
        ) {
            Icon(
                imageVector = icon,
                contentDescription = label,
                tint = contentColor,
                modifier = Modifier.size(19.dp),
            )
            Text(
                text = label,
                style = MaterialTheme.typography.labelSmall,
                fontWeight = FontWeight.SemiBold,
                color = contentColor,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
            )
        }
    }
}

@Composable
private fun Lawnchair16MenuRow(
    icon: ImageVector,
    label: String,
    onClick: () -> Unit,
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(12.dp))
            .clickable(onClick = onClick)
            .padding(horizontal = 10.dp, vertical = 9.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(12.dp),
    ) {
        Icon(
            imageVector = icon,
            contentDescription = null,
            tint = MaterialTheme.colorScheme.onSurfaceVariant,
            modifier = Modifier.size(18.dp),
        )
        Text(
            text = label,
            style = MaterialTheme.typography.bodyMedium,
            color = MaterialTheme.colorScheme.onSurface,
        )
    }
}

/**
 * Expressive / Liquid Glass Widget Picker grouped by app with search, lazy previews,
 * and long-press-to-drag directly onto the live Home screen.
 */
@Composable
fun WidgetPickerSheet(
    controller: LauncherWidgetController,
    onStartDragWidget: (AvailableWidgetItem, Offset) -> Unit,
    onClose: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val context = LocalContext.current
    val haptics = LocalHapticFeedback.current
    var allGroups by remember(controller) { mutableStateOf(controller.cachedWidgetGroups) }
    var isLoading by remember(controller) { mutableStateOf(allGroups.isEmpty()) }
    var query by remember { mutableStateOf("") }
    val expandedMap = remember { mutableStateMapOf<String, Boolean>() }

    LaunchedEffect(controller) {
        if (allGroups.isEmpty()) {
            isLoading = true
        }
        allGroups = controller.loadWidgetGroupsAsync()
        isLoading = false
    }

    val filteredGroups = remember(allGroups, query) {
        if (query.isBlank()) {
            allGroups
        } else {
            val q = query.trim().lowercase()
            allGroups.mapNotNull { group ->
                if (group.appLabel.lowercase().contains(q)) {
                    group
                } else {
                    val matching = group.widgets.filter { it.label.lowercase().contains(q) }
                    if (matching.isNotEmpty()) group.copy(widgets = matching) else null
                }
            }
        }
    }

    Column(
        modifier = modifier
            .fillMaxWidth()
            .padding(horizontal = 16.dp, vertical = 10.dp),
    ) {
        Box(
            modifier = Modifier
                .align(Alignment.CenterHorizontally)
                .padding(bottom = 8.dp)
                .width(38.dp)
                .height(4.dp)
                .clip(CircleShape)
                .background(MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.35f)),
        )

        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Column {
                Text(
                    text = "Widgets",
                    style = MaterialTheme.typography.headlineSmall,
                    fontWeight = FontWeight.Bold,
                )
                Text(
                    text = if (isLoading) {
                        "Loading available widgets..."
                    } else {
                        "Touch & hold a widget to drag it onto Home"
                    },
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
            }
            IconButton(onClick = onClose) {
                Icon(Icons.Default.Close, contentDescription = "Close Widget Picker")
            }
        }

        Spacer(modifier = Modifier.height(10.dp))

        OutlinedTextField(
            value = query,
            onValueChange = { query = it },
            modifier = Modifier.fillMaxWidth(),
            placeholder = { Text("Search widgets...") },
            leadingIcon = { Icon(Icons.Default.Search, contentDescription = null) },
            trailingIcon = {
                if (query.isNotEmpty()) {
                    IconButton(onClick = { query = "" }) {
                        Icon(Icons.Default.Close, contentDescription = "Clear")
                    }
                }
            },
            shape = CircleShape,
            singleLine = true,
        )

        Spacer(modifier = Modifier.height(12.dp))

        if (isLoading && filteredGroups.isEmpty()) {
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(240.dp),
                contentAlignment = Alignment.Center,
            ) {
                CircularProgressIndicator()
            }
        } else if (filteredGroups.isEmpty()) {
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(220.dp),
                contentAlignment = Alignment.Center,
            ) {
                Text(
                    text = "No matching widgets found",
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
            }
        } else {
            LazyColumn(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(480.dp),
                contentPadding = PaddingValues(bottom = 24.dp),
                verticalArrangement = Arrangement.spacedBy(10.dp),
            ) {
                items(filteredGroups, key = { it.packageName }) { group ->
                    val isExpanded = query.isNotBlank() || (expandedMap[group.packageName] ?: false)
                    Surface(
                        shape = RoundedCornerShape(18.dp),
                        color = MaterialTheme.colorScheme.surfaceContainerLow,
                        modifier = Modifier.fillMaxWidth(),
                    ) {
                        Column {
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .clickable { expandedMap[group.packageName] = !isExpanded }
                                    .padding(horizontal = 14.dp, vertical = 12.dp),
                                verticalAlignment = Alignment.CenterVertically,
                            ) {
                                val iconBmp = rememberAppIconBitmap(group.packageName)
                                if (iconBmp != null) {
                                    Image(
                                        bitmap = iconBmp,
                                        contentDescription = group.appLabel,
                                        modifier = Modifier
                                            .size(36.dp)
                                            .clip(RoundedCornerShape(10.dp)),
                                    )
                                } else {
                                    Icon(
                                        imageVector = Icons.Default.Widgets,
                                        contentDescription = null,
                                        modifier = Modifier.size(36.dp),
                                    )
                                }
                                Spacer(modifier = Modifier.width(12.dp))
                                Column(modifier = Modifier.weight(1f)) {
                                    Text(
                                        text = group.appLabel,
                                        style = MaterialTheme.typography.titleSmall,
                                        fontWeight = FontWeight.SemiBold,
                                        maxLines = 1,
                                        overflow = TextOverflow.Ellipsis,
                                    )
                                    Text(
                                        text = "${group.widgets.size} widget${if (group.widgets.size == 1) "" else "s"}",
                                        style = MaterialTheme.typography.bodySmall,
                                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                                    )
                                }
                                Icon(
                                    imageVector = if (isExpanded) Icons.Default.ExpandLess else Icons.Default.ExpandMore,
                                    contentDescription = null,
                                )
                            }

                            AnimatedVisibility(visible = isExpanded) {
                                Column(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .padding(start = 14.dp, end = 14.dp, bottom = 14.dp),
                                    verticalArrangement = Arrangement.spacedBy(10.dp),
                                ) {
                                    group.widgets.forEach { widget ->
                                        var itemBounds by remember(widget.providerInfo.provider) {
                                            mutableStateOf<Rect?>(null)
                                        }
                                        Surface(
                                            shape = RoundedCornerShape(14.dp),
                                            color = MaterialTheme.colorScheme.surfaceContainerHigh,
                                            modifier = Modifier
                                                .fillMaxWidth()
                                                .onGloballyPositioned { coords -> itemBounds = coords.boundsInRoot() }
                                                .pointerInput(widget.providerInfo.provider) {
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
                                                                    Toast.makeText(
                                                                        context,
                                                                        "Hold and drag widget onto Home screen",
                                                                        Toast.LENGTH_SHORT,
                                                                    ).show()
                                                                }
                                                                return@awaitEachGesture
                                                            }
                                                            if ((change.position - startPos).getDistance() > touchSlop) {
                                                                return@awaitEachGesture
                                                            }
                                                        }

                                                        if (!longPressed) return@awaitEachGesture

                                                        haptics.performHapticFeedback(HapticFeedbackType.LongPress)
                                                        val startRoot = itemBounds?.let { it.topLeft + startPos } ?: startPos
                                                        onStartDragWidget(widget, startRoot)
                                                    }
                                                },
                                        ) {
                                            Column(modifier = Modifier.padding(12.dp)) {
                                                Row(
                                                    modifier = Modifier.fillMaxWidth(),
                                                    horizontalArrangement = Arrangement.SpaceBetween,
                                                    verticalAlignment = Alignment.CenterVertically,
                                                ) {
                                                    Column(modifier = Modifier.weight(1f)) {
                                                        Text(
                                                            text = widget.label,
                                                            style = MaterialTheme.typography.bodyMedium,
                                                            fontWeight = FontWeight.Medium,
                                                            maxLines = 1,
                                                            overflow = TextOverflow.Ellipsis,
                                                        )
                                                        Text(
                                                            text = widget.spanText,
                                                            style = MaterialTheme.typography.labelSmall,
                                                            color = MaterialTheme.colorScheme.primary,
                                                        )
                                                    }
                                                    Surface(
                                                        shape = CircleShape,
                                                        color = MaterialTheme.colorScheme.secondaryContainer,
                                                    ) {
                                                        Row(
                                                            modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp),
                                                            verticalAlignment = Alignment.CenterVertically,
                                                        ) {
                                                            Icon(
                                                                imageVector = Icons.Default.DragIndicator,
                                                                contentDescription = null,
                                                                modifier = Modifier.size(15.dp),
                                                                tint = MaterialTheme.colorScheme.onSecondaryContainer,
                                                            )
                                                            Spacer(modifier = Modifier.width(3.dp))
                                                            Text(
                                                                text = "Hold & drag",
                                                                style = MaterialTheme.typography.labelSmall,
                                                                color = MaterialTheme.colorScheme.onSecondaryContainer,
                                                            )
                                                        }
                                                    }
                                                }

                                                val previewBmp by produceState<ImageBitmap?>(
                                                    initialValue = null,
                                                    key1 = widget.providerInfo.provider,
                                                ) {
                                                    value = controller.loadWidgetPreviewBitmap(widget.providerInfo)
                                                }
                                                if (previewBmp != null) {
                                                    Spacer(modifier = Modifier.height(8.dp))
                                                    Box(
                                                        modifier = Modifier
                                                            .fillMaxWidth()
                                                            .height(92.dp)
                                                            .clip(RoundedCornerShape(10.dp))
                                                            .background(MaterialTheme.colorScheme.surfaceContainerLowest),
                                                        contentAlignment = Alignment.Center,
                                                    ) {
                                                        Image(
                                                            bitmap = previewBmp!!,
                                                            contentDescription = widget.label,
                                                            contentScale = ContentScale.Fit,
                                                            modifier = Modifier
                                                                .fillMaxWidth()
                                                                .padding(8.dp),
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
                }
            }
        }
    }
}
