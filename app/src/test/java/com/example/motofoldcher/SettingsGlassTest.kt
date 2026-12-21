package com.rafyvitto.MotoFoldcher

import com.rafyvitto.MotoFoldcher.fold.LauncherStyle
import com.rafyvitto.MotoFoldcher.ui.theme.SettingsGlassMath
import com.rafyvitto.MotoFoldcher.ui.theme.SettingsGlassMode
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

class SettingsGlassTest {

    @Test
    fun glassDesignSystemsGetTheirOwnSettingsLook() {
        assertEquals(
            SettingsGlassMode.LIQUID,
            SettingsGlassMath.mode(LauncherStyle.LIQUID_GLASS, enabled = true, glassAvailable = true, hasBlurSource = true),
        )
        assertEquals(
            SettingsGlassMode.FROSTED,
            SettingsGlassMath.mode(LauncherStyle.FROSTED_GLASS, enabled = true, glassAvailable = true, hasBlurSource = true),
        )
    }

    @Test
    fun solidDesignSystemsSwitchOffAndNoBlurKeepTheSolidLook() {
        LauncherStyle.entries
            .filterNot { it == LauncherStyle.LIQUID_GLASS || it == LauncherStyle.FROSTED_GLASS }
            .forEach { style ->
                assertEquals(
                    SettingsGlassMode.NONE,
                    SettingsGlassMath.mode(style, enabled = true, glassAvailable = true, hasBlurSource = true),
                )
            }
        assertEquals(
            SettingsGlassMode.NONE,
            SettingsGlassMath.mode(LauncherStyle.FROSTED_GLASS, enabled = false, glassAvailable = true, hasBlurSource = true),
        )
        assertEquals(
            SettingsGlassMode.NONE,
            SettingsGlassMath.mode(LauncherStyle.LIQUID_GLASS, enabled = true, glassAvailable = false, hasBlurSource = true),
        )
        assertEquals(
            SettingsGlassMode.NONE,
            SettingsGlassMath.mode(LauncherStyle.LIQUID_GLASS, enabled = true, glassAvailable = true, hasBlurSource = false),
        )
    }

    @Test
    fun textHaloContrastsWithTheTextColour() {
        // Light mode has dark text: white halo. Dark mode has light text: dark halo.
        val light = SettingsGlassMath.haloColor(dark = false)
        val dark = SettingsGlassMath.haloColor(dark = true)
        assertTrue(light.red > 0.9f && light.alpha >= 0.8f)
        assertTrue(dark.red < 0.1f && dark.alpha in 0.3f..0.8f)
        assertTrue(SettingsGlassMath.SECONDARY_TEXT_BOOST in 0.2f..0.7f)
    }

    @Test
    fun liquidGlassIsClearerThanFrostedButStillReadable() {
        for (dark in listOf(false, true)) {
            val frost = SettingsGlassMath.surfaceAlphas(SettingsGlassMode.FROSTED, dark)
            val liquid = SettingsGlassMath.surfaceAlphas(SettingsGlassMode.LIQUID, dark)
            for (i in frost.indices) {
                assertTrue(liquid[i] < frost[i])
                assertTrue(liquid[i] >= 0.16f)
            }
            assertTrue(
                SettingsGlassMath.veilAlpha(SettingsGlassMode.LIQUID, dark) <
                    SettingsGlassMath.veilAlpha(SettingsGlassMode.FROSTED, dark),
            )
        }
    }
}
