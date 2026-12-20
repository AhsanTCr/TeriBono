package com.teribono.ahsantcr.ui.screens

import androidx.activity.compose.BackHandler
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.CheckCircle
import androidx.compose.material.icons.outlined.Info
import androidx.compose.material.icons.rounded.SwapHoriz
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.teribono.ahsantcr.model.*
import com.teribono.ahsantcr.ui.components.FieldLabelWithInfo
import com.teribono.ahsantcr.ui.components.ForgeCard
import com.teribono.ahsantcr.ui.components.ForgeTextField
import com.teribono.ahsantcr.ui.theme.ForgeEmerald
import com.teribono.ahsantcr.ui.theme.SurfaceIndigoTint
import com.teribono.ahsantcr.ui.theme.SurfaceMintTint
import com.teribono.ahsantcr.ui.theme.SurfaceSoftTint

private val OFFLINE_TOOL_MODES = setOf(
    AppMode.CALCULATOR_SUITE,
    AppMode.EXPENSE_TRACKER,
    AppMode.PASSWORD_VAULT,
    AppMode.ISLAMIC_TOOLKIT,
    AppMode.HABIT_FITNESS,
    AppMode.QR_SCANNER,
    AppMode.PDF_READER,
    AppMode.DOCUMENT_SCANNER
)

@Composable
internal fun StudioQuickBuildSection(
    config: AppProjectConfig,
    onConfigChange: ((AppProjectConfig) -> AppProjectConfig) -> Unit,
    onAppNameChange: (String) -> Unit,
    onIconMonogramChange: (String) -> Unit,
    onOpenModePicker: () -> Unit,
    onInfoClick: (InfoTopic) -> Unit
) {
    Column(verticalArrangement = Arrangement.spacedBy(14.dp)) {
        // Selected Mode Card
        ForgeCard(containerColor = SurfaceIndigoTint) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                Surface(
                    shape = RoundedCornerShape(12.dp),
                    color = MaterialTheme.colorScheme.surface,
                    modifier = Modifier.size(42.dp)
                ) {
                    Box(contentAlignment = Alignment.Center) {
                        Icon(
                            imageVector = config.appMode.toRoundedIcon(),
                            contentDescription = config.appMode.label,
                            tint = MaterialTheme.colorScheme.primary,
                            modifier = Modifier.size(22.dp)
                        )
                    }
                }
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = config.appMode.label,
                        style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.SemiBold),
                        color = MaterialTheme.colorScheme.onSurface
                    )
                    Text(
                        text = config.appMode.description,
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                        maxLines = 2,
                        overflow = TextOverflow.Ellipsis
                    )
                }
                OutlinedButton(
                    onClick = onOpenModePicker,
                    shape = RoundedCornerShape(12.dp),
                    contentPadding = PaddingValues(horizontal = 12.dp),
                    modifier = Modifier
                        .heightIn(min = 48.dp)
                        .testTag("change_app_mode_button")
                ) {
                    Icon(Icons.Rounded.SwapHoriz, null, modifier = Modifier.size(16.dp))
                    Spacer(modifier = Modifier.width(4.dp))
                    Text("Modes")
                }
            }
        }

        // Identity & Look: App Name, Icon Generator, Primary Color, Navigation (Bottom Bar vs Single Screen)
        ForgeCard {
            Text(
                text = "Identity & Look",
                style = MaterialTheme.typography.titleMedium,
                color = MaterialTheme.colorScheme.onSurface
            )

            Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                FieldLabelWithInfo("App Name")
                ForgeTextField(
                    value = config.appName,
                    onValueChange = onAppNameChange,
                    placeholder = "PulseNotes",
                    testTag = "quick_app_name_input"
                )
            }

            HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant)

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
                            .testTag("quick_icon_type_${type.name.lowercase()}")
                    )
                }
            }

            if (config.iconType == IconType.MONOGRAM) {
                ForgeTextField(
                    value = config.iconMonogram,
                    onValueChange = onIconMonogramChange,
                    placeholder = "TB",
                    testTag = "quick_icon_monogram_input",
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
                                        .testTag("quick_icon_symbol_${symbol.name.lowercase()}")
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
            ColorPickerSection(
                title = "Primary Color",
                hexValue = config.primaryColorHex,
                swatches = PrimarySwatches,
                testTagPrefix = "quick_primary_color"
            ) { hex ->
                onConfigChange {
                    it.copy(
                        themePreset = ThemePreset.CUSTOM,
                        primaryColorHex = hex,
                        iconForegroundHex = hex
                    ).withExtra(ModeExtraKeys.THEME_PRESET, ThemePreset.CUSTOM.name)
                }
            }

            HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant)
            FieldLabelWithInfo("Navigation", InfoTopic.NAVIGATION_MODE, onInfoClick)
            val isSingleScreen = config.navigationStyle == NavigationStyle.SINGLE_SCREEN
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                FilterChip(
                    selected = !isSingleScreen,
                    onClick = {
                        onConfigChange {
                            val target = if (it.navigationStyle == NavigationStyle.FLOATING_PILL) {
                                NavigationStyle.FLOATING_PILL
                            } else {
                                NavigationStyle.BOTTOM_BAR
                            }
                            it.copy(navigationStyle = target)
                        }
                    },
                    label = { Text("Bottom Bar") },
                    shape = RoundedCornerShape(12.dp),
                    modifier = Modifier
                        .weight(1f)
                        .heightIn(min = 48.dp)
                        .testTag("quick_nav_bottom_bar")
                )
                FilterChip(
                    selected = isSingleScreen,
                    onClick = { onConfigChange { it.copy(navigationStyle = NavigationStyle.SINGLE_SCREEN) } },
                    label = { Text("Single Screen") },
                    shape = RoundedCornerShape(12.dp),
                    modifier = Modifier
                        .weight(1f)
                        .heightIn(min = 48.dp)
                        .testTag("quick_nav_single_screen")
                )
            }
        }

        // Strict Context-Aware Mode-Specific Controls ONLY
        StrictContextAwareControls(
            config = config,
            onConfigChange = onConfigChange,
            onInfoClick = onInfoClick
        )
    }
}

