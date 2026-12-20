package com.teribono.ahsantcr.ui.screens

import android.content.ClipData
import android.content.ClipboardManager
import android.content.Context
import android.content.Intent
import android.net.Uri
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
import androidx.compose.material.icons.outlined.AutoAwesome
import androidx.compose.material.icons.outlined.Check
import androidx.compose.material.icons.outlined.CheckCircle
import androidx.compose.material.icons.outlined.ContentCopy
import androidx.compose.material.icons.outlined.ErrorOutline
import androidx.compose.material.icons.outlined.ExpandLess
import androidx.compose.material.icons.outlined.ExpandMore
import androidx.compose.material.icons.outlined.Info
import androidx.compose.material.icons.outlined.Key
import androidx.compose.material.icons.outlined.OpenInNew
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.unit.dp
import com.teribono.ahsantcr.model.ConnectionCheckState
import com.teribono.ahsantcr.model.GitHubCredentials
import com.teribono.ahsantcr.model.InfoTopic
import com.teribono.ahsantcr.model.KeystoreGenState
import com.teribono.ahsantcr.ui.components.FieldLabelWithInfo
import com.teribono.ahsantcr.ui.components.ForgeCard
import com.teribono.ahsantcr.ui.components.ForgeTextField
import com.teribono.ahsantcr.ui.theme.ForgeEmerald
import com.teribono.ahsantcr.ui.theme.SurfaceMintTint
import com.teribono.ahsantcr.ui.theme.SurfaceRoseTint
import com.teribono.ahsantcr.ui.theme.SurfaceSoftTint
import kotlinx.coroutines.delay

