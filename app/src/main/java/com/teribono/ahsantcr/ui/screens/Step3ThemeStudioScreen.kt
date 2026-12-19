package com.teribono.ahsantcr.ui.screens

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.expandVertically
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.shrinkVertically
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.AccountBalanceWallet
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Bolt
import androidx.compose.material.icons.filled.Check
import androidx.compose.material.icons.filled.Code
import androidx.compose.material.icons.filled.Description
import androidx.compose.material.icons.filled.Explore
import androidx.compose.material.icons.filled.Favorite
import androidx.compose.material.icons.filled.Home
import androidx.compose.material.icons.filled.Settings
import androidx.compose.material.icons.filled.Shield
import androidx.compose.material.icons.filled.Star
import androidx.compose.material.icons.outlined.SignalCellularAlt
import androidx.compose.material.icons.outlined.Wifi
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.luminance
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.teribono.ahsantcr.model.AppProjectConfig
import com.teribono.ahsantcr.model.CustomScreenConfig
import com.teribono.ahsantcr.model.IconSymbol
import com.teribono.ahsantcr.model.IconType
import com.teribono.ahsantcr.model.InfoTopic
import com.teribono.ahsantcr.model.NavigationStyle
import com.teribono.ahsantcr.ui.components.FieldLabelWithInfo
import com.teribono.ahsantcr.ui.components.ForgeCard
import com.teribono.ahsantcr.ui.components.ForgeTextField
import com.teribono.ahsantcr.ui.theme.SurfaceSoftTint

private val PrimarySwatches = listOf("#4F46E5", "#0EA5E9", "#10B981", "#F59E0B", "#E11D48", "#1E293B")
private val AccentSwatches = listOf("#0EA5E9", "#6366F1", "#14B8A6", "#F97316", "#EC4899", "#8B5CF6")
private val IconBgSwatches = listOf("#EEF2FF", "#E0F2FE", "#ECFDF5", "#FEF3C7", "#FFE4E6", "#F1F5F9")
private val IconFgSwatches = listOf("#4F46E5", "#0EA5E9", "#10B981", "#E11D48", "#1A1C1E", "#FFFFFF")