@Composable
private fun StrictContextAwareControls(
    config: AppProjectConfig,
    onConfigChange: ((AppProjectConfig) -> AppProjectConfig) -> Unit,
    onInfoClick: (InfoTopic) -> Unit
) {
    when (config.appMode) {
        AppMode.WEBVIEW -> {
            ForgeCard {
                Text(
                    text = "Website Settings",
                    style = MaterialTheme.typography.titleMedium,
                    color = MaterialTheme.colorScheme.onSurface
                )
                FieldLabelWithInfo("Website URL", InfoTopic.APP_URL, onInfoClick)
                ForgeTextField(
                    value = config.appUrl,
                    onValueChange = { url -> onConfigChange { it.copy(appUrl = url.trim()) } },
                    placeholder = "https://example.com",
                    testTag = "quick_webview_url_input",
                    isMonospace = true
                )
                SwitchRow(
                    label = "Ad Blocker",
                    checked = config.enableAdBlocker,
                    testTag = "quick_ad_blocker_switch"
                ) { enabled ->
                    onConfigChange { it.copy(enableAdBlocker = enabled) }
                }
            }
        }

        AppMode.CATALOG_STORE -> {
            ForgeCard {
                Text(
                    text = "Store Setup",
                    style = MaterialTheme.typography.titleMedium,
                    color = MaterialTheme.colorScheme.onSurface
                )
                FieldLabelWithInfo("WhatsApp Number", InfoTopic.WHATSAPP_NUMBER, onInfoClick)
                ForgeTextField(
                    value = config.whatsappNumber,
                    onValueChange = { v ->
                        onConfigChange { it.copy(whatsappNumber = v.filter(Char::isDigit).take(16)) }
                    },
                    placeholder = "923001234567",
                    testTag = "quick_whatsapp_input",
                    isMonospace = true
                )
                HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant)
                FieldLabelWithInfo("Currency")
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .horizontalScroll(rememberScrollState()),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    CurrencySymbol.entries.forEach { symbol ->
                        FilterChip(
                            selected = config.currencySymbol == symbol,
                            onClick = { onConfigChange { it.copy(currencySymbol = symbol) } },
                            label = { Text(symbol.symbol) },
                            shape = RoundedCornerShape(12.dp),
                            modifier = Modifier
                                .heightIn(min = 48.dp)
                                .testTag("quick_currency_${symbol.name.lowercase()}")
                        )
                    }
                }
            }

            StarterItemsManagerCard(
                config = config,
                onConfigChange = onConfigChange,
                titleLabel = "Products List",
                emptyHint = "Add products with prices and categories."
            )
        }

        AppMode.QUOTES, AppMode.QUIZ, AppMode.NEWS_BLOG, AppMode.GALLERY -> {
            StarterItemsManagerCard(
                config = config,
                onConfigChange = onConfigChange,
                titleLabel = "Starter Items",
                emptyHint = "Add items or paste bulk CSV lines."
            )

            ForgeCard {
                FieldLabelWithInfo("JSON URL (Optional)", InfoTopic.REMOTE_DATA_URL, onInfoClick)
                ForgeTextField(
                    value = config.appDataUrl,
                    onValueChange = { url -> onConfigChange { it.copy(appDataUrl = url.trim()) } },
                    placeholder = "https://example.com/feed.json",
                    testTag = "quick_data_url_input",
                    isMonospace = true
                )
            }
        }

        AppMode.VIDEO_PLAYER, AppMode.AUDIO_PLAYER -> {
            ForgeCard {
                FieldLabelWithInfo("Brightness & Volume Gestures", InfoTopic.VIDEO_GESTURES, onInfoClick)
                Text("Brightness Swipe", style = MaterialTheme.typography.labelMedium)
                GestureSideOptionRow(
                    selected = config.brightnessGestureSide,
                    testTagPrefix = "quick_brightness_side"
                ) { side ->
                    onConfigChange { it.copy(brightnessGestureSide = side) }
                }
                Text("Volume Swipe", style = MaterialTheme.typography.labelMedium)
                GestureSideOptionRow(
                    selected = config.volumeGestureSide,
                    testTagPrefix = "quick_volume_side"
                ) { side ->
                    onConfigChange { it.copy(volumeGestureSide = side) }
                }
            }

            StarterItemsManagerCard(
                config = config,
                onConfigChange = onConfigChange,
                titleLabel = "Playlist Links",
                emptyHint = "Add media titles and stream URLs."
            )
        }

        in OFFLINE_TOOL_MODES -> {
            // Strictly ZERO internet/data clutter for offline tools
            Surface(
                shape = RoundedCornerShape(18.dp),
                color = SurfaceMintTint,
                border = BorderStroke(1.dp, ForgeEmerald.copy(alpha = 0.35f)),
                modifier = Modifier
                    .fillMaxWidth()
                    .testTag("offline_tool_ready_card")
            ) {
                Row(
                    modifier = Modifier.padding(horizontal = 16.dp, vertical = 14.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    Icon(
                        imageVector = Icons.Outlined.CheckCircle,
                        contentDescription = null,
                        tint = ForgeEmerald,
                        modifier = Modifier.size(20.dp)
                    )
                    Column {
                        Text(
                            text = "${config.appMode.label} Ready",
                            style = MaterialTheme.typography.titleSmall,
                            color = MaterialTheme.colorScheme.onSurface
                        )
                        Text(
                            text = "Works 100% offline with built-in tools. Tap Review & Build when ready.",
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                }
            }
        }

        else -> {
            StarterItemsManagerCard(
                config = config,
                onConfigChange = onConfigChange,
                titleLabel = "Starter Items"
            )
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
internal fun AllModesPickerSheet(
    selectedMode: AppMode,
    onSelectMode: (AppMode) -> Unit,
    onCustomInfoClick: (InfoDialogContent) -> Unit,
    onDismiss: () -> Unit
) {
    BackHandler(onBack = onDismiss)

    ModalBottomSheet(
        onDismissRequest = onDismiss,
        containerColor = MaterialTheme.colorScheme.background,
        shape = RoundedCornerShape(topStart = 24.dp, topEnd = 24.dp)
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .heightIn(max = 560.dp)
                .verticalScroll(rememberScrollState())
                .padding(horizontal = 20.dp)
                .padding(bottom = 24.dp),
            verticalArrangement = Arrangement.spacedBy(14.dp)
        ) {
            Text(
                text = "Choose App Mode",
                style = MaterialTheme.typography.titleLarge,
                color = MaterialTheme.colorScheme.onBackground
            )

            AppModeCategory.entries.forEach { category ->
                val modes = AppMode.entries.filter { it.category == category }
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    Text(
                        text = category.title,
                        style = MaterialTheme.typography.labelMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                    modes.chunked(2).forEach { pair ->
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            pair.forEach { mode ->
                                val selected = selectedMode == mode
                                Surface(
                                    shape = RoundedCornerShape(16.dp),
                                    color = if (selected) SurfaceIndigoTint else SurfaceSoftTint,
                                    border = BorderStroke(
                                        width = if (selected) 1.5.dp else 1.dp,
                                        color = if (selected) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.outlineVariant
                                    ),
                                    modifier = Modifier
                                        .weight(1f)
                                        .heightIn(min = 52.dp)
                                        .clip(RoundedCornerShape(16.dp))
                                        .clickable {
                                            onSelectMode(mode)
                                            onDismiss()
                                        }
                                        .testTag("mode_card_${mode.name.lowercase()}")
                                ) {
                                    Row(
                                        modifier = Modifier
                                            .fillMaxWidth()
                                            .padding(start = 10.dp, end = 2.dp, top = 4.dp, bottom = 4.dp),
                                        verticalAlignment = Alignment.CenterVertically
                                    ) {
                                        Icon(
                                            imageVector = mode.toRoundedIcon(),
                                            contentDescription = mode.label,
                                            tint = if (selected) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.onSurfaceVariant,
                                            modifier = Modifier.size(18.dp)
                                        )
                                        Spacer(modifier = Modifier.width(6.dp))
                                        Text(
                                            text = mode.label,
                                            style = MaterialTheme.typography.labelMedium.copy(
                                                fontWeight = if (selected) FontWeight.SemiBold else FontWeight.Medium
                                            ),
                                            color = if (selected) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.onSurface,
                                            maxLines = 1,
                                            overflow = TextOverflow.Ellipsis,
                                            modifier = Modifier.weight(1f)
                                        )
                                        IconButton(
                                            onClick = {
                                                onCustomInfoClick(InfoDialogContent(mode.label, mode.description))
                                            },
                                            modifier = Modifier.testTag("info_mode_${mode.name.lowercase()}")
                                        ) {
                                            Icon(
                                                imageVector = Icons.Outlined.Info,
                                                contentDescription = "${mode.label} info",
                                                tint = MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.72f),
                                                modifier = Modifier.size(16.dp)
                                            )
                                        }
                                    }
                                }
                            }
                            if (pair.size == 1) Spacer(modifier = Modifier.weight(1f))
                        }
                    }
                }
            }
        }
    }
}
