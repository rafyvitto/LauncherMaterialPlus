# Changelog

All notable changes to **LauncherMaterialPlus** (formerly **MotoFoldcher**) are documented in this file. Entries up to v1.7.1 use the old name.

## [v1.7.19] - 2027-01-02

### Fixed & Improved
- **Grid Row & Column Reflow (`HomeLayoutEditor.kt`, `FoldPreferences.kt`, `LawnchairSettingsScreen.kt`, `FoldableSettingsSheet.kt`)**:
  - Added `HomeReorderLogic.reflowPageForGridChange` / `reflowPagesForGridChange` and `LauncherSettings.withCoverGrid` / `withUnfoldedGrid`.
  - Shrinking rows pulls bottom-row icons and folders upward within their columns into the new bottom row (spilling to a new page only if a page is 100% full) instead of letting bottom-row icons disappear off-screen; expanding rows shifts bottom-anchored rows downward so they stay right above the dock.
- **Independent Home Screen Grid in Foldable "Two Pages" Mode (`LawnchairHomeComponents.kt`, `MainActivity.kt`, `LawnchairSettingsScreen.kt`)**:
  - Projected Cover pages cleanly onto the independent `unfoldedColumns × unfoldedRows` grid per pane in `FoldHomeLayout.PAGES`, mapped unfolded icon and folder drops back via `HomeReorderLogic.mapSlotBetweenGrids`, aligned `MIRROR` ("Same as cover") to share `coverRows`, and defaulted the Settings grid card & badge to the active screen (`Cover` vs `Unfolded (per page)`).

### Verification
- Added 9 unit tests in `HomeGridResizeTest.kt` — **201/201 passing unit tests** on both `github` and `play` flavors.

## [v1.7.18] - 2027-01-01

### Fixed
- **Unclipped 1:1 Widget Dragging (`WidgetPickerSheet.kt`, `LawnchairHomeComponents.kt`)**:
  - Captured a 1:1 bitmap snapshot of the live `LauncherAppWidgetHostView` on drag pickup and rendered it unclipped at root level in `DraggingItemOverlay` (pivoted around the exact grab point with subtle elevation and rounded corners) while hiding the source slot — eliminating clipping at page card and `HorizontalPager` boundaries.
  - Replaced the cover page card `Surface` with an unclipped `Box` while dragging widgets.
- **Zero-Jump Smooth Widget Drop (`HomeLayoutEditor.kt`, `MainActivity.kt`, `LawnchairHomeComponents.kt`, `WidgetPickerSheet.kt`)**:
  - Added one-shot `HomeDragState.recordWidgetDropOffset` / `consumePendingDropOffset` surviving `dragState.clear()`, Frame-0 drop handoff in `FreeWidgetLayer`, `snapshotFlow` grab-offset sync, and optimistic instant settings (`optimisticSettings` + `persistedSeq` guard) so dropped widgets animate smoothly into their snapped cell with zero jump or revert.
- **Full-Height Icon Grid & Stable Icon Placement (`HomeGridFit.kt`, `LawnchairHomeComponents.kt`)**:
  - Distributed configured Home Screen `targetRows` evenly across the full workspace height so row `0` sits at the top and the bottom row sits right above the dock/search bar, with nearest-row-center drop snapping.
  - Removed dynamic `hasOnlyTopWidgets` (`bottomAlign`) gravity flipping across Cover, Mirror, Expand, and Unfolded Split layouts so Home icons stay put whenever widgets are moved.

### Verification
- Verified with **192/192 passing unit tests** on both `github` and `play` flavors (including `fitForTargetRows_distributesRowsAcrossFullWorkspaceHeight` and `widgetDropOffset_survivesDragStateClearAndConsumesOnce`).

## [v1.7.17] - 2026-12-31

### Added
- **Home Screen Grid Size Settings (`FoldPreferences.kt`, `HomeGridFit.kt`, `LawnchairHomeComponents.kt`, `LawnchairSettingsScreen.kt`, `FoldableSettingsSheet.kt`)**:
  - Added a **Home Screen Grid** card inside **Settings → Home & Search Bar** with a live miniature grid preview, symmetrical segmented pill tracks for **Columns** (`3–6`) and **Rows** (`4–10`), a **Cover / Unfolded** toggle on foldables, and a live `columns×rows` dashboard value badge.
  - Added explicit target-row grid fitting (`HomeGridFit.fitForTargetRows`) that preserves preferred spacing when room exists, tightens row gaps down to `minSpacingPx`, and scales icons proportionally (down to `24dp` / `48dp` row height) so dense up-to-10-row layouts fit without clipping.
  - Persists `coverRows` and `unfoldedRows` in DataStore and `.lawnchair` backups (`LauncherBackupManager.kt`), and widens foldable column sliders to `3–6`.
- **7 Dock Icon Slots (`FoldPreferences.kt`, `MainActivity.kt`, `LawnchairHomeComponents.kt`, `LawnchairSettingsScreen.kt`, `LauncherBackupManager.kt`)**:
  - Raised dock icon slot limit and default from `5` to `7` (`3–7` slider in **Settings → Dock**), and clamped normal-width dock icon sizing against actual screen width (`minOf(screenWidthDp, 500f)`, `28dp` floor) so all 7 icons fit cleanly on standard phones.

### Verification
- Verified with **191/191 passing unit tests** on both `github` and `play` flavors (including new `HomeGridFit.fitForTargetRows` unit tests).

## [v1.7.16] - 2026-12-30

### Added
- **Panoramic StandBy Mode for Standard Phones (`FlexStandByOverlay.kt`, `PhoneStandByMonitor.kt`, `MainActivity.kt`)**:
  - Full-bleed **20:9 side-by-side landscape StandBy layout** for non-foldable phones and folded cover screens — zero hinge crease, oversized Sculptural or Foldate clocks, live compact Weather strip, Up Next Calendar card, live background **Now Playing** media deck, and **Sleep (1% OLED Dim / Wake) • Alarms • Exit** controls.
  - Supports both **Simple setup** and all **9 Foldate animated OLED backgrounds** + **8 clock styles** with the live in-StandBy style drawer.
  - **Auto-launch when charging sideways**: Uses Android's public `OrientationEventListener` + sticky `ACTION_BATTERY_CHANGED` to trigger Panoramic StandBy automatically when plugged in horizontally (works even with **Auto-Rotate OFF**), ignores phones lying flat on pads, and exits cleanly when lifted upright or unplugged.
- **Android Lock-Screen Screen Saver (`StandByDreamService.kt`, `standby_dream.xml`, `AndroidManifest.xml`)**:
  - Registers **StandBy Desk Mode** as an official Android Screen Saver (`DreamService` / `BIND_DREAM_SERVICE`) so Panoramic StandBy can display **over the lock screen** while charging or docked (*Settings → Display → Screen saver*).
- **Dedicated "StandBy Desk Mode" Settings Page (`LawnchairSettingsScreen.kt`, `FoldableSettingsSheet.kt`)**:
  - Top-level **StandBy Desk Mode** entry under **Controls** (visible on all standard phones as well as foldables, localized in all 10 supported languages) with quick toggles, 9 live Foldate scene thumbnails, 8 clock chips, one-tap **Launch Panoramic StandBy**, and a shortcut to Android's **Lock-screen Screen Saver** settings.

### Verification
- Verified with **189/189 passing unit tests** on both `github` and `play` flavors (including `PhoneStandByOrientationMath` coverage) and zero new Play Store permissions.

## [v1.7.15] - 2026-12-30

### Fixed
- **Aurora Expressive Widget Backdrops (`WidgetPickerSheet.kt`, `PixelSearchWidget.kt`)**:
  - Fixed a bug where switching from **Material 3 Frosted** (or **Liquid Glass**) to **Aurora Expressive** caused Home widget backdrops and the Pixel Search widget backdrop to disappear.
  - Enabled Aurora Expressive's signature velvet aubergine / soft-orchid widget backdrop (`surfaceContainerLow`) with the live orchid-to-cyan gradient rim glow (`AuroraPalette.rimBorder`) synced to the **Aurora rim glow** slider.

### Verification
- Verified live on OnePlus 13R (`CPH2647`) and with **188/188 passing unit tests** on both `github` and `play` flavors.

## [v1.7.14] - 2026-12-30

### Added
- **Smart Widget Stacks with Live 3D Card-Deck Flip (`WidgetStackLogic.kt`, `SmartWidgetStackUi.kt`, `LawnchairHomeComponents.kt`, `WidgetPickerSheet.kt`, `MainActivity.kt`)**:
  - Stack up to **6 Android AppWidgets** into a single Home slot on both Cover and Unfolded screens — drag any widget directly onto another to stack, or tap **Stack** on a widget's edit bar / resize toolbar to open **Manage Widget Stack** (add, reorder, unstack, or remove).
  - Live **3D card-deck stack flip animation**: every peeking card underneath is a real stacked widget that visibly rises, expands, tilts in 3D perspective, and shades dynamically as you swipe vertically, paired with clickable right-edge pill dots and full Home swipe-up gesture protection.
  - Full persistence across restarts and `.lawnchair` backup/restore archives.
