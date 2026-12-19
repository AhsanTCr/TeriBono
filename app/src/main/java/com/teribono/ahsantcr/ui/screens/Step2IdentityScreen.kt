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
import androidx.compose.material.icons.outlined.Badge
import androidx.compose.material.icons.outlined.CheckCircle
import androidx.compose.material.icons.outlined.ErrorOutline
import androidx.compose.material.icons.outlined.ExpandLess
import androidx.compose.material.icons.outlined.ExpandMore
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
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
import com.teribono.ahsantcr.ui.theme.SurfaceSoftTint

@Composable
fun Step2IdentityScreen(
    config: AppProjectConfig,
    repoAvailabilityState: RepoAvailabilityState,
    onConfigChange: ((AppProjectConfig) -> AppProjectConfig) -> Unit,
    onAppNameChange: (String) -> Unit,
    onPackageNameChange: (String) -> Unit,
    onRepoNameChange: (String) -> Unit,
    onCheckRepoAvailability: () -> Unit,
    onInfoClick: (InfoTopic) -> Unit,
    modifier: Modifier = Modifier
) {
    val hasBrandDetails = remember(config.brandTagline, config.developerName, config.contactEmail, config.socialUrl, config.privacyUrl) {
        config.brandTagline.isNotBlank() ||
            config.developerName.isNotBlank() ||
            config.contactEmail.isNotBlank() ||
            config.socialUrl.isNotBlank() ||
            config.privacyUrl.isNotBlank()
    }
    var brandExpanded by remember { mutableStateOf(hasBrandDetails) }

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
                    modifier = Modifier.weight(1.5f),
                    verticalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    FieldLabelWithInfo(label = "App Name")
                    ForgeTextField(
                        value = config.appName,
                        onValueChange = onAppNameChange,
                        placeholder = "PulseNotes",
                        testTag = "app_name_input"
                    )
                }
                Column(
                    modifier = Modifier.weight(0.85f),
                    verticalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    FieldLabelWithInfo(label = "Version")
                    ForgeTextField(
                        value = config.versionName,
                        onValueChange = { v ->
                            onConfigChange { it.copy(versionName = v.replace(" ", "").take(20)) }
                        },
                        placeholder = "1.0.0",
                        testTag = "version_name_input",
                        isMonospace = true
                    )
                }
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

                RepoAvailabilityBanner(repoAvailabilityState)
            }

            HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant)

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
                    onCheckedChange = { enabled -> onConfigChange { it.copy(isPrivateRepo = enabled) } },
                    modifier = Modifier.testTag("private_repo_switch")
                )
            }
        }

        // Expandable Brand Identity Card
        Surface(
            modifier = Modifier.fillMaxWidth(),
            shape = RoundedCornerShape(20.dp),
            color = if (brandExpanded) MaterialTheme.colorScheme.surface else SurfaceSoftTint,
            border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant)
        ) {
            Column(modifier = Modifier.fillMaxWidth()) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .heightIn(min = 56.dp)
                        .clip(RoundedCornerShape(20.dp))
                        .clickable { brandExpanded = !brandExpanded }
                        .padding(horizontal = 20.dp, vertical = 10.dp)
                        .testTag("brand_identity_header"),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Icon(
                        imageVector = Icons.Outlined.Badge,
                        contentDescription = null,
                        tint = MaterialTheme.colorScheme.primary,
                        modifier = Modifier.size(20.dp)
                    )
                    Spacer(modifier = Modifier.width(10.dp))
                    Text(
                        text = "Brand Identity",
                        style = MaterialTheme.typography.titleSmall,
                        color = MaterialTheme.colorScheme.onSurface
                    )
                    Spacer(modifier = Modifier.weight(1f))
                    Icon(
                        imageVector = if (brandExpanded) Icons.Outlined.ExpandLess else Icons.Outlined.ExpandMore,
                        contentDescription = if (brandExpanded) "Collapse" else "Expand",
                        tint = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }

                AnimatedVisibility(
                    visible = brandExpanded,
                    enter = expandVertically() + fadeIn(),
                    exit = shrinkVertically() + fadeOut()
                ) {
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(start = 20.dp, end = 20.dp, bottom = 20.dp),
                        verticalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant)

                        Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                            FieldLabelWithInfo(
                                label = "Tagline",
                                infoTopic = InfoTopic.BRAND_TAGLINE,
                                onInfoClick = onInfoClick
                            )
                            ForgeTextField(
                                value = config.brandTagline,
                                onValueChange = { v -> onConfigChange { it.copy(brandTagline = v.take(64)) } },
                                placeholder = "Fast, private daily notes",
                                testTag = "brand_tagline_input"
                            )
                        }

                        Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                            FieldLabelWithInfo(
                                label = "Developer Name",
                                infoTopic = InfoTopic.DEVELOPER_NAME,
                                onInfoClick = onInfoClick
                            )
                            ForgeTextField(
                                value = config.developerName,
                                onValueChange = { v -> onConfigChange { it.copy(developerName = v.take(48)) } },
                                placeholder = "Studio Labs",
                                testTag = "developer_name_input"
                            )
                        }

                        Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                            FieldLabelWithInfo(
                                label = "Support Email",
                                infoTopic = InfoTopic.CONTACT_EMAIL,
                                onInfoClick = onInfoClick
                            )
                            ForgeTextField(
                                value = config.contactEmail,
                                onValueChange = { v -> onConfigChange { it.copy(contactEmail = v.trim()) } },
                                placeholder = "support@example.com",
                                testTag = "contact_email_input",
                                isMonospace = true
                            )
                        }

                        Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                            FieldLabelWithInfo(
                                label = "Website / Social",
                                infoTopic = InfoTopic.SOCIAL_URL,
                                onInfoClick = onInfoClick
                            )
                            ForgeTextField(
                                value = config.socialUrl,
                                onValueChange = { v -> onConfigChange { it.copy(socialUrl = v.trim()) } },
                                placeholder = "https://example.com",
                                testTag = "social_url_input",
                                isMonospace = true
                            )
                        }

                        Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                            FieldLabelWithInfo(
                                label = "Privacy Policy",
                                infoTopic = InfoTopic.PRIVACY_URL,
                                onInfoClick = onInfoClick
                            )
                            ForgeTextField(
                                value = config.privacyUrl,
                                onValueChange = { v -> onConfigChange { it.copy(privacyUrl = v.trim()) } },
                                placeholder = "https://example.com/privacy",
                                testTag = "privacy_url_input",
                                isMonospace = true
                            )
                        }
                    }
                }
            }
        }

        Spacer(modifier = Modifier.height(8.dp))
    }
}

