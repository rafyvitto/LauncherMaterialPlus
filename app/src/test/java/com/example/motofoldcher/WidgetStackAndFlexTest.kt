package com.rafyvitto.MotoFoldcher

import androidx.window.layout.FoldingFeature
import com.rafyvitto.MotoFoldcher.fold.PinnedWidgetEntry
import com.rafyvitto.MotoFoldcher.fold.WidgetStackLogic
import com.rafyvitto.MotoFoldcher.fold.computeHingeSplitFraction
import com.rafyvitto.MotoFoldcher.fold.isTabletopStandByPosture
import com.rafyvitto.MotoFoldcher.ui.fold.FlexStandByMath
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test
import java.util.Calendar
import java.util.Locale

class WidgetStackAndFlexTest {

    private fun widget(
        id: Int,
        label: String = "Widget $id",
        pageIndex: Int = 0,
        paneIndex: Int = 0,
        isUnfolded: Boolean = false,
        x: Float = 0.1f,
        y: Float = 0.15f,
        spanCols: Int = 4,
        spanRows: Int = 2,
        heightDp: Int = 180,
        stackId: String = "",
        stackOrder: Int = 0,
    ) = PinnedWidgetEntry(
        appWidgetId = id,
        providerComponent = "com.example/Widget$id",
        label = label,
        heightDp = heightDp,
        paneIndex = paneIndex,
        pageIndex = pageIndex,
        spanCols = spanCols,
        spanRows = spanRows,
        offsetXFraction = x,
        offsetYFraction = y,
        isUnfolded = isUnfolded,
        stackId = stackId,
        stackOrder = stackOrder,
    )

    @Test
    fun groupWidgetsIntoSlots_collapsesSharedStackIdAndOrdersByStackOrder() {
        val w1 = widget(1, stackId = "stk_a", stackOrder = 1)
        val w2 = widget(2)
        val w3 = widget(3, stackId = "stk_a", stackOrder = 0)
        val slots = WidgetStackLogic.groupWidgetsIntoSlots(listOf(w1, w2, w3))

        assertEquals(2, slots.size)
        assertTrue(slots[0].isStack)
        assertEquals("stk_a", slots[0].stackId)
        assertEquals(listOf(3, 1), slots[0].widgets.map { it.appWidgetId })
        assertEquals(3, slots[0].anchor.appWidgetId)

        assertFalse(slots[1].isStack)
        assertEquals(listOf(2), slots[1].widgets.map { it.appWidgetId })
    }

    @Test
    fun stackWidgetOnto_mergesStandaloneWidgetsAndSyncsTargetGeometry() {
        val target = widget(10, pageIndex = 1, paneIndex = 1, isUnfolded = true, x = 0.25f, y = 0.30f, spanCols = 3, spanRows = 3, heightDp = 240)
        val dragged = widget(20, pageIndex = 0, paneIndex = 0, isUnfolded = false, x = 0.7f, y = 0.8f, spanCols = 2, spanRows = 1, heightDp = 120)

        val stacked = WidgetStackLogic.stackWidgetOnto(listOf(target, dragged), draggedWidgetId = 20, targetWidgetId = 10)
        val slots = WidgetStackLogic.groupWidgetsIntoSlots(stacked)

        assertEquals(1, slots.size)
        assertTrue(slots.first().isStack)
        assertEquals(listOf(10, 20), slots.first().widgets.map { it.appWidgetId })

        val moved = stacked.first { it.appWidgetId == 20 }
        assertEquals(target.pageIndex, moved.pageIndex)
        assertEquals(target.paneIndex, moved.paneIndex)
        assertEquals(target.isUnfolded, moved.isUnfolded)
        assertEquals(target.offsetXFraction, moved.offsetXFraction, 0.0001f)
        assertEquals(target.offsetYFraction, moved.offsetYFraction, 0.0001f)
        assertEquals(target.spanCols, moved.spanCols)
        assertEquals(target.spanRows, moved.spanRows)
        assertEquals(target.heightDp, moved.heightDp)
        assertEquals(1, moved.stackOrder)
    }

