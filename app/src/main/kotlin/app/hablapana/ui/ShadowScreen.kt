package app.hablapana.ui

import app.hablapana.core.Language
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Close
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.LinearProgressIndicator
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
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.SpanStyle
import androidx.compose.ui.text.buildAnnotatedString
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.withStyle
import androidx.compose.ui.unit.dp
import app.hablapana.HablaApp
import app.hablapana.audio.Listener
import app.hablapana.core.Lang
import app.hablapana.core.Lesson
import app.hablapana.core.ShadowWord
import app.hablapana.core.Shadowing
import app.hablapana.ui.theme.Brand
import app.hablapana.ui.theme.Feedback

/** Nachsprechen: Satz in normalem Tempo hören, sofort mitsprechen, Wort für Wort sehen, was ankam. */
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ShadowScreen(app: HablaApp, lessons: List<Lesson>, onExit: () -> Unit) {
    val context = LocalContext.current
    val listener = remember { Listener(context) }
    val player = rememberPlayer()
    val canListen = remember { listener.isAvailable() }
    var round by remember { mutableIntStateOf(0) }
    val sentences = remember(round) { Shadowing.pick(lessons) }
    var index by remember(round) { mutableIntStateOf(0) }
    val scores = remember(round) { mutableStateListOf<Int>() }
    var result by remember(round, index) { mutableStateOf<List<ShadowWord>?>(null) }
    var slower by remember { mutableStateOf(false) }
    var auto by remember { mutableStateOf(true) }
    val finished = index >= sentences.size

    val mic = rememberMic(listener) { alternatives ->
        val s = sentences.getOrNull(index) ?: return@rememberMic
        val words = Shadowing.compare(s.es, alternatives)
        if (result == null) scores += Shadowing.score(words)
        result = words
    }

    fun play(listen: Boolean) {
        val s = sentences.getOrNull(index) ?: return
        mic.cancel()
        player.play {
            app.speaker.speak(s.es, Lang.ES, speed = if (slower) 0.8f else 1.0f)
            if (listen && canListen) mic.start()
        }
    }
    LaunchedEffect(round, index) { if (!finished) play(listen = auto) }

    Scaffold(
        topBar = {
            TopAppBar(
                navigationIcon = { IconButton(onClick = { mic.cancel(); onExit() }) { Icon(Icons.Filled.Close, contentDescription = "Schließen") } },
                title = {
                    Column {
                        Text("🗣️ Nachsprechen", style = MaterialTheme.typography.titleMedium)
                        LinearProgressIndicator(
                            progress = { if (finished) 1f else (index + 1f) / sentences.size.coerceAtLeast(1) },
                            modifier = Modifier.fillMaxWidth().padding(top = 6.dp, end = 16.dp),
                        )
                    }
                },
            )
        },
    ) { padding ->
        Column(
            Modifier.fillMaxSize().padding(padding).verticalScroll(rememberScrollState()).padding(20.dp),
            verticalArrangement = Arrangement.spacedBy(14.dp),
        ) {
            QuietNotice(app, "Nachsprechen")
            if (sentences.isEmpty()) {
                Text("Schließ zuerst eine Lektion ab, dann gibt es hier Sätze zum Nachsprechen.")
                return@Column
            }
            if (finished) {
                val avg = if (scores.isEmpty()) 0 else scores.sum() / scores.size
                Spacer(Modifier.height(40.dp))
                Text(
                    when { avg >= 90 -> Language.current.phrases.excellent; avg >= 70 -> Language.current.phrases.veryGood; else -> Language.current.phrases.letsGo },
                    style = MaterialTheme.typography.displaySmall, fontWeight = FontWeight.Bold,
                    color = MaterialTheme.colorScheme.primary, textAlign = TextAlign.Center, modifier = Modifier.fillMaxWidth(),
                )
                Text("Im Schnitt hat die Spracherkennung $avg % deiner Wörter erkannt.", textAlign = TextAlign.Center, modifier = Modifier.fillMaxWidth())
                Text("Tipp: Sprich nicht langsamer als das Vorbild, sondern im selben Fluss, auch wenn ein Wort verrutscht.",
                    style = MaterialTheme.typography.bodySmall, textAlign = TextAlign.Center, modifier = Modifier.fillMaxWidth())
                BigButton("🔁 Neue Runde", { round++ })
                SmallButton("Zur Übersicht", onExit, Modifier.fillMaxWidth())
                return@Column
            }
            val s = sentences[index]
            Text("Satz ${index + 1} von ${sentences.size} · hören und gleich mitsprechen",
                style = MaterialTheme.typography.labelLarge, color = MaterialTheme.colorScheme.onSurfaceVariant)
            val words = result
            Text(
                if (words == null) buildAnnotatedString { append(s.es) } else buildAnnotatedString {
                    words.forEachIndexed { i, w ->
                        if (i > 0) append(" ")
                        withStyle(SpanStyle(color = if (w.heard) Feedback.good else Feedback.wrong)) { append(w.text) }
                    }
                },
                style = MaterialTheme.typography.headlineSmall, fontWeight = FontWeight.ExtraBold,
            )
            Text(s.de, style = MaterialTheme.typography.bodyMedium, color = MaterialTheme.colorScheme.onSurfaceVariant)
            MicStatus(mic)
            mic.error?.let { Text(it, color = Feedback.wrong) }
            if (words != null) {
                val score = Shadowing.score(words)
                Text(
                    when {
                        score == 100 -> "✅ Alles erkannt!"
                        score >= 70 -> "👍 $score % erkannt. Die roten Wörter nochmal?"
                        else -> "$score % erkannt. Hör nochmal genau hin und sprich mit."
                    },
                    fontWeight = FontWeight.Bold,
                )
            }
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                BigButton(if (mic.listening) "⏹ Fertig" else "🎤 Nachsprechen",
                    { if (mic.listening) mic.cancel() else mic.start() }, Modifier.weight(1f), enabled = canListen)
            }
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                SmallButton("🔊 Nochmal hören", { play(listen = auto) }, Modifier.weight(1f))
                SmallButton("Weiter →", { mic.cancel(); player.stop(); index++ }, Modifier.weight(1f))
            }
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                ToggleChip("🐢 Etwas langsamer", slower) { slower = !slower }
                ToggleChip("🎤 Automatisch zuhören", auto) { auto = !auto }
            }
            if (!canListen) Text("Spracherkennung ist nicht verfügbar. Du kannst trotzdem hören und mitsprechen.",
                style = MaterialTheme.typography.bodySmall)
            Text("Shadowing: Sprich gleich nach dem Vorbild, mit derselben Melodie und demselben Tempo. Das trainiert Aussprache und Sprachfluss.",
                style = MaterialTheme.typography.bodySmall, color = Brand.navyLight)
        }
    }
}
