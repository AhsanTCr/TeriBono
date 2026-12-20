package com.teribono.ahsantcr.ui.screens

import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.Info
import androidx.compose.material.icons.rounded.AutoAwesome
import androidx.compose.material.icons.rounded.GridView
import androidx.compose.material.icons.rounded.Send
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.teribono.ahsantcr.data.ReadyToLaunchPresets
import com.teribono.ahsantcr.data.StarterPreset
import com.teribono.ahsantcr.engine.SmartCommandParser
import com.teribono.ahsantcr.model.*
import com.teribono.ahsantcr.ui.components.FieldLabelWithInfo
import com.teribono.ahsantcr.ui.preview.LiveMiniPhoneSimulator
import com.teribono.ahsantcr.ui.theme.ForgeEmerald
import com.teribono.ahsantcr.ui.theme.SurfaceIndigoTint
import com.teribono.ahsantcr.ui.theme.SurfaceMintTint
import com.teribono.ahsantcr.ui.theme.SurfaceSoftTint
import kotlinx.coroutines.delay

private val QuickCommandSuggestions = listOf(
    "Glass + 2-Col Grid" to "glass skin, 2 col grid",
    "Floating Pill + Emerald" to "floating pill, emerald noor",
    "Urdu RTL" to "urdu",
    "Left Brightness" to "left brightness"
)

