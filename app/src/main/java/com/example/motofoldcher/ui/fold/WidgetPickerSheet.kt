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
import android.os.Handler
import android.os.Looper
import android.os.SystemClock
import android.provider.Settings
import android.util.LruCache
import android.util.SizeF
import android.view.MotionEvent
import android.view.View
import android.view.ViewConfiguration
import android.view.ViewGroup
import android.widget.RemoteViews
import android.widget.StackView
import android.widget.Toast
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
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
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.layout.wrapContentSize
import androidx.compose.foundation.layout.wrapContentWidth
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
import androidx.compose.material.icons.filled.Edit
import androidx.compose.material.icons.filled.ExpandLess
import androidx.compose.material.icons.filled.ExpandMore
import androidx.compose.material.icons.filled.Info
import androidx.compose.material.icons.filled.Layers
import androidx.compose.material.icons.filled.MoreHoriz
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
import androidx.compose.runtime.key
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
import androidx.compose.ui.graphics.lerp
import androidx.compose.ui.graphics.luminance
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.ui.input.pointer.PointerEventPass
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.layout.boundsInRoot
import androidx.compose.ui.layout.onGloballyPositioned
import androidx.compose.ui.layout.onSizeChanged
import androidx.compose.ui.layout.positionInRoot
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.platform.LocalHapticFeedback
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.IntOffset
import androidx.compose.ui.unit.dp
import androidx.compose.ui.viewinterop.AndroidView
import androidx.compose.ui.window.Popup
import androidx.compose.ui.window.PopupProperties
import androidx.core.graphics.drawable.toBitmap
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.LifecycleEventObserver
import androidx.lifecycle.compose.LocalLifecycleOwner
import androidx.compose.ui.res.stringResource
import com.rafyvitto.MotoFoldcher.R
import com.rafyvitto.MotoFoldcher.fold.HomeDragState
import com.rafyvitto.MotoFoldcher.fold.HomeReorderLogic
import com.rafyvitto.MotoFoldcher.fold.PinnedWidgetEntry
import com.rafyvitto.MotoFoldcher.fold.rememberAppIconBitmap
import com.rafyvitto.MotoFoldcher.ui.theme.ExpressiveLoadingIndicator
import com.rafyvitto.MotoFoldcher.ui.theme.LocalGlassAvailable
import com.rafyvitto.MotoFoldcher.ui.theme.AuroraPalette
import com.rafyvitto.MotoFoldcher.ui.theme.LocalAuroraGlow
import com.rafyvitto.MotoFoldcher.ui.theme.LocalThemeSpec
import com.rafyvitto.MotoFoldcher.ui.theme.WidgetBoundsExtractor
import com.rafyvitto.MotoFoldcher.ui.theme.WidgetBoundsMath
import com.rafyvitto.MotoFoldcher.ui.theme.WidgetContentBounds
import com.rafyvitto.MotoFoldcher.ui.theme.frostedAcrylicBevel
import com.rafyvitto.MotoFoldcher.ui.theme.frostedWallpaperBackdrop
import com.rafyvitto.MotoFoldcher.ui.theme.LocalHomeBackdropHazeState
import com.rafyvitto.MotoFoldcher.ui.theme.liquidGlassHazeBackdrop
import com.rafyvitto.MotoFoldcher.ui.theme.material3FrostedBackdrop
import com.rafyvitto.MotoFoldcher.ui.theme.liquidGlassLensRim
import com.rafyvitto.MotoFoldcher.ui.theme.rememberAccentColors
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.delay
import kotlinx.coroutines.withContext
import kotlin.math.ceil
import kotlin.math.floor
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
    private val longPressTimeout = ViewConfiguration.getLongPressTimeout().toLong().coerceAtLeast(500L)

    private var downRawX = 0f
    private var downRawY = 0f
    var lastDownLocalOffset: Offset = Offset.Zero
        private set
    private var activePointerId = MotionEvent.INVALID_POINTER_ID
    private var hasLongPressed = false
    private var draggedBeyondSlop = false
    private var touchCancelledOrMoved = false

    var onLongPressHaptic: (() -> Unit)? = null
    var onDragStart: ((Offset) -> Unit)? = null
    var onDragMove: ((Offset) -> Unit)? = null
    var onDragFinish: ((wasDragged: Boolean) -> Unit)? = null
    var onVisualContentChanged: (() -> Unit)? = null
    var allowInterceptLongPress: Boolean = true
    var blockChildTouches: Boolean = false
    var callbackOwner: Any? = null

    private var hasRenderedContent: Boolean = false
    private var lastLayoutSizeKey: Long = -1L

    /**
     * True when the point ([x], [y] in this view's pixels) lies on widget content that scrolls by
     * itself (a list/grid/scroll view that can still scroll, or a StackView), so Home swipe gestures
     * must leave that touch to the widget.
     */
    fun hasScrollableContentAt(x: Float, y: Float): Boolean = findScrollableAt(this, x, y)

    private fun findScrollableAt(view: View, x: Float, y: Float): Boolean {
        if (view !== this && (view.canScrollVertically(1) || view.canScrollVertically(-1) || view is StackView)) {
            return true
        }
        if (view !is ViewGroup) return false
        for (i in view.childCount - 1 downTo 0) {
            val child = view.getChildAt(i) ?: continue
            if (child.visibility != View.VISIBLE) continue
            val cx = x + view.scrollX - child.left - child.translationX
            val cy = y + view.scrollY - child.top - child.translationY
            if (cx >= 0f && cy >= 0f && cx < child.width && cy < child.height && findScrollableAt(child, cx, cy)) {
                return true
            }
        }
        return false
    }

    override fun onLayout(changed: Boolean, left: Int, top: Int, right: Int, bottom: Int) {
        super.onLayout(changed, left, top, right, bottom)
        val w = right - left
        val h = bottom - top
        if (w > 0 && h > 0) {
            val sizeKey = (w.toLong() shl 32) or (h.toLong() and 0xFFFFFFFFL)
            if (changed || sizeKey != lastLayoutSizeKey) {
                lastLayoutSizeKey = sizeKey
                post { onVisualContentChanged?.invoke() }
            }
        }
    }

    override fun updateAppWidget(remoteViews: RemoteViews?) {
        // Guard against transient null RemoteViews updates wiping already-rendered live content
        // with an empty/transparent initialLayout (a common cause of widgets going blank randomly).
        if (remoteViews == null && hasRenderedContent && !isContentBlank()) {
            return
        }
        super.updateAppWidget(remoteViews)
        if (remoteViews != null && !isContentBlank()) {
            hasRenderedContent = true
        }
        // Compose's AndroidView does not always re-measure/re-layout when AppWidgetHostView
        // dynamically swaps child RemoteViews asynchronously; force an immediate layout+redraw pass!
        requestLayout()
        invalidate()
        post {
            if (isAttachedToWindow && width > 0 && height > 0) {
                measure(
                    MeasureSpec.makeMeasureSpec(width, MeasureSpec.EXACTLY),
                    MeasureSpec.makeMeasureSpec(height, MeasureSpec.EXACTLY),
                )
                layout(left, top, right, bottom)
                invalidate()
                onVisualContentChanged?.invoke()
            }
        }
    }

    fun isContentBlank(): Boolean {
        if (childCount == 0) return true
        val first = getChildAt(0) ?: return true
        if (first.visibility != VISIBLE) return true
        if (first is ViewGroup && first.childCount == 0 && first.background == null) return true
        return false
    }

    fun clearCallbacksIfOwner(owner: Any) {
        if (callbackOwner === owner) {
            onLongPressHaptic = null
            onDragStart = null
            onDragMove = null
            onDragFinish = null
            onVisualContentChanged = null
            callbackOwner = null
        }
    }

    fun clearAllCallbacks() {
        onLongPressHaptic = null
        onDragStart = null
        onDragMove = null
        onDragFinish = null
        onVisualContentChanged = null
        callbackOwner = null
    }

    private val longPressRunnable = Runnable {
        if (!allowInterceptLongPress || blockChildTouches || touchCancelledOrMoved || !isAttachedToWindow) {
            return@Runnable
        }
        hasLongPressed = true
        draggedBeyondSlop = false
        parent?.requestDisallowInterceptTouchEvent(true)
        onLongPressHaptic?.invoke()
    }

    private fun cancelPendingLongPress() {
        touchCancelledOrMoved = true
        removeCallbacks(longPressRunnable)
    }

    private fun toWindowOffset(localX: Float, localY: Float): Offset {
        val loc = IntArray(2)
        getLocationInWindow(loc)
        return Offset(loc[0] + localX, loc[1] + localY)
    }

    /** Captures a 1:1 bitmap snapshot of this live widget for unclipped root-level dragging. */
    fun captureSnapshot(): ImageBitmap? = runCatching {
        val w = width
        val h = height
        if (w <= 0 || h <= 0 || !isAttachedToWindow) return@runCatching null
        val scale = minOf(1f, 2048f / maxOf(w, h).toFloat())
        val bw = (w * scale).roundToInt().coerceAtLeast(1)
        val bh = (h * scale).roundToInt().coerceAtLeast(1)
        val bmp = android.graphics.Bitmap.createBitmap(bw, bh, android.graphics.Bitmap.Config.ARGB_8888)
        val canvas = android.graphics.Canvas(bmp)
        if (scale != 1f) canvas.scale(scale, scale)
        draw(canvas)
        bmp.asImageBitmap()
    }.getOrNull()

    override fun requestDisallowInterceptTouchEvent(disallowIntercept: Boolean) {
        if (disallowIntercept && !hasLongPressed) {
            // A scrollable child RemoteView (ListView/RecyclerView) claimed this touch for scrolling;
            // immediately cancel our long-press detector so scrolling inside a widget never drags it!
            cancelPendingLongPress()
        }
        super.requestDisallowInterceptTouchEvent(disallowIntercept)
    }

    override fun dispatchTouchEvent(ev: MotionEvent): Boolean {
        if (blockChildTouches) {
            cancelPendingLongPress()
            return false
        }
        if (allowInterceptLongPress) {
            when (ev.actionMasked) {
                MotionEvent.ACTION_DOWN -> {
                    activePointerId = ev.getPointerId(0)
                    downRawX = ev.rawX
                    downRawY = ev.rawY
                    lastDownLocalOffset = Offset(ev.x, ev.y)
                    hasLongPressed = false
                    draggedBeyondSlop = false
                    touchCancelledOrMoved = false
                    removeCallbacks(longPressRunnable)
                    postDelayed(longPressRunnable, longPressTimeout)
                }
                MotionEvent.ACTION_POINTER_DOWN -> {
                    // Multi-touch gesture (e.g. pinch) is never a widget long-press
                    if (!hasLongPressed) cancelPendingLongPress()
                }
                MotionEvent.ACTION_MOVE -> {
                    if (!hasLongPressed && !touchCancelledOrMoved) {
                        val dx = ev.rawX - downRawX
                        val dy = ev.rawY - downRawY
                        // Track RAW screen coordinates so HorizontalPager sliding the widget under
                        // the finger still immediately cancels long-press!
                        if (dx * dx + dy * dy > touchSlop * touchSlop) {
                            cancelPendingLongPress()
                        }
                    }
                }
                MotionEvent.ACTION_UP -> {
                    removeCallbacks(longPressRunnable)
                    if (!hasLongPressed) {
                        touchCancelledOrMoved = true
                    }
                    activePointerId = MotionEvent.INVALID_POINTER_ID
                }
                MotionEvent.ACTION_CANCEL -> {
                    removeCallbacks(longPressRunnable)
                    activePointerId = MotionEvent.INVALID_POINTER_ID
                    if (!hasLongPressed) {
                        touchCancelledOrMoved = true
                    } else if (!draggedBeyondSlop) {
                        // Cancelled before drag started (e.g. parent pager stole gesture): reset cleanly
                        // WITHOUT entering resize mode or starting a drag!
                        hasLongPressed = false
                        draggedBeyondSlop = false
                        touchCancelledOrMoved = true
                    }
                }
            }
        }
        return super.dispatchTouchEvent(ev)
    }

    override fun onInterceptTouchEvent(ev: MotionEvent): Boolean {
        if (blockChildTouches) return true
        if (!allowInterceptLongPress) return super.onInterceptTouchEvent(ev)
        if (hasLongPressed) {
            if (ev.actionMasked == MotionEvent.ACTION_UP) {
                removeCallbacks(longPressRunnable)
                val wasDragged = draggedBeyondSlop
                hasLongPressed = false
                draggedBeyondSlop = false
                parent?.requestDisallowInterceptTouchEvent(false)
                onDragFinish?.invoke(wasDragged)
            } else if (ev.actionMasked == MotionEvent.ACTION_CANCEL) {
                removeCallbacks(longPressRunnable)
                hasLongPressed = false
                draggedBeyondSlop = false
                parent?.requestDisallowInterceptTouchEvent(false)
            }
            return true
        }
        return false
    }

    override fun onTouchEvent(ev: MotionEvent): Boolean {
        if (blockChildTouches) return false
        if (!hasLongPressed) return super.onTouchEvent(ev)
        val dragStartSlop = touchSlop * 1.8f
        when (ev.actionMasked) {
            MotionEvent.ACTION_MOVE -> {
                val pos = toWindowOffset(ev.x, ev.y)
                if (!draggedBeyondSlop) {
                    val dx = ev.rawX - downRawX
                    val dy = ev.rawY - downRawY
                    if (dx * dx + dy * dy > dragStartSlop * dragStartSlop) {
                        draggedBeyondSlop = true
                        // Release parent disallow so Compose root pointerInput(Unit) tracks drag across pages
                        parent?.requestDisallowInterceptTouchEvent(false)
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
                parent?.requestDisallowInterceptTouchEvent(false)
                onDragFinish?.invoke(wasDragged)
                return true
            }
            MotionEvent.ACTION_CANCEL -> {
                removeCallbacks(longPressRunnable)
                hasLongPressed = false
                draggedBeyondSlop = false
                parent?.requestDisallowInterceptTouchEvent(false)
                // Do NOT invoke onDragFinish(false) on ACTION_CANCEL; if a drag already started,
                // MainActivity's root pointerInput(Unit) owns and finalizes it cleanly.
                return true
            }
        }
        return true
    }

    override fun performClick(): Boolean = super.performClick()

    override fun cancelLongPress() {
        super.cancelLongPress()
        cancelPendingLongPress()
    }

    override fun onDetachedFromWindow() {
        cancelPendingLongPress()
        hasLongPressed = false
        draggedBeyondSlop = false
        super.onDetachedFromWindow()
    }

    override fun onWindowFocusChanged(hasWindowFocus: Boolean) {
        if (!hasWindowFocus) {
            cancelPendingLongPress()
        }
        super.onWindowFocusChanged(hasWindowFocus)
    }
}

class LauncherAppWidgetHost(
    context: Context,
    hostId: Int,
    private val onProvidersChangedCallback: () -> Unit = {},
    private val onProviderChangedCallback: (Int, AppWidgetProviderInfo?) -> Unit = { _, _ -> },
) : AppWidgetHost(context, hostId) {
    override fun onCreateView(
        context: Context,
        appWidgetId: Int,
        appWidget: AppWidgetProviderInfo?,
    ): AppWidgetHostView = LauncherAppWidgetHostView(context)

    override fun onProvidersChanged() {
        super.onProvidersChanged()
        onProvidersChangedCallback()
    }

    override fun onProviderChanged(appWidgetId: Int, appWidget: AppWidgetProviderInfo) {
        super.onProviderChanged(appWidgetId, appWidget)
        onProviderChangedCallback(appWidgetId, appWidget)
    }
}

@Stable
class LauncherWidgetController(context: Context) {
    private val hostContext = context
    private val appContext = context.applicationContext
    private val mainHandler = Handler(Looper.getMainLooper())
    val appWidgetManager: AppWidgetManager = AppWidgetManager.getInstance(appContext)

    private val hostViewCache = HashMap<Int, AppWidgetHostView>()
    private val lastSentSizeCache = HashMap<Int, Triple<Int, Int, Int>>()
    private val widgetEpochs = mutableStateMapOf<Int, Int>()

    @Volatile
    private var isListening: Boolean = false

    val appWidgetHost: AppWidgetHost = LauncherAppWidgetHost(
        context = hostContext,
        hostId = LAUNCHER_APPWIDGET_HOST_ID,
        onProvidersChangedCallback = {
            cachedWidgetGroups = emptyList()
            providersByComponent = null
            mainHandler.post { recoverBlankWidgetsIfNeeded() }
        },
        onProviderChangedCallback = { appWidgetId, newInfo ->
            mainHandler.post {
                val cached = hostViewCache[appWidgetId]
                lastSentSizeCache.remove(appWidgetId)
                val needsRecreate = cached == null ||
                    ((cached as? LauncherAppWidgetHostView)?.isContentBlank() ?: (cached.childCount == 0)) ||
                    (newInfo != null && cached.appWidgetInfo?.provider != newInfo.provider)
                if (needsRecreate) {
                    val old = hostViewCache.remove(appWidgetId)
                    (old as? LauncherAppWidgetHostView)?.clearAllCallbacks()
                    (old?.parent as? ViewGroup)?.removeView(old)
                    bumpWidgetEpoch(appWidgetId)
                } else if (newInfo != null) {
                    runCatching { cached.setAppWidget(appWidgetId, newInfo) }
                    cached.requestLayout()
                    cached.invalidate()
                    bumpWidgetEpoch(appWidgetId)
                }
            }
        },
    )

    fun widgetEpoch(appWidgetId: Int): Int = widgetEpochs[appWidgetId] ?: 0

    private fun bumpWidgetEpoch(appWidgetId: Int) {
        widgetEpochs[appWidgetId] = (widgetEpochs[appWidgetId] ?: 0) + 1
    }

    fun startListening() {
        if (isListening) return
        try {
            appWidgetHost.startListening()
            isListening = true
        } catch (_: Exception) {
            // Recover cleanly from TransactionTooLargeException / DeadObjectException so future retries run
            isListening = false
        }
    }

    fun stopListening() {
        if (!isListening) return
        try {
            appWidgetHost.stopListening()
        } catch (_: Exception) {
        } finally {
            isListening = false
        }
    }

    fun getOrCreateHostView(
        appWidgetId: Int,
        providerInfo: AppWidgetProviderInfo,
    ): AppWidgetHostView {
        if (!isListening) {
            startListening()
        }
        val cached = hostViewCache[appWidgetId]
        val cachedBlank = (cached as? LauncherAppWidgetHostView)?.isContentBlank() ?: ((cached?.childCount ?: 0) == 0)
        if (cached != null &&
            cached.appWidgetInfo?.provider == providerInfo.provider &&
            !cachedBlank
        ) {
            (cached.parent as? ViewGroup)?.removeView(cached)
            return cached
        }
        if (cached != null) {
            (cached as? LauncherAppWidgetHostView)?.clearAllCallbacks()
            (cached.parent as? ViewGroup)?.removeView(cached)
            hostViewCache.remove(appWidgetId)
        }
        val created = runCatching {
            // AppWidgetHost.createView() already calls setAppWidget() and fetches/applies
            // the latest RemoteViews; avoid a redundant second setAppWidget() call.
            appWidgetHost.createView(hostContext, appWidgetId, providerInfo)
        }.getOrElse {
            LauncherAppWidgetHostView(hostContext).apply {
                setAppWidget(appWidgetId, providerInfo)
            }
        }
        hostViewCache[appWidgetId] = created
        lastSentSizeCache.remove(appWidgetId)
        return created
    }

    fun updateHostViewSizeIfNeeded(
        hostView: AppWidgetHostView,
        appWidgetId: Int,
        widthDp: Int,
        heightDp: Int,
        configVersion: Int,
    ) {
        if (appWidgetId <= 0 || widthDp < 32 || heightDp < 32) return
        val sizeKey = Triple(widthDp, heightDp, configVersion)
        if (lastSentSizeCache[appWidgetId] == sizeKey) return
        lastSentSizeCache[appWidgetId] = sizeKey
        runCatching {
            val existingOpts = runCatching { appWidgetManager.getAppWidgetOptions(appWidgetId) }
                .getOrNull()
                ?.let { Bundle(it) }
                ?: Bundle()
            existingOpts.putInt(
                AppWidgetManager.OPTION_APPWIDGET_HOST_CATEGORY,
                AppWidgetProviderInfo.WIDGET_CATEGORY_HOME_SCREEN,
            )
            existingOpts.putInt(AppWidgetManager.OPTION_APPWIDGET_MIN_WIDTH, widthDp)
            existingOpts.putInt(AppWidgetManager.OPTION_APPWIDGET_MAX_WIDTH, widthDp)
            existingOpts.putInt(AppWidgetManager.OPTION_APPWIDGET_MIN_HEIGHT, heightDp)
            existingOpts.putInt(AppWidgetManager.OPTION_APPWIDGET_MAX_HEIGHT, heightDp)
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.S) {
                hostView.updateAppWidgetSize(
                    existingOpts,
                    listOf(SizeF(widthDp.toFloat(), heightDp.toFloat())),
                )
            } else {
                hostView.updateAppWidgetOptions(existingOpts)
            }
            hostView.requestLayout()
            hostView.invalidate()
        }
    }

    /**
     * Re-verifies active widget listening and refreshes any blank or stale host views when
     * returning to the Home screen (e.g. after unlocking or returning from another app).
     */
    fun onHostStart() {
        // Always re-invoke startListening() on Activity onStart() so Android's AppWidgetService
        // pushes fresh cached RemoteViews and rebinds collection adapters (Google News, Gmail, etc.).
        try {
            appWidgetHost.startListening()
            isListening = true
        } catch (_: Exception) {
            isListening = false
        }
        recoverBlankWidgetsIfNeeded()
        // Trigger a gentle relayout/redraw pass on all mounted widget views so async RemoteViews
        // updates delivered while the launcher was stopped paint immediately.
        for ((_, view) in hostViewCache.entries) {
            if (view.isAttachedToWindow) {
                view.requestLayout()
                view.invalidate()
            }
        }
    }

    fun onHostStop() {
        stopListening()
    }

    fun recoverBlankWidgetsIfNeeded() {
        if (!isListening) {
            startListening()
        }
        val blankIds = mutableListOf<Int>()
        for ((id, view) in hostViewCache.entries) {
            val isBlank = (view as? LauncherAppWidgetHostView)?.isContentBlank() ?: (view.childCount == 0)
            if (isBlank && appWidgetManager.getAppWidgetInfo(id) != null) {
                blankIds.add(id)
            }
        }
        for (id in blankIds) {
            val old = hostViewCache.remove(id)
            (old as? LauncherAppWidgetHostView)?.clearAllCallbacks()
            (old?.parent as? ViewGroup)?.removeView(old)
            lastSentSizeCache.remove(id)
            bumpWidgetEpoch(id)
        }
    }

    fun invalidateWidgetAfterConfigure(appWidgetId: Int) {
        lastSentSizeCache.remove(appWidgetId)
        // Always detach & recreate the AppWidgetHostView after configuration so Android's
        // AppWidgetHost.createView() pulls the freshly saved RemoteViews from AppWidgetService
        // even when the widget already had non-blank content prior to reconfiguration!
        val old = hostViewCache.remove(appWidgetId)
        (old as? LauncherAppWidgetHostView)?.clearAllCallbacks()
        (old?.parent as? ViewGroup)?.removeView(old)
        if (!isListening) {
            startListening()
        }
        bumpWidgetEpoch(appWidgetId)
    }

    fun clearCache() {
        for (view in hostViewCache.values) {
            (view as? LauncherAppWidgetHostView)?.clearAllCallbacks()
            (view.parent as? ViewGroup)?.removeView(view)
        }
        hostViewCache.clear()
        lastSentSizeCache.clear()
    }

    fun allocateId(): Int = appWidgetHost.allocateAppWidgetId()

    fun deleteId(appWidgetId: Int) {
        val old = hostViewCache.remove(appWidgetId)
        (old as? LauncherAppWidgetHostView)?.clearAllCallbacks()
        (old?.parent as? ViewGroup)?.removeView(old)
        lastSentSizeCache.remove(appWidgetId)
        widgetEpochs.remove(appWidgetId)
        try {
            appWidgetHost.deleteAppWidgetId(appWidgetId)
        } catch (_: Exception) {
        }
    }

    @Volatile
    var cachedWidgetGroups: List<WidgetAppGroup> = emptyList()
        private set

    /**
     * Installed widget providers by component, filled by [loadWidgetGroupsAsync] or on first
     * [cachedProviderInfo] miss, and cleared when the system reports provider changes. Avoids
     * querying the full provider list (a binder call) for every widget card.
     */
    @Volatile
    private var providersByComponent: Map<ComponentName, AppWidgetProviderInfo>? = null

    fun cachedProviderInfo(component: ComponentName): AppWidgetProviderInfo? {
        val map = providersByComponent ?: runCatching {
            appWidgetManager.installedProviders.associateBy { it.provider }
        }.getOrDefault(emptyMap()).also { providersByComponent = it }
        return map[component]
    }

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
            providersByComponent = providers.associateBy { it.provider }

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
                val dmDensity = appContext.resources.displayMetrics.density.coerceAtLeast(1f)
                val minWidthDp = info.minWidth / dmDensity
                val minHeightDp = info.minHeight / dmDensity
                val cols = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.S && info.targetCellWidth > 0) {
                    info.targetCellWidth.coerceIn(1, 5)
                } else {
                    ceil((minWidthDp + 24f) / 76f).toInt().coerceIn(1, 5)
                }
                val rows = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.S && info.targetCellHeight > 0) {
                    info.targetCellHeight.coerceIn(1, 4)
                } else {
                    ceil((minHeightDp + 24f) / 76f).toInt().coerceIn(1, 4)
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
            // Preserve the drawable's natural aspect ratio (never distort into a fixed 320x160 box!)
            val maxW = 480f
            val maxH = 260f
            val intrinsicW = drawable.intrinsicWidth
            val intrinsicH = drawable.intrinsicHeight
            val (outW, outH) = if (intrinsicW > 0 && intrinsicH > 0) {
                val scale = minOf(maxW / intrinsicW.toFloat(), maxH / intrinsicH.toFloat(), 2f)
                (intrinsicW * scale).roundToInt().coerceIn(48, maxW.toInt()) to
                    (intrinsicH * scale).roundToInt().coerceIn(48, maxH.toInt())
            } else {
                val aspect = if (info.minWidth > 0 && info.minHeight > 0) {
                    (info.minWidth.toFloat() / info.minHeight.toFloat()).coerceIn(0.5f, 3.0f)
                } else {
                    1f
                }
                if (aspect >= 1f) {
                    val w = (maxH * aspect).coerceAtMost(maxW).roundToInt()
                    val h = (w / aspect).roundToInt().coerceIn(64, maxH.toInt())
                    w to h
                } else {
                    val h = maxH.roundToInt()
                    val w = (h * aspect).roundToInt().coerceIn(64, maxW.toInt())
                    w to h
                }
            }
            val bmp = runCatching {
                drawable.toBitmap(outW, outH).asImageBitmap()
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
                Lifecycle.Event.ON_START -> controller.recoverBlankWidgetsIfNeeded()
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
            controller.clearCache()
        }
    }
    return controller
}

