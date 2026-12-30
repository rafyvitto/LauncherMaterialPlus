package com.rafyvitto.MotoFoldcher.ui.fold

import android.app.Activity
import android.appwidget.AppWidgetHostView
import android.appwidget.AppWidgetManager
import android.appwidget.AppWidgetProviderInfo
import android.content.Intent
import android.os.Bundle
import android.widget.Toast
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.mutableStateOf
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.luminance
import androidx.compose.ui.unit.dp
import com.rafyvitto.MotoFoldcher.fold.LauncherSettings
import com.rafyvitto.MotoFoldcher.ui.theme.LocalGlassAvailable
import com.rafyvitto.MotoFoldcher.ui.theme.LocalHomeBackdropHazeState
import com.rafyvitto.MotoFoldcher.ui.theme.AuroraPalette
import com.rafyvitto.MotoFoldcher.ui.theme.LocalAuroraGlow
import com.rafyvitto.MotoFoldcher.ui.theme.LocalThemeSpec
import com.rafyvitto.MotoFoldcher.ui.theme.WidgetBoundsExtractor
import com.rafyvitto.MotoFoldcher.ui.theme.WidgetBoundsMath
import com.rafyvitto.MotoFoldcher.ui.theme.WidgetContentBounds
import com.rafyvitto.MotoFoldcher.ui.theme.frostedWallpaperBackdrop
import com.rafyvitto.MotoFoldcher.ui.theme.liquidGlassHazeBackdrop
import com.rafyvitto.MotoFoldcher.ui.theme.material3FrostedBackdrop
import kotlinx.coroutines.delay
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberUpdatedState
import androidx.compose.runtime.setValue
import androidx.compose.runtime.staticCompositionLocalOf
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.viewinterop.AndroidView
import kotlin.math.roundToInt

/** The launcher's widget host, for places (like the search bar) that aren't handed it directly. */
val LocalLauncherWidgetController = staticCompositionLocalOf<LauncherWidgetController?> { null }

/**
 * The Pixel Search app's search widget provider, or null if the app (or a widget) isn't installed.
 * Prefers a provider that looks like a search bar: "search" in its label, then the widest one.
 */
fun findPixelSearchWidgetProvider(controller: LauncherWidgetController): AppWidgetProviderInfo? {
    val providers = runCatching { controller.appWidgetManager.installedProviders }
        .getOrDefault(emptyList())
        .filter { it.provider.packageName == PIXEL_SEARCH_PACKAGE }
    if (providers.isEmpty()) return null
    return providers.firstOrNull { it.provider.className.contains("search", ignoreCase = true) }
        ?: providers.maxByOrNull { it.minWidth }
}

/** The bound Pixel Search widget for [widgetId], or null if it's no longer valid (app removed, etc.). */
fun boundPixelSearchWidgetInfo(controller: LauncherWidgetController, widgetId: Int): AppWidgetProviderInfo? {
    if (widgetId <= 0) return null
    val info = runCatching { controller.appWidgetManager.getAppWidgetInfo(widgetId) }.getOrNull()
    return info?.takeIf { it.provider.packageName == PIXEL_SEARCH_PACKAGE }
}

/**
 * Returns a function that binds a new Pixel Search widget. It allocates an id, binds it directly when
 * allowed, or asks with Android's "Allow widget" dialog otherwise. [onBound] gets the id; on failure
 * the id is released and a short message is shown.
 */
@Composable
fun rememberPixelSearchWidgetBinder(
    controller: LauncherWidgetController,
    onBound: (Int) -> Unit,
): () -> Unit {
    val context = LocalContext.current
    val latestOnBound by rememberUpdatedState(onBound)
    var pendingId by remember { mutableIntStateOf(-1) }
    val bindLauncher = rememberLauncherForActivityResult(ActivityResultContracts.StartActivityForResult()) { result ->
        val id = pendingId
        pendingId = -1
        if (id <= 0) return@rememberLauncherForActivityResult
        if (result.resultCode == Activity.RESULT_OK) {
            latestOnBound(id)
        } else {
            controller.deleteId(id)
            Toast.makeText(context, "Widget permission denied", Toast.LENGTH_SHORT).show()
        }
    }
    return remember(controller, bindLauncher) {
        {
            val provider = findPixelSearchWidgetProvider(controller)
            if (provider == null) {
                Toast.makeText(context, "Pixel Search has no widget to add", Toast.LENGTH_SHORT).show()
            } else {
                val id = controller.allocateId()
                val bound = try {
                    controller.appWidgetManager.bindAppWidgetIdIfAllowed(id, provider.provider)
                } catch (_: SecurityException) {
                    false
                }
                if (bound) {
                    latestOnBound(id)
                } else {
                    pendingId = id
                    val intent = Intent(AppWidgetManager.ACTION_APPWIDGET_BIND).apply {
                        putExtra(AppWidgetManager.EXTRA_APPWIDGET_ID, id)
                        putExtra(AppWidgetManager.EXTRA_APPWIDGET_PROVIDER, provider.provider)
                        putExtra(AppWidgetManager.EXTRA_APPWIDGET_OPTIONS, Bundle())
                    }
                    try {
                        bindLauncher.launch(intent)
                    } catch (_: Exception) {
                        pendingId = -1
                        controller.deleteId(id)
                        Toast.makeText(context, "Unable to add the widget on this device", Toast.LENGTH_SHORT).show()
                    }
                }
            }
        }
    }
}

/**
 * Shows the bound Pixel Search widget, sized to the space it's given, with the same frame as widgets
 * on Home rows: a Liquid Glass / Frosted card hugging the widget's painted content (live backdrop when
 * available), or a solid card when blur isn't available or "Widget background" is on.
 */
