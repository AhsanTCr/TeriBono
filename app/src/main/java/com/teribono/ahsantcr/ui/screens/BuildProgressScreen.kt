package com.teribono.ahsantcr.ui.screens

import android.content.ClipData
import android.content.ClipboardManager
import android.content.Context
import android.content.Intent
import android.net.Uri
import androidx.activity.compose.BackHandler
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.outlined.ArrowBack
import androidx.compose.material.icons.outlined.BugReport
import androidx.compose.material.icons.outlined.Check
import androidx.compose.material.icons.outlined.CheckCircle
import androidx.compose.material.icons.outlined.ContentCopy
import androidx.compose.material.icons.outlined.DeleteOutline
import androidx.compose.material.icons.outlined.Download
import androidx.compose.material.icons.outlined.ErrorOutline
import androidx.compose.material.icons.outlined.OpenInNew
import androidx.compose.material.icons.outlined.RadioButtonUnchecked
import androidx.compose.material.icons.outlined.Refresh
import androidx.compose.material.icons.outlined.Terminal
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.teribono.ahsantcr.R
import com.teribono.ahsantcr.model.ActionsJobInfo
import com.teribono.ahsantcr.model.BuildErrorInfo
import com.teribono.ahsantcr.model.BuildProgressState
import com.teribono.ahsantcr.model.BuildStepItem
import com.teribono.ahsantcr.model.BuildStepStatus
import com.teribono.ahsantcr.model.DeleteRepoState
import com.teribono.ahsantcr.model.JobLogState
import com.teribono.ahsantcr.ui.components.DeleteRepoStatusBanner
import com.teribono.ahsantcr.ui.components.ForgeCard
import com.teribono.ahsantcr.ui.theme.ForgeEmerald
import com.teribono.ahsantcr.ui.theme.JetBrainsMonoFamily
import com.teribono.ahsantcr.ui.theme.SurfaceMintTint
import com.teribono.ahsantcr.ui.theme.SurfaceRoseTint
import com.teribono.ahsantcr.ui.theme.SurfaceSoftTint
import kotlinx.coroutines.delay

