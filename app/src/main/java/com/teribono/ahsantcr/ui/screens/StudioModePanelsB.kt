package com.teribono.ahsantcr.ui.screens

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.teribono.ahsantcr.model.*
import com.teribono.ahsantcr.ui.components.FieldLabelWithInfo
import com.teribono.ahsantcr.ui.components.ForgeTextField

@Composable
internal fun SecondaryModeStudioControls(
    mode: AppMode,
    config: AppProjectConfig,
    onConfigChange: ((AppProjectConfig) -> AppProjectConfig) -> Unit,
    onInfoClick: (InfoTopic) -> Unit
) {
    when (mode) {
        AppMode.CATALOG_STORE -> CatalogStoreControls(config, onConfigChange, onInfoClick)
        AppMode.EXPENSE_TRACKER -> ExpenseTrackerControls(config, onConfigChange)
        AppMode.QR_SCANNER -> QrScannerControls(config, onConfigChange)
        AppMode.CALCULATOR_SUITE -> CalculatorSuiteControls(config, onConfigChange)
        AppMode.PASSWORD_VAULT -> PasswordVaultControls(config, onConfigChange)
        AppMode.QUOTES -> QuotesModeControls(config, onConfigChange)
        AppMode.QUIZ, AppMode.FLASHCARDS_STUDY -> QuizFlashcardsControls(mode, config, onConfigChange, onInfoClick)
        AppMode.ISLAMIC_TOOLKIT -> IslamicToolkitControls(config, onConfigChange, onInfoClick)
        AppMode.RECIPE_BOOK -> RecipeBookControls(config, onConfigChange)
        AppMode.HABIT_FITNESS -> HabitFitnessControls(config, onConfigChange, onInfoClick)
        AppMode.EVENT_COUNTDOWN -> EventCountdownControls(config, onConfigChange)
        AppMode.DASHBOARD -> DashboardModeControls(config, onConfigChange)
        else -> Unit
    }
}

@Composable
private fun CurrencySelectorRow(
    config: AppProjectConfig,
    onConfigChange: ((AppProjectConfig) -> AppProjectConfig) -> Unit
) {
    FieldLabelWithInfo("Currency")
    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.spacedBy(6.dp)
    ) {
        CurrencySymbol.entries.forEach { curr ->
            FilterChip(
                selected = config.currencySymbol == curr,
                onClick = { onConfigChange { it.copy(currencySymbol = curr) } },
                label = { Text(curr.symbol, maxLines = 1, overflow = TextOverflow.Ellipsis) },
                shape = RoundedCornerShape(12.dp),
                modifier = Modifier
                    .weight(1f)
                    .heightIn(min = 48.dp)
                    .testTag("currency_chip_${curr.name.lowercase()}")
            )
        }
    }
}

