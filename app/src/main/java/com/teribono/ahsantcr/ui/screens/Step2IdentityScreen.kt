package com.teribono.ahsantcr.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.CheckCircle
import androidx.compose.material.icons.outlined.ErrorOutline
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.unit.dp
import com.teribono.ahsantcr.model.AppProjectConfig
import com.teribono.ahsantcr.model.InfoTopic
import com.teribono.ahsantcr.model.RepoAvailabilityState
import com.teribono.ahsantcr.ui.components.FieldLabelWithInfo
import com.teribono.ahsantcr.ui.components.ForgeCard
import com.teribono.ahsantcr.ui.components.ForgeTextField
import com.teribono.ahsantcr.ui.theme.ForgeEmerald
import com.teribono.ahsantcr.ui.theme.SurfaceMintTint
import com.teribono.ahsantcr.ui.theme.SurfaceRoseTint

@Composable
fun Step2IdentityScreen(
    config: AppProjectConfig,
    repoAvailabilityState: RepoAvailabilityState,
    onAppNameChange: (String) -> Unit,
    onPackageNameChange: (String) -> Unit,
    onRepoNameChange: (String) -> Unit,
    onCheckRepoAvailability: () -> Unit,
    onPrivateRepoChange: (Boolean) -> Unit,
    onInfoClick: (InfoTopic) -> Unit,
    modifier: Modifier = Modifier
) {
    Column(
        modifier = modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState()),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        ForgeCard {
            Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                FieldLabelWithInfo(label = "App Name")
                ForgeTextField(
                    value = config.appName,
                    onValueChange = onAppNameChange,
                    placeholder = "PulseNotes",
                    testTag = "app_name_input"
                )
            }

            Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                FieldLabelWithInfo(
                    label = "Package Name",
                    infoTopic = InfoTopic.PACKAGE_NAME,
                    onInfoClick = onInfoClick
                )
                ForgeTextField(
                    value = config.packageName,
                    onValueChange = onPackageNameChange,
                    placeholder = "com.app.pulsenotes",
                    testTag = "package_name_input",
                    isMonospace = true
                )
            }

            Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Text(
                        text = "Repo Name",
                        style = MaterialTheme.typography.titleSmall,
                        color = MaterialTheme.colorScheme.onSurface
                    )
                    TextButton(
                        onClick = onCheckRepoAvailability,
                        enabled = repoAvailabilityState != RepoAvailabilityState.Checking && config.repoName.isNotBlank(),
                        modifier = Modifier
                            .heightIn(min = 48.dp)
                            .testTag("check_repo_availability_button")
                    ) {
                        if (repoAvailabilityState == RepoAvailabilityState.Checking) {
                            CircularProgressIndicator(
                                modifier = Modifier.size(14.dp),
                                strokeWidth = 2.dp
                            )
                            Spacer(modifier = Modifier.width(6.dp))
                            Text("Checking")
                        } else {
                            Text("Check Availability")
                        }
                    }
                }
                ForgeTextField(
                    value = config.repoName,
                    onValueChange = onRepoNameChange,
                    placeholder = "pulsenotes-android",
                    testTag = "repo_name_input",
                    isMonospace = true
                )

                when (repoAvailabilityState) {
                    is RepoAvailabilityState.Available -> {
                        Surface(
                            shape = RoundedCornerShape(12.dp),
                            color = SurfaceMintTint,
                            border = BorderStroke(1.dp, ForgeEmerald.copy(alpha = 0.35f)),
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(top = 4.dp)
                                .testTag("repo_availability_available")
                        ) {
                            Row(
                                modifier = Modifier.padding(horizontal = 12.dp, vertical = 8.dp),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(8.dp)
                            ) {
                                Icon(
                                    imageVector = Icons.Outlined.CheckCircle,
                                    contentDescription = null,
                                    tint = ForgeEmerald,
                                    modifier = Modifier.size(16.dp)
                                )
                                Text(
                                    text = repoAvailabilityState.message,
                                    style = MaterialTheme.typography.labelMedium,
                                    color = MaterialTheme.colorScheme.onSurface
                                )
                            }
                        }
                    }
                    is RepoAvailabilityState.Taken -> {
                        Surface(
                            shape = RoundedCornerShape(12.dp),
                            color = SurfaceRoseTint,
                            border = BorderStroke(1.dp, MaterialTheme.colorScheme.error.copy(alpha = 0.35f)),
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(top = 4.dp)
                                .testTag("repo_availability_taken")
                        ) {
                            Row(
                                modifier = Modifier.padding(horizontal = 12.dp, vertical = 8.dp),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(8.dp)
                            ) {
                                Icon(
                                    imageVector = Icons.Outlined.ErrorOutline,
                                    contentDescription = null,
                                    tint = MaterialTheme.colorScheme.error,
                                    modifier = Modifier.size(16.dp)
                                )
                                Text(
                                    text = repoAvailabilityState.message,
                                    style = MaterialTheme.typography.labelMedium,
                                    color = MaterialTheme.colorScheme.error
                                )
                            }
                        }
                    }
                    is RepoAvailabilityState.Error -> {
                        Surface(
                            shape = RoundedCornerShape(12.dp),
                            color = SurfaceRoseTint,
                            border = BorderStroke(1.dp, MaterialTheme.colorScheme.error.copy(alpha = 0.35f)),
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(top = 4.dp)
                                .testTag("repo_availability_error")
                        ) {
                            Row(
                                modifier = Modifier.padding(horizontal = 12.dp, vertical = 8.dp),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(8.dp)
                            ) {
                                Icon(
                                    imageVector = Icons.Outlined.ErrorOutline,
                                    contentDescription = null,
                                    tint = MaterialTheme.colorScheme.error,
                                    modifier = Modifier.size(16.dp)
                                )
                                Text(
                                    text = repoAvailabilityState.message,
                                    style = MaterialTheme.typography.labelMedium,
                                    color = MaterialTheme.colorScheme.error
                                )
                            }
                        }
                    }
                    else -> Unit
                }
            }
        }

        ForgeCard {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .heightIn(min = 48.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Text(
                    text = "Private Repo",
                    style = MaterialTheme.typography.titleSmall,
                    color = MaterialTheme.colorScheme.onSurface
                )
                Switch(
                    checked = config.isPrivateRepo,
                    onCheckedChange = onPrivateRepoChange,
                    modifier = Modifier.testTag("private_repo_switch")
                )
            }
        }
    }
}
