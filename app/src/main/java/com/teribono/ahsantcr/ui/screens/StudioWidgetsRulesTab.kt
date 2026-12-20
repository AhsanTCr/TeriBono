package com.teribono.ahsantcr.ui.screens

import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.teribono.ahsantcr.model.AppProjectConfig
import com.teribono.ahsantcr.model.InfoTopic
import com.teribono.ahsantcr.model.ModeExtraKeys
import com.teribono.ahsantcr.ui.components.FieldLabelWithInfo
import com.teribono.ahsantcr.ui.components.ForgeCard
import com.teribono.ahsantcr.ui.components.ForgeTextField
import kotlin.math.roundToInt

@Composable
internal fun StudioWidgetsRulesTab(
    config: AppProjectConfig,
    onConfigChange: ((AppProjectConfig) -> AppProjectConfig) -> Unit,
    onInfoClick: (InfoTopic) -> Unit
) {
    val budgetAlertPercent = config.extraInt(ModeExtraKeys.BUDGET_ALERT_PERCENT, 80).coerceIn(50, 100)

    Column(verticalArrangement = Arrangement.spacedBy(14.dp)) {
        // Widget Visibility Matrix (9 switches)
        ForgeCard {
            FieldLabelWithInfo("Widget Visibility")
            SwitchRow("Header Banner", config.showHeaderBanner, "show_header_banner_switch") { v ->
                onConfigChange { it.copy(showHeaderBanner = v) }
            }
            SwitchRow("Search Bar", config.showSearchBar, "show_search_bar_switch") { v ->
                onConfigChange { it.copy(showSearchBar = v) }
            }
            SwitchRow("Category Chips", config.showCategoryChips, "show_category_chips_switch") { v ->
                onConfigChange { it.copy(showCategoryChips = v) }
            }
            SwitchRow("Item Images", config.showItemImages, "show_item_images_switch") { v ->
                onConfigChange { it.copy(showItemImages = v) }
            }
            SwitchRow("Share Button", config.showShareButton, "show_share_button_switch") { v ->
                onConfigChange { it.copy(showShareButton = v) }
            }
            SwitchRow("Copy Button", config.showCopyButton, "show_copy_button_switch") { v ->
                onConfigChange { it.copy(showCopyButton = v) }
            }
            SwitchRow("Favorite Button", config.showFavoriteButton, "show_favorite_button_switch") { v ->
                onConfigChange { it.copy(showFavoriteButton = v) }
            }
            SwitchRow("+ Add FAB", config.showFabAddButton, "show_fab_add_switch") { v ->
                onConfigChange { it.copy(showFabAddButton = v) }
            }
            SwitchRow(
                label = "Assistive Radial FAB",
                checked = config.extraBool(ModeExtraKeys.ENABLE_ASSIST_FAB),
                testTag = "enable_assist_fab_switch"
            ) { v ->
                onConfigChange { it.withExtra(ModeExtraKeys.ENABLE_ASSIST_FAB, v.toString()) }
            }
        }

        // Pinned Live Mini-Widget
        ForgeCard {
            FieldLabelWithInfo("Pinned Mini-Widget", InfoTopic.MODE_EXTRAS, onInfoClick)
            val miniWidgets = listOf(
                "NONE" to "None",
                "CLOCK_HIJRI" to "Live Clock + Hijri",
                "QUICK_NOTE" to "Quick Scratchpad",
                "WATER_MINI" to "Mini Water Tap",
                "AFFIRMATION" to "Daily Affirmation"
            )
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .horizontalScroll(rememberScrollState()),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                miniWidgets.forEach { (key, label) ->
                    FilterChip(
                        selected = config.extra(ModeExtraKeys.PINNED_MINI_WIDGET, "NONE") == key,
                        onClick = { onConfigChange { it.withExtra(ModeExtraKeys.PINNED_MINI_WIDGET, key) } },
                        label = { Text(label, maxLines = 1) },
                        shape = RoundedCornerShape(12.dp),
                        modifier = Modifier
                            .heightIn(min = 48.dp)
                            .testTag("mini_widget_${key.lowercase()}")
                    )
                }
            }
        }

        // Smart Automation Rules
        ForgeCard {
            FieldLabelWithInfo("Smart Automation")

            SwitchRow(
                label = "Auto Night Mode (8PM–6AM)",
                checked = config.extraBool(ModeExtraKeys.AUTO_NIGHT_MODE),
                testTag = "auto_night_mode_switch"
            ) { v ->
                onConfigChange { it.withExtra(ModeExtraKeys.AUTO_NIGHT_MODE, v.toString()) }
            }

            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                Column(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(4.dp)) {
                    Text("Free Delivery Over", style = MaterialTheme.typography.labelMedium, color = MaterialTheme.colorScheme.onSurfaceVariant)
                    ForgeTextField(
                        value = config.extra(ModeExtraKeys.FREE_DELIVERY_THRESHOLD, "0"),
                        onValueChange = { v ->
                            onConfigChange { it.withExtra(ModeExtraKeys.FREE_DELIVERY_THRESHOLD, v.filter(Char::isDigit).take(6)) }
                        },
                        placeholder = "2000",
                        testTag = "automation_free_delivery_input",
                        isMonospace = true
                    )
                }
                Column(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(4.dp)) {
                    Text("Streak Celebration Days", style = MaterialTheme.typography.labelMedium, color = MaterialTheme.colorScheme.onSurfaceVariant)
                    ForgeTextField(
                        value = config.extra(ModeExtraKeys.STREAK_CELEBRATION_DAYS, "7"),
                        onValueChange = { v ->
                            onConfigChange { it.withExtra(ModeExtraKeys.STREAK_CELEBRATION_DAYS, v.filter(Char::isDigit).take(3)) }
                        },
                        placeholder = "7",
                        testTag = "streak_celebration_days_input",
                        isMonospace = true
                    )
                }
            }

            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Text("Budget Alert %", style = MaterialTheme.typography.titleSmall)
                Text(
                    text = "$budgetAlertPercent%",
                    style = MaterialTheme.typography.labelLarge.copy(fontWeight = FontWeight.SemiBold),
                    color = MaterialTheme.colorScheme.primary
                )
            }
            Slider(
                value = budgetAlertPercent.toFloat(),
                onValueChange = { v ->
                    onConfigChange { it.withExtra(ModeExtraKeys.BUDGET_ALERT_PERCENT, v.roundToInt().coerceIn(50, 100).toString()) }
                },
                valueRange = 50f..100f,
                modifier = Modifier.testTag("budget_alert_percent_slider")
            )

            HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant)
            FieldLabelWithInfo("Interactive Poll")
            ForgeTextField(
                value = config.extra(ModeExtraKeys.POLL_QUESTION),
                onValueChange = { v -> onConfigChange { it.withExtra(ModeExtraKeys.POLL_QUESTION, v.take(80)) } },
                placeholder = "Poll Question (e.g. Favorite theme?)",
                testTag = "poll_question_input"
            )
            ForgeTextField(
                value = config.extra(ModeExtraKeys.POLL_OPTIONS_CSV),
                onValueChange = { v -> onConfigChange { it.withExtra(ModeExtraKeys.POLL_OPTIONS_CSV, v.take(120)) } },
                placeholder = "Options (e.g. Light, Dark, Glass)",
                testTag = "poll_options_input"
            )

            HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant)
            FieldLabelWithInfo("Welcome Promo Popup")
            ForgeTextField(
                value = config.extra(ModeExtraKeys.WELCOME_POPUP_TITLE),
                onValueChange = { v -> onConfigChange { it.withExtra(ModeExtraKeys.WELCOME_POPUP_TITLE, v.take(48)) } },
                placeholder = "Popup Title",
                testTag = "welcome_popup_title_input"
            )
            ForgeTextField(
                value = config.extra(ModeExtraKeys.WELCOME_POPUP_BODY),
                onValueChange = { v -> onConfigChange { it.withExtra(ModeExtraKeys.WELCOME_POPUP_BODY, v.take(140)) } },
                placeholder = "Popup Message",
                testTag = "welcome_popup_body_input",
                singleLine = false
            )
            ForgeTextField(
                value = config.extra(ModeExtraKeys.WELCOME_POPUP_COUPON),
                onValueChange = { v -> onConfigChange { it.withExtra(ModeExtraKeys.WELCOME_POPUP_COUPON, v.uppercase().take(24)) } },
                placeholder = "Coupon Code (e.g. WELCOME20)",
                testTag = "welcome_popup_coupon_input",
                isMonospace = true
            )

            HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant)
            FieldLabelWithInfo("Action Form Fields")
            ForgeTextField(
                value = config.extra(ModeExtraKeys.CUSTOM_FORM_FIELDS),
                onValueChange = { v -> onConfigChange { it.withExtra(ModeExtraKeys.CUSTOM_FORM_FIELDS, v.take(100)) } },
                placeholder = "Name,Phone,City,Message",
                testTag = "custom_form_fields_input"
            )
        }
    }
}
