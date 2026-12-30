# Privacy Policy — LauncherMaterialPlus

**Last updated:** December 30, 2026  
**Developer:** Rafyvitto  
**Applications covered:** LauncherMaterialPlus (`com.rafyvitto.launchermaterialplus` on Google Play; `com.rafyvitto.MotoFoldcher` on GitHub)

---

## 1. Summary

**LauncherMaterialPlus does not collect, store off-device, sell, or share any personal or sensitive user data.**

- No user accounts or sign-ins.
- No analytics, telemetry, crash-reporting SDKs, or advertising networks.
- All launcher layouts, settings, widgets, widget stacks, calendar events, icons, notification previews, media deck metadata, recent-app lists, and backups remain strictly on your device.
- When you open **Flex / Tabletop StandBy**, the app performs an ephemeral HTTPS request directly from your device to public weather services (`ipwho.is`, `open-meteo.com`, or `wttr.in`) to display your local forecast; the developer never receives, logs, or stores your IP address or location.

---

## 2. How Permissions & On-Device Features Are Used

LauncherMaterialPlus is a home screen replacement launcher. Every permission it requests is used exclusively to provide local launcher functionality on your device:

| Permission / Feature | Purpose | Leaves Your Device? |
| :--- | :--- | :--- |
| **Installed Apps (`<queries>`)** | Displays your installed apps, app shortcuts, widgets, and icon packs in the home screen, app drawer, search, and taskbar. | **No** |
| **Display Over Other Apps (`SYSTEM_ALERT_WINDOW`) & Foreground Service (`FOREGROUND_SERVICE_SPECIAL_USE`)** | Draws the optional, user-enabled floating taskbar overlay above other apps and keeps it responsive while enabled. | **No** |
| **Usage Access (`PACKAGE_USAGE_STATS`, optional)** | Reads recent foreground app timestamps locally to populate the recent-apps strip in the floating taskbar. | **No** |
| **Notification Access (`BIND_NOTIFICATION_LISTENER_SERVICE`, optional)** | Shows live local notification previews inside an app's long-press context menu and displays live "Now Playing" track title, artist, and album artwork in the Flex / Tabletop StandBy media deck. Held strictly in memory and never persisted or transmitted. | **No** |
| **Calendar (`READ_CALENDAR`, optional)** | Requested only if you tap the Event Viewer card in Flex / Tabletop StandBy to display your upcoming calendar events locally on screen. Read-only and never transmitted off-device. | **No** |
| **Wallpaper & Photo Picker / Storage Access Framework (`SET_WALLPAPER`, Photo Picker, SAF)** | Lets you set wallpapers, select a blurred wallpaper image for frosted/glass surfaces, and export or import local `.lawnchair` / `.json` backup files to locations you explicitly choose. | **No** |
| **App Management & System Actions (`REQUEST_DELETE_PACKAGES`, `EXPAND_STATUS_BAR`, `POST_NOTIFICATIONS`)** | Lets you trigger Android's system uninstall dialog from app shortcuts, expand the notification shade via launcher gestures, and display the silent ongoing notification required when the floating taskbar foreground service is active. | **No** |
| **Internet (`INTERNET`)** | **Both editions:** Fetches local weather conditions for the Flex / Tabletop StandBy Weather card directly from public weather endpoints (`ipwho.is` for approximate city lookup, `api.open-meteo.com`, and `wttr.in` fallback, cached in memory for 15 minutes), and loads the developer's public GitHub profile avatar in *Settings → About*. <br> **GitHub edition only:** Also checks the public GitHub Releases API for newer open-source releases. | Ephemeral HTTPS requests directly to public weather/GitHub endpoints; **the developer does not collect, log, store, or share any user data**. |

---

## 3. Backups & Local Storage

Launcher settings and home layouts are stored locally on your device using Android DataStore Preferences and standard Android auto-backup (`android:allowBackup="true"`). When you export a `.lawnchair` or `.json` backup file, it is saved directly to the folder you select via Android's Storage Access Framework and is never uploaded by the app.

---

## 4. External Links

The *Settings → About* screen includes optional links to external websites (GitHub repository, Privacy Policy, open-source project credits, and a voluntary Ko-fi developer support page). Opening any link launches your device's web browser, where the respective website's own privacy policy applies.

---

## 5. Children's Privacy

LauncherMaterialPlus does not knowingly collect personal data from anyone, including children under the age of 13.

---

## 6. Changes to This Privacy Policy

If this policy is updated in the future, the revised version and updated date will be published at this URL before or alongside the corresponding app update.

---

## 7. Contact

If you have any questions about this Privacy Policy, you can contact the developer at:

- **Email:** rafymercenario@gmail.com
- **GitHub:** https://github.com/rafyvitto/LauncherMaterialPlus/issues
