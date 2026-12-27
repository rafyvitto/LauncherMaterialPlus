package com.rafyvitto.MotoFoldcher

import android.view.Surface
import androidx.window.layout.FoldingFeature
import com.rafyvitto.MotoFoldcher.ui.fold.WelcomeFeatureShowcaseCatalog
import com.rafyvitto.MotoFoldcher.ui.theme.ExpressiveShapeMath
import com.rafyvitto.MotoFoldcher.ui.theme.FrostedGlassMath
import com.rafyvitto.MotoFoldcher.ui.theme.LiquidLightMath
import com.rafyvitto.MotoFoldcher.ui.theme.LiquidLightVector
import com.rafyvitto.MotoFoldcher.ui.theme.M3ExpressiveMotion
import com.rafyvitto.MotoFoldcher.ui.theme.WidgetBoundsMath
import com.rafyvitto.MotoFoldcher.ui.theme.WidgetContentBounds
import com.rafyvitto.MotoFoldcher.fold.AccentColorOption
import com.rafyvitto.MotoFoldcher.fold.AppOpenAnimation
import com.rafyvitto.MotoFoldcher.fold.BackupManifest
import com.rafyvitto.MotoFoldcher.fold.BackupPayload
import com.rafyvitto.MotoFoldcher.fold.ColorStyleOption
import com.rafyvitto.MotoFoldcher.fold.DarkThemeOption
import com.rafyvitto.MotoFoldcher.fold.DoubleTapAction
import com.rafyvitto.MotoFoldcher.fold.DrawerTransitionAnimation
import com.rafyvitto.MotoFoldcher.fold.FoldAfterFold
import com.rafyvitto.MotoFoldcher.fold.FoldDockLayout
import com.rafyvitto.MotoFoldcher.fold.FoldDockMode
import com.rafyvitto.MotoFoldcher.fold.FoldDrawerLayout
import com.rafyvitto.MotoFoldcher.fold.FoldHomeLayout
import com.rafyvitto.MotoFoldcher.fold.FoldPageOrder
import com.rafyvitto.MotoFoldcher.fold.FoldPagePairs
import com.rafyvitto.MotoFoldcher.fold.FoldTransitionStyle
import com.rafyvitto.MotoFoldcher.fold.FolderOpenAnimation
import com.rafyvitto.MotoFoldcher.fold.FolderPopupMode
import com.rafyvitto.MotoFoldcher.fold.HomeButtonAction
import com.rafyvitto.MotoFoldcher.fold.HomeFolderEntry
import com.rafyvitto.MotoFoldcher.fold.HomeReorderLogic
import com.rafyvitto.MotoFoldcher.fold.HomeSwipeAnimation
import com.rafyvitto.MotoFoldcher.fold.HotseatLogic
import com.rafyvitto.MotoFoldcher.fold.IconPackOption
import com.rafyvitto.MotoFoldcher.fold.IconShapeOption
import com.rafyvitto.MotoFoldcher.fold.LauncherBackupManager
import com.rafyvitto.MotoFoldcher.fold.LauncherSettings
import com.rafyvitto.MotoFoldcher.fold.LauncherStyle
import com.rafyvitto.MotoFoldcher.fold.PinnedWidgetEntry
import com.rafyvitto.MotoFoldcher.fold.PopupMenuAnimation
import com.rafyvitto.MotoFoldcher.fold.Posture
import com.rafyvitto.MotoFoldcher.fold.classifyFoldScreen
import com.rafyvitto.MotoFoldcher.fold.decodeDockSlots
import com.rafyvitto.MotoFoldcher.fold.decodeHomePages
import com.rafyvitto.MotoFoldcher.fold.decodeStringMap
import com.rafyvitto.MotoFoldcher.fold.encodeDockSlots
import com.rafyvitto.MotoFoldcher.fold.encodeHomePages
import com.rafyvitto.MotoFoldcher.fold.encodeStringMap
import com.rafyvitto.MotoFoldcher.fold.isFoldableHardwareAvailable
import com.rafyvitto.MotoFoldcher.fold.shouldStartFoldOpeningAnimation
import com.rafyvitto.MotoFoldcher.fold.SearchBarCornerStyle
import com.rafyvitto.MotoFoldcher.fold.SearchBarLook
import com.rafyvitto.MotoFoldcher.fold.SearchBarPlacement
import com.rafyvitto.MotoFoldcher.fold.SearchBarProvider
import com.rafyvitto.MotoFoldcher.fold.WidgetProviderCandidate
import com.rafyvitto.MotoFoldcher.fold.WidgetProviderMatcher
import com.rafyvitto.MotoFoldcher.fold.TaskbarDisplayMode
import com.rafyvitto.MotoFoldcher.taskbar.TaskbarRecentsResolver
import com.rafyvitto.MotoFoldcher.fold.SurfaceStyleOption
import com.rafyvitto.MotoFoldcher.fold.SurfaceTintOption
import com.rafyvitto.MotoFoldcher.fold.SwipeDownAction
import com.rafyvitto.MotoFoldcher.fold.SwipeUpAction
import org.junit.Assert.assertArrayEquals
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNull
import org.junit.Assert.assertNotEquals
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertTrue
import org.junit.Test
import java.io.ByteArrayInputStream
import java.io.ByteArrayOutputStream

class FoldableLogicTest {

    @Test
    fun dockMerge_keepsCoverSlotsOnFixedHalf_whenMovingHalfIsLeft() {
        val layout = FoldDockLayout(
            coverIcons = 4,
            dockIcons = 7,
            isMovingHalfLeft = true,
        )
        // Extra slots (3) sit on the left (moving half), cover slots (0..3) sit on the right (fixed half)
        assertEquals(3, layout.rankToCellX(0))
        assertEquals(4, layout.rankToCellX(1))
        assertEquals(5, layout.rankToCellX(2))
        assertEquals(6, layout.rankToCellX(3))

        // Extra ranks (4..6) sit adjacent to cover slots on the moving half
        assertEquals(2, layout.rankToCellX(4))
        assertEquals(1, layout.rankToCellX(5))
        assertEquals(0, layout.rankToCellX(6))

        // Inverse mapping holds for every slot
        for (rank in 0 until 7) {
            assertEquals(rank, layout.cellXToRank(layout.rankToCellX(rank)))
        }
    }

    @Test
    fun dockMerge_keepsPlainOrder_whenMovingHalfIsRight() {
        val layout = FoldDockLayout(
            coverIcons = 4,
            dockIcons = 7,
            isMovingHalfLeft = false,
        )
        for (rank in 0 until 7) {
            assertEquals(rank, layout.rankToCellX(rank))
        }
    }

    @Test
    fun dockArrangeHorizontal_neverDeletesExtraItems() {
        val items = listOf("A", "B", "C", "D", "E", "F", "G")
        val layout = FoldDockLayout(coverIcons = 4, dockIcons = 7, isMovingHalfLeft = true)
        val arranged = layout.arrangeHorizontal(items)
        assertEquals(listOf("G", "F", "E", "A", "B", "C", "D"), arranged)
    }

    @Test
    fun sideDock_putsCoverOuterEdgeAtBottom() {
        val layout = FoldDockLayout(
            coverIcons = 4,
            dockIcons = 7,
            isMovingHalfLeft = true,
            isSide = true,
        )
        // Rank 3 (outermost cover edge icon) sits at the bottom (index 6)
        assertEquals(6, layout.rankToCellY(3))
        assertEquals(0, layout.rankToCellY(6))
    }

    @Test
    fun pageOrder_openingDirection_keepsCoverPageOnFixedHalf() {
        // Book-style foldable upright: moving half is left, fixed half is right
        assertTrue(
            FoldPagePairs.isPageOrderRtl(
                order = FoldPageOrder.OPENING,
                isRtlLanguage = false,
                isMovingHalfLeftUpright = true,
            ),
        )
        // Cover page 0 stays on fixed (right) half, next page 1 opens on moving (left) half
        val (left, right) = FoldPagePairs.orderedPair(
            coverPage = 0,
            pageCount = 3,
            order = FoldPageOrder.OPENING,
            isRtlLanguage = false,
            isMovingHalfLeftUpright = true,
            isMovingHalfLeftNow = true,
        )
        assertEquals(1, left)
        assertEquals(0, right)
    }

    @Test
    fun pageOrder_readingDirection_followsLanguage() {
        assertFalse(
            FoldPagePairs.isPageOrderRtl(
                order = FoldPageOrder.READING,
                isRtlLanguage = false,
                isMovingHalfLeftUpright = true,
            ),
        )
        val (left, right) = FoldPagePairs.orderedPair(
            coverPage = 0,
            pageCount = 3,
            order = FoldPageOrder.READING,
            isRtlLanguage = false,
            isMovingHalfLeftUpright = true,
            isMovingHalfLeftNow = true,
        )
        assertEquals(0, left)
        assertEquals(1, right)
    }

    @Test
    fun afterFold_respectsPreference() {
        assertEquals(
            0,
            FoldPagePairs.coverLandingPage(
                afterFold = FoldAfterFold.FIRST_PAGE,
                lastTouchedPage = 2,
                pageCount = 4,
            ),
        )
        assertEquals(
            2,
            FoldPagePairs.coverLandingPage(
                afterFold = FoldAfterFold.LAST_PANEL,
                lastTouchedPage = 2,
                pageCount = 4,
            ),
        )
    }

    @Test
    fun optionKeys_roundTripCleanly() {
        FoldHomeLayout.entries.forEach {
            assertEquals(it, FoldHomeLayout.fromKey(it.key))
        }
        FoldTransitionStyle.entries.forEach {
            assertEquals(it, FoldTransitionStyle.fromKey(it.key))
        }
        IconShapeOption.entries.forEach {
            assertEquals(it, IconShapeOption.fromKey(it.key))
        }
        DarkThemeOption.entries.forEach {
            assertEquals(it, DarkThemeOption.fromKey(it.key))
        }
        SwipeDownAction.entries.forEach {
            assertEquals(it, SwipeDownAction.fromKey(it.key))
        }
        DoubleTapAction.entries.forEach {
            assertEquals(it, DoubleTapAction.fromKey(it.key))
        }
    }

    @Test
    fun pinnedWidgetEntry_roundTripsEncoding() {
        val original = PinnedWidgetEntry(
            appWidgetId = 42,
            providerComponent = "com.example/.WidgetProvider",
            label = "Clock | Weather",
            heightDp = 220,
            paneIndex = 1,
            spanFullWidth = true,
            pageIndex = 2,
            placeAtBottom = true,
        )
        val decoded = PinnedWidgetEntry.decode(original.encode())
        assertNotNull(decoded)
        assertEquals(42, decoded?.appWidgetId)
        assertEquals("com.example/.WidgetProvider", decoded?.providerComponent)
        assertEquals("Clock   Weather", decoded?.label)
        assertEquals(220, decoded?.heightDp)
        assertEquals(1, decoded?.paneIndex)
        assertEquals(true, decoded?.spanFullWidth)
        assertEquals(2, decoded?.pageIndex)
        assertEquals(true, decoded?.placeAtBottom)
    }

