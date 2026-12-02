package com.example.integrate.feature.tutor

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
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.outlined.Send
import androidx.compose.material.icons.outlined.DeleteSweep
import androidx.compose.material.icons.outlined.OfflineBolt
import androidx.compose.material.icons.outlined.Settings
import androidx.compose.material3.FilterChip
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.integrate.core.ai.TutorMode
import com.example.integrate.core.database.TutorMessageEntity
import com.example.integrate.core.datastore.AiProviderType
import com.example.integrate.core.datastore.UserPreferences
import com.example.integrate.core.latex.MathRichText
import com.example.integrate.core.ui.ScientificCard
import com.example.integrate.core.ui.StatusPill
import com.example.integrate.core.ui.VerifiedMathBadge
import com.example.integrate.domain.curriculum.CurriculumRepository

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun TutorScreen(
    activeTopicId: String,
    messages: List<TutorMessageEntity>,
    isLoading: Boolean,
    errorNotice: String?,
    preferences: UserPreferences,
    onSelectTopic: (String) -> Unit,
    onSendMessage: (TutorMode, String) -> Unit,
    onClearChat: () -> Unit,
    onOpenSettings: () -> Unit,
    modifier: Modifier = Modifier
) {
    var selectedMode by remember { mutableStateOf(TutorMode.EXPLAIN) }
    var promptInput by remember { mutableStateOf("") }
    val activeTopic = CurriculumRepository.getTopicById(activeTopicId)

    Column(
        modifier = modifier
            .fillMaxSize()
            .testTag("tutor_screen")
    ) {
        // Tutor Header + Mode Selector
        Surface(
            tonalElevation = 2.dp,
            color = MaterialTheme.colorScheme.surface
        ) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 16.dp, vertical = 10.dp),
                verticalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    StatusPill(
                        label = when {
                            preferences.keepAllDataLocalOnly -> "Offline Symbolic Tutor (Private)"
                            preferences.aiProviderType == AiProviderType.FIREBASE_AI_LOGIC -> "Firebase AI Logic Not Provisioned · Offline Mode"
                            else -> preferences.aiProviderType.displayName
                        },
                        color = MaterialTheme.colorScheme.primary,
                        icon = Icons.Outlined.OfflineBolt
                    )
                    Row {
                        IconButton(onClick = onClearChat) {
                            Icon(Icons.Outlined.DeleteSweep, contentDescription = "Clear chat")
                        }
                        IconButton(onClick = onOpenSettings) {
                            Icon(Icons.Outlined.Settings, contentDescription = "AI Settings")
                        }
                    }
                }

                // Topic Context Picker
                LazyRow(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                    items(CurriculumRepository.allTopics) { topic ->
                        FilterChip(
                            selected = topic.id == activeTopicId,
                            onClick = { onSelectTopic(topic.id) },
                            label = { Text(topic.title.substringBefore(",")) }
                        )
                    }
                }

                // 8 Tutoring Modes
                LazyRow(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                    items(TutorMode.entries) { mode ->
                        FilterChip(
                            selected = selectedMode == mode,
                            onClick = { selectedMode = mode },
                            label = { Text(mode.title) },
                            modifier = Modifier.testTag("tutor_mode_${mode.name}")
                        )
                    }
                }

                if (!errorNotice.isNullOrBlank()) {
                    StatusPill(label = errorNotice, color = MaterialTheme.colorScheme.tertiary)
                }
            }
        }

        if (isLoading) {
            LinearProgressIndicator(modifier = Modifier.fillMaxWidth())
        }

        // Messages List
        LazyColumn(
            modifier = Modifier
                .weight(1f)
                .fillMaxWidth(),
            contentPadding = PaddingValues(16.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            if (messages.isEmpty()) {
                item {
                    ScientificCard {
                        Text(
                            text = "Context: ${activeTopic?.title ?: "General Mathematics"}",
                            style = MaterialTheme.typography.titleMedium,
                            fontWeight = FontWeight.Bold
                        )
                        Spacer(Modifier.height(6.dp))
                        Text(
                            text = "Mode: ${selectedMode.title} — ${selectedMode.subtitle}. Try a quick prompt below or type any expression like 'differentiate x^3 * sin(x)' or 'integrate 3x^2 + cos(x)'.",
                            style = MaterialTheme.typography.bodyMedium,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                        Spacer(Modifier.height(10.dp))
                        FlowRow(horizontalArrangement = Arrangement.spacedBy(8.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                            listOf(
                                "Explain ${activeTopic?.title?.substringBefore(",") ?: "derivatives"}",
                                "differentiate x^3 * sin(x)",
                                "integrate 3x^2 + cos(x)",
                                "Why is this formula valid?"
                            ).forEach { chip ->
                                FilterChip(
                                    selected = false,
                                    onClick = { onSendMessage(selectedMode, chip) },
                                    label = { Text(chip) }
                                )
                            }
                        }
                    }
                }
            }

            items(messages, key = { it.id }) { msg ->
                Surface(
                    shape = RoundedCornerShape(16.dp),
                    color = if (msg.isUser) {
                        MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.65f)
                    } else {
                        MaterialTheme.colorScheme.surface
                    },
                    tonalElevation = if (msg.isUser) 0.dp else 1.dp,
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Column(modifier = Modifier.padding(14.dp)) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Text(
                                text = if (msg.isUser) "You · ${msg.mode}" else "${msg.providerLabel} · ${msg.mode}",
                                style = MaterialTheme.typography.labelSmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                            if (!msg.isUser && msg.isVerifiedMath) {
                                VerifiedMathBadge("Verified Math")
                            }
                        }
                        Spacer(Modifier.height(6.dp))
                        MathRichText(msg.content)
                    }
                }
            }
        }

        // Input Bar
        Surface(tonalElevation = 3.dp) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 12.dp, vertical = 8.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                OutlinedTextField(
                    value = promptInput,
                    onValueChange = { promptInput = it },
                    placeholder = { Text("Ask in ${selectedMode.title} mode or enter math...") },
                    singleLine = true,
                    modifier = Modifier
                        .weight(1f)
                        .testTag("tutor_prompt_input")
                )
                Spacer(Modifier.width(8.dp))
                IconButton(
                    onClick = {
                        val p = promptInput.trim()
                        if (p.isNotEmpty()) {
                            onSendMessage(selectedMode, p)
                            promptInput = ""
                        }
                    },
                    enabled = promptInput.isNotBlank() && !isLoading,
                    modifier = Modifier.testTag("tutor_send_btn")
                ) {
                    Icon(
                        imageVector = Icons.AutoMirrored.Outlined.Send,
                        contentDescription = "Send to tutor",
                        tint = MaterialTheme.colorScheme.primary
                    )
                }
            }
        }
    }
}
