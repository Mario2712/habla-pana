package app.hablapana.ui

import android.Manifest
import android.content.pm.PackageManager
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ColumnScope
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Close
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.TopAppBar
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.key
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.core.content.ContextCompat
import app.hablapana.HablaApp
import app.hablapana.audio.Heard
import app.hablapana.audio.Listener
import app.hablapana.audio.Speaker
import app.hablapana.core.AnswerMatcher
import app.hablapana.core.Exercises
import app.hablapana.core.Lang
import app.hablapana.core.Lesson
import app.hablapana.core.Settings
import app.hablapana.core.Step
import app.hablapana.data.ProgressRepository
import app.hablapana.ui.theme.Feedback
import kotlinx.coroutines.Job
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun LessonScreen(app: HablaApp, lesson: Lesson, onExit: () -> Unit, onExercises: () -> Unit) {
    val progress by app.progress.state.collectAsState()
    val settings = progress.settings
    val last = lesson.steps.lastIndex
    var index by remember(lesson.id) {
        mutableIntStateOf((app.progress.state.value.position[lesson.id] ?: 0).coerceIn(0, last))
    }
    var finished by remember(lesson.id) { mutableStateOf(false) }
    val context = LocalContext.current
    val listener = remember { Listener(context) }
    val names = remember(lesson.id) { Exercises.names(lesson) }

    fun goTo(i: Int) {
        index = i
        app.progress.update { it.withPosition(lesson.id, i) }
    }

    fun next() {
        val today = ProgressRepository.today()
        val step = lesson.steps[index]
        if (step is Step.Vocab) app.progress.update { it.withWords(step.words, today, lesson) }
        if (index < last) {
            goTo(index + 1)
        } else {
            app.progress.update { it.withWords(lesson.words, today, lesson).withCompleted(lesson.id, today) }
            finished = true
        }
    }

    Scaffold(
        topBar = {
            TopAppBar(
                navigationIcon = {
                    IconButton(onClick = onExit) { Icon(Icons.Filled.Close, contentDescription = "Lektion schließen") }
                },
                title = {
                    Column {
                        Text("Lektion ${lesson.number} · ${lesson.title}", style = MaterialTheme.typography.titleMedium)
                        LinearProgressIndicator(
                            progress = { if (finished) 1f else (index + 1f) / lesson.steps.size },
                            modifier = Modifier.fillMaxWidth().padding(top = 6.dp, end = 16.dp),
                        )
                    }
                },
                actions = {
                    if (!finished && index > 0) TextButton(onClick = { goTo(index - 1) }) { Text("Zurück") }
                },
            )
        },
    ) { padding ->
        Box(Modifier.fillMaxSize().padding(padding)) {
            if (finished) {
                Finished(lesson, onExit, onExercises)
            } else {
                key(index) {
                    StepView(lesson.steps[index], app.speaker, listener, settings, names, onResult = {}, onNext = ::next)
                }
            }
        }
    }
}

@Composable
internal fun StepView(
    step: Step,
    speaker: Speaker,
    listener: Listener,
    settings: Settings,
    names: Set<String>,
    onResult: (Boolean) -> Unit,
    onNext: () -> Unit,
) {
    when (step) {
        is Step.Build -> BuildStep(step, names, speaker, onResult, onNext)
        is Step.Match -> MatchStep(step, speaker, onResult, onNext)
        is Step.Listen -> ListenStep(step, speaker, onResult, onNext)
        is Step.Gap -> GapStep(step, speaker, onResult, onNext)
        is Step.Respond -> RespondStep(step, speaker, listener, onResult, onNext)
        is Step.Section -> SectionStep(step, onNext)
        is Step.Explain -> ExplainStep(step, speaker, settings.autoPlay, onNext)
        is Step.Practice -> PracticeStep(step, speaker, listener, settings.autoPlay, onNext, onResult = onResult)
        is Step.Discover -> DiscoverStep(step, speaker, onResult, onNext)
        is Step.Pattern -> PatternStep(step, speaker, listener, settings.autoPlay, onNext)
        is Step.Speak -> SpeakStep(step, speaker, listener, onNext)
        is Step.Grammar -> GrammarStep(step, speaker, onNext)
        is Step.Vocab -> VocabStep(step, speaker, onNext)
        is Step.Dialog -> DialogStep(step, speaker, settings, onNext)
        is Step.Quiz -> QuizStep(step, onNext)
    }
}

@Composable
internal fun StepLayout(buttons: @Composable ColumnScope.() -> Unit, content: @Composable ColumnScope.() -> Unit) {
    Column(Modifier.fillMaxSize().padding(horizontal = 20.dp, vertical = 12.dp)) {
        Column(
            Modifier.weight(1f).fillMaxWidth().verticalScroll(rememberScrollState()),
            verticalArrangement = Arrangement.spacedBy(16.dp),
        ) { content() }
        Spacer(Modifier.height(12.dp))
        Column(verticalArrangement = Arrangement.spacedBy(8.dp)) { buttons() }
    }
}