@Composable
fun Step1GitHubScreen(
    credentials: GitHubCredentials,
    connectionState: ConnectionCheckState,
    keystoreGenState: KeystoreGenState,
    onCredentialsChange: ((GitHubCredentials) -> GitHubCredentials) -> Unit,
    onVerifyConnection: () -> Unit,
    onGenerateKeystore: () -> Unit,
    onInfoClick: (InfoTopic) -> Unit,
    modifier: Modifier = Modifier
) {
    val context = LocalContext.current
    var signingExpanded by remember { mutableStateOf(credentials.hasReleaseSigning) }
    var copiedBase64 by remember { mutableStateOf(false) }

    LaunchedEffect(copiedBase64) {
        if (copiedBase64) {
            delay(2000)
            copiedBase64 = false
        }
    }

    Column(
        modifier = modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState()),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        ForgeCard {
            Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = "Token",
                        style = MaterialTheme.typography.titleSmall,
                        color = MaterialTheme.colorScheme.onSurface
                    )
                    IconButton(
                        onClick = { onInfoClick(InfoTopic.GITHUB_TOKEN) },
                        modifier = Modifier.testTag("info_github_token")
                    ) {
                        Icon(
                            imageVector = Icons.Outlined.Info,
                            contentDescription = "Token info",
                            tint = MaterialTheme.colorScheme.onSurfaceVariant,
                            modifier = Modifier.size(18.dp)
                        )
                    }
                    Spacer(modifier = Modifier.weight(1f))
                    TextButton(
                        onClick = {
                            val tokenUri = Uri.parse(
                                "https://github.com/settings/tokens/new?scopes=repo,workflow&description=TeriBono+App+Builder"
                            )
                            context.startActivity(Intent(Intent.ACTION_VIEW, tokenUri))
                        },
                        modifier = Modifier
                            .heightIn(min = 48.dp)
                            .testTag("get_github_token_button")
                    ) {
                        Icon(
                            imageVector = Icons.Outlined.OpenInNew,
                            contentDescription = null,
                            modifier = Modifier.size(15.dp)
                        )
                        Spacer(modifier = Modifier.width(5.dp))
                        Text("Get Token")
                    }
                }
                ForgeTextField(
                    value = credentials.token,
                    onValueChange = { value -> onCredentialsChange { it.copy(token = value) } },
                    placeholder = "ghp_...",
                    testTag = "github_token_input",
                    isSecret = true,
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
                        text = "Account",
                        style = MaterialTheme.typography.titleSmall,
                        color = MaterialTheme.colorScheme.onSurface
                    )
                    if (credentials.username.isNotBlank()) {
                        Surface(
                            shape = RoundedCornerShape(10.dp),
                            color = SurfaceMintTint,
                            border = BorderStroke(1.dp, ForgeEmerald.copy(alpha = 0.35f)),
                            modifier = Modifier.testTag("connected_username_badge")
                        ) {
                            Row(
                                modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(5.dp)
                            ) {
                                Icon(
                                    imageVector = Icons.Outlined.CheckCircle,
                                    contentDescription = null,
                                    tint = ForgeEmerald,
                                    modifier = Modifier.size(13.dp)
                                )
                                Text(
                                    text = "Connected as @${credentials.username}",
                                    style = MaterialTheme.typography.labelSmall,
                                    color = MaterialTheme.colorScheme.onSurface
                                )
                            }
                        }
                    }
                }
                ForgeTextField(
                    value = credentials.username,
                    onValueChange = { value -> onCredentialsChange { it.copy(username = value) } },
                    placeholder = "Auto-detected on verify",
                    testTag = "github_username_input",
                    isMonospace = true
                )
            }

            Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = "Template Repo",
                        style = MaterialTheme.typography.titleSmall,
                        color = MaterialTheme.colorScheme.onSurface
                    )
                    IconButton(
                        onClick = { onInfoClick(InfoTopic.TEMPLATE_REPO) },
                        modifier = Modifier.testTag("info_template_repo")
                    ) {
                        Icon(
                            imageVector = Icons.Outlined.Info,
                            contentDescription = "Template Repo info",
                            tint = MaterialTheme.colorScheme.onSurfaceVariant,
                            modifier = Modifier.size(18.dp)
                        )
                    }
                    Spacer(modifier = Modifier.weight(1f))
                    TextButton(
                        onClick = onVerifyConnection,
                        enabled = connectionState != ConnectionCheckState.Checking,
                        modifier = Modifier
                            .heightIn(min = 48.dp)
                            .testTag("verify_connection_button")
                    ) {
                        if (connectionState == ConnectionCheckState.Checking) {
                            CircularProgressIndicator(
                                modifier = Modifier.size(14.dp),
                                strokeWidth = 2.dp
                            )
                            Spacer(modifier = Modifier.width(6.dp))
                            Text("Checking")
                        } else {
                            Text("Verify Connection")
                        }
                    }
                }

                ForgeTextField(
                    value = credentials.templateRepo,
                    onValueChange = { value -> onCredentialsChange { it.copy(templateRepo = value) } },
                    placeholder = GitHubCredentials.DEFAULT_TEMPLATE_REPO,
                    testTag = "template_repo_input",
                    isMonospace = true
                )

                when (connectionState) {
                    is ConnectionCheckState.Success -> {
                        Surface(
                            shape = RoundedCornerShape(12.dp),
                            color = SurfaceMintTint,
                            border = BorderStroke(1.dp, ForgeEmerald.copy(alpha = 0.35f)),
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(top = 4.dp)
                                .testTag("connection_status_success")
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
                                    text = connectionState.message,
                                    style = MaterialTheme.typography.labelMedium,
                                    color = MaterialTheme.colorScheme.onSurface
                                )
                            }
                        }
                    }
                    is ConnectionCheckState.Error -> {
                        Surface(
                            shape = RoundedCornerShape(12.dp),
                            color = SurfaceRoseTint,
                            border = BorderStroke(1.dp, MaterialTheme.colorScheme.error.copy(alpha = 0.35f)),
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(top = 4.dp)
                                .testTag("connection_status_error")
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
                                    text = connectionState.message,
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

        Surface(
            modifier = Modifier.fillMaxWidth(),
            shape = RoundedCornerShape(20.dp),
            color = if (signingExpanded) MaterialTheme.colorScheme.surface else SurfaceSoftTint,
            border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant)
        ) {
            Column(modifier = Modifier.fillMaxWidth()) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .heightIn(min = 56.dp)
                        .clip(RoundedCornerShape(20.dp))
                        .clickable { signingExpanded = !signingExpanded }
                        .padding(horizontal = 20.dp, vertical = 10.dp)
                        .testTag("release_signing_header"),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Icon(
                        imageVector = Icons.Outlined.Key,
                        contentDescription = null,
                        tint = MaterialTheme.colorScheme.primary,
                        modifier = Modifier.size(20.dp)
                    )
                    Spacer(modifier = Modifier.width(10.dp))
                    Text(
                        text = "Release Signing",
                        style = MaterialTheme.typography.titleSmall,
                        color = MaterialTheme.colorScheme.onSurface
                    )
                    IconButton(
                        onClick = { onInfoClick(InfoTopic.RELEASE_SIGNING) },
                        modifier = Modifier.testTag("info_release_signing")
                    ) {
                        Icon(
                            imageVector = Icons.Outlined.Info,
                            contentDescription = "Release Signing info",
                            tint = MaterialTheme.colorScheme.onSurfaceVariant,
                            modifier = Modifier.size(18.dp)
                        )
                    }
                    Spacer(modifier = Modifier.weight(1f))
                    Icon(
                        imageVector = if (signingExpanded) Icons.Outlined.ExpandLess else Icons.Outlined.ExpandMore,
                        contentDescription = if (signingExpanded) "Collapse" else "Expand",
                        tint = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }

                AnimatedVisibility(
                    visible = signingExpanded,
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

                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(12.dp)
                        ) {
                            Column(
                                modifier = Modifier.weight(1f),
                                verticalArrangement = Arrangement.spacedBy(6.dp)
                            ) {
                                FieldLabelWithInfo(label = "Signing Password")
                                ForgeTextField(
                                    value = credentials.storePassword,
                                    onValueChange = { value ->
                                        onCredentialsChange {
                                            it.copy(storePassword = value, keyPassword = value)
                                        }
                                    },
                                    placeholder = "app123456",
                                    testTag = "store_password_input",
                                    isSecret = true
                                )
                            }
                            Column(
                                modifier = Modifier.weight(1f),
                                verticalArrangement = Arrangement.spacedBy(6.dp)
                            ) {
                                FieldLabelWithInfo(label = "Key Alias")
                                ForgeTextField(
                                    value = credentials.keyAlias,
                                    onValueChange = { value ->
                                        onCredentialsChange { it.copy(keyAlias = value) }
                                    },
                                    placeholder = "releasekey",
                                    testTag = "key_alias_input",
                                    isMonospace = true
                                )
                            }
                        }

                        FilledTonalButton(
                            onClick = onGenerateKeystore,
                            enabled = keystoreGenState != KeystoreGenState.Generating,
                            shape = RoundedCornerShape(14.dp),
                            modifier = Modifier
                                .fillMaxWidth()
                                .heightIn(min = 48.dp)
                                .testTag("generate_keystore_button")
                        ) {
                            if (keystoreGenState == KeystoreGenState.Generating) {
                                CircularProgressIndicator(
                                    modifier = Modifier.size(16.dp),
                                    strokeWidth = 2.dp
                                )
                                Spacer(modifier = Modifier.width(8.dp))
                                Text("Generating...")
                            } else {
                                Icon(
                                    imageVector = Icons.Outlined.AutoAwesome,
                                    contentDescription = null,
                                    modifier = Modifier.size(18.dp)
                                )
                                Spacer(modifier = Modifier.width(8.dp))
                                Text("Generate Keystore")
                            }
                        }

                        when (keystoreGenState) {
                            is KeystoreGenState.Success -> {
                                Surface(
                                    shape = RoundedCornerShape(12.dp),
                                    color = SurfaceMintTint,
                                    border = BorderStroke(1.dp, ForgeEmerald.copy(alpha = 0.35f)),
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .testTag("keystore_status_success")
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
                                            text = keystoreGenState.message,
                                            style = MaterialTheme.typography.labelMedium,
                                            color = MaterialTheme.colorScheme.onSurface
                                        )
                                    }
                                }
                            }
                            is KeystoreGenState.Error -> {
                                Surface(
                                    shape = RoundedCornerShape(12.dp),
                                    color = SurfaceRoseTint,
                                    border = BorderStroke(1.dp, MaterialTheme.colorScheme.error.copy(alpha = 0.35f)),
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .testTag("keystore_status_error")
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
                                            text = keystoreGenState.message,
                                            style = MaterialTheme.typography.labelMedium,
                                            color = MaterialTheme.colorScheme.error
                                        )
                                    }
                                }
                            }
                            else -> Unit
                        }

                        Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.SpaceBetween
                            ) {
                                Text(
                                    text = "Keystore Base64",
                                    style = MaterialTheme.typography.titleSmall,
                                    color = MaterialTheme.colorScheme.onSurface
                                )
                                IconButton(
                                    onClick = {
                                        val clipboard = context.getSystemService(Context.CLIPBOARD_SERVICE) as ClipboardManager
                                        clipboard.setPrimaryClip(
                                            ClipData.newPlainText("Keystore Base64", credentials.keystoreBase64)
                                        )
                                        copiedBase64 = true
                                    },
                                    enabled = credentials.keystoreBase64.isNotBlank(),
                                    modifier = Modifier.testTag("copy_keystore_base64_button")
                                ) {
                                    Icon(
                                        imageVector = if (copiedBase64) Icons.Outlined.Check else Icons.Outlined.ContentCopy,
                                        contentDescription = "Copy Base64",
                                        tint = if (copiedBase64) ForgeEmerald else MaterialTheme.colorScheme.onSurfaceVariant,
                                        modifier = Modifier.size(18.dp)
                                    )
                                }
                            }
                            ForgeTextField(
                                value = credentials.keystoreBase64,
                                onValueChange = { value ->
                                    onCredentialsChange { it.copy(keystoreBase64 = value) }
                                },
                                placeholder = "MIIJ...",
                                testTag = "keystore_base64_input",
                                isSecret = true,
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