    @Test
    fun stackWidgetOnto_respectsMaxWidgetsPerStackCap() {
        val list = (1..WidgetStackLogic.MAX_WIDGETS_PER_STACK).map { idx ->
            widget(idx, stackId = "stk_full", stackOrder = idx - 1)
        } + widget(99)

        val afterOverflow = WidgetStackLogic.stackWidgetOnto(list, draggedWidgetId = 99, targetWidgetId = 1)
        assertEquals("", afterOverflow.first { it.appWidgetId == 99 }.stackId)
        assertEquals(
            WidgetStackLogic.MAX_WIDGETS_PER_STACK,
            afterOverflow.count { it.stackId == "stk_full" },
        )
    }

    @Test
    fun addWidgetToStackOf_appendsNewWidgetIntoAnchorsStack() {
        val anchor = widget(1, x = 0.2f, y = 0.4f)
        val fresh = widget(2, x = 0.8f, y = 0.8f)

        val updated = WidgetStackLogic.addWidgetToStackOf(listOf(anchor), anchorWidgetId = 1, newEntry = fresh)
        val slots = WidgetStackLogic.groupWidgetsIntoSlots(updated)

        assertEquals(1, slots.size)
        assertEquals(listOf(1, 2), slots.first().widgets.map { it.appWidgetId })
        assertEquals(0.2f, updated.first { it.appWidgetId == 2 }.offsetXFraction, 0.0001f)
    }

    @Test
    fun unstackWidget_detachesMemberAndDissolvesSingleLeftover() {
        val a = widget(1, y = 0.2f, stackId = "stk_1", stackOrder = 0)
        val b = widget(2, y = 0.2f, stackId = "stk_1", stackOrder = 1)

        val after = WidgetStackLogic.unstackWidget(listOf(a, b), widgetId = 2)
        val aAfter = after.first { it.appWidgetId == 1 }
        val bAfter = after.first { it.appWidgetId == 2 }

        assertEquals("", aAfter.stackId)
        assertEquals(0, aAfter.stackOrder)
        assertEquals("", bAfter.stackId)
        assertEquals(0, bAfter.stackOrder)
        assertTrue(bAfter.offsetYFraction > aAfter.offsetYFraction)
    }

    @Test
    fun removeWidget_renormalizesOrDissolvesRemainingStack() {
        val list = listOf(
            widget(1, stackId = "stk_1", stackOrder = 0),
            widget(2, stackId = "stk_1", stackOrder = 1),
            widget(3, stackId = "stk_1", stackOrder = 2),
        )
        val afterFirstRemove = WidgetStackLogic.removeWidget(list, widgetId = 2)
        assertEquals(listOf(0, 1), afterFirstRemove.map { it.stackOrder })
        assertTrue(afterFirstRemove.all { it.stackId == "stk_1" })

        val afterSecondRemove = WidgetStackLogic.removeWidget(afterFirstRemove, widgetId = 1)
        assertEquals(1, afterSecondRemove.size)
        assertEquals(3, afterSecondRemove.first().appWidgetId)
        assertEquals("", afterSecondRemove.first().stackId)
        assertEquals(0, afterSecondRemove.first().stackOrder)
    }

    @Test
    fun reorderInStack_movesElementAndReindexesOrders() {
        val list = listOf(
            widget(1, stackId = "stk_1", stackOrder = 0),
            widget(2, stackId = "stk_1", stackOrder = 1),
            widget(3, stackId = "stk_1", stackOrder = 2),
        )
        val reordered = WidgetStackLogic.reorderInStack(list, stackId = "stk_1", fromIndex = 2, toIndex = 0)
        val orderedIds = WidgetStackLogic.groupWidgetsIntoSlots(reordered).first().widgets.map { it.appWidgetId }
        assertEquals(listOf(3, 1, 2), orderedIds)
    }

