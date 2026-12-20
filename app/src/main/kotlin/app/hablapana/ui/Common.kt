package app.hablapana.ui

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.RowScope
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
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
