//
// SPDX-FileCopyrightText: LumineDroid
// SPDX-License-Identifier: Apache-2.0
//

package org.luminedroid.extensions

import android.graphics.Bitmap
import android.os.Build
import androidx.annotation.StringRes
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.IntrinsicSize
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.KeyboardArrowRight
import androidx.compose.material.icons.rounded.GridView
import androidx.compose.material.icons.rounded.Info
import androidx.compose.material.icons.rounded.Lock
import androidx.compose.material.icons.rounded.TouchApp
import androidx.compose.material.icons.rounded.Tune
import androidx.compose.material.icons.rounded.Wifi
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.dynamicDarkColorScheme
import androidx.compose.material3.dynamicLightColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.produceState
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.draw.blur
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.colorResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.android.settings.R
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import org.luminedroid.utils.WallpaperLoader

private const val HEADER_WALLPAPER_MAX_PX = 320

private data class ExtensionCardSpec(
    val destination: ExtensionDestination,
    @StringRes val titleRes: Int,
    @StringRes val summaryRes: Int,
    val icon: ImageVector,
)

private fun ExtensionDestination.toCardSpec(): ExtensionCardSpec =
    when (this) {
        ExtensionDestination.STATUS_BAR ->
            ExtensionCardSpec(
                this,
                R.string.extensions_statusbar_title,
                R.string.extensions_statusbar_summary,
                Icons.Rounded.Wifi,
            )
        ExtensionDestination.QUICK_SETTINGS ->
            ExtensionCardSpec(
                this,
                R.string.extensions_quicksettings_title,
                R.string.extensions_quicksettings_summary,
                Icons.Rounded.GridView,
            )
        ExtensionDestination.BUTTON ->
            ExtensionCardSpec(
                this,
                R.string.extensions_button_title,
                R.string.extensions_button_summary,
                Icons.Rounded.TouchApp,
            )
        ExtensionDestination.LOCK_SCREEN ->
            ExtensionCardSpec(
                this,
                R.string.extensions_lockscreen_title,
                R.string.extensions_lockscreen_summary,
                Icons.Rounded.Lock,
            )
        ExtensionDestination.ABOUT ->
            ExtensionCardSpec(
                this,
                R.string.extensions_about_title,
                R.string.extensions_about_summary,
                Icons.Rounded.Info,
            )
        ExtensionDestination.MISC ->
            ExtensionCardSpec(
                this,
                R.string.extensions_misc_title,
                R.string.extensions_misc_summary,
                Icons.Rounded.Tune,
            )
    }

@Composable
fun LumineExtensionsTheme(content: @Composable () -> Unit) {
    val context = LocalContext.current
    val dark = isSystemInDarkTheme()
    val colorScheme =
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.S) {
            if (dark) dynamicDarkColorScheme(context) else dynamicLightColorScheme(context)
        } else {
            if (dark) darkColorScheme() else lightColorScheme()
        }
    MaterialTheme(colorScheme = colorScheme, content = content)
}

@Composable
private fun rememberWallpaperBitmap(): Bitmap? {
    // Modifier.blur is only supported on Android 12+ (API 31); skip decoding on older versions.
    if (Build.VERSION.SDK_INT < Build.VERSION_CODES.S) return null

    val appContext = LocalContext.current.applicationContext
    val bitmap by
        produceState<Bitmap?>(initialValue = null, key1 = appContext) {
            value =
                withContext(Dispatchers.IO) {
                    WallpaperLoader.loadBitmap(appContext, HEADER_WALLPAPER_MAX_PX)
                }
        }
    return bitmap
}