@Composable
private fun RepoAvailabilityBanner(state: RepoAvailabilityState) {
    when (state) {
        is RepoAvailabilityState.Available -> StatusPill(
            text = state.message,
            isError = false,
            testTag = "repo_availability_available"
        )
        is RepoAvailabilityState.Taken -> StatusPill(
            text = state.message,
            isError = true,
            testTag = "repo_availability_taken"
        )
        is RepoAvailabilityState.Error -> StatusPill(
            text = state.message,
            isError = true,
            testTag = "repo_availability_error"
        )
        else -> Unit
    }
}

@Composable
private fun StatusPill(
    text: String,
    isError: Boolean,
    testTag: String
) {
    Surface(
        shape = RoundedCornerShape(12.dp),
        color = if (isError) SurfaceRoseTint else SurfaceMintTint,
        border = BorderStroke(
            1.dp,
            if (isError) MaterialTheme.colorScheme.error.copy(alpha = 0.35f)
            else ForgeEmerald.copy(alpha = 0.35f)
        ),
        modifier = Modifier
            .fillMaxWidth()
            .padding(top = 4.dp)
            .testTag(testTag)
    ) {
        Row(
            modifier = Modifier.padding(horizontal = 12.dp, vertical = 8.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            Icon(
                imageVector = if (isError) Icons.Outlined.ErrorOutline else Icons.Outlined.CheckCircle,
                contentDescription = null,
                tint = if (isError) MaterialTheme.colorScheme.error else ForgeEmerald,
                modifier = Modifier.size(16.dp)
            )
            Text(
                text = text,
                style = MaterialTheme.typography.labelMedium,
                color = if (isError) MaterialTheme.colorScheme.error else MaterialTheme.colorScheme.onSurface
            )
        }
    }
}