@Composable
internal fun Label(text: String) {
    Text(text, style = MaterialTheme.typography.labelLarge, color = MaterialTheme.colorScheme.secondary)
}

@Composable
private fun SectionStep(step: Step.Section, onNext: () -> Unit) {
    StepLayout(buttons = { BigButton("Los geht's", onNext) }) {
        Spacer(Modifier.height(80.dp))
        Text(
            step.title,
            style = MaterialTheme.typography.headlineMedium,
            fontWeight = FontWeight.Bold,
            textAlign = TextAlign.Center,
            modifier = Modifier.fillMaxWidth(),
        )
        if (step.text.isNotBlank()) {
            Text(step.text, textAlign = TextAlign.Center, modifier = Modifier.fillMaxWidth())
        }
    }
}

@Composable
private fun ExplainStep(step: Step.Explain, speaker: Speaker, autoPlay: Boolean, onNext: () -> Unit) {
    val player = rememberPlayer()
    var current by remember { mutableIntStateOf(-1) }
    val playAll = {
        player.play {
            try {
                step.segments.forEachIndexed { i, seg ->
                    current = i
                    speaker.speak(seg.text, seg.lang)
                }
            } finally {
                current = -1
            }
        }
    }
    LaunchedEffect(Unit) { if (autoPlay) playAll() }

    StepLayout(buttons = {
        SmallButton(if (player.isPlaying) "■ Stopp" else "🔊 Anhören", {
            if (player.isPlaying) player.stop() else playAll()
        }, Modifier.fillMaxWidth())
        BigButton("Weiter", onNext)
    }) {
        val badge = step.badge
        if (badge != null) {
            val color = if (step.isCulture) MaterialTheme.colorScheme.primaryContainer else MaterialTheme.colorScheme.secondaryContainer
            Card(colors = CardDefaults.cardColors(containerColor = color)) {
                Text(badge, modifier = Modifier.padding(horizontal = 12.dp, vertical = 6.dp),
                    style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.Bold)
            }
        } else {
            Label("Erklärung")
        }
        Text(
            transcript(
                step.segments,
                accent = MaterialTheme.colorScheme.primary,
                highlight = MaterialTheme.colorScheme.secondaryContainer,
                current = current,
            ),
            style = MaterialTheme.typography.bodyLarge.copy(fontSize = 20.sp, lineHeight = 30.sp),
        )
    }
}

private enum class Phase { ASK, LISTENING, REVEALED }

