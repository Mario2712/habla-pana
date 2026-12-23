package app.hablapana.ui

import app.hablapana.core.Language
import android.Manifest
import android.content.pm.PackageManager
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateListOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.rememberUpdatedState
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.core.content.ContextCompat
import app.hablapana.audio.Heard
import app.hablapana.audio.Listener
import app.hablapana.audio.Speaker
import app.hablapana.core.AnswerMatcher
import app.hablapana.core.Exercises
import app.hablapana.core.GAP
import app.hablapana.core.Lang
import app.hablapana.core.Step
import app.hablapana.ui.theme.Feedback
import kotlinx.coroutines.Job
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch

/** Mikrofon mit Berechtigungsabfrage; liefert die erkannten Alternativen an [onHeard]. */
class MicState {
    var listening by mutableStateOf(false)
    var open by mutableStateOf(false)
    var error by mutableStateOf<String?>(null)
    var start: () -> Unit = {}
    var cancel: () -> Unit = {}
}

@Composable
fun rememberMic(listener: Listener, longForm: Boolean = false, onHeard: (List<String>) -> Unit): MicState {
    val context = LocalContext.current
    val scope = rememberCoroutineScope()
    val state = remember { MicState() }
    val latest by rememberUpdatedState(onHeard)
    var job by remember { mutableStateOf<Job?>(null) }

    fun listen() {
        state.error = null
        state.open = false
        state.listening = true
        job = scope.launch {
            val heard = listener.listen(longForm = longForm, onReady = { state.open = true })
            state.listening = false
            when (heard) {
                is Heard.Text -> latest(heard.alternatives)
                is Heard.Failed -> state.error = heard.message
            }
        }
    }
    val permission = rememberLauncherForActivityResult(ActivityResultContracts.RequestPermission()) { granted ->
        if (granted) listen() else state.error = "Ohne Mikrofon geht diese Übung leider nicht."
    }
    state.start = {
        val granted = ContextCompat.checkSelfPermission(context, Manifest.permission.RECORD_AUDIO) ==
            PackageManager.PERMISSION_GRANTED
        if (granted) listen() else permission.launch(Manifest.permission.RECORD_AUDIO)
    }
    state.cancel = {
        job?.cancel()
        state.listening = false
    }
    return state
}

@Composable
internal fun MicStatus(mic: MicState) {
    if (mic.listening) {
        Text(if (mic.open) "🎤 Ich höre zu …" else "Mikrofon startet …",
            color = MaterialTheme.colorScheme.primary, style = MaterialTheme.typography.titleMedium)
    }
    mic.error?.let { Text(it, color = Feedback.wrong) }
}

@Composable
internal fun ResultLine(ok: Boolean, good: String = "✅ ${Language.current.phrases.veryGood}", bad: String = "❌ Nicht ganz.") {
    Text(if (ok) good else bad, color = if (ok) Feedback.good else Feedback.wrong,
        style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
}

@Composable
internal fun SolutionCard(es: String, de: String? = null, note: String? = null) {
    Card(colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.primaryContainer), modifier = Modifier.fillMaxWidth()) {
        Column(Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(4.dp)) {
            Text(es, style = MaterialTheme.typography.titleLarge, fontWeight = FontWeight.Bold)
            de?.let { Text(it, fontStyle = FontStyle.Italic) }
            note?.let { Text(it, style = MaterialTheme.typography.bodyMedium) }
        }
    }
}

/** Antwortknopf, der nach der Wahl grün/rot gefärbt wird. */
@Composable
internal fun ChoiceButton(text: String, state: Boolean?, onClick: () -> Unit) {
    val color: Color? = when (state) { true -> Feedback.good; false -> Feedback.wrong; null -> null }
    OutlinedButton(
        onClick = onClick,
        modifier = Modifier.fillMaxWidth().heightIn(min = 52.dp),
        border = if (color != null) BorderStroke(2.dp, color) else ButtonDefaults.outlinedButtonBorder(true),
        colors = if (color != null) ButtonDefaults.outlinedButtonColors(containerColor = color.copy(alpha = 0.15f))
        else ButtonDefaults.outlinedButtonColors(),
    ) { Text(text, style = MaterialTheme.typography.titleMedium, textAlign = TextAlign.Center) }
}

