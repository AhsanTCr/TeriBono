package com.teribono.ahsantcr.ui.screens

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.expandVertically
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.shrinkVertically
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.Info
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.teribono.ahsantcr.model.AppMode
import com.teribono.ahsantcr.model.AppModeCategory
import com.teribono.ahsantcr.model.AppProjectConfig
import com.teribono.ahsantcr.model.InfoDialogContent
import com.teribono.ahsantcr.model.InfoTopic
import com.teribono.ahsantcr.ui.components.FieldLabelWithInfo
import com.teribono.ahsantcr.ui.components.ForgeCard
import com.teribono.ahsantcr.ui.components.ForgeTextField
import com.teribono.ahsantcr.ui.theme.JetBrainsMonoFamily
import com.teribono.ahsantcr.ui.theme.SurfaceIndigoTint
import com.teribono.ahsantcr.ui.theme.SurfaceSoftTint

@Composable
fun Step4ModulesBuildScreen(
    config: AppProjectConfig,
    onConfigChange: ((AppProjectConfig) -> AppProjectConfig) -> Unit,
    onInfoClick: (InfoTopic) -> Unit,
    onCustomInfoClick: (InfoDialogContent) -> Unit,
    modifier: Modifier = Modifier
) {
    Column(
        modifier = modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState()),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        // Categorized 20-Mode 2-Column Picker
        ForgeCard {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = "App Mode",
                    style = MaterialTheme.typography.titleMedium,
                    color = MaterialTheme.colorScheme.onSurface
                )
                Surface(
                    shape = RoundedCornerShape(10.dp),
                    color = SurfaceIndigoTint
                ) {
                    Text(
                        text = config.appMode.label,
                        style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.SemiBold),
                        color = MaterialTheme.colorScheme.primary,
                        modifier = Modifier.padding(horizontal = 10.dp, vertical = 5.dp)
                    )
                }
            }

            AppModeCategory.entries.forEach { category ->
                val modes = AppMode.entries.filter { it.category == category }
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    Text(
                        text = category.title,
                        style = MaterialTheme.typography.labelMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                    modes.chunked(2).forEach { pair ->
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            pair.forEach { mode ->
                                ModeSelectCard(
                                    mode = mode,
                                    selected = config.appMode == mode,
                                    onSelect = { onConfigChange { it.copy(appMode = mode) } },
                                    onInfoClick = {
                                        onCustomInfoClick(
                                            InfoDialogContent(
                                                title = mode.label,
                                                message = mode.description
                                            )
                                        )
                                    },
                                    modifier = Modifier.weight(1f)
                                )
                            }
                            if (pair.size == 1) {
                                Spacer(modifier = Modifier.weight(1f))
                            }
                        }
                    }
                }
            }
        }

        // Contextual Mode Controls
        ContextualModeControlsCard(
            config = config,
            onConfigChange = onConfigChange,
            onInfoClick = onInfoClick
        )

        // Universal Layout & Ecosystem Modules
        ForgeCard {
            Text(
                text = "Layout & System",
                style = MaterialTheme.typography.titleMedium,
                color = MaterialTheme.colorScheme.onSurface
            )

            FieldLabelWithInfo(
                label = "Card Radius",
                infoTopic = InfoTopic.CARD_RADIUS,
                onInfoClick = onInfoClick
            )
            IntOptionRow(
                options = listOf(8, 16, 24),
                selected = config.cardCornerDp,
                labelFor = { "${it}dp" },
                testTagPrefix = "card_radius",
                onSelect = { dp -> onConfigChange { it.copy(cardCornerDp = dp) } }
            )

            HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant)

            SwitchRow("Search Bar", config.showSearchBar, "search_bar_switch") { checked ->
                onConfigChange { it.copy(showSearchBar = checked) }
            }

            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .heightIn(min = 48.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = "3-Page Onboarding",
                    style = MaterialTheme.typography.titleSmall,
                    color = MaterialTheme.colorScheme.onSurface
                )
                IconButton(
                    onClick = { onInfoClick(InfoTopic.ONBOARDING) },
                    modifier = Modifier.testTag("info_onboarding")
                ) {
                    Icon(
                        imageVector = Icons.Outlined.Info,
                        contentDescription = "Onboarding info",
                        tint = MaterialTheme.colorScheme.onSurfaceVariant,
                        modifier = Modifier.size(18.dp)
                    )
                }
                Spacer(modifier = Modifier.weight(1f))
                Switch(
                    checked = config.enableOnboarding,
                    onCheckedChange = { checked -> onConfigChange { it.copy(enableOnboarding = checked) } },
                    modifier = Modifier.testTag("onboarding_switch")
                )
            }

            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .heightIn(min = 48.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = "Auto-Updater",
                    style = MaterialTheme.typography.titleSmall,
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
                    onCheckedChange = { enabled ->
                        onConfigChange {
                            it.copy(
                                enableAutoUpdater = enabled,
                                enableForceUpdate = if (enabled) it.enableForceUpdate else false
                            )
                        }
                    },
                    modifier = Modifier.testTag("auto_updater_switch")
                )
            }

            AnimatedVisibility(
                visible = config.enableAutoUpdater,
                enter = expandVertically() + fadeIn(),
                exit = shrinkVertically() + fadeOut()
            ) {
                Column(
                    modifier = Modifier.padding(start = 8.dp),
                    verticalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    SwitchRow("Force Update", config.enableForceUpdate, "force_update_switch") { checked ->
                        onConfigChange { it.copy(enableForceUpdate = checked) }
                    }
                    Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                        Text(
                            text = "Update Title",
                            style = MaterialTheme.typography.labelMedium,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                        ForgeTextField(
                            value = config.updateDialogTitle,
                            onValueChange = { v -> onConfigChange { it.copy(updateDialogTitle = v.take(48)) } },
                            placeholder = "Update Available",
                            testTag = "update_dialog_title_input"
                        )
                    }
                }
            }

            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .heightIn(min = 48.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = "Offline Banner",
                    style = MaterialTheme.typography.titleSmall,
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
                    onCheckedChange = { checked -> onConfigChange { it.copy(enableOfflineBanner = checked) } },
                    modifier = Modifier.testTag("offline_banner_switch")
                )
            }

            HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant)

            Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                FieldLabelWithInfo(
                    label = "Remote Notice URL",
                    infoTopic = InfoTopic.REMOTE_CONFIG_URL,
                    onInfoClick = onInfoClick
                )
                ForgeTextField(
                    value = config.remoteConfigUrl,
                    onValueChange = { v -> onConfigChange { it.copy(remoteConfigUrl = v.trim()) } },
                    placeholder = "https://example.com/notice.json",
                    testTag = "remote_config_url_input",
                    isMonospace = true
                )
            }
        }

        // Compact Ready Summary
        ForgeCard(containerColor = SurfaceSoftTint) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = "${config.appName.ifBlank { "MyApp" }} v${config.versionName.ifBlank { "1.0.0" }}",
                    style = MaterialTheme.typography.titleSmall,
                    color = MaterialTheme.colorScheme.onSurface,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                    modifier = Modifier.weight(1f)
                )
                Text(
                    text = "${config.appMode.label} • ${config.uiSkin.label}",
                    style = MaterialTheme.typography.labelSmall,
                    color = MaterialTheme.colorScheme.primary
                )
            }
            Text(
                text = config.packageName,
                style = MaterialTheme.typography.labelSmall.copy(fontFamily = JetBrainsMonoFamily),
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
        }

        Spacer(modifier = Modifier.height(8.dp))
    }
}