    @Test
    fun backupArchive_roundTripsSettingsLayoutIconsWidgetsAndWallpaper() {
        val original = LauncherSettings(
            coverColumns = 5,
            unfoldedColumns = 3,
            iconSizeDp = 60f,
            showLabels = false,
            dockPackages = listOf("com.app.a", "com.app.b", "com.app.c"),
            homeLayout = FoldHomeLayout.INDEPENDENT,
            pageOrder = FoldPageOrder.READING,
            dockMode = FoldDockMode.SIDE,
            drawerLayout = FoldDrawerLayout.PAGES,
            transitionStyle = FoldTransitionStyle.WAVE,
            afterFold = FoldAfterFold.FIRST_PAGE,
            trackHingeAngle = false,
            coverHomePages = listOf(listOf("com.cover.one", "com.cover.two"), listOf("com.cover.three")),
            unfoldedHomePages = listOf(listOf("com.inner.one")),
            iconShape = IconShapeOption.SQUIRCLE,
            iconPackMode = IconPackOption.MONOCHROME_INK,
            customIconPackPackage = "com.example.iconpack",
            launcherStyle = LauncherStyle.LIQUID_GLASS,
            darkTheme = DarkThemeOption.DARK,
            useDynamicColors = false,
            accentColor = AccentColorOption.TERRACOTTA,
            colorStyle = ColorStyleOption.EXPRESSIVE,
            wallpaperScrimAlpha = 0.42f,
            showAtAGlance = false,
            showAtAGlancePosture = true,
            showSearchBar = false,
            searchBarProvider = SearchBarProvider.DUCKDUCKGO,
            searchBarPlacement = SearchBarPlacement.BELOW_DOCK,
            searchBarCornerStyle = SearchBarCornerStyle.GLASS,
            searchBarLook = SearchBarLook.DEFAULT_GOOGLE,
            showSearchVoice = false,
            showSearchLens = false,
            showSearchAppPair = true,
            enableGoogleFeed = false,
            showPageIndicator = false,
            lockDesktop = true,
            showDock = true,
            showDockBackground = true,
            coverDockSlots = 5,
            drawerShowSuggestions = false,
            drawerSearchAtBottom = true,
            drawerShowFastScroller = false,
            drawerExpandedColumns = 7,
            hiddenPackages = setOf("com.hidden.app"),
            swipeDownAction = SwipeDownAction.SETTINGS,
            doubleTapAction = DoubleTapAction.APP_PAIR,
            appPairFirstPkg = "com.pair.one",
            appPairSecondPkg = "com.pair.two",
            pinnedWidgets = listOf(
                PinnedWidgetEntry(
                    appWidgetId = 99,
                    providerComponent = "com.example/.ClockWidget",
                    label = "Clock",
                    heightDp = 200,
                ),
            ),
        )
        val fakeWallpaper = byteArrayOf(1, 2, 3, 4, 5, 6)
        val payload = BackupPayload(
            manifest = BackupManifest(
                version = 1,
                createdAtMillis = 1700000000000L,
                deviceModel = "Motorola Razr",
                isFoldable = true,
                hasSettings = true,
                hasLayoutAndIcons = true,
                hasWidgets = true,
                hasWallpaper = true,
                widgetCount = 1,
            ),
            settingsJson = LauncherBackupManager.encodeSettingsJson(original),
            layoutAndIconsJson = LauncherBackupManager.encodeLayoutAndIconsJson(original),
            widgetsJson = LauncherBackupManager.encodeWidgetsJson(original.pinnedWidgets),
            wallpaperBytes = fakeWallpaper,
        )

        val baos = ByteArrayOutputStream()
        LauncherBackupManager.writeBackupArchive(baos, payload)

        val restoredPayload = LauncherBackupManager.readBackupArchive(ByteArrayInputStream(baos.toByteArray()))
        assertNotNull(restoredPayload)
        restoredPayload!!

        assertEquals("Motorola Razr", restoredPayload.manifest.deviceModel)
        assertTrue(restoredPayload.manifest.isFoldable)
        assertTrue(restoredPayload.manifest.hasSettings)
        assertTrue(restoredPayload.manifest.hasLayoutAndIcons)
        assertTrue(restoredPayload.manifest.hasWidgets)
        assertTrue(restoredPayload.manifest.hasWallpaper)
        assertArrayEquals(fakeWallpaper, restoredPayload.wallpaperBytes)

        var restored = LauncherBackupManager.applySettingsJson(LauncherSettings(), restoredPayload.settingsJson!!)
        restored = LauncherBackupManager.applyLayoutAndIconsJson(restored, restoredPayload.layoutAndIconsJson!!)
        val restoredWidgets = LauncherBackupManager.decodeWidgetsJson(restoredPayload.widgetsJson!!)

        assertEquals(5, restored.coverColumns)
        assertEquals(3, restored.unfoldedColumns)
        assertEquals(60f, restored.iconSizeDp, 0.01f)
        assertFalse(restored.showLabels)
        assertEquals(FoldHomeLayout.INDEPENDENT, restored.homeLayout)
        assertEquals(FoldDockMode.SIDE, restored.dockMode)
        assertEquals(FoldTransitionStyle.WAVE, restored.transitionStyle)
        assertEquals(IconShapeOption.SQUIRCLE, restored.iconShape)
        assertEquals(IconPackOption.MONOCHROME_INK, restored.iconPackMode)
        assertEquals("com.example.iconpack", restored.customIconPackPackage)
        assertEquals(LauncherStyle.LIQUID_GLASS, restored.launcherStyle)
        assertEquals(AccentColorOption.TERRACOTTA, restored.accentColor)
        assertEquals(ColorStyleOption.EXPRESSIVE, restored.colorStyle)
        assertEquals(SearchBarProvider.DUCKDUCKGO, restored.searchBarProvider)
        assertEquals(SearchBarPlacement.BELOW_DOCK, restored.searchBarPlacement)
        assertEquals(SearchBarCornerStyle.GLASS, restored.searchBarCornerStyle)
        assertEquals(SearchBarLook.DEFAULT_GOOGLE, restored.searchBarLook)
        assertFalse(restored.showSearchVoice)
        assertFalse(restored.showSearchLens)
        assertTrue(restored.showSearchAppPair)
        assertFalse(restored.enableGoogleFeed)
        assertEquals(listOf("com.cover.one", "com.cover.two", "com.cover.three"), restored.coverHomePackages)
        assertEquals(
            listOf(listOf("com.cover.one", "com.cover.two"), listOf("com.cover.three")),
            restored.coverHomePages,
        )
        assertEquals(listOf("com.inner.one"), restored.unfoldedHomePackages)
        assertEquals(listOf(listOf("com.inner.one")), restored.unfoldedHomePages)
        assertEquals(
            HotseatLogic.normalizeSlots(listOf("com.app.a", "com.app.b", "com.app.c")),
            restored.dockPackages,
        )
        assertEquals(setOf("com.hidden.app"), restored.hiddenPackages)
        assertEquals(DoubleTapAction.APP_PAIR, restored.doubleTapAction)
        assertEquals(1, restoredWidgets.size)
        assertEquals("com.example/.ClockWidget", restoredWidgets[0].providerComponent)
        assertEquals(200, restoredWidgets[0].heightDp)
    }

    @Test
    fun homeReorderLogic_movesIconsAndWidgetsCleanly() {
        val pkgs = listOf("a", "b", "c", "d")
        assertEquals(listOf("b", "c", "a", "d"), HomeReorderLogic.reorderPackage(pkgs, "a", "c"))
        assertEquals(pkgs, HomeReorderLogic.reorderPackage(pkgs, "a", "missing"))

        val w1 = PinnedWidgetEntry(1, "p1", "W1", 150, paneIndex = 0)
        val w2 = PinnedWidgetEntry(2, "p2", "W2", 180, paneIndex = 1)
        val reordered = HomeReorderLogic.moveWidgetOrder(listOf(w1, w2), widgetId = 2, delta = -1)
        assertEquals(listOf(2, 1), reordered.map { it.appWidgetId })
    }

    @Test
    fun homeReorderLogic_movesIconsAcrossPagesAndPlacesWidgets() {
        val pages = listOf(listOf("com.a", "com.b"), listOf("com.c"))
        // Move from page 0 to a brand-new page (index 2)
        val movedToNewPage = HomeReorderLogic.movePackageToPage(
            pages = pages,
            draggedPkg = "com.a",
            targetPage = 2,
            targetPkg = null,
        )
        // Free placement: com.b stays in its own cell (index 1), leaving an empty cell where com.a was
        assertEquals(
            listOf(listOf("", "com.b"), listOf("com.c"), listOf("com.a")),
            movedToNewPage,
        )

        // Dragging an unpinned drawer app onto page 1 before com.c
        val addedFromDrawer = HomeReorderLogic.movePackageToPage(
            pages = pages,
            draggedPkg = "com.drawer.new",
            targetPage = 1,
            targetPkg = "com.c",
        )
        assertEquals(
            listOf(listOf("com.a", "com.b"), listOf("com.drawer.new", "com.c")),
            addedFromDrawer,
        )

        // Toggling pin adds/removes across pages
        val toggledOn = HomeReorderLogic.togglePackageInPages(pages, "com.extra", targetPage = 1)
        assertEquals(listOf(listOf("com.a", "com.b"), listOf("com.c", "com.extra")), toggledOn)
        val toggledOff = HomeReorderLogic.togglePackageInPages(toggledOn, "com.extra", targetPage = 0)
        assertEquals(pages, toggledOff)

        // Moving a widget across page, pane, and top/bottom
        val widgets = listOf(
            PinnedWidgetEntry(10, "p10", "Clock", 160, paneIndex = 0, pageIndex = 0, placeAtBottom = false),
            PinnedWidgetEntry(11, "p11", "Calendar", 200, paneIndex = 1, pageIndex = 0, placeAtBottom = false),
        )
        val placed = HomeReorderLogic.placeWidget(
            widgets = widgets,
            widgetId = 10,
            targetPage = 1,
            targetPane = 1,
            placeAtBottom = true,
        )
        val movedWidget = placed.first { it.appWidgetId == 10 }
        assertEquals(1, movedWidget.pageIndex)
        assertEquals(1, movedWidget.paneIndex)
        assertTrue(movedWidget.placeAtBottom)
    }

    @Test
    fun launcherStyle_roundTripsKeys() {
        LauncherStyle.entries.forEach {
            assertEquals(it, LauncherStyle.fromKey(it.key))
        }
        SearchBarProvider.entries.forEach {
            assertEquals(it, SearchBarProvider.fromKey(it.key))
        }
        SearchBarPlacement.entries.forEach {
            assertEquals(it, SearchBarPlacement.fromKey(it.key))
        }
        SearchBarCornerStyle.entries.forEach {
            assertEquals(it, SearchBarCornerStyle.fromKey(it.key))
        }
        IconPackOption.entries.forEach {
            assertEquals(it, IconPackOption.fromKey(it.key))
        }
        AccentColorOption.entries.forEach {
            assertEquals(it, AccentColorOption.fromKey(it.key))
        }
        ColorStyleOption.entries.forEach {
            assertEquals(it, ColorStyleOption.fromKey(it.key))
        }
        SearchBarLook.entries.forEach {
            assertEquals(it, SearchBarLook.fromKey(it.key))
        }
    }

