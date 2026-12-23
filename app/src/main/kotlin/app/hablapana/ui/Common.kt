package app.hablapana.ui

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.RowScope
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Button
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.CoroutineStart
import kotlinx.coroutines.Job
import kotlinx.coroutines.launch
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.AnnotatedString
import androidx.compose.ui.text.SpanStyle
import androidx.compose.ui.text.buildAnnotatedString
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.withStyle
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.runtime.collectAsState
import app.hablapana.core.Lang
import app.hablapana.core.Segment

@Composable
fun BigButton(text: String, onClick: () -> Unit, modifier: Modifier = Modifier, enabled: Boolean = true) {
    Button(onClick = onClick, enabled = enabled, modifier = modifier.fillMaxWidth().height(56.dp)) {
        Text(text, style = MaterialTheme.typography.titleMedium)
    }
}

@Composable
fun SmallButton(text: String, onClick: () -> Unit, modifier: Modifier = Modifier, enabled: Boolean = true) {
    OutlinedButton(onClick = onClick, enabled = enabled, modifier = modifier.height(48.dp)) { Text(text) }
}

@Composable
fun ButtonRow(content: @Composable RowScope.() -> Unit) {
    Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) { content() }
}

/** Erklärtext: Spanisches fett und farbig hervorgehoben. */
fun transcript(segments: List<Segment>, accent: Color, highlight: Color, current: Int = -1): AnnotatedString =
    buildAnnotatedString {
        segments.forEachIndexed { i, seg ->
            if (i > 0) append(" ")
            val base = if (seg.lang == Lang.ES) SpanStyle(fontWeight = FontWeight.Bold, color = accent) else SpanStyle()
            val style = if (i == current) base.merge(SpanStyle(background = highlight)) else base
            withStyle(style) { append(seg.text) }
        }
    }

/** Spielt Audio in einer Coroutine; ein neuer Aufruf bricht den vorigen ab. */
class Player(private val scope: CoroutineScope) {
    var job by mutableStateOf<Job?>(null)
        private set
    val isPlaying: Boolean get() = job != null

    fun play(block: suspend () -> Unit) {
        job?.cancel()
        val j = scope.launch(start = CoroutineStart.LAZY) { block() }
        j.invokeOnCompletion { if (job === j) job = null }
        job = j
        j.start()
    }

    fun stop() {
        job?.cancel()
        job = null
    }
}

@Composable
fun rememberPlayer(): Player {
    val scope = rememberCoroutineScope()
    return remember { Player(scope) }
}

/** Meldet jeden Sprechversuch (Satz, Vorgabe, Ergebnis) für die automatische Liste der Problemstellen. */
val LocalAttempts = androidx.compose.runtime.staticCompositionLocalOf<(String, String, app.hablapana.core.AnswerMatcher.Result) -> Unit> { { _, _, _ -> } }

/** Leise-Modus: speichert eine Selbstbewertung (Schlüssel der Aufgabe im täglichen Mix, oder null). */
val LocalQuiet = androidx.compose.runtime.staticCompositionLocalOf<(String?, app.hablapana.core.SelfRating) -> Unit> { { _, _ -> } }

/** 🤫-Schalter für die obere Leiste: Leise-Modus an oder aus. */
@androidx.compose.runtime.Composable
fun QuietToggle(app: app.hablapana.HablaApp) {
    val progress by app.progress.state.collectAsState()
    val on = progress.settings.quiet
    androidx.compose.material3.TextButton(onClick = { app.progress.update { it.copy(settings = it.settings.copy(quiet = !on)) } }) {
        androidx.compose.material3.Text(if (on) "🤫 Leise" else "🔈", fontSize = 18.sp)
    }
}

/** Selbstbewertung im Leise-Modus: drei Knöpfe. */
@androidx.compose.runtime.Composable
fun SelfRatingButtons(onRate: (app.hablapana.core.SelfRating) -> Unit) {
    androidx.compose.foundation.layout.Column(verticalArrangement = androidx.compose.foundation.layout.Arrangement.spacedBy(8.dp)) {
        androidx.compose.material3.Text("Gewusst?", style = androidx.compose.material3.MaterialTheme.typography.labelLarge)
        androidx.compose.foundation.layout.Row(horizontalArrangement = androidx.compose.foundation.layout.Arrangement.spacedBy(8.dp)) {
            SmallButton("✅ Ja", { onRate(app.hablapana.core.SelfRating.KNEW) }, Modifier.weight(1f))
            SmallButton("🟡 Fast", { onRate(app.hablapana.core.SelfRating.ALMOST) }, Modifier.weight(1f))
            SmallButton("❌ Nein", { onRate(app.hablapana.core.SelfRating.MISSED) }, Modifier.weight(1f))
        }
    }
}

/** Hinweis in Bereichen, die die eigene Stimme brauchen (Nachsprechen, Sprechprobe), wenn der Leise-Modus an ist. */
@androidx.compose.runtime.Composable
fun QuietNotice(app: app.hablapana.HablaApp, what: String) {
    val progress by app.progress.state.collectAsState()
    if (!progress.settings.quiet) return
    androidx.compose.material3.Card(colors = androidx.compose.material3.CardDefaults.cardColors(
        containerColor = androidx.compose.material3.MaterialTheme.colorScheme.secondaryContainer)) {
        androidx.compose.foundation.layout.Column(Modifier.padding(14.dp), verticalArrangement = androidx.compose.foundation.layout.Arrangement.spacedBy(8.dp)) {
            Text("🤫 Leise-Modus ist an. $what braucht deine Stimme. Am besten später laut, oder schalte den Leise-Modus hier aus.")
            SmallButton("Leise-Modus ausschalten", { app.progress.update { it.copy(settings = it.settings.copy(quiet = false)) } })
        }
    }
}
