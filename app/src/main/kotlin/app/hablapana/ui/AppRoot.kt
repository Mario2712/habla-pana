package app.hablapana.ui

import androidx.activity.compose.BackHandler
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.runtime.produceState
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.material3.MaterialTheme
import androidx.compose.ui.Modifier
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import app.hablapana.core.SelfRating
import app.hablapana.HablaApp
import app.hablapana.reminder.Reminder
import androidx.compose.ui.platform.LocalContext
import app.hablapana.data.ProgressRepository

sealed interface Screen {
    data object Home : Screen
    data class Lesson(val id: String) : Screen
    data class Exercises(val id: String) : Screen
    data object Patterns : Screen
    data object Daily : Screen
    data object Scenes : Screen
    data object Stories : Screen
    data object Shadow : Screen
    data object Dictation : Screen
    data object Speaking : Screen
    data object Stats : Screen
    data object Grammar : Screen
    data class Topic(val id: String) : Screen
    data object Verbs : Screen
    data class VerbPage(val infinitive: String) : Screen
    data object Conjugation : Screen
    data object Training : Screen
    data class ChapterTest(val chapter: String) : Screen
    data class TrainingRound(val kind: String) : Screen
    data class Story(val id: String) : Screen
    data class Scene(val id: String) : Screen
    data object Book : Screen
    data object Phrasebook : Screen
    data object Run : Screen
    data object Review : Screen
    data object Settings : Screen
}

@Composable
fun AppRoot(app: HablaApp) {
    // Lektionen werden beim Prozessstart im Hintergrund eingelesen; bis dahin nur ein leerer
    // Hintergrund, damit der UI-Thread nie auf das Einlesen wartet.
    val ready by produceState(initialValue = false) {
        withContext(Dispatchers.Default) { app.progress; app.lessons.all; app.lessons.toolbox }
        value = true
    }
    if (ready) AppContent(app) else Box(Modifier.fillMaxSize().background(MaterialTheme.colorScheme.background))
}

@Composable
private fun AppContent(app: HablaApp) {
    val screenState = remember { mutableStateOf<Screen>(Screen.Home) }
    val progress by app.progress.state.collectAsState()
    LaunchedEffect(progress.settings) { app.speaker.apply(progress.settings) }
    val context = LocalContext.current
    LaunchedEffect(progress.settings.reminder, progress.settings.reminderMinute) {
        Reminder.schedule(context, progress.settings)
    }
    LaunchedEffect(Unit) {
        val today = ProgressRepository.today()
        withContext(Dispatchers.Default) {
            app.progress.update { p ->
                app.lessons.everything.filter { p.isCompleted(it.id) }.fold(p) { acc, l -> acc.withWords(l.words, today, l) }
            }
        }
    }
    val attempts: (String, String, app.hablapana.core.AnswerMatcher.Result) -> Unit = remember {
        { es, de, r -> app.progress.update { it.withAttempt(es, de, r.verdict, r.heard) } }
    }
    val quiet: (String?, SelfRating) -> Unit = remember {
        { key, rating -> if (key != null) app.progress.update { it.withQuietResult(key, rating, ProgressRepository.today()) } }
    }
    androidx.compose.runtime.CompositionLocalProvider(LocalAttempts provides attempts, LocalQuiet provides quiet) { Screens(app, screenState) }
}