    @Test
    fun backupArchive_readsOfficialLawnchairXmlAndWallpaperArchive() {
        val baos = ByteArrayOutputStream()
        java.util.zip.ZipOutputStream(baos).use { zip ->
            zip.putNextEntry(java.util.zip.ZipEntry("lcbkp"))
            zip.write(byteArrayOf(1, 2, 3))
            zip.closeEntry()

            val prefsXml = """
                <?xml version='1.0' encoding='utf-8' standalone='yes' ?>
                <map>
                    <int name="pref_workspaceColumns" value="5" />
                    <int name="pref_hotseatColumns" value="5" />
                    <boolean name="pref_lockDesktop" value="true" />
                    <boolean name="pref_showIconLabels" value="false" />
                    <string name="pref_darkTheme">dark</string>
                </map>
            """.trimIndent()
            zip.putNextEntry(java.util.zip.ZipEntry("com.android.launcher3.prefs.xml"))
            zip.write(prefsXml.toByteArray(Charsets.UTF_8))
            zip.closeEntry()

            zip.putNextEntry(java.util.zip.ZipEntry("wallpaper.png"))
            zip.write(byteArrayOf(9, 8, 7, 6))
            zip.closeEntry()
        }

        val parsed = LauncherBackupManager.readBackupArchive(ByteArrayInputStream(baos.toByteArray()))
        assertNotNull(parsed)
        parsed!!
        assertTrue(parsed.manifest.hasSettings)
        assertTrue(parsed.manifest.hasLayoutAndIcons)
        assertTrue(parsed.manifest.hasWallpaper)
        assertArrayEquals(byteArrayOf(9, 8, 7, 6), parsed.wallpaperBytes)

        var restored = LauncherBackupManager.applySettingsJson(LauncherSettings(), parsed.settingsJson!!)
        restored = LauncherBackupManager.applyLayoutAndIconsJson(restored, parsed.layoutAndIconsJson!!)
        assertEquals(5, restored.coverColumns)
        assertEquals(5, restored.coverDockSlots)
        assertTrue(restored.lockDesktop)
        assertFalse(restored.showLabels)
        assertEquals(DarkThemeOption.DARK, restored.darkTheme)
    }

    @Test
    fun foldDockLayout_arrangeHorizontal_preservesAllItemsWithoutDuplicatesWhenPartiallyFilled() {
        val layout = FoldDockLayout(
            coverIcons = 5,
            dockIcons = 8,
            isMovingHalfLeft = true,
            isSide = false,
        )
        // 6 items in an 8-slot dock (common after pinning a new app to a 5-slot cover dock!)
        val items = listOf("new_pinned", "phone", "messages", "browser", "camera", "extra1")
        val arranged = layout.arrangeHorizontal(items)
        assertEquals(items.size, arranged.size)
        assertEquals(items.toSet(), arranged.toSet())
        // Cover items stay in order on the right, extra item sits on the moving left half
        assertEquals("extra1", arranged.first())
        assertEquals(listOf("new_pinned", "phone", "messages", "browser", "camera"), arranged.drop(1))
    }

    @Test
    fun pinnedWidgetEntry_roundTripsGridSpansAndDecodesLegacyFormats() {
        val entry = PinnedWidgetEntry(
            appWidgetId = 42,
            providerComponent = "com.example/.ClockWidget",
            label = "Clock",
            heightDp = 264,
            paneIndex = 1,
            spanFullWidth = false,
            pageIndex = 2,
            placeAtBottom = true,
            spanCols = 3,
            spanRows = 3,
        )
        val decoded = PinnedWidgetEntry.decode(entry.encode())
        assertNotNull(decoded)
        assertEquals(entry, decoded)

        // Legacy 8-field format still decodes cleanly with sensible default spans
        val legacyDecoded = PinnedWidgetEntry.decode("7|com.a/.W|Weather|180|0|false|1|false")
        assertNotNull(legacyDecoded)
        assertEquals(7, legacyDecoded!!.appWidgetId)
        assertEquals(4, legacyDecoded.spanCols)
        assertEquals(2, legacyDecoded.spanRows)
    }

    @Test
    fun surfaceStyleAndTint_roundTripAndHideAZRailByDefault() {
        assertFalse(LauncherSettings().drawerShowFastScroller)
        SurfaceStyleOption.entries.forEach {
            assertEquals(it, SurfaceStyleOption.fromKey(it.key))
        }
        SurfaceTintOption.entries.forEach {
            assertEquals(it, SurfaceTintOption.fromKey(it.key))
        }

        val styled = LauncherSettings(
            dockSurfaceStyle = SurfaceStyleOption.FROSTED_GLASS,
            dockBackgroundColor = SurfaceTintOption.NAVY,
            dockBackgroundAlpha = 0.72f,
            drawerSurfaceStyle = SurfaceStyleOption.SOLID,
            drawerBackgroundColor = SurfaceTintOption.CHARCOAL,
            drawerBackgroundAlpha = 0.94f,
            pinnedWidgets = listOf(
                PinnedWidgetEntry(99, "com.w/.W", "Calendar", heightDp = 240, spanCols = 2, spanRows = 3),
            ),
        )
        val settingsJson = LauncherBackupManager.encodeSettingsJson(styled)
        val restored = LauncherBackupManager.applySettingsJson(LauncherSettings(), settingsJson)
        assertEquals(SurfaceStyleOption.FROSTED_GLASS, restored.dockSurfaceStyle)
        assertEquals(SurfaceTintOption.NAVY, restored.dockBackgroundColor)
        assertEquals(0.72f, restored.dockBackgroundAlpha, 0.01f)
        assertEquals(SurfaceStyleOption.SOLID, restored.drawerSurfaceStyle)
        assertEquals(SurfaceTintOption.CHARCOAL, restored.drawerBackgroundColor)
        assertEquals(0.94f, restored.drawerBackgroundAlpha, 0.01f)

        val widgetsRestored = LauncherBackupManager.decodeWidgetsJson(
            LauncherBackupManager.encodeWidgetsJson(styled.pinnedWidgets),
        )
        assertEquals(1, widgetsRestored.size)
        assertEquals(2, widgetsRestored[0].spanCols)
        assertEquals(3, widgetsRestored[0].spanRows)
    }

    @Test
    fun hotseatLogic_handlesFixedSlotsAddRemoveSwapAndDisplacement() {
        // Start with 3 apps and 2 empty slots on a 5-slot cover dock
        val initial = listOf("phone", "", "browser", "", "camera", "", "", "")

        // Encode & decode preserves exact empty slot indices
        val decoded = decodeDockSlots(encodeDockSlots(initial))
        assertEquals(initial, decoded)

        // Placing into an empty slot puts it directly there
        val addedEmpty = HotseatLogic.placeInSlot(initial, "mail", targetRank = 1, visibleSlotCount = 5)
        assertEquals("mail", addedEmpty.slots[1])
        assertEquals(null, addedEmpty.displacedPackage)

        // Swapping two items inside the dock
        val swapped = HotseatLogic.placeInSlot(addedEmpty.slots, "phone", targetRank = 4, visibleSlotCount = 5)
        assertEquals("phone", swapped.slots[4])
        assertEquals("camera", swapped.slots[0])

        // Removing clears ONLY that item's slot, preserving every other slot's position
        val removed = HotseatLogic.removeFromSlots(swapped.slots, "browser")
        assertEquals("", removed[2])
        assertEquals("camera", removed[0])
        assertEquals("phone", removed[4])

        // Dropping onto an occupied slot shifts into nearest empty slot without losing any app
        val shifted = HotseatLogic.placeInSlot(removed, "maps", targetRank = 1, visibleSlotCount = 5)
        assertEquals("maps", shifted.slots[1])
        assertEquals("mail", shifted.slots[2])
        assertEquals(null, shifted.displacedPackage)

        // Fixed-slot FoldDockLayout maps all 8 unfolded slots without dropping empty slots
        val foldLayout = FoldDockLayout(coverIcons = 5, dockIcons = 8, isMovingHalfLeft = true)
        val visualSlots = foldLayout.arrangeHorizontalSlots(shifted.slots)
        assertEquals(8, visualSlots.size)
        assertEquals(setOf(0, 1, 2, 3, 4, 5, 6, 7), visualSlots.map { it.first }.toSet())
    }

    @Test
    fun homeAnimationsDepthPopupWidgetAndGestures_roundTripKeysAndBackups() {
        HomeSwipeAnimation.entries.forEach { assertEquals(it, HomeSwipeAnimation.fromKey(it.key)) }
        SwipeUpAction.entries.forEach { assertEquals(it, SwipeUpAction.fromKey(it.key)) }
        SwipeDownAction.entries.forEach { assertEquals(it, SwipeDownAction.fromKey(it.key)) }
        DoubleTapAction.entries.forEach { assertEquals(it, DoubleTapAction.fromKey(it.key)) }
        HomeButtonAction.entries.forEach { assertEquals(it, HomeButtonAction.fromKey(it.key)) }

        val custom = LauncherSettings(
            homeSwipeAnimation = HomeSwipeAnimation.CUBE,
            wallpaperDepthEffect = false,
            wallpaperTopShadow = true,
            wallpaperTopShadowStrength = 0.65f,
            popupShowWallpaper = false,
            popupShowWidgets = true,
            popupShowHomeSettings = true,
            popupShowAppDrawer = true,
            popupShowLockLayout = true,
            popupShowFoldableSettings = true,
            widgetCornerRadiusDp = 14f,
            widgetPaddingDp = 10f,
            widgetShowBackground = true,
            swipeUpAction = SwipeUpAction.SEARCH,
            swipeDownAction = SwipeDownAction.QUICK_SETTINGS,
            doubleTapAction = DoubleTapAction.WALLPAPER,
            homeButtonAction = HomeButtonAction.APP_DRAWER,
            swipeUpAnywhere = false,
            gestureSensitivity = 1.35f,
            taskbarShowAppDrawer = false,
        )
        val encoded = LauncherBackupManager.encodeSettingsJson(custom)
        val restored = LauncherBackupManager.applySettingsJson(LauncherSettings(), encoded)

        assertEquals(HomeSwipeAnimation.CUBE, restored.homeSwipeAnimation)
        assertFalse(restored.wallpaperDepthEffect)
        assertTrue(restored.wallpaperTopShadow)
        assertEquals(0.65f, restored.wallpaperTopShadowStrength, 0.01f)
        assertFalse(restored.popupShowWallpaper)
        assertTrue(restored.popupShowAppDrawer)
        assertTrue(restored.popupShowLockLayout)
        assertTrue(restored.popupShowFoldableSettings)
        assertEquals(14f, restored.widgetCornerRadiusDp, 0.01f)
        assertEquals(10f, restored.widgetPaddingDp, 0.01f)
        assertTrue(restored.widgetShowBackground)
        assertEquals(SwipeUpAction.SEARCH, restored.swipeUpAction)
        assertEquals(SwipeDownAction.QUICK_SETTINGS, restored.swipeDownAction)
        assertEquals(DoubleTapAction.WALLPAPER, restored.doubleTapAction)
        assertEquals(HomeButtonAction.APP_DRAWER, restored.homeButtonAction)
        assertFalse(restored.swipeUpAnywhere)
        assertEquals(1.35f, restored.gestureSensitivity, 0.01f)
        assertFalse(restored.taskbarShowAppDrawer)
    }