@Composable
private fun CatalogStoreControls(
    config: AppProjectConfig,
    onConfigChange: ((AppProjectConfig) -> AppProjectConfig) -> Unit,
    onInfoClick: (InfoTopic) -> Unit
) {
    FieldLabelWithInfo("Store Layout")
    ModePairOptionRow(
        options = listOf("GRID" to "Modern Grid", "RESTAURANT" to "Menu", "LOOKBOOK" to "Lookbook"),
        selected = config.extra(ModeExtraKeys.STORE_LAYOUT, "GRID"),
        testTagPrefix = "store_layout"
    ) { layout -> onConfigChange { it.withExtra(ModeExtraKeys.STORE_LAYOUT, layout) } }

    CurrencySelectorRow(config, onConfigChange)

    FieldLabelWithInfo("WhatsApp Number", InfoTopic.WHATSAPP_NUMBER, onInfoClick)
    ForgeTextField(
        value = config.whatsappNumber,
        onValueChange = { v ->
            onConfigChange { it.copy(whatsappNumber = v.filter { ch -> ch.isDigit() || ch == '+' }.take(18)) }
        },
        placeholder = "923001234567",
        testTag = "whatsapp_number_input",
        isMonospace = true
    )

    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
        ForgeTextField(
            value = config.extra(ModeExtraKeys.STORE_DELIVERY_FEE, "0"),
            onValueChange = { v ->
                onConfigChange { it.withExtra(ModeExtraKeys.STORE_DELIVERY_FEE, v.filter(Char::isDigit).take(6)) }
            },
            placeholder = "Delivery Fee",
            testTag = "store_delivery_fee_input",
            isMonospace = true,
            modifier = Modifier.weight(1f)
        )
        ForgeTextField(
            value = config.extra(ModeExtraKeys.STORE_MIN_ORDER, "0"),
            onValueChange = { v ->
                onConfigChange { it.withExtra(ModeExtraKeys.STORE_MIN_ORDER, v.filter(Char::isDigit).take(6)) }
            },
            placeholder = "Min Order",
            testTag = "store_min_order_input",
            isMonospace = true,
            modifier = Modifier.weight(1f)
        )
    }

    SwitchRow(
        "Show Discount Badge",
        config.extraBool(ModeExtraKeys.STORE_SHOW_DISCOUNT, true),
        "store_show_discount_switch"
    ) { v -> onConfigChange { it.withExtra(ModeExtraKeys.STORE_SHOW_DISCOUNT, v.toString()) } }

    FieldLabelWithInfo("Checkout Mode")
    ModePairOptionRow(
        options = listOf("WHATSAPP" to "WhatsApp", "CALL" to "Call", "FORM" to "Custom Form"),
        selected = config.extra(ModeExtraKeys.STORE_CHECKOUT_MODE, "WHATSAPP"),
        testTagPrefix = "store_checkout"
    ) { mode -> onConfigChange { it.withExtra(ModeExtraKeys.STORE_CHECKOUT_MODE, mode) } }

    FieldLabelWithInfo("Order Template", InfoTopic.ORDER_TEMPLATE, onInfoClick)
    ForgeTextField(
        value = config.orderMessageTemplate,
        onValueChange = { v -> onConfigChange { it.copy(orderMessageTemplate = v.take(140)) } },
        placeholder = "Hello! I would like to order:",
        testTag = "order_template_input",
        singleLine = false
    )
}

@Composable
private fun ExpenseTrackerControls(
    config: AppProjectConfig,
    onConfigChange: ((AppProjectConfig) -> AppProjectConfig) -> Unit
) {
    CurrencySelectorRow(config, onConfigChange)

    FieldLabelWithInfo("Monthly Budget Limit")
    ForgeTextField(
        value = config.extra(ModeExtraKeys.BUDGET_MONTHLY_LIMIT, "50000"),
        onValueChange = { v ->
            onConfigChange { it.withExtra(ModeExtraKeys.BUDGET_MONTHLY_LIMIT, v.filter(Char::isDigit).take(9)) }
        },
        placeholder = "50000",
        testTag = "budget_monthly_limit_input",
        isMonospace = true
    )

    FieldLabelWithInfo("Chart Style")
    ModePairOptionRow(
        options = listOf("BAR" to "Bar", "DONUT" to "Donut", "SUMMARY" to "Summary"),
        selected = config.extra(ModeExtraKeys.BUDGET_CHART_STYLE, "DONUT"),
        testTagPrefix = "budget_chart"
    ) { style -> onConfigChange { it.withExtra(ModeExtraKeys.BUDGET_CHART_STYLE, style) } }

    SwitchRow(
        "CSV Export",
        config.extraBool(ModeExtraKeys.BUDGET_CSV_EXPORT, true),
        "budget_csv_export_switch"
    ) { v -> onConfigChange { it.withExtra(ModeExtraKeys.BUDGET_CSV_EXPORT, v.toString()) } }
}

@Composable
private fun QrScannerControls(
    config: AppProjectConfig,
    onConfigChange: ((AppProjectConfig) -> AppProjectConfig) -> Unit
) {
    FieldLabelWithInfo("Dot Style")
    ModePairOptionRow(
        options = listOf("SQUARE" to "Square", "ROUNDED" to "Rounded"),
        selected = config.extra(ModeExtraKeys.QR_DOT_STYLE, "ROUNDED"),
        testTagPrefix = "qr_dot_style"
    ) { style -> onConfigChange { it.withExtra(ModeExtraKeys.QR_DOT_STYLE, style) } }

    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
        Column(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(4.dp)) {
            Text("QR Foreground", style = MaterialTheme.typography.labelMedium)
            ForgeTextField(
                value = config.extra(ModeExtraKeys.QR_FG_COLOR, "#1A1C1E"),
                onValueChange = { v -> onConfigChange { it.withExtra(ModeExtraKeys.QR_FG_COLOR, v.uppercase().take(7)) } },
                placeholder = "#1A1C1E",
                testTag = "qr_fg_color_input",
                isMonospace = true
            )
        }
        Column(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(4.dp)) {
            Text("QR Background", style = MaterialTheme.typography.labelMedium)
            ForgeTextField(
                value = config.extra(ModeExtraKeys.QR_BG_COLOR, "#FFFFFF"),
                onValueChange = { v -> onConfigChange { it.withExtra(ModeExtraKeys.QR_BG_COLOR, v.uppercase().take(7)) } },
                placeholder = "#FFFFFF",
                testTag = "qr_bg_color_input",
                isMonospace = true
            )
        }
    }

    SwitchRow(
        "Auto-Copy Scanned Text",
        config.extraBool(ModeExtraKeys.QR_AUTO_COPY, false),
        "qr_auto_copy_switch"
    ) { v -> onConfigChange { it.withExtra(ModeExtraKeys.QR_AUTO_COPY, v.toString()) } }
}