@Composable
fun Step3ThemeStudioScreen(
    config: AppProjectConfig,
    onPrimaryColorChange: (String) -> Unit,
    onAccentColorChange: (String) -> Unit,
    onIconBgColorChange: (String) -> Unit,
    onIconTypeChange: (IconType) -> Unit,
    onIconMonogramChange: (String) -> Unit,
    onIconSymbolChange: (IconSymbol) -> Unit,
    onIconForegroundChange: (String) -> Unit,
    onNavigationStyleChange: (NavigationStyle) -> Unit,
    onInfoClick: (InfoTopic) -> Unit,
    modifier: Modifier = Modifier
) {
    val primaryColor by animateColorAsState(
        targetValue = parseHexColor(config.primaryColorHex, Color(0xFF4F46E5)),
        label = "preview_primary"
    )
    val accentColor by animateColorAsState(
        targetValue = parseHexColor(config.accentColorHex, Color(0xFF0EA5E9)),
        label = "preview_accent"
    )
    val iconBgColor by animateColorAsState(
        targetValue = parseHexColor(config.iconBgColorHex, Color(0xFFEEF2FF)),
        label = "preview_icon_bg"
    )
    val iconFgColor by animateColorAsState(
        targetValue = parseHexColor(config.iconForegroundHex, primaryColor),
        label = "preview_icon_fg"
    )

    Column(
        modifier = modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState()),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        LiveMiniPhonePreview(
            appName = config.appName.ifBlank { "MyApp" },
            primaryColor = primaryColor,
            accentColor = accentColor,
            iconBgColor = iconBgColor,
            iconFgColor = iconFgColor,
            iconType = config.iconType,
            iconMonogram = config.iconMonogram.ifBlank { "AP" },
            iconSymbol = config.iconSymbol,
            navigationStyle = config.navigationStyle,
            screens = config.screens
        )

        ForgeCard {
            FieldLabelWithInfo(
                label = "Launcher Icon",
                infoTopic = InfoTopic.ICON_STUDIO,
                onInfoClick = onInfoClick
            )
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                IconType.entries.forEach { type ->
                    FilterChip(
                        selected = config.iconType == type,
                        onClick = { onIconTypeChange(type) },
                        label = { Text(type.label) },
                        modifier = Modifier
                            .weight(1f)
                            .heightIn(min = 48.dp)
                            .testTag("icon_type_${type.name.lowercase()}"),
                        shape = RoundedCornerShape(14.dp)
                    )
                }
            }

            if (config.iconType == IconType.MONOGRAM) {
                ForgeTextField(
                    value = config.iconMonogram,
                    onValueChange = onIconMonogramChange,
                    placeholder = "PN",
                    testTag = "icon_monogram_input",
                    isMonospace = true
                )
            } else {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    IconSymbol.entries.take(4).forEach { symbol ->
                        SymbolPickerButton(
                            symbol = symbol,
                            selected = config.iconSymbol == symbol,
                            onClick = { onIconSymbolChange(symbol) }
                        )
                    }
                }
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    IconSymbol.entries.drop(4).forEach { symbol ->
                        SymbolPickerButton(
                            symbol = symbol,
                            selected = config.iconSymbol == symbol,
                            onClick = { onIconSymbolChange(symbol) }
                        )
                    }
                }
            }

            HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant)

            ColorPickerSection(
                title = "Icon Color",
                hexValue = config.iconForegroundHex,
                swatches = IconFgSwatches,
                testTagPrefix = "icon_fg_color",
                onColorSelected = onIconForegroundChange
            )

            HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant)

            ColorPickerSection(
                title = "Icon Background",
                hexValue = config.iconBgColorHex,
                swatches = IconBgSwatches,
                testTagPrefix = "icon_bg_color",
                onColorSelected = onIconBgColorChange
            )
        }

        ForgeCard {
            ColorPickerSection(
                title = "Primary Color",
                hexValue = config.primaryColorHex,
                swatches = PrimarySwatches,
                testTagPrefix = "primary_color",
                onColorSelected = onPrimaryColorChange
            )

            HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant)

            ColorPickerSection(
                title = "Accent Color",
                hexValue = config.accentColorHex,
                swatches = AccentSwatches,
                testTagPrefix = "accent_color",
                onColorSelected = onAccentColorChange
            )

            HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant)

            FieldLabelWithInfo(label = "Navigation")
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                NavigationStyle.entries.forEach { style ->
                    val selected = config.navigationStyle == style
                    FilterChip(
                        selected = selected,
                        onClick = { onNavigationStyleChange(style) },
                        label = { Text(style.label) },
                        modifier = Modifier
                            .weight(1f)
                            .heightIn(min = 48.dp)
                            .testTag("nav_chip_${style.name.lowercase()}"),
                        shape = RoundedCornerShape(14.dp)
                    )
                }
            }
        }
    }
}

@Composable
private fun SymbolPickerButton(
    symbol: IconSymbol,
    selected: Boolean,
    onClick: () -> Unit
) {
    Surface(
        shape = RoundedCornerShape(14.dp),
        color = if (selected) MaterialTheme.colorScheme.primaryContainer else SurfaceSoftTint,
        border = BorderStroke(
            width = if (selected) 2.dp else 1.dp,
            color = if (selected) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.outlineVariant
        ),
        modifier = Modifier
            .size(56.dp)
            .clip(RoundedCornerShape(14.dp))
            .clickable(onClick = onClick)
            .testTag("icon_symbol_${symbol.name.lowercase()}")
    ) {
        Box(contentAlignment = Alignment.Center) {
            Icon(
                imageVector = symbol.toImageVector(),
                contentDescription = symbol.label,
                tint = if (selected) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.onSurfaceVariant,
                modifier = Modifier.size(24.dp)
            )
        }
    }
}

