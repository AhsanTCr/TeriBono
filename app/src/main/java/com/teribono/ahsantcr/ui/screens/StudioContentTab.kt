package com.teribono.ahsantcr.ui.screens

import androidx.activity.compose.BackHandler
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.teribono.ahsantcr.model.AppMode
import com.teribono.ahsantcr.model.AppProjectConfig
import com.teribono.ahsantcr.model.QuickActionItem
import com.teribono.ahsantcr.model.UniversalItemConfig
import com.teribono.ahsantcr.ui.components.FieldLabelWithInfo
import com.teribono.ahsantcr.ui.components.ForgeCard
import com.teribono.ahsantcr.ui.components.ForgeTextField
import com.teribono.ahsantcr.ui.theme.JetBrainsMonoFamily
import com.teribono.ahsantcr.ui.theme.SurfaceSoftTint
import java.util.UUID

/**
 * Pure helper to parse Bulk CSV / Pipe-delimited lines into UniversalItemConfig items.
 * Format per line: `Title | Subtitle or Price | Category | Body or URL`
 */
internal fun parseBulkItemsText(raw: String): List<UniversalItemConfig> {
    if (raw.isBlank()) return emptyList()
    return raw.lines()
        .map { it.trim() }
        .filter { it.isNotBlank() }
        .mapNotNull { line ->
            val delimiter = if (line.contains("|")) "|" else ","
            val parts = line.split(delimiter).map { it.trim() }
            val title = parts.getOrNull(0).orEmpty()
            if (title.isBlank()) return@mapNotNull null
            val col2 = parts.getOrNull(1).orEmpty()
            val isPriceLike = col2.startsWith("$") ||
                col2.startsWith("Rs", ignoreCase = true) ||
                col2.startsWith("€") ||
                col2.any(Char::isDigit) && col2.length <= 12 && !col2.contains(" ")
            UniversalItemConfig(
                id = UUID.randomUUID().toString(),
                title = title,
                subtitle = if (isPriceLike) "" else col2,
                price = if (isPriceLike) col2 else "",
                category = parts.getOrNull(2).orEmpty(),
                body = parts.getOrNull(3).orEmpty(),
                imageUrl = parts.getOrNull(4).orEmpty()
            )
        }
}

