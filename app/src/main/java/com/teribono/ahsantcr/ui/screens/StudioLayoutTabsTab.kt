package com.teribono.ahsantcr.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.teribono.ahsantcr.model.*
import com.teribono.ahsantcr.ui.components.FieldLabelWithInfo
import com.teribono.ahsantcr.ui.components.ForgeCard
import com.teribono.ahsantcr.ui.components.ForgeTextField
import com.teribono.ahsantcr.ui.theme.SurfaceSoftTint

@Composable
internal fun StudioLayoutTabsTab(
    config: AppProjectConfig,
    onConfigChange: ((AppProjectConfig) -> AppProjectConfig) -> Unit,
    onInfoClick: (InfoTopic) -> Unit
) {
    var editingScreenIndex by remember { mutableStateOf<Int?>(null) }
    var showAddScreenDialog by remember { mutableStateOf(false) }

    if (showAddScreenDialog || editingScreenIndex != null) {
        val existing = editingScreenIndex?.let { config.customScreens.getOrNull(it) }
        ScreenTabEditorDialog(
            initial = existing,
            onSave = { updated ->
                onConfigChange { cfg ->
                    val list = cfg.customScreens.toMutableList()
                    val idx = editingScreenIndex
                    if (idx != null && idx in list.indices) {
                        list[idx] = updated
                    } else if (list.size < 5) {
                        list.add(updated)
                    }
                    cfg.copy(customScreens = list)
                }
                showAddScreenDialog = false
                editingScreenIndex = null
            },
            onDismiss = {
                showAddScreenDialog = false
                editingScreenIndex = null
            }
        )
    }

    Column(verticalArrangement = Arrangement.spacedBy(14.dp)) {
        // Navigation, List Layout, Page Transition, Language / RTL, Tap Animation & Keep Awake
        ForgeCard {
            FieldLabelWithInfo("Nav Style")
            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                NavigationStyle.entries.chunked(2).forEach { pair ->
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        pair.forEach { style ->
                            FilterChip(
                                selected = config.navigationStyle == style,
                                onClick = { onConfigChange { it.copy(navigationStyle = style) } },
                                label = { Text(style.label, maxLines = 1, overflow = TextOverflow.Ellipsis) },
                                shape = RoundedCornerShape(12.dp),
                                modifier = Modifier
                                    .weight(1f)
                                    .heightIn(min = 48.dp)
                                    .testTag("nav_chip_${style.name.lowercase()}")
                            )
                        }
                    }
                }
            }

            HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant)
            FieldLabelWithInfo("List Layout")
            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                ListLayoutMode.entries.chunked(2).forEach { pair ->
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        pair.forEach { mode ->
                            FilterChip(
                                selected = config.listLayoutMode == mode,
                                onClick = { onConfigChange { it.copy(listLayoutMode = mode) } },
                                label = { Text(mode.label, maxLines = 1, overflow = TextOverflow.Ellipsis) },
                                shape = RoundedCornerShape(12.dp),
                                modifier = Modifier
                                    .weight(1f)
                                    .heightIn(min = 48.dp)
                                    .testTag("list_layout_${mode.name.lowercase()}")
                            )
                        }
                    }
                }
            }

            HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant)
            FieldLabelWithInfo("Page Transition", InfoTopic.PAGE_TRANSITION, onInfoClick)
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                PageTransition.entries.forEach { transition ->
                    FilterChip(
                        selected = config.pageTransition == transition,
                        onClick = { onConfigChange { it.copy(pageTransition = transition) } },
                        label = { Text(transition.label, maxLines = 1, overflow = TextOverflow.Ellipsis) },
                        shape = RoundedCornerShape(12.dp),
                        modifier = Modifier
                            .weight(1f)
                            .heightIn(min = 48.dp)
                            .testTag("transition_${transition.name.lowercase()}")
                    )
                }
            }

            HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant)
            FieldLabelWithInfo("Language / RTL", InfoTopic.APP_LANGUAGE, onInfoClick)
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                AppLanguage.entries.forEach { lang ->
                    FilterChip(
                        selected = config.appLanguage == lang,
                        onClick = { onConfigChange { it.withExtra(ModeExtraKeys.APP_LANGUAGE, lang.code) } },
                        label = { Text(lang.code, maxLines = 1) },
                        shape = RoundedCornerShape(12.dp),
                        modifier = Modifier
                            .weight(1f)
                            .heightIn(min = 48.dp)
                            .testTag("app_lang_${lang.code.lowercase()}")
                    )
                }
            }

            HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant)
            FieldLabelWithInfo("Tap Animation")
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                listOf("SPRING" to "Bounce", "RIPPLE" to "Ripple", "NONE" to "None").forEach { (key, label) ->
                    val current = config.extra(ModeExtraKeys.TAP_ANIMATION, "SPRING")
                    FilterChip(
                        selected = current.equals(key, ignoreCase = true),
                        onClick = { onConfigChange { it.withExtra(ModeExtraKeys.TAP_ANIMATION, key) } },
                        label = { Text(label, maxLines = 1, overflow = TextOverflow.Ellipsis) },
                        shape = RoundedCornerShape(12.dp),
                        modifier = Modifier
                            .weight(1f)
                            .heightIn(min = 48.dp)
                            .testTag("tap_animation_${key.lowercase()}")
                    )
                }
            }

            SwitchRow(
                label = "Keep Screen Awake",
                checked = config.extraBool(ModeExtraKeys.KEEP_SCREEN_AWAKE),
                testTag = "keep_screen_awake_switch"
            ) { checked ->
                onConfigChange { it.withExtra(ModeExtraKeys.KEEP_SCREEN_AWAKE, checked.toString()) }
            }
        }

        // Home Section Blocks Composer (7 Modular Blocks)
        ForgeCard {
            FieldLabelWithInfo("Home Blocks", InfoTopic.HOME_BLOCKS, onInfoClick)
            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                config.homeBlocksOrder.forEachIndexed { idx, block ->
                    val enabled = block !in config.disabledHomeBlocks
                    Surface(
                        shape = RoundedCornerShape(14.dp),
                        color = if (enabled) MaterialTheme.colorScheme.surface else SurfaceSoftTint,
                        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(start = 12.dp, end = 4.dp, top = 2.dp, bottom = 2.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Text(
                                text = "${idx + 1}. ${block.label}",
                                style = MaterialTheme.typography.titleSmall.copy(
                                    fontWeight = if (enabled) FontWeight.Medium else FontWeight.Normal
                                ),
                                color = if (enabled) MaterialTheme.colorScheme.onSurface else MaterialTheme.colorScheme.onSurfaceVariant,
                                modifier = Modifier.weight(1f)
                            )
                            IconButton(
                                onClick = {
                                    if (idx > 0) {
                                        onConfigChange { cfg ->
                                            val list = cfg.homeBlocksOrder.toMutableList()
                                            val tmp = list[idx - 1]
                                            list[idx - 1] = list[idx]
                                            list[idx] = tmp
                                            cfg.copy(homeBlocksOrder = list)
                                        }
                                    }
                                },
                                enabled = idx > 0,
                                modifier = Modifier.testTag("move_block_up_${block.name.lowercase()}")
                            ) {
                                Icon(Icons.Rounded.ArrowUpward, "Move up", modifier = Modifier.size(18.dp))
                            }
                            IconButton(
                                onClick = {
                                    if (idx < config.homeBlocksOrder.lastIndex) {
                                        onConfigChange { cfg ->
                                            val list = cfg.homeBlocksOrder.toMutableList()
                                            val tmp = list[idx + 1]
                                            list[idx + 1] = list[idx]
                                            list[idx] = tmp
                                            cfg.copy(homeBlocksOrder = list)
                                        }
                                    }
                                },
                                enabled = idx < config.homeBlocksOrder.lastIndex,
                                modifier = Modifier.testTag("move_block_down_${block.name.lowercase()}")
                            ) {
                                Icon(Icons.Rounded.ArrowDownward, "Move down", modifier = Modifier.size(18.dp))
                            }
                            Switch(
                                checked = enabled,
                                onCheckedChange = { isOn ->
                                    onConfigChange { cfg ->
                                        val nextDisabled = if (isOn) cfg.disabledHomeBlocks - block
                                        else cfg.disabledHomeBlocks + block
                                        cfg.copy(disabledHomeBlocks = nextDisabled)
                                    }
                                },
                                modifier = Modifier.testTag("toggle_block_${block.name.lowercase()}")
                            )
                        }
                    }
                }
            }
        }

        // Multi-Tab Builder (Editable Default Labels + 1..5 Custom Screens)
        ForgeCard {
            FieldLabelWithInfo("Default Tabs", InfoTopic.CUSTOM_TABS, onInfoClick)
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
                    placeholder = "Extra",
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

            HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant)
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Box(modifier = Modifier.weight(1f)) {
                    FieldLabelWithInfo("Custom Tabs (${config.customScreens.size}/5)", InfoTopic.MULTI_TABS, onInfoClick)
                }
                FilledTonalButton(
                    onClick = { showAddScreenDialog = true },
                    enabled = config.customScreens.size < 5,
                    shape = RoundedCornerShape(12.dp),
                    modifier = Modifier
                        .heightIn(min = 48.dp)
                        .testTag("add_custom_tab_button")
                ) {
                    Icon(Icons.Rounded.Add, null, modifier = Modifier.size(16.dp))
                    Spacer(modifier = Modifier.width(4.dp))
                    Text("Add Tab")
                }
            }

            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                config.customScreens.forEachIndexed { idx, tab ->
                    Surface(
                        shape = RoundedCornerShape(14.dp),
                        color = SurfaceSoftTint,
                        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(start = 12.dp, end = 2.dp, top = 4.dp, bottom = 4.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Icon(
                                imageVector = iconVectorByName(tab.iconName),
                                contentDescription = tab.title,
                                tint = MaterialTheme.colorScheme.primary,
                                modifier = Modifier.size(20.dp)
                            )
                            Spacer(modifier = Modifier.width(10.dp))
                            Column(modifier = Modifier.weight(1f)) {
                                Text(
                                    text = tab.title,
                                    style = MaterialTheme.typography.titleSmall,
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis
                                )
                                Text(
                                    text = tab.mode.label + if (tab.url.isNotBlank()) " • URL" else "",
                                    style = MaterialTheme.typography.labelSmall,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                                    maxLines = 1
                                )
                            }
                            IconButton(
                                onClick = { editingScreenIndex = idx },
                                modifier = Modifier.testTag("edit_tab_$idx")
                            ) {
                                Icon(Icons.Rounded.Edit, "Edit tab", modifier = Modifier.size(18.dp))
                            }
                            IconButton(
                                onClick = {
                                    if (config.customScreens.size > 1) {
                                        onConfigChange { cfg ->
                                            cfg.copy(customScreens = cfg.customScreens.filterIndexed { i, _ -> i != idx })
                                        }
                                    }
                                },
                                enabled = config.customScreens.size > 1,
                                modifier = Modifier.testTag("delete_tab_$idx")
                            ) {
                                Icon(Icons.Rounded.DeleteOutline, "Remove tab", modifier = Modifier.size(18.dp))
                            }
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun ScreenTabEditorDialog(
    initial: ScreenTabConfig?,
    onSave: (ScreenTabConfig) -> Unit,
    onDismiss: () -> Unit
) {
    var title by remember { mutableStateOf(initial?.title.orEmpty()) }
    var iconName by remember { mutableStateOf(initial?.iconName ?: "explore") }
    var mode by remember { mutableStateOf(initial?.mode ?: AppMode.DASHBOARD) }
    var url by remember { mutableStateOf(initial?.url.orEmpty()) }
    var dataUrl by remember { mutableStateOf(initial?.dataUrl.orEmpty()) }

    AlertDialog(
        onDismissRequest = onDismiss,
        shape = RoundedCornerShape(20.dp),
        title = { Text(if (initial == null) "Add Tab" else "Edit Tab") },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                ForgeTextField(title, { title = it.take(16) }, "Tab Title", "dialog_tab_title")
                Text("Icon", style = MaterialTheme.typography.labelMedium)
                Row(
                    modifier = Modifier.horizontalScroll(rememberScrollState()),
                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    TabIconOptions.forEach { name ->
                        FilterChip(
                            selected = iconName == name,
                            onClick = { iconName = name },
                            label = { Icon(iconVectorByName(name), name, modifier = Modifier.size(16.dp)) },
                            modifier = Modifier.heightIn(min = 48.dp)
                        )
                    }
                }
                Text("Mode", style = MaterialTheme.typography.labelMedium)
                Row(
                    modifier = Modifier.horizontalScroll(rememberScrollState()),
                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    AppMode.entries.forEach { entry ->
                        FilterChip(
                            selected = mode == entry,
                            onClick = { mode = entry },
                            label = { Text(entry.label, maxLines = 1) },
                            modifier = Modifier.heightIn(min = 48.dp)
                        )
                    }
                }
                ForgeTextField(url, { url = it.trim() }, "Optional URL (https://...)", "dialog_tab_url", isMonospace = true)
                ForgeTextField(dataUrl, { dataUrl = it.trim() }, "Optional Feed JSON URL", "dialog_tab_data_url", isMonospace = true)
            }
        },
        confirmButton = {
            Button(
                onClick = {
                    val cleanTitle = title.trim().ifBlank { mode.label.take(12) }
                    onSave(ScreenTabConfig(cleanTitle, iconName, mode, url, dataUrl))
                },
                modifier = Modifier.testTag("save_tab_dialog_button")
            ) { Text("Save") }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) { Text("Cancel") }
        }
    )
}
