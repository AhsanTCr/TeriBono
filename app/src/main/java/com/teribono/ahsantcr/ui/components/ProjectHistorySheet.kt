package com.teribono.ahsantcr.ui.components

import android.content.ClipData
import android.content.ClipboardManager
import android.content.Context
import android.content.Intent
import android.net.Uri
import androidx.activity.compose.BackHandler
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.CheckCircle
import androidx.compose.material.icons.outlined.Close
import androidx.compose.material.icons.outlined.ContentCopy
import androidx.compose.material.icons.outlined.DeleteOutline
import androidx.compose.material.icons.outlined.ErrorOutline
import androidx.compose.material.icons.outlined.FileDownload
import androidx.compose.material.icons.outlined.FileUpload
import androidx.compose.material.icons.outlined.History
import androidx.compose.material.icons.outlined.OpenInNew
import androidx.compose.material.icons.outlined.Share
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.teribono.ahsantcr.model.DeleteRepoState
import com.teribono.ahsantcr.model.IconType
import com.teribono.ahsantcr.model.SavedProjectRecord
import com.teribono.ahsantcr.ui.screens.parseHexColor
import com.teribono.ahsantcr.ui.screens.toImageVector
import com.teribono.ahsantcr.ui.theme.ForgeEmerald
import com.teribono.ahsantcr.ui.theme.JetBrainsMonoFamily
import com.teribono.ahsantcr.ui.theme.SurfaceIndigoTint
import com.teribono.ahsantcr.ui.theme.SurfaceMintTint
import com.teribono.ahsantcr.ui.theme.SurfaceRoseTint
import com.teribono.ahsantcr.ui.theme.SurfaceSoftTint

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ProjectHistorySheet(
    projects: List<SavedProjectRecord>,
    deleteRepoState: DeleteRepoState,
    onCloneConfig: (SavedProjectRecord) -> Unit,
    onDeleteProject: (String) -> Unit,
    onDeleteGitHubRepo: (SavedProjectRecord) -> Unit,
    onExportAllJson: () -> String,
    onExportActiveJson: () -> String,
    onExportProjectJson: (SavedProjectRecord) -> String,
    onImportJson: (String) -> Result<String>,
    onResetDeleteState: () -> Unit,
    onDismiss: () -> Unit
) {
    val context = LocalContext.current
    var pendingDeleteProject by remember { mutableStateOf<SavedProjectRecord?>(null) }
    var showImportDialog by remember { mutableStateOf(false) }
    var importText by remember { mutableStateOf("") }
    var backupMessage by remember { mutableStateOf<Pair<Boolean, String>?>(null) }

    BackHandler {
        when {
            showImportDialog -> showImportDialog = false
            pendingDeleteProject != null -> pendingDeleteProject = null
            else -> onDismiss()
        }
    }

    fun copyToClipboard(label: String, payload: String, notice: String) {
        val clipboard = context.getSystemService(Context.CLIPBOARD_SERVICE) as ClipboardManager
        clipboard.setPrimaryClip(ClipData.newPlainText(label, payload))
        backupMessage = true to notice
    }

    if (showImportDialog) {
        AlertDialog(
            onDismissRequest = { showImportDialog = false },
            shape = RoundedCornerShape(20.dp),
            containerColor = MaterialTheme.colorScheme.surface,
            title = {
                Text(
                    text = "Import JSON Config",
                    style = MaterialTheme.typography.titleLarge
                )
            },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    Text(
                        text = "Paste JSON from a built app's Owner Live Studio to load it straight into TeriBono Studio, or paste a History array.",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                    OutlinedTextField(
                        value = importText,
                        onValueChange = { importText = it },
                        placeholder = { Text("Paste Owner Studio or History JSON...") },
                        minLines = 5,
                        maxLines = 9,
                        shape = RoundedCornerShape(14.dp),
                        textStyle = MaterialTheme.typography.bodySmall.copy(fontFamily = JetBrainsMonoFamily),
                        modifier = Modifier
                            .fillMaxWidth()
                            .testTag("import_config_json_input")
                    )
                }
            },
            confirmButton = {
                Button(
                    onClick = {
                        val trimmed = importText.trim()
                        val isSingle = trimmed.startsWith("{")
                        val result = onImportJson(trimmed)
                        result.onSuccess { message ->
                            importText = ""
                            showImportDialog = false
                            if (isSingle) {
                                onDismiss()
                            } else {
                                backupMessage = true to message
                            }
                        }.onFailure { err ->
                            backupMessage = false to (err.message ?: "Invalid JSON")
                            showImportDialog = false
                        }
                    },
                    shape = RoundedCornerShape(12.dp),
                    modifier = Modifier
                        .heightIn(min = 48.dp)
                        .testTag("confirm_import_config_button")
                ) {
                    Text("Import")
                }
            },
            dismissButton = {
                TextButton(
                    onClick = { showImportDialog = false },
                    modifier = Modifier.heightIn(min = 48.dp)
                ) {
                    Text("Cancel")
                }
            }
        )
    }

    pendingDeleteProject?.let { target ->
        AlertDialog(
            onDismissRequest = { pendingDeleteProject = null },
            shape = RoundedCornerShape(20.dp),
            containerColor = MaterialTheme.colorScheme.surface,
            title = {
                Text(
                    text = "Delete ${target.newRepoName}?",
                    style = MaterialTheme.typography.titleLarge,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
            },
            text = {
                Text(
                    text = "Delete permanently on GitHub or remove from local history only.",
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            },
            confirmButton = {
                Button(
                    onClick = {
                        pendingDeleteProject = null
                        onDeleteGitHubRepo(target)
                    },
                    colors = ButtonDefaults.buttonColors(
                        containerColor = MaterialTheme.colorScheme.error,
                        contentColor = MaterialTheme.colorScheme.onError
                    ),
                    shape = RoundedCornerShape(12.dp),
                    modifier = Modifier
                        .heightIn(min = 48.dp)
                        .testTag("confirm_delete_github_repo_button")
                ) {
                    Text("Delete Repo")
                }
            },
            dismissButton = {
                Row(horizontalArrangement = Arrangement.spacedBy(4.dp)) {
                    TextButton(
                        onClick = {
                            pendingDeleteProject = null
                            onDeleteProject(target.id)
                        },
                        modifier = Modifier
                            .heightIn(min = 48.dp)
                            .testTag("confirm_remove_local_button")
                    ) {
                        Text("Remove Local")
                    }
                    TextButton(
                        onClick = { pendingDeleteProject = null },
                        modifier = Modifier
                            .heightIn(min = 48.dp)
                            .testTag("cancel_delete_repo_button")
                    ) {
                        Text("Cancel")
                    }
                }
            }
        )
    }

    ModalBottomSheet(
        onDismissRequest = onDismiss,
        containerColor = MaterialTheme.colorScheme.background,
        shape = RoundedCornerShape(topStart = 24.dp, topEnd = 24.dp)
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 20.dp)
                .padding(bottom = 24.dp),
            verticalArrangement = Arrangement.spacedBy(14.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Text(
                        text = "Saved Projects",
                        style = MaterialTheme.typography.titleLarge,
                        color = MaterialTheme.colorScheme.onBackground
                    )
                    Surface(
                        shape = RoundedCornerShape(10.dp),
                        color = SurfaceSoftTint
                    ) {
                        Text(
                            text = "${projects.size}",
                            style = MaterialTheme.typography.labelMedium,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                            modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp)
                        )
                    }
                }
                Row(verticalAlignment = Alignment.CenterVertically) {
                    IconButton(
                        onClick = { showImportDialog = true },
                        modifier = Modifier.testTag("import_history_button")
                    ) {
                        Icon(
                            imageVector = Icons.Outlined.FileDownload,
                            contentDescription = "Import JSON",
                            tint = MaterialTheme.colorScheme.onSurfaceVariant,
                            modifier = Modifier.size(20.dp)
                        )
                    }
                    IconButton(
                        onClick = {
                            val json = if (projects.isNotEmpty()) onExportAllJson() else onExportActiveJson()
                            val note = if (projects.isNotEmpty()) {
                                "Exported ${projects.size} config(s) to clipboard"
                            } else {
                                "Exported active Studio JSON to clipboard"
                            }
                            copyToClipboard("TeriBono Configs", json, note)
                        },
                        modifier = Modifier.testTag("export_history_button")
                    ) {
                        Icon(
                            imageVector = Icons.Outlined.FileUpload,
                            contentDescription = "Export JSON",
                            tint = MaterialTheme.colorScheme.primary,
                            modifier = Modifier.size(20.dp)
                        )
                    }
                }
            }

            // Bidirectional Owner Studio Quick Sync Strip
            Surface(
                shape = RoundedCornerShape(14.dp),
                color = SurfaceIndigoTint,
                border = BorderStroke(1.dp, MaterialTheme.colorScheme.primary.copy(alpha = 0.2f)),
                modifier = Modifier.fillMaxWidth()
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 12.dp, vertical = 8.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Text(
                        text = "Owner Studio Sync",
                        style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.SemiBold),
                        color = MaterialTheme.colorScheme.onSurface,
                        modifier = Modifier.weight(1f)
                    )
                    TextButton(
                        onClick = {
                            copyToClipboard(
                                "Owner Studio Config",
                                onExportActiveJson(),
                                "Copied active Studio JSON"
                            )
                        },
                        modifier = Modifier
                            .heightIn(min = 48.dp)
                            .testTag("export_active_studio_json_button")
                    ) {
                        Text("Export Current")
                    }
                    TextButton(
                        onClick = { showImportDialog = true },
                        modifier = Modifier
                            .heightIn(min = 48.dp)
                            .testTag("import_owner_studio_json_button")
                    ) {
                        Text("Import JSON")
                    }
                }
            }

            backupMessage?.let { (isSuccess, msg) ->
                Surface(
                    shape = RoundedCornerShape(14.dp),
                    color = if (isSuccess) SurfaceMintTint else SurfaceRoseTint,
                    border = BorderStroke(
                        1.dp,
                        if (isSuccess) ForgeEmerald.copy(alpha = 0.35f)
                        else MaterialTheme.colorScheme.error.copy(alpha = 0.35f)
                    ),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(start = 14.dp, end = 4.dp, top = 4.dp, bottom = 4.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        Icon(
                            imageVector = if (isSuccess) Icons.Outlined.CheckCircle else Icons.Outlined.ErrorOutline,
                            contentDescription = null,
                            tint = if (isSuccess) ForgeEmerald else MaterialTheme.colorScheme.error,
                            modifier = Modifier.size(16.dp)
                        )
                        Text(
                            text = msg,
                            style = MaterialTheme.typography.labelMedium,
                            color = if (isSuccess) MaterialTheme.colorScheme.onSurface else MaterialTheme.colorScheme.error,
                            modifier = Modifier.weight(1f)
                        )
                        IconButton(onClick = { backupMessage = null }) {
                            Icon(
                                imageVector = Icons.Outlined.Close,
                                contentDescription = "Dismiss",
                                modifier = Modifier.size(16.dp)
                            )
                        }
                    }
                }
            }

            DeleteRepoStatusBanner(
                state = deleteRepoState,
                onDismiss = onResetDeleteState
            )

            if (projects.isEmpty()) {
                Surface(
                    shape = RoundedCornerShape(20.dp),
                    color = MaterialTheme.colorScheme.surface,
                    border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(vertical = 32.dp),
                        horizontalAlignment = Alignment.CenterHorizontally,
                        verticalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        Icon(
                            imageVector = Icons.Outlined.History,
                            contentDescription = null,
                            tint = MaterialTheme.colorScheme.onSurfaceVariant,
                            modifier = Modifier.size(32.dp)
                        )
                        Text(
                            text = "No builds yet",
                            style = MaterialTheme.typography.titleSmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                }
            } else {
                LazyColumn(
                    modifier = Modifier
                        .fillMaxWidth()
                        .heightIn(max = 420.dp),
                    verticalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    items(projects, key = { it.id }) { project ->
                        SavedProjectCard(
                            project = project,
                            onOpenReleases = {
                                val releasesUrl = if (project.repoUrl.isNotBlank()) {
                                    "${project.repoUrl.trimEnd('/')}/releases"
                                } else {
                                    project.apkDownloadUrl
                                }
                                if (releasesUrl.isNotBlank()) {
                                    context.startActivity(Intent(Intent.ACTION_VIEW, Uri.parse(releasesUrl)))
                                }
                            },
                            onCloneConfig = {
                                onCloneConfig(project)
                                onDismiss()
                            },
                            onExportJson = {
                                copyToClipboard(
                                    project.appName,
                                    onExportProjectJson(project),
                                    "Copied ${project.appName} JSON"
                                )
                            },
                            onDelete = {
                                onResetDeleteState()
                                pendingDeleteProject = project
                            }
                        )
                    }
                }
            }
        }
    }
}