    @Test
    fun updateWidgetOrStack_movesEntireStackInLockstep() {
        val list = listOf(
            widget(1, x = 0.1f, y = 0.1f, stackId = "stk_1", stackOrder = 0),
            widget(2, x = 0.1f, y = 0.1f, stackId = "stk_1", stackOrder = 1),
            widget(3, x = 0.5f, y = 0.5f),
        )
        val moved = WidgetStackLogic.updateWidgetOrStack(list, widgetId = 2) {
            it.copy(offsetXFraction = 0.35f, offsetYFraction = 0.45f, pageIndex = 2)
        }
        assertEquals(0.35f, moved.first { it.appWidgetId == 1 }.offsetXFraction, 0.0001f)
        assertEquals(0.35f, moved.first { it.appWidgetId == 2 }.offsetXFraction, 0.0001f)
        assertEquals(2, moved.first { it.appWidgetId == 1 }.pageIndex)
        assertEquals(0.5f, moved.first { it.appWidgetId == 3 }.offsetXFraction, 0.0001f)
        assertEquals(0, moved.first { it.appWidgetId == 3 }.pageIndex)
    }

    @Test
    fun findStackDropTargetWidgetId_detectsOverlapAndSkipsInvalidTargets() {
        val target = widget(1, pageIndex = 0, paneIndex = 0, isUnfolded = false, x = 0.2f, y = 0.3f)
        val dragged = widget(2, pageIndex = 0, paneIndex = 0, isUnfolded = false, x = 0.8f, y = 0.8f)
        val otherPage = widget(3, pageIndex = 1, paneIndex = 0, isUnfolded = false, x = 0.2f, y = 0.3f)

        val hit = WidgetStackLogic.findStackDropTargetWidgetId(
            allWidgets = listOf(target, dragged, otherPage),
            draggedWidgetId = 2,
            targetPage = 0,
            targetPane = 0,
            isUnfolded = false,
            dropXFraction = 0.25f,
            dropYFraction = 0.34f,
        )
        assertEquals(1, hit)

        val miss = WidgetStackLogic.findStackDropTargetWidgetId(
            allWidgets = listOf(target, dragged, otherPage),
            draggedWidgetId = 2,
            targetPage = 0,
            targetPane = 0,
            isUnfolded = false,
            dropXFraction = 0.8f,
            dropYFraction = 0.8f,
        )
        assertNull(miss)
    }

    @Test
    fun pinnedWidgetEntry_encodeDecodeRoundTripAndLegacyBackwardCompatibility() {
        val stacked = widget(42, label = "Weather", stackId = "stk_42", stackOrder = 3)
        val decoded = PinnedWidgetEntry.decode(stacked.encode())
        assertNotNull(decoded)
        assertEquals(42, decoded!!.appWidgetId)
        assertEquals("stk_42", decoded.stackId)
        assertEquals(3, decoded.stackOrder)

        // Legacy 13-field entry (pre-stackable widgets) should decode cleanly with empty stackId
        val legacy = "7|com.app/Clock|Clock|180|0|false|0|false|4|2|0.1|0.2|false"
        val decodedLegacy = PinnedWidgetEntry.decode(legacy)
        assertNotNull(decodedLegacy)
        assertEquals(7, decodedLegacy!!.appWidgetId)
        assertEquals("", decodedLegacy.stackId)
        assertEquals(0, decodedLegacy.stackOrder)
    }

    @Test
    fun isTabletopStandByPosture_onlyActiveForHalfOpenedHorizontalHinge() {
        assertTrue(
            isTabletopStandByPosture(
                foldingFeatureState = FoldingFeature.State.HALF_OPENED,
                foldingFeatureOrientation = FoldingFeature.Orientation.HORIZONTAL,
            ),
        )
        assertFalse(
            isTabletopStandByPosture(
                foldingFeatureState = FoldingFeature.State.HALF_OPENED,
                foldingFeatureOrientation = FoldingFeature.Orientation.VERTICAL,
            ),
        )
        assertFalse(
            isTabletopStandByPosture(
                foldingFeatureState = FoldingFeature.State.FLAT,
                foldingFeatureOrientation = FoldingFeature.Orientation.HORIZONTAL,
            ),
        )
        assertFalse(isTabletopStandByPosture(null, null))
    }

