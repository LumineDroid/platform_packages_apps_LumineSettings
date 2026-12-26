//
// SPDX-FileCopyrightText: 2026 LumineDroid
// SPDX-License-Identifier: Apache-2.0
//

package org.luminedroid.extensions.qs

import android.content.ContentResolver
import android.content.Context
import android.content.pm.PackageManager.NameNotFoundException
import android.content.res.Resources
import android.os.Bundle
import android.os.UserHandle
import android.provider.Settings
import androidx.preference.Preference
import com.android.internal.logging.nano.MetricsProto.MetricsEvent
import com.android.settings.R
import com.android.settings.SettingsPreferenceFragment
import com.android.settings.search.BaseSearchIndexProvider
import com.android.settingslib.search.Indexable
import com.android.settingslib.search.SearchIndexable
import kotlin.math.roundToInt
import org.luminedroid.preferences.CustomSeekBarPreference

@SearchIndexable
class QuickSettings :
    SettingsPreferenceFragment(), Preference.OnPreferenceChangeListener, Indexable {
    private lateinit var ShadeBlurRadiusPref: CustomSeekBarPreference

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        addPreferencesFromResource(R.xml.extensions_quicksettings)
    }

    override fun onPreferenceChange(preference: Preference, newValue: Any?): Boolean = false

    override fun getMetricsCategory(): Int = MetricsEvent.LUMINEDROID

    companion object {

        @JvmField
        val SEARCH_INDEX_DATA_PROVIDER =
            object : BaseSearchIndexProvider(R.xml.extensions_quicksettings) {
                override fun getNonIndexableKeys(context: Context): List<String> {
                    val keys = super.getNonIndexableKeys(context)
                    return keys
                }
            }
    }
}
