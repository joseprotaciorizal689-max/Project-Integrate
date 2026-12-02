package com.example.integrate.feature.notebook

import android.content.Intent
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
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
import androidx.compose.foundation.lazy.items
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.Add
import androidx.compose.material.icons.outlined.DeleteOutline
import androidx.compose.material.icons.outlined.Draw
import androidx.compose.material.icons.outlined.Search
import androidx.compose.material.icons.outlined.Share
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.FloatingActionButton
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.integrate.core.database.NotebookEntryEntity
import com.example.integrate.core.handwriting.StrokeSerializer
import com.example.integrate.core.latex.MathDisplayCard
import com.example.integrate.core.latex.MathRichText
import com.example.integrate.core.ui.ScientificCard
import com.example.integrate.core.ui.SectionHeader
import com.example.integrate.core.ui.StatusPill
import java.text.DateFormat
import java.util.Date

@Composable
fun NotebookScreen(
    entries: List<NotebookEntryEntity>,
    onSaveEntry: (id: Long, title: String, body: String, latex: String, tags: String) -> Unit,
    onDeleteEntry: (Long) -> Unit,
    modifier: Modifier = Modifier
) {
    val context = LocalContext.current
    var searchQuery by remember { mutableStateOf("") }
    var editingEntry by remember { mutableStateOf<NotebookEntryEntity?>(null) }
    var showNewDialog by remember { mutableStateOf(false) }

    val filtered = remember(entries, searchQuery) {
        if (searchQuery.isBlank()) entries else {
            val q = searchQuery.trim().lowercase()
            entries.filter {
                it.title.lowercase().contains(q) ||
                    it.bodyText.lowercase().contains(q) ||
                    it.tags.lowercase().contains(q) ||
                    it.latexFormula.lowercase().contains(q)
            }
        }
    }

    Scaffold(
        modifier = modifier.testTag("notebook_screen"),
        floatingActionButton = {
            FloatingActionButton(
                onClick = { showNewDialog = true },
                modifier = Modifier.testTag("notebook_new_fab")
            ) {
                Icon(Icons.Outlined.Add, contentDescription = "Create new math note")
            }
        }
    ) { innerPadding ->
        BoxWithConstraints(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
        ) {
            Column(modifier = Modifier.fillMaxSize()) {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 16.dp, vertical = 12.dp),
                    verticalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    SectionHeader(
                        title = "Mathematics Notebook",
                        subtitle = "${entries.size} persistent local notes · LaTeX & Handwriting supported"
                    )
                    OutlinedTextField(
                        value = searchQuery,
                        onValueChange = { searchQuery = it },
                        placeholder = { Text("Search derivations, tags, LaTeX...") },
                        leadingIcon = { Icon(Icons.Outlined.Search, contentDescription = null) },
                        singleLine = true,
                        modifier = Modifier
                            .fillMaxWidth()
                            .testTag("notebook_search_input")
                    )
                }

                if (filtered.isEmpty()) {
                    Column(
                        modifier = Modifier
                            .fillMaxSize()
                            .padding(32.dp),
                        horizontalAlignment = Alignment.CenterHorizontally,
                        verticalArrangement = Arrangement.Center
                    ) {
                        Text(
                            text = if (entries.isEmpty()) "Your mathematical notebook is empty" else "No matching notes",
                            style = MaterialTheme.typography.titleMedium,
                            fontWeight = FontWeight.Bold
                        )
                        Spacer(Modifier.height(6.dp))
                        Text(
                            text = "Save derivations from lessons, practice solutions, lab snapshots, or tap + to write your own LaTeX notes.",
                            style = MaterialTheme.typography.bodyMedium,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                } else {
                    LazyColumn(
                        modifier = Modifier.fillMaxSize(),
                        contentPadding = PaddingValues(16.dp),
                        verticalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        items(filtered, key = { it.id }) { entry ->
                            val strokeCount = remember(entry.handwritingStrokesJson) {
                                StrokeSerializer.fromJson(entry.handwritingStrokesJson).size
                            }
                            ScientificCard(onClick = { editingEntry = entry }) {
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.SpaceBetween,
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Text(
                                        text = entry.title,
                                        style = MaterialTheme.typography.titleMedium,
                                        fontWeight = FontWeight.Bold,
                                        modifier = Modifier.weight(1f)
                                    )
                                    Row {
                                        IconButton(onClick = {
                                            val md = buildString {
                                                append("# ${entry.title}\n\n")
                                                if (entry.latexFormula.isNotBlank()) append("$$\n${entry.latexFormula}\n$$\n\n")
                                                append(entry.bodyText)
                                            }
                                            val shareIntent = Intent(Intent.ACTION_SEND).apply {
                                                type = "text/plain"
                                                putExtra(Intent.EXTRA_SUBJECT, entry.title)
                                                putExtra(Intent.EXTRA_TEXT, md)
                                            }
                                            context.startActivity(Intent.createChooser(shareIntent, "Export Math Note"))
                                        }) {
                                            Icon(Icons.Outlined.Share, contentDescription = "Export note")
                                        }
                                        IconButton(onClick = { onDeleteEntry(entry.id) }) {
                                            Icon(Icons.Outlined.DeleteOutline, contentDescription = "Delete note")
                                        }
                                    }
                                }

                                if (entry.latexFormula.isNotBlank()) {
                                    Spacer(Modifier.height(6.dp))
                                    MathDisplayCard(latex = entry.latexFormula)
                                }

                                if (entry.bodyText.isNotBlank()) {
                                    Spacer(Modifier.height(8.dp))
                                    MathRichText(entry.bodyText)
                                }

                                Spacer(Modifier.height(8.dp))
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.SpaceBetween,
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                                        if (entry.tags.isNotBlank()) {
                                            StatusPill(entry.tags, MaterialTheme.colorScheme.secondary)
                                        }
                                        if (strokeCount > 0) {
                                            StatusPill(
                                                label = "$strokeCount ink strokes",
                                                color = MaterialTheme.colorScheme.primary,
                                                icon = Icons.Outlined.Draw
                                            )
                                        }
                                    }
                                    Text(
                                        text = DateFormat.getDateInstance(DateFormat.SHORT).format(Date(entry.updatedAt)),
                                        style = MaterialTheme.typography.labelSmall,
                                        color = MaterialTheme.colorScheme.onSurfaceVariant
                                    )
                                }
                            }
                        }
                    }
                }
            }
        }
    }

    if (showNewDialog || editingEntry != null) {
        val current = editingEntry
        var title by remember(current) { mutableStateOf(current?.title.orEmpty()) }
        var body by remember(current) { mutableStateOf(current?.bodyText.orEmpty()) }
        var latex by remember(current) { mutableStateOf(current?.latexFormula.orEmpty()) }
        var tags by remember(current) { mutableStateOf(current?.tags.orEmpty()) }

        AlertDialog(
            onDismissRequest = {
                showNewDialog = false
                editingEntry = null
            },
            title = { Text(if (current == null) "New Math Note" else "Edit Math Note") },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    OutlinedTextField(
                        value = title,
                        onValueChange = { title = it },
                        label = { Text("Title") },
                        singleLine = true,
                        modifier = Modifier.fillMaxWidth()
                    )
                    OutlinedTextField(
                        value = latex,
                        onValueChange = { latex = it },
                        label = { Text("Key LaTeX Formula (optional)") },
                        placeholder = { Text("\\int_a^b f(x)\\,dx = F(b) - F(a)") },
                        singleLine = true,
                        modifier = Modifier.fillMaxWidth()
                    )
                    OutlinedTextField(
                        value = body,
                        onValueChange = { body = it },
                        label = { Text("Notes (supports $...$ inline math)") },
                        minLines = 4,
                        modifier = Modifier.fillMaxWidth()
                    )
                    OutlinedTextField(
                        value = tags,
                        onValueChange = { tags = it },
                        label = { Text("Tags (e.g. Calculus I, Proof)") },
                        singleLine = true,
                        modifier = Modifier.fillMaxWidth()
                    )
                }
            },
            confirmButton = {
                Button(onClick = {
                    onSaveEntry(current?.id ?: 0L, title, body, latex, tags)
                    showNewDialog = false
                    editingEntry = null
                }) {
                    Text("Save")
                }
            },
            dismissButton = {
                TextButton(onClick = {
                    showNewDialog = false
                    editingEntry = null
                }) {
                    Text("Cancel")
                }
            }
        )
    }
}
