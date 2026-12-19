package com.teribono.ahsantcr.ui.screens

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.expandVertically
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.shrinkVertically
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.SignalCellularAlt
import androidx.compose.material.icons.outlined.Wifi
import androidx.compose.material.icons.rounded.AccountBalanceWallet
import androidx.compose.material.icons.rounded.Add
import androidx.compose.material.icons.rounded.Bolt
import androidx.compose.material.icons.rounded.Code
import androidx.compose.material.icons.rounded.Description
import androidx.compose.material.icons.rounded.Explore
import androidx.compose.material.icons.rounded.Favorite
import androidx.compose.material.icons.rounded.Home
import androidx.compose.material.icons.rounded.LocalFireDepartment
import androidx.compose.material.icons.rounded.RocketLaunch
import androidx.compose.material.icons.rounded.Settings
import androidx.compose.material.icons.rounded.Shield
import androidx.compose.material.icons.rounded.Star
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.luminance
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.teribono.ahsantcr.model.FontStyle
import com.teribono.ahsantcr.model.HeaderStyle
import com.teribono.ahsantcr.model.IconSymbol
import com.teribono.ahsantcr.model.IconType
import com.teribono.ahsantcr.model.NavigationStyle
import com.teribono.ahsantcr.model.UiSkin
import com.teribono.ahsantcr.ui.theme.SurfaceSoftTint

