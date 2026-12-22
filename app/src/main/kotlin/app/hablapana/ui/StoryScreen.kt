package app.hablapana.ui

import app.hablapana.core.Language
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.Close
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateMapOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.text.font.FontStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import app.hablapana.HablaApp
import app.hablapana.core.Lang
import app.hablapana.core.Story
import app.hablapana.data.ProgressRepository
import app.hablapana.ui.theme.Brand
import kotlinx.coroutines.delay

/** Tempo der Geschichten: normal gesprochen, wie im echten Leben. */
private const val NORMAL = 1.0f
private const val SLOWER = 0.8f

/** Übersicht der Hörgeschichten. */
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun StoriesScreen(app: HablaApp, openStory: (String) -> Unit, onBack: () -> Unit) {
    val progress by app.progress.state.collectAsState()
    val lessons = app.lessons.all
    Scaffold(
        topBar = {
            TopAppBar(
                navigationIcon = { IconButton(onClick = onBack) { Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "Zurück") } },
                title = { Text("🎧 Geschichten") },
            )
        },
    ) { padding ->
        LazyColumn(
            Modifier.fillMaxSize().padding(padding),
            contentPadding = PaddingValues(16.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp),
        ) {
            item {
                Card(colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.primaryContainer)) {
                    Column(Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
                        Text("Hören wie im echten Leben", fontWeight = FontWeight.Bold)
                        Text("Kurze Geschichten in normalem Tempo. Erst nur hören, dann Fragen beantworten, dann mitlesen. Du musst nicht jedes Wort verstehen: Worum geht's?")
                    }
                }
            }
            items(app.stories.all, key = { it.id }) { story ->
                val unlocked = progress.isStoryUnlocked(story, lessons)
                Card(
                    onClick = { openStory(story.id) },
                    enabled = unlocked,
                    modifier = Modifier.fillMaxWidth().alpha(if (unlocked) 1f else 0.55f),
                    shape = RoundedCornerShape(18.dp),
                ) {
                    Row(Modifier.padding(14.dp), verticalAlignment = Alignment.CenterVertically) {
                        Text(story.cover, fontSize = 30.sp)
                        Column(Modifier.padding(start = 14.dp).weight(1f)) {
                            Text(story.title, fontWeight = FontWeight.ExtraBold, style = MaterialTheme.typography.titleMedium)
                            Text(if (unlocked) story.subtitle else "🔒 Nach Lektion ${story.after}", style = MaterialTheme.typography.bodySmall)
                        }
                        if (story.id in progress.stories) Text("✅", fontSize = 20.sp)
                    }
                }
            }
        }
    }
}