@Composable
fun PixelSearchWidgetHost(
    controller: LauncherWidgetController,
    widgetId: Int,
    info: AppWidgetProviderInfo,
    settings: LauncherSettings,
    modifier: Modifier = Modifier,
) {
    val spec = LocalThemeSpec.current
    val glassAvailable = LocalGlassAvailable.current
    val auroraGlow = LocalAuroraGlow.current
    val liveBackdrop = LocalHomeBackdropHazeState.current
    val isDark = MaterialTheme.colorScheme.surface.luminance() < 0.5f
    val showLiquid = spec.glass && glassAvailable
    val showFrosted = spec.frosted && glassAvailable
    val showAurora = spec.aurora
    val showOpaqueFallback = spec.isTranslucent && !glassAvailable
    val showAnyBackdrop = showLiquid || showFrosted || showAurora || showOpaqueFallback || settings.widgetShowBackground
    val frostAlpha = settings.glassOpacity

    var hostView by remember(widgetId) { mutableStateOf<AppWidgetHostView?>(null) }
    var contentBounds by remember(widgetId) { mutableStateOf<WidgetContentBounds?>(null) }

    BoxWithConstraints(modifier = modifier) {
        val widthDp = maxWidth.value.roundToInt()
        val heightDp = maxHeight.value.roundToInt()

        // Find where the widget actually paints, so the glass card hugs it like on Home rows.
        LaunchedEffect(hostView, widthDp, heightDp, showAnyBackdrop) {
            val view = hostView ?: return@LaunchedEffect
            if (!showAnyBackdrop) return@LaunchedEffect
            for (waitMs in longArrayOf(80L, 300L, 800L)) {
                delay(waitMs)
                if (!view.isAttachedToWindow || view.width <= 4 || view.height <= 4) continue
                val extracted = WidgetBoundsExtractor.extractBounds(view)
                if (extracted != null && extracted.hasContent) {
                    contentBounds = extracted
                    break
                }
            }
        }

        if (showAnyBackdrop && contentBounds?.hasContent == true) {
            val frame = remember(contentBounds, widthDp, heightDp) {
                WidgetBoundsMath.computeTightCardFrameDp(
                    bounds = contentBounds,
                    cellWidthDp = widthDp.toFloat(),
                    cellHeightDp = heightDp.toFloat(),
                    cushionDp = WidgetBoundsMath.DEFAULT_CUSHION_DP,
                    maxBleedXDp = 4f,
                    maxBleedYDp = 4f,
                )
            }
            val cardShape = RoundedCornerShape(
                (spec.uniformCorner?.value ?: settings.widgetCornerRadiusDp)
                    .coerceIn(0f, (minOf(frame.widthDp, frame.heightDp) * 0.5f).coerceAtLeast(12f)).dp,
            )
            val liveLiquid = showLiquid && liveBackdrop != null
            val liveFrost = showFrosted && liveBackdrop != null
            val baseColor = when {
                showLiquid -> (if (isDark) Color(0xFF141C2B) else Color.White)
                    .copy(alpha = (frostAlpha * 0.62f).coerceIn(0.14f, 0.44f))
                showFrosted -> Color.Transparent
                showAurora -> MaterialTheme.colorScheme.surfaceContainerLow.copy(
                    alpha = if (isDark) 0.86f else 0.90f,
                )
                else -> MaterialTheme.colorScheme.surfaceContainerHigh
            }
            Surface(
                shape = cardShape,
                color = if (liveLiquid) baseColor.copy(alpha = (baseColor.alpha * 0.45f).coerceIn(0.06f, 0.22f)) else baseColor,
                border = if (showAurora) AuroraPalette.rimBorder(glow = auroraGlow, dark = isDark, width = 1.25.dp) else null,
                shadowElevation = if ((settings.widgetShowBackground || showAurora) && spec.shadows) 4.dp else 0.dp,
                modifier = Modifier
                    .offset(x = frame.leftDp.dp, y = frame.topDp.dp)
                    .size(width = frame.widthDp.dp, height = frame.heightDp.dp)
                    .clip(cardShape)
                    .liquidGlassHazeBackdrop(
                        hazeState = liveBackdrop,
                        shape = cardShape,
                        enabled = liveLiquid,
                        tintAlpha = 0.10f,
                        liveBackdrop = true,
                    )
                    .material3FrostedBackdrop(
                        hazeState = liveBackdrop,
                        enabled = liveFrost,
                        tintColor = if (isDark) Color(0xFF282E3A) else Color(0xFFF2F5FB),
                        tintAlpha = (frostAlpha + 0.06f).coerceIn(0.24f, 0.46f),
                        noiseFactor = 0.05f,
                    )
                    .frostedWallpaperBackdrop(
                        shape = cardShape,
                        enabled = showFrosted && !liveFrost,
                        dark = isDark,
                        frostOpacity = (frostAlpha + 0.06f).coerceIn(0.30f, 0.62f),
                    ),
            ) {}
        }

        AndroidView(
            factory = { controller.getOrCreateHostView(widgetId, info).also { hostView = it } },
            update = { view: AppWidgetHostView ->
                if (hostView !== view) hostView = view
                controller.updateHostViewSizeIfNeeded(
                    hostView = view,
                    appWidgetId = widgetId,
                    widthDp = widthDp,
                    heightDp = heightDp,
                    configVersion = 0,
                )
            },
            modifier = Modifier
                .fillMaxSize()
                .then(
                    if (settings.widgetRoundCorners) {
                        Modifier.clip(RoundedCornerShape(settings.widgetCornerRadiusDp.coerceIn(4f, 32f).dp))
                    } else {
                        Modifier
                    },
                ),
        )
    }
}