@Composable
private fun Screens(app: HablaApp, screenState: androidx.compose.runtime.MutableState<Screen>) {
    var screen by screenState
    val progress by app.progress.state.collectAsState()
    BackHandler(enabled = screen != Screen.Home) { screen = when (screen) { is Screen.Scene -> Screen.Scenes; is Screen.Story -> Screen.Stories; is Screen.Topic, Screen.Verbs, Screen.Conjugation -> Screen.Grammar; is Screen.VerbPage -> Screen.Verbs; is Screen.TrainingRound -> Screen.Training; else -> Screen.Home } }
    val home = { screen = Screen.Home }

    when (val s = screen) {
        Screen.Home -> HomeScreen(
            app = app,
            openLesson = { screen = Screen.Lesson(it) },
            openExercises = { screen = Screen.Exercises(it) },
            openPatterns = { screen = Screen.Patterns },
            openDaily = { screen = Screen.Daily },
            openScenes = { screen = Screen.Scenes },
            openStories = { screen = Screen.Stories },
            openShadow = { screen = Screen.Shadow },
            openDictation = { screen = Screen.Dictation },
            openSpeaking = { screen = Screen.Speaking },
            openStats = { screen = Screen.Stats },
            openGrammar = { screen = Screen.Grammar },
            openTraining = { screen = Screen.Training },
            openChapterTest = { screen = Screen.ChapterTest(it) },
            openReview = { screen = Screen.Review },
            openSettings = { screen = Screen.Settings },
            openBook = { screen = Screen.Book },
            openPhrasebook = { screen = Screen.Phrasebook },
            openRun = { screen = Screen.Run },
        )
        is Screen.Lesson -> {
            val lesson = app.lessons.byId(s.id)
            if (lesson == null) LaunchedEffect(s) { screen = Screen.Home } else {
                StudyTimer(app)
                LessonTimer(app, lesson.id)
                LessonScreen(app, lesson, onExit = home, onExercises = { screen = Screen.Exercises(s.id) }, navigate = { screen = it })
            }
        }
        is Screen.Exercises -> {
            val lesson = app.lessons.byId(s.id)
            if (lesson == null) LaunchedEffect(s) { screen = Screen.Home } else {
                StudyTimer(app)
                ExerciseScreen(app, lesson, onExit = home)
            }
        }
        Screen.Patterns -> {
            StudyTimer(app)
            PatternMixScreen(app, app.lessons.everything.filter { progress.isCompleted(it.id) }, onExit = home)
        }
        Screen.Dictation -> {
            StudyTimer(app)
            val done = app.lessons.everything.filter { progress.isCompleted(it.id) }
            DictationScreen(app, done.ifEmpty { app.lessons.all.take(1) }, onExit = home)
        }
        Screen.Speaking -> {
            StudyTimer(app)
            SpeakingScreen(app, onBack = home)
        }
        Screen.Stats -> StatsScreen(app, onBack = home, openLesson = { screen = Screen.Lesson(it) })
        Screen.Grammar -> GrammarCornerScreen(
            app,
            openTopic = { screen = Screen.Topic(it) },
            openVerbs = { screen = Screen.Verbs },
            openTrainer = { screen = Screen.Conjugation },
            openBook = { screen = Screen.Book },
            onBack = home,
        )
        is Screen.Topic -> {
            val topic = app.grammar.topic(s.id)
            if (topic == null) LaunchedEffect(s) { screen = Screen.Grammar } else {
                GrammarTopicScreen(app, topic, openLesson = { screen = Screen.Lesson(it) }, onBack = { screen = Screen.Grammar })
            }
        }
        Screen.Verbs -> VerbsScreen(app, openVerb = { screen = Screen.VerbPage(it) }, onBack = { screen = Screen.Grammar })
        is Screen.VerbPage -> {
            val verb = app.grammar.verb(s.infinitive)
            if (verb == null) LaunchedEffect(s) { screen = Screen.Verbs } else VerbScreen(app, verb, onBack = { screen = Screen.Verbs })
        }
        is Screen.ChapterTest -> {
            StudyTimer(app)
            val chapterLessons = app.lessons.all.filter { it.chapter == s.chapter }
            ChapterTestScreen(app, s.chapter, chapterLessons, onExit = home)
        }
        Screen.Training -> TrainingScreen(app, openRound = { screen = Screen.TrainingRound(it) }, onBack = home)
        is Screen.TrainingRound -> {
            StudyTimer(app)
            val kind = TRAINING_KINDS.firstOrNull { it.id == s.kind }
            TrainingRoundScreen(app, s.kind, "${kind?.icon ?: "🎯"} ${kind?.title ?: "Training"}",
                progress.reachedLesson(app.lessons.all).coerceAtLeast(1), onExit = { screen = Screen.Training })
        }
        Screen.Conjugation -> {
            StudyTimer(app)
            ConjugationScreen(app, progress.reachedLesson(app.lessons.all).coerceAtLeast(2), onExit = { screen = Screen.Grammar })
        }
        Screen.Shadow -> {
            StudyTimer(app)
            val done = app.lessons.everything.filter { progress.isCompleted(it.id) }
            ShadowScreen(app, done.ifEmpty { app.lessons.all.take(1) }, onExit = home)
        }
        Screen.Stories -> StoriesScreen(app, openStory = { screen = Screen.Story(it) }, onBack = home)
        is Screen.Story -> {
            val story = app.stories.byId(s.id)
            if (story == null) LaunchedEffect(s) { screen = Screen.Stories } else {
                StudyTimer(app)
                StoryScreen(app, story, onExit = { screen = Screen.Stories })
            }
        }
        Screen.Scenes -> ScenesScreen(app, openScene = { screen = Screen.Scene(it) }, onBack = home)
        is Screen.Scene -> {
            val scene = app.scenes.byId(s.id)
            if (scene == null) LaunchedEffect(s) { screen = Screen.Scenes } else {
                StudyTimer(app)
                SceneScreen(app, scene, onExit = { screen = Screen.Scenes })
            }
        }
        Screen.Daily -> {
            StudyTimer(app)
            DailyMixScreen(app, app.lessons.everything.filter { progress.isCompleted(it.id) }, onExit = home)
        }
        Screen.Review -> {
            StudyTimer(app)
            ReviewScreen(app, onExit = home)
        }
        Screen.Settings -> SettingsScreen(app, onBack = home)
        Screen.Book -> PatternBookScreen(app, onBack = home)
        Screen.Phrasebook -> PhrasebookScreen(app, onBack = home)
        Screen.Run -> RunScreen(app, onBack = home)
    }
}

/** Zählt die Zeit, solange eine Lektion oder Wiederholung offen ist. */
/** Misst die Zeit in einer Lektion, damit die Zeitangaben zu deinem Tempo passen. */
@Composable
private fun LessonTimer(app: HablaApp, lessonId: String) {
    DisposableEffect(lessonId) {
        val start = System.currentTimeMillis()
        onDispose {
            val seconds = (System.currentTimeMillis() - start) / 1000
            app.progress.update { it.withLessonTime(lessonId, seconds) }
        }
    }
}

@Composable
private fun StudyTimer(app: HablaApp) {
    DisposableEffect(Unit) {
        val start = System.currentTimeMillis()
        onDispose {
            val seconds = (System.currentTimeMillis() - start) / 1000
            app.progress.update { it.withStudyTime(ProgressRepository.today(), seconds) }
        }
    }
}
