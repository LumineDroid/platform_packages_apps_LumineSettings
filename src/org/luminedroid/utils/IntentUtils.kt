//
// SPDX-FileCopyrightText: LumineDroid
// SPDX-License-Identifier: Apache-2.0
//

package org.luminedroid.utils

import android.app.Activity
import android.content.ActivityNotFoundException
import android.content.Context
import android.content.Intent
import android.net.Uri
import android.util.Log
import android.widget.Toast
import com.android.settings.R

object IntentUtils {
    private const val TAG = "IntentUtils"

    private val ALLOWED_WEB_SCHEMES = setOf("http", "https")

    /**
     * Safely opens an HTTP/HTTPS URL in an external handler without crashing if the URL is
     * malformed, uses an unsupported scheme, or no handler activity is installed.
     */
    @JvmStatic
    fun openUrl(context: Context, rawUrl: String?): Boolean {
        val trimmed = rawUrl?.trim().orEmpty()
        if (trimmed.isEmpty()) return false

        val uri = runCatching { Uri.parse(trimmed) }.getOrNull() ?: return false
        val scheme = uri.scheme?.lowercase()
        if (scheme !in ALLOWED_WEB_SCHEMES || uri.host.isNullOrBlank()) {
            Log.w(TAG, "Refusing to open invalid or unsupported URL: $trimmed")
            return false
        }

        val intent =
            Intent(Intent.ACTION_VIEW, uri).apply {
                addCategory(Intent.CATEGORY_BROWSABLE)
                if (context !is Activity) {
                    addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
                }
            }

        return startActivitySafely(context, intent, showErrorToast = true)
    }

    /**
     * Safely starts an activity, automatically adding [Intent.FLAG_ACTIVITY_NEW_TASK] only when
     * invoked from a non-[Activity] context so two-pane Settings and back stacks stay intact.
     */
    @JvmStatic
    @JvmOverloads
    fun startActivitySafely(
        context: Context,
        intent: Intent,
        showErrorToast: Boolean = false,
    ): Boolean {
        if (context !is Activity) {
            intent.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
        }
        return try {
            context.startActivity(intent)
            true
        } catch (e: ActivityNotFoundException) {
            Log.w(TAG, "No activity found for intent: $intent", e)
            if (showErrorToast) showOpenError(context)
            false
        } catch (e: SecurityException) {
            Log.w(TAG, "Permission denied starting intent: $intent", e)
            if (showErrorToast) showOpenError(context)
            false
        }
    }

    /**
     * Normalizes a GitHub profile link or username into a valid HTTPS URL.
     */
    @JvmStatic
    fun normalizeGithubUrl(link: String?, username: String?): String? {
        val cleanLink = link?.trim().orEmpty()
        if (cleanLink.startsWith("https://", ignoreCase = true) ||
            cleanLink.startsWith("http://", ignoreCase = true)
        ) {
            return cleanLink
        }
        val cleanUser = username?.trim()?.removePrefix("@").orEmpty()
        return cleanUser.takeIf { it.isNotEmpty() }?.let { "https://github.com/${Uri.encode(it)}" }
    }

    /**
     * Normalizes a Telegram link or handle into a valid HTTPS URL.
     */
    @JvmStatic
    fun normalizeTelegramUrl(telegram: String?): String? {
        val clean = telegram?.trim().orEmpty()
        if (clean.isEmpty()) return null
        if (clean.startsWith("https://", ignoreCase = true) ||
            clean.startsWith("http://", ignoreCase = true)
        ) {
            return clean
        }
        val handle = clean.removePrefix("@").trim()
        return handle.takeIf { it.isNotEmpty() }?.let { "https://t.me/${Uri.encode(it)}" }
    }

    private fun showOpenError(context: Context) {
        Toast.makeText(
                context.applicationContext,
                R.string.luminedroid_link_open_error,
                Toast.LENGTH_SHORT,
            )
            .show()
    }
}
