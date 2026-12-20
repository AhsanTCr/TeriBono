package com.teribono.ahsantcr.ui.screens

import android.content.ClipData
import android.content.ClipboardManager
import android.content.Context
import android.content.Intent
import android.net.Uri
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.OpenInNew
import androidx.compose.material.icons.outlined.RocketLaunch
import androidx.compose.material.icons.outlined.VerifiedUser
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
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
import com.teribono.ahsantcr.model.AppProjectConfig
import com.teribono.ahsantcr.model.BuildProgressState
import com.teribono.ahsantcr.model.DeleteRepoState
import com.teribono.ahsantcr.model.GitHubCredentials
import com.teribono.ahsantcr.model.IconType
import com.teribono.ahsantcr.model.JobLogState
import com.teribono.ahsantcr.ui.components.ForgeCard
import com.teribono.ahsantcr.ui.theme.ForgeEmerald
import com.teribono.ahsantcr.ui.theme.JetBrainsMonoFamily
import com.teribono.ahsantcr.ui.theme.SurfaceIndigoTint
import com.teribono.ahsantcr.ui.theme.SurfaceMintTint
import com.teribono.ahsantcr.ui.theme.SurfaceSoftTint

@Composable
fun Step4BuildScreen(
    config: AppProjectConfig,
    credentials: GitHubCredentials,
    isShowingPipeline: Boolean,
    buildProgress: BuildProgressState,
    jobLogState: JobLogState,
    deleteRepoState: DeleteRepoState,
    onStartBuild: () -> Unit,
    onLoadJobLog: (Long, String) -> Unit,
    onClearJobLog: () -> Unit,
    onDeleteRepo: () -> Unit,
    onResetDeleteState: () -> Unit,
    onBackToSummary: () -> Unit,
    modifier: Modifier = Modifier
) {
    if (isShowingPipeline) {
        BuildProgressScreen(
            state = buildProgress,
            jobLogState = jobLogState,
            deleteRepoState = deleteRepoState,
            onRetry = onStartBuild,
            onLoadJobLog = onLoadJobLog,
            onClearJobLog = onClearJobLog,
            onDeleteRepo = onDeleteRepo,
            onResetDeleteState = onResetDeleteState,
            onBack = onBackToSummary,
            modifier = modifier
        )
        return
    }

    val context = LocalContext.current
    val iconBg = parseHexColor(config.iconBgColorHex, Color(0xFFEEF2FF))
    val iconFg = parseHexColor(config.iconForegroundHex, parseHexColor(config.primaryColorHex, Color(0xFF4F46E5)))
    val primary = parseHexColor(config.primaryColorHex, Color(0xFF4F46E5))
    val accent = parseHexColor(config.accentColorHex, Color(0xFF0EA5E9))
    val readyToBuild = credentials.hasRequiredFields && config.isIdentityValid

    Column(
        modifier = modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState()),
        verticalArrangement = Arrangement.spacedBy(14.dp)
    ) {
        // App Summary Hero Card
        ForgeCard {
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(14.dp)
            ) {
                Box(
                    modifier = Modifier
                        .size(52.dp)
                        .clip(RoundedCornerShape(16.dp))
                        .background(iconBg)
                        .border(1.5.dp, iconFg.copy(alpha = 0.25f), RoundedCornerShape(16.dp)),
                    contentAlignment = Alignment.Center
                ) {
                    if (config.iconType == IconType.MONOGRAM) {
                        Text(
                            text = config.iconMonogram.ifBlank { "AP" }.take(2),
                            fontSize = 18.sp,
                            fontWeight = FontWeight.Bold,
                            color = iconFg
                        )
                    } else {
                        Icon(
                            imageVector = config.iconSymbol.toImageVector(),
                            contentDescription = config.appName,
                            tint = iconFg,
                            modifier = Modifier.size(26.dp)
                        )
                    }
                }

                Column(
                    modifier = Modifier.weight(1f),
                    verticalArrangement = Arrangement.spacedBy(3.dp)
                ) {
                    Text(
                        text = config.appName.ifBlank { "Untitled App" },
                        style = MaterialTheme.typography.titleLarge,
                        color = MaterialTheme.colorScheme.onSurface,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                    Text(
                        text = "${config.packageName} • v${config.versionName.ifBlank { "1.0.0" }}",
                        style = MaterialTheme.typography.labelSmall.copy(fontFamily = JetBrainsMonoFamily),
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                }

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

            HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant)

            SummaryDetailRow("Repository", "${credentials.username.ifBlank { "auto" }}/${config.repoName}")
            SummaryDetailRow("Theme & Skin", "${config.themePreset.label} • ${config.uiSkin.label}")
            SummaryDetailRow("Layout & Nav", "${config.navigationStyle.label} • ${config.listLayoutMode.label}")
            SummaryDetailRow("Language", "${config.appLanguage.label}${if (config.appLanguage.isRtl) " (RTL)" else ""}")
            SummaryDetailRow("Tabs & Items", "${config.customScreens.size} tabs • ${config.starterItems.size} items")

            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Text(
                    text = "Colors",
                    style = MaterialTheme.typography.labelMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
                Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                    Box(
                        modifier = Modifier
                            .size(16.dp)
                            .clip(RoundedCornerShape(5.dp))
                            .background(primary)
                    )
                    Box(
                        modifier = Modifier
                            .size(16.dp)
                            .clip(RoundedCornerShape(5.dp))
                            .background(accent)
                    )
                }
            }
        }

        // Release Signing & Target Card
        ForgeCard(containerColor = SurfaceSoftTint) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                Icon(
                    imageVector = Icons.Outlined.VerifiedUser,
                    contentDescription = null,
                    tint = if (credentials.hasReleaseSigning) ForgeEmerald else MaterialTheme.colorScheme.primary,
                    modifier = Modifier.size(18.dp)
                )
                Text(
                    text = if (credentials.hasReleaseSigning) {
                        "Custom PKCS12 Keystore (${credentials.keyAlias})"
                    } else {
                        "CI Auto-Generated Release Keystore"
                    },
                    style = MaterialTheme.typography.labelLarge,
                    color = MaterialTheme.colorScheme.onSurface
                )
            }
            Text(
                text = "Template: ${credentials.templateRepo}",
                style = MaterialTheme.typography.labelSmall.copy(fontFamily = JetBrainsMonoFamily),
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
        }

        if (credentials.username.isNotBlank() && config.repoName.isNotBlank()) {
            val previewRepoUrl = "https://github.com/${credentials.username}/${config.repoName}"
            OutlinedButton(
                onClick = {
                    context.startActivity(Intent(Intent.ACTION_VIEW, Uri.parse(previewRepoUrl)))
                },
                shape = RoundedCornerShape(14.dp),
                modifier = Modifier
                    .fillMaxWidth()
                    .heightIn(min = 48.dp)
                    .testTag("open_target_repo_button")
            ) {
                Icon(Icons.Outlined.OpenInNew, null, modifier = Modifier.size(18.dp))
                Spacer(modifier = Modifier.width(8.dp))
                Text("Open Repo")
            }
        }

        Button(
            onClick = onStartBuild,
            enabled = readyToBuild && !buildProgress.isBuilding,
            shape = RoundedCornerShape(16.dp),
            modifier = Modifier
                .fillMaxWidth()
                .heightIn(min = 56.dp)
                .testTag("build_release_apk_button")
        ) {
            Icon(Icons.Outlined.RocketLaunch, null, modifier = Modifier.size(20.dp))
            Spacer(modifier = Modifier.width(8.dp))
            Text("Build Release APK", style = MaterialTheme.typography.titleMedium)
        }

        Spacer(modifier = Modifier.height(8.dp))
    }
}

@Composable
private fun SummaryDetailRow(label: String, value: String) {
    Row(
        modifier = Modifier.fillMaxWidth(),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.SpaceBetween
    ) {
        Text(
            text = label,
            style = MaterialTheme.typography.labelMedium,
            color = MaterialTheme.colorScheme.onSurfaceVariant
        )
        Text(
            text = value,
            style = MaterialTheme.typography.labelLarge.copy(fontWeight = FontWeight.Medium),
            color = MaterialTheme.colorScheme.onSurface,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis
        )
    }
}