@Composable
internal fun StudioContentTab(
    config: AppProjectConfig,
    onConfigChange: ((AppProjectConfig) -> AppProjectConfig) -> Unit
) {
    var editingActionIndex by remember { mutableStateOf<Int?>(null) }
    var showAddActionDialog by remember { mutableStateOf(false) }

    if (showAddActionDialog || editingActionIndex != null) {
        val existing = editingActionIndex?.let { config.quickActions.getOrNull(it) }
        QuickActionDialog(
            initial = existing,
            onSave = { action ->
                onConfigChange { cfg ->
                    val list = cfg.quickActions.toMutableList()
                    val idx = editingActionIndex
                    if (idx != null && idx in list.indices) list[idx] = action
                    else list.add(action)
                    cfg.copy(quickActions = list)
                }
                showAddActionDialog = false
                editingActionIndex = null
            },
            onDismiss = {
                showAddActionDialog = false
                editingActionIndex = null
            }
        )
    }

    Column(verticalArrangement = Arrangement.spacedBy(14.dp)) {
        StarterItemsManagerCard(
            config = config,
            onConfigChange = onConfigChange
        )

        // Quick Actions CRUD
        ForgeCard {
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Text(
                    text = "Quick Actions (${config.quickActions.size})",
                    style = MaterialTheme.typography.titleMedium
                )
                FilledTonalButton(
                    onClick = { showAddActionDialog = true },
                    enabled = config.quickActions.size < 8,
                    shape = RoundedCornerShape(12.dp),
                    modifier = Modifier
                        .heightIn(min = 48.dp)
                        .testTag("add_quick_action_button")
                ) {
                    Icon(Icons.Rounded.Add, null, modifier = Modifier.size(16.dp))
                    Spacer(modifier = Modifier.width(4.dp))
                    Text("Add")
                }
            }

            if (config.quickActions.isNotEmpty()) {
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    config.quickActions.forEachIndexed { idx, action ->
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
                                    imageVector = iconVectorByName(action.iconName),
                                    contentDescription = action.label,
                                    tint = MaterialTheme.colorScheme.primary,
                                    modifier = Modifier.size(18.dp)
                                )
                                Spacer(modifier = Modifier.width(8.dp))
                                Column(modifier = Modifier.weight(1f)) {
                                    Text(action.label, style = MaterialTheme.typography.titleSmall, maxLines = 1)
                                    if (action.url.isNotBlank()) {
                                        Text(
                                            text = action.url,
                                            style = MaterialTheme.typography.labelSmall,
                                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                                            maxLines = 1,
                                            overflow = TextOverflow.Ellipsis
                                        )
                                    }
                                }
                                IconButton(onClick = { editingActionIndex = idx }) {
                                    Icon(Icons.Rounded.Edit, "Edit action", modifier = Modifier.size(18.dp))
                                }
                                IconButton(onClick = {
                                    onConfigChange { cfg ->
                                        cfg.copy(quickActions = cfg.quickActions.filterIndexed { i, _ -> i != idx })
                                    }
                                }) {
                                    Icon(Icons.Rounded.DeleteOutline, "Delete action", modifier = Modifier.size(18.dp))
                                }
                            }
                        }
                    }
                }
            }
        }

        // Empty State & CTA Text
        ForgeCard {
            FieldLabelWithInfo("Empty State & CTA")
            ForgeTextField(
                value = config.emptyStateTitle,
                onValueChange = { v -> onConfigChange { it.copy(emptyStateTitle = v.take(40)) } },
                placeholder = "Nothing Here Yet",
                testTag = "empty_state_title_input"
            )
            ForgeTextField(
                value = config.emptyStateSubtitle,
                onValueChange = { v -> onConfigChange { it.copy(emptyStateSubtitle = v.take(80)) } },
                placeholder = "Tap + to add your first item",
                testTag = "empty_state_subtitle_input"
            )
            ForgeTextField(
                value = config.primaryActionText,
                onValueChange = { v -> onConfigChange { it.copy(primaryActionText = v.take(24)) } },
                placeholder = "Open",
                testTag = "primary_action_text_input"
            )
        }
    }
}