@Composable
fun BuildProgressScreen(
    state: BuildProgressState,
    jobLogState: JobLogState,
    deleteRepoState: DeleteRepoState,
    onRetry: () -> Unit,
    onLoadJobLog: (Long, String) -> Unit,
    onClearJobLog: () -> Unit,
    onDeleteRepo: () -> Unit,
    onResetDeleteState: () -> Unit,
    onBack: () -> Unit,
    modifier: Modifier = Modifier
) {
    val context = LocalContext.current
    var copiedRepoUrl by remember { mutableStateOf(false) }
    var showErrorInspector by remember { mutableStateOf(false) }
    var showDeleteConfirm by remember { mutableStateOf(false) }

    LaunchedEffect(copiedRepoUrl) {
        if (copiedRepoUrl) {
            delay(2000)
            copiedRepoUrl = false
        }
    }

    BackHandler(onBack = onBack)

    if (showErrorInspector && state.errorInfo != null) {
        ErrorInspectorDialog(
            errorInfo = state.errorInfo,
            onDismiss = { showErrorInspector = false }
        )
    }

    if (jobLogState !is JobLogState.Idle) {
        JobLogDialog(
            state = jobLogState,
            onDismiss = onClearJobLog
        )
    }

    if (showDeleteConfirm) {
        AlertDialog(
            onDismissRequest = { showDeleteConfirm = false },
            shape = RoundedCornerShape(20.dp),
            containerColor = MaterialTheme.colorScheme.surface,
            title = {
                Text(
                    text = "Delete Repo?",
                    style = MaterialTheme.typography.titleLarge
                )
            },
            text = {
                Text(
                    text = "Permanently delete this repository on GitHub.",
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            },
            confirmButton = {
                Button(
                    onClick = {
                        showDeleteConfirm = false
                        onDeleteRepo()
                    },
                    colors = ButtonDefaults.buttonColors(
                        containerColor = MaterialTheme.colorScheme.error,
                        contentColor = MaterialTheme.colorScheme.onError
                    ),
                    shape = RoundedCornerShape(12.dp),
                    modifier = Modifier
                        .heightIn(min = 48.dp)
                        .testTag("confirm_delete_build_repo_button")
                ) {
                    Text("Delete Repo")
                }
            },
            dismissButton = {
                TextButton(
                    onClick = { showDeleteConfirm = false },
                    modifier = Modifier
                        .heightIn(min = 48.dp)
                        .testTag("cancel_delete_build_repo_button")
                ) {
                    Text("Cancel")
                }
            }
        )
    }

    Column(
        modifier = modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState()),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(4.dp)
            ) {
                IconButton(
                    onClick = onBack,
                    modifier = Modifier.testTag("build_back_button")
                ) {
                    Icon(
                        imageVector = Icons.AutoMirrored.Outlined.ArrowBack,
                        contentDescription = stringResource(R.string.back)
                    )
                }
                Text(
                    text = "Build Pipeline",
                    style = MaterialTheme.typography.titleLarge,
                    color = MaterialTheme.colorScheme.onBackground
                )
            }
        }

        ForgeCard {
            state.steps.forEachIndexed { index, step ->
                BuildStepRow(step = step)
                if (index < state.steps.lastIndex) {
                    HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant)
                }
            }
        }

        if (state.jobs.isNotEmpty()) {
            state.jobs.forEach { job ->
                ActionsJobCard(
                    job = job,
                    onViewLog = { onLoadJobLog(job.jobId, job.name) }
                )
            }
        }

        state.errorInfo?.let { error ->
            Surface(
                shape = RoundedCornerShape(16.dp),
                color = SurfaceRoseTint,
                border = BorderStroke(1.dp, MaterialTheme.colorScheme.error.copy(alpha = 0.35f)),
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(
                    modifier = Modifier.padding(16.dp),
                    verticalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    Text(
                        text = error.shortMessage,
                        style = MaterialTheme.typography.titleSmall,
                        color = MaterialTheme.colorScheme.error
                    )
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        OutlinedButton(
                            onClick = { showErrorInspector = true },
                            shape = RoundedCornerShape(12.dp),
                            modifier = Modifier
                                .weight(1f)
                                .heightIn(min = 48.dp)
                                .testTag("inspect_error_button")
                        ) {
                            Icon(
                                imageVector = Icons.Outlined.BugReport,
                                contentDescription = null,
                                modifier = Modifier.size(18.dp)
                            )
                            Spacer(modifier = Modifier.width(6.dp))
                            Text("Inspect Error")
                        }
                        Button(
                            onClick = onRetry,
                            shape = RoundedCornerShape(12.dp),
                            modifier = Modifier
                                .weight(1f)
                                .heightIn(min = 48.dp)
                                .testTag("retry_build_button")
                        ) {
                            Icon(
                                imageVector = Icons.Outlined.Refresh,
                                contentDescription = null,
                                modifier = Modifier.size(18.dp)
                            )
                            Spacer(modifier = Modifier.width(6.dp))
                            Text("Retry")
                        }
                    }
                }
            }
        }

        if (state.isComplete && state.apkDownloadUrl != null) {
            Surface(
                shape = RoundedCornerShape(16.dp),
                color = SurfaceMintTint,
                border = BorderStroke(1.dp, ForgeEmerald.copy(alpha = 0.35f)),
                modifier = Modifier.fillMaxWidth()
            ) {
                Row(
                    modifier = Modifier.padding(16.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    Icon(
                        imageVector = Icons.Outlined.CheckCircle,
                        contentDescription = null,
                        tint = ForgeEmerald
                    )
                    Text(
                        text = "APK Ready",
                        style = MaterialTheme.typography.titleMedium,
                        color = MaterialTheme.colorScheme.onSurface
                    )
                }
            }
        }

        Spacer(modifier = Modifier.weight(1f, fill = false))

        Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
            val downloadTarget = state.apkDownloadUrl ?: state.actionsUrl
            Button(
                onClick = {
                    downloadTarget?.let { url ->
                        context.startActivity(Intent(Intent.ACTION_VIEW, Uri.parse(url)))
                    }
                },
                enabled = !state.isBuilding && downloadTarget != null,
                shape = RoundedCornerShape(16.dp),
                modifier = Modifier
                    .fillMaxWidth()
                    .heightIn(min = 54.dp)
                    .testTag("download_apk_button")
            ) {
                Icon(
                    imageVector = Icons.Outlined.Download,
                    contentDescription = null,
                    modifier = Modifier.size(20.dp)
                )
                Spacer(modifier = Modifier.width(8.dp))
                Text(stringResource(R.string.download_apk))
            }

            DeleteRepoStatusBanner(
                state = deleteRepoState,
                onDismiss = onResetDeleteState
            )

            state.repoHtmlUrl?.let { repoUrl ->
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    OutlinedButton(
                        onClick = {
                            context.startActivity(Intent(Intent.ACTION_VIEW, Uri.parse(repoUrl)))
                        },
                        shape = RoundedCornerShape(16.dp),
                        modifier = Modifier
                            .weight(1f)
                            .heightIn(min = 50.dp)
                            .testTag("open_repo_button")
                    ) {
                        Icon(
                            imageVector = Icons.Outlined.OpenInNew,
                            contentDescription = null,
                            modifier = Modifier.size(18.dp)
                        )
                        Spacer(modifier = Modifier.width(6.dp))
                        Text("Open Repo", maxLines = 1)
                    }
                    OutlinedButton(
                        onClick = {
                            val clipboard = context.getSystemService(Context.CLIPBOARD_SERVICE) as ClipboardManager
                            clipboard.setPrimaryClip(ClipData.newPlainText("Repository URL", repoUrl))
                            copiedRepoUrl = true
                        },
                        shape = RoundedCornerShape(16.dp),
                        modifier = Modifier
                            .weight(1f)
                            .heightIn(min = 50.dp)
                            .testTag("copy_repo_url_button")
                    ) {
                        Icon(
                            imageVector = if (copiedRepoUrl) Icons.Outlined.Check else Icons.Outlined.ContentCopy,
                            contentDescription = null,
                            modifier = Modifier.size(18.dp)
                        )
                        Spacer(modifier = Modifier.width(6.dp))
                        Text(if (copiedRepoUrl) "Copied URL" else "Copy URL", maxLines = 1)
                    }
                }

                if (!state.isBuilding) {
                    OutlinedButton(
                        onClick = {
                            onResetDeleteState()
                            showDeleteConfirm = true
                        },
                        enabled = deleteRepoState !is DeleteRepoState.Deleting,
                        shape = RoundedCornerShape(16.dp),
                        border = BorderStroke(1.dp, MaterialTheme.colorScheme.error.copy(alpha = 0.45f)),
                        colors = ButtonDefaults.outlinedButtonColors(
                            contentColor = MaterialTheme.colorScheme.error
                        ),
                        modifier = Modifier
                            .fillMaxWidth()
                            .heightIn(min = 50.dp)
                            .testTag("delete_repo_button")
                    ) {
                        Icon(
                            imageVector = Icons.Outlined.DeleteOutline,
                            contentDescription = null,
                            modifier = Modifier.size(18.dp)
                        )
                        Spacer(modifier = Modifier.width(8.dp))
                        Text("Delete Repo")
                    }
                }
            }
        }
    }
}

