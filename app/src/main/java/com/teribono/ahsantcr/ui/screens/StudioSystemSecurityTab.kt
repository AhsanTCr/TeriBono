package com.teribono.ahsantcr.ui.screens

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.expandVertically
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.shrinkVertically
import androidx.compose.foundation.layout.*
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

@Composable
internal fun StudioSystemSecurityTab(
    config: AppProjectConfig,
    onConfigChange: ((AppProjectConfig) -> AppProjectConfig) -> Unit,
    onInfoClick: (InfoTopic) -> Unit
) {
    Column(verticalArrangement = Arrangement.spacedBy(14.dp)) {
        // Ecosystem Modules
        ForgeCard {
            Text("System Modules", style = MaterialTheme.typography.titleMedium)

            InfoSwitchRow(
                label = "3-Page Onboarding",
                checked = config.enableOnboarding,
                topic = InfoTopic.ONBOARDING,
                testTag = "onboarding_switch",
                onInfoClick = onInfoClick
            ) { v -> onConfigChange { it.copy(enableOnboarding = v) } }

            InfoSwitchRow(
                label = "Auto-Updater",
                checked = config.enableAutoUpdater,
                topic = InfoTopic.AUTO_UPDATER,
                testTag = "auto_updater_switch",
                onInfoClick = onInfoClick
            ) { enabled ->
                onConfigChange {
                    it.copy(
                        enableAutoUpdater = enabled,
                        enableForceUpdate = if (enabled) it.enableForceUpdate else false
                    )
                }
            }

            AnimatedVisibility(
                visible = config.enableAutoUpdater,
                enter = expandVertically() + fadeIn(),
                exit = shrinkVertically() + fadeOut()
            ) {
                Column(
                    modifier = Modifier.padding(start = 8.dp),
                    verticalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    SwitchRow("Force Update", config.enableForceUpdate, "force_update_switch") { v ->
                        onConfigChange { it.copy(enableForceUpdate = v) }
                    }
                    ForgeTextField(
                        value = config.updateDialogTitle,
                        onValueChange = { v -> onConfigChange { it.copy(updateDialogTitle = v.take(48)) } },
                        placeholder = "Update Available",
                        testTag = "update_dialog_title_input"
                    )
                }
            }

            InfoSwitchRow(
                label = "Offline Banner",
                checked = config.enableOfflineBanner,
                topic = InfoTopic.OFFLINE_BANNER,
                testTag = "offline_banner_switch",
                onInfoClick = onInfoClick
            ) { v -> onConfigChange { it.copy(enableOfflineBanner = v) } }
        }

        // Security & Admin PINs
        ForgeCard {
            Text("Security & Owner", style = MaterialTheme.typography.titleMedium)

            FieldLabelWithInfo("Owner Studio PIN", InfoTopic.OWNER_ADMIN_PIN, onInfoClick)
            ForgeTextField(
                value = config.ownerAdminPin,
                onValueChange = { v ->
                    onConfigChange { it.copy(ownerAdminPin = v.filter(Char::isDigit).take(4)) }
                },
                placeholder = "1234",
                testTag = "owner_admin_pin_input",
                isMonospace = true
            )

            HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant)

            FieldLabelWithInfo("App Launch PIN", InfoTopic.APP_LOCK_PIN, onInfoClick)
            ForgeTextField(
                value = config.appLockPin,
                onValueChange = { v ->
                    onConfigChange { it.copy(appLockPin = v.filter(Char::isDigit).take(4)) }
                },
                placeholder = "Optional 4-digit PIN",
                testTag = "app_lock_pin_input",
                isSecret = true,
                isMonospace = true
            )
        }

        // Monetization & Remote Config
        ForgeCard {
            FieldLabelWithInfo("Promo Banner", InfoTopic.PROMO_BANNER, onInfoClick)
            ForgeTextField(
                value = config.promoBannerImage,
                onValueChange = { v -> onConfigChange { it.copy(promoBannerImage = v.trim()) } },
                placeholder = "Image URL (https://...)",
                testTag = "promo_banner_image_input",
                isMonospace = true
            )
            ForgeTextField(
                value = config.promoBannerLink,
                onValueChange = { v -> onConfigChange { it.copy(promoBannerLink = v.trim()) } },
                placeholder = "Click Link (https://...)",
                testTag = "promo_banner_link_input",
                isMonospace = true
            )

            HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant)

            FieldLabelWithInfo("Remote Config URL", InfoTopic.REMOTE_CONFIG_URL, onInfoClick)
            ForgeTextField(
                value = config.remoteConfigUrl,
                onValueChange = { v -> onConfigChange { it.copy(remoteConfigUrl = v.trim()) } },
                placeholder = "https://example.com/notice.json",
                testTag = "remote_config_url_input",
                isMonospace = true
            )
        }
    }
}

@Composable
private fun InfoSwitchRow(
    label: String,
    checked: Boolean,
    topic: InfoTopic,
    testTag: String,
    onInfoClick: (InfoTopic) -> Unit,
    onCheckedChange: (Boolean) -> Unit
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .heightIn(min = 48.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Text(
            text = label,
            style = MaterialTheme.typography.titleSmall,
            color = MaterialTheme.colorScheme.onSurface
        )
        IconButton(
            onClick = { onInfoClick(topic) },
            modifier = Modifier.testTag("info_${topic.name.lowercase()}")
        ) {
            Icon(
                imageVector = Icons.Outlined.Info,
                contentDescription = "$label info",
                tint = MaterialTheme.colorScheme.onSurfaceVariant,
                modifier = Modifier.size(18.dp)
            )
        }
        Spacer(modifier = Modifier.weight(1f))
        Switch(
            checked = checked,
            onCheckedChange = onCheckedChange,
            modifier = Modifier.testTag(testTag)
        )
    }
}