/** Eine Geschichte: 1. hören, 2. Fragen, 3. Text mit Übersetzung. */
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun StoryScreen(app: HablaApp, story: Story, onExit: () -> Unit) {
    val player = rememberPlayer()
    var current by remember { mutableIntStateOf(-1) }
    var slower by remember { mutableStateOf(false) }
    var showText by remember { mutableStateOf(false) }
    var heard by remember { mutableStateOf(false) }
    val answers = remember { mutableStateMapOf<Int, Int>() }
    val orders = remember { story.questions.map { it.options.indices.shuffled() } }

    fun pitch(speaker: String) = if (story.isFemale(speaker)) 1.2f else 0.9f
    fun speed() = if (slower) SLOWER else NORMAL
    fun playAll(from: Int = 0) = player.play {
        try {
            for (i in from until story.lines.size) {
                current = i
                val l = story.lines[i]
                app.speaker.speak(l.es, Lang.ES, pitch = pitch(l.speaker), speed = speed(), region = story.regions[l.speaker])
                delay(250)
            }
            heard = true
        } finally {
            current = -1
        }
    }
    fun playLine(i: Int) = player.play {
        current = i
        try {
            val l = story.lines[i]
            app.speaker.speak(l.es, Lang.ES, pitch = pitch(l.speaker), speed = speed(), region = story.regions[l.speaker])
        } finally {
            current = -1
        }
    }
    val allAnswered = answers.size == story.questions.size
    val right = answers.count { (q, a) -> story.questions[q].answer == a }

    Scaffold(
        topBar = {
            TopAppBar(
                navigationIcon = { IconButton(onClick = onExit) { Icon(Icons.Filled.Close, contentDescription = "Schließen") } },
                title = { Text("${story.cover} ${story.title}", style = MaterialTheme.typography.titleMedium) },
                actions = {
                    val line = story.lines.getOrNull(current)
                    ReportButton(app, "Geschichte „${story.title}“" + if (line != null) ", Satz ${current + 1}" else "", line?.es ?: "", line?.de ?: "")
                },
            )
        },
    ) { padding ->
        Column(
            Modifier.fillMaxSize().padding(padding).verticalScroll(rememberScrollState()).padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp),
        ) {
            Text(story.intro, fontStyle = FontStyle.Italic, color = MaterialTheme.colorScheme.onSurfaceVariant)

            Label("1 · Hören")
            Text("Hör die ganze Geschichte, ohne mitzulesen. Gern auch zweimal.", style = MaterialTheme.typography.bodySmall)
            BigButton(
                when {
                    player.isPlaying -> "❚❚ Anhalten"
                    heard -> "▶ Nochmal anhören"
                    else -> "▶ Geschichte anhören"
                },
                { if (player.isPlaying) player.stop() else playAll() },
            )
            if (current >= 0) Text("Satz ${current + 1} von ${story.lines.size}", style = MaterialTheme.typography.labelLarge, color = Brand.sun)
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                ToggleChip("🐢 Etwas langsamer", slower) { slower = !slower }
                ToggleChip("📄 Text zeigen", showText) { showText = !showText }
            }

            HorizontalDivider()
            Label("2 · Was hast du verstanden?")
            story.questions.forEachIndexed { qi, q ->
                Text(q.question, style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
                val chosen = answers[qi]
                orders[qi].forEach { oi ->
                    val state = when { chosen == null -> null; oi == q.answer -> true; oi == chosen -> false; else -> null }
                    ChoiceButton(q.options[oi], state) { if (chosen == null) answers[qi] = oi }
                }
                if (chosen != null && q.explanation.isNotBlank()) Text("💡 ${q.explanation}", style = MaterialTheme.typography.bodySmall)
            }
            if (allAnswered) {
                Text(
                    "$right von ${story.questions.size} richtig. " + when {
                        right == story.questions.size -> "${Language.current.phrases.excellent} Du verstehst normales Tempo."
                        right >= story.questions.size / 2 -> "${Language.current.phrases.good} Hör nochmal rein und lies mit."
                        else -> "Kein Problem: Lies mit und hör dann nochmal."
                    },
                    fontWeight = FontWeight.Bold,
                )
            }

            HorizontalDivider()
            Label("3 · Mitlesen")
            if (!showText && !allAnswered) {
                SmallButton("Text mit Übersetzung zeigen", { showText = true }, Modifier.fillMaxWidth())
            } else {
                Text("Tipp auf einen Satz, um ihn einzeln zu hören.", style = MaterialTheme.typography.bodySmall)
                story.lines.forEachIndexed { i, l ->
                    Card(
                        Modifier.fillMaxWidth().clickable { playLine(i) },
                        colors = CardDefaults.cardColors(
                            containerColor = if (i == current) Brand.sun.copy(alpha = 0.25f) else MaterialTheme.colorScheme.surface,
                        ),
                    ) {
                        Column(Modifier.padding(horizontal = 14.dp, vertical = 10.dp)) {
                            if (story.voices.size > 1) Text(l.speaker, style = MaterialTheme.typography.labelSmall, color = Brand.person(l.speaker), fontWeight = FontWeight.Bold)
                            Text(l.es, style = MaterialTheme.typography.bodyLarge, fontWeight = FontWeight.SemiBold)
                            Text(l.de, style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                        }
                    }
                }
                if (story.words.isNotEmpty()) {
                    Text("Worthilfen", style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.Bold)
                    story.words.forEach { w -> Text("${w.es} – ${w.de}", style = MaterialTheme.typography.bodyMedium) }
                }
            }
            BigButton("✅ Fertig", {
                player.stop()
                app.progress.update { it.copy(stories = it.stories + (story.id to ProgressRepository.today())) }
                onExit()
            })
        }
    }
}