@Composable
internal fun StarterItemsManagerCard(
    config: AppProjectConfig,
    onConfigChange: ((AppProjectConfig) -> AppProjectConfig) -> Unit,
    titleLabel: String = "Starter Items",
    emptyHint: String = "No custom items yet. Sample cards show in preview.",
    showBulkCsv: Boolean = true
) {
    var editingItemIndex by remember { mutableStateOf<Int?>(null) }
    var showAddItemDialog by remember { mutableStateOf(false) }
    var showBulkImportDialog by remember { mutableStateOf(false) }

    if (showBulkImportDialog) {
        BackHandler { showBulkImportDialog = false }
        BulkItemsImportDialog(
            onImport = { imported ->
                if (imported.isNotEmpty()) {
                    onConfigChange { cfg ->
                        cfg.copy(
                            starterItems = cfg.starterItems + imported,
                            legacyInitialItemsJson = ""
                        )
                    }
                }
                showBulkImportDialog = false
            },
            onDismiss = { showBulkImportDialog = false }
        )
    }

    if (showAddItemDialog || editingItemIndex != null) {
        BackHandler {
            showAddItemDialog = false
            editingItemIndex = null
        }
        val existing = editingItemIndex?.let { config.starterItems.getOrNull(it) }
        UniversalItemDialog(
            initial = existing,
            isQuizMode = config.appMode == AppMode.QUIZ,
            onSave = { item ->
                onConfigChange { cfg ->
                    val list = cfg.starterItems.toMutableList()
                    val idx = editingItemIndex
                    if (idx != null && idx in list.indices) list[idx] = item
                    else list.add(item)
                    cfg.copy(starterItems = list, legacyInitialItemsJson = "")
                }
                showAddItemDialog = false
                editingItemIndex = null
            },
            onDismiss = {
                showAddItemDialog = false
                editingItemIndex = null
            }
        )
    }

    ForgeCard {
        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Text(
                text = "$titleLabel (${config.starterItems.size})",
                style = MaterialTheme.typography.titleMedium,
                modifier = Modifier.weight(1f)
            )
            Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                if (showBulkCsv) {
                    OutlinedButton(
                        onClick = { showBulkImportDialog = true },
                        shape = RoundedCornerShape(12.dp),
                        contentPadding = PaddingValues(horizontal = 10.dp),
                        modifier = Modifier
                            .heightIn(min = 48.dp)
                            .testTag("bulk_import_items_button")
                    ) {
                        Icon(Icons.Rounded.PlaylistAdd, null, modifier = Modifier.size(16.dp))
                        Spacer(modifier = Modifier.width(4.dp))
                        Text("Bulk CSV", style = MaterialTheme.typography.labelMedium)
                    }
                }
                FilledTonalButton(
                    onClick = { showAddItemDialog = true },
                    shape = RoundedCornerShape(12.dp),
                    contentPadding = PaddingValues(horizontal = 12.dp),
                    modifier = Modifier
                        .heightIn(min = 48.dp)
                        .testTag("add_starter_item_button")
                ) {
                    Icon(Icons.Rounded.Add, null, modifier = Modifier.size(16.dp))
                    Spacer(modifier = Modifier.width(4.dp))
                    Text("Add")
                }
            }
        }

        if (config.starterItems.isEmpty()) {
            Surface(
                shape = RoundedCornerShape(14.dp),
                color = SurfaceSoftTint,
                modifier = Modifier.fillMaxWidth()
            ) {
                Text(
                    text = emptyHint,
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    modifier = Modifier.padding(14.dp)
                )
            }
        } else {
            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                config.starterItems.forEachIndexed { idx, item ->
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
                            Column(modifier = Modifier.weight(1f)) {
                                Text(
                                    text = item.title,
                                    style = MaterialTheme.typography.titleSmall,
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis
                                )
                                val meta = listOfNotNull(
                                    item.category.takeIf(String::isNotBlank),
                                    item.price.takeIf(String::isNotBlank),
                                    item.subtitle.takeIf(String::isNotBlank)
                                ).joinToString(" • ")
                                if (meta.isNotBlank()) {
                                    Text(
                                        text = meta,
                                        style = MaterialTheme.typography.labelSmall,
                                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                                        maxLines = 1,
                                        overflow = TextOverflow.Ellipsis
                                    )
                                }
                            }
                            IconButton(
                                onClick = {
                                    if (idx > 0) {
                                        onConfigChange { cfg ->
                                            val list = cfg.starterItems.toMutableList()
                                            val tmp = list[idx - 1]
                                            list[idx - 1] = list[idx]
                                            list[idx] = tmp
                                            cfg.copy(starterItems = list)
                                        }
                                    }
                                },
                                enabled = idx > 0,
                                modifier = Modifier.testTag("move_item_up_$idx")
                            ) {
                                Icon(Icons.Rounded.ArrowUpward, "Move up", modifier = Modifier.size(16.dp))
                            }
                            IconButton(
                                onClick = {
                                    if (idx < config.starterItems.lastIndex) {
                                        onConfigChange { cfg ->
                                            val list = cfg.starterItems.toMutableList()
                                            val tmp = list[idx + 1]
                                            list[idx + 1] = list[idx]
                                            list[idx] = tmp
                                            cfg.copy(starterItems = list)
                                        }
                                    }
                                },
                                enabled = idx < config.starterItems.lastIndex,
                                modifier = Modifier.testTag("move_item_down_$idx")
                            ) {
                                Icon(Icons.Rounded.ArrowDownward, "Move down", modifier = Modifier.size(16.dp))
                            }
                            IconButton(
                                onClick = { editingItemIndex = idx },
                                modifier = Modifier.testTag("edit_item_$idx")
                            ) {
                                Icon(Icons.Rounded.Edit, "Edit item", modifier = Modifier.size(16.dp))
                            }
                            IconButton(
                                onClick = {
                                    onConfigChange { cfg ->
                                        cfg.copy(starterItems = cfg.starterItems.filterIndexed { i, _ -> i != idx })
                                    }
                                },
                                modifier = Modifier.testTag("delete_item_$idx")
                            ) {
                                Icon(Icons.Rounded.DeleteOutline, "Delete item", modifier = Modifier.size(16.dp))
                            }
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun BulkItemsImportDialog(
    onImport: (List<UniversalItemConfig>) -> Unit,
    onDismiss: () -> Unit
) {
    var bulkText by remember { mutableStateOf("") }
    val previewCount = remember(bulkText) { parseBulkItemsText(bulkText).size }

    AlertDialog(
        onDismissRequest = onDismiss,
        shape = RoundedCornerShape(20.dp),
        containerColor = MaterialTheme.colorScheme.surface,
        title = { Text("Bulk CSV Importer") },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                Text(
                    text = "Paste one item per line: Title | Subtitle/Price | Category | Body/URL",
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
                OutlinedTextField(
                    value = bulkText,
                    onValueChange = { bulkText = it },
                    placeholder = {
                        Text(
                            "Classic Hoodie | Rs 2400 | Apparel | Soft fleece\nLatte Cup | Rs 650 | Cafe | Ceramic mug",
                            style = MaterialTheme.typography.bodySmall
                        )
                    },
                    minLines = 5,
                    maxLines = 10,
                    shape = RoundedCornerShape(14.dp),
                    textStyle = MaterialTheme.typography.bodySmall.copy(fontFamily = JetBrainsMonoFamily),
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("bulk_csv_input")
                )
            }
        },
        confirmButton = {
            Button(
                onClick = { onImport(parseBulkItemsText(bulkText)) },
                enabled = previewCount > 0,
                modifier = Modifier.testTag("confirm_bulk_csv_button")
            ) {
                Text("Import $previewCount Item(s)")
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) { Text("Cancel") }
        }
    )
}

@Composable
private fun UniversalItemDialog(
    initial: UniversalItemConfig?,
    isQuizMode: Boolean,
    onSave: (UniversalItemConfig) -> Unit,
    onDismiss: () -> Unit
) {
    var title by remember { mutableStateOf(initial?.title.orEmpty()) }
    var subtitle by remember { mutableStateOf(initial?.subtitle.orEmpty()) }
    var category by remember { mutableStateOf(initial?.category.orEmpty()) }
    var price by remember { mutableStateOf(initial?.price.orEmpty()) }
    var badge by remember { mutableStateOf(initial?.badge.orEmpty()) }
    var body by remember { mutableStateOf(initial?.body.orEmpty()) }
    var imageUrl by remember { mutableStateOf(initial?.imageUrl.orEmpty()) }
    var optionsRaw by remember { mutableStateOf(initial?.options?.joinToString("\n").orEmpty()) }
    var correctIdx by remember { mutableIntStateOf(initial?.correctIndex ?: 0) }
    var explanation by remember { mutableStateOf(initial?.explanation.orEmpty()) }

    AlertDialog(
        onDismissRequest = onDismiss,
        shape = RoundedCornerShape(20.dp),
        title = { Text(if (initial == null) "Add Item" else "Edit Item") },
        text = {
            Column(
                modifier = Modifier
                    .heightIn(max = 360.dp)
                    .verticalScroll(rememberScrollState()),
                verticalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                ForgeTextField(title, { title = it }, "Title (required)", "item_title_input")
                ForgeTextField(subtitle, { subtitle = it }, "Subtitle / Price note", "item_subtitle_input")
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    ForgeTextField(category, { category = it }, "Category", "item_category_input", modifier = Modifier.weight(1f))
                    ForgeTextField(price, { price = it }, "Price", "item_price_input", modifier = Modifier.weight(1f))
                }
                ForgeTextField(badge, { badge = it }, "Badge (e.g. New)", "item_badge_input")
                ForgeTextField(body, { body = it }, "Body / URL", "item_body_input", singleLine = false)
                ForgeTextField(imageUrl, { imageUrl = it.trim() }, "Image URL (https://...)", "item_image_input", isMonospace = true)

                if (isQuizMode) {
                    HorizontalDivider()
                    Text("Quiz Options (1 per line)", style = MaterialTheme.typography.labelMedium)
                    ForgeTextField(optionsRaw, { optionsRaw = it }, "Option A\nOption B\nOption C", "item_options_input", singleLine = false)
                    IntOptionRow(
                        options = listOf(0, 1, 2, 3),
                        selected = correctIdx,
                        labelFor = { "#${it + 1}" },
                        testTagPrefix = "quiz_correct_idx",
                        onSelect = { correctIdx = it }
                    )
                    ForgeTextField(explanation, { explanation = it }, "Explanation", "item_explanation_input")
                }
            }
        },
        confirmButton = {
            Button(
                onClick = {
                    val opts = optionsRaw.lines().map { it.trim() }.filter { it.isNotBlank() }
                    onSave(
                        UniversalItemConfig(
                            id = initial?.id ?: UUID.randomUUID().toString(),
                            title = title.trim().ifBlank { "Untitled" },
                            subtitle = subtitle.trim(),
                            category = category.trim(),
                            body = body.trim(),
                            imageUrl = imageUrl.trim(),
                            badge = badge.trim(),
                            price = price.trim(),
                            options = opts,
                            correctIndex = correctIdx.coerceIn(0, (opts.size - 1).coerceAtLeast(0)),
                            explanation = explanation.trim()
                        )
                    )
                },
                modifier = Modifier.testTag("save_item_dialog_button")
            ) { Text("Save") }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) { Text("Cancel") }
        }
    )
}

