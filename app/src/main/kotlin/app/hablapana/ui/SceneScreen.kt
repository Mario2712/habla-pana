package app.hablapana.ui

import app.hablapana.core.Language
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.foundation.shape.RoundedCornerShape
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
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateListOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import app.hablapana.HablaApp
import app.hablapana.audio.Listener
import app.hablapana.core.Lang
import app.hablapana.core.Scene
import app.hablapana.core.SceneOption
import app.hablapana.core.Scenes
import app.hablapana.data.ProgressRepository
import app.hablapana.ui.theme.Brand
import app.hablapana.ui.theme.Feedback
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch

/** Übersicht: alle Szenen, freigeschaltet nach der jeweiligen Lektion. */
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ScenesScreen(app: HablaApp, openScene: (String) -> Unit, onBack: () -> Unit) {
    val progress by app.progress.state.collectAsState()
    val lessons = app.lessons.all
    Scaffold(
        topBar = {
            TopAppBar(
                navigationIcon = { IconButton(onClick = onBack) { Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "Zurück") } },
                title = { Text("🎭 Szenen") },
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
                        Text("Ganze Gespräche durchspielen", fontWeight = FontWeight.Bold)
                        Text("Jemand spricht dich an, du antwortest frei ins Mikrofon. Je nachdem, was du sagst, geht das Gespräch anders weiter. Wenn du nicht weiterweißt: 💡 Hilfe.")
                    }
                }
            }
            items(app.scenes.all, key = { it.id }) { scene ->
                val unlocked = progress.isSceneUnlocked(scene, lessons)
                val done = scene.id in progress.scenes
                Card(
                    onClick = { openScene(scene.id) },
                    enabled = unlocked,
                    modifier = Modifier.fillMaxWidth().alpha(if (unlocked) 1f else 0.55f),
                    shape = RoundedCornerShape(18.dp),
                ) {
                    Row(Modifier.padding(14.dp), verticalAlignment = Alignment.CenterVertically) {
                        Text(scene.cover, fontSize = 30.sp)
                        Column(Modifier.padding(start = 14.dp).weight(1f)) {
                            Text(scene.title, fontWeight = FontWeight.ExtraBold, style = MaterialTheme.typography.titleMedium)
                            Text(
                                when {
                                    !unlocked -> "🔒 Nach Lektion ${scene.after}"
                                    else -> "${scene.subtitle} · ca. ${Scenes.turns(scene)}–${Scenes.turns(scene) + 2} Antworten"
                                },
                                style = MaterialTheme.typography.bodySmall,
                            )
                        }
                        if (done) Text("✅", fontSize = 20.sp)
                    }
                }
            }
        }
    }
}

private data class Msg(val speaker: String, val es: String, val de: String, val mine: Boolean)

