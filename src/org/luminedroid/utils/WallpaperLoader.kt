//
// SPDX-FileCopyrightText: LumineDroid
// SPDX-License-Identifier: Apache-2.0
//

package org.luminedroid.utils

import android.app.WallpaperManager
import android.content.Context
import android.graphics.Bitmap
import android.graphics.Canvas
import android.graphics.drawable.Drawable
import android.util.Log
import java.util.concurrent.ExecutorService
import java.util.concurrent.Executors
import java.util.concurrent.atomic.AtomicInteger

/**
 * Shared helper for loading the system wallpaper safely off the UI thread with bounded size
 * downsampling and error handling.
 */
object WallpaperLoader {
    private const val TAG = "WallpaperLoader"
    private const val DEFAULT_WIDTH = 1080
    private const val DEFAULT_HEIGHT = 1920

    private val threadCounter = AtomicInteger(0)

    private val executor: ExecutorService =
        Executors.newSingleThreadExecutor { runnable ->
            Thread(runnable, "LumineWallpaper-${threadCounter.incrementAndGet()}").apply {
                isDaemon = true
            }
        }

    fun loadDrawableAsync(context: Context, onLoaded: (Drawable?) -> Unit) {
        val appContext = context.applicationContext
        executor.execute {
            val drawable = loadDrawable(appContext)
            onLoaded(drawable)
        }
    }

    fun loadDrawable(context: Context): Drawable? =
        runCatching {
                val manager = WallpaperManager.getInstance(context)
                if (!manager.isWallpaperSupported) return null
                manager.drawable
            }
            .onFailure { Log.w(TAG, "Failed to load wallpaper drawable", it) }
            .getOrNull()

    /**
     * Renders the current system wallpaper into a downsampled [Bitmap] whose longest edge does not
     * exceed [maxDimensionPx]. Safe to call from a background thread.
     */
    fun loadBitmap(context: Context, maxDimensionPx: Int): Bitmap? {
        val drawable = loadDrawable(context) ?: return null
        return runCatching {
                val safeMax = maxDimensionPx.coerceAtLeast(1)
                val intrinsicW = drawable.intrinsicWidth.takeIf { it > 0 } ?: DEFAULT_WIDTH
                val intrinsicH = drawable.intrinsicHeight.takeIf { it > 0 } ?: DEFAULT_HEIGHT
                val longestEdge = maxOf(intrinsicW, intrinsicH).toFloat()
                val scale = minOf(1f, safeMax / longestEdge)
                val targetW = (intrinsicW * scale).toInt().coerceAtLeast(1)
                val targetH = (intrinsicH * scale).toInt().coerceAtLeast(1)

                // Mutate to avoid clobbering bounds on a shared WallpaperManager drawable instance.
                val copy = drawable.constantState?.newDrawable()?.mutate() ?: drawable.mutate()
                Bitmap.createBitmap(targetW, targetH, Bitmap.Config.ARGB_8888).also { bitmap ->
                    copy.setBounds(0, 0, targetW, targetH)
                    copy.draw(Canvas(bitmap))
                }
            }
            .onFailure { Log.w(TAG, "Failed to render wallpaper bitmap", it) }
            .getOrNull()
    }
}
