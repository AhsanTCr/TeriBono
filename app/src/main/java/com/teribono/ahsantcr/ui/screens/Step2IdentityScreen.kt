package com.teribono.ahsantcr.ui.screens

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.unit.dp
import com.teribono.ahsantcr.model.AppProjectConfig
import com.teribono.ahsantcr.model.InfoTopic
import com.teribono.ahsantcr.ui.components.FieldLabelWithInfo
import com.teribono.ahsantcr.ui.components.ForgeCard
import com.teribono.ahsantcr.ui.components.ForgeTextField

@Composable
fun Step2IdentityScreen(
    config: AppProjectConfig,
    onAppNameChange: (String) -> Unit,
    onPackageNameChange: (String) -> Unit,
    onRepoNameChange: (String) -> Unit,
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
                FieldLabelWithInfo(label = "Repo Name")
                ForgeTextField(
                    value = config.repoName,
                    onValueChange = onRepoNameChange,
                    placeholder = "pulsenotes-android",
                    testTag = "repo_name_input",
                    isMonospace = true
                )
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
