package com.teribono.ahsantcr.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.teribono.ahsantcr.model.*
import com.teribono.ahsantcr.ui.components.FieldLabelWithInfo
import com.teribono.ahsantcr.ui.components.ForgeCard
import com.teribono.ahsantcr.ui.components.ForgeTextField
import com.teribono.ahsantcr.ui.theme.SurfaceSoftTint
import kotlin.math.roundToInt

@Composable
internal fun StudioDesignTab(
    config: AppProjectConfig,
    onConfigChange: ((AppProjectConfig) -> AppProjectConfig) -> Unit,
    onIconMonogramChange: (String) -> Unit,
    onInfoClick: (InfoTopic) -> Unit
) {
    Column(verticalArrangement = Arrangement.spacedBy(14.dp)) {
        // Launcher Icon Studio
        ForgeCard {
            FieldLabelWithInfo("Launcher Icon", InfoTopic.ICON_STUDIO, onInfoClick)
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                IconType.entries.forEach { type ->
                    FilterChip(
                        selected = config.iconType == type,
                        onClick = { onConfigChange { it.copy(iconType = type) } },
                        label = { Text(type.label) },
                        shape = RoundedCornerShape(12.dp),
                        modifier = Modifier
                            .weight(1f)
                            .heightIn(min = 48.dp)
                            .testTag("icon_type_${type.name.lowercase()}")
                    )
                }
            }

            if (config.iconType == IconType.MONOGRAM) {
                ForgeTextField(
                    value = config.iconMonogram,
                    onValueChange = onIconMonogramChange,
                    placeholder = "TB",
                    testTag = "icon_monogram_input",
                    isMonospace = true
                )
            } else {
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    listOf(IconSymbol.entries.take(5), IconSymbol.entries.drop(5)).forEach { rowSymbols ->
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            rowSymbols.forEach { symbol ->
                                val selected = config.iconSymbol == symbol
                                Surface(
                                    shape = RoundedCornerShape(12.dp),
                                    color = if (selected) MaterialTheme.colorScheme.primaryContainer else SurfaceSoftTint,
                                    border = BorderStroke(
                                        if (selected) 2.dp else 1.dp,
                                        if (selected) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.outlineVariant
                                    ),
                                    modifier = Modifier
                                        .weight(1f)
                                        .height(48.dp)
                                        .clip(RoundedCornerShape(12.dp))
                                        .clickable { onConfigChange { it.copy(iconSymbol = symbol) } }
                                        .testTag("icon_symbol_${symbol.name.lowercase()}")
                                ) {
                                    Box(contentAlignment = Alignment.Center) {
                                        Icon(
                                            imageVector = symbol.toImageVector(),
                                            contentDescription = symbol.label,
                                            tint = if (selected) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.onSurfaceVariant,
                                            modifier = Modifier.size(20.dp)
                                        )
                                    }
                                }
                            }
                        }
                    }
                }
            }

            HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant)
            ColorPickerSection("Icon Color", config.iconForegroundHex, IconFgSwatches, "icon_fg_color") { hex ->
                onConfigChange { it.copy(iconForegroundHex = hex) }
            }
            HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant)
            ColorPickerSection("Icon Background", config.iconBgColorHex, IconBgSwatches, "icon_bg_color") { hex ->
                onConfigChange { it.copy(iconBgColorHex = hex) }
            }
        }

        // 8 Pro Theme Palettes + Custom Colors
        ForgeCard {
            FieldLabelWithInfo("Theme Palettes", InfoTopic.THEME_PRESET, onInfoClick)
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .horizontalScroll(rememberScrollState()),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                ThemePreset.entries.forEach { preset ->
                    val dotPrimary = parseHexColor(preset.primaryHex, Color(0xFF4F46E5))
                    val dotAccent = parseHexColor(preset.accentHex, Color(0xFF0EA5E9))
                    FilterChip(
                        selected = config.themePreset == preset,
                        onClick = {
                            onConfigChange { current ->
                                if (preset == ThemePreset.CUSTOM) {
                                    current.copy(themePreset = ThemePreset.CUSTOM)
                                        .withExtra(ModeExtraKeys.THEME_PRESET, ThemePreset.CUSTOM.name)
                                } else {
                                    current.copy(
                                        themePreset = preset,
                                        primaryColorHex = preset.primaryHex,
                                        accentColorHex = preset.accentHex,
                                        iconBgColorHex = preset.iconBgHex,
                                        iconForegroundHex = preset.iconFgHex
                                    ).withExtra(ModeExtraKeys.THEME_PRESET, preset.name)
                                }
                            }
                        },
                        leadingIcon = {
                            Row(horizontalArrangement = Arrangement.spacedBy(2.dp)) {
                                Box(
                                    modifier = Modifier
                                        .size(10.dp)
                                        .clip(CircleShape)
                                        .background(dotPrimary)
                                        .border(0.5.dp, Color.Black.copy(alpha = 0.15f), CircleShape)
                                )
                                Box(
                                    modifier = Modifier
                                        .size(10.dp)
                                        .clip(CircleShape)
                                        .background(dotAccent)
                                        .border(0.5.dp, Color.Black.copy(alpha = 0.15f), CircleShape)
                                )
                            }
                        },
                        label = { Text(preset.label, maxLines = 1) },
                        shape = RoundedCornerShape(12.dp),
                        modifier = Modifier
                            .heightIn(min = 48.dp)
                            .testTag("theme_preset_${preset.name.lowercase()}")
                    )
                }
            }

            HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant)
            ColorPickerSection("Primary Color", config.primaryColorHex, PrimarySwatches, "primary_color") { hex ->
                onConfigChange {
                    it.copy(themePreset = ThemePreset.CUSTOM, primaryColorHex = hex)
                        .withExtra(ModeExtraKeys.THEME_PRESET, ThemePreset.CUSTOM.name)
                }
            }
            HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant)
            ColorPickerSection("Accent Color", config.accentColorHex, AccentSwatches, "accent_color") { hex ->
                onConfigChange {
                    it.copy(themePreset = ThemePreset.CUSTOM, accentColorHex = hex)
                        .withExtra(ModeExtraKeys.THEME_PRESET, ThemePreset.CUSTOM.name)
                }
            }
        }

        // Surface & Geometry
        ForgeCard {
            FieldLabelWithInfo("UI Skin", InfoTopic.UI_SKIN, onInfoClick)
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
                                label = { Text(skin.label, maxLines = 1, overflow = TextOverflow.Ellipsis) },
                                shape = RoundedCornerShape(12.dp),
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
            FieldLabelWithInfo("Header Style", InfoTopic.HEADER_STYLE, onInfoClick)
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
                        shape = RoundedCornerShape(12.dp),
                        modifier = Modifier
                            .heightIn(min = 48.dp)
                            .testTag("header_style_${header.name.lowercase()}")
                    )
                }
            }

            HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant)
            FieldLabelWithInfo("Font Style", InfoTopic.FONT_STYLE, onInfoClick)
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
                        shape = RoundedCornerShape(12.dp),
                        modifier = Modifier
                            .heightIn(min = 48.dp)
                            .testTag("font_style_${font.name.lowercase()}")
                    )
                }
            }

            HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant)
            FieldLabelWithInfo("Button Shape", InfoTopic.BUTTON_STYLE, onInfoClick)
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                ButtonStyle.entries.forEach { style ->
                    FilterChip(
                        selected = config.buttonStyle == style,
                        onClick = { onConfigChange { it.copy(buttonStyle = style) } },
                        label = { Text(style.label, maxLines = 1) },
                        shape = RoundedCornerShape(style.cornerDp(32)),
                        modifier = Modifier
                            .weight(1f)
                            .heightIn(min = 48.dp)
                            .testTag("button_style_${style.name.lowercase()}")
                    )
                }
            }

            HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant)
            FieldLabelWithInfo("Content Density", InfoTopic.DENSITY, onInfoClick)
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                ContentDensity.entries.forEach { density ->
                    FilterChip(
                        selected = config.contentDensity == density,
                        onClick = { onConfigChange { it.copy(contentDensity = density) } },
                        label = { Text(density.label, maxLines = 1, overflow = TextOverflow.Ellipsis) },
                        shape = RoundedCornerShape(12.dp),
                        modifier = Modifier
                            .weight(1f)
                            .heightIn(min = 48.dp)
                            .testTag("density_${density.name.lowercase()}")
                    )
                }
            }

            HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant)
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Box(modifier = Modifier.weight(1f)) {
                    FieldLabelWithInfo("Card Radius", InfoTopic.CARD_RADIUS, onInfoClick)
                }
                Text(
                    text = "${config.cardCornerDp}dp",
                    style = MaterialTheme.typography.labelLarge.copy(fontWeight = FontWeight.SemiBold),
                    color = MaterialTheme.colorScheme.primary
                )
            }
            Slider(
                value = config.cardCornerDp.toFloat(),
                onValueChange = { v -> onConfigChange { it.copy(cardCornerDp = v.roundToInt().coerceIn(0, 32)) } },
                valueRange = 0f..32f,
                modifier = Modifier.testTag("card_radius_slider")
            )

            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Box(modifier = Modifier.weight(1f)) {
                    FieldLabelWithInfo("Card Elevation", InfoTopic.ELEVATION, onInfoClick)
                }
                Text(
                    text = "${config.cardElevationDp}dp",
                    style = MaterialTheme.typography.labelLarge.copy(fontWeight = FontWeight.SemiBold),
                    color = MaterialTheme.colorScheme.primary
                )
            }
            Slider(
                value = config.cardElevationDp.toFloat(),
                onValueChange = { v -> onConfigChange { it.copy(cardElevationDp = v.roundToInt().coerceIn(0, 12)) } },
                valueRange = 0f..12f,
                modifier = Modifier.testTag("card_elevation_slider")
            )
        }
    }
}
