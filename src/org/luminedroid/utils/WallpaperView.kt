//
// SPDX-FileCopyrightText: LumineDroid
// SPDX-License-Identifier: Apache-2.0
//

package org.luminedroid.utils

import android.content.Context
import android.util.AttributeSet
import android.widget.ImageView

open class WallpaperView
@JvmOverloads
constructor(
    context: Context,
    attrs: AttributeSet? = null,
    defStyleAttr: Int = 0,
) : ImageView(context, attrs, defStyleAttr) {

    private var wallpaperLoaded = false
    private var loadGeneration = 0

    override fun onAttachedToWindow() {
        super.onAttachedToWindow()
        if (!wallpaperLoaded && width > 0 && height > 0) {
            loadWallpaper()
        }
    }

    override fun onSizeChanged(w: Int, h: Int, oldw: Int, oldh: Int) {
        super.onSizeChanged(w, h, oldw, oldh)
        if (w > 0 && h > 0 && !wallpaperLoaded) {
            loadWallpaper()
        }
    }

    override fun onDetachedFromWindow() {
        // Invalidate any in-flight callback so it does not update a detached view.
        loadGeneration++
        super.onDetachedFromWindow()
    }

    fun reloadWallpaper() {
        wallpaperLoaded = false
        loadWallpaper()
    }

    private fun loadWallpaper() {
        val expectedGeneration = ++loadGeneration
        WallpaperLoader.loadDrawableAsync(context) { drawable ->
            post {
                if (expectedGeneration == loadGeneration && isAttachedToWindow) {
                    setImageDrawable(drawable)
                    wallpaperLoaded = drawable != null
                }
            }
        }
    }
}