@Composable
fun Step3StudioScreen(
    config: AppProjectConfig,
    onConfigChange: ((AppProjectConfig) -> AppProjectConfig) -> Unit,
    onAppNameChange: (String) -> Unit,
    onIconMonogramChange: (String) -> Unit,
    onApplyStarterPreset: (StarterPreset) -> Unit,
    onInfoClick: (InfoTopic) -> Unit,
    onCustomInfoClick: (InfoDialogContent) -> Unit,
    modifier: Modifier = Modifier
) {
    var isProStudio by remember { mutableStateOf(false) }
    var activeTab by remember { mutableStateOf(StudioEditorTab.DESIGN) }
    var showModePickerSheet by remember { mutableStateOf(false) }
    var appliedPresetBanner by remember { mutableStateOf<String?>(null) }

    LaunchedEffect(appliedPresetBanner) {
        if (appliedPresetBanner != null) {
            delay(2400)
            appliedPresetBanner = null
        }
    }

    if (showModePickerSheet) {
        AllModesPickerSheet(
            selectedMode = config.appMode,
            onSelectMode = { mode -> onConfigChange { it.copy(appMode = mode) } },
            onCustomInfoClick = onCustomInfoClick,
            onDismiss = { showModePickerSheet = false }
        )
    }

    Column(
        modifier = modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState()),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        // Quick Build vs Pro Studio Segmented Toggle
        Surface(
            shape = RoundedCornerShape(14.dp),
            color = SurfaceSoftTint,
            border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
            modifier = Modifier.fillMaxWidth()
        ) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(4.dp),
                horizontalArrangement = Arrangement.spacedBy(4.dp)
            ) {
                StudioSwitchPill(
                    label = "Quick Build",
                    selected = !isProStudio,
                    testTag = "studio_mode_quick",
                    onClick = { isProStudio = false },
                    modifier = Modifier.weight(1f)
                )
                StudioSwitchPill(
                    label = "Pro Studio",
                    selected = isProStudio,
                    testTag = "studio_mode_pro",
                    onClick = { isProStudio = true },
                    modifier = Modifier.weight(1f)
                )
            }
        }

        // 6 One-Tap Ready-to-Launch Starter Presets
        Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
            FieldLabelWithInfo(
                label = "Starter Presets",
                infoTopic = InfoTopic.STARTER_PRESETS,
                onInfoClick = onInfoClick
            )
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .horizontalScroll(rememberScrollState()),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                ReadyToLaunchPresets.all.forEach { preset ->
                    val isMatching = config.appMode == preset.appMode &&
                        config.themePreset == preset.themePreset
                    val dotColor = parseHexColor(preset.themePreset.primaryHex, MaterialTheme.colorScheme.primary)
                    Surface(
                        shape = RoundedCornerShape(14.dp),
                        color = if (isMatching) SurfaceIndigoTint else MaterialTheme.colorScheme.surface,
                        border = BorderStroke(
                            if (isMatching) 1.5.dp else 1.dp,
                            if (isMatching) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.outlineVariant
                        ),
                        modifier = Modifier
                            .widthIn(min = 136.dp)
                            .heightIn(min = 56.dp)
                            .clip(RoundedCornerShape(14.dp))
                            .clickable {
                                onApplyStarterPreset(preset)
                                appliedPresetBanner = "Loaded ${preset.title} starter"
                            }
                            .testTag("starter_preset_${preset.id}")
                    ) {
                        Row(
                            modifier = Modifier.padding(horizontal = 12.dp, vertical = 10.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            Box(
                                modifier = Modifier
                                    .size(28.dp)
                                    .clip(CircleShape)
                                    .background(dotColor.copy(alpha = 0.14f)),
                                contentAlignment = Alignment.Center
                            ) {
                                Icon(
                                    imageVector = preset.iconSymbol.toImageVector(),
                                    contentDescription = preset.title,
                                    tint = dotColor,
                                    modifier = Modifier.size(15.dp)
                                )
                            }
                            Column {
                                Text(
                                    text = preset.title,
                                    style = MaterialTheme.typography.labelLarge.copy(fontWeight = FontWeight.SemiBold),
                                    color = MaterialTheme.colorScheme.onSurface,
                                    maxLines = 1
                                )
                                Text(
                                    text = preset.subtitle,
                                    style = MaterialTheme.typography.labelSmall,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                                    maxLines = 1
                                )
                            }
                        }
                    }
                }
            }

            AnimatedVisibility(visible = appliedPresetBanner != null) {
                Surface(
                    shape = RoundedCornerShape(12.dp),
                    color = SurfaceMintTint,
                    border = BorderStroke(1.dp, ForgeEmerald.copy(alpha = 0.35f)),
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("starter_preset_feedback")
                ) {
                    Text(
                        text = appliedPresetBanner.orEmpty(),
                        style = MaterialTheme.typography.labelMedium,
                        color = ForgeEmerald,
                        modifier = Modifier.padding(horizontal = 12.dp, vertical = 8.dp)
                    )
                }
            }
        }

        // Live Mini Phone Simulator
        LiveMiniPhoneSimulator(config = config)

        AnimatedContent(
            targetState = isProStudio,
            transitionSpec = { fadeIn() togetherWith fadeOut() },
            label = "quick_vs_pro_studio"
        ) { proMode ->
            if (!proMode) {
                StudioQuickBuildSection(
                    config = config,
                    onConfigChange = onConfigChange,
                    onAppNameChange = onAppNameChange,
                    onIconMonogramChange = onIconMonogramChange,
                    onOpenModePicker = { showModePickerSheet = true },
                    onInfoClick = onInfoClick
                )
            } else {
                ProStudioSection(
                    config = config,
                    activeTab = activeTab,
                    onTabSelected = { activeTab = it },
                    onOpenModePicker = { showModePickerSheet = true },
                    onConfigChange = onConfigChange,
                    onIconMonogramChange = onIconMonogramChange,
                    onInfoClick = onInfoClick
                )
            }
        }

        Spacer(modifier = Modifier.height(8.dp))
    }
}

@Composable
private fun StudioSwitchPill(
    label: String,
    selected: Boolean,
    testTag: String,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    Surface(
        shape = RoundedCornerShape(10.dp),
        color = if (selected) MaterialTheme.colorScheme.surface else Color.Transparent,
        shadowElevation = if (selected) 1.dp else 0.dp,
        modifier = modifier
            .heightIn(min = 48.dp)
            .clip(RoundedCornerShape(10.dp))
            .clickable(onClick = onClick)
            .testTag(testTag)
    ) {
        Box(contentAlignment = Alignment.Center) {
            Text(
                text = label,
                style = MaterialTheme.typography.labelLarge.copy(
                    fontWeight = if (selected) FontWeight.SemiBold else FontWeight.Medium
                ),
                color = if (selected) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.onSurfaceVariant,
                maxLines = 1
            )
        }
    }
}

