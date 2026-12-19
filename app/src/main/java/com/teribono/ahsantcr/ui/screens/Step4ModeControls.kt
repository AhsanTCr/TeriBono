package com.teribono.ahsantcr.ui.screens

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.expandVertically
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.shrinkVertically
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.AccountBalanceWallet
import androidx.compose.material.icons.rounded.Article
import androidx.compose.material.icons.rounded.Calculate
import androidx.compose.material.icons.rounded.Collections
import androidx.compose.material.icons.rounded.Dashboard
import androidx.compose.material.icons.rounded.DocumentScanner
import androidx.compose.material.icons.rounded.Event
import androidx.compose.material.icons.rounded.FitnessCenter
import androidx.compose.material.icons.rounded.FormatQuote
import androidx.compose.material.icons.rounded.GraphicEq
import androidx.compose.material.icons.rounded.Language
import androidx.compose.material.icons.rounded.Lock
import androidx.compose.material.icons.rounded.Mosque
import androidx.compose.material.icons.rounded.PictureAsPdf
import androidx.compose.material.icons.rounded.PlayCircle
import androidx.compose.material.icons.rounded.QrCodeScanner
import androidx.compose.material.icons.rounded.Quiz
import androidx.compose.material.icons.rounded.Restaurant
import androidx.compose.material.icons.rounded.Storefront
import androidx.compose.material.icons.rounded.Style
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.teribono.ahsantcr.model.AppMode
import com.teribono.ahsantcr.model.AppProjectConfig
import com.teribono.ahsantcr.model.CurrencySymbol
import com.teribono.ahsantcr.model.GestureSide
import com.teribono.ahsantcr.model.InfoTopic
import com.teribono.ahsantcr.ui.components.FieldLabelWithInfo
import com.teribono.ahsantcr.ui.components.ForgeCard
import com.teribono.ahsantcr.ui.components.ForgeTextField
import com.teribono.ahsantcr.ui.theme.JetBrainsMonoFamily
import com.teribono.ahsantcr.ui.theme.SurfaceSoftTint