@Composable
fun rememberWidgetAdder(
    controller: LauncherWidgetController,
    onWidgetPinned: (PinnedWidgetEntry) -> Unit,
): (AvailableWidgetItem, Int, Int, Float, Float) -> Unit {
    val context = LocalContext.current
    val latestOnWidgetPinned by rememberUpdatedState(onWidgetPinned)
    var pendingItem by remember { mutableStateOf<AvailableWidgetItem?>(null) }
    var pendingWidgetId by remember { mutableStateOf(-1) }
    var pendingPage by remember { mutableIntStateOf(0) }
    var pendingPane by remember { mutableIntStateOf(0) }
    var pendingOffsetX by remember { mutableFloatStateOf(0f) }
    var pendingOffsetY by remember { mutableFloatStateOf(0f) }

    fun finalize(item: AvailableWidgetItem, widgetId: Int, page: Int, pane: Int, offsetX: Float, offsetY: Float) {
        val clampedX = offsetX.coerceIn(0f, 1f)
        val clampedY = offsetY.coerceIn(0f, 1f)
        latestOnWidgetPinned(
            PinnedWidgetEntry(
                appWidgetId = widgetId,
                providerComponent = item.providerInfo.provider.flattenToString(),
                label = item.label,
                heightDp = item.defaultHeightDp,
                paneIndex = pane.coerceIn(0, 1),
                pageIndex = page.coerceAtLeast(0),
                placeAtBottom = clampedY >= 0.5f,
                spanCols = item.defaultCols.coerceIn(1, 8),
                spanRows = item.defaultRows.coerceIn(1, 5),
                offsetXFraction = clampedX,
                offsetYFraction = clampedY,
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
        val offsetX = pendingOffsetX
        val offsetY = pendingOffsetY
        pendingItem = null
        pendingWidgetId = -1
        if (item == null || id == -1) return@rememberLauncherForActivityResult

        if (result.resultCode == Activity.RESULT_OK) {
            finalize(item, id, page, pane, offsetX, offsetY)
        } else {
            controller.deleteId(id)
            Toast.makeText(context, R.string.widget_permission_denied, Toast.LENGTH_SHORT).show()
        }
    }

    return remember(controller, bindLauncher) {
        { item: AvailableWidgetItem, targetPage: Int, targetPane: Int, offsetXFraction: Float, offsetYFraction: Float ->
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
                finalize(item, widgetId, targetPage, targetPane, offsetXFraction, offsetYFraction)
            } else {
                pendingItem = item
                pendingWidgetId = widgetId
                pendingPage = targetPage
                pendingPane = targetPane
                pendingOffsetX = offsetXFraction
                pendingOffsetY = offsetYFraction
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
                    Toast.makeText(context, R.string.widget_bind_error, Toast.LENGTH_SHORT).show()
                }
            }
        }
    }
}