@Composable
private fun ProStudioSection(
    config: AppProjectConfig,
    activeTab: StudioEditorTab,
    onTabSelected: (StudioEditorTab) -> Unit,
    onOpenModePicker: () -> Unit,
    onConfigChange: ((AppProjectConfig) -> AppProjectConfig) -> Unit,
    onIconMonogramChange: (String) -> Unit,
    onInfoClick: (InfoTopic) -> Unit
) {
    var commandText by remember { mutableStateOf("") }
    var feedbackMessage by remember { mutableStateOf<String?>(null) }

    LaunchedEffect(feedbackMessage) {
        if (feedbackMessage != null) {
            delay(2600)
            feedbackMessage = null
        }
    }

    fun executeCommand(rawInput: String, clearField: Boolean) {
        val raw = rawInput.trim()
        if (raw.isEmpty()) return
        val result = SmartCommandParser.apply(raw, config)
        if (result.changes.isNotEmpty()) {
            onConfigChange { SmartCommandParser.apply(raw, it).config }
            if (clearField) commandText = ""
        }
        feedbackMessage = result.summary
    }

    Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
        // Active Mode Pill + Switch Mode
        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Surface(
                shape = RoundedCornerShape(12.dp),
                color = SurfaceIndigoTint,
                border = BorderStroke(1.dp, MaterialTheme.colorScheme.primary.copy(alpha = 0.25f))
            ) {
                Row(
                    modifier = Modifier.padding(horizontal = 12.dp, vertical = 6.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    Icon(config.appMode.toRoundedIcon(), null, tint = MaterialTheme.colorScheme.primary, modifier = Modifier.size(16.dp))
                    Text(
                        text = config.appMode.label,
                        style = MaterialTheme.typography.labelLarge.copy(fontWeight = FontWeight.SemiBold),
                        color = MaterialTheme.colorScheme.primary
                    )
                }
            }
            TextButton(
                onClick = onOpenModePicker,
                modifier = Modifier
                    .heightIn(min = 48.dp)
                    .testTag("switch_mode_button")
            ) {
                Icon(Icons.Rounded.GridView, null, modifier = Modifier.size(16.dp))
                Spacer(modifier = Modifier.width(6.dp))
                Text("All 20 Modes")
            }
        }

        // Smart Command Bar + Suggestion Chips
        Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
            OutlinedTextField(
                value = commandText,
                onValueChange = { commandText = it },
                placeholder = {
                    Text(
                        text = "Quick edit: glass skin, 2 col grid, emerald",
                        style = MaterialTheme.typography.bodySmall,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                },
                leadingIcon = {
                    Icon(
                        imageVector = Icons.Rounded.AutoAwesome,
                        contentDescription = "Quick Edit",
                        tint = MaterialTheme.colorScheme.primary,
                        modifier = Modifier.size(18.dp)
                    )
                },
                trailingIcon = {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        IconButton(
                            onClick = { onInfoClick(InfoTopic.SMART_COMMAND) },
                            modifier = Modifier.testTag("info_smart_command")
                        ) {
                            Icon(Icons.Outlined.Info, "Quick Edit info", modifier = Modifier.size(18.dp))
                        }
                        IconButton(
                            onClick = { executeCommand(commandText, clearField = true) },
                            enabled = commandText.isNotBlank(),
                            modifier = Modifier.testTag("smart_command_apply_button")
                        ) {
                            Icon(Icons.Rounded.Send, "Apply command", modifier = Modifier.size(18.dp))
                        }
                    }
                },
                singleLine = true,
                shape = RoundedCornerShape(16.dp),
                keyboardOptions = KeyboardOptions(imeAction = ImeAction.Done),
                keyboardActions = KeyboardActions(onDone = { executeCommand(commandText, clearField = true) }),
                colors = OutlinedTextFieldDefaults.colors(
                    focusedBorderColor = MaterialTheme.colorScheme.primary,
                    unfocusedBorderColor = MaterialTheme.colorScheme.outlineVariant,
                    focusedContainerColor = MaterialTheme.colorScheme.surface,
                    unfocusedContainerColor = MaterialTheme.colorScheme.surface
                ),
                modifier = Modifier
                    .fillMaxWidth()
                    .testTag("smart_command_input")
            )

            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .horizontalScroll(rememberScrollState()),
                horizontalArrangement = Arrangement.spacedBy(6.dp)
            ) {
                QuickCommandSuggestions.forEach { (label, cmd) ->
                    SuggestionChip(
                        onClick = { executeCommand(cmd, clearField = false) },
                        label = { Text(label, style = MaterialTheme.typography.labelSmall, maxLines = 1) },
                        shape = RoundedCornerShape(10.dp),
                        modifier = Modifier
                            .heightIn(min = 48.dp)
                            .testTag("quick_cmd_${cmd.replace(' ', '_')}")
                    )
                }
            }

            AnimatedVisibility(visible = feedbackMessage != null) {
                Surface(
                    shape = RoundedCornerShape(12.dp),
                    color = SurfaceMintTint,
                    border = BorderStroke(1.dp, ForgeEmerald.copy(alpha = 0.35f)),
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("smart_command_feedback")
                ) {
                    Text(
                        text = feedbackMessage.orEmpty(),
                        style = MaterialTheme.typography.labelMedium,
                        color = ForgeEmerald,
                        modifier = Modifier.padding(horizontal = 12.dp, vertical = 8.dp)
                    )
                }
            }
        }

        // Scrollable 6 Visual Studio Editor Tabs
        ScrollableTabRow(
            selectedTabIndex = activeTab.ordinal,
            edgePadding = 0.dp,
            containerColor = MaterialTheme.colorScheme.surface,
            contentColor = MaterialTheme.colorScheme.primary,
            divider = { HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant) },
            modifier = Modifier
                .fillMaxWidth()
                .clip(RoundedCornerShape(14.dp))
        ) {
            StudioEditorTab.entries.forEach { tab ->
                Tab(
                    selected = activeTab == tab,
                    onClick = { onTabSelected(tab) },
                    text = {
                        Text(
                            text = tab.label,
                            style = MaterialTheme.typography.labelMedium.copy(
                                fontWeight = if (activeTab == tab) FontWeight.SemiBold else FontWeight.Medium
                            ),
                            maxLines = 1
                        )
                    },
                    modifier = Modifier
                        .heightIn(min = 48.dp)
                        .testTag("studio_tab_${tab.name.lowercase()}")
                )
            }
        }

        AnimatedContent(
            targetState = activeTab,
            transitionSpec = { fadeIn() togetherWith fadeOut() },
            label = "studio_editor_tab_content"
        ) { tab ->
            when (tab) {
                StudioEditorTab.DESIGN -> StudioDesignTab(config, onConfigChange, onIconMonogramChange, onInfoClick)
                StudioEditorTab.LAYOUT -> StudioLayoutTabsTab(config, onConfigChange, onInfoClick)
                StudioEditorTab.CONTENT -> StudioContentTab(config, onConfigChange)
                StudioEditorTab.MODE_STUDIO -> StudioModeStudioTab(config, onConfigChange, onInfoClick)
                StudioEditorTab.WIDGETS_RULES -> StudioWidgetsRulesTab(config, onConfigChange, onInfoClick)
                StudioEditorTab.SECURITY -> StudioSystemSecurityTab(config, onConfigChange, onInfoClick)
            }
        }
    }
}
