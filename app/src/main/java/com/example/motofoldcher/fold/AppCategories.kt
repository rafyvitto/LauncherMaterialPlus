package com.rafyvitto.MotoFoldcher.fold

import android.content.pm.ApplicationInfo
import androidx.annotation.StringRes
import com.rafyvitto.MotoFoldcher.R

/**
 * App type used by the categorized app drawer. Order = chip order in the drawer.
 * Classified from the category the developer declares in the Play listing / manifest
 * ([ApplicationInfo.category]), with a small package-name fallback for the many apps that
 * declare nothing.
 */
enum class AppCategory(val label: String, @StringRes val labelRes: Int) {
    GAMES("Games", R.string.cat_games),
    SOCIAL("Social & Communication", R.string.cat_social),
    ENTERTAINMENT("Entertainment", R.string.cat_entertainment),
    PHOTOS("Photos & Camera", R.string.cat_photos),
    NEWS("News & Reading", R.string.cat_news),
    NAVIGATION("Maps & Travel", R.string.cat_navigation),
    PRODUCTIVITY("Productivity", R.string.cat_productivity),
    SHOPPING("Shopping & Finance", R.string.cat_shopping),
    UTILITIES("Utilities & Tools", R.string.cat_utilities),
    OTHER("Other", R.string.cat_other),
    ;

    companion object {
        private val keywordRules: List<Pair<AppCategory, List<String>>> = listOf(
            GAMES to listOf("game", "games", "supercell", "king.", "rovio", "mojang", "roblox", "epicgames", "mihoyo", "nintendo", "playgames"),
            SOCIAL to listOf(
                "whatsapp", "telegram", "messenger", "messaging", "mms", "sms", "dialer", "contacts", "facebook",
                "instagram", "twitter", "bsky", "bluesky", "snapchat", "discord", "reddit", "threads", "signal",
                "tiktok", "musically", "linkedin", "mastodon", "slack", "teams", "zoom", "skype", "viber", "wechat",
                "incallui", "talk", "chat",
            ),
            ENTERTAINMENT to listOf(
                "youtube", "netflix", "spotify", "music", "video", "player", "twitch", "primevideo", "disney",
                "hulu", "hbo", "plex", "podcast", "soundcloud", "deezer", "tidal", "crunchyroll", "radio", "tv",
            ),
            PHOTOS to listOf("camera", "gallery", "photos", "photo", "snapseed", "lightroom", "picsart", "vsco"),
            NEWS to listOf("news", "kindle", "reader", "magazines", "medium", "feedly", "books", "comics"),
            NAVIGATION to listOf("maps", "waze", "uber", "lyft", "airbnb", "booking", "expedia", "transit", "navigation", "gps"),
            PRODUCTIVITY to listOf(
                "docs", "sheets", "slides", "office", "word", "excel", "powerpoint", "drive", "gm", "email", "outlook",
                "calendar", "keep", "notes", "notion", "todo", "tasks", "evernote", "onenote", "dropbox", "acrobat", "pdf",
            ),
            SHOPPING to listOf(
                "bank", "finance", "wallet", "pay", "paypal", "venmo", "cash", "schwab", "chase", "amazon",
                "shop", "ebay", "etsy", "walmart", "target", "aliexpress", "temu", "shein", "coinbase", "robinhood",
            ),
            UTILITIES to listOf(
                "settings", "calculator", "calc", "clock", "deskclock", "files", "filemanager", "documentsui",
                "browser", "chrome", "firefox", "vending", "weather", "recorder", "compass", "flashlight",
                "launcher", "authenticator", "vpn", "security", "cleaner", "backup", "translate", "lens",
            ),
        )

        /**
         * Pure classifier (unit-testable). [platformCategory] is [ApplicationInfo.category];
         * [isGame] mirrors the legacy FLAG_IS_GAME; [isSystem] marks preinstalled apps.
         */
        fun classify(packageName: String, platformCategory: Int, isGame: Boolean, isSystem: Boolean): AppCategory {
            if (isGame) return GAMES
            when (platformCategory) {
                ApplicationInfo.CATEGORY_GAME -> return GAMES
                ApplicationInfo.CATEGORY_SOCIAL -> return SOCIAL
                ApplicationInfo.CATEGORY_AUDIO, ApplicationInfo.CATEGORY_VIDEO -> return ENTERTAINMENT
                ApplicationInfo.CATEGORY_IMAGE -> return PHOTOS
                ApplicationInfo.CATEGORY_NEWS -> return NEWS
                ApplicationInfo.CATEGORY_MAPS -> return NAVIGATION
                ApplicationInfo.CATEGORY_PRODUCTIVITY -> return PRODUCTIVITY
                ApplicationInfo.CATEGORY_ACCESSIBILITY -> return UTILITIES
            }
            val pkg = packageName.lowercase()
            val tokens = pkg.split('.', '_', '-')
            keywordRules.forEach { (category, words) ->
                if (words.any { word -> tokens.any { it == word } || (word.length >= 5 && pkg.contains(word)) }) {
                    return category
                }
            }
            return if (isSystem) UTILITIES else OTHER
        }

        fun of(info: ApplicationInfo?, packageName: String): AppCategory {
            if (info == null) return classify(packageName, ApplicationInfo.CATEGORY_UNDEFINED, isGame = false, isSystem = false)
            @Suppress("DEPRECATION")
            val legacyGame = info.flags and ApplicationInfo.FLAG_IS_GAME != 0
            val system = info.flags and ApplicationInfo.FLAG_SYSTEM != 0
            return classify(packageName, info.category, legacyGame, system)
        }
    }
}