@Composable
internal fun LiveMiniPhonePreview(
    appName: String,
    brandTagline: String,
    primaryColor: Color,
    accentColor: Color,
    iconBgColor: Color,
    iconFgColor: Color,
    iconType: IconType,
    iconMonogram: String,
    iconSymbol: IconSymbol,
    uiSkin: UiSkin,
    headerStyle: HeaderStyle,
    fontStyle: FontStyle,
    cardCornerDp: Int,
    navigationStyle: NavigationStyle,
    customHomeTab: String,
    customExtraTab: String,
    customSettingsTab: String
) {
    var previewTab by remember { mutableIntStateOf(0) }
    val onPrimary = if (primaryColor.luminance() > 0.5f) Color(0xFF1A1C1E) else Color.White
    val onAccent = if (accentColor.luminance() > 0.5f) Color(0xFF1A1C1E) else Color.White
    val previewFont = when (fontStyle) {
        FontStyle.MODERN_SANS -> FontFamily.SansSerif
        FontStyle.EDITORIAL_SERIF -> FontFamily.Serif
        FontStyle.TECH_MONO -> FontFamily.Monospace
    }
    val cardRadius = (cardCornerDp * 0.75f).coerceIn(6f, 18f).dp
    val cardColor = when (uiSkin) {
        UiSkin.SOFT_ELEVATED -> Color.White
        UiSkin.CLEAN_FLAT -> Color(0xFFFDFDFF)
        UiSkin.GLASS_MODERN -> primaryColor.copy(alpha = 0.08f)
        UiSkin.BOLD_CONTRAST -> Color.White
    }
    val cardBorder = when (uiSkin) {
        UiSkin.SOFT_ELEVATED -> BorderStroke(1.dp, Color(0xFFEAECEF))
        UiSkin.CLEAN_FLAT -> BorderStroke(1.dp, Color(0xFFDDE2E8))
        UiSkin.GLASS_MODERN -> BorderStroke(1.dp, primaryColor.copy(alpha = 0.28f))
        UiSkin.BOLD_CONTRAST -> BorderStroke(2.dp, Color(0xFF1A1C1E))
    }
    val cardElevation = if (uiSkin == UiSkin.SOFT_ELEVATED) 3.dp else 0.dp
    val canvasBrush = if (uiSkin == UiSkin.GLASS_MODERN) {
        Brush.verticalGradient(listOf(primaryColor.copy(alpha = 0.10f), Color(0xFFFAFAFC), accentColor.copy(alpha = 0.08f)))
    } else {
        Brush.verticalGradient(listOf(Color(0xFFFAFAFC), Color(0xFFFAFAFC)))
    }

    Box(
        modifier = Modifier
            .fillMaxWidth()
            .testTag("mini_phone_preview"),
        contentAlignment = Alignment.Center
    ) {
        Surface(
            modifier = Modifier
                .widthIn(max = 276.dp)
                .fillMaxWidth(),
            shape = RoundedCornerShape(28.dp),
            color = Color(0xFF1A1C1E),
            shadowElevation = 6.dp
        ) {
            Box(
                modifier = Modifier
                    .padding(6.dp)
                    .clip(RoundedCornerShape(22.dp))
                    .background(canvasBrush)
            ) {
                Column(modifier = Modifier.fillMaxWidth()) {
                    // Status bar
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .background(primaryColor)
                            .padding(horizontal = 14.dp, vertical = 6.dp)
                    ) {
                        Text(
                            text = "9:41",
                            fontSize = 10.sp,
                            fontFamily = previewFont,
                            fontWeight = FontWeight.SemiBold,
                            color = onPrimary,
                            modifier = Modifier.align(Alignment.CenterStart)
                        )
                        Box(
                            modifier = Modifier
                                .width(44.dp)
                                .height(10.dp)
                                .clip(CircleShape)
                                .background(Color(0xFF1A1C1E))
                                .align(Alignment.Center)
                        )
                        Row(
                            modifier = Modifier.align(Alignment.CenterEnd),
                            horizontalArrangement = Arrangement.spacedBy(4.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Icon(
                                imageVector = Icons.Outlined.SignalCellularAlt,
                                contentDescription = null,
                                tint = onPrimary,
                                modifier = Modifier.size(11.dp)
                            )
                            Icon(
                                imageVector = Icons.Outlined.Wifi,
                                contentDescription = null,
                                tint = onPrimary,
                                modifier = Modifier.size(11.dp)
                            )
                        }
                    }

                    // Dynamic Header Style
                    when (headerStyle) {
                        HeaderStyle.COMPACT_LOGO -> {
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .background(primaryColor)
                                    .padding(horizontal = 14.dp, vertical = 10.dp),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(10.dp)
                            ) {
                                PreviewLauncherBadge(iconBgColor, iconFgColor, iconType, iconMonogram, iconSymbol, 28)
                                Column(modifier = Modifier.weight(1f)) {
                                    Text(
                                        text = appName,
                                        color = onPrimary,
                                        fontFamily = previewFont,
                                        fontWeight = FontWeight.SemiBold,
                                        fontSize = 13.sp,
                                        maxLines = 1,
                                        overflow = TextOverflow.Ellipsis,
                                        modifier = Modifier.testTag("preview_app_name")
                                    )
                                    if (brandTagline.isNotBlank()) {
                                        Text(
                                            text = brandTagline,
                                            color = onPrimary.copy(alpha = 0.8f),
                                            fontFamily = previewFont,
                                            fontSize = 9.sp,
                                            maxLines = 1,
                                            overflow = TextOverflow.Ellipsis
                                        )
                                    }
                                }
                            }
                        }
                        HeaderStyle.HERO_GREETING -> {
                            Column(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .background(primaryColor)
                                    .padding(horizontal = 14.dp, vertical = 12.dp),
                                verticalArrangement = Arrangement.spacedBy(6.dp)
                            ) {
                                Row(
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                                ) {
                                    PreviewLauncherBadge(iconBgColor, iconFgColor, iconType, iconMonogram, iconSymbol, 26)
                                    Text(
                                        text = "Welcome",
                                        color = onPrimary.copy(alpha = 0.8f),
                                        fontFamily = previewFont,
                                        fontSize = 10.sp
                                    )
                                }
                                Text(
                                    text = appName,
                                    color = onPrimary,
                                    fontFamily = previewFont,
                                    fontWeight = FontWeight.Bold,
                                    fontSize = 15.sp,
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis,
                                    modifier = Modifier.testTag("preview_app_name")
                                )
                                Text(
                                    text = brandTagline.ifBlank { "Your clean workspace" },
                                    color = onPrimary.copy(alpha = 0.82f),
                                    fontFamily = previewFont,
                                    fontSize = 9.sp,
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis
                                )
                            }
                        }
                        HeaderStyle.CENTER_MINIMAL -> {
                            Column(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .background(primaryColor)
                                    .padding(horizontal = 14.dp, vertical = 10.dp),
                                horizontalAlignment = Alignment.CenterHorizontally,
                                verticalArrangement = Arrangement.spacedBy(4.dp)
                            ) {
                                PreviewLauncherBadge(iconBgColor, iconFgColor, iconType, iconMonogram, iconSymbol, 26)
                                Text(
                                    text = appName,
                                    color = onPrimary,
                                    fontFamily = previewFont,
                                    fontWeight = FontWeight.SemiBold,
                                    fontSize = 13.sp,
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis,
                                    modifier = Modifier.testTag("preview_app_name")
                                )
                            }
                        }
                    }

                    // Body reflecting UI Skin, Font, Card Radius
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(118.dp)
                            .padding(12.dp)
                    ) {
                        Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                            Surface(
                                shape = RoundedCornerShape(cardRadius),
                                color = cardColor,
                                border = cardBorder,
                                shadowElevation = cardElevation,
                                modifier = Modifier.fillMaxWidth()
                            ) {
                                Row(
                                    modifier = Modifier.padding(10.dp),
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                                ) {
                                    Box(
                                        modifier = Modifier
                                            .size(24.dp)
                                            .clip(CircleShape)
                                            .background(accentColor.copy(alpha = 0.18f)),
                                        contentAlignment = Alignment.Center
                                    ) {
                                        Box(
                                            modifier = Modifier
                                                .size(10.dp)
                                                .clip(CircleShape)
                                                .background(accentColor)
                                        )
                                    }
                                    Column(verticalArrangement = Arrangement.spacedBy(2.dp)) {
                                        Text(
                                            text = uiSkin.label,
                                            fontSize = 10.sp,
                                            fontFamily = previewFont,
                                            fontWeight = FontWeight.SemiBold,
                                            color = Color(0xFF1A1C1E)
                                        )
                                        Text(
                                            text = fontStyle.label,
                                            fontSize = 8.sp,
                                            fontFamily = previewFont,
                                            color = Color(0xFF6B7280)
                                        )
                                    }
                                }
                            }

                            Surface(
                                shape = RoundedCornerShape(cardRadius),
                                color = if (uiSkin == UiSkin.GLASS_MODERN) accentColor.copy(alpha = 0.10f) else SurfaceSoftTint,
                                border = if (uiSkin == UiSkin.BOLD_CONTRAST) BorderStroke(1.5.dp, Color(0xFF1A1C1E)) else null,
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .height(30.dp)
                            ) {}
                        }

                        Surface(
                            shape = RoundedCornerShape(cardRadius),
                            color = accentColor,
                            shadowElevation = if (uiSkin == UiSkin.SOFT_ELEVATED) 3.dp else 0.dp,
                            border = if (uiSkin == UiSkin.BOLD_CONTRAST) BorderStroke(1.5.dp, Color(0xFF1A1C1E)) else null,
                            modifier = Modifier
                                .size(32.dp)
                                .align(Alignment.BottomEnd)
                        ) {
                            Box(contentAlignment = Alignment.Center) {
                                Icon(
                                    imageVector = Icons.Rounded.Add,
                                    contentDescription = null,
                                    tint = onAccent,
                                    modifier = Modifier.size(18.dp)
                                )
                            }
                        }
                    }

                    // Bottom bar reflecting custom tab labels
                    AnimatedVisibility(
                        visible = navigationStyle == NavigationStyle.BOTTOM_BAR,
                        enter = expandVertically() + fadeIn(),
                        exit = shrinkVertically() + fadeOut()
                    ) {
                        Surface(
                            color = Color.White,
                            border = BorderStroke(
                                if (uiSkin == UiSkin.BOLD_CONTRAST) 1.5.dp else 1.dp,
                                if (uiSkin == UiSkin.BOLD_CONTRAST) Color(0xFF1A1C1E) else Color(0xFFE4E7EC)
                            ),
                            modifier = Modifier
                                .fillMaxWidth()
                                .testTag("preview_bottom_bar")
                        ) {
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(vertical = 6.dp),
                                horizontalArrangement = Arrangement.SpaceEvenly
                            ) {
                                val tabs = listOf(
                                    Icons.Rounded.Home to customHomeTab.ifBlank { "Home" },
                                    Icons.Rounded.Explore to customExtraTab.ifBlank { "Explore" },
                                    Icons.Rounded.Settings to customSettingsTab.ifBlank { "Settings" }
                                )
                                tabs.forEachIndexed { idx, (icon, label) ->
                                    val selected = previewTab == idx
                                    Column(
                                        horizontalAlignment = Alignment.CenterHorizontally,
                                        modifier = Modifier
                                            .weight(1f)
                                            .clip(RoundedCornerShape(8.dp))
                                            .clickable { previewTab = idx }
                                            .padding(horizontal = 4.dp, vertical = 2.dp)
                                    ) {
                                        Icon(
                                            imageVector = icon,
                                            contentDescription = label,
                                            tint = if (selected) primaryColor else Color(0xFF8A919E),
                                            modifier = Modifier.size(16.dp)
                                        )
                                        Text(
                                            text = label,
                                            fontSize = 8.sp,
                                            fontFamily = previewFont,
                                            maxLines = 1,
                                            overflow = TextOverflow.Ellipsis,
                                            fontWeight = if (selected) FontWeight.SemiBold else FontWeight.Normal,
                                            color = if (selected) primaryColor else Color(0xFF8A919E)
                                        )
                                    }
                                }
                            }
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun PreviewLauncherBadge(
    bgColor: Color,
    fgColor: Color,
    iconType: IconType,
    monogram: String,
    symbol: IconSymbol,
    sizeDp: Int
) {
    Box(
        modifier = Modifier
            .size(sizeDp.dp)
            .clip(RoundedCornerShape(9.dp))
            .background(bgColor),
        contentAlignment = Alignment.Center
    ) {
        if (iconType == IconType.MONOGRAM) {
            Text(
                text = monogram.take(2).uppercase(),
                fontSize = (sizeDp * 0.4).sp,
                fontWeight = FontWeight.Bold,
                color = fgColor,
                modifier = Modifier.testTag("preview_icon_monogram")
            )
        } else {
            Icon(
                imageVector = symbol.toImageVector(),
                contentDescription = symbol.label,
                tint = fgColor,
                modifier = Modifier
                    .size((sizeDp * 0.6).dp)
                    .testTag("preview_icon_symbol")
            )
        }
    }
}

internal fun IconSymbol.toImageVector(): ImageVector = when (this) {
    IconSymbol.BOLT -> Icons.Rounded.Bolt
    IconSymbol.STAR -> Icons.Rounded.Star
    IconSymbol.HEART -> Icons.Rounded.Favorite
    IconSymbol.WALLET -> Icons.Rounded.AccountBalanceWallet
    IconSymbol.COMPASS -> Icons.Rounded.Explore
    IconSymbol.NOTES -> Icons.Rounded.Description
    IconSymbol.SHIELD -> Icons.Rounded.Shield
    IconSymbol.CODE -> Icons.Rounded.Code
    IconSymbol.ROCKET -> Icons.Rounded.RocketLaunch
    IconSymbol.FLAME -> Icons.Rounded.LocalFireDepartment
}