@Composable
fun ExtensionsHomepage(onItemClick: (ExtensionDestination) -> Unit) {
    val wallpaperBmp = rememberWallpaperBitmap()

    Column(
        modifier =
            Modifier.fillMaxWidth().padding(horizontal = 12.dp).padding(top = 8.dp, bottom = 16.dp),
        verticalArrangement = Arrangement.spacedBy(10.dp),
    ) {
        HeaderCard(
            wallpaperBmp = wallpaperBmp,
            modifier = Modifier.fillMaxWidth().heightIn(min = 170.dp),
        )

        Row(
            modifier = Modifier.fillMaxWidth().height(IntrinsicSize.Min),
            horizontalArrangement = Arrangement.spacedBy(10.dp),
        ) {
            VerticalExtensionCard(
                spec = ExtensionDestination.STATUS_BAR.toCardSpec(),
                modifier = Modifier.weight(1f).fillMaxHeight().heightIn(min = 152.dp),
                onClick = { onItemClick(ExtensionDestination.STATUS_BAR) },
            )
            VerticalExtensionCard(
                spec = ExtensionDestination.QUICK_SETTINGS.toCardSpec(),
                modifier = Modifier.weight(1f).fillMaxHeight().heightIn(min = 152.dp),
                onClick = { onItemClick(ExtensionDestination.QUICK_SETTINGS) },
            )
        }

        Row(
            modifier = Modifier.fillMaxWidth().height(IntrinsicSize.Min),
            horizontalArrangement = Arrangement.spacedBy(10.dp),
        ) {
            Column(
                modifier = Modifier.weight(1f).fillMaxHeight(),
                verticalArrangement = Arrangement.spacedBy(10.dp),
            ) {
                VerticalExtensionCard(
                    spec = ExtensionDestination.BUTTON.toCardSpec(),
                    modifier = Modifier.fillMaxWidth().heightIn(min = 140.dp),
                    onClick = { onItemClick(ExtensionDestination.BUTTON) },
                )
                VerticalExtensionCard(
                    spec = ExtensionDestination.LOCK_SCREEN.toCardSpec(),
                    modifier = Modifier.fillMaxWidth().heightIn(min = 140.dp),
                    onClick = { onItemClick(ExtensionDestination.LOCK_SCREEN) },
                )
            }

            AboutCard(
                spec = ExtensionDestination.ABOUT.toCardSpec(),
                modifier = Modifier.weight(1f).fillMaxHeight(),
                onClick = { onItemClick(ExtensionDestination.ABOUT) },
            )
        }

        MiscCard(
            spec = ExtensionDestination.MISC.toCardSpec(),
            onClick = { onItemClick(ExtensionDestination.MISC) },
        )
    }
}

@Composable
private fun HeaderCard(wallpaperBmp: Bitmap?, modifier: Modifier) {
    val headerBg = colorResource(R.color.extensions_header_bg)
    val headerText = colorResource(R.color.extensions_text_color)

    Card(
        modifier = modifier,
        shape = RoundedCornerShape(28.dp),
        elevation = CardDefaults.cardElevation(defaultElevation = 0.dp),
        colors = CardDefaults.cardColors(containerColor = headerBg),
    ) {
        Box(
            modifier = Modifier.fillMaxSize(),
            contentAlignment = Alignment.Center,
        ) {
            if (wallpaperBmp != null && Build.VERSION.SDK_INT >= Build.VERSION_CODES.S) {
                Image(
                    bitmap = wallpaperBmp.asImageBitmap(),
                    contentDescription = null,
                    contentScale = ContentScale.Crop,
                    modifier = Modifier.matchParentSize().blur(radiusX = 12.dp, radiusY = 12.dp),
                )
            }

            Box(
                modifier =
                    Modifier.matchParentSize()
                        .background(headerBg.copy(alpha = if (wallpaperBmp != null) 0.50f else 1f))
            )

            Column(
                modifier = Modifier.fillMaxWidth().padding(horizontal = 22.dp, vertical = 18.dp),
                horizontalAlignment = Alignment.CenterHorizontally,
            ) {
                Text(
                    text = stringResource(R.string.extensions_title),
                    color = headerText,
                    fontSize = 34.sp,
                    fontWeight = FontWeight.Bold,
                    textAlign = TextAlign.Center,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                )
                Spacer(Modifier.height(6.dp))
                Text(
                    text = stringResource(R.string.extensions_homepage_summary),
                    color = headerText,
                    fontSize = 13.sp,
                    fontWeight = FontWeight.SemiBold,
                    textAlign = TextAlign.Center,
                    lineHeight = 17.sp,
                    maxLines = 2,
                    overflow = TextOverflow.Ellipsis,
                    modifier = Modifier.alpha(0.90f),
                )
            }
        }
    }
}

