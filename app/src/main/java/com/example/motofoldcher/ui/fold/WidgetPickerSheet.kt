package com.rafyvitto.MotoFoldcher.ui.fold

import android.app.Activity
import android.appwidget.AppWidgetHost
import android.appwidget.AppWidgetHostView
import android.appwidget.AppWidgetManager
import android.appwidget.AppWidgetProviderInfo
import android.content.ComponentName
import android.content.Context
import android.content.Intent
import android.os.Bundle
import android.os.SystemClock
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
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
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
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.ExpandLess
import androidx.compose.material.icons.filled.ExpandMore
import androidx.compose.material.icons.filled.Height
import androidx.compose.material.icons.filled.Remove
import androidx.compose.material.icons.filled.Search
import androidx.compose.material.icons.filled.SwapHoriz
import androidx.compose.material.icons.filled.Widgets
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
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
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.ui.input.pointer.PointerEventPass
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.layout.boundsInRoot
import androidx.compose.ui.layout.onGloballyPositioned
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalHapticFeedback
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.viewinterop.AndroidView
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

private const val LAUNCHER_APPWIDGET_HOST_ID = 1024

@Immutable
data class AvailableWidgetItem(
    val providerInfo: AppWidgetProviderInfo,
    val label: String,
    val appLabel: String,
    val packageName: String,
    val spanText: String,
    val defaultHeightDp: Int,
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
                val cols = ceil((info.minWidth + 30f) / 70f).toInt().coerceIn(1, 5)
                val rows = ceil((info.minHeight + 30f) / 70f).toInt().coerceIn(1, 5)
                val estHeight = (rows * 78).coerceIn(110, 300)

                AvailableWidgetItem(
                    providerInfo = info,
                    label = label,
                    appLabel = appLabel,
                    packageName = pkg,
                    spanText = "${cols}×${rows}",
                    defaultHeightDp = estHeight,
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
): (AvailableWidgetItem) -> Unit {
    val context = LocalContext.current
    val latestOnWidgetPinned by rememberUpdatedState(onWidgetPinned)
    var pendingItem by remember { mutableStateOf<AvailableWidgetItem?>(null) }
    var pendingWidgetId by remember { mutableStateOf(-1) }

    fun finalize(item: AvailableWidgetItem, widgetId: Int) {
        latestOnWidgetPinned(
            PinnedWidgetEntry(
                appWidgetId = widgetId,
                providerComponent = item.providerInfo.provider.flattenToString(),
                label = item.label,
                heightDp = item.defaultHeightDp,
            ),
        )
    }

    val bindLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.StartActivityForResult(),
    ) { result ->
        val item = pendingItem
        val id = pendingWidgetId
        pendingItem = null
        pendingWidgetId = -1
        if (item == null || id == -1) return@rememberLauncherForActivityResult

        if (result.resultCode == Activity.RESULT_OK) {
            finalize(item, id)
        } else {
            controller.deleteId(id)
            Toast.makeText(context, "Widget permission denied", Toast.LENGTH_SHORT).show()
        }
    }

    return remember(controller, bindLauncher) {
        { item: AvailableWidgetItem ->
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
                finalize(item, widgetId)
            } else {
                pendingItem = item
                pendingWidgetId = widgetId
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
 * Renders a directly movable & resizable Android AppWidget on the home screen.
 * Uses [LauncherAppWidgetHostView] to intercept long-presses cleanly before native child views
 * can consume them, while keeping normal widget taps and scrolling intact.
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
) {
    val context = LocalContext.current
    val spec = LocalThemeSpec.current
    val haptics = LocalHapticFeedback.current
    var showMenu by remember { mutableStateOf(false) }
    var cardBounds by remember { mutableStateOf<Rect?>(null) }

    val latestAllowMove by rememberUpdatedState(allowMove)
    val latestDragHaptics by rememberUpdatedState(dragHapticsEnabled)
    val latestUnfoldedSplit by rememberUpdatedState(isUnfoldedSplit)
    val latestOnDropWidget by rememberUpdatedState(onDropWidget)

    val providerInfo = remember(entry.appWidgetId, entry.providerComponent) {
        controller.appWidgetManager.getAppWidgetInfo(entry.appWidgetId)
            ?: ComponentName.unflattenFromString(entry.providerComponent)?.let { cn ->
                controller.appWidgetManager.installedProviders.firstOrNull { it.provider == cn }
            }
    }

    val shape = RoundedCornerShape(spec.cardRadius)
    val isBeingDragged = dragState.draggingWidgetId == entry.appWidgetId

    Box(
        modifier = modifier
            .fillMaxWidth()
            .onGloballyPositioned { coords -> cardBounds = coords.boundsInRoot() }
            .then(
                if (providerInfo == null) {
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
        Column {
            Surface(
                shape = shape,
                color = if (spec.glass) Color.White.copy(alpha = 0.14f) else Color.Transparent,
                border = if (isEditMode || isBeingDragged) {
                    BorderStroke(1.5.dp, MaterialTheme.colorScheme.primary)
                } else {
                    null
                },
                modifier = Modifier
                    .fillMaxWidth()
                    .height(entry.heightDp.dp)
                    .alpha(if (isBeingDragged) 0.28f else 1f)
                    .clip(shape)
                    .glassEdge(shape = shape, enabled = spec.glass, strength = 0.7f, rimAlpha = 0.2f),
            ) {
                if (providerInfo != null) {
                    AndroidView(
                        factory = { ctx ->
                            controller.appWidgetHost.createView(ctx, entry.appWidgetId, providerInfo).apply {
                                setAppWidget(entry.appWidgetId, providerInfo)
                            }
                        },
                        update = { hostView: AppWidgetHostView ->
                            val opts = Bundle().apply {
                                putInt(AppWidgetManager.OPTION_APPWIDGET_MIN_HEIGHT, entry.heightDp)
                                putInt(AppWidgetManager.OPTION_APPWIDGET_MAX_HEIGHT, entry.heightDp)
                            }
                            hostView.updateAppWidgetOptions(opts)
                            (hostView as? LauncherAppWidgetHostView)?.apply {
                                allowInterceptLongPress = true
                                onLongPressHaptic = {
                                    if (latestDragHaptics) {
                                        haptics.performHapticFeedback(HapticFeedbackType.LongPress)
                                    }
                                    if (!latestAllowMove) {
                                        showMenu = true
                                    }
                                }
                                onDragStart = { startWindowPos ->
                                    if (latestAllowMove) {
                                        dragState.startWidgetDrag(
                                            widgetId = entry.appWidgetId,
                                            label = entry.label,
                                            unfolded = latestUnfoldedSplit,
                                            startPosInRoot = startWindowPos,
                                        )
                                    }
                                }
                                // Root pointerInput(Unit) in MainActivity provides single smooth 120Hz tracking
                                // without AndroidView layout-shift jitter.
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
                        modifier = Modifier.fillMaxWidth(),
                    )
                } else {
                    Surface(
                        color = MaterialTheme.colorScheme.surfaceContainerLow.copy(alpha = 0.7f),
                        shape = shape,
                        modifier = Modifier.fillMaxWidth(),
                    ) {
                        Column(
                            modifier = Modifier
                                .fillMaxWidth()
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

            if (isEditMode && (allowMove || allowResize)) {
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
                                onClick = { onResize((entry.heightDp - 36).coerceAtLeast(100)) },
                                modifier = Modifier.size(32.dp),
                            ) {
                                Icon(Icons.Default.Remove, contentDescription = "Shorter", modifier = Modifier.size(16.dp))
                            }
                            IconButton(
                                onClick = { onResize((entry.heightDp + 36).coerceAtMost(340)) },
                                modifier = Modifier.size(32.dp),
                            ) {
                                Icon(Icons.Default.Add, contentDescription = "Taller", modifier = Modifier.size(16.dp))
                            }
                        }
                        IconButton(
                            onClick = {
                                controller.deleteId(entry.appWidgetId)
                                onRemove()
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

        DropdownMenu(expanded = showMenu, onDismissRequest = { showMenu = false }) {
            if (!isEditMode && (allowMove || allowResize)) {
                DropdownMenuItem(
                    leadingIcon = { Icon(Icons.Default.Widgets, contentDescription = null) },
                    text = { Text("Resize / Edit widget") },
                    onClick = {
                        showMenu = false
                        onEnterEditMode()
                    },
                )
            }
            if (allowMove) {
                DropdownMenuItem(
                    leadingIcon = { Icon(if (entry.placeAtBottom) Icons.Default.ArrowUpward else Icons.Default.ArrowDownward, contentDescription = null) },
                    text = { Text(if (entry.placeAtBottom) "Move to top of page" else "Move to bottom of page") },
                    onClick = {
                        showMenu = false
                        onToggleTopBottom()
                    },
                )
                DropdownMenuItem(
                    leadingIcon = { Icon(Icons.Default.ArrowUpward, contentDescription = null) },
                    text = { Text("Move earlier in list") },
                    onClick = {
                        showMenu = false
                        onMoveOrder(-1)
                    },
                )
                DropdownMenuItem(
                    leadingIcon = { Icon(Icons.Default.ArrowDownward, contentDescription = null) },
                    text = { Text("Move later in list") },
                    onClick = {
                        showMenu = false
                        onMoveOrder(1)
                    },
                )
                DropdownMenuItem(
                    leadingIcon = { Icon(Icons.Default.SwapHoriz, contentDescription = null) },
                    text = { Text("Move to next page") },
                    onClick = {
                        showMenu = false
                        onMovePage(1)
                    },
                )
                if (entry.pageIndex > 0) {
                    DropdownMenuItem(
                        leadingIcon = { Icon(Icons.Default.SwapHoriz, contentDescription = null) },
                        text = { Text("Move to previous page") },
                        onClick = {
                            showMenu = false
                            onMovePage(-1)
                        },
                    )
                }
                if (isUnfoldedSplit) {
                    DropdownMenuItem(
                        leadingIcon = { Icon(Icons.Default.SwapHoriz, contentDescription = null) },
                        text = { Text("Move to other screen half") },
                        onClick = {
                            showMenu = false
                            onSwapPane()
                        },
                    )
                }
            }
            if (allowResize) {
                DropdownMenuItem(
                    leadingIcon = { Icon(Icons.Default.Height, contentDescription = null) },
                    text = { Text("Taller (+40dp)") },
                    onClick = {
                        showMenu = false
                        onResize((entry.heightDp + 40).coerceAtMost(340))
                    },
                )
                DropdownMenuItem(
                    leadingIcon = { Icon(Icons.Default.Height, contentDescription = null) },
                    text = { Text("Shorter (-40dp)") },
                    onClick = {
                        showMenu = false
                        onResize((entry.heightDp - 40).coerceAtLeast(100))
                    },
                )
            }
            DropdownMenuItem(
                leadingIcon = { Icon(Icons.Default.Delete, contentDescription = null) },
                text = { Text("Remove widget") },
                onClick = {
                    showMenu = false
                    controller.deleteId(entry.appWidgetId)
                    onRemove()
                    Toast.makeText(context, "Widget removed", Toast.LENGTH_SHORT).show()
                },
            )
        }
    }
}

/**
 * Expressive / Liquid Glass Widget Picker grouped by app with search and previews.
 */
@Composable
fun WidgetPickerSheet(
    controller: LauncherWidgetController,
    onSelectWidget: (AvailableWidgetItem) -> Unit,
    onClose: () -> Unit,
    modifier: Modifier = Modifier,
) {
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
                        "${allGroups.sumOf { it.widgets.size }} widgets from ${allGroups.size} apps"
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
                                        Surface(
                                            shape = RoundedCornerShape(14.dp),
                                            color = MaterialTheme.colorScheme.surfaceContainerHigh,
                                            modifier = Modifier
                                                .fillMaxWidth()
                                                .clickable { onSelectWidget(widget) },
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
                                                        color = MaterialTheme.colorScheme.primaryContainer,
                                                    ) {
                                                        Row(
                                                            modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp),
                                                            verticalAlignment = Alignment.CenterVertically,
                                                        ) {
                                                            Icon(
                                                                imageVector = Icons.Default.Add,
                                                                contentDescription = null,
                                                                modifier = Modifier.size(16.dp),
                                                                tint = MaterialTheme.colorScheme.onPrimaryContainer,
                                                            )
                                                            Spacer(modifier = Modifier.width(4.dp))
                                                            Text(
                                                                text = "Add",
                                                                style = MaterialTheme.typography.labelSmall,
                                                                color = MaterialTheme.colorScheme.onPrimaryContainer,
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