// ---------------------------------------------------------------- Satzbau

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun BuildStep(step: Step.Build, names: Set<String>, speaker: Speaker, onResult: (Boolean) -> Unit, onNext: () -> Unit) {
    val player = rememberPlayer()
    LaunchedEffect(Unit) { if (step.listen) player.play { speaker.speak(step.es, Lang.ES) } }
    val pool = remember { (Exercises.tiles(step.es, names) + step.extra).shuffled() }
    val chosen = remember { mutableStateListOf<Int>() }
    var checked by remember { mutableStateOf<Boolean?>(null) }

    StepLayout(buttons = {
        when (checked) {
            null -> BigButton("Prüfen", {
                val ok = Exercises.isCorrectOrder(chosen.map { pool[it] }, step.es)
                checked = ok
                onResult(ok)
                player.play { speaker.speak(step.es, Lang.ES) }
            }, enabled = chosen.isNotEmpty())
            true -> BigButton("Weiter", onNext)
            false -> {
                ButtonRow {
                    SmallButton("Nochmal versuchen", { chosen.clear(); checked = null }, Modifier.weight(1f))
                }
                BigButton("Weiter", onNext)
            }
        }
    }) {
        if (step.listen) {
            Label("✍️ Diktat · hör zu und setz den Satz zusammen")
            ButtonRow {
                SmallButton("🔊 Nochmal", { player.play { speaker.speak(step.es, Lang.ES) } }, Modifier.weight(1f))
                SmallButton("🐢 Langsam", { player.play { speaker.speak(step.es, Lang.ES, slow = true) } }, Modifier.weight(1f))
            }
        } else {
            Label("🧩 Satzbau · tippe die Wörter in der richtigen Reihenfolge")
            Text(step.de, style = MaterialTheme.typography.headlineSmall)
        }
        Card(Modifier.fillMaxWidth().heightIn(min = 72.dp)) {
            FlowRow(Modifier.padding(10.dp), horizontalArrangement = Arrangement.spacedBy(6.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
                chosen.forEachIndexed { pos, i ->
                    Tile(pool[i], enabled = checked == null) { chosen.removeAt(pos) }
                }
            }
        }
        FlowRow(horizontalArrangement = Arrangement.spacedBy(6.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
            pool.indices.filter { it !in chosen }.forEach { i ->
                Tile(pool[i], enabled = checked == null) { chosen.add(i) }
            }
        }
        checked?.let { ok ->
            ResultLine(ok, bad = "❌ Nicht ganz. So ist's richtig:")
            SolutionCard(step.es)
            if (step.listen) Text(step.de, style = MaterialTheme.typography.bodyMedium, color = MaterialTheme.colorScheme.onSurfaceVariant)
        }
    }
}

@Composable
private fun Tile(text: String, enabled: Boolean, onClick: () -> Unit) {
    OutlinedButton(onClick = onClick, enabled = enabled) { Text(text, style = MaterialTheme.typography.titleMedium) }
}

// ---------------------------------------------------------------- Paare finden

@Composable
fun MatchStep(step: Step.Match, speaker: Speaker, onResult: (Boolean) -> Unit, onNext: () -> Unit) {
    val player = rememberPlayer()
    val left = remember { step.pairs.indices.shuffled() }
    val right = remember { step.pairs.indices.shuffled() }
    val matched = remember { mutableStateListOf<Int>() }
    var selected by remember { mutableStateOf<Int?>(null) }
    var wrong by remember { mutableStateOf<Int?>(null) }
    var mistakes by remember { mutableIntStateOf(0) }
    val done = matched.size == step.pairs.size

    LaunchedEffect(wrong) { if (wrong != null) { delay(600); wrong = null } }
    LaunchedEffect(done) { if (done) onResult(mistakes == 0) }

    StepLayout(buttons = { BigButton("Weiter", onNext, enabled = done) }) {
        Label("🔗 Paare finden · erst ${Language.current.name}, dann Deutsch antippen")
        Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
            Column(Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                left.forEach { i ->
                    PairButton(step.pairs[i].es, matched = i in matched, selected = selected == i, wrong = false) {
                        if (i !in matched) {
                            selected = i
                            player.play { speaker.speak(step.pairs[i].es, Lang.ES) }
                        }
                    }
                }
            }
            Column(Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                right.forEach { j ->
                    PairButton(step.pairs[j].de, matched = j in matched, selected = false, wrong = wrong == j) {
                        val s = selected ?: return@PairButton
                        if (j in matched) return@PairButton
                        if (s == j) {
                            matched.add(j)
                            selected = null
                        } else {
                            mistakes++
                            wrong = j
                        }
                    }
                }
            }
        }
        if (done) ResultLine(mistakes == 0, good = "✅ Alle Paare gefunden!", bad = "✅ Geschafft! ($mistakes Fehlversuche)")
    }
}

@Composable
private fun PairButton(text: String, matched: Boolean, selected: Boolean, wrong: Boolean, onClick: () -> Unit) {
    val color = when {
        matched -> Feedback.good
        wrong -> Feedback.wrong
        selected -> MaterialTheme.colorScheme.primary
        else -> null
    }
    OutlinedButton(
        onClick = onClick,
        modifier = Modifier.fillMaxWidth().heightIn(min = 56.dp),
        border = if (color != null) BorderStroke(2.dp, color) else ButtonDefaults.outlinedButtonBorder(true),
        colors = if (color != null) ButtonDefaults.outlinedButtonColors(containerColor = color.copy(alpha = 0.15f))
        else ButtonDefaults.outlinedButtonColors(),
    ) { Text(text, textAlign = TextAlign.Center) }
}

// ---------------------------------------------------------------- Hören und wählen

@Composable
fun ListenStep(step: Step.Listen, speaker: Speaker, onResult: (Boolean) -> Unit, onNext: () -> Unit) {
    val player = rememberPlayer()
    val order = remember(step) { step.options.indices.shuffled() }
    var chosen by remember { mutableStateOf<Int?>(null) }
    LaunchedEffect(Unit) { player.play { speaker.speak(step.es, Lang.ES, region = step.region) } }

    StepLayout(buttons = { BigButton("Weiter", onNext, enabled = chosen != null) }) {
        Label("👂 Hören und wählen · was bedeutet das?")
        ButtonRow {
            SmallButton("🔊 Nochmal", { player.play { speaker.speak(step.es, Lang.ES, region = step.region) } }, Modifier.weight(1f))
            SmallButton("🐢 Langsam", { player.play { speaker.speak(step.es, Lang.ES, slow = true, region = step.region) } }, Modifier.weight(1f))
        }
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
            ResultLine(c == step.answer)
            SolutionCard(step.es, step.options[step.answer])
        }
    }
}

