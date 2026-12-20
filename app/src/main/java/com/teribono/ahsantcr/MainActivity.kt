package com.teribono.ahsantcr

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.BackHandler
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.outlined.ArrowBack
import androidx.compose.material.icons.automirrored.outlined.ArrowForward
import androidx.compose.material.icons.outlined.Build
import androidx.compose.material.icons.outlined.Close
import androidx.compose.material.icons.outlined.History
import androidx.compose.material.icons.outlined.PlayArrow
import androidx.compose.material.icons.outlined.RestartAlt
import androidx.compose.material.icons.outlined.SystemUpdate
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import com.teribono.ahsantcr.model.WizardStep
import com.teribono.ahsantcr.ui.components.InfoPopupDialog
import com.teribono.ahsantcr.ui.components.ProjectHistorySheet
import com.teribono.ahsantcr.ui.components.WizardStepBar
import com.teribono.ahsantcr.ui.screens.Step1GitHubScreen
import com.teribono.ahsantcr.ui.screens.Step2IdentityScreen
import com.teribono.ahsantcr.ui.screens.Step3StudioScreen
import com.teribono.ahsantcr.ui.screens.Step4BuildScreen
import com.teribono.ahsantcr.ui.theme.ForgeEmerald
import com.teribono.ahsantcr.ui.theme.SurfaceIndigoTint
import com.teribono.ahsantcr.ui.theme.SurfaceMintTint
import com.teribono.ahsantcr.ui.theme.TeriBonoTheme
import com.teribono.ahsantcr.updater.AutoUpdateDialog
import com.teribono.ahsantcr.viewmodel.BuilderViewModel

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            TeriBonoTheme {
                TeriBonoApp()
            }
        }
    }
}