@Composable
private fun CalculatorSuiteControls(
    config: AppProjectConfig,
    onConfigChange: ((AppProjectConfig) -> AppProjectConfig) -> Unit
) {
    val enabledSet = config.extra(ModeExtraKeys.CALC_ENABLED_TABS, "STANDARD,BMI,AGE,LOAN")
        .split(",")
        .map { it.trim().uppercase() }
        .filter { it.isNotBlank() }
        .toSet()

    FieldLabelWithInfo("Enabled Calculators")
    Column(verticalArrangement = Arrangement.spacedBy(2.dp)) {
        listOf("STANDARD" to "Standard", "BMI" to "BMI", "AGE" to "Age", "LOAN" to "Loan EMI").chunked(2).forEach { pair ->
            Row(modifier = Modifier.fillMaxWidth()) {
                pair.forEach { (key, label) ->
                    val checked = key in enabledSet
                    Row(
                        modifier = Modifier
                            .weight(1f)
                            .heightIn(min = 48.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Checkbox(
                            checked = checked,
                            onCheckedChange = { isOn ->
                                val next = if (isOn) enabledSet + key else (enabledSet - key).ifEmpty { setOf("STANDARD") }
                                onConfigChange {
                                    it.withExtra(ModeExtraKeys.CALC_ENABLED_TABS, next.joinToString(","))
                                }
                            },
                            modifier = Modifier.testTag("calc_tab_${key.lowercase()}")
                        )
                        Text(label, style = MaterialTheme.typography.bodyMedium)
                    }
                }
            }
        }
    }

    FieldLabelWithInfo("Decimal Places")
    IntOptionRow(
        options = listOf(2, 4, 6),
        selected = config.extraInt(ModeExtraKeys.CALC_DECIMAL_PLACES, 2),
        labelFor = { "$it" },
        testTagPrefix = "calc_decimals",
        onSelect = { places -> onConfigChange { it.withExtra(ModeExtraKeys.CALC_DECIMAL_PLACES, places.toString()) } }
    )

    CurrencySelectorRow(config, onConfigChange)
}

@Composable
private fun PasswordVaultControls(
    config: AppProjectConfig,
    onConfigChange: ((AppProjectConfig) -> AppProjectConfig) -> Unit
) {
    FieldLabelWithInfo("PIN Length")
    IntOptionRow(
        options = listOf(4, 6),
        selected = config.extraInt(ModeExtraKeys.VAULT_PIN_LENGTH, 4),
        labelFor = { "$it digits" },
        testTagPrefix = "vault_pin_len",
        onSelect = { len -> onConfigChange { it.withExtra(ModeExtraKeys.VAULT_PIN_LENGTH, len.toString()) } }
    )

    FieldLabelWithInfo("Auto-Lock Timeout")
    IntOptionRow(
        options = listOf(0, 60, 300),
        selected = config.extraInt(ModeExtraKeys.VAULT_AUTO_LOCK_SEC, 60),
        labelFor = {
            when (it) {
                0 -> "Immediate"
                60 -> "1m"
                else -> "5m"
            }
        },
        testTagPrefix = "vault_autolock",
        onSelect = { sec -> onConfigChange { it.withExtra(ModeExtraKeys.VAULT_AUTO_LOCK_SEC, sec.toString()) } }
    )

    FieldLabelWithInfo("Generator Length")
    IntOptionRow(
        options = listOf(12, 16, 20),
        selected = config.extraInt(ModeExtraKeys.VAULT_GEN_LENGTH, 16),
        labelFor = { "$it chars" },
        testTagPrefix = "vault_gen_len",
        onSelect = { len -> onConfigChange { it.withExtra(ModeExtraKeys.VAULT_GEN_LENGTH, len.toString()) } }
    )
}

@Composable
private fun QuotesModeControls(
    config: AppProjectConfig,
    onConfigChange: ((AppProjectConfig) -> AppProjectConfig) -> Unit
) {
    FieldLabelWithInfo("Quote Card Style")
    ModePairOptionRow(
        options = listOf("GRADIENT" to "Gradient Poster", "MINIMAL" to "Minimal", "GLASS" to "Glass"),
        selected = config.extra(ModeExtraKeys.QUOTE_CARD_STYLE, "MINIMAL"),
        testTagPrefix = "quote_style"
    ) { style -> onConfigChange { it.withExtra(ModeExtraKeys.QUOTE_CARD_STYLE, style) } }

    SwitchRow(
        "Save Quote as PNG",
        config.extraBool(ModeExtraKeys.QUOTE_SAVE_AS_IMAGE, true),
        "quote_save_png_switch"
    ) { v -> onConfigChange { it.withExtra(ModeExtraKeys.QUOTE_SAVE_AS_IMAGE, v.toString()) } }

    SwitchRow(
        "Text-to-Speech",
        config.extraBool(ModeExtraKeys.QUOTE_TTS_ENABLED, true),
        "mode_tts_switch"
    ) { v -> onConfigChange { it.withExtra(ModeExtraKeys.QUOTE_TTS_ENABLED, v.toString()) } }
}

@Composable
private fun QuizFlashcardsControls(
    mode: AppMode,
    config: AppProjectConfig,
    onConfigChange: ((AppProjectConfig) -> AppProjectConfig) -> Unit,
    onInfoClick: (InfoTopic) -> Unit
) {
    FieldLabelWithInfo("Timer Sec", InfoTopic.QUIZ_CONTROLS, onInfoClick)
    IntOptionRow(
        options = listOf(0, 15, 20, 30),
        selected = config.quizTimerSeconds,
        labelFor = { if (it == 0) "Off" else "${it}s" },
        testTagPrefix = "quiz_timer",
        onSelect = { sec -> onConfigChange { it.copy(quizTimerSeconds = sec) } }
    )

    if (mode == AppMode.QUIZ) {
        FieldLabelWithInfo("Lives / Hearts")
        IntOptionRow(
            options = listOf(0, 3, 5),
            selected = config.extraInt(ModeExtraKeys.QUIZ_LIVES_COUNT, 3),
            labelFor = { if (it == 0) "Unlimited" else "$it" },
            testTagPrefix = "quiz_lives",
            onSelect = { lives -> onConfigChange { it.withExtra(ModeExtraKeys.QUIZ_LIVES_COUNT, lives.toString()) } }
        )

        FieldLabelWithInfo("Passing %")
        IntOptionRow(
            options = listOf(50, 70, 80),
            selected = config.extraInt(ModeExtraKeys.QUIZ_PASSING_PERCENT, 70),
            labelFor = { "$it%" },
            testTagPrefix = "quiz_passing",
            onSelect = { pct -> onConfigChange { it.withExtra(ModeExtraKeys.QUIZ_PASSING_PERCENT, pct.toString()) } }
        )

        SwitchRow("Shuffle Questions", config.shuffleQuestions, "shuffle_questions_switch") { v ->
            onConfigChange { it.copy(shuffleQuestions = v) }
        }
        SwitchRow("Shuffle Options", config.extraBool(ModeExtraKeys.QUIZ_SHUFFLE_OPTIONS, true), "shuffle_options_switch") { v ->
            onConfigChange { it.withExtra(ModeExtraKeys.QUIZ_SHUFFLE_OPTIONS, v.toString()) }
        }
        SwitchRow("Show Explanation", config.showExplanationAfterAnswer, "show_explanation_switch") { v ->
            onConfigChange { it.copy(showExplanationAfterAnswer = v) }
        }
    } else {
        FieldLabelWithInfo("Auto-Flip Sec")
        IntOptionRow(
            options = listOf(0, 3, 5, 8),
            selected = config.extraInt(ModeExtraKeys.FLASHCARD_AUTO_FLIP_SEC, 0),
            labelFor = { if (it == 0) "Off" else "${it}s" },
            testTagPrefix = "flashcard_autoflip",
            onSelect = { sec -> onConfigChange { it.withExtra(ModeExtraKeys.FLASHCARD_AUTO_FLIP_SEC, sec.toString()) } }
        )
        SwitchRow("TTS Pronunciation", config.extraBool(ModeExtraKeys.FLASHCARD_TTS_PRONOUNCE, true), "flashcard_tts_switch") { v ->
            onConfigChange { it.withExtra(ModeExtraKeys.FLASHCARD_TTS_PRONOUNCE, v.toString()) }
        }
    }

    SwitchRow("Haptics & Sound", config.enableHapticsSound, "haptics_sound_switch") { v ->
        onConfigChange { it.copy(enableHapticsSound = v) }
    }
}

@Composable
private fun IslamicToolkitControls(
    config: AppProjectConfig,
    onConfigChange: ((AppProjectConfig) -> AppProjectConfig) -> Unit,
    onInfoClick: (InfoTopic) -> Unit
) {
    FieldLabelWithInfo("Tasbeeh Target", InfoTopic.TASBEEH_TARGET, onInfoClick)
    IntOptionRow(
        options = listOf(33, 99, 100, 1000),
        selected = config.defaultTasbeehTarget,
        labelFor = { "$it" },
        testTagPrefix = "tasbeeh_target",
        onSelect = { target -> onConfigChange { it.copy(defaultTasbeehTarget = target) } }
    )
    SwitchRow("Tap Click Sound", config.extraBool(ModeExtraKeys.ISLAMIC_TASBEEH_SOUND, true), "islamic_sound_switch") { v ->
        onConfigChange { it.withExtra(ModeExtraKeys.ISLAMIC_TASBEEH_SOUND, v.toString()) }
    }
    SwitchRow("Haptics", config.enableHapticsSound, "haptics_sound_switch") { v ->
        onConfigChange { it.copy(enableHapticsSound = v) }
    }
    SwitchRow("Show Qibla Compass", config.extraBool(ModeExtraKeys.ISLAMIC_SHOW_QIBLA, true), "islamic_qibla_switch") { v ->
        onConfigChange { it.withExtra(ModeExtraKeys.ISLAMIC_SHOW_QIBLA, v.toString()) }
    }
    SwitchRow("Show Azkar", config.extraBool(ModeExtraKeys.ISLAMIC_SHOW_AZKAR, true), "islamic_azkar_switch") { v ->
        onConfigChange { it.withExtra(ModeExtraKeys.ISLAMIC_SHOW_AZKAR, v.toString()) }
    }
    SwitchRow("Show Hijri Date", config.extraBool(ModeExtraKeys.ISLAMIC_HIJRI_BANNER, true), "islamic_hijri_switch") { v ->
        onConfigChange { it.withExtra(ModeExtraKeys.ISLAMIC_HIJRI_BANNER, v.toString()) }
    }
}

@Composable
private fun RecipeBookControls(
    config: AppProjectConfig,
    onConfigChange: ((AppProjectConfig) -> AppProjectConfig) -> Unit
) {
    FieldLabelWithInfo("Servings Multiplier")
    IntOptionRow(
        options = listOf(1, 2, 4),
        selected = config.extraInt(ModeExtraKeys.RECIPE_DEFAULT_SERVINGS, 2),
        labelFor = { "${it}x" },
        testTagPrefix = "recipe_servings",
        onSelect = { mult ->
            onConfigChange {
                it.withExtra(ModeExtraKeys.RECIPE_DEFAULT_SERVINGS, mult.toString())
                    .withExtra(ModeExtraKeys.RECIPE_SERVINGS_SCALER, "true")
            }
        }
    )
    SwitchRow(
        "Voice Step Reader (TTS)",
        config.extraBool(ModeExtraKeys.RECIPE_VOICE_STEPS, true),
        "recipe_voice_steps_switch"
    ) { v -> onConfigChange { it.withExtra(ModeExtraKeys.RECIPE_VOICE_STEPS, v.toString()) } }
}

@Composable
private fun HabitFitnessControls(
    config: AppProjectConfig,
    onConfigChange: ((AppProjectConfig) -> AppProjectConfig) -> Unit,
    onInfoClick: (InfoTopic) -> Unit
) {
    FieldLabelWithInfo("Daily Water Goal", InfoTopic.WATER_GOAL, onInfoClick)
    IntOptionRow(
        options = listOf(2000, 2500, 3000),
        selected = config.dailyWaterGoalMl,
        labelFor = { "${it}ml" },
        testTagPrefix = "water_goal",
        onSelect = { ml -> onConfigChange { it.copy(dailyWaterGoalMl = ml) } }
    )

    FieldLabelWithInfo("Glass Size")
    IntOptionRow(
        options = listOf(200, 250, 350),
        selected = config.extraInt(ModeExtraKeys.HABIT_GLASS_SIZE_ML, 250),
        labelFor = { "${it}ml" },
        testTagPrefix = "habit_glass_size",
        onSelect = { ml -> onConfigChange { it.withExtra(ModeExtraKeys.HABIT_GLASS_SIZE_ML, ml.toString()) } }
    )

    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
        Column(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(4.dp)) {
            Text("Workout (sec)", style = MaterialTheme.typography.labelMedium)
            ForgeTextField(
                value = config.extra(ModeExtraKeys.WORKOUT_EXERCISE_SEC, "45"),
                onValueChange = { v -> onConfigChange { it.withExtra(ModeExtraKeys.WORKOUT_EXERCISE_SEC, v.filter(Char::isDigit).take(3)) } },
                placeholder = "45",
                testTag = "workout_sec_input",
                isMonospace = true
            )
        }
        Column(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(4.dp)) {
            Text("Rest (sec)", style = MaterialTheme.typography.labelMedium)
            ForgeTextField(
                value = config.extra(ModeExtraKeys.WORKOUT_REST_SEC, "15"),
                onValueChange = { v -> onConfigChange { it.withExtra(ModeExtraKeys.WORKOUT_REST_SEC, v.filter(Char::isDigit).take(3)) } },
                placeholder = "15",
                testTag = "rest_sec_input",
                isMonospace = true
            )
        }
    }

    SwitchRow(
        "7-Day Chart",
        config.extraBool(ModeExtraKeys.HABIT_SHOW_CHART, true),
        "habit_chart_switch"
    ) { v -> onConfigChange { it.withExtra(ModeExtraKeys.HABIT_SHOW_CHART, v.toString()) } }
}