@Composable
private fun ErrorInspectorDialog(
    errorInfo: BuildErrorInfo,
    onDismiss: () -> Unit
) {
    val context = LocalContext.current
    var copied by remember { mutableStateOf(false) }

    LaunchedEffect(copied) {
        if (copied) {
            delay(2000)
            copied = false
        }
    }

    val formattedError = buildString {
        appendLine("Stage: ${errorInfo.stageTitle}")
        errorInfo.httpStatusCode?.let { appendLine("HTTP Status: $it") }
        appendLine("Message: ${errorInfo.shortMessage}")
        if (errorInfo.rawResponse.isNotBlank()) {
            appendLine()
            appendLine(errorInfo.rawResponse)
        }
    }.trim()

    AlertDialog(
        onDismissRequest = onDismiss,
        shape = RoundedCornerShape(20.dp),
        containerColor = MaterialTheme.colorScheme.surface,
        title = {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                Text(
                    text = "Error Details",
                    style = MaterialTheme.typography.titleLarge
                )
                errorInfo.httpStatusCode?.let { code ->
                    Surface(
                        shape = RoundedCornerShape(8.dp),
                        color = SurfaceRoseTint
                    ) {
                        Text(
                            text = "HTTP $code",
                            style = MaterialTheme.typography.labelSmall,
                            color = MaterialTheme.colorScheme.error,
                            modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp)
                        )
                    }
                }
            }
        },
        text = {
            Surface(
                shape = RoundedCornerShape(12.dp),
                color = SurfaceSoftTint,
                border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
                modifier = Modifier
                    .fillMaxWidth()
                    .heightIn(max = 260.dp)
            ) {
                Text(
                    text = formattedError,
                    style = MaterialTheme.typography.labelSmall.copy(fontFamily = JetBrainsMonoFamily),
                    color = MaterialTheme.colorScheme.onSurface,
                    modifier = Modifier
                        .verticalScroll(rememberScrollState())
                        .padding(12.dp)
                )
            }
        },
        confirmButton = {
            Button(
                onClick = {
                    val clipboard = context.getSystemService(Context.CLIPBOARD_SERVICE) as ClipboardManager
                    clipboard.setPrimaryClip(ClipData.newPlainText("Error Details", formattedError))
                    copied = true
                },
                modifier = Modifier.testTag("copy_error_button")
            ) {
                Icon(
                    imageVector = if (copied) Icons.Outlined.Check else Icons.Outlined.ContentCopy,
                    contentDescription = null,
                    modifier = Modifier.size(16.dp)
                )
                Spacer(modifier = Modifier.width(6.dp))
                Text(if (copied) "Copied" else "Copy Error")
            }
        },
        dismissButton = {
            TextButton(
                onClick = onDismiss,
                modifier = Modifier.testTag("close_error_inspector_button")
            ) {
                Text("Close")
            }
        }
    )
}

