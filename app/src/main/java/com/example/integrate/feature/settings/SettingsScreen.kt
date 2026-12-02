package com.example.integrate.feature.settings

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.CloudOff
import androidx.compose.material.icons.outlined.DarkMode
import androidx.compose.material.icons.outlined.DeleteForever
import androidx.compose.material.icons.outlined.Info
import androidx.compose.material.icons.outlined.LightMode
import androidx.compose.material.icons.outlined.Lock
import androidx.compose.material.icons.outlined.Psychology
import androidx.compose.material.icons.outlined.Save
import androidx.compose.material.icons.outlined.SettingsBrightness
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.FilterChip
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.unit.dp
import com.example.integrate.core.datastore.AiProviderType
import com.example.integrate.core.datastore.UserPreferences
import com.example.integrate.core.ui.ScientificCard
import com.example.integrate.core.ui.SectionHeader
import com.example.integrate.core.ui.StatusPill
import com.example.ui.theme.ThemePreference

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun SettingsScreen(
    preferences: UserPreferences,
    masteryRecordCount: Int,
    attemptRecordCount: Int,
    notebookRecordCount: Int,
    onUpdateTheme: (ThemePreference) -> Unit,
    onUpdateDefaultDepth: (Int) -> Unit,
    onUpdateAiConfig: (AiProviderType, String, String, String) -> Unit,
    onUpdateLocalOnly: (Boolean) -> Unit,
    onResetProgress: () -> Unit,
    modifier: Modifier = Modifier
) {
    var selectedProvider by remember(preferences.aiProviderType) { mutableStateOf(preferences.aiProviderType) }
    var endpointInput by remember(preferences.customAiEndpoint) { mutableStateOf(preferences.customAiEndpoint) }
    var modelInput by remember(preferences.customAiModel) { mutableStateOf(preferences.customAiModel) }
    var apiKeyInput by remember(preferences.customAiApiKey) { mutableStateOf(preferences.customAiApiKey) }
    var aiSavedBanner by remember { mutableStateOf(false) }
    var showResetDialog by remember { mutableStateOf(false) }

    LazyColumn(
        modifier = modifier
            .fillMaxSize()
            .testTag("settings_screen"),
        contentPadding = PaddingValues(16.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        item {
            SectionHeader(
                title = "Settings & Engine Configuration",
                subtitle = "Appearance, pedagogical defaults, AI provider setup, and local Room diagnostics"
            )
        }

        // Theme Settings
        item {
            ScientificCard {
                Text(
                    text = "Appearance & Theme",
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.Bold
                )
                Spacer(Modifier.height(4.dp))
                Text(
                    text = "Switch between System default, Obsidian Dark Lab, or Paper Notebook Light.",
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
                Spacer(Modifier.height(10.dp))
                FlowRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    ThemePreference.entries.forEach { pref ->
                        val icon = when (pref) {
                            ThemePreference.SYSTEM -> Icons.Outlined.SettingsBrightness
                            ThemePreference.DARK -> Icons.Outlined.DarkMode
                            ThemePreference.LIGHT -> Icons.Outlined.LightMode
                        }
                        FilterChip(
                            selected = preferences.themePreference == pref,
                            onClick = { onUpdateTheme(pref) },
                            label = { Text(pref.name.lowercase().replaceFirstChar { it.uppercase() }) },
                            leadingIcon = { Icon(icon, contentDescription = null, modifier = Modifier.size(16.dp)) },
                            modifier = Modifier.testTag("settings_theme_${pref.name.lowercase()}")
                        )
                    }
                }
            }
        }

        // Pedagogical Depth Default
        item {
            ScientificCard {
                Text(
                    text = "Default Lesson Depth",
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.Bold
                )
                Spacer(Modifier.height(4.dp))
                Text(
                    text = "Select which of the 4 pedagogical layers opens first when entering a topic.",
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
                Spacer(Modifier.height(10.dp))
                val depthLabels = listOf(
                    1 to "L1: Intuitive",
                    2 to "L2: Visual",
                    3 to "L3: Formal",
                    4 to "L4: Rigor & Proofs"
                )
                FlowRow(
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    verticalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    depthLabels.forEach { (level, label) ->
                        FilterChip(
                            selected = preferences.preferredDepthLevel == level,
                            onClick = { onUpdateDefaultDepth(level) },
                            label = { Text(label) },
                            modifier = Modifier.testTag("settings_depth_$level")
                        )
                    }
                }
            }
        }

        // Privacy & Offline Guarantee
        item {
            ScientificCard {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Column(modifier = Modifier.weight(1f)) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(6.dp)
                        ) {
                            Icon(Icons.Outlined.Lock, contentDescription = null, modifier = Modifier.size(18.dp), tint = MaterialTheme.colorScheme.primary)
                            Text(
                                text = "Local-Only Mode (Offline-First)",
                                style = MaterialTheme.typography.titleMedium,
                                fontWeight = FontWeight.Bold
                            )
                        }
                        Spacer(Modifier.height(4.dp))
                        Text(
                            text = "When enabled, INTEGRATE never sends prompts over the network and forces the deterministic Offline Symbolic Tutor.",
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                    Switch(
                        checked = preferences.keepAllDataLocalOnly,
                        onCheckedChange = onUpdateLocalOnly,
                        modifier = Modifier.testTag("settings_local_only_switch")
                    )
                }
            }
        }

        // AI Provider Configuration
        item {
            ScientificCard {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = "AI & Symbolic Tutor Engine",
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.Bold
                    )
                    StatusPill(
                        label = if (preferences.keepAllDataLocalOnly) "Local Enforced" else "Custom Allowed",
                        color = MaterialTheme.colorScheme.primary,
                        icon = Icons.Outlined.Psychology
                    )
                }
                Spacer(Modifier.height(6.dp))
                Text(
                    text = "INTEGRATE includes a built-in deterministic symbolic math engine (differentiation, integration, numerical checks) that works completely offline. Optional remote endpoints require disabling Local-Only Mode.",
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
                Spacer(Modifier.height(10.dp))
                FlowRow(
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    verticalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    AiProviderType.entries.forEach { provider ->
                        FilterChip(
                            selected = selectedProvider == provider,
                            onClick = {
                                selectedProvider = provider
                                aiSavedBanner = false
                            },
                            label = { Text(provider.displayName) }
                        )
                    }
                }

                if (selectedProvider == AiProviderType.FIREBASE_AI_LOGIC) {
                    Spacer(Modifier.height(10.dp))
                    StatusPill(
                        label = "Firebase Not Provisioned",
                        color = MaterialTheme.colorScheme.tertiary,
                        icon = Icons.Outlined.CloudOff
                    )
                    Spacer(Modifier.height(6.dp))
                    Text(
                        text = "Firebase AI Logic is not provisioned in this build (google-services.json is absent). Queries automatically fall back to the Offline Symbolic Tutor.",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }

                if (selectedProvider == AiProviderType.CUSTOM_OPENAI_COMPATIBLE) {
                    Spacer(Modifier.height(10.dp))
                    OutlinedTextField(
                        value = endpointInput,
                        onValueChange = { endpointInput = it; aiSavedBanner = false },
                        label = { Text("Chat Completions Endpoint URL") },
                        placeholder = { Text("https://api.openai.com/v1/chat/completions") },
                        singleLine = true,
                        modifier = Modifier.fillMaxWidth()
                    )
                    Spacer(Modifier.height(8.dp))
                    OutlinedTextField(
                        value = modelInput,
                        onValueChange = { modelInput = it; aiSavedBanner = false },
                        label = { Text("Model Name") },
                        placeholder = { Text("gpt-4o-mini") },
                        singleLine = true,
                        modifier = Modifier.fillMaxWidth()
                    )
                    Spacer(Modifier.height(8.dp))
                    OutlinedTextField(
                        value = apiKeyInput,
                        onValueChange = { apiKeyInput = it; aiSavedBanner = false },
                        label = { Text("API Key (stored locally on device only)") },
                        visualTransformation = PasswordVisualTransformation(),
                        singleLine = true,
                        modifier = Modifier.fillMaxWidth()
                    )
                }

                Spacer(Modifier.height(12.dp))
                Row(
                    horizontalArrangement = Arrangement.spacedBy(10.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Button(
                        onClick = {
                            onUpdateAiConfig(selectedProvider, endpointInput, modelInput, apiKeyInput)
                            aiSavedBanner = true
                        },
                        modifier = Modifier.testTag("settings_save_ai_btn")
                    ) {
                        Icon(Icons.Outlined.Save, contentDescription = null, modifier = Modifier.size(18.dp))
                        Spacer(Modifier.width(6.dp))
                        Text("Save Tutor Config")
                    }
                    if (aiSavedBanner) {
                        Text(
                            text = "Saved",
                            style = MaterialTheme.typography.labelMedium,
                            color = MaterialTheme.colorScheme.primary,
                            fontWeight = FontWeight.Bold
                        )
                    }
                }
            }
        }

        // Local Database Diagnostics & Reset
        item {
            ScientificCard {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    Icon(Icons.Outlined.Info, contentDescription = null, modifier = Modifier.size(18.dp), tint = MaterialTheme.colorScheme.secondary)
                    Text(
                        text = "Local Room Storage & Diagnostics",
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.Bold
                    )
                }
                Spacer(Modifier.height(8.dp))
                Text(
                    text = "• Topic Mastery Records: $masteryRecordCount\n" +
                        "• Verified Exercise Attempts: $attemptRecordCount\n" +
                        "• Saved Notebook Entries: $notebookRecordCount\n" +
                        "• Handwriting Recognizer: Experimental local geometric heuristic (no ML OCR)",
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
                Spacer(Modifier.height(12.dp))
                OutlinedButton(
                    onClick = { showResetDialog = true },
                    colors = ButtonDefaults.outlinedButtonColors(contentColor = MaterialTheme.colorScheme.error),
                    modifier = Modifier.testTag("settings_reset_progress_btn")
                ) {
                    Icon(Icons.Outlined.DeleteForever, contentDescription = null, modifier = Modifier.size(18.dp))
                    Spacer(Modifier.width(6.dp))
                    Text("Reset Learning Progress & Tutor Logs")
                }
            }
        }
    }

    if (showResetDialog) {
        AlertDialog(
            onDismissRequest = { showResetDialog = false },
            title = { Text("Reset Learning Progress?") },
            text = {
                Text("This clears all topic mastery scores, exercise attempt logs, and tutor conversation history from the local database. Saved notebook entries will be kept.")
            },
            confirmButton = {
                Button(
                    onClick = {
                        onResetProgress()
                        showResetDialog = false
                    },
                    colors = ButtonDefaults.buttonColors(containerColor = MaterialTheme.colorScheme.error)
                ) {
                    Text("Reset Data")
                }
            },
            dismissButton = {
                TextButton(onClick = { showResetDialog = false }) {
                    Text("Cancel")
                }
            }
        )
    }
}