@Composable
fun TeriBonoApp(viewModel: BuilderViewModel = viewModel()) {
    val credentials by viewModel.credentials.collectAsStateWithLifecycle()
    val config by viewModel.config.collectAsStateWithLifecycle()
    val currentStep by viewModel.currentStep.collectAsStateWithLifecycle()
    val isShowingBuildProgress by viewModel.isShowingBuildProgress.collectAsStateWithLifecycle()
    val buildProgress by viewModel.buildProgress.collectAsStateWithLifecycle()
    val pendingBuild by viewModel.pendingBuild.collectAsStateWithLifecycle()
    val jobLogState by viewModel.jobLogState.collectAsStateWithLifecycle()
    val connectionState by viewModel.connectionState.collectAsStateWithLifecycle()
    val repoAvailabilityState by viewModel.repoAvailabilityState.collectAsStateWithLifecycle()
    val keystoreGenState by viewModel.keystoreGenState.collectAsStateWithLifecycle()
    val deleteRepoState by viewModel.deleteRepoState.collectAsStateWithLifecycle()
    val savedProjects by viewModel.savedProjects.collectAsStateWithLifecycle()
    val activeInfoContent by viewModel.activeInfoContent.collectAsStateWithLifecycle()
    val availableUpdate by viewModel.availableUpdate.collectAsStateWithLifecycle()
    val latestUpdate by viewModel.latestUpdate.collectAsStateWithLifecycle()

    var showHistorySheet by remember { mutableStateOf(false) }
    var showResetConfirm by remember { mutableStateOf(false) }

    val hasOverlayOpen = showHistorySheet || showResetConfirm || activeInfoContent != null || availableUpdate != null
    if (!isShowingBuildProgress && !hasOverlayOpen && currentStep != WizardStep.GITHUB_SETUP) {
        BackHandler {
            viewModel.previousStep()
        }
    }

    if (showResetConfirm) {
        BackHandler { showResetConfirm = false }
        AlertDialog(
            onDismissRequest = { showResetConfirm = false },
            shape = RoundedCornerShape(20.dp),
            containerColor = MaterialTheme.colorScheme.surface,
            title = { Text("Reset Project?") },
            text = {
                Text(
                    text = "Clear your current app configuration draft and start fresh. Your saved GitHub token stays intact.",
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            },
            confirmButton = {
                Button(
                    onClick = {
                        showResetConfirm = false
                        viewModel.resetDraft()
                    },
                    shape = RoundedCornerShape(12.dp),
                    modifier = Modifier
                        .heightIn(min = 48.dp)
                        .testTag("confirm_reset_draft_button")
                ) {
                    Text("Reset")
                }
            },
            dismissButton = {
                TextButton(
                    onClick = { showResetConfirm = false },
                    modifier = Modifier.heightIn(min = 48.dp)
                ) {
                    Text("Cancel")
                }
            }
        )
    }

    if (showHistorySheet) {
        ProjectHistorySheet(
            projects = savedProjects,
            deleteRepoState = deleteRepoState,
            onCloneConfig = viewModel::cloneProject,
            onDeleteProject = viewModel::deleteProject,
            onDeleteGitHubRepo = viewModel::deleteSavedProjectRepo,
            onExportAllJson = viewModel::exportHistoryJson,
            onExportActiveJson = viewModel::exportCurrentConfigJson,
            onExportProjectJson = viewModel::exportSingleProjectJson,
            onImportJson = { raw -> viewModel.importStudioOrHistoryJson(raw, loadSingleIntoStudio = true) },
            onResetDeleteState = viewModel::resetDeleteRepoState,
            onDismiss = {
                viewModel.resetDeleteRepoState()
                showHistorySheet = false
            }
        )
    }

    activeInfoContent?.let { content ->
        BackHandler { viewModel.dismissInfo() }
        InfoPopupDialog(
            content = content,
            onDismiss = viewModel::dismissInfo
        )
    }

    availableUpdate?.let { update ->
        BackHandler { viewModel.dismissUpdateDialog() }
        AutoUpdateDialog(
            updateInfo = update,
            onDismiss = viewModel::dismissUpdateDialog
        )
    }

    Scaffold(
        modifier = Modifier.fillMaxSize(),
        containerColor = MaterialTheme.colorScheme.background,
        contentWindowInsets = WindowInsets.safeDrawing,
        bottomBar = {
            if (!isShowingBuildProgress) {
                val canAdvance = when (currentStep) {
                    WizardStep.GITHUB_SETUP -> credentials.hasRequiredFields
                    WizardStep.IDENTITY -> config.isIdentityValid
                    WizardStep.STUDIO -> credentials.hasRequiredFields && config.isIdentityValid
                    WizardStep.BUILD -> false
                }

                Surface(
                    color = MaterialTheme.colorScheme.surface,
                    border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .windowInsetsPadding(WindowInsets.navigationBars)
                            .padding(horizontal = 20.dp, vertical = 14.dp),
                        contentAlignment = Alignment.Center
                    ) {
                        Row(
                            modifier = Modifier
                                .widthIn(max = 600.dp)
                                .fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(12.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            if (currentStep != WizardStep.GITHUB_SETUP) {
                                OutlinedButton(
                                    onClick = viewModel::previousStep,
                                    shape = RoundedCornerShape(14.dp),
                                    modifier = Modifier
                                        .then(
                                            if (currentStep == WizardStep.BUILD) Modifier.fillMaxWidth()
                                            else Modifier
                                        )
                                        .heightIn(min = 50.dp)
                                        .testTag("wizard_back_button")
                                ) {
                                    Icon(
                                        imageVector = Icons.AutoMirrored.Outlined.ArrowBack,
                                        contentDescription = null,
                                        modifier = Modifier.size(18.dp)
                                    )
                                    Spacer(modifier = Modifier.width(6.dp))
                                    Text(if (currentStep == WizardStep.BUILD) "Back to Studio" else stringResource(R.string.back))
                                }
                            }

                            if (currentStep != WizardStep.BUILD) {
                                Button(
                                    onClick = { viewModel.nextStep() },
                                    enabled = canAdvance,
                                    shape = RoundedCornerShape(14.dp),
                                    modifier = Modifier
                                        .weight(1f)
                                        .heightIn(min = 50.dp)
                                        .testTag("wizard_next_button")
                                ) {
                                    Text(if (currentStep == WizardStep.STUDIO) "Review & Build" else stringResource(R.string.next))
                                    Spacer(modifier = Modifier.width(6.dp))
                                    Icon(
                                        imageVector = Icons.AutoMirrored.Outlined.ArrowForward,
                                        contentDescription = null,
                                        modifier = Modifier.size(18.dp)
                                    )
                                }
                            }
                        }
                    }
                }
            }
        }
    ) { innerPadding ->
        Box(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding),
            contentAlignment = Alignment.TopCenter
        ) {
            Column(
                modifier = Modifier
                    .widthIn(max = 600.dp)
                    .fillMaxSize()
                    .padding(horizontal = 20.dp, vertical = 16.dp),
                verticalArrangement = Arrangement.spacedBy(16.dp)
            ) {
                // Clean Minimalist Off-White Top Bar
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        Box(
                            modifier = Modifier
                                .size(38.dp)
                                .clip(RoundedCornerShape(12.dp))
                                .background(MaterialTheme.colorScheme.primary),
                            contentAlignment = Alignment.Center
                        ) {
                            Icon(
                                imageVector = Icons.Outlined.Build,
                                contentDescription = stringResource(R.string.app_name),
                                tint = MaterialTheme.colorScheme.onPrimary,
                                modifier = Modifier.size(20.dp)
                            )
                        }
                        Text(
                            text = stringResource(R.string.app_name),
                            style = MaterialTheme.typography.headlineMedium,
                            color = MaterialTheme.colorScheme.onBackground
                        )
                    }

                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        latestUpdate?.let { update ->
                            Surface(
                                shape = RoundedCornerShape(10.dp),
                                color = SurfaceMintTint,
                                border = BorderStroke(1.dp, ForgeEmerald.copy(alpha = 0.4f)),
                                modifier = Modifier
                                    .minimumInteractiveComponentSize()
                                    .clip(RoundedCornerShape(10.dp))
                                    .clickable { viewModel.showUpdateDialog() }
                                    .testTag("self_update_badge")
                            ) {
                                Row(
                                    modifier = Modifier.padding(horizontal = 8.dp, vertical = 5.dp),
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(4.dp)
                                ) {
                                    Icon(
                                        imageVector = Icons.Outlined.SystemUpdate,
                                        contentDescription = "Update available",
                                        tint = ForgeEmerald,
                                        modifier = Modifier.size(14.dp)
                                    )
                                    Text(
                                        text = "v${update.version}",
                                        style = MaterialTheme.typography.labelSmall,
                                        color = ForgeEmerald
                                    )
                                }
                            }
                        }

                        Surface(
                            shape = RoundedCornerShape(10.dp),
                            color = SurfaceIndigoTint
                        ) {
                            Text(
                                text = "v${BuildConfig.VERSION_NAME}",
                                style = MaterialTheme.typography.labelSmall,
                                color = MaterialTheme.colorScheme.primary,
                                modifier = Modifier.padding(horizontal = 10.dp, vertical = 5.dp)
                            )
                        }

                        TextButton(
                            onClick = { showResetConfirm = true },
                            contentPadding = PaddingValues(horizontal = 8.dp),
                            modifier = Modifier
                                .heightIn(min = 48.dp)
                                .testTag("reset_draft_button")
                        ) {
                            Icon(
                                imageVector = Icons.Outlined.RestartAlt,
                                contentDescription = "Reset",
                                modifier = Modifier.size(16.dp)
                            )
                            Spacer(modifier = Modifier.width(4.dp))
                            Text("Reset", style = MaterialTheme.typography.labelMedium)
                        }

                        IconButton(
                            onClick = {
                                viewModel.resetDeleteRepoState()
                                showHistorySheet = true
                            },
                            modifier = Modifier.testTag("history_button")
                        ) {
                            Icon(
                                imageVector = Icons.Outlined.History,
                                contentDescription = "History",
                                tint = MaterialTheme.colorScheme.onSurfaceVariant,
                                modifier = Modifier.size(22.dp)
                            )
                        }
                    }
                }

                if (!(currentStep == WizardStep.BUILD && isShowingBuildProgress)) {
                    pendingBuild?.let { pending ->
                        Surface(
                            shape = RoundedCornerShape(16.dp),
                            color = SurfaceIndigoTint,
                            border = BorderStroke(1.dp, MaterialTheme.colorScheme.primary.copy(alpha = 0.28f)),
                            modifier = Modifier
                                .fillMaxWidth()
                                .testTag("resume_build_banner")
                        ) {
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(start = 14.dp, end = 4.dp, top = 6.dp, bottom = 6.dp),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(8.dp)
                            ) {
                                Text(
                                    text = "Resume Active Build: ${pending.repoName}",
                                    style = MaterialTheme.typography.labelMedium,
                                    color = MaterialTheme.colorScheme.onSurface,
                                    modifier = Modifier.weight(1f)
                                )
                                TextButton(
                                    onClick = viewModel::resumePendingBuild,
                                    modifier = Modifier
                                        .heightIn(min = 48.dp)
                                        .testTag("resume_build_button")
                                ) {
                                    Icon(
                                        imageVector = Icons.Outlined.PlayArrow,
                                        contentDescription = null,
                                        modifier = Modifier.size(16.dp)
                                    )
                                    Spacer(modifier = Modifier.width(4.dp))
                                    Text("Resume")
                                }
                                IconButton(
                                    onClick = viewModel::dismissPendingBuild,
                                    modifier = Modifier.testTag("dismiss_resume_banner_button")
                                ) {
                                    Icon(
                                        imageVector = Icons.Outlined.Close,
                                        contentDescription = "Dismiss",
                                        modifier = Modifier.size(16.dp)
                                    )
                                }
                            }
                        }
                    }
                }

                if (!isShowingBuildProgress) {
                    WizardStepBar(
                        currentStep = currentStep,
                        canAdvanceFromStep1 = credentials.hasRequiredFields,
                        onStepSelected = viewModel::goToStep
                    )
                }

                AnimatedContent(
                    targetState = currentStep,
                    transitionSpec = { fadeIn() togetherWith fadeOut() },
                    modifier = Modifier.weight(1f),
                    label = "wizard_step_content"
                ) { step ->
                    when (step) {
                        WizardStep.GITHUB_SETUP -> Step1GitHubScreen(
                            credentials = credentials,
                            connectionState = connectionState,
                            keystoreGenState = keystoreGenState,
                            onCredentialsChange = viewModel::updateCredentials,
                            onVerifyConnection = viewModel::verifyConnection,
                            onGenerateKeystore = viewModel::generateKeystore,
                            onInfoClick = viewModel::showInfo
                        )
                        WizardStep.IDENTITY -> Step2IdentityScreen(
                            config = config,
                            repoAvailabilityState = repoAvailabilityState,
                            onConfigChange = viewModel::updateConfig,
                            onAppNameChange = viewModel::updateAppName,
                            onPackageNameChange = viewModel::updatePackageName,
                            onRepoNameChange = viewModel::updateRepoName,
                            onCheckRepoAvailability = viewModel::checkRepoAvailability,
                            onInfoClick = viewModel::showInfo
                        )
                        WizardStep.STUDIO -> Step3StudioScreen(
                            config = config,
                            onConfigChange = viewModel::updateConfig,
                            onAppNameChange = viewModel::updateAppName,
                            onIconMonogramChange = viewModel::updateIconMonogram,
                            onApplyStarterPreset = viewModel::applyStarterPreset,
                            onInfoClick = viewModel::showInfo,
                            onCustomInfoClick = viewModel::showCustomInfo
                        )
                        WizardStep.BUILD -> Step4BuildScreen(
                            config = config,
                            credentials = credentials,
                            isShowingPipeline = isShowingBuildProgress,
                            buildProgress = buildProgress,
                            jobLogState = jobLogState,
                            deleteRepoState = deleteRepoState,
                            onStartBuild = viewModel::startBuild,
                            onLoadJobLog = viewModel::loadJobLog,
                            onClearJobLog = viewModel::clearJobLog,
                            onDeleteRepo = viewModel::deleteCurrentBuildRepo,
                            onResetDeleteState = viewModel::resetDeleteRepoState,
                            onBackToSummary = viewModel::closeBuildProgress
                        )
                    }
                }
            }
        }
    }
}