@Composable
private fun ModeSelectCard(
    mode: AppMode,
    selected: Boolean,
    onSelect: () -> Unit,
    onInfoClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    Surface(
        shape = RoundedCornerShape(16.dp),
        color = if (selected) SurfaceIndigoTint else SurfaceSoftTint,
        border = BorderStroke(
            width = if (selected) 1.5.dp else 1.dp,
            color = if (selected) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.outlineVariant
        ),
        modifier = modifier
            .heightIn(min = 54.dp)
            .clip(RoundedCornerShape(16.dp))
            .clickable(onClick = onSelect)
            .testTag("mode_card_${mode.name.lowercase()}")
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(start = 12.dp, end = 2.dp, top = 4.dp, bottom = 4.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Icon(
                imageVector = mode.toRoundedIcon(),
                contentDescription = mode.label,
                tint = if (selected) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.onSurfaceVariant,
                modifier = Modifier.size(18.dp)
            )
            Spacer(modifier = Modifier.width(8.dp))
            Text(
                text = mode.label,
                style = MaterialTheme.typography.labelLarge.copy(
                    fontWeight = if (selected) FontWeight.SemiBold else FontWeight.Medium
                ),
                color = if (selected) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.onSurface,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
                modifier = Modifier.weight(1f)
            )
            IconButton(
                onClick = onInfoClick,
                modifier = Modifier.testTag("info_mode_${mode.name.lowercase()}")
            ) {
                Icon(
                    imageVector = Icons.Outlined.Info,
                    contentDescription = "${mode.label} info",
                    tint = MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.72f),
                    modifier = Modifier.size(16.dp)
                )
            }
        }
    }
}
