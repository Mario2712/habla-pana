package app.hablapana.ui

import app.hablapana.core.Language
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Settings
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.TopAppBar
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import app.hablapana.HablaApp
import app.hablapana.core.ChapterTests
import app.hablapana.core.DailyMix
import app.hablapana.core.Lesson
import app.hablapana.core.Progress
import app.hablapana.data.ProgressRepository
import app.hablapana.ui.theme.Brand
import app.hablapana.ui.theme.Feedback
import java.time.LocalDate
import java.time.LocalTime
import kotlin.math.roundToInt

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun HomeScreen(
    app: HablaApp,
    openLesson: (String) -> Unit,
    openExercises: (String) -> Unit,
    openPatterns: () -> Unit,
    openDaily: () -> Unit,
    openScenes: () -> Unit,
    openStories: () -> Unit,
    openShadow: () -> Unit,
    openDictation: () -> Unit,
    openSpeaking: () -> Unit,
    openStats: () -> Unit,
    openGrammar: () -> Unit,
    openTraining: () -> Unit,
    openChapterTest: (String) -> Unit,
    openReview: () -> Unit,
    openSettings: () -> Unit,
    openBook: () -> Unit,
    openPhrasebook: () -> Unit,
    openRun: () -> Unit,
) {
    val progress by app.progress.state.collectAsState()
    val lessons = app.lessons.all
    val today = ProgressRepository.today()
    val stats = remember(progress, today) { progress.cardStats(today) }
    val current = remember(progress) { lessons.firstOrNull { !progress.isCompleted(it.id) } }
    val run by app.run.state.collectAsState()

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("Habla Pana", fontWeight = FontWeight.Bold) },
                actions = {
                    TextButton(onClick = openStats) { Text("📊", fontSize = 20.sp) }
                    IconButton(onClick = openSettings) { Icon(Icons.Filled.Settings, contentDescription = "Einstellungen") }
                },
            )
        },
    ) { padding ->
        LazyColumn(
            modifier = Modifier.fillMaxSize().padding(padding),
            contentPadding = PaddingValues(start = 16.dp, end = 16.dp, bottom = 24.dp),
            verticalArrangement = Arrangement.spacedBy(14.dp),
        ) {
            item { Hero(current, progress, current?.let { progress.minutesFor(it, lessons) } ?: 0, onStart = { current?.let { openLesson(it.id) } ?: openPatterns() }) }
            item { WeekStrip(progress, today) }
            item { DailyCard(progress, today, openDaily) }
            if (progress.backupDue(today)) {
                item {
                    Card(
                        onClick = openSettings,
                        modifier = Modifier.fillMaxWidth(),
                        shape = RoundedCornerShape(16.dp),
                        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.secondaryContainer),
                    ) {
                        Row(Modifier.padding(14.dp), verticalAlignment = Alignment.CenterVertically) {
                            Text("💾", fontSize = 24.sp)
                            Column(Modifier.padding(start = 12.dp).weight(1f)) {
                                Text("Lernstand sichern", fontWeight = FontWeight.Bold)
                                Text(
                                    if (progress.lastBackup < 0) "Noch nie gesichert. Ein Tipp, und nichts geht verloren."
                                    else "Letzte Sicherung vor ${today - progress.lastBackup} Tagen.",
                                    style = MaterialTheme.typography.bodySmall,
                                )
                            }
                            Text("›", fontSize = 24.sp)
                        }
                    }
                }
            }
            item {
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        Tile(if (stats.due > 0) "${stats.due}" else "✓", "🔁 Wiederholen", Modifier.weight(1f), enabled = stats.due > 0, onClick = openReview)
                        Tile("🧱", "Satzbaukasten", Modifier.weight(1f), enabled = progress.completed.isNotEmpty(), onClick = openPatterns)
                    }
                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        Tile("📐", "Grammatik", Modifier.weight(1f), onClick = openGrammar)
                        Tile("🧳", "Spickzettel", Modifier.weight(1f), onClick = openPhrasebook)
                    }
                    val sceneInfo = remember(progress) {
                        val all = app.scenes.all
                        all.count { progress.isSceneUnlocked(it, lessons) } to all.count { it.id in progress.scenes }
                    }
                    Tile("🎯", "Training · Fragen stellen, andere Personen, Zahlen hören, Fehlerjagd", Modifier.fillMaxWidth(),
                        enabled = progress.completed.isNotEmpty(), onClick = openTraining)
                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        Tile("🗣️", "Nachsprechen", Modifier.weight(1f), onClick = openShadow)
                        Tile("✍️", "Diktat", Modifier.weight(1f), onClick = openDictation)
                    }
                    Tile("🎙️", "Sprechprobe · eine Minute frei sprechen, pro Kapitel", Modifier.fillMaxWidth(), onClick = openSpeaking)
                    val storyInfo = remember(progress) {
                        val all = app.stories.all
                        all.count { progress.isStoryUnlocked(it, lessons) } to all.count { it.id in progress.stories }
                    }
                    Tile(
                        "🎧",
                        if (storyInfo.first == 0) "Geschichten · Hören in normalem Tempo, ab Lektion ${app.stories.all.firstOrNull()?.after ?: 1}"
                        else "Geschichten · Hören in normalem Tempo · ${storyInfo.second} von ${app.stories.all.size} gehört",
                        Modifier.fillMaxWidth(),
                        enabled = storyInfo.first > 0,
                        onClick = openStories,
                    )
                    Tile(
                        "🎭",
                        if (sceneInfo.first == 0) "Szenen · ganze Gespräche durchspielen, ab Lektion ${app.scenes.all.firstOrNull()?.after ?: 1}"
                        else "Szenen · ganze Gespräche durchspielen · ${sceneInfo.second} von ${app.scenes.all.size} gespielt",
                        Modifier.fillMaxWidth(),
                        enabled = sceneInfo.first > 0,
                        onClick = openScenes,
                    )
                    Tile(
                        if (run.running) "🏃 läuft …" else "🏃",
                        if (run.running) "Lauf-Modus · ${run.title} · ${(run.index + 1) * 100 / run.total.coerceAtLeast(1)} %" else "Lauf-Modus · Hörlektion oder Satztraining, z. B. beim Joggen",
                        Modifier.fillMaxWidth(),
                        onClick = openRun,
                    )
                }
            }
            app.lessons.byChapter.forEach { (chapter, list) ->
                if (chapter.isNotBlank()) {
                    item {
                        Row(Modifier.fillMaxWidth().padding(top = 6.dp, start = 4.dp), verticalAlignment = Alignment.CenterVertically) {
                            Text(chapter.uppercase(), style = MaterialTheme.typography.labelLarge, fontWeight = FontWeight.ExtraBold,
                                color = MaterialTheme.colorScheme.onSurfaceVariant, modifier = Modifier.weight(1f))
                            if (ChapterTests.isUnlocked(list, progress)) {
                                val best = progress.chapterTests[chapter]
                                TextButton(onClick = { openChapterTest(chapter) }) {
                                    Text(if (best == null) "📝 Kapiteltest" else "📝 Test · $best %", style = MaterialTheme.typography.labelLarge)
                                }
                            }
                        }
                    }
                }
                items(list, key = { it.id }) { lesson ->
                    val index = lessons.indexOfFirst { it.id == lesson.id }
                    LessonRow(
                        lesson = lesson,
                        index = index,
                        progress = progress,
                        minutes = progress.minutesFor(lesson, lessons),
                        unlocked = progress.isUnlocked(lessons, index),
                        onClick = { openLesson(lesson.id) },
                        onExercises = { openExercises(lesson.id) },
                    )
                }
            }
            if (app.lessons.toolbox.isNotEmpty()) {
                item {
                    Column(Modifier.padding(top = 6.dp, start = 4.dp)) {
                        Text("🧰 WERKZEUGKASTEN", style = MaterialTheme.typography.labelLarge, fontWeight = FontWeight.ExtraBold,
                            color = MaterialTheme.colorScheme.onSurfaceVariant)
                        Text("Zusatzlektionen: Datum, große Zahlen, lo/la/le, por/para, Wohnen und eine Aussprache-Reihe.",
                            style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                    }
                }
                items(app.lessons.toolbox, key = { it.id }) { lesson ->
                    LessonRow(
                        lesson = lesson,
                        index = lesson.number,
                        progress = progress,
                        minutes = progress.minutesFor(lesson, lessons),
                        unlocked = progress.isToolboxUnlocked(lesson, lessons),
                        onClick = { openLesson(lesson.id) },
                        onExercises = { openExercises(lesson.id) },
                    )
                }
            }
        }
    }
}

