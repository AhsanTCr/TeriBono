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
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Check
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.luminance
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.teribono.ahsantcr.model.AppProjectConfig
import com.teribono.ahsantcr.model.FontStyle
import com.teribono.ahsantcr.model.HeaderStyle
import com.teribono.ahsantcr.model.IconSymbol
import com.teribono.ahsantcr.model.IconType
import com.teribono.ahsantcr.model.InfoTopic
import com.teribono.ahsantcr.model.NavigationStyle
import com.teribono.ahsantcr.model.UiSkin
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
    onConfigChange: ((AppProjectConfig) -> AppProjectConfig) -> Unit,
    onIconMonogramChange: (String) -> Unit,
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
            brandTagline = config.brandTagline,
            primaryColor = primaryColor,
            accentColor = accentColor,
            iconBgColor = iconBgColor,
            iconFgColor = iconFgColor,
            iconType = config.iconType,
            iconMonogram = config.iconMonogram.ifBlank { "AP" },
            iconSymbol = config.iconSymbol,
            uiSkin = config.uiSkin,
            headerStyle = config.headerStyle,
            fontStyle = config.fontStyle,
            cardCornerDp = config.cardCornerDp,
            navigationStyle = config.navigationStyle,
            customHomeTab = config.customHomeTab,
            customExtraTab = config.customExtraTab,
            customSettingsTab = config.customSettingsTab
        )

        // Launcher Icon Studio (Monogram vs 10 Symbols)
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
                        onClick = { onConfigChange { it.copy(iconType = type) } },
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
                // 2 neat rows of 5 symbols = 10 total
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    listOf(IconSymbol.entries.take(5), IconSymbol.entries.drop(5)).forEach { rowSymbols ->
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            rowSymbols.forEach { symbol ->
                                SymbolPickerButton(
                                    symbol = symbol,
                                    selected = config.iconSymbol == symbol,
                                    onClick = { onConfigChange { it.copy(iconSymbol = symbol) } },
                                    modifier = Modifier.weight(1f)
                                )
                            }
                        }
                    }
                }
            }

            HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant)

            ColorPickerSection(
                title = "Icon Color",
                hexValue = config.iconForegroundHex,
                swatches = IconFgSwatches,
                testTagPrefix = "icon_fg_color",
                onColorSelected = { hex -> onConfigChange { it.copy(iconForegroundHex = hex) } }
            )

            HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant)

            ColorPickerSection(
                title = "Icon Background",
                hexValue = config.iconBgColorHex,
                swatches = IconBgSwatches,
                testTagPrefix = "icon_bg_color",
                onColorSelected = { hex -> onConfigChange { it.copy(iconBgColorHex = hex) } }
            )
        }

        // Skin, Header, Typography & Colors
        ForgeCard {
            FieldLabelWithInfo(
                label = "UI Skin",
                infoTopic = InfoTopic.UI_SKIN,
                onInfoClick = onInfoClick
            )
            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                UiSkin.entries.chunked(2).forEach { pair ->
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        pair.forEach { skin ->
                            FilterChip(
                                selected = config.uiSkin == skin,
                                onClick = { onConfigChange { it.copy(uiSkin = skin) } },
                                label = {
                                    Text(
                                        text = skin.label,
                                        maxLines = 1,
                                        overflow = TextOverflow.Ellipsis
                                    )
                                },
                                shape = RoundedCornerShape(14.dp),
                                modifier = Modifier
                                    .weight(1f)
                                    .heightIn(min = 48.dp)
                                    .testTag("ui_skin_${skin.name.lowercase()}")
                            )
                        }
                    }
                }
            }

            HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant)

            FieldLabelWithInfo(
                label = "Header Style",
                infoTopic = InfoTopic.HEADER_STYLE,
                onInfoClick = onInfoClick
            )
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .horizontalScroll(rememberScrollState()),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                HeaderStyle.entries.forEach { header ->
                    FilterChip(
                        selected = config.headerStyle == header,
                        onClick = { onConfigChange { it.copy(headerStyle = header) } },
                        label = { Text(header.label, maxLines = 1) },
                        shape = RoundedCornerShape(14.dp),
                        modifier = Modifier
                            .heightIn(min = 48.dp)
                            .testTag("header_style_${header.name.lowercase()}")
                    )
                }
            }

            HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant)

            FieldLabelWithInfo(
                label = "Font Style",
                infoTopic = InfoTopic.FONT_STYLE,
                onInfoClick = onInfoClick
            )
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .horizontalScroll(rememberScrollState()),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                FontStyle.entries.forEach { font ->
                    FilterChip(
                        selected = config.fontStyle == font,
                        onClick = { onConfigChange { it.copy(fontStyle = font) } },
                        label = { Text(font.label, maxLines = 1) },
                        shape = RoundedCornerShape(14.dp),
                        modifier = Modifier
                            .heightIn(min = 48.dp)
                            .testTag("font_style_${font.name.lowercase()}")
                    )
                }
            }

            HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant)

            ColorPickerSection(
                title = "Primary Color",
                hexValue = config.primaryColorHex,
                swatches = PrimarySwatches,
                testTagPrefix = "primary_color",
                onColorSelected = { hex -> onConfigChange { it.copy(primaryColorHex = hex) } }
            )

            HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant)

            ColorPickerSection(
                title = "Accent Color",
                hexValue = config.accentColorHex,
                swatches = AccentSwatches,
                testTagPrefix = "accent_color",
                onColorSelected = { hex -> onConfigChange { it.copy(accentColorHex = hex) } }
            )
        }

        // Navigation & Editable Tab Labels
        ForgeCard {
            FieldLabelWithInfo(label = "Navigation")
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                NavigationStyle.entries.forEach { style ->
                    FilterChip(
                        selected = config.navigationStyle == style,
                        onClick = { onConfigChange { it.copy(navigationStyle = style) } },
                        label = { Text(style.label) },
                        modifier = Modifier
                            .weight(1f)
                            .heightIn(min = 48.dp)
                            .testTag("nav_chip_${style.name.lowercase()}"),
                        shape = RoundedCornerShape(14.dp)
                    )
                }
            }

            AnimatedVisibility(
                visible = config.navigationStyle == NavigationStyle.BOTTOM_BAR,
                enter = expandVertically() + fadeIn(),
                exit = shrinkVertically() + fadeOut()
            ) {
                Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant)
                    FieldLabelWithInfo(
                        label = "Bottom Tabs",
                        infoTopic = InfoTopic.CUSTOM_TABS,
                        onInfoClick = onInfoClick
                    )
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        ForgeTextField(
                            value = config.customHomeTab,
                            onValueChange = { v -> onConfigChange { it.copy(customHomeTab = v.take(14)) } },
                            placeholder = "Home",
                            testTag = "custom_home_tab_input",
                            modifier = Modifier.weight(1f)
                        )
                        ForgeTextField(
                            value = config.customExtraTab,
                            onValueChange = { v -> onConfigChange { it.copy(customExtraTab = v.take(14)) } },
                            placeholder = "Explore",
                            testTag = "custom_extra_tab_input",
                            modifier = Modifier.weight(1f)
                        )
                        ForgeTextField(
                            value = config.customSettingsTab,
                            onValueChange = { v -> onConfigChange { it.copy(customSettingsTab = v.take(14)) } },
                            placeholder = "Settings",
                            testTag = "custom_settings_tab_input",
                            modifier = Modifier.weight(1f)
                        )
                    }
                }
            }
        }

        Spacer(modifier = Modifier.height(8.dp))
    }
}

