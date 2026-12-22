package com.rafyvitto.MotoFoldcher.ui.fold

import android.text.format.DateUtils
import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.tween
import androidx.compose.foundation.clickable
import androidx.compose.foundation.gestures.detectHorizontalDragGestures
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.rafyvitto.MotoFoldcher.notifications.NotificationPreview
import com.rafyvitto.MotoFoldcher.notifications.NotificationPreviewStore
import kotlinx.coroutines.launch
import kotlin.math.abs

/** Most notifications listed in one menu; the rest are summarised as "+N more". */
private const val MAX_MENU_NOTIFICATIONS = 3

/**
 * The app's current notifications at the bottom of its long-press menu. Tap opens one like the shade does,
 * swipe left or right dismisses it. Shows nothing when previews are off or the app has no notifications.
 */
@Composable
internal fun NotificationPreviewSection(
    packageName: String,
    enabled: Boolean,
    contentColor: Color,
    onOpened: () -> Unit,
) {
    if (!enabled) return
    val all by NotificationPreviewStore.byPackage.collectAsState()
    val previews = all[packageName].orEmpty()
    if (previews.isEmpty()) return
    val context = LocalContext.current

    HorizontalDivider(
        color = contentColor.copy(alpha = 0.14f),
        modifier = Modifier.padding(horizontal = 14.dp, vertical = 4.dp),
    )
    Text(
        text = if (previews.size == 1) "1 notification" else "${previews.size} notifications",
        style = MaterialTheme.typography.labelMedium,
        color = contentColor.copy(alpha = 0.72f),
        modifier = Modifier.padding(horizontal = 18.dp, vertical = 2.dp),
    )
    previews.take(MAX_MENU_NOTIFICATIONS).forEach { preview ->
        // Keyed so a dismissed row's swipe offset never carries over to the next notification.
        androidx.compose.runtime.key(preview.key) {
            SwipeableNotificationRow(
                preview = preview,
                contentColor = contentColor,
                onOpen = {
                    if (!NotificationPreviewStore.open(preview)) {
                        context.packageManager.getLaunchIntentForPackage(packageName)?.let { intent ->
                            runCatching { context.startActivity(intent) }
                        }
                    }
                    NotificationPreviewStore.dismissIfAutoCancel(preview)
                    onOpened()
                },
            )
        }
    }
    val extra = previews.size - MAX_MENU_NOTIFICATIONS
    if (extra > 0) {
        Text(
            text = "+$extra more",
            style = MaterialTheme.typography.labelSmall,
            color = contentColor.copy(alpha = 0.6f),
            modifier = Modifier.padding(horizontal = 18.dp, vertical = 4.dp),
        )
    }
}

@Composable
private fun SwipeableNotificationRow(
    preview: NotificationPreview,
    contentColor: Color,
    onOpen: () -> Unit,
) {
    val scope = rememberCoroutineScope()
    val offset = remember { Animatable(0f) }
    var widthPx = 1f
    val timeText = remember(preview.postTime) {
        DateUtils.getRelativeTimeSpanString(
            preview.postTime,
            System.currentTimeMillis(),
            DateUtils.MINUTE_IN_MILLIS,
            DateUtils.FORMAT_ABBREV_RELATIVE,
        ).toString()
    }
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 8.dp, vertical = 2.dp)
            .graphicsLayer {
                widthPx = size.width.coerceAtLeast(1f)
                translationX = offset.value
                alpha = (1f - abs(offset.value) / widthPx).coerceIn(0f, 1f)
            }
            .pointerInput(preview.key) {
                detectHorizontalDragGestures(
                    onDragEnd = {
                        scope.launch {
                            if (abs(offset.value) > widthPx * 0.35f) {
                                offset.animateTo(if (offset.value > 0) widthPx else -widthPx, tween(140))
                                NotificationPreviewStore.dismiss(preview)
                            } else {
                                offset.animateTo(0f, tween(160))
                            }
                        }
                    },
                    onDragCancel = { scope.launch { offset.animateTo(0f, tween(160)) } },
                ) { change, dragAmount ->
                    change.consume()
                    scope.launch { offset.snapTo(offset.value + dragAmount) }
                }
            }
            .clip(RoundedCornerShape(12.dp))
            .clickable(onClick = onOpen)
            .padding(horizontal = 10.dp, vertical = 6.dp),
    ) {
        Row {
            Text(
                text = preview.title.ifBlank { preview.text },
                style = MaterialTheme.typography.bodyMedium,
                fontWeight = FontWeight.SemiBold,
                color = contentColor,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
                modifier = Modifier.weight(1f),
            )
            Spacer(modifier = Modifier.width(8.dp))
            Text(
                text = timeText,
                style = MaterialTheme.typography.labelSmall,
                color = contentColor.copy(alpha = 0.6f),
                maxLines = 1,
            )
        }
        if (preview.title.isNotBlank() && preview.text.isNotBlank()) {
            Text(
                text = preview.text,
                style = MaterialTheme.typography.bodySmall,
                color = contentColor.copy(alpha = 0.78f),
                maxLines = 2,
                overflow = TextOverflow.Ellipsis,
            )
        }
    }
}