    @Test
    fun computeHingeSplitFraction_normalizesAndClamps() {
        assertEquals(0.5f, computeHingeSplitFraction(1000f, 2000f), 0.0001f)
        assertEquals(0.35f, computeHingeSplitFraction(100f, 2000f), 0.0001f)
        assertEquals(0.65f, computeHingeSplitFraction(1900f, 2000f), 0.0001f)
        assertEquals(0.5f, computeHingeSplitFraction(0f, 2000f), 0.0001f)
        assertEquals(0.5f, computeHingeSplitFraction(500f, 0f), 0.0001f)
    }

    @Test
    fun flexStandByMath_formatsClockDateAlarmAndMediaPackages() {
        val cal = Calendar.getInstance().apply {
            set(Calendar.YEAR, 2026)
            set(Calendar.MONTH, Calendar.DECEMBER)
            set(Calendar.DAY_OF_MONTH, 30)
            set(Calendar.HOUR_OF_DAY, 21)
            set(Calendar.MINUTE, 5)
            set(Calendar.SECOND, 9)
            set(Calendar.MILLISECOND, 0)
        }
        val ts = cal.timeInMillis

        assertEquals("21:05", FlexStandByMath.formatClock(ts, is24Hour = true, showSeconds = false, locale = Locale.US))
        assertEquals("21:05:09", FlexStandByMath.formatClock(ts, is24Hour = true, showSeconds = true, locale = Locale.US))
        assertEquals("9:05", FlexStandByMath.formatClock(ts, is24Hour = false, showSeconds = false, locale = Locale.US))
        assertEquals("9:05:09", FlexStandByMath.formatClock(ts, is24Hour = false, showSeconds = true, locale = Locale.US))
        assertEquals("WED, DEC 30", FlexStandByMath.formatDatePill(ts, locale = Locale.US))
        assertEquals("Wed 21:05", FlexStandByMath.formatAlarmTime(ts, is24Hour = true, locale = Locale.US))

        assertTrue(FlexStandByMath.isLikelyMediaPackage("com.spotify.music"))
        assertTrue(FlexStandByMath.isLikelyMediaPackage("com.example.myradio"))
        assertFalse(FlexStandByMath.isLikelyMediaPackage("com.android.settings"))
    }

    @Test
    fun flexMediaSelection_prioritizesPlayingThenPausedWithTitle() {
        val paused = com.rafyvitto.MotoFoldcher.fold.FlexMediaSelection.SessionCandidate(
            isPlayingOrBuffering = false,
            hasTitle = true,
            isPaused = true,
        )
        val playing = com.rafyvitto.MotoFoldcher.fold.FlexMediaSelection.SessionCandidate(
            isPlayingOrBuffering = true,
            hasTitle = true,
            isPaused = false,
        )
        assertEquals(1, com.rafyvitto.MotoFoldcher.fold.FlexMediaSelection.pickBestIndex(listOf(paused, playing)))
        assertEquals(0, com.rafyvitto.MotoFoldcher.fold.FlexMediaSelection.pickBestIndex(listOf(paused)))
        assertEquals(-1, com.rafyvitto.MotoFoldcher.fold.FlexMediaSelection.pickBestIndex(emptyList()))

        assertEquals(
            "Daft Punk • Spotify",
            com.rafyvitto.MotoFoldcher.fold.FlexMediaSelection.formatSubtitle("Daft Punk", "Discovery", "Spotify"),
        )
        assertEquals(
            "Discovery • YouTube Music",
            com.rafyvitto.MotoFoldcher.fold.FlexMediaSelection.formatSubtitle("", "Discovery", "YouTube Music"),
        )
    }