@Composable
internal fun ContextualModeControlsCard(
    config: AppProjectConfig,
    onConfigChange: ((AppProjectConfig) -> AppProjectConfig) -> Unit,
    onInfoClick: (InfoTopic) -> Unit
) {
    val mode = config.appMode
    val hasModeSpecificControls = mode == AppMode.WEBVIEW ||
        mode == AppMode.VIDEO_PLAYER ||
        mode == AppMode.CATALOG_STORE ||
        mode == AppMode.EXPENSE_TRACKER ||
        mode == AppMode.CALCULATOR_SUITE ||
        mode == AppMode.QUIZ ||
        mode == AppMode.FLASHCARDS_STUDY ||
        mode == AppMode.GALLERY ||
        mode == AppMode.QUOTES ||
        mode.supportsRemoteData

    AnimatedVisibility(
        visible = hasModeSpecificControls,
        enter = expandVertically() + fadeIn(),
        exit = shrinkVertically() + fadeOut()
    ) {
        ForgeCard(containerColor = SurfaceSoftTint) {
            Text(
                text = "${mode.label} Settings",
                style = MaterialTheme.typography.titleMedium,
                color = MaterialTheme.colorScheme.onSurface
            )

            // WEBVIEW controls
            if (mode == AppMode.WEBVIEW) {
                Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                    FieldLabelWithInfo(
                        label = "Website URL",
                        infoTopic = InfoTopic.APP_URL,
                        onInfoClick = onInfoClick
                    )
                    ForgeTextField(
                        value = config.appUrl,
                        onValueChange = { v -> onConfigChange { it.copy(appUrl = v.trim()) } },
                        placeholder = "https://example.com",
                        testTag = "app_url_input",
                        isMonospace = true
                    )
                }
                SwitchRow("Ad Blocker", config.enableAdBlocker, "ad_blocker_switch") { checked ->
                    onConfigChange { it.copy(enableAdBlocker = checked) }
                }
                SwitchRow("Pull Refresh", config.enablePullRefresh, "pull_refresh_switch") { checked ->
                    onConfigChange { it.copy(enablePullRefresh = checked) }
                }
                SwitchRow("Web Controls", config.showWebControls, "web_controls_switch") { checked ->
                    onConfigChange { it.copy(showWebControls = checked) }
                }
            }

            // VIDEO_PLAYER controls
            if (mode == AppMode.VIDEO_PLAYER) {
                FieldLabelWithInfo(
                    label = "Brightness Side",
                    infoTopic = InfoTopic.VIDEO_GESTURES,
                    onInfoClick = onInfoClick
                )
                GestureSideRow(
                    selected = config.brightnessGestureSide,
                    testTagPrefix = "brightness_side",
                    onSelect = { side -> onConfigChange { it.copy(brightnessGestureSide = side) } }
                )

                FieldLabelWithInfo(label = "Volume Side")
                GestureSideRow(
                    selected = config.volumeGestureSide,
                    testTagPrefix = "volume_side",
                    onSelect = { side -> onConfigChange { it.copy(volumeGestureSide = side) } }
                )

                FieldLabelWithInfo(label = "Double-Tap Seek")
                IntOptionRow(
                    options = listOf(5, 10, 15, 0),
                    selected = config.doubleTapSeekSec,
                    labelFor = { if (it == 0) "Off" else "${it}s" },
                    testTagPrefix = "double_tap_seek",
                    onSelect = { sec -> onConfigChange { it.copy(doubleTapSeekSec = sec) } }
                )

                SwitchRow("Speed Control", config.enableSpeedControl, "speed_control_switch") { checked ->
                    onConfigChange { it.copy(enableSpeedControl = checked) }
                }
            }

            // CATALOG_STORE WhatsApp
            if (mode == AppMode.CATALOG_STORE) {
                Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                    FieldLabelWithInfo(
                        label = "WhatsApp Number",
                        infoTopic = InfoTopic.WHATSAPP_NUMBER,
                        onInfoClick = onInfoClick
                    )
                    ForgeTextField(
                        value = config.whatsappNumber,
                        onValueChange = { v ->
                            onConfigChange { it.copy(whatsappNumber = v.filter { ch -> ch.isDigit() || ch == '+' }.take(18)) }
                        },
                        placeholder = "923001234567",
                        testTag = "whatsapp_number_input",
                        isMonospace = true
                    )
                }
            }

            // Currency selector for CATALOG_STORE, EXPENSE_TRACKER, CALCULATOR_SUITE
            if (mode == AppMode.CATALOG_STORE || mode == AppMode.EXPENSE_TRACKER || mode == AppMode.CALCULATOR_SUITE) {
                FieldLabelWithInfo(label = "Currency")
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    CurrencySymbol.entries.forEach { curr ->
                        FilterChip(
                            selected = config.currencySymbol == curr,
                            onClick = { onConfigChange { it.copy(currencySymbol = curr) } },
                            label = {
                                Text(
                                    text = curr.symbol,
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis
                                )
                            },
                            shape = RoundedCornerShape(12.dp),
                            modifier = Modifier
                                .weight(1f)
                                .heightIn(min = 48.dp)
                                .testTag("currency_chip_${curr.name.lowercase()}")
                        )
                    }
                }
            }

            // QUIZ & FLASHCARDS_STUDY controls
            if (mode == AppMode.QUIZ || mode == AppMode.FLASHCARDS_STUDY) {
                FieldLabelWithInfo(
                    label = "Timer Sec",
                    infoTopic = InfoTopic.QUIZ_CONTROLS,
                    onInfoClick = onInfoClick
                )
                IntOptionRow(
                    options = listOf(0, 15, 20, 30),
                    selected = config.quizTimerSeconds,
                    labelFor = { if (it == 0) "Off" else "${it}s" },
                    testTagPrefix = "quiz_timer",
                    onSelect = { sec -> onConfigChange { it.copy(quizTimerSeconds = sec) } }
                )
                SwitchRow("Haptics & Sound", config.enableHapticsSound, "haptics_sound_switch") { checked ->
                    onConfigChange { it.copy(enableHapticsSound = checked) }
                }
            }

            // Grid Columns for CATALOG_STORE, GALLERY, QUOTES
            if (mode == AppMode.CATALOG_STORE || mode == AppMode.GALLERY || mode == AppMode.QUOTES) {
                FieldLabelWithInfo(
                    label = "Grid Columns",
                    infoTopic = InfoTopic.GRID_COLUMNS,
                    onInfoClick = onInfoClick
                )
                IntOptionRow(
                    options = listOf(1, 2, 3),
                    selected = config.gridColumns,
                    labelFor = { "$it Col" },
                    testTagPrefix = "grid_cols",
                    onSelect = { cols -> onConfigChange { it.copy(gridColumns = cols) } }
                )
            }

            // Allow Add Items for GALLERY & QUOTES
            if (mode == AppMode.GALLERY || mode == AppMode.QUOTES) {
                SwitchRow("Allow Add Items", config.allowUserAddItems, "allow_add_items_switch") { checked ->
                    onConfigChange { it.copy(allowUserAddItems = checked) }
                }
            }

            // Optional Remote Data Feed & Starter Items JSON for data-capable modes
            if (mode.supportsRemoteData) {
                HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant)

                Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                    FieldLabelWithInfo(
                        label = "Remote JSON/RSS",
                        infoTopic = InfoTopic.REMOTE_DATA_URL,
                        onInfoClick = onInfoClick
                    )
                    ForgeTextField(
                        value = config.appDataUrl,
                        onValueChange = { v -> onConfigChange { it.copy(appDataUrl = v.trim()) } },
                        placeholder = "https://example.com/feed.json",
                        testTag = "app_data_url_input",
                        isMonospace = true
                    )
                }

                Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                    FieldLabelWithInfo(
                        label = "Starter Items JSON",
                        infoTopic = InfoTopic.STARTER_ITEMS_JSON,
                        onInfoClick = onInfoClick
                    )
                    OutlinedTextField(
                        value = config.initialItemsJson,
                        onValueChange = { v -> onConfigChange { it.copy(initialItemsJson = v) } },
                        placeholder = {
                            Text(
                                text = "[{\"title\":\"Hello\"}]",
                                style = MaterialTheme.typography.bodySmall.copy(fontFamily = JetBrainsMonoFamily)
                            )
                        },
                        textStyle = MaterialTheme.typography.bodySmall.copy(fontFamily = JetBrainsMonoFamily),
                        minLines = 2,
                        maxLines = 5,
                        shape = RoundedCornerShape(14.dp),
                        colors = OutlinedTextFieldDefaults.colors(
                            focusedBorderColor = MaterialTheme.colorScheme.primary,
                            unfocusedBorderColor = MaterialTheme.colorScheme.outlineVariant,
                            focusedContainerColor = MaterialTheme.colorScheme.background,
                            unfocusedContainerColor = MaterialTheme.colorScheme.background
                        ),
                        modifier = Modifier
                            .fillMaxWidth()
                            .testTag("initial_items_json_input")
                    )
                }
            }
        }
    }
}

