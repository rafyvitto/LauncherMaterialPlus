package com.rafyvitto.MotoFoldcher.ui.fold

import android.app.SearchManager
import android.content.ComponentName
import android.content.Context
import android.content.Intent
import android.speech.RecognizerIntent
import android.widget.Toast
import androidx.core.net.toUri
import com.rafyvitto.MotoFoldcher.fold.SearchBarProvider

private const val GOOGLE_SEARCH_PACKAGE = "com.google.android.googlequicksearchbox"
private const val GEMINI_PACKAGE = "com.google.android.apps.bard"
private const val GOOGLE_LENS_STANDALONE_PACKAGE = "com.google.ar.lens"
const val PIXEL_SEARCH_PACKAGE = "rk.android.app.pixelsearch"

/** True when the Pixel Search app is installed (and has a launcher entry). */
fun isPixelSearchInstalled(context: Context): Boolean =
    context.packageManager.getLaunchIntentForPackage(PIXEL_SEARCH_PACKAGE) != null

/** Opens Pixel Search's Play Store page (Play Store app first, browser as fallback). */
fun openPixelSearchStorePage(context: Context) {
    val opened = tryStartIntents(
        context,
        listOf(
            Intent(Intent.ACTION_VIEW, "market://details?id=$PIXEL_SEARCH_PACKAGE".toUri())
                .setPackage("com.android.vending"),
            Intent(Intent.ACTION_VIEW, "market://details?id=$PIXEL_SEARCH_PACKAGE".toUri()),
            Intent(Intent.ACTION_VIEW, "https://play.google.com/store/apps/details?id=$PIXEL_SEARCH_PACKAGE".toUri()),
        ),
    )
    if (!opened) {
        Toast.makeText(context, "Couldn't open the Play Store", Toast.LENGTH_SHORT).show()
    }
}

private fun tryStartIntents(context: Context, intents: List<Intent>): Boolean {
    for (intent in intents) {
        val launched = runCatching {
            intent.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
            context.startActivity(intent)
        }.isSuccess
        if (launched) return true
    }
    return false
}

fun launchSearchForProvider(
    context: Context,
    provider: SearchBarProvider,
    onOpenAppDrawerSearch: () -> Unit,
) {
    when (provider) {
        SearchBarProvider.APP_SEARCH -> onOpenAppDrawerSearch()
        SearchBarProvider.GOOGLE -> {
            val candidates = buildList {
                add(
                    Intent(Intent.ACTION_WEB_SEARCH).apply {
                        setPackage(GOOGLE_SEARCH_PACKAGE)
                        putExtra(SearchManager.QUERY, "")
                    },
                )
                context.packageManager.getLaunchIntentForPackage(GOOGLE_SEARCH_PACKAGE)?.let { add(it) }
                add(Intent(Intent.ACTION_WEB_SEARCH))
                add(Intent(Intent.ACTION_VIEW, "https://www.google.com".toUri()))
            }
            if (!tryStartIntents(context, candidates)) {
                onOpenAppDrawerSearch()
            }
        }
        SearchBarProvider.DUCKDUCKGO -> {
            val candidates = buildList {
                context.packageManager.getLaunchIntentForPackage("com.duckduckgo.mobile.android")?.let { add(it) }
                add(Intent(Intent.ACTION_VIEW, "https://duckduckgo.com".toUri()))
            }
            if (!tryStartIntents(context, candidates)) {
                onOpenAppDrawerSearch()
            }
        }
        SearchBarProvider.PIXEL_SEARCH -> {
            val launch = context.packageManager.getLaunchIntentForPackage(PIXEL_SEARCH_PACKAGE)
            if (launch == null || !tryStartIntents(context, listOf(launch))) {
                // Not installed: offer the download instead of silently doing nothing.
                Toast.makeText(context, "Pixel Search isn't installed - opening the Play Store", Toast.LENGTH_SHORT).show()
                openPixelSearchStorePage(context)
            }
        }
    }
}

/**
 * Invokes the system Digital Assistant (Gemini when set as default assistant) or Gemini directly,
 * with fallbacks to Google Voice Search and generic voice recognition.
 */
fun launchVoiceSearch(context: Context) {
    val candidates = buildList {
        // 1. Trigger active system Digital Assistant overlay (invokes Gemini when configured as default assistant)
        add(Intent("android.intent.action.VOICE_ASSIST"))
        add(Intent(Intent.ACTION_ASSIST))

        // 2. Direct Gemini mobile app fallback
        context.packageManager.getLaunchIntentForPackage(GEMINI_PACKAGE)?.let { add(it) }

        // 3. Google App Voice Search activity / voice command fallback
        add(
            Intent(Intent.ACTION_VOICE_COMMAND).apply {
                setPackage(GOOGLE_SEARCH_PACKAGE)
            },
        )
        add(
            Intent(Intent.ACTION_MAIN).apply {
                component = ComponentName(
                    GOOGLE_SEARCH_PACKAGE,
                    "com.google.android.googlequicksearchbox.VoiceSearchActivity",
                )
            },
        )
        add(Intent(Intent.ACTION_VOICE_COMMAND))
        add(Intent(RecognizerIntent.ACTION_WEB_SEARCH))
    }

    if (!tryStartIntents(context, candidates)) {
        Toast.makeText(context, "Gemini / Voice assistant not available on device", Toast.LENGTH_SHORT).show()
    }
}

/**
 * Launches Google Lens via standalone Lens app, Google App's exported Lens activities/URIs,
 * or web Lens fallback.
 */
fun launchGoogleLens(context: Context) {
    val candidates = buildList {
        // 1. Standalone Google Lens shortcut app (if installed)
        context.packageManager.getLaunchIntentForPackage(GOOGLE_LENS_STANDALONE_PACKAGE)?.let { add(it) }

        // 2. Exported Google App Lens entry points across modern Google App builds
        add(
            Intent(Intent.ACTION_VIEW).apply {
                component = ComponentName(
                    GOOGLE_SEARCH_PACKAGE,
                    "com.google.android.apps.search.lens.LensExportedActivity",
                )
            },
        )
        add(
            Intent(Intent.ACTION_VIEW).apply {
                component = ComponentName(
                    GOOGLE_SEARCH_PACKAGE,
                    "com.google.android.apps.search.lens.LensActivity",
                )
            },
        )
        add(
            Intent(Intent.ACTION_VIEW).apply {
                component = ComponentName(
                    GOOGLE_SEARCH_PACKAGE,
                    "com.google.android.apps.lens.MainActivity",
                )
            },
        )

        // 3. Google App Lens deep-link URI schemes
        add(
            Intent(Intent.ACTION_VIEW, "google://lens".toUri()).apply {
                setPackage(GOOGLE_SEARCH_PACKAGE)
            },
        )
        add(
            Intent(Intent.ACTION_VIEW, "googleapp://lens".toUri()).apply {
                setPackage(GOOGLE_SEARCH_PACKAGE)
            },
        )

        // 4. Web fallback
        add(Intent(Intent.ACTION_VIEW, "https://lens.google.com/".toUri()))
    }

    if (!tryStartIntents(context, candidates)) {
        Toast.makeText(context, "Google Lens not available on device", Toast.LENGTH_SHORT).show()
    }
}