    @Test
    fun mergeFlexMediaState_fallsBackCleanlyFromSessionToNotificationToAudioActive() {
        val notif = com.rafyvitto.MotoFoldcher.notifications.MediaNotificationSnapshot(
            packageName = "com.spotify.music",
            appLabel = "Spotify",
            title = "Midnight Aurora",
            subtitle = "Synthwave Collective",
            postTime = 100L,
        )
        val fromNotif = com.rafyvitto.MotoFoldcher.fold.mergeFlexMediaState(
            session = null,
            notification = notif,
            audioManagerPlaying = true,
            hasAccess = true,
        )
        assertEquals("Midnight Aurora", fromNotif.title)
        assertTrue(fromNotif.isPlaying)
        assertTrue(fromNotif.hasActiveSession)

        val audioOnly = com.rafyvitto.MotoFoldcher.fold.mergeFlexMediaState(
            session = null,
            notification = null,
            audioManagerPlaying = true,
            hasAccess = false,
        )
        assertEquals("", audioOnly.title)
        assertTrue(audioOnly.isPlaying)
        assertFalse(audioOnly.hasNotificationAccess)
    }

    @Test
    fun flexStandByCardsMath_formatsTemperatureWeatherCodesAndEvents() {
        assertTrue(com.rafyvitto.MotoFoldcher.fold.FlexStandByCardsMath.prefersFahrenheit(Locale.US))
        assertFalse(com.rafyvitto.MotoFoldcher.fold.FlexStandByCardsMath.prefersFahrenheit(Locale.GERMANY))

        assertEquals("72°", com.rafyvitto.MotoFoldcher.fold.FlexStandByCardsMath.formatTemperature(22.2, useFahrenheit = true))
        assertEquals("22°", com.rafyvitto.MotoFoldcher.fold.FlexStandByCardsMath.formatTemperature(22.2, useFahrenheit = false))

        assertEquals(
            "Rain" to com.rafyvitto.MotoFoldcher.fold.WeatherGlyph.RAIN,
            com.rafyvitto.MotoFoldcher.fold.FlexStandByCardsMath.describeWmoCode(61),
        )
        assertEquals(
            com.rafyvitto.MotoFoldcher.fold.WeatherGlyph.STORM,
            com.rafyvitto.MotoFoldcher.fold.FlexStandByCardsMath.glyphFromConditionText("Scattered Thunderstorms"),
        )

        val cal = Calendar.getInstance().apply {
            set(Calendar.YEAR, 2026)
            set(Calendar.MONTH, Calendar.DECEMBER)
            set(Calendar.DAY_OF_MONTH, 30)
            set(Calendar.HOUR_OF_DAY, 14)
            set(Calendar.MINUTE, 30)
            set(Calendar.SECOND, 0)
            set(Calendar.MILLISECOND, 0)
        }
        assertEquals(
            "All day",
            com.rafyvitto.MotoFoldcher.fold.FlexStandByCardsMath.formatEventStart(
                startMs = cal.timeInMillis,
                allDay = true,
                is24Hour = false,
                nowMs = cal.timeInMillis,
                locale = Locale.US,
            ),
        )
        assertEquals(
            "2:30 PM",
            com.rafyvitto.MotoFoldcher.fold.FlexStandByCardsMath.formatEventStart(
                startMs = cal.timeInMillis,
                allDay = false,
                is24Hour = false,
                nowMs = cal.timeInMillis,
                locale = Locale.US,
            ),
        )
    }

