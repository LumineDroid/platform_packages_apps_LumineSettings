//
// SPDX-FileCopyrightText: LumineDroid
// SPDX-License-Identifier: Apache-2.0
//

package org.luminedroid.extensions.lockscreen

import android.os.Bundle
import androidx.preference.Preference
import com.android.internal.logging.nano.MetricsProto.MetricsEvent
import com.android.settings.R
import com.android.settings.SettingsPreferenceFragment
import com.android.settings.search.BaseSearchIndexProvider
import com.android.settingslib.search.Indexable
import com.android.settingslib.search.SearchIndexable

@SearchIndexable
class LockScreenSettings :
    SettingsPreferenceFragment(), Preference.OnPreferenceChangeListener, Indexable {

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        addPreferencesFromResource(R.xml.extensions_lockscreen)
    }

    override fun onPreferenceChange(preference: Preference, newValue: Any?): Boolean = false

    override fun getMetricsCategory(): Int = MetricsEvent.LUMINEDROID

    companion object {
        @JvmField
        val SEARCH_INDEX_DATA_PROVIDER = BaseSearchIndexProvider(R.xml.extensions_lockscreen)
    }
}
