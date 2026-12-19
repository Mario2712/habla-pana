package app.hablapana.ui

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import app.hablapana.HablaApp
import app.hablapana.audio.Speaker
import app.hablapana.core.Lang
import app.hablapana.core.Step
import kotlinx.coroutines.delay

/** Grammatik-Tabelle; eine Zeile antippen liest sie vor. [current] hebt eine Zeile hervor. */
@Composable
fun GrammarTable(step: Step.Grammar, current: Int = -1, onRow: (Int) -> Unit) {
    Card(Modifier.fillMaxWidth()) {
        Column(Modifier.padding(vertical = 6.dp)) {
            if (step.header.isNotEmpty()) {
                Row(Modifier.fillMaxWidth().padding(horizontal = 12.dp, vertical = 6.dp)) {
                    step.header.forEach { h ->
                        Text(h, modifier = Modifier.weight(1f), style = MaterialTheme.typography.labelLarge,
                            color = MaterialTheme.colorScheme.secondary)
                    }
                }
                HorizontalDivider()
            }
            step.rows.forEachIndexed { i, row ->
                val bg = if (i == current) MaterialTheme.colorScheme.secondaryContainer else MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0f)
                Row(Modifier.fillMaxWidth().background(bg).clickable { onRow(i) }.padding(horizontal = 12.dp, vertical = 8.dp)) {
                    row.forEachIndexed { c, cell ->
                        val spanish = c in step.speak
                        Text(cell, modifier = Modifier.weight(1f),
                            fontWeight = if (spanish) FontWeight.Bold else FontWeight.Normal,
                            color = if (spanish) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.onSurface)
                    }
                }
            }
        }
    }
}

@Composable
fun GrammarStep(step: Step.Grammar, speaker: Speaker, onNext: () -> Unit) {
    val player = rememberPlayer()
    var current by remember { mutableIntStateOf(-1) }
    fun readAll() = player.play {
        try {
            step.rows.forEachIndexed { i, row ->
                current = i
                speaker.speak(step.spoken(row), Lang.ES)
                delay(250)
            }
        } finally {
            current = -1
        }
    }

    StepLayout(buttons = {
        SmallButton(if (player.isPlaying) "■ Stopp" else "🔊 Alles vorlesen", {
            if (player.isPlaying) player.stop() else readAll()
        }, Modifier.fillMaxWidth())
        BigButton("Weiter", onNext)
    }) {
        Label("📐 Grammatik kompakt")
        Text(step.title, style = MaterialTheme.typography.headlineSmall, fontWeight = FontWeight.Bold)
        GrammarTable(step, current) { i -> player.play { speaker.speak(step.spoken(step.rows[i]), Lang.ES) } }
        if (step.note.isNotBlank()) {
            Card(colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.primaryContainer)) {
                Text("💡 ${step.note}", modifier = Modifier.padding(14.dp))
            }
        }
        Text("Du findest diese Tabelle jederzeit im Musterbuch auf der Startseite.", style = MaterialTheme.typography.bodySmall)
    }
}

/** Musterbuch: alle Grammatik-Tabellen und Satzmuster der freigeschalteten Lektionen zum Nachschlagen. */
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun PatternBookScreen(app: HablaApp, onBack: () -> Unit) {
    val progress by app.progress.state.collectAsState()
    val lessons = remember(progress) {
        app.lessons.all.filterIndexed { i, _ -> progress.isUnlocked(app.lessons.all, i) } +
            app.lessons.toolbox.filter { progress.isToolboxUnlocked(it, app.lessons.all) }
    }
    val player = rememberPlayer()

    Scaffold(
        topBar = {
            TopAppBar(
                navigationIcon = { IconButton(onClick = onBack) { Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "Zurück") } },
                title = { Text("📐 Musterbuch") },
            )
        },
    ) { padding ->
        LazyColumn(
            Modifier.fillMaxSize().padding(padding),
            contentPadding = PaddingValues(16.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp),
        ) {
            item {
                Text("Alle Muster und Grammatik-Tabellen deiner Lektionen. Antippen zum Anhören.",
                    style = MaterialTheme.typography.bodyMedium)
            }
            items(lessons) { lesson ->
                val grammar = lesson.steps.filterIsInstance<Step.Grammar>()
                val patterns = lesson.steps.filterIsInstance<Step.Pattern>()
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    Text("${lesson.label} · ${lesson.title}", style = MaterialTheme.typography.titleLarge, fontWeight = FontWeight.Bold)
                    grammar.forEach { g ->
                        Text(g.title, style = MaterialTheme.typography.titleMedium)
                        GrammarTable(g) { i -> player.play { app.speaker.speak(g.spoken(g.rows[i]), Lang.ES) } }
                        if (g.note.isNotBlank()) Text("💡 ${g.note}", style = MaterialTheme.typography.bodySmall)
                    }
                    patterns.forEach { p ->
                        Card(colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.primaryContainer),
                            modifier = Modifier.fillMaxWidth()) {
                            Column(Modifier.padding(12.dp)) {
                                Text("🧱 ${p.title}", style = MaterialTheme.typography.labelLarge)
                                Text(p.formula, fontWeight = FontWeight.Bold)
                            }
                        }
                    }
                    if (grammar.isEmpty() && patterns.isEmpty()) Text("Keine Tabellen in dieser Lektion.", style = MaterialTheme.typography.bodySmall)
                }
            }
        }
    }
}