private fun greeting(): String = when (LocalTime.now().hour) {
    in 5..11 -> Language.current.phrases.morning
    in 12..18 -> Language.current.phrases.afternoon
    else -> Language.current.phrases.evening
}

private fun fraction(lesson: Lesson, progress: Progress): Float = when {
    progress.isCompleted(lesson.id) -> 1f
    else -> (progress.position[lesson.id] ?: 0).toFloat() / lesson.steps.size
}

@Composable
private fun Hero(current: Lesson?, progress: Progress, minutes: Int, onStart: () -> Unit) {
    val shape = RoundedCornerShape(24.dp)
    Box(
        Modifier.fillMaxWidth().clip(shape)
            .background(Brush.linearGradient(listOf(Brand.navy, Brand.indigo, Brand.sun.copy(alpha = 0.85f))))
            .padding(18.dp),
    ) {
        Text("★★★★★★★★", color = Color.White.copy(alpha = 0.85f), fontSize = 9.sp, letterSpacing = 3.sp,
            modifier = Modifier.align(Alignment.TopEnd))
        Column {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Avatar(Language.current.mentor, size = 42, color = Brand.gold, textColor = Brand.goldInk)
                Spacer(Modifier.width(10.dp))
                Column {
                    Text(greeting(), color = Color.White, style = MaterialTheme.typography.titleLarge, fontWeight = FontWeight.Bold)
                    Text(if (current != null) "${Language.current.mentor} wartet schon auf dich" else "Du hast alle Lektionen geschafft!",
                        color = Color.White.copy(alpha = 0.8f), style = MaterialTheme.typography.bodySmall)
                }
            }
            Spacer(Modifier.height(14.dp))
            Row(verticalAlignment = Alignment.CenterVertically) {
                Column(Modifier.weight(1f)) {
                    Text(if (current != null) "Heute dran · Lektion ${current.number}" else "Weiter üben",
                        color = Color.White.copy(alpha = 0.85f), style = MaterialTheme.typography.bodyMedium)
                    Text(current?.title ?: "Satzbaukasten", color = Color.White,
                        style = MaterialTheme.typography.headlineSmall, fontWeight = FontWeight.ExtraBold)
                }
                if (current != null) {
                    val f = fraction(current, progress)
                    Box(contentAlignment = Alignment.Center, modifier = Modifier.size(56.dp)) {
                        CircularProgressIndicator(
                            progress = { f },
                            modifier = Modifier.size(56.dp),
                            color = Brand.gold,
                            trackColor = Color.White.copy(alpha = 0.25f),
                            strokeWidth = 5.dp,
                        )
                        Text("${(f * 100).roundToInt()} %", color = Color.White, fontSize = 12.sp, fontWeight = FontWeight.Bold)
                    }
                }
            }
            Spacer(Modifier.height(14.dp))
            val label = when {
                current == null -> "🧱 Neue Sätze bauen"
                (progress.position[current.id] ?: 0) > 0 -> {
                    val left = (minutes * (1 - fraction(current, progress))).roundToInt().coerceAtLeast(1)
                    "▶ Weiterlernen · noch $left Min"
                }
                else -> "▶ Los geht's · $minutes Min"
            }
            Button(
                onClick = onStart,
                modifier = Modifier.fillMaxWidth().height(52.dp),
                shape = RoundedCornerShape(16.dp),
                colors = ButtonDefaults.buttonColors(containerColor = Brand.gold, contentColor = Brand.goldInk),
            ) { Text(label, fontWeight = FontWeight.ExtraBold, style = MaterialTheme.typography.titleMedium) }
        }
    }
}