@Composable
private fun VerticalExtensionCard(
    spec: ExtensionCardSpec,
    modifier: Modifier,
    onClick: () -> Unit,
) {
    Card(
        onClick = onClick,
        modifier = modifier,
        shape = RoundedCornerShape(24.dp),
        elevation = CardDefaults.cardElevation(defaultElevation = 0.dp),
        colors =
            CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.secondaryContainer),
    ) {
        Column(
            modifier = Modifier.fillMaxSize().padding(14.dp),
            verticalArrangement = Arrangement.SpaceBetween,
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.Top,
            ) {
                IconPill(icon = spec.icon, size = 42.dp)
                Icon(
                    imageVector = Icons.AutoMirrored.Rounded.KeyboardArrowRight,
                    contentDescription = null,
                    tint = MaterialTheme.colorScheme.onSecondaryContainer.copy(alpha = 0.45f),
                    modifier = Modifier.size(24.dp).padding(top = 2.dp),
                )
            }
            Spacer(Modifier.height(10.dp))
            Column {
                Text(
                    text = stringResource(spec.titleRes),
                    color = MaterialTheme.colorScheme.onSecondaryContainer,
                    fontSize = 15.sp,
                    fontWeight = FontWeight.Bold,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                )
                Text(
                    text = stringResource(spec.summaryRes),
                    color = MaterialTheme.colorScheme.onSecondaryContainer,
                    fontSize = 12.sp,
                    fontWeight = FontWeight.SemiBold,
                    lineHeight = 16.sp,
                    maxLines = 2,
                    overflow = TextOverflow.Ellipsis,
                    modifier = Modifier.alpha(0.75f),
                )
            }
        }
    }
}

@Composable
private fun AboutCard(
    spec: ExtensionCardSpec,
    modifier: Modifier,
    onClick: () -> Unit,
) {
    Card(
        onClick = onClick,
        modifier = modifier,
        shape = RoundedCornerShape(24.dp),
        elevation = CardDefaults.cardElevation(defaultElevation = 0.dp),
        colors =
            CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.secondaryContainer),
    ) {
        Column(
            modifier = Modifier.fillMaxSize().padding(14.dp),
            verticalArrangement = Arrangement.Center,
            horizontalAlignment = Alignment.CenterHorizontally,
        ) {
            IconPill(icon = spec.icon, size = 64.dp)
            Spacer(Modifier.height(10.dp))
            Text(
                text = stringResource(spec.titleRes),
                color = MaterialTheme.colorScheme.onSecondaryContainer,
                fontSize = 18.sp,
                fontWeight = FontWeight.Bold,
                textAlign = TextAlign.Center,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
            )
            Spacer(Modifier.height(3.dp))
            Text(
                text = stringResource(spec.summaryRes),
                color = MaterialTheme.colorScheme.onSecondaryContainer,
                fontSize = 12.sp,
                fontWeight = FontWeight.SemiBold,
                textAlign = TextAlign.Center,
                lineHeight = 16.sp,
                maxLines = 4,
                overflow = TextOverflow.Ellipsis,
                modifier = Modifier.alpha(0.75f),
            )
        }
    }
}

@Composable
private fun MiscCard(
    spec: ExtensionCardSpec,
    onClick: () -> Unit,
) {
    Card(
        onClick = onClick,
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(24.dp),
        elevation = CardDefaults.cardElevation(defaultElevation = 0.dp),
        colors =
            CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.secondaryContainer),
    ) {
        Row(
            modifier = Modifier.fillMaxWidth().padding(16.dp),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Column(modifier = Modifier.weight(1f).padding(end = 12.dp)) {
                Text(
                    text = stringResource(spec.titleRes),
                    color = MaterialTheme.colorScheme.onSecondaryContainer,
                    fontSize = 16.sp,
                    fontWeight = FontWeight.Bold,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                )
                Text(
                    text = stringResource(spec.summaryRes),
                    color = MaterialTheme.colorScheme.onSecondaryContainer,
                    fontSize = 12.sp,
                    fontWeight = FontWeight.SemiBold,
                    lineHeight = 16.sp,
                    maxLines = 2,
                    overflow = TextOverflow.Ellipsis,
                    modifier = Modifier.alpha(0.75f),
                )
            }
            IconPill(icon = spec.icon, size = 44.dp)
        }
    }
}

@Composable
private fun IconPill(icon: ImageVector, size: Dp) {
    Box(
        modifier =
            Modifier.size(size)
                .background(
                    color = MaterialTheme.colorScheme.primary,
                    shape = RoundedCornerShape(50),
                )
                .padding(8.dp),
        contentAlignment = Alignment.Center,
    ) {
        Icon(
            imageVector = icon,
            contentDescription = null,
            tint = MaterialTheme.colorScheme.onPrimary,
            modifier = Modifier.fillMaxSize(),
        )
    }
}
