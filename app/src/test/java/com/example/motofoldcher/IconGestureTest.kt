package com.example.motofoldcher

import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Edit
import androidx.compose.material.icons.outlined.DeleteOutline
import androidx.compose.material.icons.outlined.Info
import androidx.compose.material.icons.outlined.PushPin
import androidx.compose.material.icons.outlined.Search
import androidx.compose.material.icons.outlined.Settings
import androidx.compose.material.icons.outlined.VisibilityOff
import com.rafyvitto.MotoFoldcher.ui.theme.IconGesture
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Test

class IconGestureTest {
    @Test
    fun menuIcons_mapToTheirHintGesture() {
        assertEquals(IconGesture.NOD, IconGesture.forIcon(Icons.Outlined.Info))
        assertEquals(IconGesture.SHAKE, IconGesture.forIcon(Icons.Outlined.DeleteOutline))
        assertEquals(IconGesture.SWIPE, IconGesture.forIcon(Icons.Filled.Edit))
        assertEquals(IconGesture.PRESS, IconGesture.forIcon(Icons.Outlined.PushPin))
        assertEquals(IconGesture.BLINK, IconGesture.forIcon(Icons.Outlined.VisibilityOff))
        assertEquals(IconGesture.SPIN, IconGesture.forIcon(Icons.Outlined.Settings))
    }

    @Test
    fun unknownIcons_stayStill() {
        assertNull(IconGesture.forIcon(Icons.Outlined.Search))
    }
}