- **Full-Screen Flex / Tabletop StandBy Mode (`FoldPosture.kt`, `FlexStandByOverlay.kt`, `FlexMediaController.kt`, `FlexStandByData.kt`, `FoldableSettingsSheet.kt`)**:
  - Automatically launches into an immersive full-screen split StandBy desk dashboard when a foldable is half-opened horizontally (`HALF_OPENED`), or test anytime via **Settings → Foldable screen → Preview Flex StandBy**.
  - **Simple Setup Mode + Foldate Animated Scenes & Clocks (`FoldateStandByBackdrop.kt`, `FoldateStandByClock.kt`)**: Keep the clean Aurora/theme **Simple setup** or switch live into **9 Foldate animated OLED backgrounds** (*Aurora, Silk, Lava, Waves, Stars, Rain, Snow, Fireflies, Ripples*) paired with **8 clock styles** (*Sculptural, Line, Stacked, Outline, Flip, Ring, Dial, Words*) — adapted from [wasimahin/Foldate](https://github.com/wasimahin/Foldate) (`GPL-3.0`).
  - **Weather & Up Next Event Viewer**: Live Weather card on the left of the clock (tap to toggle °F/°C) and upcoming Calendar Event Viewer card on the right.
  - **Live Background Media Deck & Sleep Mode Dim**: Real-time `MediaSession` track title, artist, album artwork, playback progress bar, and transport controls below the hinge, plus a one-tap **Sleep / Wake** button that dims the screen to low-glare OLED nightstand mode and cleanly restores system brightness (`BRIGHTNESS_OVERRIDE_NONE`) on Wake or exit.

### Updated
- Updated `PRIVACY.md` with transparent disclosures for optional Calendar access, in-memory Media Deck metadata, and ephemeral local weather forecasts.
- Added v1.7.14 feature showcase renders and Foldate animated StandBy credits to `README.md`.
- Verified with **188/188 passing unit tests** on both `github` and `play` flavors.

## [v1.7.13] - 2026-12-30

### Improved
- **Modernized Launcher Settings (`SettingsFoldateKit.kt`, `LawnchairSettingsScreen.kt`, `SettingsSubPages.kt`)**:
  - Redesigned Launcher Settings adopting Foldate's clean layout hierarchy while dynamically adapting accents, subtle surface tints, and Glass Settings wallpaper translucency to the active design system (**Option A**).
  - Grouped the settings dashboard into **Appearance**, **Foldable & Controls** *(or **Controls** on non-foldables)*, and **System** cards with compact right-aligned live values, centered `32.dp` tinted `IconTile`s, `1.dp` inset hairlines, a sleek `46.dp` pill search bar, and a refined `40% / 60%` unfolded two-pane layout.
  - Upgraded **Theme & Icon Pack** with an active-style luminous **Hero Banner**, wrap **Choice Pills** for all 5 Design Systems, raised **Segmented Pill Track** for `Follow system | Dark | Light`, **Color style** sub-menu, grouped **Icons** card, and grouped **Setup & reset** actions.
  - Updated `SettingsCategoryCard`, `SettingsSubMenuEntry`, and `SubMenuOptionRow` so every Settings detail page inherits the grouped Foldate card aesthetic automatically.
- **Modernized Welcome Onboarding & Studio-Grade Showcase Renders (`WelcomeFeatureShowcase.kt`, `WelcomeOnboardingScreen.kt`)**:
  - Rebuilt all 6 interactive feature showcase stages on a deep obsidian studio canvas with realistic mini-device renders: live **Aurora / Liquid Glass / M3 Frosted** cross-morphing, a Foldate-style animated hinge-angle diagram (`30° → 90° → 180°`) with real geometric **Doors**, **Stretch**, **Iris**, and **Blinds** reveals over a dual-pane Home spread, live non-crushing widget resize, in-place `2×2 → 3×3` folder morphing, gliding frosted App Drawer, One UI Taskbar over an open app, and living M3 Expressive controls.
  - Upgraded onboarding chrome with a 6-segment pill step indicator, centered `720.dp` unfolded column, grouped `24.dp` section cards, hero style banner, wrap icon-shape pills, and a segmented search-placement track.

### Verification
- **170 unit tests passing** on both `github` and `play` flavors.

## [v1.7.12] - 2026-12-29

### Added (GitHub Flavor Only)
- **Proactive Home & Settings Update Dialog (`GitHubUpdateDialog.kt`, `GitHubUpdateChecker.kt`, `MainActivity.kt`, `SettingsActivity.kt`)**:
  - Automatically checks GitHub Releases at most once every 12 hours (only in the `github` flavor, after Welcome onboarding completes) and presents a Material 3 Expressive update dialog with release notes, **Update now**, **Later** (dismisses for the session), **Skip version** (persisted), and a manual browser fallback.
- **Full In-App APK Download & Install (`app/src/github/.../InAppApkInstaller.kt`, `app/src/github/AndroidManifest.xml`, `LawnchairSettingsScreen.kt`)**:
  - Streams release APKs into `cacheDir/updates/` with live download progress and cancellation, verifies the archive's `packageName` matches the app before installing, guides users through the one-time Android "Install unknown apps" permission with automatic resume on return, and launches Android's `PackageInstaller` session (with Android 12+ `USER_ACTION_NOT_REQUIRED` self-update support and `FileProvider` fallback).
  - Upgraded **Settings → About → App updates** to share the exact same live in-app download/install state.
  - Strictly isolated to the `github` flavor: the `play` flavor uses a compile-time no-op stub (`app/src/play/.../InAppApkInstaller.kt`) with zero `REQUEST_INSTALL_PACKAGES`, `PackageInstaller`, `FileProvider`, or `ACTION_MANAGE_UNKNOWN_APP_SOURCES` references.

### Tests
- Added auto-check throttling, dialog skip/dismiss normalization, APK filename sanitization, and download progress unit tests in `GitHubUpdateCheckerTest.kt` (**170 unit tests passing** on both `github` and `play` flavors).

## [v1.7.11] - 2026-12-29

### Added
- **5 Foldate-Inspired Unfold Reveal Animations (`FoldPreferences.kt`, `FoldTransitionEngine.kt`, `FoldPreview.kt`, `MainActivity.kt`)**:
  - Added **Doors**, **Stretch** (velocity-reactive elastic liquid drop), **Curtain**, **Iris**, and **Blinds** reveal animations in pure Jetpack Compose, automatically matching the active design system (Aurora Expressive orchid→cyan glow, Liquid Glass/Frosted translucent veil, or Material 3 tonal surfaces) with live mini-previews in **Settings → Foldable screen → Animation**.
  - Added **wasimahin — Foldate** (`GPL-3.0`) attribution in **About → Credits** and `README.md`.
- **Single Animation Speed Slider (`FoldableSettingsSheet.kt`, `FoldTunables.kt`, `FoldPreferences.kt`, `FoldTransitionEngine.kt`, `FoldPreview.kt`, `LauncherBackupManager.kt`)**:
  - Slowed default unfold pacing from `400 ms` → **`650 ms`** (`380 ms` settle) and added a unified **Animation speed** slider (`0.25×`–`2.00×`, persisted in DataStore and `.lawnchair` backups) controlling all 10 fold animations and live Settings previews.
- **Dedicated Default Home Onboarding Step (`WelcomeOnboardingScreen.kt`, `values*/strings.xml`)**:
  - Added **Step 6 of 6 • Default Home** with Android's one-tap `RoleManager.ROLE_HOME` prompt, live active-status detection on resume, and fallback to Android Default Apps settings (localized across all 10 supported languages).

### Fixed
- **Missing Play Store "Open" Button & App Drawer Icon (`AndroidManifest.xml`)**:
  - Added `ACTION_MAIN` + `CATEGORY_LAUNCHER` intent filter to `MainActivity` so Google Play shows the **Open** button after install and third-party/stock launchers show LauncherMaterialPlus in their app drawer (while LauncherMaterialPlus continues filtering itself out of its own drawer).
- **Samsung Discrete 0°/90°/180° Hinge Sensor Detection (`HingeAngleProvider.kt`)**:
  - Fixed coarse `90°` posture checkpoints on Samsung foldables being misclassified as continuous hinge angles.

### Tests
- Added `foldateVeilStyles_curvesAndSpeedBehavior` and `scaledDurationMillis_respectsSpeedMultiplierAndClamps` in `FoldTransitionMathTest.kt` (**167 unit tests passing** on both `github` and `play` flavors).

## [v1.7.10] - 2026-12-28

### Added
- **Restart Launcher in About (`LawnchairSettingsScreen.kt`, `values*/strings.xml`)**:
  - Added a top-right 3-dot overflow menu (`⋮`) in **Settings → About** with a **Restart launcher** action (localized across all 10 supported languages) that clears in-memory icon/pack caches, relaunches `MainActivity`, and recycles the launcher process cleanly.
- **Manual Icon Pack Rescan (`LawnchairSettingsScreen.kt`)**:
  - Added a **Rescan icon packs** button inside **Theme & Icon Pack → Icon pack** alongside automatic live detection.

### Fixed
- **Outer-Screen Settings Icon Alignment (`M3ExpressiveMotion.kt`, `LawnchairSettingsScreen.kt`)**:
  - Fixed `RoundedPolygonShape` reusing a single mutable `android.graphics.Path` across singleton polygon shapes (`Cookie10Sided`, `Cookie9Sided`, etc.), which caused different badge sizes (`38dp`, `44dp`, `72dp`) and outer/inner display density switches to overwrite each other's clip paths and shift icons off-center. Each outline now allocates a fresh `Path` and centers its exact `calculateBounds()`.
  - Unified all 5 **Launcher design system** cards to use consistent `38.dp` centered icon slots.
- **Live Third-Party Icon Pack Detection (`AndroidManifest.xml`, `AppIconCache.kt`, `SettingsActivity.kt`, `LawnchairSettingsScreen.kt`)**:
  - Added all 13 standard Play Store icon-pack `<intent>` actions to `AndroidManifest.xml` `<queries>` and `AppIconCache.discoverInstalledIconPacks()` so Android 11+ package visibility never hides newly installed icon packs.
  - Replaced the stale process-lifetime icon pack cache with reactive `AppIconCache.packageChangeVersion`, a live `LauncherApps.Callback` in `SettingsActivity`, and automatic `ON_RESUME` re-scanning when returning from the Play Store.

### Tests
- Verified **165 unit tests passing** on both `github` and `play` flavors.

## [v1.7.9] - 2026-12-28

### Added
- **Multi-Language Core UI Localization — 10 Languages (`values*/strings.xml`, `locales_config.xml`, `AndroidManifest.xml`, `app/build.gradle.kts`)**:
  - Localized **202 Core UI string resources** across Welcome Onboarding, Home Screen, Search Bar, Overview, Long-Press Popups & Context Menus, App Drawer, App Categories, Drawer Folders, Widget Picker, Edit Icon & Edit Folder dialogs, Floating Taskbar notifications/search, Top-Level Settings dashboard, and the About screen.
  - Added full native translations for **English (`en`)**, **Spanish (`es`)**, **Portuguese (Brazil, `pt-BR`)**, **French (`fr`)**, **German (`de`)**, **Italian (`it`)**, **Japanese (`ja`)**, **Korean (`ko`)**, **Chinese Simplified (`zh-CN`)**, and **Hindi (`hi`)**.
  - Added Android 13+ per-app language picker support via `res/xml/locales_config.xml` (`android:localeConfig`) and AGP `androidResources.localeFilters`.
- **Privacy Policy (`PRIVACY.md`, `LawnchairSettingsScreen.kt`)**:
  - Added a transparent on-device Privacy Policy document and a quick **Privacy Policy** card under **Settings → About**.

### Improved
- **Clean Flavor Separation (`app/src/github/AndroidManifest.xml`, `app/src/play/AndroidManifest.xml`, `app/build.gradle.kts`)**:
  - Isolated Play Store-only policy adjustments (`com.rafyvitto.launchermaterialplus`, `targetSdk 36`, stripped storage/accessibility permissions & R8-stripped accessibility references) strictly inside the `play` flavor while keeping the `github` flavor completely unrestricted with all features intact.

### Tests
- Verified **165 unit tests passing** on both `github` and `play` flavors and 202/202 XML key & format-specifier parity across all 10 locales.

## [v1.7.8] - 2026-12-27

### Added
- **Aurora Expressive Design System (`FoldPreferences.kt`, `ExpressiveTheme.kt`, `M3ExpressiveComponents.kt`, `LawnchairSettingsScreen.kt`, `WelcomeOnboardingScreen.kt`, `LauncherBackupManager.kt`)**:
  - Added **Aurora Expressive** as a 5th signature design system in **Theme & Icon Pack → Launcher design system** and Welcome Onboarding, built directly around the new app icon's palette: velvet aubergine surfaces (`#181326` / `#211A36` / `#352B56`) with matching lavender-mist light mode, luminous **orchid → iris → cyan** gradient rims across the Dock, Search Bar, Folders, Widgets, Context Popups, App Drawer, Taskbar, and Backup/Settings controls, plus orchid→cyan gradient active tracks on `ExpressiveSlider`, `ExpressiveSwitch`, and active page dots.
  - Added `M3ExpressivePolygons.Cookie10Sided` 10-lobe scalloped medallions for Settings category badges and the App Drawer scroll bubble when Aurora Expressive is active.
  - Added an **Aurora rim glow** slider (`0%–120%`) under **Aurora Expressive options** with full `.lawnchair` backup/restore serialization.
- **New Material 3 Expressive App Icon (`ic_launcher_background.xml`, `ic_launcher_monochrome.xml`, `mipmap-*/ic_launcher*.png`, `docs/app-icon-m3e.png`)**:
  - Replaced the legacy icon with a clean text-free M3 Expressive icon featuring a deep aubergine-indigo background, a rotated 10-lobe scalloped Cookie medallion, a luminous pink-to-cyan gradient house foreground with adaptive parallax, and a two-tone Android 13+ Material You monochrome themed icon.

### Tests
- Added `auroraExpressiveDesignSystem_roundTripsThemeTokensAndBackup` in `FoldableLogicTest.kt` (**165 unit tests passing** on both `github` and `play` flavors).

## [v1.7.7] - 2026-12-26

### Improved
- **Material 3 Expressive Accessibility, Reduced Motion & RTL Support (`M3ExpressiveMotion.kt`, `M3ExpressiveComponents.kt`, `WelcomeFeatureShowcase.kt`, `FoldPreview.kt`, `IconGestures.kt`, `LawnchairHomeComponents.kt`, `LawnchairSettingsScreen.kt`)**:
  - Added `rememberReducedMotion()` (`ANIMATOR_DURATION_SCALE == 0f`) and semantic `ExpressiveHaptic` / `rememberHaptics()`, gating infinite showcase loops, auto-advance sliding, `FoldPreview` loops, `IconGestures`, and button bounce/haptics when system animations are disabled.
  - Added TalkBack roles, state semantics, and keyboard stepping (`Role.Switch` on `ExpressiveSwitch`, `selectableGroup()` / `Role.RadioButton` on `ExpressiveConnectedButtonGroup`, `ProgressBarRangeInfo` + `setProgress` + arrow/page keys on `ExpressiveSlider`), full RTL track/handle mirroring on `ExpressiveSlider`, and `Icons.AutoMirrored.*` directional chevrons across Settings and folder menus.
  - Updated text-bearing buttons and toolbar controls from fixed heights to `heightIn(min = ...)` for large font scaling, expanded compact showcase chips and play/pause hitboxes to `>= 48dp`, and preserved `MaterialExpressiveTheme` + `PredictiveBackHandler` (`android:enableOnBackInvokedCallback="true"`) inside Settings.
  - Added Material 3 `1.5.0` `*Emphasized` typography roles and `withTabularNumerals()` (`tnum`) support.

### Fixed
- **Dark-mode / Glass Settings button contrast (`M3ExpressiveComponents.kt`, `BackupRestoreScreen.kt`, `FrostedWallpaperSourceCard.kt`)**:
  - Fixed black/low-contrast text inside filled Settings controls—including **"Follow system"** (`ExpressiveConnectedButtonGroup`), **"Save .lawnchair backup"** and **"Restore"** (`BackupRestoreScreen`), **"Pick wallpaper image"** / **"Change image"** (`FrostedWallpaperSourceCard`), and Glass Settings filled `ExpressiveButton` actions—by using `primaryContainer` / `onPrimaryContainer` with a subtle `primary` outline and clearing inherited glass text shadow halos on solid buttons.

## [v1.7.6] - 2026-12-26

### Added
- **Interactive Material 3 Expressive Welcome Feature Tour (`WelcomeFeatureShowcase.kt`, `WelcomeOnboardingScreen.kt`)**:
  - Added an animated opening showcase (`Step 1 of 5 • Tour`, **"Get Started"**) inside the Welcome setup screen with auto-cycling `HorizontalPager` slides, quick-jump M3E chips, play/pause toggle, `ExpressiveHeroBadge` (`M3ExpressivePolygons`), and animated `ExpressivePageDot` indicators.
  - Showcases 6 live Compose renders themed with your active Material 3 `colorScheme` and `MotionScheme.expressive()` springs: **Liquid Glass & M3 Frosted**, **Dual-Pane & Hinge Blur** *(automatically adapting to **Tight Glass & Live Resize** on standard non-foldable phones)*, **Supernova Folders & Free Grid**, **Categorized Drawer & Glass UI**, **One UI-Style Floating Taskbar**, and **M3 Expressive Controls & Physics**.
- **README Animated Feature Banner (`docs/feature-showcase.gif`, `README.md`)**: Added a looping 6-scene animated feature showcase at the top of the repository README.

### Tests
- Added `welcomeShowcaseCatalog_adaptsFoldableVsStandardPhoneFeatures` in `FoldableLogicTest.kt` (**164 unit tests passing** on both `github` and `play` flavors).

## [v1.7.5] - 2026-12-26

### Added
- **Separate `github` and `play` Gradle flavors (`app/build.gradle.kts`, `app/src/play/AndroidManifest.xml`)**:
  - `github` remains the default flavor with all sideload capabilities enabled (GitHub Releases updater in **Settings → About**, Accessibility-based floating taskbar & Lock Screen gesture, and storage/media wallpaper backup reads).
  - `play` targets SDK 36, removes `MANAGE_EXTERNAL_STORAGE`, `READ_MEDIA_IMAGES`, `READ_EXTERNAL_STORAGE`, and `TaskbarAccessibilityService` from the merged manifest, hides the GitHub updater and Accessibility-only Lock Screen gesture, and uses Android's permissionless Photo Picker for wallpaper backups while keeping **Support me on Ko-fi** enabled.

### Fixed
- **Persistent Taskbar outer cover screen leak (`TaskbarLogic.kt`, `TaskbarOverlayHost.kt`, `TaskbarAccessibilityService.kt`, `PersistentTaskbarService.kt`)**:
  - Cross-checks both `DisplayContext`-backed `WindowManager.maximumWindowMetrics` and `Display.Mode` physical panel bounds (`classifyLargeScreenConservative`) so mid-fold transitions never leave the floating taskbar visible on the narrow outer cover screen when **Enable in the outer screen** is off.
  - Performs synchronous display posture checks immediately before attaching the taskbar window, detaches immediately on fold-to-cover, listens across all display IDs, and runs event-driven settle rechecks (`+150 ms` / `+450 ms`) after fold, unlock, and configuration changes.
- **Backup wallpaper frost sync (`LauncherBackupManager.kt`)**: Restoring a wallpaper from backup also updates `WallpaperFrostCache`.

## [v1.7.4] - 2026-12-26

### Added
- **Support development card** in **Settings → About**: a scalloped heart badge, a short note, and a **Support me on Ko-fi** button that opens [ko-fi.com/rafyvitto](https://ko-fi.com/rafyvitto). It follows your Material You colours and gets the glass look with Frosted / Liquid Glass.

### Changed
- **Credits** now open as their own page from a single row in About, like the other settings sub-menus.
- The in-app credits now match the README: added QWEA0 Liquid-Glass-Android, marodriguezd material-3-frosted, Chris Banes Haze 2, tanujnotes Supernova, joeconsorti duo-fold-live and chuspeeism iphone-duo (10 entries).
- The GitHub button in About now shows and opens `rafyvitto/LauncherMaterialPlus`.
- Settings search finds About for "ko-fi", "donate", "support" and "tip".

## [v1.7.3] - 2026-12-25

### Added
- **Hinge blur unfold transition** (Settings → Foldable → transition): a projected-screen effect after duo-fold-live and iphone-duo (both MIT). While the hinge is still bent, the opening half of the inner Home screen is re-projected so it looks flat from the front: magnified out from the hinge with perspective, then spreading to full width as you open. A blur and a shadow grow toward that half's outer edge. The effect is full strength up to 90° and clears by fully open. It covers the whole inner Home (search bar, pages, icons, widgets, dock) in every Home layout, and darkens the wallpaper on the opening half too. Best with **Track hinge angle** on. Android 10–12 get a simpler even blur (12 only) plus the shadow.
- **App drawer search bar fades while scrolling**: it fades out as the app list scrolls away from the top and fades back about half a second after you stop. It stays put while you're searching, when you pull down to close the drawer, and in the two-pages drawer on the inner screen, where the pages swipe sideways.

### Improved
- **Smoother foldable transitions** (all styles):
  - The first frames no longer flash the finished layout before the animation starts (with Track hinge angle on).
  - One timing sequence now runs the animation instead of two competing ones, so it can't play invisibly or get cut off.
  - The settle at fully open no longer restarts on every small hinge movement, and the hinge smoothing is now time-based.
  - The panes, dock and Light wave band always agree on which side is opening.
- **Foldable settings preview** now uses the same formulas as the real animation, so the Window and Open book shading and the Open book fade match what you see when you unfold.
- **Window style blur** reuses its blur effect instead of creating a new one every frame.

### Removed
- Unused transition state and timing constants.

### Tests
- Added `FoldTransitionMathTest` (163 unit tests in total).

## [v1.7.2] - 2026-12-23

### Changed
- **Renamed the app to LauncherMaterialPlus.** The new name shows on the launcher icon, the Home app picker, Recents, the settings screen, the taskbar's Accessibility and notification entries, the welcome screens and new backup files. The app ID is unchanged, so updating keeps your layout, settings and default-launcher choice.
- **New app icon**: a glass house with a gradient background, plus a matching themed (monochrome) icon for Android's themed icons.
- **Repository renamed to `rafyvitto/LauncherMaterialPlus`** (was `rafyvitto/MotoFoldCher`). Old links and clones redirect automatically.
- **Update checker follows the new repository**: **Settings → About → Check for updates** now queries `rafyvitto/LauncherMaterialPlus` and prefers `LauncherMaterialPlus-vX.apk` assets (the old `MotoFoldcher` name is still recognised). Older versions that still query the old name keep working through GitHub's redirect.
- Release APKs are now published as `LauncherMaterialPlus-vX.apk`, with release titles "LauncherMaterialPlus vX".

### Fixed
- **Floating taskbar app drawer**: removed the square rectangle that showed around the rounded search bar. The frosted blur behind the field is now clipped to its rounded shape.

### Tests
- Added checks that the update URLs point at the renamed repository and that `LauncherMaterialPlus` APKs are preferred (155 unit tests in total).

## [v1.7.1] - 2026-12-22

### Added
- **Live Liquid Glass refraction**: the dock, search bar, folder icons and widget frames on Home now bend what's really behind them (the wallpaper and Home pages) through their edges, updating as things move, instead of a static tint.
- **Live Material 3 Frosted blur**: with Scrolling wallpaper on, Frosted surfaces blur the moving wallpaper instead of a fixed snapshot.
- **Pixel Search widget as the search bar**: new "Use Pixel Search widget" switch under Search provider → Pixel Search. Home shows the Pixel Search app's own widget in place of the launcher's search bar, at a Home-row height and with the same Liquid Glass / Frosted frame as Home widgets.
- **Launcher settings in Recents**: settings now open as their own screen ("MotoFoldcher settings"), so they stay in Recents and you can switch back to them, like other launchers' settings.

### Fixed
- The open folder window and the Home long-press menu now blur and refract the wallpaper too, not only the icons behind them.
- Inner screen: the row just above the search bar on the left page shows the drop outline and accepts icons again. Home grids tighten their row gap when that lets one more row fit fully.

### Changed
- Opening and closing settings uses the system's app animation instead of the launcher's slide-in.
- Glass settings blur their own copy of the wallpaper (Home's icons no longer show behind them).

### Tests
- Added `HomeGridFitTest` (153 unit tests in total).

## [v1.7.0] - 2026-12-22

A major folder update, inspired by Supernova Launcher.

### Added
- **Large folders (2×2):** turn on "Large folder (2×2)" in Edit folder → Gestures & look. The folder spans four Home cells and shows its first four apps as full-size icons you can tap directly; with more than four apps, the fourth spot previews the rest with "+N". Tap the name or "+N" to open the folder. Icons in its area move to free cells, and a folder in the last column grows to the left.
- **Nested folders:** drop a folder onto another folder (or use Edit folder → Location) to put it inside, up to 6 levels deep.
  - Sub-folders sit after the apps (last page, or the bottom of a list) and keep their own tap and swipe gestures.
  - They open in place of their parent, with a back arrow.
  - They can be dragged anywhere inside the parent, turn folder pages at the edge, and be moved back out to Home.
- **Folder gestures:**
  - Cover mode: tapping the folder launches its first app, and swiping up opens it.
  - Per-folder swipe up and swipe down actions: open the folder, or launch its 1st or 2nd app.
- **Folder icon previews:** 2×2, 3×3 or Auto.
- **Auto-size open folders:** the open folder's grid adapts its columns to the number of items.
- **Create a folder by dropping:** hold a dragged app over another Home app for about half a second, then let go.
- **App drawer folders:** create folders in the drawer from an app's long-press menu or the drawer's ⋮ menu → New drawer folder. Folders are shown on the first row.
- **Custom drawer order:** Drawer order (A–Z or Custom), with "Arrange apps & folders" to move items by hand and a Reset to A–Z.
- **Notification previews in app menus (opt-in):** app long-press menus on Home, the dock and in folders show up to three of the app's notifications. Tap one to open it, or swipe it away to dismiss it. Turn on "Notifications in app menus" and grant Notification access in Home Long-Press Popup Menu settings.

### Fixed
- Dragging an app inside an open folder no longer closes the folder. Dragging out now waits a moment before the folder closes.
- Dropping a folder onto another folder now nests it instead of moving it to an empty cell.

### Backups
- Backups now include large folders, nested folders, folder gestures and previews, drawer folders, the drawer order and the notification preview setting.

### Tests
- Added `FolderFeaturesTest`, `NestedFoldersTest` and `LargeFolderTest` (150 unit tests in total).

## [v1.6.14] - 2026-12-21

### New Features
- **Taskbar shape**: Taskbar → Taskbar Options has a new shape picker for the floating taskbar: **Theme** (your design system's corners, as before), **Capsule**, **Rounded** or **Square**.
- **Taskbar background (One UI look)**: a new switch removes the taskbar's bar fill, border, shadow and glass effect so the icons float on their own, like One UI's taskbar. The All Apps button, divider and running-app dots stay.
- **Icon shadow**: with the taskbar background off, each icon gets a soft drop shadow so it stays easy to see over any app.
- Both new taskbar settings are included in launcher backups.

### Bug Fixes
- Fixed the inner screen search bar sliding away with the first Home page and dropping under widgets when swiping between pages. With **Above dock** chosen, there is now one fixed search bar centred directly above the dock on every page, on both screens.

### Improvements
- The "Above dock / Right pane" search bar position is now simply called **Above dock**.

## [v1.6.13] - 2026-12-21

### New Features
- **Categorized app drawer**: new **App drawer → Categorize apps by type** option. Filter chips at the top of the drawer show only the apps of one type: Games, Social & Communication, Entertainment, Photos & Camera, News & Reading, Maps & Travel, Productivity, Shopping & Finance, Utilities & Tools and Other. Apps are sorted by the category they declare, with a package-name fallback for apps that declare none. Search always covers every app.
- **Pinned, themed category chips**: the chips stay on top while the apps scroll or page underneath, span both pages on the inner screen, and follow the design system like the drawer search bar (Liquid Glass, Material 3 Frosted, Expressive, Material You Lite). The selected chip is a solid accent pill.
- **Dock padding**: side padding (0–48 dp) and vertical padding (0–16 dp) sliders in Dock settings.
- **Home search bar padding**: side padding (0–48 dp) and vertical padding (0–24 dp) sliders in Home Search Bar settings, right under the live preview.

### Improvements
- **Expanded drawer columns** moved from App drawer to **Foldable screen** settings, next to the two pages drawer rows. The App drawer sub-menu is now called **Icons & Animation**.

### Bug Fixes
- Fixed the category chips being drawn inside the left page of the inner screen drawer, which pushed only that page down and squeezed the chips into half the width.
- Fixed the last row of the inner screen two-pages drawer being cut off by the page dots: icons now shrink just enough for the chosen rows to fit.

### Tests
- Added `AppCategoryTest` (123 unit tests in total).

## [v1.6.12] - 2026-12-20

### New Features
- **Glass settings screen**: on the Liquid Glass and Material 3 Frosted design systems, launcher settings now sit on your blurred wallpaper with see-through glass cards, a glass top bar and search field. Text keeps the theme colour with a soft halo so it stays readable over busy wallpapers. The animated category icons are unchanged. Turn it off with **Glass settings screen** in the design system options.
- **Settings sub-menus**: groups with more than 3 options now show as a single row with a summary and open as their own page (Back or the top bar arrow returns). Covers Liquid Glass / Frosted options, Editing & Layout, Pages & Widgets, Home Search Bar, Animations & Wallpaper, the long-press popup menu, Dock Background, the drawer's Scrolling & Search and Icons, Grid & Animation, and Taskbar Options.
- **App drawer**:
  - **Remember scroll position**: the drawer reopens where you left it (including the page in the two-pages layout).
  - **Scroll bar**: thin draggable scroll bar when the A–Z scroller is off.
  - **Drawer icon size**: 80–130% of your icon size.
  - **Use app drawer**: turn it off to put every app on Home pages; new apps are added to the last page, and turning it back on restores your previous Home layout.
- **Dock icon size**: 80–130%, still shrinking when the dock runs out of room.
- **Infinite scrolling**: swipe past the last Home page to loop back to the first, and the other way.
- **Scrolling wallpaper**: the wallpaper slides as you swipe between Home pages. The launcher draws it itself, because wallpaper pickers crop the system wallpaper to the screen. If Android blocks access to the image, settings lets you pick it.
- **Rounded widget corners**: clip the widgets themselves to rounded corners, with a corner-radius slider.
- **Pixel Search** search provider: tapping the search bar opens Pixel Search, with a **Download Pixel Search** button (and a Play Store fallback) when it isn't installed.

### Bug Fixes
- Fixed the app drawer's search bar not changing style with the design system.
- Fixed section titles, slider labels and the selected option showing black text on the dark glass settings screen.

### Tests
- Added `HomeOnlyLogicTest`, `ParallaxWallpaperMathTest` and `SettingsGlassTest` (119 unit tests in total).

## [v1.6.11] - 2026-12-20

Smoother motion across Home, folders and the floating taskbar, plus playful hint animations on settings and menu icons.

### New Features
- **Folders morph out of their icon**: with the One UI morph, Spring zoom and Morph expand folder animations, the folder panel now grows out of the folder icon itself and shrinks back into it when closed. Each style keeps its own feel (smooth, bouncy, snappy).
- **Settings icon animations**: each category icon on the main settings list plays a subtle Material 3 Expressive hint of what's inside (a hop for Home, a fold for Foldable screen, a slide for Taskbar, and so on), rippling down the list every few seconds.
- **Long-press menu icon animations**: the icons in the Home, app, drawer and folder long-press menus play the same kind of hint animations when the menu opens (the eye blinks for Hide, the pin presses in for Pin to dock, etc.).

### Improvements
- **Edge-to-edge page swipes on the outer screen**: widgets and icons now slide all the way off the screen edge when swiping between Home pages, instead of being cut off by hard lines near the edges.
- **Edit home screen**: removed the jiggle effect on icons and folders.
- **Floating taskbar open/close**: the bar now opens and closes smoothly, growing out of the handle, without the delayed, deformed morph. The handle fades only once instead of animating twice.
- **Home search bar settings**: the section is now called "Home Search Bar".

### Bug Fixes
- Fixed the search bar shape choice ("Full pill" / "Rounded card") being overridden by the theme or the Liquid Glass look.
- Fixed the Material You and Default Google search bar looks still drawing as glass on Liquid Glass and Frosted themes.

## [v1.6.10] - 2026-12-19

Home folders can now be placed freely on the grid, and drops near the top of a page no longer shift your whole layout.

### New Features & Enhancements
- **Free Folder Placement on Home (`HomeLayoutEditor.kt`, `LawnchairHomeComponents.kt`, `MainActivity.kt`)**:
  - Folders stay in the exact grid cell you drop them in, just like app icons: an empty cell, onto an icon or another folder (the icons in between shift toward the nearest gap), or on another page.
  - Deleting a folder leaves a gap so nothing else moves; "Move to page" from the folder menu uses the first empty cell of the new page.
  - Existing layouts look exactly the same: folders saved before this update keep their place in the first cells until you move them.
- **Add rows on top**: on Home pages whose icons line up from the bottom, dropping an app or folder above the top row now adds a new row there. Dropping on an empty page lands in the row you dropped on.
- **Update checker (`GitHubUpdateChecker.kt`, `LawnchairSettingsScreen.kt`)**: **Settings → About** can check GitHub Releases for a newer MotoFoldcher version and opens the release download in your browser. Results are cached for the session, so reopening About doesn't call GitHub again.

### Housekeeping
- Removed a stray `temp.kt` file from the project root.

### Bug Fixes
- Fixed folders snapping back to their original place after being dragged to another cell (the outline moved, but only the page was saved).
- Fixed a drop above the top row pushing every icon and folder on the page up a row.
- Fixed a single Home page with more than 16 cells being split into two pages after a restart.

## [v1.6.9] - 2026-12-19

A performance and reliability release: smoother drags on Home, lighter frosted & Liquid Glass rendering, faster widget cards, and more dependable system actions.

### Improvements
- **Smoother Home drags (`LawnchairHomeComponents.kt`, `HomeLayoutEditor.kt`)**:
  - The "Drop here" outline now updates on its own, so moving your finger no longer redraws the whole icon grid.
  - Drop-target tracking no longer forces the whole Home screen to redraw on every frame of a drag.
- **Lighter glass effects (`Material3FrostedEngine.kt`, `LiquidGlassEngine.kt`)**:
  - Frosted wallpaper backdrop, frosted acrylic bevel and the Liquid Glass rim reuse their shapes and shaders instead of rebuilding them every frame (the Liquid Glass rim redraws constantly while you tilt the phone).
  - The frosted wallpaper backdrop now stays aligned with the wallpaper while surfaces slide or zoom.
  - Haze blur and glass styles are only rebuilt when their settings change.
- **Settings off the main thread (`FoldPreferences.kt`)**: launcher settings are read in the background, and saves that change nothing no longer refresh the screen.
- **Faster widget cards (`WidgetPickerSheet.kt`)**: the installed-widget list is cached (refreshed when Android reports a change) and widget names load in the background.
- **App list (`AppIconCache.kt`)**: apps now come from the same system launcher list your phone's own launcher uses (with the previous method as a fallback), and icons use each launcher entry's own icon.
- **Notification shade & Quick Settings (`MainActivity.kt`, `TaskbarAccessibilityService.kt`)**: open through the accessibility service when the Taskbar Accessibility Service is on, which is more reliable on newer Android; otherwise the previous method is used.
- Removed a duplicate icon-pack preload and made the hidden wallpaper-zoom call look itself up only once (and stop trying if Android blocks it).

### Bug Fixes
- Fixed icons that were removed, hidden, moved to the dock or into a folder still acting as invisible drop targets on Home, in folders and on the dock.

## [v1.6.8] - 2026-12-19

Home icons now stay exactly where you drop them, the inner screen two-pages App Drawer gets proper search and swipe-to-close behaviour, scrollable widgets no longer trigger the drawer, the outer screen Edit mode keeps true proportions, and the floating taskbar App Drawer gets smooth, distinct opening animations.

### New Features & Enhancements
- **Free Icon Placement on Home (`HomeLayoutEditor.kt`, `LawnchairHomeComponents.kt`, `MainActivity.kt`, `FoldPreferences.kt`, `LauncherBackupManager.kt`)**:
  - Icons stay in the exact grid cell you drop them in instead of snapping back next to the other icons. Empty cells are kept.
  - Lifting or removing an icon leaves a gap, so no other icon moves.
  - Dropping onto another icon takes its cell and only shifts the icons between it and the nearest empty cell. Dropping onto a full page moves the last icon to the next page.
  - Gaps are saved in your layout and in backups; existing layouts and backups load exactly as before.
- **Two-Pages App Drawer Search (`LawnchairAppDrawer.kt`, `DrawerPagesMath.kt`)**:
  - Both panes keep **3 rows** while the search keyboard is open (previously 2). Icons shrink slightly only if 3 rows don't fit.
  - **Reflow animation**: when the row count changes (keyboard opening/closing) or search results filter, apps glide to their new spot; apps moving to the other pane fade out and back in where they land.
- **Floating Taskbar App Drawer Animations (`TaskbarOverlayHost.kt`, `DrawerTransitionMath.kt`, `LawnchairSettingsScreen.kt`)**:
  - Each option now has its own card-sized motion: **Supernova** grows from 82% and fades in place, **M3 Expressive** springs up out of the taskbar with a slight overshoot and row-by-row pop-in, **OneUI** rises a short distance and fades in, **Classic** slides up from below the screen.
  - The dim and blur behind the drawer now animate with the card instead of appearing instantly.
  - The taskbar animation picker shows taskbar-specific descriptions.

### Bug Fixes
- **Home**:
  - Fixed scrolling inside a scrollable widget (lists, scroll views, card stacks) opening the App Drawer and cancelling the scroll. Swipes on non-scrolling widgets and empty space still work as before.
  - Fixed the outer screen **Edit home screen** view squeezing the page into different proportions. The page now keeps its real Home layout and is only scaled down, centred above the edit toolbar.
  - Fixed a single Home page with gaps losing its gaps after a restart.
- **Inner Screen App Drawer (two pages)**:
  - Fixed searched apps showing on both the left and right panes (and the last page repeating when the page count was odd).
  - Fixed swipe-down-to-close being hit or miss: it now works anywhere on the spread, follows your finger, uses your real flick speed, and no longer cancels halfway through.
- **Taskbar App Drawer**: Fixed the opening animation skipping its start (pause, then jump) and the oversized, warped-looking first frames.

### Tests
- Added `HomeFreePlacementTest` (15 tests) and `DrawerPagesMathTest` (5 tests), plus 3 new `DrawerTransitionMathTest` tests (89 unit tests in total).

## [v1.6.7] - 2026-12-19

Reworks Home folder drag & drop (drag apps in, out, and freely around inside folders, across folder pages), makes every App Drawer transition visibly distinct, gives the taskbar drawer its own animated transition, and adds two-finger swipe gestures plus a lock screen action.

### New Features & Enhancements
- **Folder Drag & Drop (`HomeLayoutEditor.kt`, `LawnchairHomeComponents.kt`, `MainActivity.kt`)**:
  - Drag an app from Home, the Dock, or the App Drawer onto a folder to add it. Hovering over a folder for a moment springs it open so you can place the app exactly where you want.
  - Drag an app **out** of an open folder: the folder closes as soon as you leave its panel and the app can be dropped on Home, the Dock, another folder, or Remove ("Removed from folder"). Folders left empty are deleted automatically.
  - **Free reordering inside folders**: icons shift live around the dragged app (a faded silhouette marks where it will land), and dropping saves exactly the order you saw.
  - **Move between folder pages**: hold the dragged app near the left or right edge of a paginated folder to flip pages (repeats while held, with haptic feedback).
  - Long-pressing an app inside a folder now opens the full app menu (Widgets, Pin to dock, Add to Home, Hide, Edit icon, Remove from folder).
- **Distinct App Drawer Transitions (`DrawerTransitionMath.kt`, `MainActivity.kt`, `LawnchairAppDrawer.kt`)**:
  - **Supernova Depth & Blur**: the drawer zooms in and fades while Home falls back to 0.85x and blurs (blur on Android 12+).
  - **M3 Expressive Spring**: bouncy slide-up with app rows popping in one after another.
  - **OneUI Depth Slide**: short rise and fade while Home lifts up and darkens.
  - **Classic Vertical Slide**: plain 1:1 slide with no fade, zoom, scrim or bounce.
  - Every style also applies while dragging the drawer with your finger, and the selected style's spring is now used when you let go.
- **Taskbar Drawer Transitions (`TaskbarOverlayHost.kt`)**:
  - The floating taskbar App Drawer now animates open **and** closed using its own **Taskbar drawer transition** setting (previously it had no animation and the setting was ignored). Launching an app still closes it instantly.
- **Two-Finger Swipe Gestures & Lock Screen Action (`MainActivity.kt`, `FoldPreferences.kt`, `TaskbarAccessibilityService.kt`, `LawnchairSettingsScreen.kt`)**:
  - New configurable **two-finger swipe up** (default: Search) and **two-finger swipe down** (default: Notifications) gestures.
  - New **Lock screen / Sleep device** gesture action (requires the Taskbar Accessibility Service).

### Bug Fixes
- **Folders**:
  - Fixed tapping an app inside a folder launching it twice.
  - Fixed dropping an app from the App Drawer onto Home also silently removing it from unrelated folders.
  - Fixed apps dragged from a folder to the Dock or Remove staying inside the folder.
  - Fixed Home pages flipping underneath an open folder while flipping folder pages at the edge.
- **App Drawer**: Fixed the drawer's release animation being fought by a second, hard-coded spring when opening by swipe or pulling it closed.
- **Android 17 (API 37) (`FoldPosture.kt`, `LiquidGlassEngine.kt`, `proguard-rules.pro`)**: Display rotation is now read through `DisplayManager` (with safe fallbacks) and ProGuard keep rules were added for platform transition callbacks.

### Tests
- Added `HomeFolderDragTest` (20 tests) and `DrawerTransitionMathTest` (10 tests).

## [v1.6.6] - 2026-12-18

Introduces customizable row counts (3 to 7 rows) for the "Two pages" foldable app drawer, transparent search pill surface rendering for crystal-clear frosted icon backdrops, keyboard IME height compensation, and floating taskbar overlay fixes.

### New Features & Enhancements
- **Customizable Two Pages Drawer Rows (`FoldPreferences.kt`, `LawnchairAppDrawer.kt`, `FoldableSettingsSheet.kt`)**:
  - Added **Two pages drawer rows** setting (`unfoldedDrawerPagesRows`) allowing users to select 3, 4, 5, 6, or 7 rows of app icons per page spread on the unfolded inner display.
  - Dynamically calculates page spread chunking (`filteredApps.chunked(perPane)`) so all chosen rows render without truncating or leaving empty gaps.
- **Crystal-Clear Frosted Search Bar Backdrop Overlay (`LawnchairAppDrawer.kt`)**:
  - Updated `Surface` rendering in `searchPill()` to use `color = Color.Transparent`, preventing solid surface color fills from obscuring the Haze 2 backdrop.
  - App icons and text labels gliding underneath the search bar remain **100% visibly frosted, blurred, and readable behind the search pill**.

### Bug Fixes
- **Software Keyboard Inset & Top Clearance Fixes (`LawnchairAppDrawer.kt`, `TaskbarOverlayHost.kt`)**:
  - Dynamically caps `rowsPerPane` to 2 rows when the virtual keyboard opens, preventing app tiles from being trapped behind the keyboard or search bar.
  - Adjusted top clearance padding (`pagePaneTopClearanceDp = 52.dp`) so top row icons sit comfortably inside the sheet card without clipping against top drag handle pills or rounded corners.
  - Fixed floating taskbar app drawer container height (`fillMaxHeight(1.0f)` when keyboard is active) to eliminate card collapsing.

## [v1.6.5] - 2026-12-17

Introduces Material 3 Expressive animated page indicator dots, frosted translucent search bar backdrop overlays across all screen modes, and horizontal-only paging for the "Two pages" foldable app drawer.

### New Features & Enhancements
- **Material 3 Expressive Animated Page Dots (`ExpressivePageDot`)**:
  - Replaced static dot indicators across the launcher with spring-loaded M3E page indicators (`ExpressivePageDot`). Active page dots expand into an expressive pill shape (`18.dp` width) with M3E Fast Spatial spring motion and snappy zero-bounce color transitions.
  - Applied across Home Workspace pages (`PageDotsRow`), paginated folder popups (`HomeFolderPopupOverlay`), and two-pages horizontal app drawer.
- **Frosted Translucent Search Bar Overlay (`LawnchairAppDrawer.kt`, `TaskbarOverlayHost.kt`)**:
  - Updated search bar backdrop in both the inner screen App Drawer and Floating Taskbar App Drawer with `material3FrostedBackdrop(enabled = true)` and `0.22f` tint alpha.
  - As app icons scroll underneath the search pill, their shapes, colors, and labels remain **100% visibly frosted, blurred, and crystal clear behind the search bar**.
- **Horizontal-Only Paging for "Two Pages" Foldable Drawer (`FoldPreferences.kt`, `LawnchairAppDrawer.kt`)**:
  - Updated Foldable Screen Settings $\rightarrow$ Drawer layout: **"Two pages (Horizontal)"** (`FoldDrawerLayout.PAGES`).
  - Set `userScrollEnabled = false` on inner page grids, guaranteeing 100% horizontal-only page swiping with zero vertical scrolling when typing or tapping search.

### Bug Fixes
- **Keyboard Inset & Taskbar Double-Padding Fix (`LawnchairAppDrawer.kt`, `TaskbarOverlayHost.kt`)**:
  - Fixed `bottomOverlayClearanceDp` calculation (`98.dp + effectiveImePadding`) so app tiles scroll cleanly above the search pill when the software keyboard opens.
  - Added `respectImePadding = false` when hosted in `TaskbarOverlayHost.kt` to eliminate double-counted keyboard insets.

## [v1.6.4] - 2026-12-17

Adds GPL-3.0 FOSS license compliance, Fastlane Android metadata structure, and IzzyOnDroid F-Droid repository inclusion readiness.

### Compliance & Open Source
- **GNU General Public License v3.0 (`LICENSE`)**:
  - Added official GPL-3.0 open-source license file to root project repository for F-Droid and IzzyOnDroid repository compliance.
- **Fastlane Metadata Structure (`fastlane/metadata/android/en-US/`)**:
  - Added structured `title.txt`, `short_description.txt` ($\le$ 80 chars), and `full_description.txt` for automated F-Droid client index parsing.

## [v1.6.3] - 2026-12-17

Introduces live vector shape previews in Icon Shape settings, smooth Material 3 Expressive spring dropdown expansion across all sub-menus, wallpaper storage access permission prompts, and decluttered gesture settings.

### New Features & Enhancements
- **Live Vector Icon Shape Previews in Sub-Menu (`LawnchairSettingsScreen.kt`)**:
  - Refactored **Icon shape** into a compact `SubMenuOptionRow` + `OptionSelectorCard` control (matching commit `5f3bc2a`).
  - Added live vector shape previews (`IconShapePreview`) next to each option label (Circle, Squircle, Rounded Square, Clover, Cookie, Pill, Gem, System Default).
- **Smooth Material 3 Expressive Sub-Menu Dropdown Animations (`LawnchairSettingsScreen.kt`)**:
  - Wrapped all option selector cards in M3E spring `AnimatedVisibility` dropdown expansion (`expandVertically(M3ExpressiveMotion.defaultSpatial()) + scaleIn(0.94f)`), giving every sub-menu option a silky smooth spring expansion and collapse.
- **Storage & Media Permission Prompt for Wallpaper Backup (`AndroidManifest.xml`, `BackupRestoreScreen.kt`)**:
  - Added `READ_MEDIA_IMAGES`, `READ_EXTERNAL_STORAGE`, and `MANAGE_EXTERNAL_STORAGE` permissions.
  - Added a dedicated Material 3 Expressive prompt card in **Settings $\rightarrow$ Backup & Restore** (*"Storage access needed for wallpaper"*) with a **Grant** action button to enable capturing system wallpapers.
- **Material 3 Expressive Opportunities Implemented (`LawnchairSettingsScreen.kt`, `BackupRestoreScreen.kt`, `M3ExpressiveComponents.kt`)**:
  - **Opportunity 2**: Integrated `LinearWavyProgressIndicator` during backup/restore operations.
  - **Opportunity 3**: Added interactive corner radius morphing (`24.dp` -> `12.dp`/`14.dp`) on button press states.
  - **Opportunity 5**: Added uppercase monospace eyebrow tags (`THEME · LIQUID GLASS & FROSTED`, `HOME · DOCK & QSB`, `BACKUP · SYSTEM & WALLPAPER`) above settings category cards.
  - **Opportunity 6**: Replaced line dividers inside settings cards with divider-free tonal containers (`surfaceContainerLow` / `surfaceContainerHigh`) and `2dp` gaps (`SETTINGS_CARD_GAP_DP`).

### Cleanup
- **Decluttered Gestures Settings (`LawnchairSettingsScreen.kt`)**:
  - Removed redundant `Swipe down on home screen` (`swipeDownAction`) and `Home button on home screen` (`homeButtonAction`) option rows.

## [v1.6.2] - 2026-12-17

Introduces a revamped Desktop Overview Mode with screen-aware page sizing, compact cover screen page manager cards with Home icon badges, top sheet clearance for Supernova App Drawer depth transitions, and restored Liquid Glass tilt-reactive sensor lighting.

### New Features & Enhancements
- **Desktop Page Overview & Page Manager (`LawnchairHomeComponents.kt`, `MainActivity.kt`)**:
  - Added an interactive **Desktop Overview Mode** featuring 3D depth scaling and peeking adjacent pages (`N-1` on the left, `N+1` on the right).
  - Added a compact **Page Manager Row** (`OverviewPageManagerRow`) above the bottom action toolbar showing scrollable page cards (`Page 1`, `Page 2`, ...) with Home icon badges (`[🏠]`) to set the default main Home screen (`defaultHomePageIndex`).
  - Added **"Edit home screen"** (`Icons.Outlined.Home`) option to the Home screen long-press popup menu (`LawnchairHomeOptionsPopup`).
- **Screen-Aware Cover Display Sizing (`LawnchairHomeComponents.kt`)**:
  - Dynamically calculates viewport padding (`20.dp` on cover screen vs `48.dp` on unfolded screen) and scale (`0.90x` on cover screen vs `0.85x` on unfolded screen) so the active workspace card is perfectly proportioned on narrow outer cover screens without being squished.
  - Kept bottom floating action toolbar (**Style**, **Widgets**, **Settings**) 100% intact.
- **Supernova Top Sheet Clearance & 50% Blur Sync (`LawnchairAppDrawer.kt`, `MainActivity.kt`)**:
  - Applied top clearance padding (`topSheetPaddingDp = 48.dp`) to `LawnchairAppDrawer` when depth animations are active, keeping the top area of the Home desktop permanently exposed above the rounded top sheet of the drawer card.
  - Aligned Supernova commit `006aafd` backdrop blur so Haze 2 and dark wallpaper scrim activate smoothly when the App Drawer passes 45-50% progress.

### Performance & Motion Fixes
- **Restored Smooth Liquid Glass Gravity Light Source (`LiquidGlassEngine.kt`)**:
  - Updated low-pass smoothing (`LOW_PASS_ALPHA = 0.48f`) and high-refresh emit interval (`ACTIVE_EMIT_INTERVAL_MS = 16L`), eliminating sensor low-pass lag so tilt-reactive specular highlights follow wrist movements with 60–120 FPS fluid response.

## [v1.6.1] - 2026-12-17

Introduces OneUI and Material 3 Expressive opening and closing animations across App Opening, Folder Opening, and App Drawers, along with dual-layer pre-launch Compose morphing, gesture slide toggles, taskbar drawer decoupling, and smooth return-to-home spring transitions.

### New Features
- **Samsung OneUI & Material 3 Expressive Animations (`FoldPreferences.kt`, `MainActivity.kt`, `LawnchairHomeComponents.kt`)**:
  - Added **`OneUI Spring Zoom`** for App Opening (`AppOpenAnimation.ONE_UI_SPRING_ZOOM`): Icon spring scale-up out of the clicked 2D icon position with desktop depth zoom-out (`0.90x`) and dark wallpaper scrim.
  - Added **`OneUI Icon Morph`** for Folder Opening (`FolderOpenAnimation.ONE_UI_MORPH_ICON`): 1:1 morph expansion directly out of the clicked folder icon's coordinates on the Home grid.
  - Added **`OneUI Depth Slide`** for Launcher App Drawer (`DrawerOpenAnimation.ONE_UI_DEPTH_SLIDE`): Slide-up drawer sheet with desktop depth scale-down (`0.88x`) and dark translucent wallpaper scrim (`45%`).
  - Added **`Lawnchair Gesture Zoom`** (`AppOpenAnimation.LAWNCHAIR_GESTURE_ZOOM`): AOSP Lawnchair Floating Surface & SystemUI `GestureNavContract` return-home transition.
- **Dedicated Floating Taskbar App Drawer Settings (`FoldPreferences.kt`, `TaskbarOverlayHost.kt`, `LawnchairSettingsScreen.kt`)**:
  - Added **Floating taskbar app drawer animation** (`taskbarDrawerAnimation: DrawerOpenAnimation`), decoupling Taskbar App Drawer animation settings from the main launcher App Drawer.
- **Swipe-Up Gesture Slide Animation Toggle (`FoldPreferences.kt`, `MainActivity.kt`, `LawnchairSettingsScreen.kt`)**:
  - Added **Swipe up gesture slide animation** toggle (`drawerEnableSwipeGlideAnimation`). When disabled, swiping up on Home immediately executes a clean animated reveal using the selected `drawerOpenAnimation` spring curve without locking into 1:1 finger dragging.

### Improvements & Bug Fixes
- **Dual-Layer Pathway 2 + Pathway 4 App Launch Engine (`MainActivity.kt`)**:
  - Added an 80ms GPU pre-launch Compose morph frame buffer that scales down the desktop and expands the clicked icon before `startActivity` executes, guaranteeing 100% visible OneUI animations on Samsung Knox / One UI 6.1/7/8/9 devices and custom ROMs (OnePlus, Pixel, Xiaomi).
  - Attached `intent.sourceBounds`, `com.samsung.android.extra.TASK_BOUNDS`, and `android.intent.extra.GESTURE_NAV_CONTRACT` intent extras for SystemUI gesture navigation return-home window morphing.
  - Executed `overrideActivityTransition` before `startActivity` on Android 14+ (API 34+) and `overridePendingTransition` after `startActivity` on Android 10–13 (API < 34).
- **Smooth Folder Closing Exit Transition (`LawnchairHomeComponents.kt`)**:
  - Synchronized `fadeOut` and `scaleOut` spring physics (`stiffness = 380f`, `dampingRatio = 0.85f`) in `cardExit` for `FolderOpenAnimation.ONE_UI_MORPH_ICON`, eliminating premature opacity truncation when closing folders.
- **Smooth Return-to-Home Spring Animation (`MainActivity.kt`)**:
  - Added an elastic `homeReturnProgress` spring transition (`dampingRatio = 0.76f`, `stiffness = 380f`) on `homeReturnSignal` (`onResume` / `onNewIntent`). Desktop expands back from `0.92x` to `1.0x` while the dark wallpaper scrim fades out (`28%` -> `0%`), eliminating return-home visual jank.

## [v1.6.0] - 2026-12-16

Introduces an embedded Icon Pack picker sub-page with live 4-icon sample previews, Google Feed overscroll gesture support, decluttered Home & Search Bar settings sub-menus, fixed Compose popup animation lifecycles, and guarded foldable controls.

### New Features
- **Smooth IME-Animated Bottom App Drawer Search Bar (`LawnchairAppDrawer.kt`)**:
  - When a bottom search bar position is selected (`settings.drawerSearchAtBottom` or `settings.searchBarPlacement != SearchBarPlacement.TOP`), the App Drawer search bar smoothly animates upward above the software keyboard using a spring-loaded IME inset tracker (`animateDpAsState` with `WindowInsets.ime`).
  - Simultaneously animates the scrollable app grid's bottom content clearance so search results remain fully visible and accessible above the search bar.
- **Embedded Icon Pack Sub-Menu with Live 4-Icon Previews (`AppIconCache.kt`, `LawnchairSettingsScreen.kt`)**:
  - Embedded the Icon Pack selector directly as a sub-page within Theme & Icon Pack settings.
  - Automatically loads and displays a **live 4-icon sample grid** (`loadIconPackSampleIcons`) for installed third-party icon packs so users can preview icon aesthetics before applying.
- **Decluttered Home & Search Bar Settings Sub-Menus (`LawnchairSettingsScreen.kt`)**:
  - Replaced long expanded radio-button lists (`searchBarLook`, `searchBarProvider`, `searchBarPlacement`, `searchBarCornerStyle`, `homeSwipeAnimation`, `appOpenAnimation`, `popupMenuAnimation`, `folderPopupMode`, `folderOpenAnimation`) with compact `SubMenuOptionRow` controls showing the current option label & chevron.
  - Tapping opens a sleek `OptionSelectorCard` that dismisses automatically upon selecting an option.
- **Google Feed Overscroll Swipe Gesture (`FoldPreferences.kt`, `LawnchairHomeComponents.kt`, `LauncherBackupManager.kt`)**:
  - Added an `enableGoogleFeed` preference saved to DataStore and backed up in `.lawnchair` files.
  - Swiping right past page 0 on the main home screen automatically triggers the Google App / Feed (`com.google.android.googlequicksearchbox`).
- **Foldable Feature Guards (`LawnchairSettingsScreen.kt`)**:
  - Guarded foldable-specific UI options (split-screen app pairs, unfolded column grid sliders, dual-pane options) behind `isFoldableDevice` to ensure clean layout presentation across both foldable and standard phone displays.

### Bug Fixes
- **Compose AnimatedVisibility Initial State Suppression Fix (`LawnchairHomeComponents.kt`)**:
  - Initialized `LawnchairHomeOptionsPopup` and `HomeFolderPopupOverlay` using `remember { MutableTransitionState(false) }` to prevent Jetpack Compose from suppressing initial enter transitions when opening popups or folders.

## [v1.5.3] - 2026-12-15

Fixes an issue where the inner-screen foldable opening animation could randomly play on the outer cover screen when unlocking the device.

### Bug Fixes
- **Fixed Inner-Screen Fold Opening Animation Triggering on the Outer Screen (`FoldTransitionEngine.kt`, `MainActivity.kt`, `LawnchairHomeComponents.kt`)**:
  - Restricted `rememberFoldTransitionState` via `shouldStartFoldOpeningAnimation` so the foldable opening animation only runs on a genuine foreground, unlocked unfold onto the inner large screen (`false -> true`) or an explicit Settings preview on the inner display.
  - Prevented `true -> false` transitions (folding shut or unlocking on the outer screen after previously using the inner display) from starting any opening animation on the cover screen.
  - Added lifecycle (`ON_STOP`) and `KeyguardManager.isKeyguardLocked` guards to immediately cancel and settle in-flight fold transitions when the device locks or backgrounds, preventing paused animations from unfreezing on unlock.
  - Guarded `WaveFoldOverlay`, cover-screen `HomeIconGridPane`, cover-screen `LawnchairDock`, and the Foldable Settings **"Try it"** action so inner-screen fold effects never render on the outer cover screen.
- **Unit Tests (`FoldableLogicTest.kt`)**: Added unit test coverage verifying outer-screen unlocks, folding shut, lockscreen/stopped transitions, genuine foreground unfolds, and inner-screen preview replays.

## [v1.5.2] - 2026-12-15

Introduces the persistent floating taskbar for foldable screens, a toggleable Taskbar App Drawer, a new Liquid Glass AGSL aesthetic across the Dock, Search Bar, and App Drawer, and pixel-exact frosted wallpaper backdrops powered by Haze 2.

### New Features
- **Persistent Floating Taskbar (`TaskbarOverlayHost.kt`)**: Added a true One UI-style persistent floating taskbar that stays visible across apps. Includes real-time recents, animated dock translation, and its own blurred wallpaper snapshot to theme seamlessly.
- **Liquid Glass Aesthetic & Frosted Wallpapers (`Material3FrostedEngine.kt`)**: 
  - Overhauled Frosted Glass rendering with a 3-pass separable Gaussian wallpaper blur and an AGSL acrylic shader (scattering, frosted bevel, and translucent ice-white rim).
  - Automatically loads and caches a fallback custom wallpaper using the Photo Picker if `WallpaperManager` restricts reads on Android 13+.
- **Liquid Glass App Drawer (`LawnchairAppDrawer.kt`)**: Re-tuned the App Drawer to support the `Liquid Glass` translucent plate look, ensuring app labels remain legible over busy wallpapers while maintaining a rich frosted backdrop.
- **Taskbar App Drawer & Toggle (`TaskbarOverlayHost.kt`, `LawnchairSettingsScreen.kt`, `FoldPreferences.kt`, `LauncherBackupManager.kt`)**: Integrated a screen-aligned, floating, blurred App Drawer inside the Taskbar overlay window matching the main Launcher UI, along with a **Taskbar app drawer** toggle in Taskbar Settings (enabled by default, persisted in DataStore and `.lawnchair` backups) to turn the All Apps button and floating drawer on or off.

### Bug Fixes
- Removed the horizontal shadow cutout line below icons in the translucent Frosted Glass and Liquid Glass floating taskbar by disabling `shadowElevation` and `tonalElevation` on translucent taskbar surfaces.
- Decoupled in-app Liquid Glass & Frosted Glass from the OEM `isCrossWindowBlurEnabled` flag so the Dock, Google Search Bar, and Popups always theme beautifully even when system-wide window blur is disabled (e.g. on Samsung One UI).
- Hidden the persistent taskbar on the lock screen, over the cover screen, and when the screen turns off.
- Fixed taskbar app drawer label contrast issues and eliminated random taskbar hiding bugs.

## [v1.5.0] - 2026-12-14

Full **Material 3 Expressive** UI, component, shape, typography, and motion transformation built on official Material 3 `1.5.0` (`MaterialExpressiveTheme` + `MotionScheme.expressive()`) and `androidx.graphics:graphics-shapes:1.1.0`, following [`canine-labs/m3-expressive-design-md`](https://github.com/canine-labs/m3-expressive-design-md/blob/main/DESIGN.md) and [`edenkollcinaku/ExpressiveUI`](https://github.com/edenkollcinaku/ExpressiveUI).

### New Features & UI Overhaul
- **Official Material 3 `1.5.0` Expressive Theme & 6-Spring Physics (`M3ExpressiveMotion.kt`)**:
  - Upgraded to Compose BOM `2026.06.00`, `androidx.compose.material3:material3:1.5.0`, and `androidx.graphics:graphics-shapes:1.1.0`.
  - Wrapped both `MainActivity` and `TaskbarOverlayHost` in `ExpressiveLauncherTheme` (`MaterialExpressiveTheme` + `MotionScheme.expressive()` + emphasized editorial typography + M3E shape tokens).
  - Replaced legacy `tween()` transitions across Settings, Home Popups, Context Menus, Folders, Widget Picker, Welcome Onboarding, and the Floating Taskbar with canonical M3E **Spatial** (`default 0.8/380`, `fast 0.6/800`, `slow 0.8/200`) and **Effects** (`default 1.0/1600`, `fast 1.0/3800`, `slow 1.0/800`) springs.
- **Material 3 Expressive Component Library (`M3ExpressiveComponents.kt`)**:
  - **`ExpressiveButton`**: XS–XL (`32dp`–`64dp`) sizing scale with `48dp` minimum interactive touch targets, full-pill → rounded-square press morph on `fastSpatial`, color on `fastEffects`, and haptics.
  - **`ExpressiveConnectedButtonGroup`**: `2dp` inner gap, full-pill outer ends, `8dp → 4dp` pressed inner morph, full-pill selected morph, and subtle press width expansion "bump" — applied to Color Mode, Taskbar Auto-Hide Delay, and Folder Window Layout.
  - **`ExpressiveSwitch` & `ExpressiveSlider`**: authentic `52×32dp` morphing `16→24→28dp` thumb switches with Check/Close glyphs and thick `16dp` pill-track sliders with `6dp` handle gaps, vertical pill handles, stop dots, and haptic ticks across all Settings & Foldable Settings screens.
  - **`ExpressiveFloatingToolbar`**: vibrant `64dp` full-pill floating toolbar with level-3 elevation and morphing `48dp` buttons for Home overview actions.
  - **`ExpressiveSegmentedColumn` / `ExpressiveSegmentedRow` & `ExpressiveMenuShapes`**: Android 16 / M3E grouped settings cards (`24dp` outer / `6dp` inner / `2dp` gaps) and segmented popup/context menu rows (`12dp` outer / `4dp` inner / `2dp` gaps).
  - **Genuine `RoundedPolygon` Contrasting Shapes (`M3ExpressivePolygons`) & `ExpressiveLoadingIndicator`**: `Cookie9Sided`, `Cookie12Sided`, `Clover4Leaf`, `SoftBurst`, `Sunny`, and `Gem` silhouettes for Settings hero badges, active accent swatches, icon shapes, and the App Drawer A–Z scroller bubble, plus Material 3 `1.5.0`'s morphing polygon `ContainedLoadingIndicator` in Backup/Restore and Widget Picker.
- Added credits in **Settings → About** and `README.md` for `canine-labs/m3-expressive-design-md` and `edenkollcinaku/ExpressiveUI`.
- Verified with **34 passing unit tests** (`FoldableLogicTest`).

## [v1.4.2] - 2026-12-14

Refines home screen widget backdrops so compact non-square widgets (such as Google Clock and Google Weather) and full card widgets (such as Calendar, NPR, and Watchlist) all render inside razor-sharp, tightly fitted analytical Liquid Glass & Material 3 Frosted frames.

### Improvements & Bug Fixes
- **Tight-Bounds Analytical Widget Glass & Frosted Frames (`WidgetSilhouetteEngine.kt`, `WidgetPickerSheet.kt`)**:
  - Added ultra-lightweight live visible content-bounds extraction (`WidgetBoundsExtractor` & `WidgetBoundsMath`) that measures each widget's true painted height and width on layout, resize, and `RemoteViews` updates with zero persistent bitmap memory.
  - Replaced stretched full-cell widget boxes with a 3-layer native-DPI analytical vector frame tightly fitted to each widget's real dimensions plus a clean symmetrical `7dp` translucent glass border cushion (clamped safely within widget spacing), delivering identical crisp corner geometry and specular rims across compact non-square widgets and full card widgets alike.
- Verified with **33 passing unit tests** (`FoldableLogicTest`).

## [v1.4.1] - 2026-12-14

Fixes global Launcher Design System application across all 4 styles, resolves `.lawnchair` backup widget restoration on fresh non-foldable & Android 17 devices, and removes remaining foldable-only UI options on standard phones.

### Bug Fixes
- **Fixed Global Launcher Design System Theming**:
  - Updated `withLauncherStyle` so switching to **Liquid Glass**, **Material 3 Frosted**, **Material 3 Expressive**, or **Material You Lite** cleanly resets sticky per-surface tints/opacities, updates Dock/Drawer opacity defaults, enables the Dock panel across all 4 styles, and updates the Search Bar look & corner style globally.
  - Updated `HostedWidgetCard` so **Liquid Glass** automatically applies its optical glass plate & AGSL tilt-reactive specular rim (not just Material 3 Frosted), while **Material 3 Expressive** and **Material You Lite** apply their respective tonal elevation or crisp `16dp` bordered card styles when widget backdrops are enabled.
  - Refined `ThemedPanel`, Home folders (`HomeFolderTile`), Bottom/Side Dock, App Drawer sheet & floating search pill, Widget Picker sheet, and Floating Taskbar overlays so all 4 design systems look distinct and apply globally (removing conflicting opaque borders over `liquidGlassLensRim` and stopping Expressive/Lite App Drawers from staying translucent).
- **Fixed `.lawnchair` Backup Widget Restore on Fresh Devices (Galaxy S20, OnePlus 13R / Android 17)**:
  - Added `<action android:name="android.appwidget.action.APPWIDGET_UPDATE" />` to `<queries>` in `AndroidManifest.xml` so Android 11+ package visibility can discover installed third-party widget providers during restore.
  - Added interactive `ACTION_APPWIDGET_BIND` approval queueing in `BackupRestoreScreen` when Android blocks silent `bindAppWidgetIdIfAllowed` on fresh installs, plus profile-aware binding, SQLite `-wal`/`-shm` sidecar extraction, `itemType == 5` custom widget support, and 3-tier provider matching (`WidgetProviderMatcher`) with non-foldable page/pane normalization.
- **Hidden Remaining Foldable-Only Options on Non-Foldable Devices**:
  - Hid **"App Pair quick button"** (both in Home & Search Bar settings and inside `LawnchairQsbBar`), **"Launch App Pair"** gesture actions, **"Split-screen App Pair"** pickers, **"Enable in the outer screen"** taskbar toggle, and cover/unfolded/pane-swap wording across Home, Dock, Gestures, Taskbar, and Backup/Restore settings on non-foldables.
  - Updated `TaskbarRecentsResolver.shouldShowTaskbarOverlay` so non-foldable phones show the Floating Taskbar across apps when enabled without needing the hidden outer-screen toggle, while still hiding on Home and Lock Screen.
- Verified with **32 passing unit tests** (`FoldableLogicTest`).

## [v1.4.0] - 2026-12-13

Brings real hardware-accelerated **Liquid Glass** (ported from `QWEA0/Liquid-Glass-Android`) and **Material 3 Frosted** (ported from `marodriguezd/material-3-frosted` with Haze 2 + Android 12+ cross-window wallpaper blur) to the main release, along with full design-system synchronization across the Dock, Google Search Bar, App Drawer, Folders, Widget Cards, and Popup Menus.

### New Features
- **QWEA0 Liquid Glass Engine (`LiquidGlassEngine.kt`)**:
  - Real API 33+ AGSL `RuntimeShader` rounded-rectangle SDF optical lens rim with numerical gradient normals, inverse-power bezel thickness falloff, dual symmetric specular corner lobes (incident + internal back-wall reflection), sweeping liquid caustic gloss, and prismatic RGB chromatic dispersion fringe (with graceful fallback on Android 10–12).
  - Lifecycle-aware **60 fps Tilt-Reactive Gravity Sensor Lighting** (`rememberLiquidLightDirection`) with display-rotation remapping, handheld viewing-angle amplification, and draw-phase `ShaderBrush` updates (zero Compose recomposition overhead; sensors pause automatically when the launcher isn't resumed).
  - Real-time **Haze 2 `hazeGlass`** optical refraction and chromatic aberration over Home icons/widgets and scrolling App Drawer apps.
- **Material 3 Frosted Engine (`Material3FrostedEngine.kt`)**:
  - Real-time **Haze 2 `hazeBlur`** (`dev.chrisbanes.haze:*:2.0.1`) with live Material 3 tonal tinting, subtle acrylic frosted grain, and translucent wallpaper-safe backdrop layering on the App Drawer sheet, floating transparent App Drawer search pill, Home Options Popup, Open Folder windows, and Widget Picker.
  - Platform Android 12+ **Cross-Window Wallpaper Blur** (`LauncherWindowBlurEffect` & `PopupWindowBlurEffect` using `FLAG_BLUR_BEHIND` with AOSP-capped quantized blur-behind radius) that smoothly blurs the live wallpaper as you swipe up the App Drawer or open folders and popups.
  - Dedicated **Reduce transparency** accessibility toggle with automatic high-contrast opaque Material 3 fallback, decoupled from OEM `WindowManager.isCrossWindowBlurEnabled` so in-app Liquid Glass & Frosted always render reliably on Samsung One UI.
- **Per-Surface & Global Design System Controls**:
  - Added **Liquid Glass** and **Material 3 Frosted** directly to **Dock Settings → Dock background style & color**, **App Drawer Settings**, and **Home & Search Bar Settings → Google Search widget look** (with official 4-color Google G, mic & Lens icons on the Liquid Glass search pill).
  - Switching **Launcher Design System** (`withLauncherStyle`) now immediately synchronizes the Dock, Google Search Bar, App Drawer, Folders, Widget Cards, and all Popup Menus (including the App Drawer overflow menu), while still allowing per-component customization afterwards.
  - Added **Optical blur depth**, **Refraction & chromatic dispersion**, **Tilt-reactive specular light**, and **Reduce transparency** controls under **Settings → Theme & Icon Pack** with full DataStore and `.lawnchair` backup persistence.
- Verified with **31 passing unit tests** (`FoldableLogicTest`).

## [v1.3.2] - 2026-12-13

Polishes bottom-edge App Drawer fling responsiveness, balances unfolded inner screen Dock & Search Bar pill dimensions, and fixes Widget Picker sheet width & stretched preview thumbnails on foldables.

### Bug Fixes & Polish
- **Fixed Bottom-of-Screen App Drawer Fling**: Evaluated fast single/two-frame upward flings before exiting on pointer release and preserved initial upward velocity (`overallVelY`) into interactive 1:1 finger tracking, so quick flicks starting at the bottom of the screen (across the Dock or Search Bar) reliably swing open the App Drawer.
- **Balanced Unfolded Inner Screen Dock & Google Search Bar**: Centered both the inner Dock (`60dp` sleek capsule height, `max 500dp` width, `43dp` max icon framing) and the inner Google Search Bar (`46dp` height, `max 500dp` width) so they align 1:1 horizontally without stretching edge-to-edge or bloating vertically.
- **Fixed Inner Screen Widget Picker Width & Stretched Previews**: Constrained the unfolded Widget Picker sheet to a clean centered `78%` (`max 500dp`) width and replaced hardcoded `320×160` preview rasterization with dynamic intrinsic aspect-ratio scaling (`ContentScale.Fit`) so every square, tall, and wide widget preview renders crisp and unstretched.
- Verified with **30 passing unit tests** (`FoldableLogicTest`).

## [v1.3.1] - 2026-12-13

Refines the App Drawer into a sleek rounded frosted top sheet with a transparent floating search bar, adds 1:1 finger-following swipe-up/swipe-down drawer tracking, fixes the App Drawer background opacity slider, and adds configurable spacing between homescreen widgets.

### New Features & UI Improvements
- **Frosted App Drawer Top Sheet & Transparent Floating Search Bar**:
  - Applied the same milky **Frosted Glass** widget card backdrop (`frostedVeil`) to the App Drawer, starting cleanly below the status bar with `28dp` rounded top corners and a centered sleek drag handle pill.
  - Floated the semi-transparent capsule search bar directly over the full-height scrolling app grid (with Suggested Apps inside the scroll flow) so app icons glide smoothly underneath and remain clearly visible while scrolling.
- **Interactive 1:1 Finger-Following Swipe-Up & Swipe-Down App Drawer**:
  - Replaced snap-only drawer opening with continuous GPU-driven `drawerProgress` tracking—swipe up from Home and hold the drawer at any height under your finger (or pull down from the drawer handle / top overscroll), with smooth spring velocity + position snapping and synchronized Home depth zoom.
- **Configurable Space Between Homescreen Widgets**:
  - Added a **"Space between widgets"** slider (`0–28 dp`, default `10 dp`) alongside expanded **"Widget outer padding"** (`0–20 dp`) under **Settings → Home & Search Bar → Widgets**, ensuring stacked and side-by-side widgets always keep crisp breathing room and synced resize collision bounds.

### Bug Fixes
- **Fixed App Drawer Background Opacity Slider**: Wired `drawerBackgroundAlpha` (`5%–100%`) directly across all non-transparent drawer styles (**Frosted Glass**, **Liquid Glass**, **Match Theme**, **Solid**, and custom tints) in both the main App Drawer and the Floating Taskbar's in-app App Drawer, with automatic high-contrast text at low opacity.
- Verified with **30 passing unit tests** (`FoldableLogicTest`).

## [v1.3.0] - 2026-12-13

Adds the new **Frosted Glass** launcher design system, fixes **Independent** foldable outer/inner screen isolation, hardens **Floating Taskbar** lock screen & inner Home screen visibility, and resolves widget live updates and resizing issues.

### New Features
- **Frosted Glass Design System (`LauncherStyle.FROSTED_GLASS`)**:
  - Soft milky frosted acrylic translucency with a smooth diffused vertical sheen and subtle hairline edge (distinct from Liquid Glass's bright corner specular rims), complete with dedicated **Frost opacity** and **Frost sheen** sliders in **Theme & Icon Pack** settings and Welcome setup.
  - Applied cohesively across the **Dock**, **Google Search Bar**, **Home Folder tiles**, **Opened Folder windows**, **Widget card backdrops**, **App Drawer**, **Floating Taskbar**, **Context Menus**, **Home Options Popup**, and **Edit Icon / Folder dialogs**.
- **Sleek Compact Outer Screen Dock & Matching Google Search Bar**:
  - Redesigned the outer cover screen Dock as a compact `56dp` floating capsule pill (`28dp` corner radius, `10dp` side inset, compact `40dp` icon framing) aligned 1:1 horizontally with a slim `46dp` outer Google Search Bar.
- **New Taskbar Toggle — "Show on inner home screen"**:
  - Added an opt-in toggle (default **OFF**) in **Settings → Taskbar (Experimental)** so the Floating Taskbar automatically detects and hides on the unfolded inner Home screen unless explicitly enabled by the user.

### Foldable & Independent Layout Fixes
- **True Outer/Inner Screen Isolation in `Independent` Mode**:
  - Added `isUnfolded` ownership for pinned widgets (`PinnedWidgetEntry`) and home folders (`HomeFolderEntry`), separate `unfoldedDockPackages`, automatic one-time snapshot migration when enabling `Independent`, and backup serialization support.
  - Added live `DisplayManager` physical-panel aspect-ratio classification in `FoldPosture` so custom Developer Options Minimum Width DPI on the outer screen or Samsung Screen Zoom on the inner screen never causes outer and inner edits to collide.
  - Made `updateLauncherSettings` read the latest DataStore preferences atomically inside `launcherDataStore.edit` so concurrent writes never clobber foldable layout changes.
- **Full Foldable Settings Audit**:
  - Upgraded **Same as cover (`MIRROR`)** to a full swipeable `HorizontalPager` with transitions, edge-drag auto-flip, and page indicator dots.
  - Exposed **Page order (`FoldPageOrder`)** in Foldable settings when `Independent` is selected, extended **Expand** pages for widgets/folders on higher pages, tracked `lastTouchedLargePage` across all unfolded modes for **After folding → Last panel**, and enabled **Follow hinge angle** on book foldables before unfolding completes.

### Floating Taskbar & Widget Reliability Fixes
- **Lock Screen & Inner Home Screen Hiding**:
  - Fixed Android 13+ system broadcast registration (`RECEIVER_EXPORTED`) for `ACTION_SCREEN_OFF` / `ACTION_SCREEN_ON` / `ACTION_USER_PRESENT` / `ACTION_DREAMING_*`, added `Display.STATE_ON` and SystemUI/AOD Keyguard window interception before package filtering, and tightened lock checks so the taskbar never appears on either outer or inner lock screens.
  - Fixed `MainActivity` foreground tracking (`onStart`/`onResume`/`onNewIntent`/`onWindowFocusChanged`/`onStop` + `MainActivity` accessibility events) so transient overlays (notification shade, volume, edge panel) never falsely reveal the taskbar on the inner Home screen.
- **Widget Live Updates & Non-Crushing Resizing**:
  - Switched `LauncherAppWidgetHost` to Activity context with paired `onHostStart()`/`onHostStop()` listening, added `OPTION_APPWIDGET_HOST_CATEGORY`, forced Compose `AndroidView` measure/layout/invalidate passes on async `RemoteViews` updates, and refreshed widgets after configuration even on `RESULT_CANCELED` — fixing live updates and collection widgets such as Google News stuck on *"Loading..."*.
  - Added sibling collision boundaries (`8dp` gap), anchored opposite-edge commits, dynamic cell-based `minCols`/`minRows`, and non-crushing `FreeWidgetLayer` placement so resizing widgets never sticks to or shrinks neighboring widgets and cleanly expands into empty rows/columns.
- Verified with **30 passing unit tests** (`FoldableLogicTest`).

## [v1.2.0] - 2026-12-13

Brings signature **Lawnchair 16-dev** Home screen interactions, real Android App Shortcuts, spring-loaded drag workspace animations, and anchored folder morphing.

### New Features & Lawnchair 16-dev Animations
- **Pure GPU Spring-Loaded Drag Zoom-Out & Adjacent Page Peeks**:
  - Dragging any icon, folder, or widget smoothly zooms the workspace out (`0.87f`) strictly in the GPU Draw phase (`graphicsLayer`, `clip = false`) with zero per-frame layout passes or widget squishing, revealing adjacent Home pages peeking cleanly on the left & right edges with a smooth fading frosted page card and horizontal rounded-rectangle row slot guides (`DragRowSlotGuides`).
  - Gentle downward `translationY` shift while dragging keeps top widgets cleanly clear of the top action bar.
- **Dual Outlined Top Drop Target Pills (`× Remove` & `⚙ Widget settings`)**:
  - Upgraded the top drop target bar to Lawnchair 16-dev's dark frosted outlined pills — showing **`× Remove`** on the left and **`⚙ Widget settings`** on the right when dragging a configurable widget (releasing on `Widget settings` launches its widget configuration screen directly).
- **Modular 3-Tier App Long-Press Menu with Real Android App Shortcuts**:
  - **Tier 1 (Top Quick-Action Row)**: Compact horizontal pill icons for **App info**, **Uninstall**, **Customize** (edit icon & label), and **Open in store** (Play Store / Galaxy Store deep link).
  - **Tier 2 (Contextual Actions)**: **Widgets** (opens the Widget Picker pre-filtered and auto-expanded directly to that app's widgets), **Pin / Unpin dock**, **Add / Remove Home**, and **Hide from drawer**.
  - **Tier 3 (Real Android App Shortcuts)**: Dynamically loads up to 4 manifest & dynamic shortcuts via `LauncherApps.getShortcuts` (e.g., *New tab*, *Open dial pad*, *Open contacts*, *Open favorites*) with circular shortcut icons.
- **Crisp Lawnchair 16-dev Widget Resize Frame**:
  - Refined `WidgetResizeOverlay` with a crisp white rounded border, 4 solid white circular edge handles centered on the frame border, and a rounded-square **Edit pencil FAB** tucked inside the bottom-right corner.
- **Anchored In-Place 3×3 Folder Expansion with Bottom Title & Pill Page Dots**:
  - Folder popups now anchor their `TransformOrigin` directly to the tapped folder's screen bounds so they morph smoothly out of the icon into a clean 3×3 grid, with the clickable **Folder Title at the bottom-left** alongside **elongated pill page indicator dots** and subtle edit/delete actions on the bottom-right.

### Bug Fixes & Polish
- Fixed negative spring overshoot crash (`Padding must be non-negative`) on drop and eliminated half-width widget squishing by removing animated `HorizontalPager.contentPadding` relayouts.
- Fixed folder & icon drag silhouette misalignment by normalizing root finger coordinates into unscaled local grid space and matching `LazyVerticalGrid`'s exact `Arrangement.Bottom` row anchoring and spacing.
- Verified with **28 passing unit tests** (`FoldableLogicTest`).

## [v1.1.0] - 2026-12-13

Introduces the **One UI-style Persistent Taskbar (Experimental)** — a floating recents, dock, and in-app blurred App Drawer overlay that stays accessible across apps on foldables and large screens.

### New Features
- **One UI-Style Persistent Taskbar (Experimental)** (**Settings → Taskbar (Experimental)**)
  - Displays a MotoFoldcher-themed floating bar (**Liquid Glass**, **Material 3 Expressive**, or **Material You Lite**) containing a **3×3 App Drawer shortcut**, optional **pinned Dock apps**, vertical divider, **live Recent Apps row** (2–6 apps, deduplicated against pinned dock apps), and a swipe-down / chevron minimize handle.
  - **In-App Floating Blurred App Drawer**: Tapping the 3×3 App Drawer shortcut on the taskbar opens a hardware-blurred (`FLAG_BLUR_BEHIND`) searchable App Drawer directly over the running app, matching your icon pack, icon shape, custom icon labels, hidden apps, and drawer surface theme with automatic high-contrast label colors (pure white on dark/translucent drawers, dark ink on solid light drawers).
  - **Accessibility Overlay Engine (`TYPE_ACCESSIBILITY_OVERLAY`) + Standard Overlay Fallback**: Optional privacy-minimal `TaskbarAccessibilityService` (`canRetrieveWindowContent="false"`) keeps the taskbar visible even inside **Phone Settings**, removes the foreground-service notification, and updates recent apps in `0ms` on app switches; falls back seamlessly to `PersistentTaskbarService` (`TYPE_APPLICATION_OVERLAY`) + `UsageStatsManager` if Accessibility is not enabled.
  - **Automatic 3-Button vs. Gesture Navigation Adaptation**: Live `Settings.Secure("navigation_mode")` observer automatically docks the taskbar cleanly on the lower-left side of the bottom bar alongside Samsung's 3 navigation buttons on unfolded screens, and centers it above the gesture bar in Gesture navigation mode.
  - **Display Modes & Customization**: Choose between **Always visible pill** and **Auto-hide handle** (tap or swipe up to reveal, configurable auto-hide timeout), toggle **Enable in the outer screen** (off by default so it stays strictly on the unfolded inner display unless opted in), toggle pinned dock icons, adjust recent apps count (`2–6`), and customize bottom vertical offset (`0–72dp`).

### Stability & Hardening
- **Physical Display & Outer-Screen Gating**: Uses `DisplayManager.DisplayListener` + live `Display.Mode` physical panel dimensions & aspect ratio so Galaxy Z Fold cover screens (`~0.41` aspect ratio) are never misclassified as unfolded even with custom Developer Options DPI, and ignores transient `0px` LTPO refresh-rate frames.
- **Lock Screen Protection**: Monitors `KeyguardManager`, `PowerManager`, and `ACTION_SCREEN_OFF` / `ACTION_SCREEN_ON` / `ACTION_USER_PRESENT` broadcasts so the taskbar hides immediately on screen-off / lock screen and never appears over Keyguard when folding/unfolding a locked device.
- **Zero Random Hiding & Reliable Home Detection**: Excludes `com.android.settings.FallbackHome` from Home launcher detection, checks only the active external default launcher (ignoring transient Samsung Quickstep / Edge Panel / Toast / IME windows), debounces brief app-to-app focus transitions, uses `DisposeOnDetachedFromWindow` for overlay `ComposeView`s, and raises swipe-down collapse threshold to a deliberate `48dp`.
- Verified with **28 passing unit tests** (`FoldableLogicTest`).

## [v1.0.1] - 2026-12-13

Stability & polish release fixing random blank widgets and the lower-screen widget slide-in animation on back gesture.

### Bug Fixes & Stability Improvements
- **Eliminated Random Blank Widgets**
  - Fixed a background DataStore collector reset in `MainActivity` (`observeLauncherSettings` now combines DataStore with a stable `StateFlow` of installed packages) so `onResume` and background Play Store app updates never unmount the Home workspace or tear down `AppWidgetHost`.
  - Hoisted `LauncherWidgetController` to `MainActivity` lifecycle so `AppWidgetHost` stays listening across app switches (`onStop`) and only stops in `onDestroy()`, running automatic blank-widget recovery (`recoverBlankWidgetsIfNeeded`) on `onStart()`.
  - Added per-widget `AppWidgetHostView` instance caching across `HorizontalPager` recycles and fold/unfold layout switches, preventing redundant `createView()` / `setAppWidget()` calls and preserving live inflated `RemoteViews`.
  - Guarded `LauncherAppWidgetHostView.updateAppWidget` against transient `null` RemoteViews clearing already-rendered widget content, handled `onProvidersChanged` / `onProviderChanged`, and switched widget size updates to Android 12+ `updateAppWidgetSize(existingOpts, listOf(SizeF(w, h)))`.
  - Expanded `MainActivity` `android:configChanges` (`density|uiMode|fontScale|keyboard|navigation`) to avoid unnecessary activity recreations when folding/unfolding or toggling dark mode.
- **Fixed Lower-Screen Widget Slide-In on Back Gesture**
  - Enabled Home `BackHandler` unconditionally so performing the back gesture on the far left (or any page) of the homepage stays cleanly on Home instead of finishing and restarting `MainActivity`.
  - Guarded `FreeWidgetLayer` to wait for non-zero laid-out pane bounds before mounting widgets and switched widget offsets to an `Animatable` that initializes directly at the final position and snaps cleanly on pane resizes (spring-animating only when a widget's saved position or span actually changes).

## [v1.0.0] - 2026-12-13

First signed release build of **MotoFoldcher** — a pure Jetpack Compose Android launcher combining Lawnchair-style customization, Expressive / Liquid Glass / Material You Lite design systems, and first-class foldable support.

### Highlights & New Features
- **First-Class Foldable & Adaptive Device Support**
  - Dual-pane unfolded layouts (**Two pages**, **Expand**, **Same as cover**, **Independent**), opening/reading page order, **Merge / Same / Side** dock modes, foldable drawer layouts, real-time hinge-angle tracking, and synchronized unfold transitions (**Window**, **Light wave**, **Open book**, **Simple**).
  - Full clamshell aspect-ratio conformance for tall flip devices (e.g. Samsung Galaxy Z Flip 5) so they stay cleanly single-pane without false tablet switching.
  - Automatic hardware detection hides foldable-only setup steps and settings on non-foldable candybar devices.
- **Three Launcher Design Systems & Deep Theming**
  - Switch between **Liquid Glass** (adjustable frost opacity + specular corner rim highlights), **Material 3 Expressive** (bold headlines, tonal accent chrome, spring physics), and **Material You Lite** (crisp `16dp` uniform corners, zero blur/shadows).
  - **10 Accent Color presets** + **6 Color Styles** (**Tonal Spot**, **Vibrant**, **Expressive**, **Soft Pastel**, **Monochrome**, **Pitch Black AMOLED**), plus custom surface style, color tint, and opacity controls for both the **Dock** and **App Drawer**.
  - Design-system-aware styling unified across Home options popups, icon & folder context menus, open folder windows, and Edit Icon / Edit Folder dialogs.
- **Home Screen Icons, Folders & Interactive Widgets**
  - **Edit Home Icons**: Long-press any Home, Dock, or Folder icon → **Edit icon** to rename its label or pick an alternate icon from any installed icon pack APK.
  - **Home Screen Folders**: Long-press context menu (**Edit folder**, **Move to next/previous page**, **Remove folder**), full **Edit folder** dialog, edge-to-edge folder backdrop scrim, and selectable **Paginated pages** (horizontal swipe + pill page indicators) or **Vertical scrolling** folder window layout.
  - **Interactive Drag, Drop & Grid Snapping**: Live finger-following grid-snapped placement silhouettes for folders, icons, and widgets with spring animations (`animateItem`), haptic ticks, top **Remove** drop target bar, `+ New Page` drop zone, and non-cancellable edge auto-flip.
  - **Lawnchair 16-dev Widget Experience**: Async **Widget Drawer** with direct long-press drag-to-home, full-pane unclipped 4-edge **WidgetResizeOverlay** with generous `46dp` handle hit zones, in-widget **Edit** button for reconfigurable widgets, and corner radius / padding / backdrop controls.
  - **Lawnchair 16-dev Home Options Popup**: Floating context menu anchored directly at the long-pressed empty spot on Home with customizable shortcuts.
- **Animations, Gestures & Haptics**
  - **Page Swipe Animations**: Default Slide, Zoom Out, Expressive Float, Crossfade, Carousel Tilt, and Card Stack.
  - **Folder Opening Animations**: Spring Zoom, Fluid Expand, Glide Up, Soft Fade, and Instant.
  - **Long-Press Popup Menu Animations**: Spring Pop, Glide Reveal, Soft Fade, and Instant.
  - **App Opening Animations**: System default, Icon Zoom (clip-reveal from tapped icon), Slide Up, Crossfade, and Horizontal Glide.
  - **Settings Transitions**: Smooth Material 3 Expressive open/close and Shared-Axis X/Y sub-screen navigation transitions.
  - **Home Side-Edge Vibration**: Crisp haptic bump when reaching the first or last home screen page.
  - **Full Gesture Suite**: Customizable Swipe Up, Swipe Down, Double-Tap, Home Button actions, swipe-up anywhere, gesture sensitivity, and split-screen **App Pair**.
- **Search Bar, App Drawer, Backup & About**
  - **Lawnchair QSB**: Google Search (Material You & Classic Google looks), DuckDuckGo, and Launcher Search with working Gemini Voice Assistant and Google Lens shortcuts.
  - **Live App Drawer Updates**: `LauncherApps.Callback` + `onResume` refresh automatically adds newly installed apps and invalidates updated icons immediately.
  - **Full `.lawnchair` Backup & Restore**: Create and selectively restore MotoFoldcher and official Lawnchair backups including settings, multi-page icon layouts, home folders, custom icon labels/overrides, widgets, and wallpaper.
  - **About & Credits**: Built-in About page with GitHub profile avatar, repository link, and upstream credits.

### Key Bug Fixes & Performance Optimizations
- Eliminated widget overlaps on unfolded dual-pane screens, fixed cover-screen vertical row height clamping, unlocked full-grid widget vertical resizing, and blocked App Drawer swipe-up / grid scrolling while resizing widgets.
- Rewrote `LauncherAppWidgetHostView` touch handling with raw screen coordinates in `dispatchTouchEvent` and `requestDisallowInterceptTouchEvent` cancellation so swiping pages or scrolling inside widgets (NPR, Gmail, Outlook) never triggers false widget long-presses.
- Fixed `DragEdgeAutoFlip` mid-scroll `HorizontalPager` freeze using `NonCancellable` atomic page transitions.
- Locked `WallpaperManager` alignment dead-center `(0.5f, 0.5f)` across pages with Android 11+ zoom-out reset.
- Optimized to steady 60–120 FPS via O(1) pre-warmed `AppIconCache`, Draw-phase fold preview & swipe animations, and R8 minification + resource shrinking (`~3.47 MB` signed release APK).
- Verified with **27 passing unit tests** (`FoldableLogicTest`).
