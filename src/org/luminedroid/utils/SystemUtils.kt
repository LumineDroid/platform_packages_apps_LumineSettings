//
// SPDX-FileCopyrightText: LumineDroid
// SPDX-License-Identifier: Apache-2.0
//

package org.luminedroid.utils

import android.app.Activity
import android.content.Context
import android.os.Handler
import android.os.Looper
import android.util.Log
import android.widget.Toast
import androidx.appcompat.app.AlertDialog
import com.android.internal.util.lumine.Utils
import com.android.settings.R

object SystemUtils {
    private const val TAG = "SystemUtils"
    private const val RESTART_DELAY_MS = 2_000L

    private val mainHandler = Handler(Looper.getMainLooper())
    private val restartRunnable = Runnable {
        runCatching { Utils.restartSystemUI() }
            .onFailure { Log.e(TAG, "Failed to restart SystemUI", it) }
    }

    @JvmStatic
    fun showSystemUiRestartDialog(context: Context) {
        val activity = context as? Activity
        if (activity == null || activity.isFinishing || activity.isDestroyed) {
            Log.w(TAG, "Skipping SystemUI restart dialog: context is not an active Activity")
            return
        }

        val appContext = context.applicationContext
        AlertDialog.Builder(activity)
            .setTitle(R.string.systemui_restart_title)
            .setMessage(R.string.systemui_restart_message)
            .setPositiveButton(R.string.systemui_restart_yes) { _, _ ->
                restartSystemUI(appContext)
            }
            .setNegativeButton(R.string.systemui_restart_not_now, null)
            .show()
    }

    @JvmStatic
    fun restartSystemUI(context: Context) {
        val appContext = context.applicationContext
        // Debounce repeated calls so only a single restart is scheduled.
        mainHandler.removeCallbacks(restartRunnable)

        Toast.makeText(
                appContext,
                R.string.systemui_restart_process,
                Toast.LENGTH_LONG,
            )
            .show()

        mainHandler.postDelayed(restartRunnable, RESTART_DELAY_MS)
    }
}