@Composable
fun DeleteRepoStatusBanner(
    state: DeleteRepoState,
    onDismiss: () -> Unit,
    modifier: Modifier = Modifier
) {
    when (state) {
        DeleteRepoState.Idle -> Unit
        DeleteRepoState.Deleting -> {
            Surface(
                shape = RoundedCornerShape(14.dp),
                color = SurfaceSoftTint,
                border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
                modifier = modifier
                    .fillMaxWidth()
                    .testTag("delete_repo_status_deleting")
            ) {
                Row(
                    modifier = Modifier.padding(horizontal = 14.dp, vertical = 12.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    CircularProgressIndicator(
                        modifier = Modifier.size(16.dp),
                        strokeWidth = 2.dp
                    )
                    Text(
                        text = "Deleting repo...",
                        style = MaterialTheme.typography.labelMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
            }
        }
        is DeleteRepoState.Success -> {
            Surface(
                shape = RoundedCornerShape(14.dp),
                color = SurfaceMintTint,
                border = BorderStroke(1.dp, ForgeEmerald.copy(alpha = 0.35f)),
                modifier = modifier
                    .fillMaxWidth()
                    .testTag("delete_repo_status_success")
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(start = 14.dp, end = 4.dp, top = 4.dp, bottom = 4.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Icon(
                        imageVector = Icons.Outlined.CheckCircle,
                        contentDescription = null,
                        tint = ForgeEmerald,
                        modifier = Modifier.size(18.dp)
                    )
                    Text(
                        text = state.message,
                        style = MaterialTheme.typography.labelMedium,
                        color = MaterialTheme.colorScheme.onSurface,
                        modifier = Modifier.weight(1f),
                        maxLines = 2,
                        overflow = TextOverflow.Ellipsis
                    )
                    IconButton(
                        onClick = onDismiss,
                        modifier = Modifier.testTag("dismiss_delete_status_button")
                    ) {
                        Icon(
                            imageVector = Icons.Outlined.Close,
                            contentDescription = "Dismiss",
                            tint = MaterialTheme.colorScheme.onSurfaceVariant,
                            modifier = Modifier.size(16.dp)
                        )
                    }
                }
            }
        }
        is DeleteRepoState.Error -> {
            Surface(
                shape = RoundedCornerShape(14.dp),
                color = SurfaceRoseTint,
                border = BorderStroke(1.dp, MaterialTheme.colorScheme.error.copy(alpha = 0.35f)),
                modifier = modifier
                    .fillMaxWidth()
                    .testTag("delete_repo_status_error")
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(start = 14.dp, end = 4.dp, top = 4.dp, bottom = 4.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Icon(
                        imageVector = Icons.Outlined.ErrorOutline,
                        contentDescription = null,
                        tint = MaterialTheme.colorScheme.error,
                        modifier = Modifier.size(18.dp)
                    )
                    Text(
                        text = state.message,
                        style = MaterialTheme.typography.labelMedium,
                        color = MaterialTheme.colorScheme.error,
                        modifier = Modifier.weight(1f),
                        maxLines = 2,
                        overflow = TextOverflow.Ellipsis
                    )
                    IconButton(
                        onClick = onDismiss,
                        modifier = Modifier.testTag("dismiss_delete_status_button")
                    ) {
                        Icon(
                            imageVector = Icons.Outlined.Close,
                            contentDescription = "Dismiss",
                            tint = MaterialTheme.colorScheme.error,
                            modifier = Modifier.size(16.dp)
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun SavedProjectCard(
    project: SavedProjectRecord,
    onOpenReleases: () -> Unit,
    onCloneConfig: () -> Unit,
    onExportJson: () -> Unit,
    onDelete: () -> Unit
) {
    val cfg = project.config
    val iconBg = parseHexColor(cfg.iconBgColorHex, Color(0xFFEEF2FF))
    val iconFg = parseHexColor(cfg.iconForegroundHex, parseHexColor(cfg.primaryColorHex, Color(0xFF4F46E5)))

    Surface(
        shape = RoundedCornerShape(18.dp),
        color = MaterialTheme.colorScheme.surface,
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
        modifier = Modifier
            .fillMaxWidth()
            .testTag("history_card_${project.newRepoName}")
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 14.dp, vertical = 12.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                // Custom App Launcher Icon Badge
                Box(
                    modifier = Modifier
                        .size(40.dp)
                        .clip(RoundedCornerShape(12.dp))
                        .background(iconBg)
                        .border(1.dp, iconFg.copy(alpha = 0.25f), RoundedCornerShape(12.dp)),
                    contentAlignment = Alignment.Center
                ) {
                    if (cfg.iconType == IconType.MONOGRAM) {
                        Text(
                            text = cfg.iconMonogram.ifBlank { "AP" }.take(2),
                            fontSize = 14.sp,
                            fontWeight = FontWeight.Bold,
                            color = iconFg
                        )
                    } else {
                        Icon(
                            imageVector = cfg.iconSymbol.toImageVector(),
                            contentDescription = cfg.appName,
                            tint = iconFg,
                            modifier = Modifier.size(20.dp)
                        )
                    }
                }

                Column(
                    modifier = Modifier.weight(1f),
                    verticalArrangement = Arrangement.spacedBy(3.dp)
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        Text(
                            text = project.appName,
                            style = MaterialTheme.typography.titleSmall,
                            color = MaterialTheme.colorScheme.onSurface,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis,
                            modifier = Modifier.weight(1f, fill = false)
                        )
                        Surface(
                            shape = RoundedCornerShape(8.dp),
                            color = SurfaceIndigoTint
                        ) {
                            Text(
                                text = cfg.appMode.label,
                                style = MaterialTheme.typography.labelSmall,
                                color = MaterialTheme.colorScheme.primary,
                                modifier = Modifier.padding(horizontal = 7.dp, vertical = 2.dp),
                                maxLines = 1
                            )
                        }
                    }
                    Text(
                        text = project.packageName,
                        style = MaterialTheme.typography.labelSmall.copy(fontFamily = JetBrainsMonoFamily),
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                }

                IconButton(
                    onClick = onDelete,
                    modifier = Modifier.testTag("history_delete_${project.newRepoName}")
                ) {
                    Icon(
                        imageVector = Icons.Outlined.DeleteOutline,
                        contentDescription = "Delete",
                        tint = MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.7f),
                        modifier = Modifier.size(19.dp)
                    )
                }
            }

            // 3 Core Actions: Clone Config, Open Releases, Export JSON
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(6.dp)
            ) {
                FilledTonalButton(
                    onClick = onCloneConfig,
                    shape = RoundedCornerShape(10.dp),
                    contentPadding = PaddingValues(horizontal = 10.dp, vertical = 6.dp),
                    modifier = Modifier
                        .weight(1f)
                        .heightIn(min = 48.dp)
                        .testTag("history_clone_${project.newRepoName}")
                ) {
                    Icon(Icons.Outlined.ContentCopy, null, modifier = Modifier.size(14.dp))
                    Spacer(modifier = Modifier.width(4.dp))
                    Text("Clone Config", style = MaterialTheme.typography.labelSmall, maxLines = 1)
                }
                OutlinedButton(
                    onClick = onOpenReleases,
                    shape = RoundedCornerShape(10.dp),
                    contentPadding = PaddingValues(horizontal = 10.dp, vertical = 6.dp),
                    modifier = Modifier
                        .weight(1f)
                        .heightIn(min = 48.dp)
                        .testTag("history_open_${project.newRepoName}")
                ) {
                    Icon(Icons.Outlined.OpenInNew, null, modifier = Modifier.size(14.dp))
                    Spacer(modifier = Modifier.width(4.dp))
                    Text("Releases", style = MaterialTheme.typography.labelSmall, maxLines = 1)
                }
                OutlinedButton(
                    onClick = onExportJson,
                    shape = RoundedCornerShape(10.dp),
                    contentPadding = PaddingValues(horizontal = 10.dp, vertical = 6.dp),
                    modifier = Modifier
                        .heightIn(min = 48.dp)
                        .testTag("history_export_${project.newRepoName}")
                ) {
                    Icon(Icons.Outlined.Share, "Export JSON", modifier = Modifier.size(14.dp))
                    Spacer(modifier = Modifier.width(4.dp))
                    Text("JSON", style = MaterialTheme.typography.labelSmall, maxLines = 1)
                }
            }
        }
    }
}