    @Test
    fun homeFoldersAndFreeWidgetCoords_roundTripPrefsAndBackupJson() {
        val folder = HomeFolderEntry(
            id = "lc_42",
            title = "Social | Chat",
            pageIndex = 1,
            packages = listOf("com.whatsapp", "com.instagram.android", "com.discord"),
        )
        val decodedFolder = HomeFolderEntry.decode(folder.encode())
        assertNotNull(decodedFolder)
        assertEquals("lc_42", decodedFolder!!.id)
        assertEquals("Social   Chat", decodedFolder.title)
        assertEquals(1, decodedFolder.pageIndex)
        assertEquals(listOf("com.whatsapp", "com.instagram.android", "com.discord"), decodedFolder.packages)

        val freeWidget = PinnedWidgetEntry(
            appWidgetId = 77,
            providerComponent = "com.google.android.deskclock/.ClockWidget",
            label = "Clock",
            heightDp = 176,
            paneIndex = 0,
            pageIndex = 0,
            placeAtBottom = false,
            spanCols = 2,
            spanRows = 2,
            offsetXFraction = 0.62f,
            offsetYFraction = 0.34f,
        )
        val decodedWidget = PinnedWidgetEntry.decode(freeWidget.encode())
        assertNotNull(decodedWidget)
        assertEquals(0.62f, decodedWidget!!.offsetXFraction, 0.01f)
        assertEquals(0.34f, decodedWidget.offsetYFraction, 0.01f)

        // Intermediate empty icon pages (e.g. widget-only page 1) are preserved in prefs and backup JSON
        val sparsePages = listOf(listOf("com.page0"), emptyList(), listOf("com.page2"))
        assertEquals(sparsePages, decodeHomePages(encodeHomePages(sparsePages)))

        val original = LauncherSettings(
            coverHomePages = sparsePages,
            homeFolders = listOf(folder),
            pinnedWidgets = listOf(freeWidget),
        )
        val layoutJson = LauncherBackupManager.encodeLayoutAndIconsJson(original)
        val restoredLayout = LauncherBackupManager.applyLayoutAndIconsJson(LauncherSettings(), layoutJson)
        assertEquals(sparsePages, restoredLayout.coverHomePages)
        assertEquals(1, restoredLayout.homeFolders.size)
        assertEquals("lc_42", restoredLayout.homeFolders[0].id)
        assertEquals(1, restoredLayout.homeFolders[0].pageIndex)
        assertEquals(listOf("com.whatsapp", "com.instagram.android", "com.discord"), restoredLayout.homeFolders[0].packages)

        val restoredWidgets = LauncherBackupManager.decodeWidgetsJson(
            LauncherBackupManager.encodeWidgetsJson(listOf(freeWidget)),
        )
        assertEquals(1, restoredWidgets.size)
        assertEquals(0.62f, restoredWidgets[0].offsetXFraction, 0.01f)
        assertEquals(0.34f, restoredWidgets[0].offsetYFraction, 0.01f)
    }

    @Test
    fun extractPackageFromIntentUri_handlesLawnchairEncodedAndStandardIntents() {
        assertEquals(
            "com.google.android.gm",
            LauncherBackupManager.extractPackageFromIntentUri(
                "#Intent;action=android.intent.action.MAIN;category=android.intent.category.LAUNCHER;component=com.google.android.gm/.ConversationListActivityGmail;end",
            ),
        )
        assertEquals(
            "com.spotify.music",
            LauncherBackupManager.extractPackageFromIntentUri(
                "#Intent;action=android.intent.action.MAIN;component=com.spotify.music%2F.MainActivity;end",
            ),
        )
        assertEquals(
            "com.whatsapp",
            LauncherBackupManager.extractPackageFromIntentUri(
                "#Intent;action=android.intent.action.MAIN;package=com.whatsapp;end",
            ),
        )
    }

    @Test
    fun movePackageToPage_preservesEmptyWidgetPagesAndMovesFolders() {
        // Dropping an app from App Drawer onto Page 2 when Pages 0 & 1 only hold widgets
        val droppedOnPage2 = HomeReorderLogic.movePackageToPage(
            pages = emptyList(),
            draggedPkg = "com.android.chrome",
            targetPage = 2,
            targetPkg = null,
        )
        assertEquals(
            listOf(emptyList(), emptyList(), listOf("com.android.chrome")),
            droppedOnPage2,
        )

        // Removing an app from Page 0 does not collapse Page 2 onto Page 0
        val withPage0 = HomeReorderLogic.movePackageToPage(droppedOnPage2, "com.temp", targetPage = 0, targetPkg = null)
        val afterRemove = HomeReorderLogic.removePackageFromPages(withPage0, "com.temp")
        assertEquals(
            listOf(emptyList(), emptyList(), listOf("com.android.chrome")),
            afterRemove,
        )

        // Moving and reordering folders across home pages
        val f1 = HomeFolderEntry(id = "f1", title = "Frequently", pageIndex = 2, packages = listOf("a"))
        val f2 = HomeFolderEntry(id = "f2", title = "Finances", pageIndex = 2, packages = listOf("b"))
        val movedToPage0 = HomeReorderLogic.moveFolderToPage(listOf(f1, f2), folderId = "f1", targetPage = 0)
        assertEquals(0, movedToPage0.first { it.id == "f1" }.pageIndex)
        assertEquals(2, movedToPage0.first { it.id == "f2" }.pageIndex)

        val reordered = HomeReorderLogic.moveFolderToPage(listOf(f1, f2), folderId = "f2", targetPage = 2, targetFolderId = "f1")
        assertEquals(listOf("f2", "f1"), reordered.map { it.id })
    }

    @Test
    fun isFoldableHardwareAvailable_hidesFoldableUiOnNonFoldableDevices() {
        assertFalse(isFoldableHardwareAvailable(hasHingeFeature = false, hasHingeSensor = false, hasFoldingFeature = false))
        assertTrue(isFoldableHardwareAvailable(hasHingeFeature = true, hasHingeSensor = false, hasFoldingFeature = false))
        assertTrue(isFoldableHardwareAvailable(hasHingeFeature = false, hasHingeSensor = true, hasFoldingFeature = false))
        assertTrue(isFoldableHardwareAvailable(hasHingeFeature = false, hasHingeSensor = false, hasFoldingFeature = true))
    }

    @Test
    fun classifyFoldScreen_keepsZFlip5SinglePaneAndZFold6DualPane() {
        // Samsung Galaxy Z Flip 5 unfolded (tall 22:9 narrow display with FLAT horizontal hinge)
        val zFlip5Flat = classifyFoldScreen(
            screenWidthDp = 384,
            screenHeightDp = 880,
            hasFoldableHardware = true,
            foldingFeatureState = FoldingFeature.State.FLAT,
            foldingFeatureOrientation = FoldingFeature.Orientation.HORIZONTAL,
        )
        assertTrue(zFlip5Flat.isClamshellFlip)
        assertFalse(zFlip5Flat.isLargeScreen)
        assertFalse(zFlip5Flat.supportsBookFoldLayout)
        assertEquals(Posture.FOLDED_COVER, zFlip5Flat.posture)

        // Z Flip 5 rotated landscape (height < 500dp) still never triggers dual-pane tablet mode
        val zFlip5Landscape = classifyFoldScreen(
            screenWidthDp = 880,
            screenHeightDp = 384,
            hasFoldableHardware = true,
            foldingFeatureState = FoldingFeature.State.FLAT,
            foldingFeatureOrientation = FoldingFeature.Orientation.HORIZONTAL,
            seenHorizontalClamshell = true,
        )
        assertTrue(zFlip5Landscape.isClamshellFlip)
        assertFalse(zFlip5Landscape.isLargeScreen)
        assertFalse(zFlip5Landscape.supportsBookFoldLayout)

        // Samsung Galaxy Z Fold 6 unfolded (wide dual-pane square display with VERTICAL hinge)
        val zFold6Unfolded = classifyFoldScreen(
            screenWidthDp = 690,
            screenHeightDp = 720,
            hasFoldableHardware = true,
            foldingFeatureState = FoldingFeature.State.FLAT,
            foldingFeatureOrientation = FoldingFeature.Orientation.VERTICAL,
        )
        assertFalse(zFold6Unfolded.isClamshellFlip)
        assertTrue(zFold6Unfolded.isLargeScreen)
        assertTrue(zFold6Unfolded.supportsBookFoldLayout)
        assertEquals(Posture.UNFOLDED_TABLET, zFold6Unfolded.posture)

        // Samsung Galaxy Z Fold 6 cover screen (folded)
        val zFold6Cover = classifyFoldScreen(
            screenWidthDp = 344,
            screenHeightDp = 836,
            hasFoldableHardware = true,
            foldingFeatureState = null,
            foldingFeatureOrientation = null,
        )
        assertFalse(zFold6Cover.isLargeScreen)
        assertTrue(zFold6Cover.supportsBookFoldLayout)
        assertEquals(Posture.FOLDED_COVER, zFold6Cover.posture)

        // Non-foldable candybar phone (portrait and landscape)
        val candybarLandscape = classifyFoldScreen(
            screenWidthDp = 915,
            screenHeightDp = 411,
            hasFoldableHardware = false,
            foldingFeatureState = null,
            foldingFeatureOrientation = null,
        )
        assertFalse(candybarLandscape.isDeviceFoldable)
        assertFalse(candybarLandscape.isLargeScreen)
        assertFalse(candybarLandscape.supportsBookFoldLayout)
    }

    @Test
    fun folderPopupModeAndCustomAppIcons_roundTripPrefsAndBackupJson() {
        assertEquals(FolderPopupMode.PAGINATED, LauncherSettings().folderPopupMode)
        FolderPopupMode.entries.forEach {
            assertEquals(it, FolderPopupMode.fromKey(it.key))
        }
        assertEquals(FolderPopupMode.PAGINATED, FolderPopupMode.fromKey("unknown_mode"))

        val labels = mapOf(
            "com.google.android.gm" to "Mail",
            "com.spotify.music" to "Music Hub",
        )
        val icons = mapOf(
            "com.google.android.gm" to "com.pack.delta|ic_mail_alt",
            "com.spotify.music" to "com.pack.candycons|spotify_dark",
        )
        assertEquals(labels, decodeStringMap(encodeStringMap(labels)))
        assertEquals(icons, decodeStringMap(encodeStringMap(icons)))
        assertEquals(emptyMap<String, String>(), decodeStringMap(encodeStringMap(emptyMap())))

        val customized = LauncherSettings(
            folderPopupMode = FolderPopupMode.SCROLLING,
            customAppLabels = labels,
            customAppIcons = icons,
        )
        val settingsJson = LauncherBackupManager.encodeSettingsJson(customized)
        val layoutJson = LauncherBackupManager.encodeLayoutAndIconsJson(customized)

        var restored = LauncherBackupManager.applySettingsJson(LauncherSettings(), settingsJson)
        restored = LauncherBackupManager.applyLayoutAndIconsJson(restored, layoutJson)

        assertEquals(FolderPopupMode.SCROLLING, restored.folderPopupMode)
        assertEquals(labels, restored.customAppLabels)
        assertEquals(icons, restored.customAppIcons)
    }

