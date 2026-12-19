package app.hablapana.ui

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material3.Card
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import app.hablapana.HablaApp
import app.hablapana.core.Statistics
import app.hablapana.data.ProgressRepository
import app.hablapana.ui.theme.Brand
import app.hablapana.ui.theme.Feedback

/** Statistik: Lernzeit, Serien, Fortschritt, Wortschatz, täglicher Mix. */
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun StatsScreen(app: HablaApp, onBack: () -> Unit) {
    val progress by app.progress.state.collectAsState()
    val today = ProgressRepository.today()
    val s = remember(progress) {
        Statistics.compute(progress, app.lessons.all, app.lessons.toolbox, progress.scenes.size, progress.stories.size, today)
    }
    Scaffold(
        topBar = {
            TopAppBar(
                navigationIcon = { IconButton(onClick = onBack) { Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "Zurück") } },
                title = { Text("📊 Statistik") },
            )
        },
    ) { padding ->
        Column(
            Modifier.fillMaxSize().padding(padding).verticalScroll(rememberScrollState()).padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp),
        ) {
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                Big("${s.totalMinutes / 60} h ${s.totalMinutes % 60} min", "gelernt", Modifier.weight(1f))
                Big("${s.daysLearned}", "Lerntage", Modifier.weight(1f))
            }
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                Big("🔥 ${s.streak}", "Tage in Folge", Modifier.weight(1f))
                Big("${s.longestStreak}", "längste Serie", Modifier.weight(1f))
            }

            Section("Lernminuten pro Woche") {
                val max = (s.weeks.maxOrNull() ?: 0).coerceAtLeast(1)
                Row(Modifier.fillMaxWidth().height(140.dp), horizontalArrangement = Arrangement.spacedBy(6.dp), verticalAlignment = Alignment.Bottom) {
                    s.weeks.forEachIndexed { i, m ->
                        Column(Modifier.weight(1f), horizontalAlignment = Alignment.CenterHorizontally, verticalArrangement = Arrangement.Bottom) {
                            Text("$m", style = MaterialTheme.typography.labelSmall)
                            Box(
                                Modifier.fillMaxWidth().height((100f * m / max).dp.coerceAtLeast(2.dp))
                                    .clip(RoundedCornerShape(topStart = 6.dp, topEnd = 6.dp))
                                    .background(if (i == s.weeks.lastIndex) Brand.gold else Brand.navyLight),
                            )
                        }
                    }
                }
                Text("Letzte 8 Wochen, die aktuelle in Gold. Ziel: 15–30 Minuten am Tag, also etwa 100–200 pro Woche.",
                    style = MaterialTheme.typography.bodySmall)
            }

            Section("Fortschritt") {
                Bar("Lektionen", s.lessonsDone, s.lessonsTotal)
                Bar("Werkzeugkasten", s.toolboxDone, s.toolboxTotal)
                Bar("Szenen gespielt", s.scenesDone, app.scenes.all.size)
                Bar("Geschichten gehört", s.storiesDone, app.stories.all.size)
            }

            Section("Wortschatz") {
                Text("${s.cards} Karten im Wiederholungsstapel, davon ${s.cardsLearned} sicher (Abstand ab 3 Wochen) und ${s.cardsDue} heute fällig.")
                Bar("sicher", s.cardsLearned, s.cards)
            }

            Section("Täglicher Mix") {
                val acc = s.mixAccuracy
                if (acc == null) {
                    Text("Noch keine Aufgaben im täglichen Mix gemacht.")
                } else {
                    Text("${s.mixSeen} Aufgaben gemacht, $acc % richtig.", fontWeight = FontWeight.Bold,
                        color = if (acc >= 80) Feedback.good else MaterialTheme.colorScheme.onSurface)
                    Text("Wie gut sitzen die Aufgaben? (Fach 0 = zuletzt falsch, Fach 6 = sitzt sehr gut)", style = MaterialTheme.typography.bodySmall)
                    val max = (s.boxes.maxOrNull() ?: 0).coerceAtLeast(1)
                    Row(Modifier.fillMaxWidth().height(90.dp), horizontalArrangement = Arrangement.spacedBy(6.dp), verticalAlignment = Alignment.Bottom) {
                        s.boxes.forEachIndexed { b, n ->
                            Column(Modifier.weight(1f), horizontalAlignment = Alignment.CenterHorizontally, verticalArrangement = Arrangement.Bottom) {
                                Text("$n", style = MaterialTheme.typography.labelSmall)
                                Box(
                                    Modifier.fillMaxWidth().height((60f * n / max).dp.coerceAtLeast(2.dp))
                                        .clip(RoundedCornerShape(topStart = 6.dp, topEnd = 6.dp))
                                        .background(if (b == 0) Feedback.wrong else Feedback.good.copy(alpha = 0.35f + 0.1f * b)),
                                )
                                Text("$b", style = MaterialTheme.typography.labelSmall)
                            }
                        }
                    }
                }
            }
            if (progress.reports.isNotEmpty()) {
                Text("⚑ ${progress.reports.size} gemeldete Stellen warten auf Korrektur (Einstellungen → Gemeldete Stellen).",
                    style = MaterialTheme.typography.bodySmall)
            }
        }
    }
}

@Composable
private fun Big(value: String, label: String, modifier: Modifier) {
    Card(modifier, shape = RoundedCornerShape(16.dp)) {
        Column(Modifier.fillMaxWidth().padding(14.dp), horizontalAlignment = Alignment.CenterHorizontally) {
            Text(value, fontSize = 24.sp, fontWeight = FontWeight.ExtraBold, textAlign = TextAlign.Center)
            Text(label, style = MaterialTheme.typography.labelMedium)
        }
    }
}

@Composable
private fun Section(title: String, content: @Composable () -> Unit) {
    Card(Modifier.fillMaxWidth(), shape = RoundedCornerShape(16.dp)) {
        Column(Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
            Text(title, fontWeight = FontWeight.ExtraBold, style = MaterialTheme.typography.titleMedium)
            content()
        }
    }
}

@Composable
private fun Bar(label: String, done: Int, total: Int) {
    Column {
        Row {
            Text(label, Modifier.weight(1f), style = MaterialTheme.typography.bodyMedium)
            Text("$done / $total", style = MaterialTheme.typography.bodyMedium, fontWeight = FontWeight.Bold)
        }
        LinearProgressIndicator(
            progress = { if (total == 0) 0f else done.toFloat() / total },
            modifier = Modifier.fillMaxWidth().padding(top = 4.dp).height(6.dp).clip(RoundedCornerShape(3.dp)),
            color = Brand.gold,
            trackColor = Brand.sand,
            drawStopIndicator = {},
        )
    }
}