@Composable
internal fun SwitchRow(
    label: String,
    checked: Boolean,
    testTag: String,
    onCheckedChange: (Boolean) -> Unit
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .heightIn(min = 48.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.SpaceBetween
    ) {
        Text(
            text = label,
            style = MaterialTheme.typography.titleSmall,
            color = MaterialTheme.colorScheme.onSurface
        )
        Switch(
            checked = checked,
            onCheckedChange = onCheckedChange,
            modifier = Modifier.testTag(testTag)
        )
    }
}

@Composable
private fun GestureSideRow(
    selected: GestureSide,
    testTagPrefix: String,
    onSelect: (GestureSide) -> Unit
) {
    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.spacedBy(8.dp)
    ) {
        GestureSide.entries.forEach { side ->
            FilterChip(
                selected = selected == side,
                onClick = { onSelect(side) },
                label = { Text(side.label, maxLines = 1) },
                shape = RoundedCornerShape(12.dp),
                modifier = Modifier
                    .weight(1f)
                    .heightIn(min = 48.dp)
                    .testTag("${testTagPrefix}_${side.name.lowercase()}")
            )
        }
    }
}

@Composable
internal fun IntOptionRow(
    options: List<Int>,
    selected: Int,
    labelFor: (Int) -> String,
    testTagPrefix: String,
    onSelect: (Int) -> Unit
) {
    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.spacedBy(8.dp)
    ) {
        options.forEach { value ->
            FilterChip(
                selected = selected == value,
                onClick = { onSelect(value) },
                label = { Text(labelFor(value), maxLines = 1) },
                shape = RoundedCornerShape(12.dp),
                modifier = Modifier
                    .weight(1f)
                    .heightIn(min = 48.dp)
                    .testTag("${testTagPrefix}_$value")
            )
        }
    }
}

internal fun AppMode.toRoundedIcon(): ImageVector = when (this) {
    AppMode.WEBVIEW -> Icons.Rounded.Language
    AppMode.NEWS_BLOG -> Icons.Rounded.Article
    AppMode.PDF_READER -> Icons.Rounded.PictureAsPdf
    AppMode.DOCUMENT_SCANNER -> Icons.Rounded.DocumentScanner
    AppMode.VIDEO_PLAYER -> Icons.Rounded.PlayCircle
    AppMode.AUDIO_PLAYER -> Icons.Rounded.GraphicEq
    AppMode.GALLERY -> Icons.Rounded.Collections
    AppMode.QUOTES -> Icons.Rounded.FormatQuote
    AppMode.QUIZ -> Icons.Rounded.Quiz
    AppMode.FLASHCARDS_STUDY -> Icons.Rounded.Style
    AppMode.EXPENSE_TRACKER -> Icons.Rounded.AccountBalanceWallet
    AppMode.QR_SCANNER -> Icons.Rounded.QrCodeScanner
    AppMode.CALCULATOR_SUITE -> Icons.Rounded.Calculate
    AppMode.PASSWORD_VAULT -> Icons.Rounded.Lock
    AppMode.ISLAMIC_TOOLKIT -> Icons.Rounded.Mosque
    AppMode.RECIPE_BOOK -> Icons.Rounded.Restaurant
    AppMode.HABIT_FITNESS -> Icons.Rounded.FitnessCenter
    AppMode.EVENT_COUNTDOWN -> Icons.Rounded.Event
    AppMode.CATALOG_STORE -> Icons.Rounded.Storefront
    AppMode.DASHBOARD -> Icons.Rounded.Dashboard
}