private val dayNames = listOf("Mo", "Di", "Mi", "Do", "Fr", "Sa", "So")

@Composable
private fun WeekStrip(progress: Progress, today: Long) {
    Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
        Row(Modifier.fillMaxWidth().padding(horizontal = 4.dp)) {
            Text("Diese Woche", style = MaterialTheme.typography.labelLarge, modifier = Modifier.weight(1f))
            val streak = progress.streak(today)
            if (streak > 0) Text("🔥 $streak ${if (streak == 1) "Tag" else "Tage"} in Folge", style = MaterialTheme.typography.labelLarge)
        }
        Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
            for (day in today - 6..today) {
                val minutes = progress.minutesOn(day)
                val name = dayNames[LocalDate.ofEpochDay(day).dayOfWeek.value - 1]
                Column(horizontalAlignment = Alignment.CenterHorizontally, verticalArrangement = Arrangement.spacedBy(4.dp)) {
                    val base = Modifier.size(34.dp).clip(CircleShape).background(if (minutes > 0) Brand.gold else Brand.sand)
                    Box(
                        if (day == today) base.border(2.dp, Brand.navy, CircleShape) else base,
                        contentAlignment = Alignment.Center,
                    ) {
                        Text(if (minutes > 0) "$minutes" else "·", fontSize = 11.sp, fontWeight = FontWeight.Bold,
                            color = if (minutes > 0) Brand.goldInk else Color(0xFF8A8070))
                    }
                    Text(name, style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                }
            }
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
/** Täglicher Mix: hervorgehoben, weil er das Gelernte aus allen Lektionen frisch hält. */
@Composable
private fun DailyCard(progress: Progress, today: Long, onClick: () -> Unit) {
    val ready = progress.completed.isNotEmpty()
    val done = progress.dailyDone == today
    val due = remember(progress, today) { progress.dueItems(today) }
    Card(
        onClick = onClick,
        enabled = ready,
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(20.dp),
        colors = CardDefaults.cardColors(
            containerColor = if (done) MaterialTheme.colorScheme.surfaceVariant else Brand.sun.copy(alpha = 0.22f),
        ),
    ) {
        Row(Modifier.padding(16.dp), verticalAlignment = Alignment.CenterVertically) {
            Text(if (done) "✅" else "☀️", fontSize = 30.sp)
            Column(Modifier.padding(start = 14.dp).weight(1f)) {
                Text("Täglicher Mix", fontWeight = FontWeight.ExtraBold, style = MaterialTheme.typography.titleMedium)
                Text(
                    when {
                        !ready -> "Nach deiner ersten Lektion geht's los."
                        done -> "Heute geschafft. ${Language.current.phrases.great} Noch eine Runde geht immer."
                        due > 0 -> "${DailyMix.SIZE} Aufgaben aus allen Lektionen · $due fällig"
                        else -> "${DailyMix.SIZE} Aufgaben aus allen Lektionen · etwa 10 Minuten"
                    },
                    style = MaterialTheme.typography.bodySmall,
                )
            }
            if (ready && !done) Text("▶", fontSize = 22.sp, color = Brand.navy, fontWeight = FontWeight.ExtraBold)
        }
    }
}

@Composable
private fun Tile(big: String, label: String, modifier: Modifier, enabled: Boolean = true, onClick: () -> Unit) {
    Card(
        onClick = onClick,
        enabled = enabled,
        modifier = modifier,
        shape = RoundedCornerShape(16.dp),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
        elevation = CardDefaults.cardElevation(defaultElevation = 1.dp),
    ) {
        Column(Modifier.padding(12.dp)) {
            Text(big, fontSize = 22.sp, fontWeight = FontWeight.ExtraBold)
            Text(label, style = MaterialTheme.typography.labelMedium)
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun LessonRow(
    lesson: Lesson,
    index: Int,
    progress: Progress,
    minutes: Int,
    unlocked: Boolean,
    onClick: () -> Unit,
    onExercises: () -> Unit,
) {
    val done = progress.isCompleted(lesson.id)
    val f = fraction(lesson, progress)
    Card(
        onClick = onClick,
        enabled = unlocked,
        modifier = Modifier.fillMaxWidth().alpha(if (unlocked) 1f else 0.55f),
        shape = RoundedCornerShape(18.dp),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface, disabledContainerColor = MaterialTheme.colorScheme.surface),
        elevation = CardDefaults.cardElevation(defaultElevation = 1.dp),
    ) {
        Row(Modifier.padding(10.dp), verticalAlignment = Alignment.CenterVertically) {
            Box(
                Modifier.size(56.dp).clip(RoundedCornerShape(14.dp)).background(Brand.covers[index % Brand.covers.size]),
                contentAlignment = Alignment.Center,
            ) { Text(if (unlocked) lesson.cover else "🔒", fontSize = 28.sp) }
            Spacer(Modifier.width(12.dp))
            Column(Modifier.weight(1f)) {
                Text("${lesson.shortLabel} · ${lesson.title}", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.ExtraBold)
                Text("${lesson.subtitle} · ca. $minutes Min", style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                if (unlocked) {
                    LinearProgressIndicator(
                        progress = { f },
                        modifier = Modifier.padding(top = 6.dp).fillMaxWidth().height(5.dp).clip(RoundedCornerShape(3.dp)),
                        color = if (done) Feedback.good else Brand.gold,
                        trackColor = Brand.sand,
                        drawStopIndicator = {},
                    )
                } else {
                    Text("nach Lektion ${if (lesson.isToolbox) lesson.after else lesson.number - 1}", style = MaterialTheme.typography.labelSmall)
                }
            }
            if (unlocked) {
                TextButton(onClick = onExercises) {
                    Text("🎯\nÜben", textAlign = TextAlign.Center, style = MaterialTheme.typography.labelSmall)
                }
            }
        }
    }
}

/** Runder Avatar mit Anfangsbuchstaben. */
@Composable
fun Avatar(name: String, size: Int = 32, color: Color = Brand.person(name), textColor: Color = Color.White) {
    Box(Modifier.size(size.dp).clip(CircleShape).background(color), contentAlignment = Alignment.Center) {
        Text(name.take(1), color = textColor, fontWeight = FontWeight.ExtraBold, fontSize = (size * 0.42f).sp)
    }
}