    @Test
    fun widgetStackCarouselMath_flipsCardsIn3DStackWithDepthShadow() {
        val center = com.rafyvitto.MotoFoldcher.ui.fold.WidgetStackCarouselMath.compute(0f)
        assertEquals(1f, center.scale, 0.0001f)
        assertEquals(1f, center.alpha, 0.0001f)
        assertEquals(0f, center.rotationX, 0.0001f)
        assertEquals(0f, center.translationYFraction, 0.0001f)
        assertEquals(0f, center.shadowAlpha, 0.0001f)
        assertEquals(20f, center.zIndex, 0.0001f)

        val leavingTop = com.rafyvitto.MotoFoldcher.ui.fold.WidgetStackCarouselMath.compute(0.6f)
        assertTrue(leavingTop.scale < 0.9f)
        assertTrue(leavingTop.rotationX < -30f)
        assertTrue(leavingTop.translationYFraction > 0.25f)
        assertTrue(leavingTop.shadowAlpha > 0.1f)
        assertTrue(leavingTop.zIndex < center.zIndex)

        // Incoming card midway through 3D flip swings forward with strong positive rotationX
        val risingMid = com.rafyvitto.MotoFoldcher.ui.fold.WidgetStackCarouselMath.compute(-0.5f)
        assertTrue(risingMid.scale < 1f)
        assertTrue(risingMid.rotationX > 40f)
        assertTrue(risingMid.translationYFraction < -0.4f)
        assertTrue(risingMid.shadowAlpha > 0.05f)

        // Resting stacked card behind active front card (-1f) peeks neatly below and behind
        val peekingCard1 = com.rafyvitto.MotoFoldcher.ui.fold.WidgetStackCarouselMath.compute(-1f)
        val peekingCard2 = com.rafyvitto.MotoFoldcher.ui.fold.WidgetStackCarouselMath.compute(-2f)
        assertTrue(peekingCard1.scale < center.scale)
        assertTrue(peekingCard2.scale < peekingCard1.scale)
        assertTrue(peekingCard2.zIndex < peekingCard1.zIndex)
        assertTrue(peekingCard1.alpha > peekingCard2.alpha)

        val reduced = com.rafyvitto.MotoFoldcher.ui.fold.WidgetStackCarouselMath.compute(0.6f, reducedMotion = true)
        assertEquals(0f, reduced.rotationX, 0.0001f)
        assertEquals(0f, reduced.translationYFraction, 0.0001f)
        assertEquals(0f, reduced.shadowAlpha, 0.0001f)
    }

    @Test
    fun foldateClockMathAndStandByEnums_roundTripCleanly() {
        assertEquals(listOf("Twelve", "o’clock"), com.rafyvitto.MotoFoldcher.ui.fold.FoldateClockMath.timeInWords(0, 0))
        assertEquals(listOf("Nine", "oh five"), com.rafyvitto.MotoFoldcher.ui.fold.FoldateClockMath.timeInWords(9, 5))
        assertEquals(listOf("Nine", "forty", "one"), com.rafyvitto.MotoFoldcher.ui.fold.FoldateClockMath.timeInWords(21, 41))
        assertEquals(listOf("Three", "fifteen"), com.rafyvitto.MotoFoldcher.ui.fold.FoldateClockMath.timeInWords(15, 15))

        assertEquals(
            com.rafyvitto.MotoFoldcher.fold.FlexStandByMode.SIMPLE,
            com.rafyvitto.MotoFoldcher.fold.FlexStandByMode.fromKey("unknown"),
        )
        assertEquals(
            com.rafyvitto.MotoFoldcher.fold.FlexStandByMode.ANIMATED,
            com.rafyvitto.MotoFoldcher.fold.FlexStandByMode.fromKey("animated"),
        )
        assertEquals(9, com.rafyvitto.MotoFoldcher.fold.FlexStandByScene.entries.size)
        assertEquals(
            com.rafyvitto.MotoFoldcher.fold.FlexStandByScene.FIREFLIES,
            com.rafyvitto.MotoFoldcher.fold.FlexStandByScene.fromKey("fireflies"),
        )
        assertEquals(8, com.rafyvitto.MotoFoldcher.fold.FlexStandByClockStyle.entries.size)
        assertEquals(
            com.rafyvitto.MotoFoldcher.fold.FlexStandByClockStyle.FLIP,
            com.rafyvitto.MotoFoldcher.fold.FlexStandByClockStyle.fromKey("flip"),
        )
    }

