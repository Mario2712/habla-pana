package app.hablapana.ui

import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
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
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.key
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateMapOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import app.hablapana.HablaApp
import app.hablapana.audio.Listener
import app.hablapana.core.Exercises
import app.hablapana.core.Lesson

/** Übungsmix: abwechslungsreiche Aufgaben zu einer Lektion, jedes Mal neu gemischt. */
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ExerciseScreen(app: HablaApp, lesson: Lesson, onExit: () -> Unit) {
    val progress by app.progress.state.collectAsState()
    val context = LocalContext.current
    val listener = remember { Listener(context) }
    val names = remember(lesson.id) { Exercises.names(lesson) }
    var round by remember { mutableIntStateOf(0) }
    val tasks = remember(round) { Exercises.mix(lesson) }
    var index by remember(round) { mutableIntStateOf(0) }
    val results = remember(round) { mutableStateMapOf<Int, Boolean>() }
    var finished by remember(round) { mutableStateOf(false) }

    Scaffold(
        topBar = {
            TopAppBar(
                navigationIcon = { IconButton(onClick = onExit) { Icon(Icons.Filled.Close, contentDescription = "Schließen") } },
                title = {
                    Column {
                        Text("🎯 Übungsmix · Lektion ${lesson.number}", style = MaterialTheme.typography.titleMedium)
                        LinearProgressIndicator(
                            progress = { if (finished) 1f else (index + 1f) / tasks.size },
                            modifier = Modifier.fillMaxWidth().padding(top = 6.dp, end = 16.dp),
                        )
                    }
                },
            )
        },
    ) { padding ->
        Box(Modifier.fillMaxSize().padding(padding)) {
            if (finished) {
                val right = results.values.count { it }
                StepLayout(buttons = {
                    BigButton("🔁 Neuer Mix", { round++ })
                    SmallButton("Zur Übersicht", onExit, Modifier.fillMaxWidth())
                }) {
                    Spacer(Modifier.height(60.dp))
                    Text(
                        when {
                            right == results.size -> "¡Perfecto!"
                            right >= results.size * 0.7 -> "¡Chévere!"
                            else -> "¡Vamos, pana!"
                        },
                        style = MaterialTheme.typography.displaySmall, fontWeight = FontWeight.Bold,
                        color = MaterialTheme.colorScheme.primary, textAlign = TextAlign.Center, modifier = Modifier.fillMaxWidth(),
                    )
                    Text("$right von ${results.size} Aufgaben auf Anhieb richtig.",
                        style = MaterialTheme.typography.titleLarge, textAlign = TextAlign.Center, modifier = Modifier.fillMaxWidth())
                    Text(
                        if (right == results.size) "Du hast Lektion ${lesson.number} voll im Griff."
                        else "Jeder Mix ist anders. Noch eine Runde?",
                        textAlign = TextAlign.Center, modifier = Modifier.fillMaxWidth(),
                    )
                }
            } else {
                key(round, index) {
                    StepView(
                        step = tasks[index],
                        speaker = app.speaker,
                        listener = listener,
                        settings = progress.settings,
                        names = names,
                        onResult = { ok -> if (index !in results) results[index] = ok },
                        onNext = { if (index < tasks.lastIndex) index++ else finished = true },
                    )
                }
            }
        }
    }
}
