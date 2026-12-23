package app.hablapana.ui

import app.hablapana.core.Language
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.key
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateListOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import app.hablapana.audio.Listener
import app.hablapana.audio.Speaker
import app.hablapana.core.Lang
import app.hablapana.core.Patterns
import app.hablapana.core.Step

// ---------------------------------------------------------------- Entdecke das Muster

@Composable
fun DiscoverStep(step: Step.Discover, speaker: Speaker, onResult: (Boolean) -> Unit, onNext: () -> Unit) {
    val player = rememberPlayer()
    val order = remember(step) { step.options.indices.shuffled() }
    var chosen by remember { mutableStateOf<Int?>(null) }

    StepLayout(buttons = { BigButton("Weiter", onNext, enabled = chosen != null) }) {
        Label("🔍 Entdecke das Muster")
        Text("Schau dir die Beispiele an. Tipp drauf, um sie zu hören.")
        step.examples.forEach { ex ->
            Card(Modifier.fillMaxWidth().clickable { player.play { speaker.speak(ex.es, Lang.ES) } }) {
                Column(Modifier.padding(horizontal = 14.dp, vertical = 10.dp)) {
                    Text(ex.es, style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold,
                        color = MaterialTheme.colorScheme.primary)
                    Text(ex.de)
                }
            }
        }
        Text(step.question, style = MaterialTheme.typography.titleLarge)
        order.forEach { i ->
            val o = step.options[i]
            val state = when { chosen == null -> null; i == step.answer -> true; i == chosen -> false; else -> null }
            ChoiceButton(o, state) {
                if (chosen == null) {
                    chosen = i
                    onResult(i == step.answer)
                }
            }
        }
        chosen?.let { c ->
            ResultLine(c == step.answer, good = "✅ Genau, du hast das Muster erkannt!", bad = "❌ Nicht ganz. Schau nochmal genau hin:")
            if (step.explanation.isNotBlank()) Text(step.explanation)
        }
    }
}

// ---------------------------------------------------------------- Satzbaukasten

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun PatternStep(step: Step.Pattern, speaker: Speaker, listener: Listener, autoPlay: Boolean, onNext: () -> Unit, quiet: Boolean = false) {
    val player = rememberPlayer()
    val sentences = remember { Patterns.generate(step) }
    var index by remember { mutableIntStateOf(-1) }

    if (index < 0) {
        StepLayout(buttons = { BigButton("Los: ${sentences.size} neue Sätze bauen", { index = 0 }) }) {
            Label("🧱 Satzbaukasten · ${step.title}")
            Card(
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.primaryContainer),
                modifier = Modifier.fillMaxWidth(),
            ) {
                Text(step.formula, modifier = Modifier.padding(16.dp),
                    style = MaterialTheme.typography.titleLarge, fontWeight = FontWeight.Bold)
            }
            Text("Mit diesen Bausteinen baust du gleich Sätze, die du so noch nie gehört hast. Tipp auf einen Baustein, um ihn zu hören.")
            step.slots.values.forEach { options ->
                FlowRow(horizontalArrangement = Arrangement.spacedBy(6.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
                    options.forEach { o ->
                        Card(Modifier.clickable { player.play { speaker.speak(o.es, Lang.ES) } }) {
                            Column(Modifier.padding(horizontal = 10.dp, vertical = 6.dp)) {
                                Text(o.es, fontWeight = FontWeight.Bold, color = MaterialTheme.colorScheme.primary)
                                Text(o.de, style = MaterialTheme.typography.bodySmall)
                            }
                        }
                    }
                }
            }
        }
    } else {
        key(index) {
            PracticeStep(
                step = sentences[index],
                speaker = speaker,
                listener = listener,
                autoPlay = autoPlay,
                label = "🧱 Neuer Satz ${index + 1} von ${sentences.size} · sag auf ${Language.current.name}:",
                onNext = { if (index < sentences.lastIndex) index++ else onNext() },
                quiet = quiet,
            )
        }
    }
}

// ---------------------------------------------------------------- Erzähl mal

@Composable
fun SpeakStep(step: Step.Speak, speaker: Speaker, listener: Listener, onNext: () -> Unit, quiet: Boolean = false) {
    val player = rememberPlayer()
    val said = remember { mutableStateListOf<String>() }
    var showExample by remember { mutableStateOf(false) }
    // Leise-Modus: Punkte der Checkliste selbst abhaken
    val ticked = remember { mutableStateListOf<Int>() }
    val done = if (quiet) ticked.toSet() else Patterns.checked(step, said)
    val all = done.size == step.checks.size

    val mic = rememberMic(listener, longForm = true) { alternatives ->
        // Die Alternative nehmen, die am meisten Punkte der Checkliste trifft
        val best = alternatives.maxByOrNull { Patterns.checked(step, said + it).size } ?: alternatives.first()
        said.add(best)
    }

    StepLayout(buttons = {
        if (mic.listening) {
            BigButton("Abbrechen", { mic.cancel() })
        } else {
            if (!quiet) BigButton(if (said.isEmpty()) "🎤 Erzählen" else "🎤 Weitererzählen", { player.stop(); mic.start() })
            ButtonRow {
                SmallButton("💡 Beispiel", {
                    showExample = true
                    player.play { speaker.speak(step.example, Lang.ES) }
                }, Modifier.weight(1f))
                SmallButton("Weiter", onNext, Modifier.weight(1f))
            }
        }
    }) {
        Label("🗣️ Erzähl mal · sprich frei, Satz für Satz")
        Text(step.situation, style = MaterialTheme.typography.titleMedium)
        Text(if (quiet) "🤫 Erzähl im Kopf oder flüsternd und tipp an, was du schon drin hattest."
            else "Sprich ein, zwei Sätze, dann tipp wieder aufs Mikrofon. Die Liste hakt ab, was schon drin war.",
            style = MaterialTheme.typography.bodySmall)
        Card(Modifier.fillMaxWidth()) {
            Column(Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
                step.checks.forEachIndexed { i, c ->
                    Row(verticalAlignment = Alignment.CenterVertically,
                        modifier = if (quiet) Modifier.fillMaxWidth().clickable { if (i in ticked) ticked.remove(i) else ticked.add(i) } else Modifier) {
                        Text(if (i in done) "✅" else "⬜")
                        Text(c.label, modifier = Modifier.padding(start = 8.dp),
                            fontWeight = if (i in done) FontWeight.Bold else FontWeight.Normal)
                    }
                }
            }
        }
        MicStatus(mic)
        if (said.isNotEmpty()) {
            Label("Das hast du gesagt")
            said.forEach { Text("„$it“", fontStyle = FontStyle.Italic) }
        }
        if (all) {
            ResultLine(true, good = "🎉 ${Language.current.phrases.excellent} Alles drin. Du sprichst frei ${Language.current.name}!")
        } else if (said.isNotEmpty()) {
            Text("${done.size} von ${step.checks.size} geschafft. Erzähl einfach weiter!", color = MaterialTheme.colorScheme.secondary)
        }
        if (showExample) {
            SolutionCard(step.example)
        }
    }
}