    @Test
    fun folderPopupAppOpenAnimationsAndWidgetGridSnap_workCleanly() {
        FolderOpenAnimation.entries.forEach { assertEquals(it, FolderOpenAnimation.fromKey(it.key)) }
        DrawerTransitionAnimation.entries.forEach { assertEquals(it, DrawerTransitionAnimation.fromKey(it.key)) }
        PopupMenuAnimation.entries.forEach { assertEquals(it, PopupMenuAnimation.fromKey(it.key)) }
        AppOpenAnimation.entries.forEach { assertEquals(it, AppOpenAnimation.fromKey(it.key)) }

        val custom = LauncherSettings(
            folderOpenAnimation = FolderOpenAnimation.ONE_UI_MORPH_ICON,
            drawerTransitionAnimation = DrawerTransitionAnimation.SUPERNOVA_DEPTH_ZOOM,
            taskbarDrawerTransitionAnimation = DrawerTransitionAnimation.M3_EXPRESSIVE_SPRING,
            unfoldedDrawerPagesRows = 4,
            popupMenuAnimation = PopupMenuAnimation.GLIDE_REVEAL,
            appOpenAnimation = AppOpenAnimation.ONE_UI_SPRING_ZOOM,
        )
        val restored = LauncherBackupManager.applySettingsJson(
            LauncherSettings(),
            LauncherBackupManager.encodeSettingsJson(custom),
        )
        assertEquals(FolderOpenAnimation.ONE_UI_MORPH_ICON, restored.folderOpenAnimation)
        assertEquals(DrawerTransitionAnimation.SUPERNOVA_DEPTH_ZOOM, restored.drawerTransitionAnimation)
        assertEquals(DrawerTransitionAnimation.M3_EXPRESSIVE_SPRING, restored.taskbarDrawerTransitionAnimation)
        assertEquals(4, restored.unfoldedDrawerPagesRows)
        assertEquals(PopupMenuAnimation.GLIDE_REVEAL, restored.popupMenuAnimation)
        assertEquals(AppOpenAnimation.ONE_UI_SPRING_ZOOM, restored.appOpenAnimation)

        // 2x2 widget on a 4x5 grid has valid column slots 0, 1, 2 (fractions 0.0, 0.5, 1.0)
        // and valid row slots 0, 1, 2, 3 (fractions 0.0, 0.333, 0.666, 1.0)
        val (snapX, snapY) = HomeReorderLogic.snapWidgetFractionsToGrid(
            rawXFraction = 0.41f,
            rawYFraction = 0.62f,
            spanCols = 2,
            spanRows = 2,
            maxCols = 4,
            maxRows = 5,
        )
        assertEquals(0.5f, snapX, 0.01f)
        assertEquals(2f / 3f, snapY, 0.01f)

        // Full-width 4x2 widget always snaps horizontally to 0.0
        val (fullX, fullY) = HomeReorderLogic.snapWidgetFractionsToGrid(
            rawXFraction = 0.85f,
            rawYFraction = 0.05f,
            spanCols = 4,
            spanRows = 2,
            maxCols = 4,
            maxRows = 5,
        )
        assertEquals(0f, fullX, 0.001f)
        assertEquals(0f, fullY, 0.001f)
    }

    @Test
    fun persistentTaskbar_visibilityAndDeduplicatedRecentsLogic() {
        TaskbarDisplayMode.entries.forEach { assertEquals(it, TaskbarDisplayMode.fromKey(it.key)) }

        // Never shows on Home screen or when disabled
        assertFalse(
            TaskbarRecentsResolver.shouldShowTaskbarOverlay(
                enabled = true,
                isLauncherForeground = true,
                enableOnOuterScreen = true,
                isLargeScreen = true,
            ),
        )
        assertFalse(
            TaskbarRecentsResolver.shouldShowTaskbarOverlay(
                enabled = false,
                isLauncherForeground = false,
                enableOnOuterScreen = true,
                isLargeScreen = true,
            ),
        )
        // Outer screen is strictly hidden unless "Enable in the outer screen" is ticked ON
        assertFalse(
            TaskbarRecentsResolver.shouldShowTaskbarOverlay(
                enabled = true,
                isLauncherForeground = false,
                enableOnOuterScreen = false,
                isLargeScreen = false,
            ),
        )
        assertTrue(
            TaskbarRecentsResolver.shouldShowTaskbarOverlay(
                enabled = true,
                isLauncherForeground = false,
                enableOnOuterScreen = true,
                isLargeScreen = false,
            ),
        )
        // Never shows on Lock Screen / Keyguard even when unfolded and not on Home
        assertFalse(
            TaskbarRecentsResolver.shouldShowTaskbarOverlay(
                enabled = true,
                isLauncherForeground = false,
                enableOnOuterScreen = true,
                isLargeScreen = true,
                isKeyguardLocked = true,
            ),
        )
        // Large unfolded inner screen shows cleanly even when outer-screen toggle is OFF
        assertTrue(
            TaskbarRecentsResolver.shouldShowTaskbarOverlay(
                enabled = true,
                isLauncherForeground = false,
                enableOnOuterScreen = false,
                isLargeScreen = true,
                isKeyguardLocked = false,
            ),
        )
        // Non-foldable phones show taskbar across apps even when outer-screen toggle is OFF and screen is normal size
        assertTrue(
            TaskbarRecentsResolver.shouldShowTaskbarOverlay(
                enabled = true,
                isLauncherForeground = false,
                enableOnOuterScreen = false,
                isLargeScreen = false,
                isKeyguardLocked = false,
                isFoldableDevice = false,
            ),
        )
        // Non-foldable phones still hide taskbar on Home screen and Lock Screen
        assertFalse(
            TaskbarRecentsResolver.shouldShowTaskbarOverlay(
                enabled = true,
                isLauncherForeground = true,
                enableOnOuterScreen = false,
                isLargeScreen = false,
                isKeyguardLocked = false,
                isFoldableDevice = false,
            ),
        )
        assertFalse(
            TaskbarRecentsResolver.shouldShowTaskbarOverlay(
                enabled = true,
                isLauncherForeground = false,
                enableOnOuterScreen = false,
                isLargeScreen = false,
                isKeyguardLocked = true,
                isFoldableDevice = false,
            ),
        )

        // Physical panel classifier distinguishes Fold 6 outer cover (968x2376) from inner (1856x2160)
        // even if custom Developer Options DPI inflates widthDp on the outer screen!
        assertFalse(
            TaskbarRecentsResolver.classifyLargeScreen(
                widthDp = 600,
                heightDp = 1472,
                physicalWidthPx = 968,
                physicalHeightPx = 2376,
            ),
        )
        assertTrue(
            TaskbarRecentsResolver.classifyLargeScreen(
                widthDp = 690,
                heightDp = 800,
                physicalWidthPx = 1856,
                physicalHeightPx = 2160,
            ),
        )

        // Conservative cross-check: if EITHER maximumWindowMetrics OR Display.Mode reports the
        // narrow Z Fold outer cover screen during a fold switch, classify as outer screen (false)
        // so the floating taskbar never leaks onto the cover display.
        assertFalse(
            TaskbarRecentsResolver.classifyLargeScreenConservative(
                windowWidthPx = 968,
                windowHeightPx = 2376,
                density = 2.625f,
                modeWidthPx = 1856,
                modeHeightPx = 2160,
            ),
        )
        assertFalse(
            TaskbarRecentsResolver.classifyLargeScreenConservative(
                windowWidthPx = 1856,
                windowHeightPx = 2160,
                density = 2.625f,
                modeWidthPx = 968,
                modeHeightPx = 2376,
            ),
        )
        assertTrue(
            TaskbarRecentsResolver.classifyLargeScreenConservative(
                windowWidthPx = 1856,
                windowHeightPx = 2160,
                density = 2.625f,
                modeWidthPx = 1856,
                modeHeightPx = 2160,
            ),
        )

        // Dock + Recents resolution deduplicates dock apps, excludes self & hidden apps, and falls back smoothly
        val resolved = TaskbarRecentsResolver.resolveTaskbarApps(
            pinnedDockPackages = listOf("com.phone", "", "com.msg", "com.hidden"),
            usageRecentPackages = listOf("com.rafyvitto.MotoFoldcher", "com.settings", "com.msg", "com.youtube"),
            launcherRecentPackages = listOf("com.spotify", "com.youtube", "com.maps"),
            installedPackageSet = setOf("com.phone", "com.msg", "com.hidden", "com.settings", "com.youtube", "com.spotify", "com.maps"),
            hiddenPackages = setOf("com.hidden"),
            selfPackageName = "com.rafyvitto.MotoFoldcher",
            showDockApps = true,
            maxDockCount = 5,
            maxRecentCount = 3,
        )
        assertEquals(listOf("com.phone", "com.msg"), resolved.dockPackages)
        assertEquals(listOf("com.settings", "com.youtube", "com.spotify"), resolved.recentPackages)
    }

    @Test
    fun independentLayout_isolatesCoverAndUnfoldedAppsFoldersAndWidgets() {
        val coverWidget = PinnedWidgetEntry(
            appWidgetId = 10,
            providerComponent = "com.example/.CoverClock",
            label = "Cover Clock",
            pageIndex = 0,
            isUnfolded = false,
        )
        val innerWidget = PinnedWidgetEntry(
            appWidgetId = 20,
            providerComponent = "com.example/.InnerCal",
            label = "Inner Calendar",
            pageIndex = 0,
            isUnfolded = true,
        )
        val coverFolder = HomeFolderEntry(
            id = "f_social",
            title = "Social",
            pageIndex = 0,
            packages = listOf("com.a", "com.b"),
            isUnfolded = false,
        )
        val base = LauncherSettings(
            homeLayout = FoldHomeLayout.PAGES,
            coverHomePages = listOf(listOf("com.cover1", "com.cover2")),
            unfoldedHomePages = emptyList(),
            homeFolders = listOf(coverFolder),
            pinnedWidgets = listOf(coverWidget, innerWidget),
        )

        // Switching to INDEPENDENT snapshots unfolded pages and clones cover folders cleanly
        val independent = base.withHomeLayout(FoldHomeLayout.INDEPENDENT)
        assertEquals(FoldHomeLayout.INDEPENDENT, independent.homeLayout)
        assertEquals(listOf(listOf("com.cover1", "com.cover2")), independent.unfoldedHomePages)
        assertEquals(1, independent.foldersForScreen(isLargeScreen = false).size)
        assertEquals(1, independent.foldersForScreen(isLargeScreen = true).size)
        assertNotEquals(
            independent.foldersForScreen(false).first().id,
            independent.foldersForScreen(true).first().id,
        )

        // Modifying cover pages, folders, or widgets never leaks onto the unfolded screen
        val mutatedCover = independent.copy(
            coverHomePages = listOf(listOf("com.cover_only")),
            homeFolders = independent.homeFolders.map {
                if (!it.isUnfolded) it.copy(title = "Edited Cover") else it
            },
            pinnedWidgets = independent.pinnedWidgets + PinnedWidgetEntry(
                appWidgetId = 11,
                providerComponent = "com.example/.CoverWeather",
                label = "Cover Weather",
                pageIndex = 1,
                isUnfolded = false,
            ),
        )
        assertEquals(listOf(listOf("com.cover1", "com.cover2")), mutatedCover.unfoldedHomePages)
        assertEquals("Edited Cover", mutatedCover.foldersForScreen(false).first().title)
        assertEquals("Social", mutatedCover.foldersForScreen(true).first().title)
        assertEquals(listOf(10, 11), mutatedCover.widgetsForScreen(false).map { it.appWidgetId })
        assertEquals(listOf(20), mutatedCover.widgetsForScreen(true).map { it.appWidgetId })

        // Switching back to a shared mode (PAGES / EXPAND / MIRROR) renders cover items on both screens
        val sharedPages = mutatedCover.withHomeLayout(FoldHomeLayout.PAGES)
        assertEquals(listOf(10, 11), sharedPages.widgetsForScreen(false).map { it.appWidgetId })
        assertEquals(listOf(10, 11), sharedPages.widgetsForScreen(true).map { it.appWidgetId })
        assertEquals(listOf("Edited Cover"), sharedPages.foldersForScreen(false).map { it.title })
        assertEquals(listOf("Edited Cover"), sharedPages.foldersForScreen(true).map { it.title })

        // Prefs & Backup round-trip isUnfolded for both widgets and folders (and legacy strings default to false)
        assertEquals(innerWidget, PinnedWidgetEntry.decode(innerWidget.encode()))
        assertFalse(PinnedWidgetEntry.decode("5|com.a/.W|Legacy|180|0|false|0|false|4|2|0.0|-1.0")!!.isUnfolded)
        val innerFolder = independent.foldersForScreen(true).first()
        assertEquals(innerFolder, HomeFolderEntry.decode(innerFolder.encode()))
        assertFalse(HomeFolderEntry.decode("legacy_f|Legacy|0|com.a,com.b")!!.isUnfolded)

        val restoredLayout = LauncherBackupManager.applyLayoutAndIconsJson(
            LauncherSettings(),
            LauncherBackupManager.encodeLayoutAndIconsJson(independent),
        )
        assertEquals(1, restoredLayout.homeFolders.count { !it.isUnfolded })
        assertEquals(1, restoredLayout.homeFolders.count { it.isUnfolded })

        val restoredWidgets = LauncherBackupManager.decodeWidgetsJson(
            LauncherBackupManager.encodeWidgetsJson(listOf(coverWidget, innerWidget)),
        )
        assertFalse(restoredWidgets.first { it.appWidgetId == 10 }.isUnfolded)
        assertTrue(restoredWidgets.first { it.appWidgetId == 20 }.isUnfolded)

        // Independent mode also isolates cover vs unfolded dock slots
        val withDock = independent.copy(
            dockPackages = listOf("com.cover_dock", "", "", "", "", "", "", ""),
            unfoldedDockPackages = listOf("com.inner_dock", "", "", "", "", "", "", ""),
        )
        assertEquals("com.cover_dock", withDock.dockSlotsForScreen(isLargeScreen = false).first())
        assertEquals("com.inner_dock", withDock.dockSlotsForScreen(isLargeScreen = true).first())
        assertEquals("com.cover_dock", withDock.withHomeLayout(FoldHomeLayout.PAGES).dockSlotsForScreen(isLargeScreen = true).first())
    }

