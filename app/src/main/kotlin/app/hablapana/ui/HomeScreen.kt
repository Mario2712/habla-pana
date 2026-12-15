package app.hablapana.ui

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Settings
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.TopAppBar
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import app.hablapana.HablaApp
import app.hablapana.core.Lesson
import app.hablapana.data.ProgressRepository

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun HomeScreen(
    app: HablaApp,
    openLesson: (String) -> Unit,
    openExercises: (String) -> Unit,
    openPatterns: () -> Unit,
    openReview: () -> Unit,
    openSettings: () -> Unit,
    openBook: () -> Unit,
) {
    val progress by app.progress.state.collectAsState()
    val lessons = app.lessons.all
    val today = ProgressRepository.today()
    val stats = progress.cardStats(today)

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("Habla Pana", fontWeight = FontWeight.Bold) },
                actions = {
                    TextButton(onClick = openBook) { Text("📐 Musterbuch") }
                    IconButton(onClick = openSettings) { Icon(Icons.Filled.Settings, contentDescription = "Einstellungen") }
                },
            )
        },
    ) { padding ->
        LazyColumn(
            modifier = Modifier.fillMaxSize().padding(padding),
            contentPadding = PaddingValues(16.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp),
        ) {
            item {
                Card(colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.primaryContainer)) {
                    Row(Modifier.fillMaxWidth().padding(16.dp), horizontalArrangement = Arrangement.SpaceAround) {
                        Stat("${progress.streak(today)}", "Tage in Folge")
                        Stat("${progress.minutesOn(today)}", "Min. heute")
                        Stat("${progress.completed.size}/${lessons.size}", "Lektionen")
                        Stat("${stats.total / 2}", "Vokabeln")
                    }
                }
            }
            item {
                Card(
                    onClick = openReview,
                    enabled = stats.due > 0,
                    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.secondaryContainer),
                ) {
                    Column(Modifier.fillMaxWidth().padding(16.dp)) {
                        Text("Wiederholen", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
                        Text(
                            when {
                                stats.total == 0 -> "Nach der ersten Lektion findest du hier deine Vokabeln."
                                stats.due == 0 -> "Alles wiederholt. ¡Chévere!"
                                else -> "${stats.due} Karten sind heute fällig."
                            },
                        )
                    }
                }
            }
            item {
                val done = progress.completed.size
                Card(
                    onClick = openPatterns,
                    enabled = done > 0,
                    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.primaryContainer),
                ) {
                    Column(Modifier.fillMaxWidth().padding(16.dp)) {
                        Text("🧱 Satzbaukasten", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
                        Text(
                            if (done == 0) "Nach der ersten Lektion baust du hier eigene Sätze aus allen Mustern."
                            else "Neue Sätze aus den Mustern von $done ${if (done == 1) "Lektion" else "Lektionen"}. Jedes Mal anders.",
                        )
                    }
                }
            }
            item {
                Text("Lektionen", style = MaterialTheme.typography.titleLarge, modifier = Modifier.padding(top = 8.dp))
            }
            itemsIndexed(lessons) { index, lesson ->
                val unlocked = progress.isUnlocked(lessons, index)
                LessonRow(
                    lesson = lesson,
                    status = when {
                        progress.isCompleted(lesson.id) -> "✓ geschafft · nochmal üben"
                        (progress.position[lesson.id] ?: 0) > 0 -> "▶ fortsetzen"
                        unlocked -> "${lesson.minutes} Min."
                        else -> "🔒 nach Lektion ${lesson.number - 1}"
                    },
                    enabled = unlocked,
                    onClick = { openLesson(lesson.id) },
                    onExercises = { openExercises(lesson.id) },
                )
            }
        }
    }
}

@Composable
private fun Stat(value: String, label: String) {
    Column(horizontalAlignment = Alignment.CenterHorizontally) {
        Text(value, style = MaterialTheme.typography.headlineSmall, fontWeight = FontWeight.Bold)
        Text(label, style = MaterialTheme.typography.labelMedium)
    }
}

@Composable
private fun LessonRow(lesson: Lesson, status: String, enabled: Boolean, onClick: () -> Unit, onExercises: () -> Unit) {
    Card(modifier = Modifier.fillMaxWidth().alpha(if (enabled) 1f else 0.5f).clickable(enabled = enabled, onClick = onClick)) {
        Row(Modifier.padding(16.dp), verticalAlignment = Alignment.CenterVertically) {
            Box(
                Modifier.size(44.dp).background(MaterialTheme.colorScheme.primary, CircleShape),
                contentAlignment = Alignment.Center,
            ) {
                Text("${lesson.number}", color = MaterialTheme.colorScheme.onPrimary, fontWeight = FontWeight.Bold)
            }
            Spacer(Modifier.width(16.dp))
            Column(Modifier.weight(1f)) {
                Text(lesson.title, style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
                Text(lesson.subtitle, style = MaterialTheme.typography.bodyMedium)
                Text(status, style = MaterialTheme.typography.labelMedium, color = MaterialTheme.colorScheme.secondary)
            }
            if (enabled) {
                TextButton(onClick = onExercises) { Text("🎯 Üben") }
            }
        }
    }
}