@Composable
private fun BuildStepRow(step: BuildStepItem) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(vertical = 4.dp)
            .testTag("build_step_${step.phase.stepNumber}"),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(14.dp)
    ) {
        Box(
            modifier = Modifier
                .size(32.dp)
                .clip(CircleShape)
                .background(
                    when (step.status) {
                        BuildStepStatus.DONE -> SurfaceMintTint
                        BuildStepStatus.FAILED -> SurfaceRoseTint
                        BuildStepStatus.RUNNING -> MaterialTheme.colorScheme.primaryContainer
                        BuildStepStatus.PENDING -> MaterialTheme.colorScheme.surfaceVariant
                    }
                ),
            contentAlignment = Alignment.Center
        ) {
            when (step.status) {
                BuildStepStatus.RUNNING -> CircularProgressIndicator(
                    modifier = Modifier.size(18.dp),
                    strokeWidth = 2.dp
                )
                BuildStepStatus.DONE -> Icon(
                    imageVector = Icons.Outlined.CheckCircle,
                    contentDescription = "Done",
                    tint = ForgeEmerald,
                    modifier = Modifier.size(18.dp)
                )
                BuildStepStatus.FAILED -> Icon(
                    imageVector = Icons.Outlined.ErrorOutline,
                    contentDescription = "Failed",
                    tint = MaterialTheme.colorScheme.error,
                    modifier = Modifier.size(18.dp)
                )
                BuildStepStatus.PENDING -> Icon(
                    imageVector = Icons.Outlined.RadioButtonUnchecked,
                    contentDescription = "Pending",
                    tint = MaterialTheme.colorScheme.onSurfaceVariant,
                    modifier = Modifier.size(18.dp)
                )
            }
        }

        Column(modifier = Modifier.weight(1f)) {
            Text(
                text = "${step.phase.stepNumber}. ${step.phase.title}",
                style = MaterialTheme.typography.titleSmall,
                color = MaterialTheme.colorScheme.onSurface
            )
            if (step.detail.isNotBlank()) {
                Text(
                    text = step.detail,
                    style = MaterialTheme.typography.labelSmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
        }
    }
}

@Composable
private fun ActionsJobCard(
    job: ActionsJobInfo,
    onViewLog: () -> Unit
) {
    ForgeCard(containerColor = SurfaceSoftTint) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Text(
                text = job.name,
                style = MaterialTheme.typography.titleSmall,
                color = MaterialTheme.colorScheme.onSurface,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
                modifier = Modifier.weight(1f)
            )
            if (job.jobId > 0L) {
                TextButton(
                    onClick = onViewLog,
                    modifier = Modifier
                        .heightIn(min = 48.dp)
                        .testTag("view_job_log_${job.jobId}")
                ) {
                    Icon(
                        imageVector = Icons.Outlined.Terminal,
                        contentDescription = null,
                        modifier = Modifier.size(16.dp)
                    )
                    Spacer(modifier = Modifier.width(6.dp))
                    Text("View Log")
                }
            }
        }

        if (job.steps.isNotEmpty()) {
            HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant)
            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                job.steps.forEach { step ->
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        when {
                            step.status == "in_progress" -> CircularProgressIndicator(
                                modifier = Modifier.size(14.dp),
                                strokeWidth = 2.dp
                            )
                            step.conclusion == "success" -> Icon(
                                imageVector = Icons.Outlined.CheckCircle,
                                contentDescription = "Passed",
                                tint = ForgeEmerald,
                                modifier = Modifier.size(16.dp)
                            )
                            step.conclusion == "failure" || step.conclusion == "cancelled" -> Icon(
                                imageVector = Icons.Outlined.ErrorOutline,
                                contentDescription = "Failed",
                                tint = MaterialTheme.colorScheme.error,
                                modifier = Modifier.size(16.dp)
                            )
                            else -> Icon(
                                imageVector = Icons.Outlined.RadioButtonUnchecked,
                                contentDescription = "Queued",
                                tint = MaterialTheme.colorScheme.onSurfaceVariant,
                                modifier = Modifier.size(16.dp)
                            )
                        }
                        Text(
                            text = step.name,
                            style = MaterialTheme.typography.labelMedium,
                            color = if (step.conclusion == "failure") {
                                MaterialTheme.colorScheme.error
                            } else {
                                MaterialTheme.colorScheme.onSurfaceVariant
                            },
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis,
                            modifier = Modifier.weight(1f)
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun JobLogDialog(
    state: JobLogState,
    onDismiss: () -> Unit
) {
    val context = LocalContext.current
    var copied by remember { mutableStateOf(false) }

    LaunchedEffect(copied) {
        if (copied) {
            delay(2000)
            copied = false
        }
    }

    val title = when (state) {
        is JobLogState.Loading -> state.jobName
        is JobLogState.Loaded -> state.jobName
        is JobLogState.Error -> state.jobName
        JobLogState.Idle -> "Job Log"
    }

    AlertDialog(
        onDismissRequest = onDismiss,
        shape = RoundedCornerShape(20.dp),
        containerColor = MaterialTheme.colorScheme.surface,
        title = {
            Text(
                text = title,
                style = MaterialTheme.typography.titleLarge,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
        },
        text = {
            when (state) {
                is JobLogState.Loading -> {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(vertical = 24.dp),
                        horizontalArrangement = Arrangement.Center,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        CircularProgressIndicator(modifier = Modifier.size(22.dp), strokeWidth = 2.dp)
                        Spacer(modifier = Modifier.width(12.dp))
                        Text("Loading logs...", style = MaterialTheme.typography.bodyMedium)
                    }
                }
                is JobLogState.Error -> {
                    Text(
                        text = state.message,
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.error
                    )
                }
                is JobLogState.Loaded -> {
                    Surface(
                        shape = RoundedCornerShape(12.dp),
                        color = SurfaceSoftTint,
                        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
                        modifier = Modifier
                            .fillMaxWidth()
                            .heightIn(max = 300.dp)
                    ) {
                        Text(
                            text = state.text,
                            style = MaterialTheme.typography.labelSmall.copy(fontFamily = JetBrainsMonoFamily),
                            color = MaterialTheme.colorScheme.onSurface,
                            modifier = Modifier
                                .verticalScroll(rememberScrollState())
                                .padding(12.dp)
                        )
                    }
                }
                JobLogState.Idle -> Unit
            }
        },
        confirmButton = {
            if (state is JobLogState.Loaded) {
                Button(
                    onClick = {
                        val clipboard = context.getSystemService(Context.CLIPBOARD_SERVICE) as ClipboardManager
                        clipboard.setPrimaryClip(ClipData.newPlainText("Job Log", state.text))
                        copied = true
                    },
                    modifier = Modifier.testTag("copy_job_log_button")
                ) {
                    Icon(
                        imageVector = if (copied) Icons.Outlined.Check else Icons.Outlined.ContentCopy,
                        contentDescription = null,
                        modifier = Modifier.size(16.dp)
                    )
                    Spacer(modifier = Modifier.width(6.dp))
                    Text(if (copied) "Copied" else "Copy Log")
                }
            } else {
                TextButton(onClick = onDismiss) { Text("Close") }
            }
        },
        dismissButton = {
            if (state is JobLogState.Loaded) {
                TextButton(
                    onClick = onDismiss,
                    modifier = Modifier.testTag("close_job_log_button")
                ) {
                    Text("Close")
                }
            }
        }
    )
}
