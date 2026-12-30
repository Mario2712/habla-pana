package app.hablapana.ui

import app.hablapana.core.Language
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
import androidx.compose.runtime.LaunchedEffect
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
import app.hablapana.data.ProgressRepository
import app.hablapana.core.ChapterTests
import app.hablapana.core.Grade
import app.hablapana.core.ConjugationTrainer
import app.hablapana.core.DailyMix
import app.hablapana.core.NumberDrills
import app.hablapana.core.Training
import app.hablapana.core.Dictation
import app.hablapana.core.DailyTask
import app.hablapana.core.Exercises
import app.hablapana.core.Lesson
import app.hablapana.core.Patterns
import app.hablapana.core.Step
import app.hablapana.core.Reports

/** Übungsmix einer Lektion: abwechslungsreiche Aufgaben, jedes Mal neu gemischt. */
@Composable
fun ExerciseScreen(app: HablaApp, lesson: Lesson, onExit: () -> Unit) {
    TaskScreen(
        app = app,
        title = "🎯 Übungsmix · ${lesson.label}",
        names = remember(lesson.id) { Exercises.names(lesson) },
        makeTasks = { Exercises.mix(lesson) },
        onExit = onExit,
    )
}

/** Satzbaukasten: neue Sätze aus den Mustern aller abgeschlossenen Lektionen. */
@Composable
fun PatternMixScreen(app: HablaApp, lessons: List<Lesson>, onExit: () -> Unit) {
    TaskScreen(
        app = app,
        title = "🧱 Satzbaukasten · alle Muster",
        names = remember { lessons.flatMap { Exercises.names(it) }.toSet() },
        makeTasks = { Patterns.mixAll(lessons) },
        onExit = onExit,
    )
}

/** Training: eine Runde aus einer Kategorie (Fragen, Personen, Zahlen, Fehlerjagd). */
@Composable
fun TrainingRoundScreen(app: HablaApp, category: String, title: String, reached: Int, onExit: () -> Unit) {
    TaskScreen(
        app = app,
        title = title,
        names = emptySet(),
        makeTasks = {
            if (category == "zahlen") NumberDrills.round(reached)
            else Training.round(app.training.drills, category, reached)
        },
        onExit = onExit,
    )
}

/** Kapiteltest: rund 44 Aufgaben in sechs Teilen, mit Rückblick auf frühere Kapitel; Auswertung je Teil, Lektion und Wort. */
@Composable
fun ChapterTestScreen(app: HablaApp, chapter: String, lessons: List<Lesson>, onExit: () -> Unit) {
    val today = remember { ProgressRepository.today() }
    val current = remember { mutableListOf<DailyTask>() }
    val first = lessons.minOfOrNull { it.number } ?: 0
    val earlier = remember(chapter) { app.lessons.all.filter { !it.isToolbox && it.number < first } }
    val numbers = remember(chapter) { lessons.map { it.number }.toSet() }
    TaskScreen(
        app = app,
        title = "📝 Kapiteltest",
        names = remember { (lessons + earlier).flatMap { Exercises.names(it) }.toSet() },
        makeTasks = {
            val test = ChapterTests.build(lessons, earlier)
            current.clear()
            current.addAll(test)
            test.map { it.step }
        },
        onTaskResult = { i, ok ->
            current.getOrNull(i)?.let { t ->
                app.progress.update { p ->
                    when {
                        // Wörter: in die Lernkarten
                        t.key.startsWith("c:") -> p.cards[t.key.removePrefix("c:")]?.let { c -> p.withReview(c, if (ok) Grade.GOOD else Grade.AGAIN, today) } ?: p
                        // Diktat und Satzbau: gleicher Satz wie im Mix
                        t.key.startsWith("d:") || t.key.startsWith("b:") -> p.withItemResult(t.key.substring(2), ok, today)
                        // Überschriften, Paare finden, Satzbaukasten: nicht im Mix
                        t.key.startsWith("s:") || t.key.startsWith("m:") || t.key.startsWith("pa:") -> p
                        else -> p.withItemResult(t.key, ok, today)
                    }
                }
            }
        },
        onFinishedResults = { results ->
            val pct = ChapterTests.percent(results)
            app.progress.update { p -> p.copy(chapterTests = p.chapterTests + (chapter to maxOf(pct, p.chapterTests[chapter] ?: 0))) }
        },
        againLabel = "🔁 Test wiederholen",
        summary = { results ->
            fun mark(right: Int, total: Int) = if (right == total) "✅" else if (right * 2 >= total) "🟡" else "🔁"
            Text("$chapter · ${ChapterTests.percent(results)} %", fontWeight = FontWeight.Bold, textAlign = TextAlign.Center, modifier = Modifier.fillMaxWidth())
            Text("Nach Teilen", style = MaterialTheme.typography.labelLarge, modifier = Modifier.fillMaxWidth())
            ChapterTests.byPart(current, results).forEach { (part, r) ->
                Text("${mark(r.first, r.second)} ${part.title}: ${r.first} von ${r.second}", modifier = Modifier.fillMaxWidth())
            }
            val by = ChapterTests.byLesson(current, results, numbers)
            Text("Nach Lektionen", style = MaterialTheme.typography.labelLarge, modifier = Modifier.fillMaxWidth())
            by.forEach { (n, r) ->
                val title = lessons.firstOrNull { it.number == n }?.title.orEmpty()
                Text("${mark(r.first, r.second)} Lektion $n · $title: ${r.first} von ${r.second}", modifier = Modifier.fillMaxWidth())
            }
            val missed = ChapterTests.missedWords(current, results)
            if (missed.isNotEmpty()) {
                Text("Wörter zum Wiederholen: " + missed.joinToString(", "), modifier = Modifier.fillMaxWidth())
            }
            if (results.values.any { !it }) {
                Text("Was nicht geklappt hat, kommt ab morgen verstärkt im täglichen Mix und bei den Wörtern.", style = MaterialTheme.typography.bodySmall,
                    textAlign = TextAlign.Center, modifier = Modifier.fillMaxWidth())
            }
        },
        onExit = onExit,
    )
}