/** Eine Szene: Chat mit einer Figur, du antwortest per Sprache. */
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun SceneScreen(app: HablaApp, scene: Scene, onExit: () -> Unit) {
    val context = LocalContext.current
    val listener = remember { Listener(context) }
    val player = rememberPlayer()
    val scope = rememberCoroutineScope()
    val canListen = remember { listener.isAvailable() }
    val progress by app.progress.state.collectAsState()

    var round by remember { mutableIntStateOf(0) }
    var nodeId by remember(round) { mutableStateOf(scene.start) }
    val messages = remember(round) { mutableStateListOf<Msg>() }
    var showDe by remember { mutableStateOf(progress.settings.showTranslations) }
    var showHelp by remember(round, nodeId) { mutableStateOf(false) }
    var misses by remember(round, nodeId) { mutableIntStateOf(0) }
    var notUnderstood by remember(round, nodeId) { mutableStateOf<String?>(null) }
    var busy by remember(round, nodeId) { mutableStateOf(false) }
    var spoken by remember(round) { mutableIntStateOf(0) }
    var helped by remember(round) { mutableIntStateOf(0) }
    val node = scene.nodes.getValue(nodeId)
    val listState = rememberLazyListState()
    val me = "Du"

    fun pitch(speaker: String) = if (scene.isFemale(speaker)) 1.25f else 0.85f

    // Die Figur spricht, sobald ein neuer Wechsel beginnt
    LaunchedEffect(round, nodeId) {
        messages += Msg(node.speaker, node.es, node.de, mine = false)
        player.play { app.speaker.speak(node.es, Lang.ES, pitch = pitch(node.speaker), region = scene.regions[node.speaker]) }
        if (node.isEnd) {
            app.progress.update { it.copy(scenes = it.scenes + (scene.id to ProgressRepository.today())) }
        }
    }
    LaunchedEffect(messages.size, showHelp, notUnderstood) {
        if (messages.isNotEmpty()) listState.animateScrollToItem(messages.size)
    }

    fun go(option: SceneOption, said: String, byHelp: Boolean) {
        busy = true
        messages += Msg(me, said, option.exampleDe.takeIf { byHelp } ?: "", mine = true)
        if (byHelp) helped++ else spoken++
        scope.launch {
            if (byHelp) {
                player.play { app.speaker.speak(option.example, Lang.ES) }
                delay(400 + option.example.length * 70L)
            } else {
                delay(500)
            }
            nodeId = option.next
        }
    }

    val mic = rememberMic(listener) { alternatives ->
        val i = Scenes.choose(node, alternatives)
        if (i != null) {
            notUnderstood = null
            go(node.options[i], alternatives.first(), byHelp = false)
        } else {
            misses++
            notUnderstood = alternatives.firstOrNull()
            if (misses >= 2) showHelp = true
        }
    }

    Scaffold(
        topBar = {
            TopAppBar(
                navigationIcon = { IconButton(onClick = onExit) { Icon(Icons.Filled.Close, contentDescription = "Schließen") } },
                title = { Text("${scene.cover} ${scene.title}", style = MaterialTheme.typography.titleMedium) },
                actions = {
                    ReportButton(app, "Szene „${scene.title}“ (${nodeId})", node.es, node.de)
                    ToggleChip("DE", showDe) { showDe = !showDe }
                },
            )
        },
    ) { padding ->
        Column(Modifier.fillMaxSize().padding(padding)) {
            LazyColumn(
                Modifier.weight(1f).fillMaxWidth(),
                state = listState,
                contentPadding = PaddingValues(12.dp),
                verticalArrangement = Arrangement.spacedBy(10.dp),
            ) {
                item {
                    Text(scene.setting, style = MaterialTheme.typography.bodyMedium, fontStyle = FontStyle.Italic,
                        color = MaterialTheme.colorScheme.onSurfaceVariant, textAlign = TextAlign.Center,
                        modifier = Modifier.fillMaxWidth().padding(bottom = 4.dp))
                }
                itemsIndexed(messages) { _, m ->
                    ChatBubble(
                        speakerName = m.speaker,
                        es = m.es,
                        de = if (showDe || m.mine) m.de.ifBlank { null } else null,
                        mine = m.mine,
                        active = false,
                        dim = false,
                        onClick = { player.play { app.speaker.speak(m.es, Lang.ES, pitch = if (m.mine) 1f else pitch(m.speaker), region = if (m.mine) null else scene.regions[m.speaker]) } },
                    )
                }
            }
            HorizontalDivider()
            Surface(tonalElevation = 3.dp) {
                Column(Modifier.fillMaxWidth().padding(16.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    if (node.isEnd) {
                        Text("🎉 Szene geschafft!", style = MaterialTheme.typography.headlineSmall, fontWeight = FontWeight.ExtraBold,
                            color = MaterialTheme.colorScheme.primary)
                        Text(
                            "$spoken von ${spoken + helped} Antworten hast du selbst gesprochen." +
                                if (helped == 0) " ${Language.current.phrases.excellent}" else " Beim nächsten Mal vielleicht ohne Hilfe?",
                        )
                        BigButton("🔁 Nochmal, anders antworten", { round++ })
                        SmallButton("Zur Übersicht", onExit, Modifier.fillMaxWidth())
                    } else {
                        Text("👉 ${node.task}", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
                        notUnderstood?.let {
                            Text("Das habe ich nicht verstanden: „$it“. Versuch's nochmal oder schau in die Hilfe.", color = Feedback.wrong)
                        }
                        mic.error?.let { Text(it, color = Feedback.wrong) }
                        MicStatus(mic)
                        if (showHelp) {
                            Text("Tipp auf eine Antwort, wenn du sie nehmen willst:", style = MaterialTheme.typography.bodySmall)
                            node.options.forEach { o ->
                                Card(
                                    onClick = { if (!busy) { mic.cancel(); go(o, o.example, byHelp = true) } },
                                    modifier = Modifier.fillMaxWidth(),
                                    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.secondaryContainer),
                                ) {
                                    Column(Modifier.padding(horizontal = 14.dp, vertical = 10.dp)) {
                                        Text(o.label, style = MaterialTheme.typography.labelMedium, color = MaterialTheme.colorScheme.onSurfaceVariant)
                                        Text(o.example, fontWeight = FontWeight.Bold, color = MaterialTheme.colorScheme.primary)
                                        if (o.exampleDe.isNotBlank()) Text(o.exampleDe, style = MaterialTheme.typography.bodySmall)
                                    }
                                }
                            }
                        }
                        Row(horizontalArrangement = Arrangement.spacedBy(8.dp), verticalAlignment = Alignment.CenterVertically) {
                            BigButton(
                                if (mic.listening) "⏹ Fertig" else "🎤 Antworten",
                                { if (mic.listening) mic.cancel() else { notUnderstood = null; mic.start() } },
                                Modifier.weight(1f),
                                enabled = canListen && !busy,
                            )
                            SmallButton(if (showHelp) "Hilfe zu" else "💡 Hilfe", { showHelp = !showHelp }, Modifier.weight(0.6f))
                        }
                        SmallButton("🔊 Nochmal hören", {
                            player.play { app.speaker.speak(node.es, Lang.ES, slow = true, pitch = pitch(node.speaker), region = scene.regions[node.speaker]) }
                        }, Modifier.fillMaxWidth())
                        if (!canListen) Text("Spracherkennung ist nicht verfügbar: Nimm die Antworten aus der Hilfe.",
                            style = MaterialTheme.typography.bodySmall)
                    }
                }
            }
        }
    }
}