@Composable
private fun LiveMiniPhonePreview(
    appName: String,
    primaryColor: Color,
    accentColor: Color,
    iconBgColor: Color,
    iconFgColor: Color,
    iconType: IconType,
    iconMonogram: String,
    iconSymbol: IconSymbol,
    navigationStyle: NavigationStyle,
    screens: List<CustomScreenConfig>
) {
    var previewTab by remember { mutableIntStateOf(0) }
    val onPrimary = if (primaryColor.luminance() > 0.5f) Color(0xFF1A1C1E) else Color.White
    val onAccent = if (accentColor.luminance() > 0.5f) Color(0xFF1A1C1E) else Color.White

    Box(
        modifier = Modifier
            .fillMaxWidth()
            .testTag("mini_phone_preview"),
        contentAlignment = Alignment.Center
    ) {
        Surface(
            modifier = Modifier
                .widthIn(max = 260.dp)
                .fillMaxWidth(),
            shape = RoundedCornerShape(28.dp),
            color = Color(0xFF1A1C1E),
            shadowElevation = 6.dp
        ) {
            Box(
                modifier = Modifier
                    .padding(6.dp)
                    .clip(RoundedCornerShape(22.dp))
                    .background(Color(0xFFFAFAFC))
            ) {
                Column(modifier = Modifier.fillMaxWidth()) {
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .background(primaryColor)
                            .padding(horizontal = 14.dp, vertical = 6.dp)
                    ) {
                        Text(
                            text = "9:41",
                            fontSize = 10.sp,
                            fontWeight = FontWeight.SemiBold,
                            color = onPrimary,
                            modifier = Modifier.align(Alignment.CenterStart)
                        )
                        Box(
                            modifier = Modifier
                                .width(42.dp)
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

                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .background(primaryColor)
                            .padding(horizontal = 14.dp, vertical = 10.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        Box(
                            modifier = Modifier
                                .size(30.dp)
                                .clip(RoundedCornerShape(9.dp))
                                .background(iconBgColor),
                            contentAlignment = Alignment.Center
                        ) {
                            if (iconType == IconType.MONOGRAM) {
                                Text(
                                    text = iconMonogram.take(2).uppercase(),
                                    fontSize = 12.sp,
                                    fontWeight = FontWeight.Bold,
                                    color = iconFgColor,
                                    modifier = Modifier.testTag("preview_icon_monogram")
                                )
                            } else {
                                Icon(
                                    imageVector = iconSymbol.toImageVector(),
                                    contentDescription = iconSymbol.label,
                                    tint = iconFgColor,
                                    modifier = Modifier
                                        .size(18.dp)
                                        .testTag("preview_icon_symbol")
                                )
                            }
                        }
                        Text(
                            text = appName,
                            color = onPrimary,
                            style = MaterialTheme.typography.titleSmall,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis,
                            modifier = Modifier.testTag("preview_app_name")
                        )
                    }

                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(126.dp)
                            .padding(12.dp)
                    ) {
                        Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                            Surface(
                                shape = RoundedCornerShape(12.dp),
                                color = Color.White,
                                border = BorderStroke(1.dp, Color(0xFFE4E7EC)),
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
                                            .background(accentColor.copy(alpha = 0.16f)),
                                        contentAlignment = Alignment.Center
                                    ) {
                                        Box(
                                            modifier = Modifier
                                                .size(10.dp)
                                                .clip(CircleShape)
                                                .background(accentColor)
                                        )
                                    }
                                    Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                                        Box(
                                            modifier = Modifier
                                                .width(86.dp)
                                                .height(8.dp)
                                                .clip(CircleShape)
                                                .background(Color(0xFF1A1C1E).copy(alpha = 0.78f))
                                        )
                                        Box(
                                            modifier = Modifier
                                                .width(56.dp)
                                                .height(6.dp)
                                                .clip(CircleShape)
                                                .background(Color(0xFF8A919E).copy(alpha = 0.5f))
                                        )
                                    }
                                }
                            }

                            Surface(
                                shape = RoundedCornerShape(12.dp),
                                color = SurfaceSoftTint,
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .height(34.dp)
                            ) {}
                        }

                        Surface(
                            shape = RoundedCornerShape(12.dp),
                            color = accentColor,
                            shadowElevation = 2.dp,
                            modifier = Modifier
                                .size(34.dp)
                                .align(Alignment.BottomEnd)
                        ) {
                            Box(contentAlignment = Alignment.Center) {
                                Icon(
                                    imageVector = Icons.Default.Add,
                                    contentDescription = null,
                                    tint = onAccent,
                                    modifier = Modifier.size(18.dp)
                                )
                            }
                        }
                    }

                    AnimatedVisibility(
                        visible = navigationStyle == NavigationStyle.BOTTOM_BAR,
                        enter = expandVertically() + fadeIn(),
                        exit = shrinkVertically() + fadeOut()
                    ) {
                        Surface(
                            color = Color.White,
                            border = BorderStroke(1.dp, Color(0xFFE4E7EC)),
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
                                val previewScreens = screens.ifEmpty { CustomScreenConfig.defaultScreens() }
                                val clampedSelected = previewTab.coerceIn(0, previewScreens.lastIndex)
                                previewScreens.forEachIndexed { idx, screen ->
                                    val selected = clampedSelected == idx
                                    Column(
                                        horizontalAlignment = Alignment.CenterHorizontally,
                                        modifier = Modifier
                                            .weight(1f)
                                            .clip(RoundedCornerShape(8.dp))
                                            .clickable { previewTab = idx }
                                            .padding(horizontal = 2.dp, vertical = 2.dp)
                                    ) {
                                        Icon(
                                            imageVector = screen.icon.toRoundedVector(),
                                            contentDescription = screen.name,
                                            tint = if (selected) primaryColor else Color(0xFF8A919E),
                                            modifier = Modifier.size(16.dp)
                                        )
                                        Text(
                                            text = screen.name.ifBlank { "Tab" },
                                            fontSize = 8.sp,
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
private fun ColorPickerSection(
    title: String,
    hexValue: String,
    swatches: List<String>,
    testTagPrefix: String,
    onColorSelected: (String) -> Unit
) {
    Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
        FieldLabelWithInfo(label = title)
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            swatches.forEach { hex ->
                val swatchColor = parseHexColor(hex, Color.Gray)
                val selected = hexValue.equals(hex, ignoreCase = true)
                val checkTint = if (swatchColor.luminance() > 0.5f) Color(0xFF1A1C1E) else Color.White

                Box(
                    modifier = Modifier
                        .minimumInteractiveComponentSize()
                        .size(36.dp)
                        .clip(CircleShape)
                        .background(swatchColor)
                        .border(
                            width = if (selected) 2.5.dp else 1.dp,
                            color = if (selected) MaterialTheme.colorScheme.onSurface else MaterialTheme.colorScheme.outlineVariant,
                            shape = CircleShape
                        )
                        .clickable { onColorSelected(hex) }
                        .testTag("${testTagPrefix}_swatch_${hex.removePrefix("#")}"),
                    contentAlignment = Alignment.Center
                ) {
                    if (selected) {
                        Icon(
                            imageVector = Icons.Default.Check,
                            contentDescription = "Selected $hex",
                            tint = checkTint,
                            modifier = Modifier.size(16.dp)
                        )
                    }
                }
            }
        }

        ForgeTextField(
            value = hexValue,
            onValueChange = { input ->
                val cleaned = input.uppercase().take(7)
                onColorSelected(cleaned)
            },
            placeholder = "#4F46E5",
            testTag = "${testTagPrefix}_hex_input",
            isMonospace = true
        )
    }
}

private fun IconSymbol.toImageVector(): ImageVector = when (this) {
    IconSymbol.BOLT -> Icons.Default.Bolt
    IconSymbol.STAR -> Icons.Default.Star
    IconSymbol.HEART -> Icons.Default.Favorite
    IconSymbol.WALLET -> Icons.Default.AccountBalanceWallet
    IconSymbol.COMPASS -> Icons.Default.Explore
    IconSymbol.NOTES -> Icons.Default.Description
    IconSymbol.SHIELD -> Icons.Default.Shield
    IconSymbol.CODE -> Icons.Default.Code
}

private fun parseHexColor(hex: String, fallback: Color): Color {
    val cleaned = hex.trim().uppercase().removePrefix("#").removePrefix("0XFF")
    if (!cleaned.matches(Regex("^[0-9A-F]{6}$"))) return fallback
    return runCatching { Color(android.graphics.Color.parseColor("#$cleaned")) }.getOrElse { fallback }
}
