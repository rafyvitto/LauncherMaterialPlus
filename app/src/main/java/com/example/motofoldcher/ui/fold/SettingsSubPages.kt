package com.rafyvitto.MotoFoldcher.ui.fold

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.slideInHorizontally
import androidx.compose.animation.slideOutHorizontally
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ColumnScope
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.KeyboardArrowRight
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.SideEffect
import androidx.compose.runtime.Stable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.compose.runtime.staticCompositionLocalOf
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.layout.layout
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.rafyvitto.MotoFoldcher.ui.theme.LocalSettingsGlass
import com.rafyvitto.MotoFoldcher.ui.theme.M3ExpressiveMotion
import com.rafyvitto.MotoFoldcher.ui.theme.settingsGlassBorder
import com.rafyvitto.MotoFoldcher.ui.theme.settingsGlassSheen

/**
 * Second-level settings menus.
 *
 * A settings section with more than 3 options is shown as a single row on its settings page; tapping
 * it opens the section as its own page (with Back / the top bar arrow returning to the page). The
 * section keeps living in its parent page's composition and refreshes its content here every
 * recomposition, so the sub-page always shows current values.
 */
@Stable
internal class SettingsSubPageController {
    var openKey by mutableStateOf<String?>(null)
        private set
    var title by mutableStateOf<String?>(null)
        private set
    var content by mutableStateOf<(@Composable ColumnScope.() -> Unit)?>(null)
        internal set

    val isOpen: Boolean get() = openKey != null

    fun open(key: String, title: String, content: @Composable ColumnScope.() -> Unit) {
        this.title = title
        this.content = content
        openKey = key
    }

    fun close() {
        openKey = null
        title = null
        content = null
    }
}

internal val LocalSettingsSubPage = staticCompositionLocalOf<SettingsSubPageController?> { null }

/** Row that opens a section as its own page. Keeps the open page's content fresh. */
@Composable
internal fun SettingsSubMenuEntry(
    title: String,
    summary: String?,
    icon: ImageVector?,
    content: @Composable ColumnScope.() -> Unit,
    modifier: Modifier = Modifier,
) {
    val controller = LocalSettingsSubPage.current
    if (controller == null) {
        // No host (shouldn't happen): fall back to showing the options inline.
        Column(modifier = modifier, content = content)
        return
    }
    val key = title
    if (controller.openKey == key) {
        SideEffect { controller.content = content }
    }
    val glass = LocalSettingsGlass.current
    val shape = RoundedCornerShape(22.dp)
    Surface(
        shape = shape,
        color = MaterialTheme.colorScheme.surfaceContainerLow,
        border = settingsGlassBorder(glass)
            ?: BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.35f)),
        modifier = modifier
            .fillMaxWidth()
            .clip(shape)
            .settingsGlassSheen(glass)
            .clickable { controller.open(key, title, content) },
    ) {
        Row(
            modifier = Modifier.padding(horizontal = 16.dp, vertical = 14.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(12.dp),
        ) {
            if (icon != null) {
                Box(
                    modifier = Modifier
                        .size(36.dp)
                        .clip(RoundedCornerShape(12.dp))
                        .padding(0.dp),
                    contentAlignment = Alignment.Center,
                ) {
                    Surface(
                        shape = RoundedCornerShape(12.dp),
                        color = MaterialTheme.colorScheme.primaryContainer,
                        modifier = Modifier.fillMaxSize(),
                    ) {
                        Box(contentAlignment = Alignment.Center) {
                            Icon(
                                imageVector = icon,
                                contentDescription = null,
                                tint = MaterialTheme.colorScheme.onPrimaryContainer,
                                modifier = Modifier.size(20.dp),
                            )
                        }
                    }
                }
            }
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = title,
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.Bold,
                    color = MaterialTheme.colorScheme.onSurface,
                )
                if (!summary.isNullOrBlank()) {
                    Text(
                        text = summary,
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                        maxLines = 2,
                        overflow = TextOverflow.Ellipsis,
                    )
                }
            }
            Icon(
                imageVector = Icons.AutoMirrored.Filled.KeyboardArrowRight,
                contentDescription = null,
                tint = MaterialTheme.colorScheme.onSurfaceVariant,
            )
        }
    }
}

/**
 * Hosts a settings page plus its second-level sub-page. The page stays composed (so sections can
 * keep the sub-page content fresh) but is hidden and untouchable while a sub-page is open.
 */
@Composable
internal fun SettingsSubPageHost(
    controller: SettingsSubPageController,
    page: @Composable () -> Unit,
) {
    Box(modifier = Modifier.fillMaxSize()) {
        Box(
            modifier = Modifier
                .fillMaxSize()
                .then(if (controller.isOpen) Modifier.composedButNotPlaced() else Modifier),
        ) {
            page()
        }
        AnimatedVisibility(
            visible = controller.isOpen,
            enter = slideInHorizontally(M3ExpressiveMotion.defaultSpatial()) { it / 4 } +
                fadeIn(M3ExpressiveMotion.defaultEffects()),
            exit = slideOutHorizontally(M3ExpressiveMotion.fastSpatial()) { it / 4 } +
                fadeOut(M3ExpressiveMotion.fastEffects()),
        ) {
            val content = controller.content
            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .verticalScroll(rememberScrollState())
                    .padding(20.dp),
                verticalArrangement = Arrangement.spacedBy(14.dp),
            ) {
                content?.invoke(this)
            }
        }
    }
}

/** Keeps the content composed but never places it: not drawn and not touchable. */
private fun Modifier.composedButNotPlaced(): Modifier = this.layout { measurable, constraints ->
    measurable.measure(constraints)
    layout(constraints.maxWidth, constraints.maxHeight) {}
}
