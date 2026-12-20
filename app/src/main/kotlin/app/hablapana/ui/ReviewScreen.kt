package app.hablapana.ui

import app.hablapana.core.Language
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Close
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateListOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import app.hablapana.HablaApp
import app.hablapana.core.Card as StudyCard
import app.hablapana.core.Grade
import app.hablapana.core.Lang
import app.hablapana.data.ProgressRepository
import app.hablapana.ui.theme.Feedback
import kotlinx.coroutines.delay

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ReviewScreen(app: HablaApp, onExit: () -> Unit) {
    val today = remember { ProgressRepository.today() }
    val queue = remember { mutableStateListOf<StudyCard>().apply { addAll(app.progress.state.value.dueCards(today).shuffled()) } }
    val total = remember { queue.size }
    var done by remember { mutableIntStateOf(0) }
    var revealed by remember { mutableStateOf(false) }
    var round by remember { mutableIntStateOf(0) }
    val player = rememberPlayer()
    val card = queue.firstOrNull()

    fun speakSpanishSide(c: StudyCard) {
        val es = if (c.frontLang == Lang.ES) c.front else c.back
        player.play { app.speaker.speak(es, Lang.ES) }
    }

    // Spanische Vorderseite sofort vorlesen; beim Aufdecken die Lösung und den Beispielsatz
    LaunchedEffect(round, revealed) {
        val c = card ?: return@LaunchedEffect
        if (!revealed && c.frontLang == Lang.ES) speakSpanishSide(c)
        if (revealed) {
            val es = if (c.frontLang == Lang.ES) c.front else c.back
            player.play {
                if (c.frontLang == Lang.DE) app.speaker.speak(es, Lang.ES)
                c.example?.let {
                    delay(300)
                    app.speaker.speak(it, Lang.ES)
                }
            }
        }
    }

    fun grade(g: Grade) {
        val c = card ?: return
        val current = app.progress.state.value.cards[c.id] ?: c
        app.progress.update { it.withReview(current, g, today) }
        queue.removeAt(0)
        if (g == Grade.AGAIN) {
            queue.add(app.progress.state.value.cards[c.id] ?: current)
        } else {
            done++
        }
        revealed = false
        round++
    }

    Scaffold(
        topBar = {
            TopAppBar(
                navigationIcon = { IconButton(onClick = onExit) { Icon(Icons.Filled.Close, contentDescription = "Schließen") } },
                title = { Text("Wiederholen · $done/$total") },
            )
        },
    ) { padding ->
        Column(
            Modifier.fillMaxSize().padding(padding).padding(20.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp),
        ) {
            if (card == null) {
                Spacer(Modifier.height(80.dp))
                Text(Language.current.phrases.done, style = MaterialTheme.typography.displaySmall, fontWeight = FontWeight.Bold,
                    color = MaterialTheme.colorScheme.primary, textAlign = TextAlign.Center, modifier = Modifier.fillMaxWidth())
                Text(
                    if (total == 0) "Heute ist nichts fällig." else "Für heute ist alles wiederholt.",
                    textAlign = TextAlign.Center, modifier = Modifier.fillMaxWidth(),
                )
                Spacer(Modifier.weight(1f))
                BigButton("Zur Übersicht", onExit)
                return@Column
            }
            Card(Modifier.fillMaxWidth().weight(1f).clickable { speakSpanishSide(card) }) {
                Column(Modifier.fillMaxSize().padding(24.dp), verticalArrangement = Arrangement.spacedBy(16.dp)) {
                    Text(if (card.frontLang == Lang.ES) "Was heißt das?" else "Wie sagt man auf ${Language.current.name}?",
                        style = MaterialTheme.typography.labelLarge, color = MaterialTheme.colorScheme.secondary)
                    Text(card.front, style = MaterialTheme.typography.headlineMedium, fontWeight = FontWeight.Bold)
                    if (revealed) {
                        HorizontalDivider()
                        Text(card.back, style = MaterialTheme.typography.headlineSmall, color = MaterialTheme.colorScheme.primary)
                        card.example?.let { ex ->
                            Text("📌 Im Zusammenhang", style = MaterialTheme.typography.labelLarge, color = MaterialTheme.colorScheme.secondary)
                            Text(ex, style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
                            card.exampleDe?.let { Text(it, fontStyle = FontStyle.Italic) }
                        }
                    }
                }
            }
            if (!revealed) {
                BigButton("Aufdecken", { revealed = true })
            } else {
                ButtonRow {
                    GradeButton("Nochmal", Feedback.wrong, Modifier.weight(1f)) { grade(Grade.AGAIN) }
                    GradeButton("Schwer", Feedback.almost, Modifier.weight(1f)) { grade(Grade.HARD) }
                    GradeButton("Gut", Feedback.good, Modifier.weight(1f)) { grade(Grade.GOOD) }
                    GradeButton("Leicht", MaterialTheme.colorScheme.primary, Modifier.weight(1f)) { grade(Grade.EASY) }
                }
            }
        }
    }
}

@Composable
private fun GradeButton(text: String, color: Color, modifier: Modifier, onClick: () -> Unit) {
    Button(
        onClick = onClick,
        modifier = modifier.height(56.dp),
        colors = ButtonDefaults.buttonColors(containerColor = color),
        contentPadding = androidx.compose.foundation.layout.PaddingValues(4.dp),
    ) { Text(text, maxLines = 1) }
}