private enum class ResizeEdge { LEFT, RIGHT, TOP, BOTTOM }

/**
 * Renders a directly movable & stably grid-resizable Android AppWidget in the Lawnchair 16-dev style:
 * - Long-pressing a widget directly activates the resize frame around it (no intrusive modal menu)
 * - Stationary-coordinate drag math ensures zero handle oscillation / jitter while resizing
 * - Shows an in-widget Edit (pencil) button inside the resize frame for configurable widgets,
 *   launching via [AppWidgetHost.startAppWidgetConfigureActivityForResult] so saved changes persist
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
    onDropWidget: (widgetId: Int, targetPane: Int, offsetXFraction: Float, offsetYFraction: Float) -> Unit,
    onMoveOrder: (Int) -> Unit,
    onMovePage: (Int) -> Unit,
    onSwapPane: () -> Unit,
    onResize: (Int) -> Unit,
    onRemove: () -> Unit,
    modifier: Modifier = Modifier,
    containerWidthPx: Float = 0f,
    maxAllowedHeightDp: Int = 560,
    maxResizeHeightDp: Int = maxAllowedHeightDp,
    maxCols: Int = 4,
    maxRows: Int = 5,
    cellRowHeightDp: Int = 88,
    isResizing: Boolean = false,
    widgetConfigVersion: Int = 0,
    widgetCornerRadiusDp: Float = 22f,
    widgetPaddingDp: Float = 6f,
    widgetSpacingDp: Float = 10f,
    widgetShowBackground: Boolean = false,
    widgetFrostAlpha: Float = 0.36f,
    widgetFrostSheen: Float = 0.90f,
    widgetLiquidRefraction: Float = 0.72f,
    widgetRoundCorners: Boolean = false,
    onConfigureWidget: (Int) -> Unit = {},
    onStartResize: () -> Unit = {},
    onFinishResize: () -> Unit = {},
    onResizeGrid: (spanCols: Int, spanRows: Int, heightDp: Int) -> Unit = { _, _, h -> onResize(h) },
    onManageStack: (() -> Unit)? = null,
    stackCount: Int = 1,
    slotWidthPx: Float = 0f,
    slotHeightPx: Float = 0f,
    sourcePageIndex: Int = -1,
    sourcePaneIndex: Int = 0,
) {
    val context = LocalContext.current
    val density = LocalDensity.current
    val spec = LocalThemeSpec.current
    val haptics = LocalHapticFeedback.current
    var showOverflowMenu by remember { mutableStateOf(false) }
    var cardBounds by remember { mutableStateOf<Rect?>(null) }
    // Unclipped laid-out width (NEVER use boundsInRoot().width, which clips during HorizontalPager swipes!)
    var measuredWidthPx by remember(entry.appWidgetId) { mutableFloatStateOf(0f) }

    val latestAllowMove by rememberUpdatedState(allowMove)
    val latestAllowResize by rememberUpdatedState(allowResize)
    val latestDragHaptics by rememberUpdatedState(dragHapticsEnabled)
    val latestUnfoldedSplit by rememberUpdatedState(isUnfoldedSplit)
    val latestOnDropWidget by rememberUpdatedState(onDropWidget)
    val latestOnRemove by rememberUpdatedState(onRemove)
    val latestIsResizing by rememberUpdatedState(isResizing)
    val latestOnStartResize by rememberUpdatedState(onStartResize)
    val latestOnResizeGrid by rememberUpdatedState(onResizeGrid)

    val providerInfo = remember(entry.appWidgetId, entry.providerComponent, widgetConfigVersion) {
        controller.appWidgetManager.getAppWidgetInfo(entry.appWidgetId)
            ?: ComponentName.unflattenFromString(entry.providerComponent)?.let { cn ->
                controller.cachedProviderInfo(cn)
            }
    }

    // loadLabel reads the provider app's resources; do it off the main thread.
    val displayLabel by produceState(initialValue = entry.label, providerInfo, entry.label) {
        value = withContext(Dispatchers.IO) {
            runCatching { providerInfo?.loadLabel(context.packageManager) }
                .getOrNull()
                ?.takeIf { it.isNotBlank() }
                ?: entry.label
        }
    }

    val safeMaxCols = maxCols.coerceAtLeast(1)
    val safeMaxRows = maxRows.coerceAtLeast(2)
    val safeRowHeight = cellRowHeightDp.coerceIn(52, 148)
    val estimatedCellWidthDp = remember(containerWidthPx, safeMaxCols, density.density) {
        val wDp = if (containerWidthPx > 40f) containerWidthPx / density.density else 320f
        (wDp / safeMaxCols).coerceAtLeast(56f)
    }

    // Derive minimum resize cells from actual pane cell dimensions (not hardcoded 84dp!) and
    // cap at 2 cells so tall providers (like Outlook/Calendar) can still shrink smoothly!
    val minCols = remember(providerInfo, safeMaxCols, estimatedCellWidthDp, density.density) {
        val rawMinWDp = providerInfo?.minResizeWidth?.takeIf { it > 0 }?.div(density.density) ?: 40f
        floor(rawMinWDp / estimatedCellWidthDp).toInt().coerceIn(1, minOf(2, safeMaxCols))
    }
    val minRows = remember(providerInfo, safeMaxRows, safeRowHeight, density.density) {
        val rawMinHDp = providerInfo?.minResizeHeight?.takeIf { it > 0 }?.div(density.density) ?: 40f
        floor(rawMinHDp / safeRowHeight.toFloat()).toInt().coerceIn(1, minOf(2, safeMaxRows - 1).coerceAtLeast(1))
    }

    val committedCols = entry.spanCols.coerceIn(minCols, safeMaxCols)
    val committedRows = entry.spanRows.coerceIn(minRows, safeMaxRows)
    val committedWidthFraction = (committedCols.toFloat() / safeMaxCols.toFloat()).coerceIn(0.25f, 1f)
    val maxPaneResizeHeightDp = (safeMaxRows * safeRowHeight).coerceIn(72, maxResizeHeightDp.coerceAtLeast(safeMaxRows * safeRowHeight))
    val maxCommittedHeightDp = (safeMaxRows * safeRowHeight).coerceIn(72, maxAllowedHeightDp.coerceAtLeast(72))
    val committedHeightDp = (committedRows * safeRowHeight).coerceIn(72, maxCommittedHeightDp)

    // Smooth, stationary-coordinate drag preview state (never oscillates handles!)
    var activeEdge by remember(entry.appWidgetId, isResizing) { mutableStateOf<ResizeEdge?>(null) }
    var dragPreviewWidthPx by remember(entry.appWidgetId, isResizing) { mutableFloatStateOf(0f) }
    var dragPreviewHeightPx by remember(entry.appWidgetId, isResizing) { mutableFloatStateOf(0f) }
    var previewCols by remember(entry.appWidgetId, committedCols, isResizing) { mutableIntStateOf(committedCols) }
    var previewRows by remember(entry.appWidgetId, committedRows, isResizing) { mutableIntStateOf(committedRows) }
    val callbackOwnerToken = remember(entry.appWidgetId) { Any() }

    val shape = RoundedCornerShape(widgetCornerRadiusDp.coerceIn(0f, 32f).dp)
    val clampedPadDp = widgetPaddingDp.coerceIn(0f, 20f)
    val clampedSpacingDp = widgetSpacingDp.coerceIn(0f, 28f)
    val horizontalPad = (clampedPadDp + clampedSpacingDp * 0.25f).dp
    val verticalPad = (clampedSpacingDp * 0.5f).dp
    val isBeingDragged = dragState.draggingWidgetId == entry.appWidgetId
    // Only show Edit (pencil) button for widgets that explicitly declare WIDGET_FEATURE_RECONFIGURABLE
    // (excludes creation-only providers such as Gmail's InboxWidgetProvider)
    val isConfigurable = providerInfo?.configure != null &&
        (providerInfo.widgetFeatures and AppWidgetProviderInfo.WIDGET_FEATURE_RECONFIGURABLE) != 0
    val widgetPkg = providerInfo?.provider?.packageName
        ?: ComponentName.unflattenFromString(entry.providerComponent)?.packageName

    Box(
        modifier = modifier
            .then(if (containerWidthPx > 40f) Modifier.wrapContentSize() else Modifier.fillMaxWidth())
            .padding(horizontal = horizontalPad, vertical = verticalPad)
            .onSizeChanged { size ->
                if (containerWidthPx <= 40f && size.width > 0) measuredWidthPx = size.width.toFloat()
            }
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
                            dragState.lastWidgetLongPressMs = SystemClock.uptimeMillis()
                            if (dragHapticsEnabled) haptics.performHapticFeedback(HapticFeedbackType.LongPress)
                            latestOnStartResize()
                        }
                    }
                } else {
                    Modifier
                },
            ),
    ) {
        val outerPadPx = with(density) { (horizontalPad * 2).toPx() }
        val rawAvailableWidthPx = containerWidthPx.takeIf { it > 40f }
            ?: measuredWidthPx.takeIf { it > 40f }
            ?: with(density) { 320.dp.toPx() }
        val availableWidthPx = (rawAvailableWidthPx - outerPadPx).coerceAtLeast(72f)
        val cellWidthPx = (availableWidthPx / safeMaxCols).coerceAtLeast(48f)
        val cellHeightPx = with(density) { safeRowHeight.dp.toPx().coerceAtLeast(64f) }

        val committedWidthPx = (availableWidthPx * committedWidthFraction)
            .coerceIn(cellWidthPx.coerceAtMost(availableWidthPx), availableWidthPx.coerceAtLeast(cellWidthPx))
        val innerHeightDp = (committedHeightDp - clampedSpacingDp).coerceAtLeast(56f)
        val committedHeightPx = with(density) { innerHeightDp.dp.toPx() }

        val maxWidthPx = availableWidthPx.coerceAtLeast(cellWidthPx)
        val minWidthPx = (minCols * cellWidthPx).coerceIn(cellWidthPx.coerceAtMost(maxWidthPx), maxWidthPx)
        val maxHeightPx = with(density) { maxPaneResizeHeightDp.dp.toPx() }.coerceAtLeast(cellHeightPx)
        val minHeightPx = (minRows * cellHeightPx).coerceIn(cellHeightPx.coerceAtMost(maxHeightPx), maxHeightPx)

        val frameWidthPx = if (activeEdge != null && dragPreviewWidthPx > 0f) dragPreviewWidthPx else committedWidthPx
        val frameHeightPx = if (activeEdge != null && dragPreviewHeightPx > 0f) dragPreviewHeightPx else committedHeightPx
        val frameWidthDp = with(density) { frameWidthPx.toDp() }
        val frameHeightDp = with(density) { frameHeightPx.toDp() }
        val frameOffsetXPx = if (activeEdge == ResizeEdge.LEFT) (committedWidthPx - frameWidthPx).roundToInt() else 0
        val committedWidthDp = with(density) { committedWidthPx.toDp() }

        Column(
            modifier = Modifier.wrapContentWidth(),
            horizontalAlignment = Alignment.Start,
        ) {
            Box(modifier = Modifier.wrapContentSize()) {
                // Size directly from unclipped pane width so widgets NEVER squish while swiping pages
                // and only occupy their own bounds for free screen positioning!
                val isDarkWidgetSurface = MaterialTheme.colorScheme.surface.luminance() < 0.5f
                val glassAvailable = LocalGlassAvailable.current
                val auroraGlow = LocalAuroraGlow.current
                val accent = rememberAccentColors()
                val widgetShape = RoundedCornerShape(spec.uniformCorner ?: widgetCornerRadiusDp.dp)
                val showLiquidBackdrop = spec.glass && glassAvailable
                val showFrostedBackdrop = spec.frosted && glassAvailable
                val showAuroraBackdrop = spec.aurora
                val showOpaqueFallbackBackdrop = spec.isTranslucent && !glassAvailable
                val showAnyBackdrop = showLiquidBackdrop || showFrostedBackdrop || showAuroraBackdrop || showOpaqueFallbackBackdrop || widgetShowBackground

                var hostViewRef by remember(entry.appWidgetId) { mutableStateOf<LauncherAppWidgetHostView?>(null) }
                var visualVersion by remember(entry.appWidgetId) { mutableIntStateOf(0) }
                var contentBounds by remember(entry.appWidgetId) { mutableStateOf<WidgetContentBounds?>(null) }
                val viewEpoch = controller.widgetEpoch(entry.appWidgetId)

                LaunchedEffect(
                    hostViewRef,
                    visualVersion,
                    committedWidthDp,
                    innerHeightDp,
                    widgetConfigVersion,
                    viewEpoch,
                    showAnyBackdrop,
                    isResizing,
                ) {
                    if (!showAnyBackdrop || isResizing) return@LaunchedEffect
                    val host = hostViewRef ?: return@LaunchedEffect
                    val retryDelaysMs = longArrayOf(50L, 260L, 700L)
                    for (waitMs in retryDelaysMs) {
                        delay(waitMs)
                        if (!host.isAttachedToWindow || host.width <= 4 || host.height <= 4) continue
                        val extracted = WidgetBoundsExtractor.extractBounds(host)
                        if (extracted != null && extracted.hasContent) {
                            contentBounds = extracted
                            break
                        }
                    }
                }

                // Compute a tight, symmetrical glass-card frame hugging the widget's real height & width
                // with a clean ~7dp glass cushion all around — crisp analytical vector corners identical
                // across both compact non-square widgets (Clock/Weather) and full cards (NPR/Watchlist/Calendar).
                val hasMeasuredBounds = contentBounds?.hasContent == true
                val maxBleedX = minOf(4f, horizontalPad.value * 0.55f)
                val maxBleedY = minOf(4f, verticalPad.value * 0.80f)
                val cardFrame = remember(contentBounds, committedWidthDp, innerHeightDp, maxBleedX, maxBleedY) {
                    WidgetBoundsMath.computeTightCardFrameDp(
                        bounds = contentBounds,
                        cellWidthDp = committedWidthDp.value,
                        cellHeightDp = innerHeightDp,
                        cushionDp = WidgetBoundsMath.DEFAULT_CUSHION_DP,
                        maxBleedXDp = maxBleedX,
                        maxBleedYDp = maxBleedY,
                    )
                }

                val backdropColor = when {
                    showLiquidBackdrop -> {
                        val liquidBase = if (isDarkWidgetSurface) {
                            lerp(Color(0xFF141C2B), MaterialTheme.colorScheme.primary, 0.16f)
                        } else {
                            lerp(Color(0xFFFFFFFF), MaterialTheme.colorScheme.primary, 0.10f)
                        }
                        liquidBase.copy(alpha = (widgetFrostAlpha * 0.62f).coerceIn(0.14f, 0.44f))
                    }
                    showFrostedBackdrop -> {
                        val frostBase = if (isDarkWidgetSurface) {
                            lerp(Color(0xFF282E3A), MaterialTheme.colorScheme.primary, 0.08f)
                        } else {
                            lerp(Color(0xFFF2F5FB), MaterialTheme.colorScheme.primary, 0.06f)
                        }
                        frostBase.copy(alpha = (widgetFrostAlpha + 0.06f).coerceIn(0.30f, 0.62f))
                    }
                    showAuroraBackdrop -> MaterialTheme.colorScheme.surfaceContainerLow.copy(
                        alpha = if (isDarkWidgetSurface) 0.86f else 0.90f,
                    )
                    showOpaqueFallbackBackdrop -> MaterialTheme.colorScheme.surfaceContainerHigh
                    widgetShowBackground && spec.accentChrome -> accent.panel.copy(alpha = 0.88f)
                    widgetShowBackground && spec.lite -> MaterialTheme.colorScheme.surfaceContainerHigh
                    widgetShowBackground -> MaterialTheme.colorScheme.surfaceContainer.copy(alpha = 0.82f)
                    else -> Color.Transparent
                }
                val widgetBorder = when {
                    !isResizing && (isEditMode || isBeingDragged) -> BorderStroke(1.5.dp, MaterialTheme.colorScheme.primary)
                    !isResizing && showAuroraBackdrop -> AuroraPalette.rimBorder(
                        glow = auroraGlow,
                        dark = isDarkWidgetSurface,
                        width = 1.25.dp,
                    )
                    !isResizing && widgetShowBackground && spec.lite -> BorderStroke(
                        1.dp,
                        MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.45f),
                    )
                    else -> null
                }
                val renderBackdropNow = showAnyBackdrop && hasMeasuredBounds && !isResizing
                val minCardSideDp = minOf(cardFrame.widthDp, cardFrame.heightDp)
                val tightCardShape = RoundedCornerShape(
                    (spec.uniformCorner?.value ?: widgetCornerRadiusDp)
                        .coerceIn(0f, (minCardSideDp * 0.28f).coerceAtLeast(12f)).dp,
                )

                Box(
                    modifier = Modifier
                        .width(committedWidthDp)
                        .height(innerHeightDp.dp)
                        .alpha(if (isBeingDragged) 0.28f else 1f),
                ) {
                    // Layer 1: Translucent glass / frosted / aurora / expressive / lite backdrop card BEHIND
                    // the widget, tightly fitted to the widget's real height & width + ~7dp glass cushion.
                    if (renderBackdropNow) {
                        // With the live Home backdrop, the frame bends (Liquid Glass) or frosts (Frosted)
                        // the real launcher-drawn wallpaper behind it as it moves.
                        val liveBackdrop = LocalHomeBackdropHazeState.current
                        val liveLiquid = showLiquidBackdrop && liveBackdrop != null
                        val liveFrost = showFrostedBackdrop && liveBackdrop != null
                        Surface(
                            shape = tightCardShape,
                            color = when {
                                showFrostedBackdrop -> Color.Transparent
                                liveLiquid -> backdropColor.copy(alpha = (backdropColor.alpha * 0.45f).coerceIn(0.06f, 0.22f))
                                else -> backdropColor
                            },
                            shadowElevation = if ((widgetShowBackground || showAuroraBackdrop) && spec.shadows) 4.dp else 0.dp,
                            border = widgetBorder,
                            modifier = Modifier
                                .offset(x = cardFrame.leftDp.dp, y = cardFrame.topDp.dp)
                                .size(width = cardFrame.widthDp.dp, height = cardFrame.heightDp.dp)
                                .clip(tightCardShape)
                                .liquidGlassHazeBackdrop(
                                    hazeState = liveBackdrop,
                                    shape = tightCardShape,
                                    enabled = liveLiquid,
                                    tintAlpha = 0.10f,
                                    liveBackdrop = true,
                                )
                                .material3FrostedBackdrop(
                                    hazeState = liveBackdrop,
                                    enabled = liveFrost,
                                    tintColor = if (isDarkWidgetSurface) Color(0xFF282E3A) else Color(0xFFF2F5FB),
                                    tintAlpha = (widgetFrostAlpha + 0.06f).coerceIn(0.24f, 0.46f),
                                    noiseFactor = 0.05f,
                                )
                                .frostedWallpaperBackdrop(
                                    shape = tightCardShape,
                                    enabled = showFrostedBackdrop && !liveFrost,
                                    dark = isDarkWidgetSurface,
                                    frostOpacity = (widgetFrostAlpha + 0.06f).coerceIn(0.30f, 0.62f),
                                ),
                        ) {}
                    } else if (!isResizing && (isEditMode || isBeingDragged)) {
                        Surface(
                            shape = widgetShape,
                            color = Color.Transparent,
                            border = BorderStroke(1.5.dp, MaterialTheme.colorScheme.primary),
                            modifier = Modifier.fillMaxSize(),
                        ) {}
                    }

                    // Layer 2: Unclipped live Android AppWidgetHostView
                    // Registers a hit test so Home swipe gestures (drawer / notifications) skip touches that
                    // start on scrollable widget content, letting the widget scroll instead.
                    val hostLayerRect = remember(entry.appWidgetId) { arrayOfNulls<Rect>(1) }
                    DisposableEffect(entry.appWidgetId, dragState) {
                        val token = Any()
                        dragState.widgetScrollHitTests[token] = hit@{ pos ->
                            val rect = hostLayerRect[0] ?: return@hit false
                            val view = hostViewRef ?: return@hit false
                            if (!view.isAttachedToWindow || !rect.contains(pos)) return@hit false
                            view.hasScrollableContentAt(pos.x - rect.left, pos.y - rect.top)
                        }
                        onDispose { dragState.widgetScrollHitTests.remove(token) }
                    }
                    Box(
                        modifier = Modifier
                            .fillMaxSize()
                            // Rounded widget corners: clip the live widget itself (not just the card behind it)
                            .then(
                                if (widgetRoundCorners) {
                                    Modifier.clip(RoundedCornerShape(widgetCornerRadiusDp.coerceIn(4f, 32f).dp))
                                } else {
                                    Modifier
                                },
                            )
                            .onGloballyPositioned { coords ->
                                // Unclipped rect (pager swipes clip boundsInRoot) in root pixels
                                val topLeft = coords.positionInRoot()
                                hostLayerRect[0] = Rect(
                                    topLeft.x,
                                    topLeft.y,
                                    topLeft.x + coords.size.width,
                                    topLeft.y + coords.size.height,
                                )
                            },
                    ) {
                        if (providerInfo != null) {
                            val widthDpInt = committedWidthDp.value.roundToInt().coerceAtLeast(72)
                            key(entry.appWidgetId, viewEpoch) {
                                AndroidView(
                                    factory = { _ ->
                                        controller.getOrCreateHostView(entry.appWidgetId, providerInfo).also { v ->
                                            if (v is LauncherAppWidgetHostView) {
                                                hostViewRef = v
                                            }
                                        }
                                    },
                                    update = { hostView: AppWidgetHostView ->
                                        controller.updateHostViewSizeIfNeeded(
                                            hostView = hostView,
                                            appWidgetId = entry.appWidgetId,
                                            widthDp = widthDpInt,
                                            heightDp = innerHeightDp.roundToInt(),
                                            configVersion = widgetConfigVersion,
                                        )
                                        (hostView as? LauncherAppWidgetHostView)?.apply {
                                            if (hostViewRef !== this) hostViewRef = this
                                            callbackOwner = callbackOwnerToken
                                            allowInterceptLongPress = !latestIsResizing
                                            blockChildTouches = latestIsResizing
                                            onVisualContentChanged = {
                                                visualVersion += 1
                                            }
                                            onLongPressHaptic = {
                                                dragState.lastWidgetLongPressMs = SystemClock.uptimeMillis()
                                                if (latestDragHaptics) {
                                                    haptics.performHapticFeedback(HapticFeedbackType.LongPress)
                                                }
                                                if (!latestAllowMove && latestAllowResize) {
                                                    latestOnStartResize()
                                                }
                                            }
                                            onDragStart = { startWindowPos ->
                                                dragState.lastWidgetLongPressMs = SystemClock.uptimeMillis()
                                                if (latestAllowMove && !latestIsResizing) {
                                                    val padHPx = with(density) { horizontalPad.toPx() }
                                                    val padVPx = with(density) { verticalPad.toPx() }
                                                    val grabOffset = Offset(
                                                        x = lastDownLocalOffset.x + padHPx,
                                                        y = lastDownLocalOffset.y + padVPx,
                                                    )
                                                    val wPx = if (slotWidthPx > 1f) slotWidthPx else width.toFloat() + padHPx * 2f
                                                    val hPx = if (slotHeightPx > 1f) slotHeightPx else height.toFloat() + padVPx * 2f
                                                    val snapshot = captureSnapshot()
                                                    dragState.startWidgetDrag(
                                                        widgetId = entry.appWidgetId,
                                                        label = displayLabel,
                                                        unfolded = latestUnfoldedSplit,
                                                        startPosInRoot = startWindowPos,
                                                        spanCols = committedCols,
                                                        spanRows = committedRows,
                                                        isConfigurable = isConfigurable,
                                                        grabOffsetPx = grabOffset,
                                                        widgetWidthPx = wPx,
                                                        widgetHeightPx = hPx,
                                                        sourcePage = sourcePageIndex,
                                                        sourcePane = sourcePaneIndex,
                                                        snapshot = snapshot,
                                                        viewWidthPx = width.toFloat(),
                                                        viewHeightPx = height.toFloat(),
                                                        viewGrabPx = lastDownLocalOffset,
                                                    )
                                                }
                                            }
                                            onDragMove = null
                                            onDragFinish = { wasDragged ->
                                                dragState.lastWidgetLongPressMs = SystemClock.uptimeMillis()
                                                if (!wasDragged) {
                                                    if (dragState.draggingWidgetId == entry.appWidgetId) {
                                                        dragState.clear()
                                                    }
                                                    latestOnStartResize()
                                                } else if (dragState.draggingWidgetId == entry.appWidgetId) {
                                                    val toRemove = dragState.hoveredOverRemove
                                                    val toSettings = dragState.hoveredOverWidgetSettings
                                                    val dropPane = dragState.hoveredPaneIndex
                                                    val dropX = dragState.hoveredWidgetXFraction
                                                    val dropY = dragState.hoveredWidgetYFraction
                                                    if (!toRemove && !toSettings) {
                                                        val dropPage = dragState.resolveDropPage(
                                                            isSplitPages = latestUnfoldedSplit,
                                                            paneIdx = dropPane,
                                                        )
                                                        dragState.recordWidgetDropOffset(entry.appWidgetId, dropPage, dropPane)
                                                    }
                                                    dragState.clear()
                                                    if (toRemove) {
                                                        controller.deleteId(entry.appWidgetId)
                                                        latestOnRemove()
                                                        Toast.makeText(context, R.string.widget_removed, Toast.LENGTH_SHORT).show()
                                                    } else if (toSettings) {
                                                        onConfigureWidget(entry.appWidgetId)
                                                    } else {
                                                        latestOnDropWidget(entry.appWidgetId, dropPane, dropX, dropY)
                                                    }
                                                    if (latestDragHaptics) {
                                                        haptics.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                                                    }
                                                }
                                            }
                                        }
                                    },
                                    onRelease = { hostView ->
                                        (hostView as? LauncherAppWidgetHostView)?.clearCallbacksIfOwner(callbackOwnerToken)
                                    },
                                    modifier = Modifier.fillMaxSize(),
                                )
                            }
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

                    // Layer 3: Crisp native-DPI analytical vector Liquid Glass / Frosted Glass rim
                    // gleaming cleanly around the tight padded card frame (exact Picture-3 look!)
                    if (renderBackdropNow && (showLiquidBackdrop || showFrostedBackdrop)) {
                        Box(
                            modifier = Modifier
                                .offset(x = cardFrame.leftDp.dp, y = cardFrame.topDp.dp)
                                .size(width = cardFrame.widthDp.dp, height = cardFrame.heightDp.dp)
                                .clip(tightCardShape)
                                .liquidGlassLensRim(
                                    shape = tightCardShape,
                                    enabled = showLiquidBackdrop,
                                    dark = isDarkWidgetSurface,
                                    specStrength = (widgetFrostSheen * 1.05f).coerceIn(0f, 1.5f),
                                    dispersion = widgetLiquidRefraction,
                                    rimAlpha = 0.26f,
                                )
                                .frostedAcrylicBevel(
                                    shape = tightCardShape,
                                    enabled = showFrostedBackdrop,
                                    dark = isDarkWidgetSurface,
                                    sheenStrength = widgetFrostSheen,
                                ),
                        )
                    }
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
                        if (isConfigurable) {
                            IconButton(
                                onClick = { onConfigureWidget(entry.appWidgetId) },
                                modifier = Modifier.size(32.dp),
                            ) {
                                Icon(Icons.Default.Edit, contentDescription = "Edit widget", modifier = Modifier.size(16.dp))
                            }
                        }
                        if (onManageStack != null) {
                            IconButton(
                                onClick = onManageStack,
                                modifier = Modifier.size(32.dp),
                            ) {
                                Icon(
                                    Icons.Default.Layers,
                                    contentDescription = if (stackCount > 1) "Manage widget stack ($stackCount)" else "Stack widgets",
                                    tint = if (stackCount > 1) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.onSurface,
                                    modifier = Modifier.size(16.dp),
                                )
                            }
                        }
                        if (allowMove && isUnfoldedSplit) {
                            IconButton(onClick = onSwapPane, modifier = Modifier.size(32.dp)) {
                                Icon(Icons.Default.SwapHoriz, contentDescription = "Move to other half", modifier = Modifier.size(16.dp))
                            }
                        }
                        IconButton(
                            onClick = {
                                controller.deleteId(entry.appWidgetId)
                                onRemove()
                                Toast.makeText(context, R.string.widget_removed, Toast.LENGTH_SHORT).show()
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
    }
}

@Composable
fun WidgetResizeOverlay(
    entry: PinnedWidgetEntry,
    controller: LauncherWidgetController,
    widgetOffsetXPx: Int,
    widgetOffsetYPx: Int,
    widgetWidthPx: Float,
    widgetHeightPx: Float,
    paneWidthPx: Float,
    paneHeightPx: Float,
    maxCols: Int,
    maxRows: Int,
    cellRowHeightDp: Int,
    widgetCornerRadiusDp: Float,
    widgetPaddingDp: Float,
    widgetSpacingDp: Float = 10f,
    allowMove: Boolean,
    allowResize: Boolean,
    dragHapticsEnabled: Boolean,
    isUnfoldedSplit: Boolean,
    siblingRects: List<Rect> = emptyList(),
    onConfigureWidget: (Int) -> Unit,
    onMovePage: (Int) -> Unit,
    onSwapPane: () -> Unit,
    onRemove: () -> Unit,
    onFinishResize: () -> Unit,
    onCommitResize: (spanCols: Int, spanRows: Int, heightDp: Int, newOffsetXFraction: Float?, newOffsetYFraction: Float?) -> Unit,
    modifier: Modifier = Modifier,
    onManageStack: (() -> Unit)? = null,
    stackCount: Int = 1,
) {
    val context = LocalContext.current
    val density = LocalDensity.current
    val haptics = LocalHapticFeedback.current
    val providerInfo = remember(entry.appWidgetId) {
        controller.appWidgetManager.getAppWidgetInfo(entry.appWidgetId)
    }
    val safeMaxCols = maxCols.coerceAtLeast(1)
    val safeMaxRows = maxRows.coerceAtLeast(2)
    val safeRowHeight = cellRowHeightDp.coerceIn(52, 148)
    val clampedPadDp = widgetPaddingDp.coerceIn(0f, 20f)
    val clampedSpacingDp = widgetSpacingDp.coerceIn(0f, 28f)
    val padPx = with(density) { (clampedPadDp + clampedSpacingDp * 0.25f).dp.toPx() }
    val halfPadPx = with(density) { (clampedSpacingDp * 0.5f).dp.toPx() }

    val cellWidthPx = (paneWidthPx / safeMaxCols).coerceAtLeast(48f)
    val cellHeightPx = with(density) { safeRowHeight.dp.toPx() }.coerceAtLeast(52f)
    val cellWidthDp = with(density) { cellWidthPx.toDp().value }.coerceAtLeast(56f)

    val minCols = remember(providerInfo, safeMaxCols, cellWidthDp, density.density) {
        val rawMinWDp = providerInfo?.minResizeWidth?.takeIf { it > 0 }?.div(density.density) ?: 40f
        floor(rawMinWDp / cellWidthDp).toInt().coerceIn(1, minOf(2, safeMaxCols))
    }
    val minRows = remember(providerInfo, safeMaxRows, safeRowHeight, density.density) {
        val rawMinHDp = providerInfo?.minResizeHeight?.takeIf { it > 0 }?.div(density.density) ?: 40f
        floor(rawMinHDp / safeRowHeight.toFloat()).toInt().coerceIn(1, minOf(2, safeMaxRows - 1).coerceAtLeast(1))
    }

    val minWidthPx = (minCols * cellWidthPx).coerceAtMost(paneWidthPx)
    val minHeightPx = (minRows * cellHeightPx).coerceAtMost(paneHeightPx)
    val committedCols = entry.spanCols.coerceIn(minCols, safeMaxCols)
    val committedRows = entry.spanRows.coerceIn(minRows, safeMaxRows)

    val baseLeft = (widgetOffsetXPx + padPx).coerceIn(0f, paneWidthPx)
    val baseTop = (widgetOffsetYPx + halfPadPx).coerceIn(0f, paneHeightPx)
    val baseRight = (widgetOffsetXPx + widgetWidthPx - padPx).coerceIn(baseLeft + 24f, paneWidthPx)
    val baseBottom = (widgetOffsetYPx + widgetHeightPx - halfPadPx).coerceIn(baseTop + 24f, paneHeightPx)

    // Non-overlapping collision bounds against neighboring widgets on the same page so resizing
    // one widget NEVER sticks to or crushes the widget above, below, or beside it, while still
    // cleanly expanding into any genuine empty row/column between siblings!
    val siblingGapPx = with(density) { clampedSpacingDp.coerceAtLeast(4f).dp.toPx() }
    val rawTopEdge = widgetOffsetYPx.toFloat()
    val rawBottomEdge = widgetOffsetYPx + widgetHeightPx
    val rawLeftEdge = widgetOffsetXPx.toFloat()
    val rawRightEdge = widgetOffsetXPx + widgetWidthPx

    val minTopRawEdge = remember(siblingRects, rawLeftEdge, rawRightEdge, rawTopEdge, siblingGapPx) {
        var bound = 0f
        for (sib in siblingRects) {
            val overlapsX = sib.left < rawRightEdge - 4f && sib.right > rawLeftEdge + 4f
            if (overlapsX && sib.bottom <= rawTopEdge + siblingGapPx + 12f) {
                bound = maxOf(bound, sib.bottom)
            }
        }
        bound.coerceIn(0f, rawTopEdge)
    }
    val maxBottomRawEdge = remember(siblingRects, rawLeftEdge, rawRightEdge, rawBottomEdge, siblingGapPx, paneHeightPx) {
        var bound = paneHeightPx
        for (sib in siblingRects) {
            val overlapsX = sib.left < rawRightEdge - 4f && sib.right > rawLeftEdge + 4f
            if (overlapsX && sib.top >= rawBottomEdge - siblingGapPx - 12f) {
                bound = minOf(bound, sib.top)
            }
        }
        bound.coerceIn(rawBottomEdge.coerceAtMost(paneHeightPx), paneHeightPx)
    }
    val minLeftRawEdge = remember(siblingRects, rawTopEdge, rawBottomEdge, rawLeftEdge, siblingGapPx) {
        var bound = 0f
        for (sib in siblingRects) {
            val overlapsY = sib.top < rawBottomEdge - 4f && sib.bottom > rawTopEdge + 4f
            if (overlapsY && sib.right <= rawLeftEdge + siblingGapPx + 12f) {
                bound = maxOf(bound, sib.right)
            }
        }
        bound.coerceIn(0f, rawLeftEdge)
    }
    val maxRightRawEdge = remember(siblingRects, rawTopEdge, rawBottomEdge, rawRightEdge, siblingGapPx, paneWidthPx) {
        var bound = paneWidthPx
        for (sib in siblingRects) {
            val overlapsY = sib.top < rawBottomEdge - 4f && sib.bottom > rawTopEdge + 4f
            if (overlapsY && sib.left >= rawRightEdge - siblingGapPx - 12f) {
                bound = minOf(bound, sib.left)
            }
        }
        bound.coerceIn(rawRightEdge.coerceAtMost(paneWidthPx), paneWidthPx)
    }

    val minTopBoundPx = (if (minTopRawEdge > 0f) minTopRawEdge + siblingGapPx else 0f)
        .coerceIn(0f, (baseBottom - minHeightPx).coerceAtLeast(0f))
    val maxBottomBoundPx = (if (maxBottomRawEdge < paneHeightPx) maxBottomRawEdge - siblingGapPx else paneHeightPx)
        .coerceIn((baseTop + minHeightPx).coerceAtMost(paneHeightPx), paneHeightPx)
    val minLeftBoundPx = (if (minLeftRawEdge > 0f) minLeftRawEdge + siblingGapPx else 0f)
        .coerceIn(0f, (baseRight - minWidthPx).coerceAtLeast(0f))
    val maxRightBoundPx = (if (maxRightRawEdge < paneWidthPx) maxRightRawEdge - siblingGapPx else paneWidthPx)
        .coerceIn((baseLeft + minWidthPx).coerceAtMost(paneWidthPx), paneWidthPx)

    var activeEdge by remember(entry.appWidgetId) { mutableStateOf<ResizeEdge?>(null) }
    var liveLeft by remember(entry.appWidgetId, baseLeft) { mutableFloatStateOf(baseLeft) }
    var liveTop by remember(entry.appWidgetId, baseTop) { mutableFloatStateOf(baseTop) }
    var liveRight by remember(entry.appWidgetId, baseRight) { mutableFloatStateOf(baseRight) }
    var liveBottom by remember(entry.appWidgetId, baseBottom) { mutableFloatStateOf(baseBottom) }
    var previewCols by remember(entry.appWidgetId, committedCols) { mutableIntStateOf(committedCols) }
    var previewRows by remember(entry.appWidgetId, committedRows) { mutableIntStateOf(committedRows) }
    var showOverflowMenu by remember(entry.appWidgetId) { mutableStateOf(false) }

    val latestOnCommit by rememberUpdatedState(onCommitResize)
    val latestOnFinish by rememberUpdatedState(onFinishResize)
    val latestHaptics by rememberUpdatedState(dragHapticsEnabled)

    val isConfigurable = providerInfo?.configure != null &&
        (providerInfo.widgetFeatures and AppWidgetProviderInfo.WIDGET_FEATURE_RECONFIGURABLE) != 0
    val widgetPkg = providerInfo?.provider?.packageName
        ?: ComponentName.unflattenFromString(entry.providerComponent)?.packageName
    val shape = RoundedCornerShape(widgetCornerRadiusDp.coerceIn(0f, 32f).dp)

    val frameLeft = if (activeEdge != null) liveLeft else baseLeft
    val frameTop = if (activeEdge != null) liveTop else baseTop
    val frameRight = if (activeEdge != null) liveRight else baseRight
    val frameBottom = if (activeEdge != null) liveBottom else baseBottom
    val frameWidthPx = (frameRight - frameLeft).coerceAtLeast(24f)
    val frameHeightPx = (frameBottom - frameTop).coerceAtLeast(24f)
    val displayCols = if (activeEdge != null) previewCols else committedCols
    val displayRows = if (activeEdge != null) previewRows else committedRows

    val handleHitRadiusPx = with(density) { 46.dp.toPx() }

    // Full-pane overlay guarantees handle touches OUTSIDE the widget edges are 100% caught
    // and consumes all drags so Home swipe-up / App Drawer NEVER triggers while resizing!
    Box(
        modifier = modifier
            .fillMaxSize()
            .pointerInput(
                entry.appWidgetId,
                allowResize,
                baseLeft,
                baseTop,
                baseRight,
                baseBottom,
                minTopBoundPx,
                maxBottomBoundPx,
                minLeftBoundPx,
                maxRightBoundPx,
                paneWidthPx,
                paneHeightPx,
                cellWidthPx,
                cellHeightPx,
                minCols,
                minRows,
                safeMaxCols,
                safeMaxRows,
            ) {
                val touchSlop = viewConfiguration.touchSlop
                awaitEachGesture {
                    val down = awaitFirstDown(requireUnconsumed = true)
                    val p = down.position

                    var hitEdge: ResizeEdge? = null
                    if (allowResize) {
                        val midX = (baseLeft + baseRight) * 0.5f
                        val midY = (baseTop + baseBottom) * 0.5f
                        val dTopPill = (p - Offset(midX, baseTop)).getDistance()
                        val dBottomPill = (p - Offset(midX, baseBottom)).getDistance()
                        val dLeftPill = (p - Offset(baseLeft, midY)).getDistance()
                        val dRightPill = (p - Offset(baseRight, midY)).getDistance()

                        // First check direct distance to the 4 visible handle pills (most accurate!)
                        val pillHit = listOf(
                            ResizeEdge.TOP to dTopPill,
                            ResizeEdge.BOTTOM to dBottomPill,
                            ResizeEdge.LEFT to dLeftPill,
                            ResizeEdge.RIGHT to dRightPill,
                        ).minByOrNull { it.second }

                        hitEdge = if (pillHit != null && pillHit.second <= handleHitRadiusPx) {
                            pillHit.first
                        } else {
                            // Fallback: anywhere along the 4 edges within hit radius
                            val nearTop = kotlin.math.abs(p.y - baseTop) <= handleHitRadiusPx * 0.75f &&
                                p.x in (baseLeft - handleHitRadiusPx * 0.4f)..(baseRight + handleHitRadiusPx * 0.4f)
                            val nearBottom = kotlin.math.abs(p.y - baseBottom) <= handleHitRadiusPx * 0.75f &&
                                p.x in (baseLeft - handleHitRadiusPx * 0.4f)..(baseRight + handleHitRadiusPx * 0.4f)
                            val nearLeft = kotlin.math.abs(p.x - baseLeft) <= handleHitRadiusPx * 0.75f &&
                                p.y in (baseTop - handleHitRadiusPx * 0.4f)..(baseBottom + handleHitRadiusPx * 0.4f)
                            val nearRight = kotlin.math.abs(p.x - baseRight) <= handleHitRadiusPx * 0.75f &&
                                p.y in (baseTop - handleHitRadiusPx * 0.4f)..(baseBottom + handleHitRadiusPx * 0.4f)
                            when {
                                nearBottom -> ResizeEdge.BOTTOM
                                nearTop -> ResizeEdge.TOP
                                nearRight -> ResizeEdge.RIGHT
                                nearLeft -> ResizeEdge.LEFT
                                else -> null
                            }
                        }
                    }

                    // Consume down immediately so HorizontalPager / LazyVerticalGrid / Swipe-Up never steal it
                    down.consume()

                    if (hitEdge == null) {
                        val inWidget = p.x in baseLeft..baseRight && p.y in baseTop..baseBottom
                        var moved = false
                        while (true) {
                            val ev = awaitPointerEvent()
                            val change = ev.changes.firstOrNull { it.id == down.id } ?: break
                            change.consume()
                            if ((change.position - p).getDistance() > touchSlop) moved = true
                            if (!change.pressed) {
                                if (!moved && !inWidget) {
                                    latestOnFinish()
                                }
                                break
                            }
                        }
                        return@awaitEachGesture
                    }

                    activeEdge = hitEdge
                    liveLeft = baseLeft
                    liveTop = baseTop
                    liveRight = baseRight
                    liveBottom = baseBottom
                    previewCols = committedCols
                    previewRows = committedRows
                    if (latestHaptics) {
                        haptics.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                    }

                    while (true) {
                        val ev = awaitPointerEvent()
                        val change = ev.changes.firstOrNull { it.id == down.id } ?: break
                        change.consume()

                        val dx = change.position.x - p.x
                        val dy = change.position.y - p.y

                        when (hitEdge) {
                            ResizeEdge.TOP -> {
                                val maxAllowedTopRows = ((rawBottomEdge - minTopRawEdge) / cellHeightPx)
                                    .roundToInt()
                                    .coerceIn(minRows, safeMaxRows)
                                val nextTop = (baseTop + dy).coerceIn(minTopBoundPx, (baseBottom - minHeightPx).coerceAtLeast(minTopBoundPx))
                                liveTop = nextTop
                                val snapped = ((baseBottom - nextTop) / cellHeightPx).roundToInt().coerceIn(minRows, maxAllowedTopRows)
                                if (snapped != previewRows) {
                                    previewRows = snapped
                                    if (latestHaptics) haptics.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                                }
                            }
                            ResizeEdge.BOTTOM -> {
                                val maxAllowedBottomRows = ((maxBottomRawEdge - rawTopEdge) / cellHeightPx)
                                    .roundToInt()
                                    .coerceIn(minRows, safeMaxRows)
                                val nextBottom = (baseBottom + dy).coerceIn((baseTop + minHeightPx).coerceAtMost(maxBottomBoundPx), maxBottomBoundPx)
                                liveBottom = nextBottom
                                val snapped = ((nextBottom - baseTop) / cellHeightPx).roundToInt().coerceIn(minRows, maxAllowedBottomRows)
                                if (snapped != previewRows) {
                                    previewRows = snapped
                                    if (latestHaptics) haptics.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                                }
                            }
                            ResizeEdge.LEFT -> {
                                val maxAllowedLeftCols = ((rawRightEdge - minLeftRawEdge) / cellWidthPx)
                                    .roundToInt()
                                    .coerceIn(minCols, safeMaxCols)
                                val nextLeft = (baseLeft + dx).coerceIn(minLeftBoundPx, (baseRight - minWidthPx).coerceAtLeast(minLeftBoundPx))
                                liveLeft = nextLeft
                                val snapped = ((baseRight - nextLeft) / cellWidthPx).roundToInt().coerceIn(minCols, maxAllowedLeftCols)
                                if (snapped != previewCols) {
                                    previewCols = snapped
                                    if (latestHaptics) haptics.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                                }
                            }
                            ResizeEdge.RIGHT -> {
                                val maxAllowedRightCols = ((maxRightRawEdge - rawLeftEdge) / cellWidthPx)
                                    .roundToInt()
                                    .coerceIn(minCols, safeMaxCols)
                                val nextRight = (baseRight + dx).coerceIn((baseLeft + minWidthPx).coerceAtMost(maxRightBoundPx), maxRightBoundPx)
                                liveRight = nextRight
                                val snapped = ((nextRight - baseLeft) / cellWidthPx).roundToInt().coerceIn(minCols, maxAllowedRightCols)
                                if (snapped != previewCols) {
                                    previewCols = snapped
                                    if (latestHaptics) haptics.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                                }
                            }
                        }

                        if (!change.pressed) break
                    }

                    val finalCols = previewCols.coerceIn(minCols, safeMaxCols)
                    val finalRows = previewRows.coerceIn(minRows, safeMaxRows)
                    val finalHeightDp = (finalRows * safeRowHeight).coerceIn(72, 720)
                    val finalWidthPx = paneWidthPx * (finalCols.toFloat() / safeMaxCols.toFloat()).coerceIn(0.25f, 1f)
                    val finalHeightPx = (finalRows * cellHeightPx) + padPx
                    val maxOffX = (paneWidthPx - finalWidthPx).coerceAtLeast(0f)
                    val maxOffY = (paneHeightPx - finalHeightPx).coerceAtLeast(0f)

                    // Always anchor the opposite edge accurately so resizing BOTTOM never shifts TOP
                    // upward into a widget above, and resizing RIGHT never shifts LEFT sideways!
                    val anchoredLeftPx = when (hitEdge) {
                        ResizeEdge.LEFT -> (rawRightEdge - finalWidthPx).coerceIn(0f, maxOffX)
                        else -> rawLeftEdge.coerceIn(0f, maxOffX)
                    }
                    val anchoredTopPx = when (hitEdge) {
                        ResizeEdge.TOP -> (rawBottomEdge - finalHeightPx).coerceIn(0f, maxOffY)
                        else -> rawTopEdge.coerceIn(0f, maxOffY)
                    }
                    val rawNewOffX = if (maxOffX > 1f) (anchoredLeftPx / maxOffX).coerceIn(0f, 1f) else 0f
                    val rawNewOffY = if (maxOffY > 1f) (anchoredTopPx / maxOffY).coerceIn(0f, 1f) else 0f
                    val (snappedX, snappedY) = HomeReorderLogic.snapWidgetFractionsToGrid(
                        rawXFraction = rawNewOffX,
                        rawYFraction = rawNewOffY,
                        spanCols = finalCols,
                        spanRows = finalRows,
                        maxCols = safeMaxCols,
                        maxRows = safeMaxRows,
                    )

                    activeEdge = null
                    if (finalCols != committedCols || finalRows != committedRows) {
                        latestOnCommit(
                            finalCols,
                            finalRows,
                            finalHeightDp,
                            snappedX,
                            snappedY,
                        )
                    }
                }
            },
    ) {
        // Lawnchair 16-dev crisp white rounded resize frame + 4 circular edge handles + bottom-right pencil button
        Box(
            modifier = Modifier
                .offset { IntOffset(frameLeft.roundToInt(), frameTop.roundToInt()) }
                .size(
                    width = with(density) { frameWidthPx.toDp() },
                    height = with(density) { frameHeightPx.toDp() },
                ),
        ) {
            Surface(
                shape = shape,
                color = if (activeEdge != null) {
                    MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.22f)
                } else {
                    Color.Transparent
                },
                border = BorderStroke(
                    width = if (activeEdge != null) 2.5.dp else 2.dp,
                    color = if (activeEdge != null) MaterialTheme.colorScheme.primary else Color.White.copy(alpha = 0.92f),
                ),
                modifier = Modifier.fillMaxSize(),
            ) {}

            if (allowResize) {
                WidgetResizeHandle(
                    isVerticalEdge = true,
                    active = activeEdge == ResizeEdge.LEFT,
                    modifier = Modifier.align(Alignment.CenterStart).offset(x = (-7).dp),
                )
                WidgetResizeHandle(
                    isVerticalEdge = true,
                    active = activeEdge == ResizeEdge.RIGHT,
                    modifier = Modifier.align(Alignment.CenterEnd).offset(x = 7.dp),
                )
                WidgetResizeHandle(
                    isVerticalEdge = false,
                    active = activeEdge == ResizeEdge.TOP,
                    modifier = Modifier.align(Alignment.TopCenter).offset(y = (-7).dp),
                )
                WidgetResizeHandle(
                    isVerticalEdge = false,
                    active = activeEdge == ResizeEdge.BOTTOM,
                    modifier = Modifier.align(Alignment.BottomCenter).offset(y = 7.dp),
                )
            }

            if (isConfigurable && activeEdge == null) {
                Surface(
                    shape = RoundedCornerShape(12.dp),
                    color = MaterialTheme.colorScheme.primaryContainer,
                    contentColor = MaterialTheme.colorScheme.onPrimaryContainer,
                    shadowElevation = 6.dp,
                    modifier = Modifier
                        .align(Alignment.BottomEnd)
                        .padding(12.dp)
                        .size(38.dp)
                        .clip(RoundedCornerShape(12.dp))
                        .clickable { onConfigureWidget(entry.appWidgetId) },
                ) {
                    Box(contentAlignment = Alignment.Center) {
                        Icon(
                            imageVector = Icons.Default.Edit,
                            contentDescription = "Edit widget settings",
                            modifier = Modifier.size(19.dp),
                        )
                    }
                }
            }
        }

        // Smartly positioned Lawnchair 16-dev floating toolbar (above widget, or below if near top edge)
        val toolbarHeightPx = with(density) { 42.dp.toPx() }
        val toolbarGapPx = with(density) { 8.dp.toPx() }
        val toolbarTopPx = if (frameTop >= toolbarHeightPx + toolbarGapPx) {
            (frameTop - toolbarHeightPx - toolbarGapPx)
        } else {
            (frameBottom + toolbarGapPx).coerceAtMost((paneHeightPx - toolbarHeightPx).coerceAtLeast(0f))
        }
        val toolbarWidthDp = with(density) {
            frameWidthPx.coerceIn(with(density) { 210.dp.toPx() }, paneWidthPx).toDp()
        }
        val toolbarLeftPx = frameLeft.coerceIn(0f, (paneWidthPx - with(density) { toolbarWidthDp.toPx() }).coerceAtLeast(0f))

        Row(
            modifier = Modifier
                .offset { IntOffset(toolbarLeftPx.roundToInt(), toolbarTopPx.roundToInt()) }
                .width(toolbarWidthDp),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Surface(
                shape = CircleShape,
                color = MaterialTheme.colorScheme.primaryContainer,
                tonalElevation = 4.dp,
            ) {
                Text(
                    text = "${displayCols}×${displayRows}",
                    style = MaterialTheme.typography.labelMedium,
                    fontWeight = FontWeight.Bold,
                    color = MaterialTheme.colorScheme.onPrimaryContainer,
                    modifier = Modifier.padding(horizontal = 12.dp, vertical = 5.dp),
                )
            }

            Row(
                horizontalArrangement = Arrangement.spacedBy(6.dp),
                verticalAlignment = Alignment.CenterVertically,
            ) {
                if (onManageStack != null) {
                    Surface(
                        shape = CircleShape,
                        color = if (stackCount > 1) MaterialTheme.colorScheme.primaryContainer else MaterialTheme.colorScheme.surfaceContainerHigh,
                        tonalElevation = 4.dp,
                        modifier = Modifier
                            .clip(CircleShape)
                            .clickable {
                                onFinishResize()
                                onManageStack()
                            },
                    ) {
                        Row(
                            modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(4.dp),
                        ) {
                            Icon(
                                imageVector = Icons.Default.Layers,
                                contentDescription = "Stack widgets",
                                tint = if (stackCount > 1) MaterialTheme.colorScheme.onPrimaryContainer else MaterialTheme.colorScheme.onSurface,
                                modifier = Modifier.size(15.dp),
                            )
                            Text(
                                text = if (stackCount > 1) "Stack ($stackCount)" else "Stack",
                                style = MaterialTheme.typography.labelSmall,
                                fontWeight = FontWeight.Bold,
                                color = if (stackCount > 1) MaterialTheme.colorScheme.onPrimaryContainer else MaterialTheme.colorScheme.onSurface,
                            )
                        }
                    }
                }
                Box {
                    Surface(
                        shape = CircleShape,
                        color = MaterialTheme.colorScheme.surfaceContainerHigh,
                        tonalElevation = 4.dp,
                        modifier = Modifier
                            .size(32.dp)
                            .clip(CircleShape)
                            .clickable { showOverflowMenu = true },
                    ) {
                        Box(contentAlignment = Alignment.Center) {
                            Icon(
                                imageVector = Icons.Default.MoreHoriz,
                                contentDescription = "More widget options",
                                tint = MaterialTheme.colorScheme.onSurface,
                                modifier = Modifier.size(18.dp),
                            )
                        }
                    }
                    DropdownMenu(
                        expanded = showOverflowMenu,
                        onDismissRequest = { showOverflowMenu = false },
                    ) {
                        if (allowMove) {
                            if (isUnfoldedSplit) {
                                DropdownMenuItem(
                                    leadingIcon = { Icon(Icons.Default.SwapHoriz, contentDescription = null) },
                                    text = { Text(stringResource(R.string.widget_move_other_half)) },
                                    onClick = {
                                        showOverflowMenu = false
                                        onSwapPane()
                                    },
                                )
                            }
                            DropdownMenuItem(
                                leadingIcon = { Icon(Icons.Default.SwapHoriz, contentDescription = null) },
                                text = { Text(stringResource(R.string.menu_move_next_page)) },
                                onClick = {
                                    showOverflowMenu = false
                                    onMovePage(1)
                                },
                            )
                            if (entry.pageIndex > 0) {
                                DropdownMenuItem(
                                    leadingIcon = { Icon(Icons.Default.SwapHoriz, contentDescription = null) },
                                    text = { Text(stringResource(R.string.menu_move_prev_page)) },
                                    onClick = {
                                        showOverflowMenu = false
                                        onMovePage(-1)
                                    },
                                )
                            }
                        }
                        if (!widgetPkg.isNullOrBlank()) {
                            DropdownMenuItem(
                                leadingIcon = { Icon(Icons.Default.Info, contentDescription = null) },
                                text = { Text(stringResource(R.string.action_app_info)) },
                                onClick = {
                                    showOverflowMenu = false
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
                            )
                        }
                    }
                }

                Surface(
                    shape = CircleShape,
                    color = MaterialTheme.colorScheme.errorContainer,
                    modifier = Modifier
                        .size(32.dp)
                        .clip(CircleShape)
                        .clickable {
                            onFinishResize()
                            controller.deleteId(entry.appWidgetId)
                            onRemove()
                            Toast.makeText(context, R.string.widget_removed, Toast.LENGTH_SHORT).show()
                        },
                ) {
                    Box(contentAlignment = Alignment.Center) {
                        Icon(
                            imageVector = Icons.Default.Delete,
                            contentDescription = "Remove widget",
                            tint = MaterialTheme.colorScheme.onErrorContainer,
                            modifier = Modifier.size(17.dp),
                        )
                    }
                }

                Surface(
                    shape = CircleShape,
                    color = MaterialTheme.colorScheme.primary,
                    modifier = Modifier
                        .clip(CircleShape)
                        .clickable { onFinishResize() },
                ) {
                    Row(
                        modifier = Modifier.padding(horizontal = 12.dp, vertical = 6.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(4.dp),
                    ) {
                        Icon(
                            imageVector = Icons.Default.Check,
                            contentDescription = "Done resizing",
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
    }
}

@Composable
private fun WidgetResizeHandle(
    isVerticalEdge: Boolean,
    active: Boolean = false,
    modifier: Modifier = Modifier,
) {
    val diameter = if (active) 20.dp else 15.dp
    Surface(
        shape = CircleShape,
        color = if (active) MaterialTheme.colorScheme.primary else Color.White,
        border = BorderStroke(1.5.dp, if (active) Color.White else Color.Black.copy(alpha = 0.22f)),
        shadowElevation = if (active) 8.dp else 4.dp,
        modifier = modifier.size(diameter),
    ) {}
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
    initialFilterPackage: String? = null,
) {
    val context = LocalContext.current
    val haptics = LocalHapticFeedback.current
    var allGroups by remember(controller) { mutableStateOf(controller.cachedWidgetGroups) }
    var isLoading by remember(controller) { mutableStateOf(allGroups.isEmpty()) }
    var query by remember(initialFilterPackage) { mutableStateOf("") }
    val expandedMap = remember(initialFilterPackage) {
        mutableStateMapOf<String, Boolean>().apply {
            if (!initialFilterPackage.isNullOrBlank()) {
                this[initialFilterPackage] = true
            }
        }
    }

    LaunchedEffect(controller, initialFilterPackage) {
        if (allGroups.isEmpty()) {
            isLoading = true
        }
        allGroups = controller.loadWidgetGroupsAsync()
        isLoading = false
        if (!initialFilterPackage.isNullOrBlank()) {
            expandedMap[initialFilterPackage] = true
        }
    }

    val filteredGroups = remember(allGroups, query, initialFilterPackage) {
        val baseGroups = if (!initialFilterPackage.isNullOrBlank() && query.isBlank()) {
            val matched = allGroups.filter { it.packageName == initialFilterPackage }
            matched.ifEmpty { allGroups }
        } else {
            allGroups
        }
        if (query.isBlank()) {
            baseGroups
        } else {
            val q = query.trim().lowercase()
            baseGroups.mapNotNull { group ->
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
                    text = stringResource(R.string.widgets_title),
                    style = MaterialTheme.typography.headlineSmall,
                    fontWeight = FontWeight.Bold,
                )
                Text(
                    text = stringResource(if (isLoading) R.string.widgets_loading else R.string.widgets_subtitle_hint),
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
            }
            IconButton(onClick = onClose) {
                Icon(Icons.Default.Close, contentDescription = stringResource(R.string.widgets_close_cd))
            }
        }

        Spacer(modifier = Modifier.height(10.dp))

        OutlinedTextField(
            value = query,
            onValueChange = { query = it },
            modifier = Modifier.fillMaxWidth(),
            placeholder = { Text(stringResource(R.string.widgets_search_placeholder)) },
            leadingIcon = { Icon(Icons.Default.Search, contentDescription = null) },
            trailingIcon = {
                if (query.isNotEmpty()) {
                    IconButton(onClick = { query = "" }) {
                        Icon(Icons.Default.Close, contentDescription = stringResource(R.string.action_clear))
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
                ExpressiveLoadingIndicator(size = 48.dp)
            }
        } else if (filteredGroups.isEmpty()) {
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(220.dp),
                contentAlignment = Alignment.Center,
            ) {
                Text(
                    text = stringResource(R.string.widgets_none_found),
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
                                        text = if (group.widgets.size == 1) {
                                            stringResource(R.string.widgets_count_one)
                                        } else {
                                            stringResource(R.string.widgets_count_many, group.widgets.size)
                                        },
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
                                                                text = stringResource(R.string.widgets_hold_and_drag),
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
                                                            .height(112.dp)
                                                            .clip(RoundedCornerShape(12.dp))
                                                            .background(MaterialTheme.colorScheme.surfaceContainerLowest),
                                                        contentAlignment = Alignment.Center,
                                                    ) {
                                                        Image(
                                                            bitmap = previewBmp!!,
                                                            contentDescription = widget.label,
                                                            contentScale = ContentScale.Fit,
                                                            modifier = Modifier
                                                                .fillMaxSize()
                                                                .padding(10.dp),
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
