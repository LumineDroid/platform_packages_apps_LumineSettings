//
// SPDX-FileCopyrightText: LumineDroid
// SPDX-License-Identifier: Apache-2.0
//

package org.luminedroid.extensions

import android.content.ComponentName
import android.content.Context
import android.content.Intent
import android.util.Log
import androidx.compose.ui.platform.ComposeView
import androidx.compose.ui.platform.ViewCompositionStrategy
import androidx.preference.PreferenceScreen
import com.android.settings.R
import com.android.settingslib.core.AbstractPreferenceController
import com.android.settingslib.widget.LayoutPreference
import org.luminedroid.utils.IntentUtils

enum class ExtensionDestination(val activityClassName: String) {
    STATUS_BAR("com.android.settings.Settings\$ExtensionsStatusbarActivity"),
    QUICK_SETTINGS("com.android.settings.Settings\$ExtensionsQuickSettingsActivity"),
    BUTTON("com.android.settings.Settings\$ExtensionsButtonActivity"),
    LOCK_SCREEN("com.android.settings.Settings\$ExtensionsLockScreenActivity"),
    ABOUT("com.android.settings.Settings\$ExtensionsAboutActivity"),
    MISC("com.android.settings.Settings\$ExtensionsMiscActivity"),
}

class ExtensionsController(context: Context) : AbstractPreferenceController(context) {

    override fun displayPreference(screen: PreferenceScreen) {
        super.displayPreference(screen)
        val preference = screen.findPreference<LayoutPreference>(KEY_EXTENSIONS_HOMEPAGE) ?: return
        val composeView = preference.findViewById<ComposeView>(R.id.extensions_compose_view)
        if (composeView == null) {
            Log.w(TAG, "Missing ComposeView (R.id.extensions_compose_view) in homepage layout")
            return
        }

        composeView.apply {
            setViewCompositionStrategy(
                ViewCompositionStrategy.DisposeOnViewTreeLifecycleDestroyed
            )
            setContent {
                LumineExtensionsTheme {
                    ExtensionsHomepage { destination ->
                        openDestination(destination)
                    }
                }
            }
        }
    }

    private fun openDestination(destination: ExtensionDestination) {
        val intent =
            Intent().apply {
                component = ComponentName(SETTINGS_PACKAGE, destination.activityClassName)
            }
        IntentUtils.startActivitySafely(mContext, intent, showErrorToast = true)
    }

    override fun isAvailable(): Boolean = true

    override fun getPreferenceKey(): String = KEY_EXTENSIONS_HOMEPAGE

    companion object {
        private const val TAG = "ExtensionsController"
        private const val SETTINGS_PACKAGE = "com.android.settings"
        private const val KEY_EXTENSIONS_HOMEPAGE = "extensions_homepage"
    }
}