@Composable
private fun SymbolPickerButton(
    symbol: IconSymbol,
    selected: Boolean,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    Surface(
        shape = RoundedCornerShape(14.dp),
        color = if (selected) MaterialTheme.colorScheme.primaryContainer else SurfaceSoftTint,
        border = BorderStroke(
            width = if (selected) 2.dp else 1.dp,
            color = if (selected) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.outlineVariant
        ),
        modifier = modifier
            .height(50.dp)
            .clip(RoundedCornerShape(14.dp))
            .clickable(onClick = onClick)
            .testTag("icon_symbol_${symbol.name.lowercase()}")
    ) {
        Box(contentAlignment = Alignment.Center) {
            Icon(
                imageVector = symbol.toImageVector(),
                contentDescription = symbol.label,
                tint = if (selected) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.onSurfaceVariant,
                modifier = Modifier.size(22.dp)
            )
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
                            imageVector = Icons.Rounded.Check,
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
                onColorSelected(input.uppercase().take(7))
            },
            placeholder = "#4F46E5",
            testTag = "${testTagPrefix}_hex_input",
            isMonospace = true
        )
    }
}

private fun parseHexColor(hex: String, fallback: Color): Color {
    val cleaned = hex.trim().uppercase().removePrefix("#").removePrefix("0XFF")
    if (!cleaned.matches(Regex("^[0-9A-F]{6}$"))) return fallback
    return runCatching { Color(android.graphics.Color.parseColor("#$cleaned")) }.getOrElse { fallback }
}