// ---------------------------------------------------------------- Lückentext

@Composable
fun GapStep(step: Step.Gap, speaker: Speaker, onResult: (Boolean) -> Unit, onNext: () -> Unit) {
    val player = rememberPlayer()
    val order = remember(step) { step.options.indices.shuffled() }
    var chosen by remember { mutableStateOf<Int?>(null) }

    StepLayout(buttons = { BigButton("Weiter", onNext, enabled = chosen != null) }) {
        Label("✏️ Lückentext · welches Wort fehlt?")
        Text(step.de, style = MaterialTheme.typography.titleMedium, fontStyle = FontStyle.Italic)
        Text(
            if (chosen == null) step.es.replace(GAP, "＿＿＿") else step.solved,
            style = MaterialTheme.typography.headlineSmall,
            fontWeight = FontWeight.Bold,
            color = MaterialTheme.colorScheme.primary,
        )
        order.forEach { i ->
            val o = step.options[i]
            val state = when { chosen == null -> null; i == step.answer -> true; i == chosen -> false; else -> null }
            ChoiceButton(o, state) {
                if (chosen == null) {
                    chosen = i
                    onResult(i == step.answer)
                    player.play { speaker.speak(step.solved, Lang.ES) }
                }
            }
        }
        chosen?.let { c ->
            ResultLine(c == step.answer)
            if (step.explanation.isNotBlank()) Text(step.explanation)
        }
    }
}