/** Konjugationstrainer: Verbformen der Zeiten, die schon dran waren. */
@Composable
fun ConjugationScreen(app: HablaApp, upTo: Int, onExit: () -> Unit) {
    TaskScreen(
        app = app,
        title = "🏋️ Konjugationstrainer",
        names = emptySet(),
        makeTasks = { ConjugationTrainer.round(app.grammar.verbs, upTo) },
        onExit = onExit,
    )
}

/** Diktat: zehn Sätze aus den abgeschlossenen Lektionen hören und zusammensetzen. */
@Composable
fun DictationScreen(app: HablaApp, lessons: List<Lesson>, onExit: () -> Unit) {
    TaskScreen(
        app = app,
        title = "✍️ Diktat",
        names = remember { lessons.flatMap { Exercises.names(it) }.toSet() },
        makeTasks = { Dictation.pick(lessons) },
        onExit = onExit,
    )
}

/**
 * Täglicher Mix: Aufgaben aus allen abgeschlossenen Lektionen, fällige zuerst.
 * Jedes Ergebnis fließt in die Lernkartei des Mixes ein.
 */
@Composable
fun DailyMixScreen(app: HablaApp, lessons: List<Lesson>, onExit: () -> Unit) {
    val today = remember { ProgressRepository.today() }
    val current = remember { mutableListOf<DailyTask>() }
    TaskScreen(
        app = app,
        title = "☀️ Täglicher Mix",
        names = remember { lessons.flatMap { Exercises.names(it) }.toSet() },
        makeTasks = {
            val reached = app.progress.state.value.reachedLesson(app.lessons.all)
            val mix = DailyMix.build(lessons + Training.asLesson(app.training.drills, reached), app.progress.state.value.items, today, quiet = app.progress.state.value.quiet)
            current.clear()
            current.addAll(mix)
            mix.map { it.step }
        },
        onTaskResult = { i, ok ->
            current.getOrNull(i)?.let { t -> app.progress.update { it.withItemResult(t.key, ok, today) } }
        },
        onFinished = { app.progress.update { it.copy(dailyDone = today) } },
        onExit = onExit,
    )
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun TaskScreen(
    app: HablaApp,
    title: String,
    names: Set<String>,
    makeTasks: () -> List<Step>,
    onExit: () -> Unit,
    onTaskResult: (Int, Boolean) -> Unit = { _, _ -> },
    onFinished: () -> Unit = {},
    onFinishedResults: (Map<Int, Boolean>) -> Unit = {},
    summary: (@Composable (Map<Int, Boolean>) -> Unit)? = null,
    againLabel: String = "🔁 Neuer Mix",
) {
    val progress by app.progress.state.collectAsState()
    val context = LocalContext.current
    val listener = remember { Listener(context) }
    var round by remember { mutableIntStateOf(0) }
    val tasks = remember(round) { makeTasks() }
    var index by remember(round) { mutableIntStateOf(0) }
    val results = remember(round) { mutableStateMapOf<Int, Boolean>() }
    var finished by remember(round) { mutableStateOf(false) }
    LaunchedEffect(round, finished) { if (finished) { onFinished(); onFinishedResults(results.toMap()) } }

    Scaffold(
        topBar = {
            TopAppBar(
                navigationIcon = { IconButton(onClick = onExit) { Icon(Icons.Filled.Close, contentDescription = "Schließen") } },
                actions = {
                    if (!finished) QuietToggle(app)
                    if (!finished && tasks.isNotEmpty()) {
                        val (es, de) = Reports.describe(tasks[index])
                        ReportButton(app, "$title, Aufgabe ${index + 1}", es, de)
                    }
                },
                title = {
                    Column {
                        Text(title, style = MaterialTheme.typography.titleMedium)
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
                    BigButton(againLabel, { round++ })
                    SmallButton("Zur Übersicht", onExit, Modifier.fillMaxWidth())
                }) {
                    Spacer(Modifier.height(60.dp))
                    Text(
                        when {
                            right == results.size -> Language.current.phrases.perfect
                            right >= results.size * 0.7 -> Language.current.phrases.great
                            else -> Language.current.phrases.letsGo
                        },
                        style = MaterialTheme.typography.displaySmall, fontWeight = FontWeight.Bold,
                        color = MaterialTheme.colorScheme.primary, textAlign = TextAlign.Center, modifier = Modifier.fillMaxWidth(),
                    )
                    Text("$right von ${results.size} Aufgaben auf Anhieb richtig.",
                        style = MaterialTheme.typography.titleLarge, textAlign = TextAlign.Center, modifier = Modifier.fillMaxWidth())
                    Text(
                        if (right == results.size) "Du hast das voll im Griff."
                        else "Jeder Mix ist anders. Noch eine Runde?",
                        textAlign = TextAlign.Center, modifier = Modifier.fillMaxWidth(),
                    )
                    summary?.invoke(results.toMap())
                }
            } else {
                key(round, index) {
                    StepView(
                        step = tasks[index],
                        speaker = app.speaker,
                        listener = listener,
                        settings = progress.settings,
                        names = names,
                        onResult = { ok ->
                            if (index !in results) {
                                results[index] = ok
                                onTaskResult(index, ok)
                            }
                        },
                        onNext = { if (index < tasks.lastIndex) index++ else finished = true },
                    )
                }
            }
        }
    }
}
