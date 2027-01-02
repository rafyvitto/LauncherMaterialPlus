# LauncherMaterialPlus — Agent Guide

Pure **Jetpack Compose** Android launcher (`com.rafyvitto.MotoFoldcher` namespace) with first-class book/clamshell foldable support, 5 design systems, Smart Widget Stacks, and Tabletop / Panoramic StandBy Mode.

## Build Flavors & Isolation Rules

| Flavor | `applicationId` | Purpose | Flavor-Only Capabilities |
| :--- | :--- | :--- | :--- |
| `github` *(default)* | `com.rafyvitto.MotoFoldcher` | Direct GitHub Releases APK | In-app GitHub release updater (`ENABLE_GITHUB_UPDATER`), Accessibility features (`ENABLE_ACCESSIBILITY_FEATURES`), storage wallpaper read (`ALLOW_STORAGE_WALLPAPER_READ`), `REQUEST_INSTALL_PACKAGES` |
| `play` | `com.rafyvitto.launchermaterialplus` | Google Play Store AAB | Strict Play Policy compliance; **must NOT** include `REQUEST_INSTALL_PACKAGES`, `BIND_ACCESSIBILITY_SERVICE`, `MANAGE_EXTERNAL_STORAGE`, or the in-app APK updater |

- **Strict isolation rule:** Any change made specifically to satisfy Google Play Store policy belongs **only** in the `play` flavor (`app/src/play/`), never ported to `github`. General features, bug fixes, UI improvements, and translations belong in `app/src/main/` so both flavors benefit.
- **Privacy & Play Data Safety:** Zero analytics, zero telemetry, zero third-party ad/tracking SDKs, zero data collection. Any new network call or runtime permission must be explicitly reviewed against `PRIVACY.md` and Play Store policies before adding.
- **Local-only files (never commit):** Keystores, `*.properties` signing credentials, service account JSON files, local upload scripts (`scripts/`), and local Play Store marketing assets (`docs/playstore-*`) must stay untracked and excluded from commits.

## Core Architecture & UI Invariants

Query symbols directly rather than assuming line numbers. Keep pure layout/math logic unit-tested in `app/src/test/`.

- **Settings & Optimistic Writes (`FoldPreferences.kt`, `MainActivity.kt`, `LauncherBackupManager.kt`):**
  - Keep a single stable `observeLauncherSettings` flow in `MainActivity` so background package changes or `onResume` never reset `loadedSettings` to `null` or tear down hosted widgets.
  - Interactive home drops use `optimisticSettings` + `persistedSeq` so updates render on Frame 0 and never revert before DataStore emits.
  - Every new user preference added to `LauncherSettings` must be persisted in `PrefKeys` / `parseLauncherSettings` / `updateLauncherSettings` **and** serialized/restored in `LauncherBackupManager`.
- **Widget Drag, Smooth Drop & Stacks (`HomeLayoutEditor.kt`, `WidgetPickerSheet.kt`, `LawnchairHomeComponents.kt`, `SmartWidgetStackUi.kt`):**
  - Live widget drags capture a 1:1 `ImageBitmap` via `LauncherAppWidgetHostView.captureSnapshot()` and render unclipped at root in `DraggingItemOverlay` while hiding the source slot (`alpha = 0f`).
  - Always call `HomeDragState.recordWidgetDropOffset(...)` **before** `dragState.clear()` so `FreeWidgetLayer` consumes the one-shot `pendingDropLocalOffset` on Frame 0 with zero jump.
  - Scrollable widgets and Smart Widget Stacks register hit-tests in `HomeDragState.widgetScrollHitTests` so vertical widget scrolling never triggers Home swipe-up / app drawer pull.
- **Home Grid & Dock (`HomeGridFit.kt`, `LawnchairHomeComponents.kt`):**
  - Supported bounds: `3..6` columns, `4..10` rows (`HomeGridFit.fitForTargetRows` distributes rows evenly across full workspace height with `bottomAlign = false` so icons stay put when widgets move), and `3..7` dock slots (clamped against `minOf(screenWidthDp, 500f)` so 7 icons fit cleanly on phones).
- **StandBy Desk Mode (`FlexStandByOverlay.kt`, `PhoneStandByMonitor.kt`, `StandByDreamService.kt`):**
  - Half-opened horizontal foldables use the hinge-split Tabletop layout; standard phones and folded cover screens use `isPanoramicPhoneMode = true` (`SCREEN_ORIENTATION_SENSOR_LANDSCAPE`, restored on dispose).
  - Immersive full-screen uses `WindowCompat.getInsetsController` / `WindowInsetsControllerCompat` (never deprecated Android 15 `setStatusBarColor` / `setNavigationBarColor` / `LAYOUT_IN_DISPLAY_CUTOUT_MODE_SHORT_EDGES`).
  - Sleep Mode dims the window (`0.01f`) and **must always** restore `WindowManager.LayoutParams.BRIGHTNESS_OVERRIDE_NONE` (`-1f`) on Wake and `onDispose`.
  - `FlexStandByOverlay` runs inside `StandByDreamService` where `LocalActivityResultRegistryOwner.current` is `null` — always guard Activity-only APIs and support `windowOverride`.
- **Design Systems & 120Hz Motion (`ui/theme/`, `SettingsFoldateKit.kt`):**
  - Maintain parity across all 5 styles: **Aurora Expressive**, **Liquid Glass**, **Material 3 Frosted**, **Material 3 Expressive**, and **Material You Lite** (including `showAuroraBackdrop = spec.aurora` on widget frames and Pixel Search).
  - Keep per-frame swipe, scroll, drag, and Foldate StandBy animations in the Draw / `graphicsLayer` / `offset { }` phase without allocating shapes or brushes per frame.
- **Localization (`app/src/main/res/values*/strings.xml`):**
  - Any new translatable string in `values/strings.xml` must also be added to all 9 localized files (`values-de`, `values-es`, `values-fr`, `values-hi`, `values-it`, `values-ja`, `values-ko`, `values-pt-rBR`, `values-zh-rCN`).

## Verification & Release Workflow

Run tests on **both** flavors before any release or commit:

```powershell
# Unit tests for both flavors
:app:testGithubDebugUnitTest :app:testPlayDebugUnitTest

# Signed GitHub release APK (outputs to app/build/outputs/apk/github/release/app-github-release.apk)
:app:assembleGithubRelease

# Signed Play Store AAB (outputs to app/build/outputs/bundle/playRelease/app-play-release.aab)
:app:bundlePlayRelease
```

- **Versioning:** Bump both `versionCode` and `versionName` in `app/build.gradle.kts`, prepend a single version section `## [vX.Y.Z] - YYYY-MM-DD` to `CHANGELOG.md`, and keep GitHub Release notes scoped strictly to that release (never paste full changelog history).
- **Play Console notes limit:** Keep Play Store "What's new" notes `<= 500` characters.