// ---------------------------------------------------------------- Antworten

@Composable
fun RespondStep(step: Step.Respond, speaker: Speaker, listener: Listener, onResult: (Boolean) -> Unit, onNext: () -> Unit, quiet: Boolean = false, quietKey: String? = null) {
    val player = rememberPlayer()
    var heard by remember { mutableStateOf<String?>(null) }
    var ok by remember { mutableStateOf<Boolean?>(null) }
    var reported by remember { mutableStateOf(false) }
    var showTip by remember { mutableStateOf(false) }
    val canListen = remember { listener.isAvailable() }
    val pitch = if (step.female) 1.25f else 0.85f
    val ask = { player.play { speaker.speak(step.prompt, Lang.ES, pitch = pitch) } }
    val recordQuiet = LocalQuiet.current
    fun rate(r: app.hablapana.core.SelfRating) {
        if (!reported) { reported = true; onResult(r != app.hablapana.core.SelfRating.MISSED) }
        recordQuiet(quietKey, r)
        onNext()
    }

    val mic = rememberMic(listener) { alternatives ->
        val good = AnswerMatcher.acceptsResponse(alternatives, step.accepted)
        heard = alternatives.first()
        ok = good
        if (!good) showTip = true
        if (!reported) { reported = true; onResult(good) }
    }
    LaunchedEffect(Unit) { ask() }

    StepLayout(buttons = {
        if (quiet) {
            if (!showTip) BigButton("Beispiel aufdecken", { showTip = true })
            else SelfRatingButtons(::rate)
            SmallButton("🔊 Frage", { ask() }, Modifier.fillMaxWidth())
        } else if (mic.listening) {
            BigButton("Abbrechen", { mic.cancel() })
        } else {
            if (canListen) BigButton(if (heard == null) "🎤 Antworten" else "🎤 Nochmal antworten", { player.stop(); mic.start() })
            ButtonRow {
                SmallButton("🔊 Frage", { ask() }, Modifier.weight(1f))
                if (step.tip.isNotBlank()) SmallButton("💡 Beispiel", { showTip = true; if (!reported) { reported = true; onResult(false) } }, Modifier.weight(1f))
            }
            if (heard != null || showTip || !canListen) BigButton("Weiter", onNext)
        }
    }) {
        Label(if (quiet) "💬 Antworten · 🤫 im Kopf oder flüsternd" else "💬 Antworten · sprich frei")
        Text(step.situation)
        Card(Modifier.fillMaxWidth().clickable { ask() }) {
            Column(Modifier.padding(16.dp)) {
                Text(step.speaker, style = MaterialTheme.typography.labelMedium, color = MaterialTheme.colorScheme.secondary)
                Text(step.prompt, style = MaterialTheme.typography.headlineSmall, fontWeight = FontWeight.Bold)
            }
        }
        MicStatus(mic)
        heard?.let { h ->
            ResultLine(ok == true, good = "✅ ${Language.current.phrases.great} Das passt.", bad = "🟡 Hmm, das habe ich nicht erwartet. Schau dir das Beispiel an.")
            Text("Gehört: „$h“", fontStyle = FontStyle.Italic)
        }
        if (showTip && step.tip.isNotBlank()) {
            Text("💡 ${step.tip}")
        }
    }
}
