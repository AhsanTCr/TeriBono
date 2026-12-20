package com.teribono.ahsantcr.ui.screens

import androidx.activity.compose.BackHandler
import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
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
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.teribono.ahsantcr.engine.SmartCommandParser
import com.teribono.ahsantcr.model.*
import com.teribono.ahsantcr.ui.components.ForgeCard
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
    onIconMonogramChange: (String) -> Unit,
    onInfoClick: (InfoTopic) -> Unit,
    onCustomInfoClick: (InfoDialogContent) -> Unit,
    modifier: Modifier = Modifier
) {
    var inWorkspace by remember { mutableStateOf(false) }
    var activeTab by remember { mutableStateOf(StudioEditorTab.DESIGN) }

    if (inWorkspace) {
        BackHandler { inWorkspace = false }
    }

    AnimatedContent(
        targetState = inWorkspace,
        transitionSpec = { fadeIn() togetherWith fadeOut() },
        modifier = modifier.fillMaxSize(),
        label = "studio_mode_switch"
    ) { showWorkspace ->
        if (!showWorkspace) {
            AppModeGalleryView(
                selectedMode = config.appMode,
                onModeSelected = { mode ->
                    onConfigChange { it.copy(appMode = mode) }
                    inWorkspace = true
                },
                onOpenCurrentWorkspace = { inWorkspace = true },
                onCustomInfoClick = onCustomInfoClick
            )
        } else {
            VisualStudioWorkspace(
                config = config,
                activeTab = activeTab,
                onTabSelected = { activeTab = it },
                onSwitchMode = { inWorkspace = false },
                onConfigChange = onConfigChange,
                onIconMonogramChange = onIconMonogramChange,
                onInfoClick = onInfoClick
            )
        }
    }
}

@Composable
private fun AppModeGalleryView(
    selectedMode: AppMode,
    onModeSelected: (AppMode) -> Unit,
    onOpenCurrentWorkspace: () -> Unit,
    onCustomInfoClick: (InfoDialogContent) -> Unit
) {
    Column(
        modifier = Modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState()),
        verticalArrangement = Arrangement.spacedBy(14.dp)
    ) {
        Surface(
            shape = RoundedCornerShape(18.dp),
            color = SurfaceIndigoTint,
            border = BorderStroke(1.dp, MaterialTheme.colorScheme.primary.copy(alpha = 0.25f)),
            modifier = Modifier
                .fillMaxWidth()
                .clip(RoundedCornerShape(18.dp))
                .clickable(onClick = onOpenCurrentWorkspace)
                .testTag("open_studio_workspace_banner")
        ) {
            Row(
                modifier = Modifier.padding(horizontal = 16.dp, vertical = 12.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = "Pick a Mode to Customize",
                        style = MaterialTheme.typography.titleSmall,
                        color = MaterialTheme.colorScheme.onSurface
                    )
                    Text(
                        text = "Active: ${selectedMode.label}",
                        style = MaterialTheme.typography.labelSmall,
                        color = MaterialTheme.colorScheme.primary
                    )
                }
                FilledTonalButton(
                    onClick = onOpenCurrentWorkspace,
                    shape = RoundedCornerShape(12.dp),
                    modifier = Modifier
                        .heightIn(min = 48.dp)
                        .testTag("open_workspace_button")
                ) {
                    Text("Edit Studio")
                }
            }
        }

        ForgeCard {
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
                                ModeGalleryCard(
                                    mode = mode,
                                    selected = selectedMode == mode,
                                    onSelect = { onModeSelected(mode) },
                                    onInfoClick = {
                                        onCustomInfoClick(InfoDialogContent(mode.label, mode.description))
                                    },
                                    modifier = Modifier.weight(1f)
                                )
                            }
                            if (pair.size == 1) Spacer(modifier = Modifier.weight(1f))
                        }
                    }
                }
            }
        }
        Spacer(modifier = Modifier.height(8.dp))
    }
}

@Composable
private fun ModeGalleryCard(
    mode: AppMode,
    selected: Boolean,
    onSelect: () -> Unit,
    onInfoClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    Surface(
        shape = RoundedCornerShape(16.dp),
        color = if (selected) SurfaceIndigoTint else SurfaceSoftTint,
        border = BorderStroke(
            width = if (selected) 1.5.dp else 1.dp,
            color = if (selected) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.outlineVariant
        ),
        modifier = modifier
            .heightIn(min = 54.dp)
            .clip(RoundedCornerShape(16.dp))
            .clickable(onClick = onSelect)
            .testTag("mode_card_${mode.name.lowercase()}")
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(start = 12.dp, end = 2.dp, top = 4.dp, bottom = 4.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Icon(
                imageVector = mode.toRoundedIcon(),
                contentDescription = mode.label,
                tint = if (selected) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.onSurfaceVariant,
                modifier = Modifier.size(18.dp)
            )
            Spacer(modifier = Modifier.width(8.dp))
            Text(
                text = mode.label,
                style = MaterialTheme.typography.labelLarge.copy(
                    fontWeight = if (selected) FontWeight.SemiBold else FontWeight.Medium
                ),
                color = if (selected) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.onSurface,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
                modifier = Modifier.weight(1f)
            )
            IconButton(
                onClick = onInfoClick,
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

@Composable
private fun VisualStudioWorkspace(
    config: AppProjectConfig,
    activeTab: StudioEditorTab,
    onTabSelected: (StudioEditorTab) -> Unit,
    onSwitchMode: () -> Unit,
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

    Column(
        modifier = Modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState()),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        // Mode Header Pill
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
                onClick = onSwitchMode,
                modifier = Modifier
                    .heightIn(min = 48.dp)
                    .testTag("switch_mode_button")
            ) {
                Icon(Icons.Rounded.GridView, null, modifier = Modifier.size(16.dp))
                Spacer(modifier = Modifier.width(6.dp))
                Text("Switch Mode")
            }
        }

        // Pinned Top Live Mini Phone Simulator
        LiveMiniPhoneSimulator(config = config)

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

        Spacer(modifier = Modifier.height(8.dp))
    }
}