@Composable
internal fun PracticeStep(
    step: Step.Practice,
    speaker: Speaker,
    listener: Listener,
    autoPlay: Boolean,
    onNext: () -> Unit,
    label: String = "Sag auf Spanisch:",
    onResult: (Boolean) -> Unit = {},
) {
    val context = LocalContext.current
    val player = rememberPlayer()
    val scope = rememberCoroutineScope()
    var phase by remember { mutableStateOf(Phase.ASK) }
    var result by remember { mutableStateOf<AnswerMatcher.Result?>(null) }
    var error by remember { mutableStateOf<String?>(null) }
    var showHint by remember { mutableStateOf(false) }
    var micOpen by remember { mutableStateOf(false) }
    var listenJob by remember { mutableStateOf<Job?>(null) }
    val canListen = remember { listener.isAvailable() }

    var reported by remember { mutableStateOf(false) }
    fun report(ok: Boolean) {
        if (!reported) {
            reported = true
            onResult(ok)
        }
    }

    fun reveal() {
        report(false)
        phase = Phase.REVEALED
        player.play { speaker.speak(step.es, Lang.ES) }
    }

    fun startListening() {
        player.stop()
        error = null
        result = null
        micOpen = false
        phase = Phase.LISTENING
        listenJob = scope.launch {
            when (val heard = listener.listen(onReady = { micOpen = true })) {
                is Heard.Text -> {
                    val r = AnswerMatcher.check(heard.alternatives, step.accepted)
                    result = r
                    report(r.verdict == AnswerMatcher.Verdict.CORRECT)
                    reveal()
                }
                is Heard.Failed -> {
                    error = heard.message
                    phase = Phase.ASK
                }
            }
        }
    }

    val permission = rememberLauncherForActivityResult(ActivityResultContracts.RequestPermission()) { granted ->
        if (granted) startListening() else error = "Ohne Mikrofon kannst du die Lösung trotzdem aufdecken."
    }

    fun onMic() {
        val granted = ContextCompat.checkSelfPermission(context, Manifest.permission.RECORD_AUDIO) ==
            PackageManager.PERMISSION_GRANTED
        if (granted) startListening() else permission.launch(Manifest.permission.RECORD_AUDIO)
    }

    LaunchedEffect(Unit) { if (autoPlay) player.play { speaker.speak(step.de, Lang.DE) } }

    StepLayout(buttons = {
        when (phase) {
            Phase.ASK -> {
                if (canListen) BigButton("🎤 Sprechen", { onMic() })
                ButtonRow {
                    if (step.hint != null) SmallButton("💡 Tipp", { showHint = true }, Modifier.weight(1f))
                    SmallButton("Lösung zeigen", { reveal() }, Modifier.weight(1f))
                }
            }
            Phase.LISTENING -> BigButton("Abbrechen", {
                listenJob?.cancel()
                phase = Phase.ASK
            })
            Phase.REVEALED -> {
                ButtonRow {
                    SmallButton("🔊 Nochmal", { player.play { speaker.speak(step.es, Lang.ES) } }, Modifier.weight(1f))
                    SmallButton("🐢 Langsam", { player.play { speaker.speak(step.es, Lang.ES, slow = true) } }, Modifier.weight(1f))
                    if (canListen) SmallButton("🎤", { onMic() })
                }
                BigButton("Weiter", onNext)
            }
        }
    }) {
        Label(label)
        Text(
            step.de,
            style = MaterialTheme.typography.headlineSmall,
            modifier = Modifier.clickable { player.play { speaker.speak(step.de, Lang.DE) } },
        )
        if (showHint && step.hint != null) Text("💡 ${step.hint}")
        if (phase == Phase.LISTENING) {
            Text(
                if (micOpen) "🎤 Ich höre zu …" else "Mikrofon startet …",
                color = MaterialTheme.colorScheme.primary,
                style = MaterialTheme.typography.titleMedium,
            )
        }
        error?.let { Text(it, color = Feedback.wrong) }
        result?.let { Verdict(it) }
        if (phase == Phase.REVEALED) {
            Card(
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.primaryContainer),
                modifier = Modifier.fillMaxWidth(),
            ) {
                Column(Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
                    Label("Lösung")
                    Text(step.es, style = MaterialTheme.typography.headlineSmall, fontWeight = FontWeight.Bold)
                    step.note?.let { Text(it, style = MaterialTheme.typography.bodyMedium) }
                }
            }
        }
    }
}

@Composable
private fun Verdict(r: AnswerMatcher.Result) {
    val (text, color) = when (r.verdict) {
        AnswerMatcher.Verdict.CORRECT -> "✅ ¡Muy bien! Richtig." to Feedback.good
        AnswerMatcher.Verdict.ALMOST -> "🟡 Fast! Vergleiche mit der Lösung." to Feedback.almost
        AnswerMatcher.Verdict.WRONG -> "❌ Noch nicht ganz. Hör dir die Lösung an und versuch es nochmal." to Feedback.wrong
    }
    Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
        Text(text, color = color, style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
        Text("Gehört: „${r.heard}“", fontStyle = FontStyle.Italic)
    }
}

@Composable
private fun VocabStep(step: Step.Vocab, speaker: Speaker, onNext: () -> Unit) {
    val player = rememberPlayer()
    StepLayout(buttons = {
        SmallButton(if (player.isPlaying) "■ Stopp" else "🔊 Alle anhören", {
            if (player.isPlaying) {
                player.stop()
            } else {
                player.play {
                    for (w in step.words) {
                        speaker.speak(w.es, Lang.ES)
                        delay(300)
                        speaker.speak(w.de, Lang.DE)
                        delay(500)
                    }
                }
            }
        }, Modifier.fillMaxWidth())
        BigButton("Weiter · Vokabeln merken", onNext)
    }) {
        Label("Neue Wörter · antippen zum Anhören")
        step.words.forEach { w ->
            Card(Modifier.fillMaxWidth().clickable { player.play { speaker.speak(w.es, Lang.ES) } }) {
                Column(Modifier.padding(horizontal = 16.dp, vertical = 10.dp)) {
                    Text(w.es, style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold, color = MaterialTheme.colorScheme.primary)
                    Text(w.de)
                    w.note?.let { Text(it, style = MaterialTheme.typography.bodySmall) }
                }
            }
        }
    }
}