    @Test
    fun classifyFoldScreen_andTaskbarInnerHomeLockscreenRules_handleCustomDpiAndLockScreens() {
        // Galaxy Z Fold 6 outer cover screen (968x2376) with custom Developer Options DPI (>= 600dp)
        // MUST stay FOLDED_COVER (isLargeScreen = false) so Independent edits never write into unfolded state!
        val coverCustomDpi = classifyFoldScreen(
            screenWidthDp = 620,
            screenHeightDp = 1520,
            hasFoldableHardware = true,
            foldingFeatureState = null,
            foldingFeatureOrientation = null,
            physicalWidthPx = 968,
            physicalHeightPx = 2376,
        )
        assertFalse(coverCustomDpi.isLargeScreen)
        assertEquals(Posture.FOLDED_COVER, coverCustomDpi.posture)

        // Galaxy Z Fold 6 inner screen (1856x2160) with Samsung Screen Zoom (< 600dp width)
        // MUST stay UNFOLDED_TABLET (isLargeScreen = true) so Independent & foldable layouts apply!
        val innerZoomed = classifyFoldScreen(
            screenWidthDp = 560,
            screenHeightDp = 652,
            hasFoldableHardware = true,
            foldingFeatureState = FoldingFeature.State.FLAT,
            foldingFeatureOrientation = FoldingFeature.Orientation.VERTICAL,
            physicalWidthPx = 1856,
            physicalHeightPx = 2160,
        )
        assertTrue(innerZoomed.isLargeScreen)
        assertEquals(Posture.UNFOLDED_TABLET, innerZoomed.posture)

        // Inner home screen hides taskbar by default
        assertFalse(
            TaskbarRecentsResolver.shouldShowTaskbarOverlay(
                enabled = true,
                isLauncherForeground = true,
                enableOnOuterScreen = false,
                isLargeScreen = true,
                isKeyguardLocked = false,
                showOnInnerHomeScreen = false,
            ),
        )
        // Inner home screen shows taskbar ONLY when user enables "Show on inner home screen"
        assertTrue(
            TaskbarRecentsResolver.shouldShowTaskbarOverlay(
                enabled = true,
                isLauncherForeground = true,
                enableOnOuterScreen = false,
                isLargeScreen = true,
                isKeyguardLocked = false,
                showOnInnerHomeScreen = true,
            ),
        )
        // Outer home screen NEVER shows taskbar even if both toggles are enabled
        assertFalse(
            TaskbarRecentsResolver.shouldShowTaskbarOverlay(
                enabled = true,
                isLauncherForeground = true,
                enableOnOuterScreen = true,
                isLargeScreen = false,
                isKeyguardLocked = false,
                showOnInnerHomeScreen = true,
            ),
        )
        // Both outer and inner Lock Screens NEVER show taskbar regardless of toggles
        assertFalse(
            TaskbarRecentsResolver.shouldShowTaskbarOverlay(
                enabled = true,
                isLauncherForeground = false,
                enableOnOuterScreen = true,
                isLargeScreen = false,
                isKeyguardLocked = true,
                showOnInnerHomeScreen = true,
            ),
        )
        assertFalse(
            TaskbarRecentsResolver.shouldShowTaskbarOverlay(
                enabled = true,
                isLauncherForeground = true,
                enableOnOuterScreen = true,
                isLargeScreen = true,
                isKeyguardLocked = true,
                showOnInnerHomeScreen = true,
            ),
        )

        // Frosted Glass launcher design, widget spacing, and low drawer opacity round-trip cleanly
        LauncherStyle.entries.forEach { assertEquals(it, LauncherStyle.fromKey(it.key)) }
        val frostedBackup = LauncherBackupManager.applySettingsJson(
            LauncherSettings(),
            LauncherBackupManager.encodeSettingsJson(
                LauncherSettings(
                    launcherStyle = LauncherStyle.FROSTED_GLASS,
                    drawerBackgroundAlpha = 0.18f,
                    widgetPaddingDp = 12f,
                    widgetSpacingDp = 18f,
                ),
            ),
        )
        assertEquals(LauncherStyle.FROSTED_GLASS, frostedBackup.launcherStyle)
        assertEquals(0.18f, frostedBackup.drawerBackgroundAlpha, 0.01f)
        assertEquals(12f, frostedBackup.widgetPaddingDp, 0.01f)
        assertEquals(18f, frostedBackup.widgetSpacingDp, 0.01f)
    }

