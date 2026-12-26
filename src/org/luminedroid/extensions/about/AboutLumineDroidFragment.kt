//
// SPDX-FileCopyrightText: LumineDroid
// SPDX-License-Identifier: Apache-2.0
//

package org.luminedroid.extensions.about

import android.os.Bundle
import android.util.Log
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import androidx.compose.ui.platform.ComposeView
import androidx.compose.ui.platform.ViewCompositionStrategy
import com.android.internal.logging.nano.MetricsProto.MetricsEvent
import com.android.settings.R
import com.android.settings.dashboard.DashboardFragment
import org.json.JSONObject

class AboutLumineDroidFragment : DashboardFragment() {

    enum class Tab { DEVS, CONTRIBS }

    override fun getPreferenceScreenResId(): Int = 0

    override fun getLogTag(): String = TAG

    override fun getMetricsCategory(): Int = MetricsEvent.LUMINEDROID

    override fun onCreateView(
        inflater: LayoutInflater,
        container: ViewGroup?,
        savedInstanceState: Bundle?,
    ): View {
        val (devItems, contribItems) = loadTeamData()

        return ComposeView(requireContext()).apply {
            setViewCompositionStrategy(ViewCompositionStrategy.DisposeOnViewTreeLifecycleDestroyed)
            setContent {
                AboutLumineDroidScreen(
                    developers = devItems,
                    contributors = contribItems,
                )
            }
        }
    }

    private fun loadTeamData(): Pair<List<TeamItem.Person>, List<TeamItem.Person>> {
        val ctx = requireContext()
        return runCatching {
                val json =
                    ctx.resources
                        .openRawResource(R.raw.luminedroid)
                        .bufferedReader()
                        .use { it.readText() }
                val root = JSONObject(json)

                val devs =
                    parsePeople(
                        root = root,
                        key = KEY_DEVELOPERS,
                        badgeLabel = ctx.getString(R.string.luminedroid_badge_core_dev),
                        style = BadgeStyle.PINK,
                    )
                val contribs =
                    parsePeople(
                        root = root,
                        key = KEY_CONTRIBUTORS,
                        badgeLabel = ctx.getString(R.string.luminedroid_badge_contributor),
                        style = BadgeStyle.BLUE,
                    )
                devs to contribs
            }
            .onFailure { Log.e(TAG, "Failed to parse luminedroid.json team data", it) }
            .getOrDefault(emptyList<TeamItem.Person>() to emptyList())
    }

    private fun parsePeople(
        root: JSONObject,
        key: String,
        badgeLabel: String,
        style: BadgeStyle,
    ): List<TeamItem.Person> {
        val array = root.optJSONArray(key) ?: return emptyList()
        return buildList(array.length()) {
            for (i in 0 until array.length()) {
                val entry = array.optJSONObject(i) ?: continue
                val name = entry.optString("name").trim()
                val username = entry.optString("username").trim()
                if (name.isEmpty() || username.isEmpty()) {
                    Log.w(TAG, "Skipping incomplete team entry in '$key' at index $i")
                    continue
                }
                add(
                    TeamItem.Person(
                        name = name,
                        role = entry.optString("role").trim(),
                        username = username,
                        link = entry.optString("link").trim(),
                        telegram = entry.optString("telegram").trim(),
                        badgeLabel = badgeLabel,
                        badgeStyle = style,
                    )
                )
            }
        }
    }

    companion object {
        private const val TAG = "AboutLumineDroid"
        private const val KEY_DEVELOPERS = "developers"
        private const val KEY_CONTRIBUTORS = "contributors"
    }
}
