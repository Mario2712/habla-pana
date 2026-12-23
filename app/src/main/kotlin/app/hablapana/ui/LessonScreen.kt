package app.hablapana.ui

import app.hablapana.core.DailyMix
import app.hablapana.core.SelfRating
import app.hablapana.core.Language
import android.Manifest
import android.os.Build
import android.view.HapticFeedbackConstants
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.slideInVertically
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Surface
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.scale
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalView
import app.hablapana.ui.theme.Brand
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
import androidx.compose.runtime.mutableStateListOf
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
import app.hablapana.core.Shadowing
import androidx.compose.ui.text.style.TextDecoration
import androidx.compose.ui.text.withStyle
import androidx.compose.ui.text.buildAnnotatedString
import androidx.compose.ui.text.SpanStyle
import androidx.compose.ui.text.AnnotatedString
import app.hablapana.core.Reports
import app.hablapana.data.ProgressRepository
import app.hablapana.ui.theme.Feedback
import kotlinx.coroutines.Job
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun LessonScreen(app: HablaApp, lesson: Lesson, onExit: () -> Unit, onExercises: () -> Unit, navigate: (Screen) -> Unit = {}) {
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

    // Schritte, die beim ersten Versuch nicht geklappt haben; am Ende kommen sie nochmal
    val failed = remember(lesson.id) { mutableStateListOf<Int>() }
    var review by remember(lesson.id) { mutableStateOf<List<Int>?>(null) }
    var reviewPos by remember(lesson.id) { mutableIntStateOf(-1) }

    fun complete() {
        val today = ProgressRepository.today()
        app.progress.update { it.withWords(lesson.words, today, lesson).withCompleted(lesson.id, today) }
        finished = true
    }

    fun next() {
        val today = ProgressRepository.today()
        val step = lesson.steps[index]
        if (step is Step.Vocab) app.progress.update { it.withWords(step.words, today, lesson) }
        if (index < last) {
            goTo(index + 1)
        } else if (review == null && failed.isNotEmpty()) {
            review = failed.distinct().sorted()
            reviewPos = -1
        } else {
            complete()
        }
    }

    fun nextReview() {
        val r = review ?: return
        if (reviewPos < r.lastIndex) reviewPos++ else complete()
    }

    val reviewStep = review?.getOrNull(reviewPos)?.let { lesson.steps[it] }

    Scaffold(
        topBar = {
            TopAppBar(
                navigationIcon = {
                    IconButton(onClick = onExit) { Icon(Icons.Filled.Close, contentDescription = "Lektion schließen") }
                },
                title = {
                    Column {
                        Text("${lesson.label} · ${lesson.title}", style = MaterialTheme.typography.titleMedium)
                        LinearProgressIndicator(
                            progress = { if (finished || review != null) 1f else (index + 1f) / lesson.steps.size },
                            modifier = Modifier.fillMaxWidth().padding(top = 6.dp, end = 16.dp),
                        )
                    }
                },
                actions = {
                    if (!finished) QuietToggle(app)
                    if (!finished) {
                        val (es, de) = Reports.describe(reviewStep ?: lesson.steps[index])
                        ReportButton(app, "${lesson.label} (${lesson.title}), Schritt ${index + 1}", es, de)
                    }
                    if (!finished && review == null && index > 0) TextButton(onClick = { goTo(index - 1) }) { Text("Zurück") }
                },
            )
        },
    ) { padding ->
        Box(Modifier.fillMaxSize().padding(padding)) {
            val r = review
            if (finished) {
                Finished(lesson, onExit, onExercises, nextSteps(app, lesson), navigate)
            } else if (r != null && reviewPos < 0) {
                StepLayout(buttons = {
                    BigButton("Los geht's", { reviewPos = 0 })
                    SmallButton("Überspringen", ::complete, Modifier.fillMaxWidth())
                }) {
                    Spacer(Modifier.height(40.dp))
                    Text("🔁 Deine schwierigen Sätze", style = MaterialTheme.typography.headlineSmall, fontWeight = FontWeight.ExtraBold)
                    Text("${r.size} ${if (r.size == 1) "Aufgabe hat" else "Aufgaben haben"} beim ersten Mal nicht geklappt. Gleich nochmal, solange es frisch ist. Danach ist die Lektion geschafft.")
                }
            } else if (r != null && reviewStep != null) {
                key("review", reviewPos) {
                    StepView(reviewStep, app.speaker, listener, settings, names, onResult = {}, onNext = ::nextReview)
                }
            } else {
                key(index) {
                    StepView(
                        lesson.steps[index], app.speaker, listener, settings, names,
                        onResult = { ok -> if (!ok && lesson.steps[index].isRetryable) failed += index },
                        onNext = ::next,
                        goals = if (index == 0) lesson.goals else emptyList(),
                    )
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
    goals: List<String> = emptyList(),
) {
    val quiet = settings.quiet
    val quietKey = remember(step) { DailyMix.keyOf(step) }
    when (step) {
        is Step.Goals -> GoalsStep(step, onNext)
        is Step.Build -> BuildStep(step, names, speaker, onResult, onNext)
        is Step.Match -> MatchStep(step, speaker, onResult, onNext)
        is Step.Listen -> ListenStep(step, speaker, onResult, onNext)
        is Step.Gap -> GapStep(step, speaker, onResult, onNext)
        is Step.Respond -> RespondStep(step, speaker, listener, onResult, onNext, quiet = quiet, quietKey = quietKey)
        is Step.Section -> SectionStep(step, onNext, goals)
        is Step.Explain -> ExplainStep(step, speaker, settings.autoPlay, onNext)
        is Step.Practice -> PracticeStep(step, speaker, listener, settings.autoPlay, onNext, onResult = onResult, listenFirst = settings.listenFirst, quiet = quiet, quietKey = quietKey)
        is Step.Discover -> DiscoverStep(step, speaker, onResult, onNext)
        is Step.Pattern -> PatternStep(step, speaker, listener, settings.autoPlay, onNext, quiet = quiet)
        is Step.Speak -> SpeakStep(step, speaker, listener, onNext, quiet = quiet)
        is Step.Grammar -> GrammarStep(step, speaker, onNext)
        is Step.Vocab -> VocabStep(step, speaker, onNext)
        is Step.Dialog -> DialogStep(step, speaker, settings, onNext)
        is Step.Quiz -> QuizStep(step, onResult, onNext)
        is Step.Transform -> PracticeStep(
            step = remember(step) {
                Step.Practice(de = step.task, es = step.es, alt = step.alt, hint = step.hint,
                    note = step.de.takeIf { it.isNotBlank() }?.let { "= $it" })
            },
            speaker = speaker,
            listener = listener,
            autoPlay = settings.autoPlay,
            onNext = onNext,
            label = step.label ?: "🔄 Umbauen",
            from = step.from,
            listenFirst = settings.listenFirst,
            onResult = onResult,
            quiet = quiet,
            quietKey = quietKey,
        )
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
private fun SectionStep(step: Step.Section, onNext: () -> Unit, goals: List<String> = emptyList()) {
    StepLayout(buttons = { BigButton("Los geht's", onNext) }) {
        Spacer(Modifier.height(if (goals.isEmpty()) 80.dp else 24.dp))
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
        if (goals.isNotEmpty()) {
            Card(colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.primaryContainer), modifier = Modifier.fillMaxWidth()) {
                Column(Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
                    Text("🎯 Nach dieser Lektion kannst du:", fontWeight = FontWeight.Bold)
                    goals.forEach { Text("• $it") }
                }
            }
        }
    }
}

/** Kannst du das? Ziele antippen, die man schon beherrscht. */
@Composable
private fun GoalsStep(step: Step.Goals, onNext: () -> Unit) {
    val done = remember { mutableStateListOf<Int>() }
    StepLayout(buttons = { BigButton("Weiter", onNext) }) {
        Label("🎯 Kannst du das?")
        Text(step.title, style = MaterialTheme.typography.titleMedium)
        step.items.forEachIndexed { i, item ->
            val on = i in done
            Card(
                colors = CardDefaults.cardColors(containerColor = if (on) Feedback.good.copy(alpha = 0.15f) else MaterialTheme.colorScheme.surfaceVariant),
                modifier = Modifier.fillMaxWidth().clickable { if (on) done.remove(i) else done.add(i) },
            ) {
                Row(Modifier.padding(horizontal = 14.dp, vertical = 10.dp), verticalAlignment = Alignment.CenterVertically) {
                    Text(if (on) "✅" else "⬜")
                    Spacer(Modifier.width(10.dp))
                    Text(item)
                }
            }
        }
        Text(
            when {
                done.size == step.items.size -> "${Language.current.phrases.excellent} Alles sitzt."
                done.size >= step.items.size / 2 -> "${done.size} von ${step.items.size}. Den Rest holt der Rückblick nach!"
                else -> "${done.size} von ${step.items.size}. Kein Problem: Wiederhole die Lektionen, bei denen du unsicher bist."
            },
            color = MaterialTheme.colorScheme.secondary, fontWeight = FontWeight.Bold,
        )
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
                    speaker.speak(seg.text, seg.lang, region = seg.region)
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

/** Sprechübung: großer Mikrofon-Knopf mit Pegel-Ringen, Ergebnis fährt von unten herein. */
@Composable
internal fun PracticeStep(
    step: Step.Practice,
    speaker: Speaker,
    listener: Listener,
    autoPlay: Boolean,
    onNext: () -> Unit,
    label: String = "Sag auf ${Language.current.name}",
    onResult: (Boolean) -> Unit = {},
    /** Beim Umbauen: der spanische Ausgangssatz, der abgewandelt wird */
    from: String? = null,
    /** Lösung zuerst nur hören, Text erst auf Antippen */
    listenFirst: Boolean = false,
    /** Leise-Modus: kein Mikrofon, Lösung aufdecken und selbst bewerten */
    quiet: Boolean = false,
    /** Schlüssel der Aufgabe im täglichen Mix, damit leise Geübtes später laut drankommt */
    quietKey: String? = null,
) {
    val context = LocalContext.current
    val view = LocalView.current
    val player = rememberPlayer()
    val scope = rememberCoroutineScope()
    var phase by remember { mutableStateOf(Phase.ASK) }
    var result by remember { mutableStateOf<AnswerMatcher.Result?>(null) }
    var error by remember { mutableStateOf<String?>(null) }
    var showHint by remember { mutableStateOf(false) }
    var micOpen by remember { mutableStateOf(false) }
    var level by remember { mutableFloatStateOf(0f) }
    var listenJob by remember { mutableStateOf<Job?>(null) }
    val canListen = remember { listener.isAvailable() }
    var reported by remember { mutableStateOf(false) }
    val recordAttempt = LocalAttempts.current
    val recordQuiet = LocalQuiet.current
    var selfRate by remember { mutableStateOf(false) }

    fun report(ok: Boolean) {
        if (!reported) {
            reported = true
            onResult(ok)
        }
    }

    fun buzz(ok: Boolean) {
        val type = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.R) {
            if (ok) HapticFeedbackConstants.CONFIRM else HapticFeedbackConstants.REJECT
        } else {
            HapticFeedbackConstants.LONG_PRESS
        }
        view.performHapticFeedback(type)
    }

    fun reveal() {
        report(false)
        phase = Phase.REVEALED
        player.play { speaker.speak(step.es, Lang.ES) }
    }

    /** Leise-Modus: aufdecken, ohne als Fehler zu zählen; bewertet wird danach selbst. */
    fun revealQuiet() {
        selfRate = true
        phase = Phase.REVEALED
        player.play { speaker.speak(step.es, Lang.ES) }
    }

    fun rate(rating: SelfRating) {
        report(rating != SelfRating.MISSED)
        recordQuiet(quietKey, rating)
        onNext()
    }

    fun startListening() {
        player.stop()
        error = null
        result = null
        micOpen = false
        level = 0f
        phase = Phase.LISTENING
        listenJob = scope.launch {
            when (val heard = listener.listen(onRms = { level = it }, onReady = { micOpen = true })) {
                is Heard.Text -> {
                    val r = AnswerMatcher.check(heard.alternatives, step.accepted)
                    result = r
                    recordAttempt(step.es, step.de, r)
                    report(r.verdict == AnswerMatcher.Verdict.CORRECT)
                    buzz(r.verdict != AnswerMatcher.Verdict.WRONG)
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

    LaunchedEffect(Unit) {
        if (autoPlay) player.play {
            speakPrompt(speaker, step)
            if (from != null) speaker.speak(from, Lang.ES)
        }
    }

    Column(Modifier.fillMaxSize()) {
        Column(
            Modifier.fillMaxWidth().padding(horizontal = 24.dp, vertical = 16.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(10.dp),
        ) {
            Text(label.uppercase(), style = MaterialTheme.typography.labelLarge, fontWeight = FontWeight.Bold,
                color = MaterialTheme.colorScheme.onSurfaceVariant, textAlign = TextAlign.Center)
            Text(
                step.de,
                style = MaterialTheme.typography.headlineMedium,
                fontWeight = FontWeight.ExtraBold,
                textAlign = TextAlign.Center,
                modifier = Modifier.clickable { player.play { speakPrompt(speaker, step) } },
            )
            if (from != null) {
                Surface(
                    shape = RoundedCornerShape(16.dp),
                    color = MaterialTheme.colorScheme.secondaryContainer,
                    modifier = Modifier.clickable { player.play { speaker.speak(from, Lang.ES) } },
                ) {
                    Text(
                        "🔊 $from",
                        style = MaterialTheme.typography.titleLarge,
                        fontWeight = FontWeight.SemiBold,
                        textAlign = TextAlign.Center,
                        modifier = Modifier.padding(horizontal = 18.dp, vertical = 12.dp),
                    )
                }
            }
            if (showHint && step.hint != null) Text("💡 ${step.hint}", textAlign = TextAlign.Center)
            error?.let { Text(it, color = Feedback.wrong, textAlign = TextAlign.Center) }
        }
        Box(Modifier.weight(1f).fillMaxWidth(), contentAlignment = Alignment.Center) {
            if (phase != Phase.REVEALED && quiet) {
                Column(horizontalAlignment = Alignment.CenterHorizontally, verticalArrangement = Arrangement.spacedBy(12.dp)) {
                    Text("🤫", fontSize = 56.sp)
                    Text("Sag es im Kopf oder flüstere es,\ndann deck die Lösung auf.", textAlign = TextAlign.Center,
                        color = MaterialTheme.colorScheme.onSurfaceVariant)
                    BigButton("Lösung aufdecken", ::revealQuiet)
                }
            } else if (phase != Phase.REVEALED) {
                Column(horizontalAlignment = Alignment.CenterHorizontally) {
                    MicButton(
                        listening = phase == Phase.LISTENING,
                        level = level,
                        enabled = canListen,
                        onClick = {
                            if (phase == Phase.LISTENING) {
                                listenJob?.cancel()
                                phase = Phase.ASK
                            } else {
                                onMic()
                            }
                        },
                    )
                    Text(
                        when {
                            !canListen -> "Spracherkennung ist nicht verfügbar"
                            phase == Phase.LISTENING && micOpen -> "Ich höre zu …"
                            phase == Phase.LISTENING -> "Mikrofon startet …"
                            else -> "Tippen und sprechen"
                        },
                        color = Brand.sun,
                        fontWeight = FontWeight.Bold,
                    )
                }
            }
        }
        if (phase != Phase.REVEALED) {
            Row(Modifier.fillMaxWidth().padding(bottom = 12.dp), horizontalArrangement = Arrangement.Center) {
                if (step.hint != null) TextButton(onClick = { showHint = true }) { Text("💡 Tipp") }
                if (!quiet) TextButton(onClick = { listenJob?.cancel(); reveal() }) { Text("Lösung zeigen") }
            }
        }
        AnimatedVisibility(
            visible = phase == Phase.REVEALED,
            enter = slideInVertically(initialOffsetY = { it }) + fadeIn(),
        ) {
            ResultSheet(
                result = result,
                es = step.es,
                hideText = listenFirst,
                note = step.note,
                onReplay = { player.play { speaker.speak(step.es, Lang.ES) } },
                onSlow = { player.play { speaker.speak(step.es, Lang.ES, slow = true) } },
                onRetry = if (canListen && !selfRate) ({ onMic() }) else null,
                onNext = onNext,
                onRate = if (selfRate) ::rate else null,
            )
        }
    }
}

/** Runder Mikrofon-Knopf; die Ringe folgen der Lautstärke oder pulsieren einladend. */
@Composable
private fun MicButton(listening: Boolean, level: Float, enabled: Boolean, onClick: () -> Unit) {
    val transition = rememberInfiniteTransition(label = "mic")
    val pulse by transition.animateFloat(
        initialValue = 1f,
        targetValue = 1.1f,
        animationSpec = infiniteRepeatable(tween(1100), RepeatMode.Reverse),
        label = "pulse",
    )
    val loud = ((level + 2f) / 12f).coerceIn(0f, 1f)
    val scale by animateFloatAsState(if (listening) 1f + loud * 0.4f else pulse, label = "level")
    val core = if (enabled) Brush.radialGradient(listOf(Brand.sunLight, Brand.sun)) else Brush.radialGradient(listOf(Color.LightGray, Color.Gray))
    Box(Modifier.size(210.dp), contentAlignment = Alignment.Center) {
        Box(Modifier.size(170.dp).scale(scale).clip(CircleShape).background(Brand.sun.copy(alpha = 0.10f)))
        Box(Modifier.size(140.dp).scale(scale).clip(CircleShape).background(Brand.sun.copy(alpha = 0.20f)))
        Box(
            Modifier.size(112.dp).clip(CircleShape).background(core).clickable(enabled = enabled, onClick = onClick),
            contentAlignment = Alignment.Center,
        ) {
            Text(if (listening) "■" else "🎤", fontSize = 42.sp, color = Color.White)
        }
    }
}

/** Farbiges Ergebnisfeld am unteren Rand. */
@Composable
private fun ResultSheet(
    result: AnswerMatcher.Result?,
    es: String,
    hideText: Boolean = false,
    note: String?,
    onReplay: () -> Unit,
    onSlow: () -> Unit,
    onRetry: (() -> Unit)?,
    onNext: () -> Unit,
    /** Leise-Modus: statt „Weiter“ selbst bewerten */
    onRate: ((SelfRating) -> Unit)? = null,
) {
    val (bg, title) = when (result?.verdict) {
        AnswerMatcher.Verdict.CORRECT -> Feedback.good to "✅ ${Language.current.phrases.veryGood}"
        AnswerMatcher.Verdict.ALMOST -> Feedback.almost to "🟡 ${Language.current.phrases.almost} Fast richtig."
        AnswerMatcher.Verdict.WRONG -> Feedback.wrong to "❌ Noch nicht ganz."
        null -> Brand.navyLight to "Die Lösung"
    }
    Column(
        Modifier.fillMaxWidth()
            .clip(RoundedCornerShape(topStart = 26.dp, topEnd = 26.dp))
            .background(bg)
            .padding(18.dp),
        verticalArrangement = Arrangement.spacedBy(8.dp),
    ) {
        Text(title, color = Color.White, style = MaterialTheme.typography.titleLarge, fontWeight = FontWeight.ExtraBold)
        result?.let {
            Text("Gehört: „${it.heard}“", color = Color.White.copy(alpha = 0.85f), style = MaterialTheme.typography.bodySmall)
        }
        val marked = result?.takeIf { it.verdict != AnswerMatcher.Verdict.CORRECT && it.heard.isNotBlank() }
            ?.let { Shadowing.compare(es, listOf(it.heard)) }
            ?.takeIf { words -> words.any { !it.heard } && words.any { it.heard } }
        var shown by remember(es) { mutableStateOf(!hideText) }
        Box(
            Modifier.fillMaxWidth().clip(RoundedCornerShape(14.dp)).background(Color.White.copy(alpha = 0.14f))
                .clickable { if (shown) onReplay() else shown = true }.padding(12.dp),
        ) {
            if (!shown) {
                Text("👂 Hör hin … Antippen zeigt die Lösung", color = Color.White, style = MaterialTheme.typography.titleMedium)
            } else Text(
                if (marked == null) AnnotatedString(es) else buildAnnotatedString {
                    marked.forEachIndexed { i, w ->
                        if (i > 0) append(" ")
                        if (w.heard) append(w.text)
                        else withStyle(SpanStyle(color = Brand.sun, textDecoration = TextDecoration.Underline)) { append(w.text) }
                    }
                },
                color = Color.White, style = MaterialTheme.typography.headlineSmall, fontWeight = FontWeight.ExtraBold,
            )
        }
        if (marked != null && shown) {
            Text("Gelb unterstrichen: hat gefehlt oder klang anders.", color = Color.White.copy(alpha = 0.85f), style = MaterialTheme.typography.bodySmall)
        }
        note?.let { Text(it, color = Color.White, style = MaterialTheme.typography.bodyMedium) }
        Row(horizontalArrangement = Arrangement.spacedBy(8.dp), modifier = Modifier.padding(top = 4.dp)) {
            SheetButton("🔊", Modifier.weight(1f), onClick = onReplay)
            SheetButton("🐢", Modifier.weight(1f), onClick = onSlow)
            if (onRetry != null) SheetButton("🎤", Modifier.weight(1f), onClick = onRetry)
            if (onRate == null) Button(
                onClick = onNext,
                modifier = Modifier.weight(1.6f).height(50.dp),
                shape = RoundedCornerShape(14.dp),
                colors = ButtonDefaults.buttonColors(containerColor = Color.White, contentColor = bg),
            ) { Text("Weiter →", fontWeight = FontWeight.ExtraBold) }
        }
        if (onRate != null) {
            Text("Hattest du es?", color = Color.White, fontWeight = FontWeight.Bold)
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                listOf(SelfRating.KNEW to "✅ Ja", SelfRating.ALMOST to "🟡 Fast", SelfRating.MISSED to "❌ Nein").forEach { (r, label) ->
                    Button(
                        onClick = { onRate(r) },
                        modifier = Modifier.weight(1f).height(50.dp),
                        shape = RoundedCornerShape(14.dp),
                        colors = ButtonDefaults.buttonColors(containerColor = Color.White, contentColor = bg),
                    ) { Text(label, fontWeight = FontWeight.ExtraBold) }
                }
            }
        }
    }
}

@Composable
private fun SheetButton(text: String, modifier: Modifier, onClick: () -> Unit) {
    Box(
        modifier.height(50.dp).clip(RoundedCornerShape(14.dp)).background(Color.White.copy(alpha = 0.18f)).clickable(onClick = onClick),
        contentAlignment = Alignment.Center,
    ) { Text(text, fontSize = 20.sp) }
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

/** Hörverstehen als Chat: Figuren mit Avatar, die aktuelle Zeile leuchtet. */
@Composable
private fun DialogStep(step: Step.Dialog, speaker: Speaker, settings: Settings, onNext: () -> Unit) {
    val player = rememberPlayer()
    var showDe by remember { mutableStateOf(settings.showTranslations) }
    var slow by remember { mutableStateOf(false) }
    var current by remember { mutableIntStateOf(-1) }
    val me = if (step.lines.any { it.speaker == Language.current.mentor }) Language.current.mentor else step.lines.first().speaker
    val listState = rememberLazyListState()

    fun play(from: Int, single: Boolean) {
        val range = if (single) from..from else from..step.lines.lastIndex
        player.play {
            try {
                for (i in range) {
                    current = i
                    val line = step.lines[i]
                    speaker.speak(line.es, Lang.ES, slow = slow, pitch = if (step.isFemale(line.speaker)) 1.25f else 0.85f, region = step.regions[line.speaker])
                    delay(350)
                }
            } finally {
                current = -1
            }
        }
    }
    LaunchedEffect(Unit) { if (settings.autoPlay) play(0, single = false) }
    LaunchedEffect(current) { if (current >= 0) listState.animateScrollToItem(current + 1) }

    Column(Modifier.fillMaxSize()) {
        Column(Modifier.padding(horizontal = 20.dp, vertical = 8.dp)) {
            Text("👂 HÖRVERSTEHEN", style = MaterialTheme.typography.labelLarge, fontWeight = FontWeight.ExtraBold, color = Brand.sun)
            Text(step.title, style = MaterialTheme.typography.headlineSmall, fontWeight = FontWeight.ExtraBold)
        }
        HorizontalDivider()
        LazyColumn(
            Modifier.weight(1f).fillMaxWidth(),
            state = listState,
            contentPadding = PaddingValues(12.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp),
        ) {
            item {
                if (step.intro.isNotBlank()) {
                    Text(step.intro, style = MaterialTheme.typography.bodyMedium, fontStyle = FontStyle.Italic,
                        color = MaterialTheme.colorScheme.onSurfaceVariant, textAlign = TextAlign.Center,
                        modifier = Modifier.fillMaxWidth().padding(bottom = 4.dp))
                }
            }
            itemsIndexed(step.lines) { i, line ->
                ChatBubble(
                    speakerName = line.speaker,
                    es = line.es,
                    de = if (showDe) line.de else null,
                    mine = line.speaker == me,
                    active = i == current,
                    dim = player.isPlaying && current >= 0 && i > current,
                    onClick = { play(i, single = true) },
                )
            }
        }
        Surface(tonalElevation = 3.dp) {
            Column(Modifier.padding(horizontal = 16.dp, vertical = 10.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    Box(
                        Modifier.size(52.dp).clip(CircleShape).background(Brand.navy).clickable {
                            if (player.isPlaying) player.stop() else play(0, single = false)
                        },
                        contentAlignment = Alignment.Center,
                    ) { Text(if (player.isPlaying) "❚❚" else "▶", color = Color.White, fontSize = 20.sp) }
                    ToggleChip("🐢 Langsam", slow) { slow = !slow }
                    ToggleChip("DE", showDe) { showDe = !showDe }
                }
                BigButton("Weiter", onNext)
            }
        }
    }
}

@Composable
internal fun ChatBubble(speakerName: String, es: String, de: String?, mine: Boolean, active: Boolean, dim: Boolean, onClick: () -> Unit) {
    val shape = if (mine) RoundedCornerShape(18.dp, 18.dp, 6.dp, 18.dp) else RoundedCornerShape(18.dp, 18.dp, 18.dp, 6.dp)
    val bg = if (mine) MaterialTheme.colorScheme.primaryContainer else MaterialTheme.colorScheme.surface
    Row(
        Modifier.fillMaxWidth(),
        horizontalArrangement = if (mine) Arrangement.End else Arrangement.Start,
        verticalAlignment = Alignment.Bottom,
    ) {
        if (!mine) {
            Avatar(speakerName)
            Spacer(Modifier.width(8.dp))
        }
        val base = Modifier.widthIn(max = 270.dp).alpha(if (dim) 0.5f else 1f).clip(shape).background(bg)
        Column(
            (if (active) base.border(2.dp, Brand.gold, shape) else base).clickable(onClick = onClick).padding(horizontal = 12.dp, vertical = 9.dp),
        ) {
            if (!mine) Text(speakerName, style = MaterialTheme.typography.labelSmall, color = Brand.person(speakerName), fontWeight = FontWeight.Bold)
            Text(es + if (active) "  🔊" else "", style = MaterialTheme.typography.bodyLarge)
            de?.let { Text(it, style = MaterialTheme.typography.bodySmall, fontStyle = FontStyle.Italic, color = MaterialTheme.colorScheme.onSurfaceVariant) }
        }
        if (mine) {
            Spacer(Modifier.width(8.dp))
            Avatar(speakerName)
        }
    }
}

@Composable
internal fun ToggleChip(text: String, on: Boolean, onClick: () -> Unit) {
    val shape = RoundedCornerShape(20.dp)
    Box(
        Modifier.clip(shape)
            .background(if (on) Brand.navy else Color.Transparent)
            .border(1.5.dp, if (on) Brand.navy else MaterialTheme.colorScheme.outlineVariant, shape)
            .clickable(onClick = onClick)
            .padding(horizontal = 14.dp, vertical = 9.dp),
    ) {
        Text(text, color = if (on) Color.White else MaterialTheme.colorScheme.onSurface, fontWeight = FontWeight.Bold,
            style = MaterialTheme.typography.labelLarge)
    }
}

@Composable
private fun QuizStep(step: Step.Quiz, onResult: (Boolean) -> Unit, onNext: () -> Unit) {
    var chosen by remember { mutableStateOf<Int?>(null) }
    // Antworten gemischt anzeigen, sonst stünde die richtige meist oben
    val order = remember(step) { step.options.indices.shuffled() }
    StepLayout(buttons = { BigButton("Weiter", onNext, enabled = chosen != null) }) {
        Label("Verständnisfrage")
        Text(step.question, style = MaterialTheme.typography.headlineSmall)
        order.forEach { i ->
            val option = step.options[i]
            val color = when {
                chosen == null -> null
                i == step.answer -> Feedback.good
                i == chosen -> Feedback.wrong
                else -> null
            }
            OutlinedButton(
                onClick = { if (chosen == null) { chosen = i; onResult(i == step.answer) } },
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
private fun Finished(lesson: Lesson, onExit: () -> Unit, onExercises: () -> Unit, next: List<Pair<String, Screen>>, navigate: (Screen) -> Unit) {
    StepLayout(buttons = {
        next.firstOrNull()?.let { (label, target) -> BigButton(label, { navigate(target) }) }
        next.drop(1).forEach { (label, target) -> SmallButton(label, { navigate(target) }, Modifier.fillMaxWidth()) }
        SmallButton("🎯 Übungsmix", onExercises, Modifier.fillMaxWidth())
        SmallButton("Zur Übersicht", onExit, Modifier.fillMaxWidth())
    }) {
        Spacer(Modifier.height(24.dp))
        Text(Language.current.phrases.veryGood, style = MaterialTheme.typography.displaySmall, fontWeight = FontWeight.Bold,
            color = MaterialTheme.colorScheme.primary, textAlign = TextAlign.Center, modifier = Modifier.fillMaxWidth())
        Text("${lesson.label} geschafft.", style = MaterialTheme.typography.titleLarge,
            textAlign = TextAlign.Center, modifier = Modifier.fillMaxWidth())
        if (lesson.goals.isNotEmpty()) {
            Card(colors = CardDefaults.cardColors(containerColor = Feedback.good.copy(alpha = 0.12f)), modifier = Modifier.fillMaxWidth()) {
                Column(Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
                    Text("Das kannst du jetzt:", fontWeight = FontWeight.Bold)
                    lesson.goals.forEach { Text("✅ $it") }
                }
            }
        }
        if (lesson.homework.isNotBlank()) {
            Card(colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.secondaryContainer), modifier = Modifier.fillMaxWidth()) {
                Column(Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
                    Text("💬 Aufgabe für den Alltag", fontWeight = FontWeight.Bold)
                    Text(lesson.homework)
                }
            }
        }
        if (lesson.words.isNotEmpty()) {
            Text(
                "${lesson.words.size} Wörter sind jetzt in deinem Wiederholungsstapel.",
                textAlign = TextAlign.Center, style = MaterialTheme.typography.bodySmall,
                modifier = Modifier.fillMaxWidth(),
            )
        }
    }
}

/** Was nach dieser Lektion neu dazukommt: Kapiteltest, Szene, Geschichte, Werkzeugkasten, Grammatik, nächste Lektion. */
private fun nextSteps(app: HablaApp, lesson: Lesson): List<Pair<String, Screen>> {
    val p = app.progress.state.value
    val all = app.lessons.all
    val out = mutableListOf<Pair<String, Screen>>()
    if (!lesson.isToolbox) {
        val chapter = all.filter { it.chapter == lesson.chapter }
        if (chapter.lastOrNull()?.id == lesson.id && chapter.all { p.isCompleted(it.id) }) out += "📝 Kapiteltest: ${lesson.chapter}" to Screen.ChapterTest(lesson.chapter)
        app.scenes.all.filter { it.after == lesson.number }.forEach { out += "🎭 Neue Szene: ${it.title}" to Screen.Scene(it.id) }
        app.stories.all.filter { it.after == lesson.number }.forEach { out += "🎧 Neue Geschichte: ${it.title}" to Screen.Story(it.id) }
        app.lessons.toolbox.filter { it.after == lesson.number }.forEach { out += "🧰 ${it.label}: ${it.title}" to Screen.Lesson(it.id) }
        app.grammar.topics.filter { it.after == lesson.number }.forEach { out += "📐 Grammatik: ${it.title}" to Screen.Topic(it.id) }
        all.getOrNull(lesson.number)?.let { out += "▶ Weiter mit Lektion ${it.number}: ${it.title}" to Screen.Lesson(it.id) }
    } else {
        all.firstOrNull { !p.isCompleted(it.id) }?.let { out += "▶ Weiter mit Lektion ${it.number}: ${it.title}" to Screen.Lesson(it.id) }
    }
    return out.take(4)
}

/** Aufgaben, die am Lektionsende wiederholt werden, wenn sie nicht geklappt haben. */
private val Step.isRetryable: Boolean
    get() = this is Step.Practice || this is Step.Transform || this is Step.Build || this is Step.Gap ||
        this is Step.Listen || this is Step.Respond

/** Liest die Aufgabe vor: gemischt nach [Step.Practice.say], sonst den deutschen Satz. */
private suspend fun speakPrompt(speaker: app.hablapana.audio.Speaker, step: Step.Practice) {
    if (step.say.isEmpty()) speaker.speak(step.de, Lang.DE)
    else step.say.forEach { speaker.speak(it.text, it.lang, region = it.region) }
}
