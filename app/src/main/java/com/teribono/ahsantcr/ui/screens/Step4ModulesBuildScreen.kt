package com.teribono.ahsantcr.ui.screens

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.expandVertically
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.shrinkVertically
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.Info
import androidx.compose.material3.*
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
import com.teribono.ahsantcr.ui.theme.JetBrainsMonoFamily
import com.teribono.ahsantcr.ui.theme.SurfaceSoftTint

@Composable
fun Step4ModulesBuildScreen(
    config: AppProjectConfig,
    onVersionNameChange: (String) -> Unit,
    onUpdateDialogTitleChange: (String) -> Unit,
    onEnableWebViewChange: (Boolean) -> Unit,
    onAppUrlChange: (String) -> Unit,
    onAutoUpdaterChange: (Boolean) -> Unit,
    onForceUpdateChange: (Boolean) -> Unit,
    onOfflineBannerChange: (Boolean) -> Unit,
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
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                Column(
                    modifier = Modifier.weight(0.9f),
                    verticalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    FieldLabelWithInfo(label = "Version")
                    ForgeTextField(
                        value = config.versionName,
                        onValueChange = onVersionNameChange,
                        placeholder = "1.0.0",
                        testTag = "version_name_input",
                        isMonospace = true
                    )
                }
                Column(
                    modifier = Modifier.weight(1.4f),
                    verticalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    FieldLabelWithInfo(label = "Update Title")
                    ForgeTextField(
                        value = config.updateDialogTitle,
                        onValueChange = onUpdateDialogTitleChange,
                        placeholder = "Update Available",
                        testTag = "update_dialog_title_input"
                    )
                }
            }
        }

        ForgeCard {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .heightIn(min = 48.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = "WebView URL",
                    style = MaterialTheme.typography.titleMedium,
                    color = MaterialTheme.colorScheme.onSurface
                )
                IconButton(
                    onClick = { onInfoClick(InfoTopic.APP_URL) },
                    modifier = Modifier.testTag("info_app_url")
                ) {
                    Icon(
                        imageVector = Icons.Outlined.Info,
                        contentDescription = "WebView URL info",
                        tint = MaterialTheme.colorScheme.onSurfaceVariant,
                        modifier = Modifier.size(18.dp)
                    )
                }
                Spacer(modifier = Modifier.weight(1f))
                Switch(
                    checked = config.enableWebView,
                    onCheckedChange = onEnableWebViewChange,
                    modifier = Modifier.testTag("webview_switch")
                )
            }

            AnimatedVisibility(
                visible = config.enableWebView,
                enter = expandVertically() + fadeIn(),
                exit = shrinkVertically() + fadeOut()
            ) {
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant)
                    ForgeTextField(
                        value = config.appUrl,
                        onValueChange = onAppUrlChange,
                        placeholder = "https://example.com",
                        testTag = "app_url_input",
                        isMonospace = true
                    )
                }
            }
        }

        ForgeCard {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .heightIn(min = 48.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = "Auto-Updater",
                    style = MaterialTheme.typography.titleMedium,
                    color = MaterialTheme.colorScheme.onSurface
                )
                IconButton(
                    onClick = { onInfoClick(InfoTopic.AUTO_UPDATER) },
                    modifier = Modifier.testTag("info_auto_updater")
                ) {
                    Icon(
                        imageVector = Icons.Outlined.Info,
                        contentDescription = "Auto-Updater info",
                        tint = MaterialTheme.colorScheme.onSurfaceVariant,
                        modifier = Modifier.size(18.dp)
                    )
                }
                Spacer(modifier = Modifier.weight(1f))
                Switch(
                    checked = config.enableAutoUpdater,
                    onCheckedChange = onAutoUpdaterChange,
                    modifier = Modifier.testTag("auto_updater_switch")
                )
            }

            AnimatedVisibility(
                visible = config.enableAutoUpdater,
                enter = expandVertically() + fadeIn(),
                exit = shrinkVertically() + fadeOut()
            ) {
                Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                    HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant)
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .heightIn(min = 48.dp)
                            .padding(start = 8.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Text(
                            text = "Force Update",
                            style = MaterialTheme.typography.titleSmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                        Switch(
                            checked = config.enableForceUpdate,
                            onCheckedChange = onForceUpdateChange,
                            modifier = Modifier.testTag("force_update_switch")
                        )
                    }
                }
            }
        }

        ForgeCard {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .heightIn(min = 48.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = "Offline Banner",
                    style = MaterialTheme.typography.titleMedium,
                    color = MaterialTheme.colorScheme.onSurface
                )
                IconButton(
                    onClick = { onInfoClick(InfoTopic.OFFLINE_BANNER) },
                    modifier = Modifier.testTag("info_offline_banner")
                ) {
                    Icon(
                        imageVector = Icons.Outlined.Info,
                        contentDescription = "Offline Banner info",
                        tint = MaterialTheme.colorScheme.onSurfaceVariant,
                        modifier = Modifier.size(18.dp)
                    )
                }
                Spacer(modifier = Modifier.weight(1f))
                Switch(
                    checked = config.enableOfflineBanner,
                    onCheckedChange = onOfflineBannerChange,
                    modifier = Modifier.testTag("offline_banner_switch")
                )
            }
        }

        ForgeCard(containerColor = SurfaceSoftTint) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = "${config.appName.ifBlank { "MyApp" }} v${config.versionName.ifBlank { "1.0.0" }}",
                    style = MaterialTheme.typography.titleSmall,
                    color = MaterialTheme.colorScheme.onSurface
                )
                Text(
                    text = config.navigationStyle.label,
                    style = MaterialTheme.typography.labelMedium,
                    color = MaterialTheme.colorScheme.primary
                )
            }
            Text(
                text = config.packageName,
                style = MaterialTheme.typography.labelSmall.copy(fontFamily = JetBrainsMonoFamily),
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
        }
    }
}