    @Test
    fun liquidGlassAndMaterial3FrostedEngines_computeClampedOpticsAndFallbacks() {
        // Flat phone (gravity < dead zone) falls back to QWEA0 30°/210° default light vector
        val (defX, defY) = LiquidLightMath.remapToScreenLight(0.1f, 0.1f, Surface.ROTATION_0)
        assertEquals(LiquidLightVector.DEFAULT_X, defX, 0.001f)
        assertEquals(LiquidLightVector.DEFAULT_Y, defY, 0.001f)

        // Tilted right in portrait produces normalized left-to-right light vector
        val (tiltX, tiltY) = LiquidLightMath.remapToScreenLight(-6.0f, 8.0f, Surface.ROTATION_0)
        assertEquals(1f, kotlin.math.hypot(tiltX, tiltY), 0.001f)
        assertTrue(tiltX > 0f)
        assertTrue(tiltY > 0f)

        // Rotation 90 remaps sensor axes cleanly onto unit circle
        val (rotX, rotY) = LiquidLightMath.remapToScreenLight(0f, 9.8f, Surface.ROTATION_90)
        assertEquals(1f, kotlin.math.hypot(rotX, rotY), 0.001f)
        assertTrue(rotX > 0.9f)

        // Low-pass smoother always stays normalized
        val smoothed = LiquidLightMath.smoothAndNormalize(0.866f, 0.5f, -0.5f, 0.866f)
        assertEquals(1f, kotlin.math.hypot(smoothed.x, smoothed.y), 0.001f)

        // Refraction clamping
        assertEquals(0f, LiquidLightMath.clampRefractionStrength(-0.4f), 0.001f)
        assertEquals(1f, LiquidLightMath.clampRefractionStrength(2.5f), 0.001f)

        // Material 3 Frosted blur radius & AOSP-capped quantized window blur-behind
        assertEquals(FrostedGlassMath.MIN_HAZE_BLUR_DP, FrostedGlassMath.computeBlurRadiusDp(0f), 0.01f)
        assertEquals(FrostedGlassMath.MAX_HAZE_BLUR_DP, FrostedGlassMath.computeBlurRadiusDp(1f), 0.01f)
        assertEquals(0, FrostedGlassMath.computeWindowBlurBehindPx(0f, 0.8f))
        val fullBlur = FrostedGlassMath.computeWindowBlurBehindPx(1f, 1f, maxRadiusPx = 120)
        assertTrue(fullBlur in 1..FrostedGlassMath.MAX_WINDOW_BLUR_BEHIND_PX)
        assertEquals(0, fullBlur % 4)

        // Frosted wallpaper Gaussian blur: radius scales with strength, and blurring a hard
        // black/white split produces a smooth gradient while preserving overall brightness.
        val softRadius = FrostedGlassMath.computeWallpaperBlurRadiusPx(0f)
        val strongRadius = FrostedGlassMath.computeWallpaperBlurRadiusPx(1f)
        assertTrue(strongRadius > softRadius)
        val bw = 32
        val bh = 8
        val px = IntArray(bw * bh) { i -> if (i % bw < bw / 2) 0xFF000000.toInt() else 0xFFFFFFFF.toInt() }
        val beforeSum = px.sumOf { it and 0xFF }
        FrostedGlassMath.gaussianBlurPixels(px, bw, bh, radius = 3)
        val midLeft = px[bw / 2 - 1] and 0xFF
        val midRight = px[bw / 2] and 0xFF
        assertTrue(midLeft in 1..254)
        assertTrue(midRight in 1..254)
        assertTrue(midRight >= midLeft)
        val afterSum = px.sumOf { it and 0xFF }
        assertTrue(kotlin.math.abs(afterSum - beforeSum) < beforeSum * 0.05)
        // Vibrancy boost lifts highlights but never overflows channels
        val boosted = FrostedGlassMath.boostFrostVibrancy(0xFF808080.toInt())
        assertTrue((boosted and 0xFF) > 0x80)
        assertEquals(0xFF, (FrostedGlassMath.boostFrostVibrancy(0xFFFFFFFF.toInt()) and 0xFF))

        // Cross-window blur respects both systemBlurEnabled and reduceTransparency, while
        // in-app Liquid Glass / Material 3 Frosted stay active on OEMs where isCrossWindowBlurEnabled=false
        // unless the user explicitly enables Reduce Transparency.
        assertFalse(FrostedGlassMath.shouldUseOpaqueFallback(systemBlurEnabled = true, reduceTransparency = false))
        assertTrue(FrostedGlassMath.shouldUseOpaqueFallback(systemBlurEnabled = false, reduceTransparency = false))
        assertTrue(FrostedGlassMath.shouldUseOpaqueFallback(systemBlurEnabled = true, reduceTransparency = true))
        assertTrue(FrostedGlassMath.shouldRenderInAppGlass(reduceTransparency = false))
        assertFalse(FrostedGlassMath.shouldRenderInAppGlass(reduceTransparency = true))

        // Liquid Glass & Material 3 Frosted preferences (including SurfaceStyleOption & SearchBarLook) round-trip
        SurfaceStyleOption.entries.forEach { assertEquals(it, SurfaceStyleOption.fromKey(it.key)) }
        SearchBarLook.entries.forEach { assertEquals(it, SearchBarLook.fromKey(it.key)) }

        // Switching Launcher Design System resets stale Dock/Drawer overrides and syncs Search Bar look
        val staleOverrides = LauncherSettings(
            launcherStyle = LauncherStyle.FROSTED_GLASS,
            dockSurfaceStyle = SurfaceStyleOption.FROSTED_GLASS,
            drawerSurfaceStyle = SurfaceStyleOption.SOLID,
            searchBarLook = SearchBarLook.DEFAULT_GOOGLE,
            showDockBackground = false,
        )
        val switchedToLiquid = staleOverrides.withLauncherStyle(LauncherStyle.LIQUID_GLASS)
        assertEquals(LauncherStyle.LIQUID_GLASS, switchedToLiquid.launcherStyle)
        assertEquals(SurfaceStyleOption.MATCH_THEME, switchedToLiquid.dockSurfaceStyle)
        assertEquals(SurfaceStyleOption.MATCH_THEME, switchedToLiquid.drawerSurfaceStyle)
        assertEquals(SearchBarLook.LIQUID_GLASS, switchedToLiquid.searchBarLook)
        assertEquals(SearchBarCornerStyle.GLASS, switchedToLiquid.searchBarCornerStyle)
        assertTrue(switchedToLiquid.showDockBackground)

        val switchedToFrosted = switchedToLiquid.withLauncherStyle(LauncherStyle.FROSTED_GLASS)
        assertEquals(LauncherStyle.FROSTED_GLASS, switchedToFrosted.launcherStyle)
        assertEquals(SearchBarLook.FROSTED_GLASS, switchedToFrosted.searchBarLook)
        assertEquals(SurfaceStyleOption.MATCH_THEME, switchedToFrosted.dockSurfaceStyle)
        assertEquals(SurfaceTintOption.THEME_SURFACE, switchedToFrosted.dockBackgroundColor)
        assertEquals(SurfaceStyleOption.MATCH_THEME, switchedToFrosted.drawerSurfaceStyle)
        assertEquals(SurfaceTintOption.THEME_SURFACE, switchedToFrosted.drawerBackgroundColor)

        val switchedToExpressive = switchedToFrosted
            .copy(
                dockBackgroundColor = SurfaceTintOption.NAVY,
                drawerBackgroundColor = SurfaceTintOption.CHARCOAL,
                searchBarLook = SearchBarLook.DEFAULT_GOOGLE,
                showDockBackground = false,
            )
            .withLauncherStyle(LauncherStyle.EXPRESSIVE)
        assertEquals(LauncherStyle.EXPRESSIVE, switchedToExpressive.launcherStyle)
        assertEquals(SearchBarLook.MATERIAL_YOU, switchedToExpressive.searchBarLook)
        assertEquals(SearchBarCornerStyle.PILL, switchedToExpressive.searchBarCornerStyle)
        assertTrue(switchedToExpressive.showDockBackground)
        assertEquals(SurfaceStyleOption.MATCH_THEME, switchedToExpressive.dockSurfaceStyle)
        assertEquals(SurfaceTintOption.THEME_SURFACE, switchedToExpressive.dockBackgroundColor)
        assertEquals(SurfaceStyleOption.MATCH_THEME, switchedToExpressive.drawerSurfaceStyle)
        assertEquals(SurfaceTintOption.THEME_SURFACE, switchedToExpressive.drawerBackgroundColor)
        assertTrue(switchedToExpressive.drawerBackgroundAlpha >= 0.90f)

        val switchedToLite = switchedToExpressive.withLauncherStyle(LauncherStyle.LITE)
        assertEquals(LauncherStyle.LITE, switchedToLite.launcherStyle)
        assertEquals(SearchBarLook.MATERIAL_YOU, switchedToLite.searchBarLook)
        assertEquals(SearchBarCornerStyle.ROUNDED, switchedToLite.searchBarCornerStyle)
        assertTrue(switchedToLite.showDockBackground)
        assertTrue(switchedToLite.dockBackgroundAlpha >= 0.95f)
        assertTrue(switchedToLite.drawerBackgroundAlpha >= 0.95f)

        val customGlass = LauncherSettings(
            launcherStyle = LauncherStyle.LIQUID_GLASS,
            dockSurfaceStyle = SurfaceStyleOption.LIQUID_GLASS,
            drawerSurfaceStyle = SurfaceStyleOption.LIQUID_GLASS,
            searchBarLook = SearchBarLook.LIQUID_GLASS,
            glassBlurStrength = 0.85f,
            liquidSensorLighting = false,
            liquidRefractionStrength = 0.90f,
            frostedReduceTransparency = true,
        )
        val restored = LauncherBackupManager.applySettingsJson(
            LauncherSettings(),
            LauncherBackupManager.encodeSettingsJson(customGlass),
        )
        assertEquals(LauncherStyle.LIQUID_GLASS, restored.launcherStyle)
        assertEquals(SurfaceStyleOption.LIQUID_GLASS, restored.dockSurfaceStyle)
        assertEquals(SurfaceStyleOption.LIQUID_GLASS, restored.drawerSurfaceStyle)
        assertEquals(SearchBarLook.LIQUID_GLASS, restored.searchBarLook)
        assertEquals(0.85f, restored.glassBlurStrength, 0.01f)
        assertFalse(restored.liquidSensorLighting)
        assertEquals(0.90f, restored.liquidRefractionStrength, 0.01f)
        assertTrue(restored.frostedReduceTransparency)
    }

    @Test
    fun widgetProviderMatcher_resolvesAcrossDevicesAndNormalizesNonFoldableRestores() {
        val installed = listOf(
            WidgetProviderCandidate(
                packageName = "com.google.android.googlequicksearchbox",
                className = "com.google.android.apps.gsa.staticplugins.searchwidget.SearchWidgetProvider",
                label = "Search",
            ),
            WidgetProviderCandidate(
                packageName = "com.google.android.deskclock",
                className = "com.android.alarmclock.DigitalAppWidgetProvider",
                label = "Digital Clock",
            ),
            WidgetProviderCandidate(
                packageName = "com.spotify.music",
                className = "com.spotify.mobile.android.spotlets.widget.SpotifyWidgetV2",
                label = "Spotify",
            ),
        )

        // Tier 1: exact short-form component name expansion
        val exact = WidgetProviderMatcher.matchProvider(
            desiredProvider = "com.google.android.googlequicksearchbox/com.google.android.apps.gsa.staticplugins.searchwidget.SearchWidgetProvider",
            desiredLabel = "Search",
            candidates = installed,
        )
        assertEquals("com.google.android.googlequicksearchbox", exact?.packageName)

        // Tier 2: refactored subpackage with same simple class name
        val refactored = WidgetProviderMatcher.matchProvider(
            desiredProvider = "com.google.android.deskclock/.legacy.DigitalAppWidgetProvider",
            desiredLabel = "Clock",
            candidates = installed,
        )
        assertEquals("com.android.alarmclock.DigitalAppWidgetProvider", refactored?.className)

        // Tier 3: same package renamed class with single widget provider
        val renamedSingle = WidgetProviderMatcher.matchProvider(
            desiredProvider = "com.spotify.music/.OldSpotifyWidget",
            desiredLabel = "Spotify",
            candidates = installed,
        )
        assertEquals("com.spotify.mobile.android.spotlets.widget.SpotifyWidgetV2", renamedSingle?.className)

        // Uninstalled app returns null cleanly
        assertNull(
            WidgetProviderMatcher.matchProvider(
                desiredProvider = "com.uninstalled.app/.Widget",
                desiredLabel = "Missing",
                candidates = installed,
            ),
        )

        // Restoring a Fold 6 backup with unfolded-only widgets/folders onto a non-foldable phone
        // (Galaxy S20 / OnePlus 13R) promotes them to isUnfolded = false so they render on Home!
        val unfoldedOnlyWidgets = listOf(
            PinnedWidgetEntry(1, "com.spotify.music/.SpotifyWidgetV2", "Spotify", isUnfolded = true),
            PinnedWidgetEntry(2, "com.google.android.deskclock/.DigitalAppWidgetProvider", "Clock", isUnfolded = true),
        )
        val normalizedOnCandybar = WidgetProviderMatcher.normalizeWidgetsForDevice(
            widgets = unfoldedOnlyWidgets,
            isFoldable = false,
        )
        assertEquals(2, normalizedOnCandybar.size)
        assertTrue(normalizedOnCandybar.all { !it.isUnfolded })

        // On a foldable device, isUnfolded flags are preserved intact
        val preservedOnFoldable = WidgetProviderMatcher.normalizeWidgetsForDevice(
            widgets = unfoldedOnlyWidgets,
            isFoldable = true,
        )
        assertTrue(preservedOnFoldable.all { it.isUnfolded })

        val unfoldedOnlyFolders = listOf(
            HomeFolderEntry("f1", "Media", pageIndex = 0, packages = listOf("com.spotify.music"), isUnfolded = true),
        )
        val normalizedFolders = WidgetProviderMatcher.normalizeFoldersForDevice(
            folders = unfoldedOnlyFolders,
            isFoldable = false,
        )
        assertEquals(1, normalizedFolders.size)
        assertFalse(normalizedFolders.first().isUnfolded)
    }

    @Test
    fun widgetBoundsMath_computesTightSymmetricalGlassFrameForNonSquareAndFullWidgets() {
        // 1. Compact non-square scalloped clock centered vertically inside a tall 180x260dp cell
        val w = 64
        val h = 96
        val cx = 32f
        val cy = 48f
        val baseR = 22f
        val scalloped = ByteArray(w * h)
        for (y in 0 until h) {
            for (x in 0 until w) {
                val dx = x - cx
                val dy = y - cy
                val dist = kotlin.math.hypot(dx, dy)
                val angle = kotlin.math.atan2(dy.toDouble(), dx.toDouble())
                val r = baseR + 2.5f * kotlin.math.cos(12.0 * angle).toFloat()
                if (dist <= r) {
                    scalloped[y * w + x] = 255.toByte()
                }
            }
        }
        val bounds = WidgetBoundsMath.extractContentBounds(scalloped, w, h)
        assertTrue(bounds.hasContent)
        assertTrue(bounds.topFrac > 0.20f)
        assertTrue(bounds.bottomFrac < 0.80f)

        val tightFrame = WidgetBoundsMath.computeTightCardFrameDp(
            bounds = bounds,
            cellWidthDp = 180f,
            cellHeightDp = 260f,
            cushionDp = 7f,
            maxBleedXDp = 4f,
            maxBleedYDp = 4f,
        )
        // Frame tightly hugs the compact clock height instead of stretching across the full 260dp cell!
        assertTrue("Expected tight height < 190dp, got ${tightFrame.heightDp}", tightFrame.heightDp < 190f)
        assertTrue("Expected nearly square clock frame", kotlin.math.abs(tightFrame.widthDp - tightFrame.heightDp) < 20f)
        assertTrue(tightFrame.topDp > 30f)

        // 2. Full-bleed rectangular widget (like Calendar) gets symmetrical cushion bleed clamped safely
        val fullBounds = WidgetContentBounds(hasContent = true, 0f, 0f, 1f, 1f)
        val fullFrame = WidgetBoundsMath.computeTightCardFrameDp(
            bounds = fullBounds,
            cellWidthDp = 340f,
            cellHeightDp = 300f,
            cushionDp = 7f,
            maxBleedXDp = 4f,
            maxBleedYDp = 4f,
        )
        assertEquals(-4f, fullFrame.leftDp, 0.01f)
        assertEquals(-4f, fullFrame.topDp, 0.01f)
        assertEquals(348f, fullFrame.widthDp, 0.01f)
        assertEquals(308f, fullFrame.heightDp, 0.01f)

        // 3. Empty / unrendered widget returns hasContent = false
        val emptyBounds = WidgetBoundsMath.extractContentBounds(ByteArray(w * h), w, h)
        assertFalse(emptyBounds.hasContent)
    }