@Composable
private fun EventCountdownControls(
    config: AppProjectConfig,
    onConfigChange: ((AppProjectConfig) -> AppProjectConfig) -> Unit
) {
    FieldLabelWithInfo("Countdown Style")
    ModePairOptionRow(
        options = listOf("FLIP" to "Flip Blocks", "RINGS" to "Circular Rings", "MINIMAL" to "Minimal"),
        selected = config.extra(ModeExtraKeys.COUNTDOWN_STYLE, "FLIP"),
        testTagPrefix = "countdown_style"
    ) { style -> onConfigChange { it.withExtra(ModeExtraKeys.COUNTDOWN_STYLE, style) } }

    SwitchRow(
        "Show Seconds",
        config.extraBool(ModeExtraKeys.COUNTDOWN_SHOW_SECONDS, true),
        "countdown_seconds_switch"
    ) { v -> onConfigChange { it.withExtra(ModeExtraKeys.COUNTDOWN_SHOW_SECONDS, v.toString()) } }
}

@Composable
private fun DashboardModeControls(
    config: AppProjectConfig,
    onConfigChange: ((AppProjectConfig) -> AppProjectConfig) -> Unit
) {
    SwitchRow(
        "Show Stats",
        config.extraBool(ModeExtraKeys.DASHBOARD_SHOW_STATS, true),
        "dashboard_stats_switch"
    ) { v -> onConfigChange { it.withExtra(ModeExtraKeys.DASHBOARD_SHOW_STATS, v.toString()) } }

    SwitchRow(
        "Show Notes",
        config.extraBool(ModeExtraKeys.DASHBOARD_SHOW_NOTES, true),
        "dashboard_notes_switch"
    ) { v -> onConfigChange { it.withExtra(ModeExtraKeys.DASHBOARD_SHOW_NOTES, v.toString()) } }

    SwitchRow(
        "Floating Contact FAB",
        config.extraBool(ModeExtraKeys.DASHBOARD_CONTACT_FAB, false),
        "dashboard_contact_fab_switch"
    ) { v -> onConfigChange { it.withExtra(ModeExtraKeys.DASHBOARD_CONTACT_FAB, v.toString()) } }

    if (config.extraBool(ModeExtraKeys.DASHBOARD_CONTACT_FAB, false)) {
        ForgeTextField(
            value = config.whatsappNumber,
            onValueChange = { v ->
                onConfigChange { it.copy(whatsappNumber = v.filter { ch -> ch.isDigit() || ch == '+' }.take(18)) }
            },
            placeholder = "WhatsApp / Contact Number",
            testTag = "dashboard_contact_number_input",
            isMonospace = true
        )
    }
}