    @Test
    fun phoneStandByOrientationMath_detectsSidewaysLandscapeAndTriggerConditions() {
        val math = com.rafyvitto.MotoFoldcher.fold.PhoneStandByOrientationMath
        // Both landscape-right (~90°) and landscape-left (~270°) qualify
        assertTrue(math.isSidewaysLandscape(90))
        assertTrue(math.isSidewaysLandscape(70))
        assertTrue(math.isSidewaysLandscape(110))
        assertTrue(math.isSidewaysLandscape(270))
        assertTrue(math.isSidewaysLandscape(250))
        assertTrue(math.isSidewaysLandscape(290))

        // Upright, upside-down, diagonal, and flat (-1 / ORIENTATION_UNKNOWN) do not qualify
        assertFalse(math.isSidewaysLandscape(0))
        assertFalse(math.isSidewaysLandscape(30))
        assertFalse(math.isSidewaysLandscape(180))
        assertFalse(math.isSidewaysLandscape(355))
        assertFalse(math.isSidewaysLandscape(-1))

        // Upright portrait dismissal window
        assertTrue(math.isUprightPortrait(0))
        assertTrue(math.isUprightPortrait(25))
        assertTrue(math.isUprightPortrait(340))
        assertFalse(math.isUprightPortrait(90))
        assertFalse(math.isUprightPortrait(270))
        assertFalse(math.isUprightPortrait(-1))

        // Auto-trigger decision gating
        assertTrue(
            math.shouldAutoTriggerPhoneStandBy(
                standByEnabled = true,
                autoChargingLandscape = true,
                isCharging = true,
                isSidewaysSteady = true,
                isTabletopPosture = false,
                dismissedForSession = false,
            ),
        )
        assertFalse(
            math.shouldAutoTriggerPhoneStandBy(
                standByEnabled = true,
                autoChargingLandscape = true,
                isCharging = false,
                isSidewaysSteady = true,
                isTabletopPosture = false,
                dismissedForSession = false,
            ),
        )
        assertFalse(
            math.shouldAutoTriggerPhoneStandBy(
                standByEnabled = true,
                autoChargingLandscape = true,
                isCharging = true,
                isSidewaysSteady = true,
                isTabletopPosture = true,
                dismissedForSession = false,
            ),
        )
        assertFalse(
            math.shouldAutoTriggerPhoneStandBy(
                standByEnabled = true,
                autoChargingLandscape = true,
                isCharging = true,
                isSidewaysSteady = true,
                isTabletopPosture = false,
                dismissedForSession = true,
            ),
        )
        assertFalse(
            math.shouldAutoTriggerPhoneStandBy(
                standByEnabled = true,
                autoChargingLandscape = false,
                isCharging = true,
                isSidewaysSteady = true,
                isTabletopPosture = false,
                dismissedForSession = false,
            ),
        )
    }

    @Test
    fun widgetDropOffset_survivesDragStateClearAndConsumesOnce() {
        val drag = com.rafyvitto.MotoFoldcher.fold.HomeDragState()
        val key = drag.paneBoundsKey(pageIndex = 0, paneIndex = 0)
        // Zoomed-out pane (0.87x scale) at (50, 100) with unscaled size 1000x1600
        drag.activePaneBoundsByKey[key] = androidx.compose.ui.geometry.Rect(50f, 100f, 920f, 1492f)
        drag.activePaneUnscaledSizeByKey[key] = androidx.compose.ui.geometry.Size(1000f, 1600f)
        drag.startWidgetDrag(
            widgetId = 42,
            label = "Clock",
            unfolded = false,
            startPosInRoot = androidx.compose.ui.geometry.Offset(300f, 400f),
            grabOffsetPx = androidx.compose.ui.geometry.Offset(200f, 150f),
            widgetWidthPx = 400f,
            widgetHeightPx = 300f,
            sourcePage = 0,
            sourcePane = 0,
        )
        // Release pointer at (50 + 0.87 * 300, 100 + 0.87 * 400) -> unscaled (300, 400) - grab (200, 150) = (100, 250)
        drag.updatePointer(androidx.compose.ui.geometry.Offset(50f + 0.87f * 300f, 100f + 0.87f * 400f))
        drag.recordWidgetDropOffset(widgetId = 42, targetPage = 0, targetPane = 0)
        drag.clear()

        val consumed = drag.consumePendingDropOffset(listOf(42), pageIndex = 0, paneIndex = 0)
        assertEquals(100, consumed?.x)
        assertEquals(250, consumed?.y)
        // Second consume returns null (one-shot)
        assertEquals(null, drag.consumePendingDropOffset(listOf(42), pageIndex = 0, paneIndex = 0))
    }
}
