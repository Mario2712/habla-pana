package app.hablapana.ui

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material3.Card
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import app.hablapana.HablaApp
import app.hablapana.core.Training

/** Eine Trainingsart auf der Übersicht. */
data class TrainingKind(val id: String, val icon: String, val title: String, val text: String)

val TRAINING_KINDS = listOf(
    TrainingKind(Training.QUESTIONS, "❓", "Fragen stellen", "Die Antwort ist vorgegeben, du stellst die passende Frage."),
    TrainingKind(Training.PERSONS, "👥", "Andere Personen", "Sätze für wir, ihr (ustedes) und sie umbauen."),
    TrainingKind("zahlen", "🔢", "Zahlen hören", "Preise, Uhrzeiten, Daten und Telefonnummern heraushören, jedes Mal neu."),
    TrainingKind(Training.MISTAKES, "🕵️", "Fehlerjagd", "Typische Fehler Deutschsprachiger und falsche Freunde."),
    TrainingKind(Training.PASSIVE, "🇪🇸", "Spanier verstehen", "vosotros hören und erkennen, dann auf lateinamerikanisch sagen. Nur zum Verstehen."),
)

/** Übersicht: vier Trainingsarten, jeweils eine Runde mit 10 Aufgaben. */
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun TrainingScreen(app: HablaApp, openRound: (String) -> Unit, onBack: () -> Unit) {
    val progress by app.progress.state.collectAsState()
    val reached = progress.reachedLesson(app.lessons.all)
    Scaffold(
        topBar = {
            TopAppBar(
                navigationIcon = { IconButton(onClick = onBack) { Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "Zurück") } },
                title = { Text("🎯 Training") },
            )
        },
    ) { padding ->
        LazyColumn(Modifier.fillMaxSize().padding(padding), contentPadding = PaddingValues(16.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
            item {
                Text("Gezielt üben, was im Gespräch oft hakt. Jede Runde hat 10 Aufgaben aus den Lektionen, die du schon kennst. Fragen und Personen kommen auch im täglichen Mix vor.",
                    style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
            }
            items(TRAINING_KINDS, key = { it.id }) { k ->
                val count = if (k.id == "zahlen") -1 else Training.unlocked(app.training.drills, k.id, reached).size
                val enabled = count != 0
                Card(onClick = { openRound(k.id) }, enabled = enabled, modifier = Modifier.fillMaxWidth().alpha(if (enabled) 1f else 0.55f),
                    shape = RoundedCornerShape(18.dp)) {
                    Row(Modifier.padding(16.dp), verticalAlignment = Alignment.CenterVertically) {
                        Text(k.icon, fontSize = 30.sp)
                        Column(Modifier.padding(start = 14.dp).weight(1f)) {
                            Text(k.title, fontWeight = FontWeight.ExtraBold, style = MaterialTheme.typography.titleMedium)
                            Text(k.text, style = MaterialTheme.typography.bodySmall)
                            if (count > 0) Text("$count Aufgaben freigeschaltet", style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.primary)
                            if (count == 0) Text("Nach der ersten Lektion", style = MaterialTheme.typography.labelSmall)
                        }
                    }
                }
            }
        }
    }
}
