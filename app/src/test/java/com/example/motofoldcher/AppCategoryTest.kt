package com.rafyvitto.MotoFoldcher

import android.content.pm.ApplicationInfo
import com.rafyvitto.MotoFoldcher.fold.AppCategory
import org.junit.Assert.assertEquals
import org.junit.Test

class AppCategoryTest {

    private fun classify(pkg: String, category: Int = ApplicationInfo.CATEGORY_UNDEFINED, game: Boolean = false, system: Boolean = false) =
        AppCategory.classify(pkg, category, game, system)

    @Test
    fun declaredCategoryWins() {
        assertEquals(AppCategory.GAMES, classify("com.example.app", ApplicationInfo.CATEGORY_GAME))
        assertEquals(AppCategory.ENTERTAINMENT, classify("com.example.app", ApplicationInfo.CATEGORY_VIDEO))
        assertEquals(AppCategory.PRODUCTIVITY, classify("com.example.app", ApplicationInfo.CATEGORY_PRODUCTIVITY))
        assertEquals(AppCategory.NAVIGATION, classify("com.example.app", ApplicationInfo.CATEGORY_MAPS))
        assertEquals(AppCategory.GAMES, classify("com.example.app", game = true))
    }

    @Test
    fun packageNameFallbackForUndeclaredApps() {
        assertEquals(AppCategory.SOCIAL, classify("com.whatsapp"))
        assertEquals(AppCategory.ENTERTAINMENT, classify("com.google.android.youtube"))
        assertEquals(AppCategory.PHOTOS, classify("com.google.android.apps.photos"))
        assertEquals(AppCategory.PRODUCTIVITY, classify("com.google.android.gm"))
        assertEquals(AppCategory.UTILITIES, classify("com.android.chrome"))
        assertEquals(AppCategory.SHOPPING, classify("com.schwab.mobile"))
    }

    @Test
    fun unknownAppsGoToOtherUnlessPreinstalled() {
        assertEquals(AppCategory.OTHER, classify("com.acme.zzz"))
        assertEquals(AppCategory.UTILITIES, classify("com.acme.zzz", system = true))
    }

    @Test
    fun shortKeywordsOnlyMatchWholeSegments() {
        // "tv" must not match inside an unrelated word like "activity".
        assertEquals(AppCategory.OTHER, classify("com.acme.activitylog"))
    }
}
