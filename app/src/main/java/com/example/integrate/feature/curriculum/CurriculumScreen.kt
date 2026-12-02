package com.example.integrate.feature.curriculum

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.outlined.MenuBook
import androidx.compose.material.icons.outlined.CheckCircle
import androidx.compose.material.icons.outlined.Draw
import androidx.compose.material.icons.outlined.Search
import androidx.compose.material3.Button
import androidx.compose.material3.FilterChip
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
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
import com.example.integrate.core.database.TopicMasteryEntity
import com.example.integrate.core.ui.MasteryProgressBar
import com.example.integrate.core.ui.ScientificCard
import com.example.integrate.core.ui.StatusPill
import com.example.integrate.domain.curriculum.CurriculumRepository
import com.example.integrate.domain.curriculum.CurriculumTopic
import com.example.integrate.domain.curriculum.MathStrand

@Composable
fun CurriculumScreen(
    masteryList: List<TopicMasteryEntity>,
    onOpenLesson: (String) -> Unit,
    onOpenPractice: (String) -> Unit,
    modifier: Modifier = Modifier
) {
    var searchQuery by remember { mutableStateOf("") }
    var selectedStrand by remember { mutableStateOf<MathStrand?>(null) }
    val masteryMap = remember(masteryList) { masteryList.associateBy { it.topicId } }

    val filteredTopics = remember(searchQuery, selectedStrand) {
        CurriculumRepository.searchTopics(searchQuery).filter { topic ->
            selectedStrand == null || topic.strand == selectedStrand
        }
    }

    var selectedPreviewTopic by remember(filteredTopics) {
        mutableStateOf(filteredTopics.firstOrNull())
    }

    BoxWithConstraints(
        modifier = modifier
            .fillMaxSize()
            .testTag("curriculum_screen")
    ) {
        val isWideTablet = maxWidth >= 700.dp

        Column(modifier = Modifier.fillMaxSize()) {
            // Search & Strand Filter Header
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 16.dp, vertical = 12.dp),
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                OutlinedTextField(
                    value = searchQuery,
                    onValueChange = { searchQuery = it },
                    placeholder = { Text("Search limits, chain rule, Cauchy-Riemann, series...") },
                    leadingIcon = { Icon(Icons.Outlined.Search, contentDescription = null) },
                    singleLine = true,
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("curriculum_search_input")
                )

                LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    item {
                        FilterChip(
                            selected = selectedStrand == null,
                            onClick = { selectedStrand = null },
                            label = { Text("All Strands (${CurriculumRepository.allTopics.size})") }
                        )
                    }
                    items(MathStrand.entries) { strand ->
                        FilterChip(
                            selected = selectedStrand == strand,
                            onClick = { selectedStrand = if (selectedStrand == strand) null else strand },
                            label = { Text("${strand.code}: ${strand.title.substringBefore(":")}") }
                        )
                    }
                }
            }

            if (isWideTablet) {
                // Canonical Tablet List-Detail Explorer
                Row(
                    modifier = Modifier
                        .fillMaxSize()
                        .padding(horizontal = 16.dp),
                    horizontalArrangement = Arrangement.spacedBy(16.dp)
                ) {
                    LazyColumn(
                        modifier = Modifier
                            .weight(1f)
                            .fillMaxHeight(),
                        contentPadding = PaddingValues(bottom = 24.dp),
                        verticalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        items(filteredTopics, key = { it.id }) { topic ->
                            TopicCard(
                                topic = topic,
                                mastery = masteryMap[topic.id],
                                masteryMap = masteryMap,
                                onClick = { selectedPreviewTopic = topic },
                                onOpenLesson = { onOpenLesson(topic.id) }
                            )
                        }
                    }

                    BoxWithConstraints(
                        modifier = Modifier
                            .weight(1f)
                            .fillMaxHeight()
                    ) {
                        val preview = selectedPreviewTopic
                        if (preview != null) {
                            TopicPreviewPane(
                                topic = preview,
                                mastery = masteryMap[preview.id],
                                onOpenLesson = { onOpenLesson(preview.id) },
                                onOpenPractice = { onOpenPractice(preview.id) },
                                onSelectPrerequisite = { prereqId ->
                                    selectedPreviewTopic = CurriculumRepository.getTopicById(prereqId)
                                }
                            )
                        }
                    }
                }
            } else {
                LazyColumn(
                    modifier = Modifier.fillMaxSize(),
                    contentPadding = PaddingValues(16.dp),
                    verticalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    items(filteredTopics, key = { it.id }) { topic ->
                        TopicCard(
                            topic = topic,
                            mastery = masteryMap[topic.id],
                            masteryMap = masteryMap,
                            onClick = { onOpenLesson(topic.id) },
                            onOpenLesson = { onOpenLesson(topic.id) }
                        )
                    }
                }
            }
        }
    }
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
private fun TopicCard(
    topic: CurriculumTopic,
    mastery: TopicMasteryEntity?,
    masteryMap: Map<String, TopicMasteryEntity>,
    onClick: () -> Unit,
    onOpenLesson: () -> Unit
) {
    val completed = mastery?.lessonCompleted == true
    val prereqsMet = topic.prerequisiteIds.all { (masteryMap[it]?.lessonCompleted == true) || (masteryMap[it]?.masteryScore ?: 0f) >= 0.6f }

    ScientificCard(
        onClick = onClick,
        modifier = Modifier.testTag("curriculum_topic_${topic.id}")
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            StatusPill(
                label = "Strand ${topic.strand.code} · ${topic.moduleName}",
                color = MaterialTheme.colorScheme.secondary
            )
            if (completed) {
                StatusPill(
                    label = "Completed",
                    color = MaterialTheme.colorScheme.primary,
                    icon = Icons.Outlined.CheckCircle
                )
            } else if (topic.prerequisiteIds.isNotEmpty() && !prereqsMet) {
                StatusPill(
                    label = "Free Explore (Prereqs Recommended)",
                    color = MaterialTheme.colorScheme.tertiary
                )
            }
        }

        Spacer(Modifier.height(8.dp))
        Text(
            text = topic.title,
            style = MaterialTheme.typography.titleMedium,
            fontWeight = FontWeight.Bold
        )
        Spacer(Modifier.height(4.dp))
        Text(
            text = topic.description,
            style = MaterialTheme.typography.bodySmall,
            color = MaterialTheme.colorScheme.onSurfaceVariant
        )

        if (topic.prerequisiteIds.isNotEmpty()) {
            Spacer(Modifier.height(8.dp))
            FlowRow(horizontalArrangement = Arrangement.spacedBy(6.dp), verticalArrangement = Arrangement.spacedBy(4.dp)) {
                Text(
                    text = "Prerequisites:",
                    style = MaterialTheme.typography.labelSmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
                topic.prerequisiteIds.forEach { pid ->
                    val pTitle = CurriculumRepository.getTopicById(pid)?.title ?: pid
                    Text(
                        text = pTitle,
                        style = MaterialTheme.typography.labelSmall,
                        color = MaterialTheme.colorScheme.primary
                    )
                }
            }
        }

        if (mastery != null && mastery.masteryScore > 0f) {
            Spacer(Modifier.height(10.dp))
            MasteryProgressBar(score = mastery.masteryScore, label = "Topic Mastery")
        }

        Spacer(Modifier.height(10.dp))
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text(
                text = "Difficulty ${topic.difficulty}/7 · 4 Depth Levels",
                style = MaterialTheme.typography.labelSmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
            OutlinedButton(onClick = onOpenLesson) {
                Text("Study Lesson")
            }
        }
    }
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
private fun TopicPreviewPane(
    topic: CurriculumTopic,
    mastery: TopicMasteryEntity?,
    onOpenLesson: () -> Unit,
    onOpenPractice: () -> Unit,
    onSelectPrerequisite: (String) -> Unit
) {
    LazyColumn(
        contentPadding = PaddingValues(bottom = 24.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        item {
            ScientificCard {
                StatusPill(label = topic.strand.title, color = MaterialTheme.colorScheme.primary)
                Spacer(Modifier.height(8.dp))
                Text(topic.title, style = MaterialTheme.typography.headlineMedium, fontWeight = FontWeight.Bold)
                Spacer(Modifier.height(6.dp))
                Text(topic.description, style = MaterialTheme.typography.bodyMedium)
                Spacer(Modifier.height(12.dp))
                if (mastery != null) {
                    MasteryProgressBar(score = mastery.masteryScore, label = "Current Mastery")
                    Spacer(Modifier.height(12.dp))
                }
                Text("Learning Objectives", style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.Bold)
                Spacer(Modifier.height(6.dp))
                topic.learningObjectives.forEach { obj ->
                    Text("• $obj", style = MaterialTheme.typography.bodySmall, modifier = Modifier.padding(vertical = 2.dp))
                }
                if (topic.prerequisiteIds.isNotEmpty()) {
                    Spacer(Modifier.height(12.dp))
                    Text("Prerequisites (Non-blocking)", style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.Bold)
                    Spacer(Modifier.height(4.dp))
                    FlowRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        topic.prerequisiteIds.forEach { pid ->
                            val p = CurriculumRepository.getTopicById(pid)
                            if (p != null) {
                                OutlinedButton(onClick = { onSelectPrerequisite(p.id) }) {
                                    Text(p.title)
                                }
                            }
                        }
                    }
                }
                Spacer(Modifier.height(16.dp))
                Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                    Button(onClick = onOpenLesson) {
                        Icon(Icons.AutoMirrored.Outlined.MenuBook, contentDescription = null, modifier = Modifier.size(18.dp))
                        Spacer(Modifier.width(6.dp))
                        Text("Open 4-Level Lesson")
                    }
                    OutlinedButton(onClick = onOpenPractice) {
                        Icon(Icons.Outlined.Draw, contentDescription = null, modifier = Modifier.size(18.dp))
                        Spacer(Modifier.width(6.dp))
                        Text("Practice")
                    }
                }
            }
        }
    }
}