@Composable
private fun DialogStep(step: Step.Dialog, speaker: Speaker, settings: Settings, onNext: () -> Unit) {
    val player = rememberPlayer()
    var showDe by remember { mutableStateOf(settings.showTranslations) }
    var slow by remember { mutableStateOf(false) }
    var current by remember { mutableIntStateOf(-1) }

    fun play(from: Int, single: Boolean) {
        val range = if (single) from..from else from..step.lines.lastIndex
        player.play {
            try {
                for (i in range) {
                    current = i
                    val line = step.lines[i]
                    speaker.speak(line.es, Lang.ES, slow = slow, pitch = if (step.isFemale(line.speaker)) 1.25f else 0.85f)
                    delay(350)
                }
            } finally {
                current = -1
            }
        }
    }
    LaunchedEffect(Unit) { if (settings.autoPlay) play(0, single = false) }

    StepLayout(buttons = {
        ButtonRow {
            SmallButton(if (player.isPlaying) "■ Stopp" else "▶ Abspielen", {
                if (player.isPlaying) player.stop() else play(0, single = false)
            }, Modifier.weight(1f))
            SmallButton(if (slow) "🐢 Langsam ✓" else "🐢 Langsam", { slow = !slow }, Modifier.weight(1f))
        }
        SmallButton(if (showDe) "Übersetzung ausblenden" else "Übersetzung zeigen", { showDe = !showDe }, Modifier.fillMaxWidth())
        BigButton("Weiter", onNext)
    }) {
        Label("Hörverstehen")
        Text(step.title, style = MaterialTheme.typography.headlineSmall, fontWeight = FontWeight.Bold)
        if (step.intro.isNotBlank()) Text(step.intro)
        step.lines.forEachIndexed { i, line ->
            val active = i == current
            Card(
                colors = CardDefaults.cardColors(
                    containerColor = if (active) MaterialTheme.colorScheme.secondaryContainer else MaterialTheme.colorScheme.surfaceVariant,
                ),
                modifier = Modifier.fillMaxWidth().clickable { play(i, single = true) },
            ) {
                Column(Modifier.padding(horizontal = 14.dp, vertical = 10.dp)) {
                    Text(line.speaker, style = MaterialTheme.typography.labelMedium, color = MaterialTheme.colorScheme.secondary)
                    Text(line.es, style = MaterialTheme.typography.titleMedium)
                    if (showDe) Text(line.de, fontStyle = FontStyle.Italic, style = MaterialTheme.typography.bodyMedium)
                }
            }
        }
    }
}

@Composable
private fun QuizStep(step: Step.Quiz, onNext: () -> Unit) {
    var chosen by remember { mutableStateOf<Int?>(null) }
    StepLayout(buttons = { BigButton("Weiter", onNext, enabled = chosen != null) }) {
        Label("Verständnisfrage")
        Text(step.question, style = MaterialTheme.typography.headlineSmall)
        step.options.forEachIndexed { i, option ->
            val color = when {
                chosen == null -> null
                i == step.answer -> Feedback.good
                i == chosen -> Feedback.wrong
                else -> null
            }
            OutlinedButton(
                onClick = { if (chosen == null) chosen = i },
                modifier = Modifier.fillMaxWidth(),
                colors = if (color != null) {
                    androidx.compose.material3.ButtonDefaults.outlinedButtonColors(containerColor = color.copy(alpha = 0.15f))
                } else {
                    androidx.compose.material3.ButtonDefaults.outlinedButtonColors()
                },
            ) {
                Text(option, modifier = Modifier.padding(vertical = 6.dp), style = MaterialTheme.typography.titleMedium)
            }
        }
        chosen?.let { c ->
            val right = c == step.answer
            Text(
                if (right) "✅ Richtig!" else "❌ Leider nicht.",
                color = if (right) Feedback.good else Feedback.wrong,
                style = MaterialTheme.typography.titleMedium,
                fontWeight = FontWeight.Bold,
            )
            if (step.explanation.isNotBlank()) Text(step.explanation)
        }
    }
}

@Composable
private fun Finished(lesson: Lesson, onExit: () -> Unit, onExercises: () -> Unit) {
    StepLayout(buttons = {
        BigButton("🎯 Übungsmix starten", onExercises)
        SmallButton("Zur Übersicht", onExit, Modifier.fillMaxWidth())
    }) {
        Spacer(Modifier.height(60.dp))
        Text("¡Muy bien!", style = MaterialTheme.typography.displaySmall, fontWeight = FontWeight.Bold,
            color = MaterialTheme.colorScheme.primary, textAlign = TextAlign.Center, modifier = Modifier.fillMaxWidth())
        Text("Lektion ${lesson.number} geschafft.", style = MaterialTheme.typography.titleLarge,
            textAlign = TextAlign.Center, modifier = Modifier.fillMaxWidth())
        Text(
            "${lesson.words.size} Wörter sind jetzt in deinem Wiederholungsstapel. Du kannst sie ab sofort unter „Wiederholen“ üben.",
            textAlign = TextAlign.Center,
            modifier = Modifier.fillMaxWidth().align(Alignment.CenterHorizontally),
        )
    }
}