@Composable
private fun QuickActionDialog(
    initial: QuickActionItem?,
    onSave: (QuickActionItem) -> Unit,
    onDismiss: () -> Unit
) {
    var label by remember { mutableStateOf(initial?.label.orEmpty()) }
    var iconName by remember { mutableStateOf(initial?.iconName ?: "bolt") }
    var url by remember { mutableStateOf(initial?.url.orEmpty()) }
    val actionIcons = listOf("bolt", "star", "share", "chat", "web", "phone", "mail", "link")

    AlertDialog(
        onDismissRequest = onDismiss,
        shape = RoundedCornerShape(20.dp),
        title = { Text(if (initial == null) "Quick Action" else "Edit Action") },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                ForgeTextField(label, { label = it.take(18) }, "Label", "action_label_input")
                Row(
                    modifier = Modifier.horizontalScroll(rememberScrollState()),
                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    actionIcons.forEach { name ->
                        FilterChip(
                            selected = iconName == name,
                            onClick = { iconName = name },
                            label = { Icon(iconVectorByName(name), name, modifier = Modifier.size(16.dp)) },
                            modifier = Modifier.heightIn(min = 48.dp)
                        )
                    }
                }
                ForgeTextField(url, { url = it.trim() }, "Link URL (https://...)", "action_url_input", isMonospace = true)
            }
        },
        confirmButton = {
            Button(
                onClick = {
                    onSave(QuickActionItem(label.trim().ifBlank { "Action" }, iconName, url))
                },
                modifier = Modifier.testTag("save_action_dialog_button")
            ) { Text("Save") }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) { Text("Cancel") }
        }
    )
}
