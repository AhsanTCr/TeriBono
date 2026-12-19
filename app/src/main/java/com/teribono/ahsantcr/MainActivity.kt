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
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.outlined.ArrowBack
import androidx.compose.material.icons.automirrored.outlined.ArrowForward
import androidx.compose.material.icons.outlined.Build
import androidx.compose.material.icons.outlined.Close
import androidx.compose.material.icons.outlined.History
import androidx.compose.material.icons.outlined.PlayArrow
import androidx.compose.material.icons.outlined.RocketLaunch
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
import com.teribono.ahsantcr.ui.screens.BuildProgressScreen
import com.teribono.ahsantcr.ui.screens.Step1GitHubScreen
import com.teribono.ahsantcr.ui.screens.Step2IdentityScreen
import com.teribono.ahsantcr.ui.screens.Step3ThemeStudioScreen
import com.teribono.ahsantcr.ui.screens.Step4ModulesBuildScreen
import com.teribono.ahsantcr.ui.screens.Step4ScreensStudioScreen
import com.teribono.ahsantcr.ui.theme.SurfaceIndigoTint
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
    val activeInfoTopic by viewModel.activeInfoTopic.collectAsStateWithLifecycle()
    val availableUpdate by viewModel.availableUpdate.collectAsStateWithLifecycle()

    var showHistorySheet by remember { mutableStateOf(false) }

    if (!isShowingBuildProgress && currentStep != WizardStep.GITHUB_SETUP) {
        BackHandler {
            viewModel.previousStep()
        }
    }

    if (showHistorySheet) {
        ProjectHistorySheet(
            projects = savedProjects,
            deleteRepoState = deleteRepoState,
            onCloneConfig = viewModel::cloneProject,
            onDeleteProject = viewModel::deleteProject,
            onDeleteGitHubRepo = viewModel::deleteSavedProjectRepo,
            onExportJson = viewModel::exportHistoryJson,
            onImportJson = viewModel::importHistoryJson,
            onResetDeleteState = viewModel::resetDeleteRepoState,
            onDismiss = {
                viewModel.resetDeleteRepoState()
                showHistorySheet = false
            }
        )
    }

    activeInfoTopic?.let { topic ->
        InfoPopupDialog(
            topic = topic,
            onDismiss = viewModel::dismissInfo
        )
    }

    availableUpdate?.let { update ->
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
                    WizardStep.THEME_STUDIO -> true
                    WizardStep.SCREENS_STUDIO -> config.screens.isNotEmpty()
                    WizardStep.MODULES_BUILD -> credentials.hasRequiredFields && config.isIdentityValid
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
                                        .heightIn(min = 50.dp)
                                        .testTag("wizard_back_button")
                                ) {
                                    Icon(
                                        imageVector = Icons.AutoMirrored.Outlined.ArrowBack,
                                        contentDescription = null,
                                        modifier = Modifier.size(18.dp)
                                    )
                                    Spacer(modifier = Modifier.width(6.dp))
                                    Text(stringResource(R.string.back))
                                }
                            }

                            Button(
                                onClick = {
                                    if (currentStep == WizardStep.MODULES_BUILD) {
                                        viewModel.startBuild()
                                    } else {
                                        viewModel.nextStep()
                                    }
                                },
                                enabled = canAdvance,
                                shape = RoundedCornerShape(14.dp),
                                modifier = Modifier
                                    .weight(1f)
                                    .heightIn(min = 50.dp)
                                    .testTag(
                                        if (currentStep == WizardStep.MODULES_BUILD) "build_apk_button"
                                        else "wizard_next_button"
                                    )
                            ) {
                                if (currentStep == WizardStep.MODULES_BUILD) {
                                    Icon(
                                        imageVector = Icons.Outlined.RocketLaunch,
                                        contentDescription = null,
                                        modifier = Modifier.size(18.dp)
                                    )
                                    Spacer(modifier = Modifier.width(8.dp))
                                    Text(stringResource(R.string.build_apk))
                                } else {
                                    Text(stringResource(R.string.next))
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
                        horizontalArrangement = Arrangement.spacedBy(4.dp)
                    ) {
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

                if (isShowingBuildProgress) {
                    BuildProgressScreen(
                        state = buildProgress,
                        jobLogState = jobLogState,
                        deleteRepoState = deleteRepoState,
                        onRetry = viewModel::startBuild,
                        onLoadJobLog = viewModel::loadJobLog,
                        onClearJobLog = viewModel::clearJobLog,
                        onDeleteRepo = viewModel::deleteCurrentBuildRepo,
                        onResetDeleteState = viewModel::resetDeleteRepoState,
                        onBack = viewModel::closeBuildProgress,
                        modifier = Modifier.weight(1f)
                    )
                } else {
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
                                    text = "Build active: ${pending.repoName}",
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

                    WizardStepBar(
                        currentStep = currentStep,
                        canAdvanceFromStep1 = credentials.hasRequiredFields,
                        onStepSelected = viewModel::goToStep
                    )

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
                                onAppNameChange = viewModel::updateAppName,
                                onPackageNameChange = viewModel::updatePackageName,
                                onRepoNameChange = viewModel::updateRepoName,
                                onCheckRepoAvailability = viewModel::checkRepoAvailability,
                                onPrivateRepoChange = viewModel::updatePrivateRepo,
                                onInfoClick = viewModel::showInfo
                            )
                            WizardStep.THEME_STUDIO -> Step3ThemeStudioScreen(
                                config = config,
                                onPrimaryColorChange = viewModel::updatePrimaryColor,
                                onAccentColorChange = viewModel::updateAccentColor,
                                onIconBgColorChange = viewModel::updateIconBgColor,
                                onIconTypeChange = viewModel::updateIconType,
                                onIconMonogramChange = viewModel::updateIconMonogram,
                                onIconSymbolChange = viewModel::updateIconSymbol,
                                onIconForegroundChange = viewModel::updateIconForeground,
                                onNavigationStyleChange = viewModel::updateNavigationStyle,
                                onInfoClick = viewModel::showInfo
                            )
                            WizardStep.SCREENS_STUDIO -> Step4ScreensStudioScreen(
                                screens = config.screens,
                                onAddScreen = viewModel::addScreen,
                                onRemoveScreen = viewModel::removeScreen,
                                onMoveUp = viewModel::moveScreenUp,
                                onMoveDown = viewModel::moveScreenDown,
                                onUpdateScreen = viewModel::updateScreen,
                                onInfoClick = viewModel::showInfo
                            )
                            WizardStep.MODULES_BUILD -> Step4ModulesBuildScreen(
                                config = config,
                                onVersionNameChange = viewModel::updateVersionName,
                                onUpdateDialogTitleChange = viewModel::updateUpdateDialogTitle,
                                onEnableWebViewChange = viewModel::updateEnableWebView,
                                onAppUrlChange = viewModel::updateAppUrl,
                                onAutoUpdaterChange = viewModel::updateAutoUpdater,
                                onForceUpdateChange = viewModel::updateForceUpdate,
                                onOfflineBannerChange = viewModel::updateOfflineBanner,
                                onInfoClick = viewModel::showInfo
                            )
                        }
                    }
                }
            }
        }
    }
}