    @Test
    fun m3ExpressiveMotionAndShapeMath_followOfficialSpecTokens() {
        // Canonical 6-spring MotionScheme.expressive() constants (ExpressiveMotion.swift & DESIGN.md)
        assertEquals(0.8f, M3ExpressiveMotion.DEFAULT_SPATIAL_DAMPING, 0.001f)
        assertEquals(380f, M3ExpressiveMotion.DEFAULT_SPATIAL_STIFFNESS, 0.01f)
        assertEquals(0.6f, M3ExpressiveMotion.FAST_SPATIAL_DAMPING, 0.001f)
        assertEquals(800f, M3ExpressiveMotion.FAST_SPATIAL_STIFFNESS, 0.01f)
        assertEquals(0.8f, M3ExpressiveMotion.SLOW_SPATIAL_DAMPING, 0.001f)
        assertEquals(200f, M3ExpressiveMotion.SLOW_SPATIAL_STIFFNESS, 0.01f)
        assertEquals(1.0f, M3ExpressiveMotion.DEFAULT_EFFECTS_DAMPING, 0.001f)
        assertEquals(1600f, M3ExpressiveMotion.DEFAULT_EFFECTS_STIFFNESS, 0.01f)
        assertEquals(1.0f, M3ExpressiveMotion.FAST_EFFECTS_DAMPING, 0.001f)
        assertEquals(3800f, M3ExpressiveMotion.FAST_EFFECTS_STIFFNESS, 0.01f)
        assertEquals(1.0f, M3ExpressiveMotion.SLOW_EFFECTS_DAMPING, 0.001f)
        assertEquals(800f, M3ExpressiveMotion.SLOW_EFFECTS_STIFFNESS, 0.01f)

        // Segmented menu shape math (ExpressiveMenuShapes.swift)
        val firstMenu = ExpressiveShapeMath.menuItemCorners(index = 0, count = 3, isSelected = false)
        assertEquals(12f, firstMenu.topDp, 0.01f)
        assertEquals(4f, firstMenu.bottomDp, 0.01f)
        val midMenu = ExpressiveShapeMath.menuItemCorners(index = 1, count = 3, isSelected = false)
        assertEquals(4f, midMenu.topDp, 0.01f)
        assertEquals(4f, midMenu.bottomDp, 0.01f)
        val lastMenu = ExpressiveShapeMath.menuItemCorners(index = 2, count = 3, isSelected = false)
        assertEquals(4f, lastMenu.topDp, 0.01f)
        assertEquals(12f, lastMenu.bottomDp, 0.01f)
        val selectedMid = ExpressiveShapeMath.menuItemCorners(index = 1, count = 3, isSelected = true)
        assertEquals(12f, selectedMid.topDp, 0.01f)
        assertEquals(12f, selectedMid.bottomDp, 0.01f)

        // Connected Button Group corners (ExpressiveConnectedButtonGroup.swift & DESIGN.md)
        val restingMid = ExpressiveShapeMath.connectedButtonCorners(1, 3, heightDp = 44f, checked = false, pressed = false)
        assertEquals(8f, restingMid.startDp, 0.01f)
        assertEquals(8f, restingMid.endDp, 0.01f)
        val pressedMid = ExpressiveShapeMath.connectedButtonCorners(1, 3, heightDp = 44f, checked = false, pressed = true)
        assertEquals(4f, pressedMid.startDp, 0.01f)
        assertEquals(4f, pressedMid.endDp, 0.01f)
        val checkedMid = ExpressiveShapeMath.connectedButtonCorners(1, 3, heightDp = 44f, checked = true, pressed = false)
        assertEquals(22f, checkedMid.startDp, 0.01f)
        assertEquals(22f, checkedMid.endDp, 0.01f)
    }

    @Test
    fun foldOpeningAnimation_neverStartsOnOuterScreenOrWhileLocked() {
        // Folding shut / unlocking on outer screen after previously using inner screen
        assertFalse(
            shouldStartFoldOpeningAnimation(
                previousLargeScreen = true,
                isLargeScreen = false,
                isReplay = false,
                isLifecycleStarted = true,
                isKeyguardLocked = false,
            ),
        )
        // Unlocking directly on outer screen
        assertFalse(
            shouldStartFoldOpeningAnimation(
                previousLargeScreen = false,
                isLargeScreen = false,
                isReplay = false,
                isLifecycleStarted = true,
                isKeyguardLocked = false,
            ),
        )
        // Explicit replay must still never run on outer cover screen
        assertFalse(
            shouldStartFoldOpeningAnimation(
                previousLargeScreen = false,
                isLargeScreen = false,
                isReplay = true,
                isLifecycleStarted = true,
                isKeyguardLocked = false,
            ),
        )
        // First composition on inner screen must not animate
        assertFalse(
            shouldStartFoldOpeningAnimation(
                previousLargeScreen = null,
                isLargeScreen = true,
                isReplay = false,
                isLifecycleStarted = true,
                isKeyguardLocked = false,
            ),
        )
        // Background/stopped or lockscreen-covered unfold must not queue a frozen animation
        assertFalse(
            shouldStartFoldOpeningAnimation(
                previousLargeScreen = false,
                isLargeScreen = true,
                isReplay = false,
                isLifecycleStarted = false,
                isKeyguardLocked = false,
            ),
        )
        assertFalse(
            shouldStartFoldOpeningAnimation(
                previousLargeScreen = false,
                isLargeScreen = true,
                isReplay = false,
                isLifecycleStarted = true,
                isKeyguardLocked = true,
            ),
        )
        // Unlocking while already unfolded on inner screen must not replay opening animation
        assertFalse(
            shouldStartFoldOpeningAnimation(
                previousLargeScreen = true,
                isLargeScreen = true,
                isReplay = false,
                isLifecycleStarted = true,
                isKeyguardLocked = false,
            ),
        )
        // Genuine foreground unfold from outer -> inner screen DOES play
        assertTrue(
            shouldStartFoldOpeningAnimation(
                previousLargeScreen = false,
                isLargeScreen = true,
                isReplay = false,
                isLifecycleStarted = true,
                isKeyguardLocked = false,
            ),
        )
        // Explicit "Try it" replay on inner screen DOES play
        assertTrue(
            shouldStartFoldOpeningAnimation(
                previousLargeScreen = true,
                isLargeScreen = true,
                isReplay = true,
                isLifecycleStarted = true,
                isKeyguardLocked = false,
            ),
        )
    }

    @Test
    fun liquidLightSensor_throttlesAndIdlesWhenStill() {
        // First sample (NaN previous) always counts as motion
        assertTrue(LiquidLightMath.hasSignificantRawMotion(Float.NaN, Float.NaN, 0.2f, 5.0f, isIdle = false))

        // Tiny resting hand micro-tremor is ignored in both active and idle states
        assertFalse(LiquidLightMath.hasSignificantRawMotion(0.2f, 5.0f, 0.24f, 5.03f, isIdle = false))
        assertFalse(LiquidLightMath.hasSignificantRawMotion(0.2f, 5.0f, 0.30f, 5.08f, isIdle = true))

        // Intentional tilt wakes sensor out of idle mode
        assertTrue(LiquidLightMath.hasSignificantRawMotion(0.2f, 5.0f, 0.48f, 5.05f, isIdle = true))

        // Sub-threshold vector jitter does not trigger GPU redraws
        val cur = LiquidLightVector(0.866f, 0.500f)
        assertFalse(LiquidLightMath.shouldEmitVectorUpdate(cur, LiquidLightVector(0.870f, 0.493f)))
        assertTrue(LiquidLightMath.shouldEmitVectorUpdate(cur, LiquidLightVector(0.840f, 0.542f)))

        // Enters idle only after STILL_TIMEOUT_MS and convergence near target
        assertFalse(
            LiquidLightMath.shouldEnterIdle(
                nowMs = 1_500L,
                lastMotionMs = 1_000L,
                current = cur,
                targetX = cur.x,
                targetY = cur.y,
            ),
        )
        assertFalse(
            LiquidLightMath.shouldEnterIdle(
                nowMs = 3_000L,
                lastMotionMs = 1_000L,
                current = cur,
                targetX = 0.0f,
                targetY = 1.0f,
            ),
        )
        assertTrue(
            LiquidLightMath.shouldEnterIdle(
                nowMs = 3_000L,
                lastMotionMs = 1_000L,
                current = cur,
                targetX = 0.868f,
                targetY = 0.497f,
            ),
        )
    }

    @Test
    fun welcomeShowcaseCatalog_adaptsFoldableVsStandardPhoneFeatures() {
        val foldableFeatures = WelcomeFeatureShowcaseCatalog.buildFeatures(isFoldableDevice = true)
        val phoneFeatures = WelcomeFeatureShowcaseCatalog.buildFeatures(isFoldableDevice = false)
        assertEquals(6, foldableFeatures.size)
        assertEquals(6, phoneFeatures.size)
        assertEquals("Foldable", foldableFeatures[1].chipLabel)
        assertEquals("Widgets", phoneFeatures[1].chipLabel)
        assertTrue(foldableFeatures.all { it.highlights.isNotEmpty() && it.title.isNotBlank() })
        assertTrue(phoneFeatures.all { it.highlights.isNotEmpty() && it.title.isNotBlank() })
    }

    @Test
    fun auroraExpressiveDesignSystem_roundTripsThemeTokensAndBackup() {
        assertEquals(LauncherStyle.AURORA_EXPRESSIVE, LauncherStyle.fromKey("aurora_expressive"))

        val auroraSpec = com.rafyvitto.MotoFoldcher.ui.theme.LauncherThemes.of(LauncherStyle.AURORA_EXPRESSIVE)
        assertTrue(auroraSpec.aurora)
        assertFalse(auroraSpec.glass)
        assertFalse(auroraSpec.frosted)
        assertTrue(auroraSpec.accentChrome)

        val settings = LauncherSettings()
            .withLauncherStyle(LauncherStyle.AURORA_EXPRESSIVE)
            .copy(auroraRimGlow = 0.92f)
        assertEquals(LauncherStyle.AURORA_EXPRESSIVE, settings.launcherStyle)
        assertEquals(SearchBarLook.MATERIAL_YOU, settings.searchBarLook)
        assertEquals(SearchBarCornerStyle.PILL, settings.searchBarCornerStyle)
        assertEquals(0.88f, settings.dockBackgroundAlpha, 0.001f)
        assertEquals(0.94f, settings.drawerBackgroundAlpha, 0.001f)

        val json = LauncherBackupManager.encodeSettingsJson(settings)
        val restored = LauncherBackupManager.applySettingsJson(LauncherSettings(), json)
        assertEquals(LauncherStyle.AURORA_EXPRESSIVE, restored.launcherStyle)
        assertEquals(0.92f, restored.auroraRimGlow, 0.001f)
    }
}
