package app.hablapana.ui

import android.Manifest
import android.content.pm.PackageManager
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.TopAppBar
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.core.content.ContextCompat
import app.hablapana.HablaApp
import app.hablapana.audio.Recorder
import app.hablapana.audio.Recording
import app.hablapana.core.SpeakingPrompt
import app.hablapana.core.SpeakingTests
import app.hablapana.ui.theme.Brand
import app.hablapana.ui.theme.Feedback
import kotlinx.coroutines.delay

/** Sprechprobe: pro Kapitel eine Minute frei sprechen, aufnehmen, später vergleichen. */
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun SpeakingScreen(app: HablaApp, onBack: () -> Unit) {
    val context = LocalContext.current
    val progress by app.progress.state.collectAsState()
    val recorder = remember { Recorder(context) }
    DisposableEffect(Unit) { onDispose { recorder.release() } }
    var recordingChapter by remember { mutableStateOf<Int?>(null) }
    var seconds by remember { mutableIntStateOf(0) }
    var playing by remember { mutableStateOf<String?>(null) }
    var refresh by remember { mutableIntStateOf(0) }
    var error by remember { mutableStateOf<String?>(null) }
    var pendingChapter by remember { mutableStateOf<Int?>(null) }

    fun startRecording(chapter: Int) {
        error = null
        runCatching {
            recorder.start(chapter, SpeakingTests.MAX_SECONDS) { recordingChapter = null; refresh++ }
            recordingChapter = chapter
            seconds = 0
        }.onFailure { error = "Die Aufnahme konnte nicht starten." }
    }
    val permission = rememberLauncherForActivityResult(ActivityResultContracts.RequestPermission()) { granted ->
        val c = pendingChapter
        if (granted && c != null) startRecording(c) else if (!granted) error = "Ohne Mikrofon geht die Aufnahme leider nicht."
    }
    LaunchedEffect(recordingChapter) {
        while (recordingChapter != null) {
            delay(1000)
            seconds++
            if (seconds >= SpeakingTests.MAX_SECONDS + 2) { recorder.stop(); recordingChapter = null; refresh++ }
        }
    }

    Scaffold(
        topBar = {
            TopAppBar(
                navigationIcon = { IconButton(onClick = onBack) { Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "Zurück") } },
                title = { Text("🎙️ Sprechprobe") },
            )
        },
    ) { padding ->
        LazyColumn(
            Modifier.fillMaxSize().padding(padding),
            contentPadding = PaddingValues(16.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp),
        ) {
            item { QuietNotice(app, "Die Sprechprobe") }
            item {
                Card(colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.primaryContainer)) {
                    Column(Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
                        Text("Eine Minute frei sprechen", fontWeight = FontWeight.Bold)
                        Text("Am Ende jedes Kapitels nimmst du dich eine Minute lang auf. In ein paar Monaten hörst du dir die alten Aufnahmen an und staunst, wie viel sich getan hat.")
                        Text("Die Aufnahmen bleiben nur auf diesem Handy und sind nicht in der Sicherung enthalten.", style = MaterialTheme.typography.bodySmall)
                    }
                }
            }
            error?.let { item { Text(it, color = Feedback.wrong) } }
            items(SpeakingTests.prompts, key = { it.chapter }) { prompt ->
                val unlocked = SpeakingTests.isUnlocked(prompt, progress, app.lessons.all)
                val recordings = remember(refresh, prompt.chapter) { recorder.list(prompt.chapter) }
                ChapterCard(
                    prompt = prompt,
                    unlocked = unlocked,
                    recordings = recordings,
                    recording = recordingChapter == prompt.chapter,
                    seconds = seconds,
                    busy = recordingChapter != null && recordingChapter != prompt.chapter,
                    playing = playing,
                    onRecord = {
                        if (recordingChapter == prompt.chapter) {
                            recorder.stop(); recordingChapter = null; refresh++
                        } else if (ContextCompat.checkSelfPermission(context, Manifest.permission.RECORD_AUDIO) == PackageManager.PERMISSION_GRANTED) {
                            startRecording(prompt.chapter)
                        } else {
                            pendingChapter = prompt.chapter
                            permission.launch(Manifest.permission.RECORD_AUDIO)
                        }
                    },
                    onPlay = { r ->
                        if (playing == r.file.name) { recorder.stopPlaying(); playing = null } else {
                            runCatching { recorder.play(r.file) { playing = null }; playing = r.file.name }
                        }
                    },
                    onDelete = { r -> recorder.delete(r); refresh++ },
                )
            }
        }
    }
}

@Composable
private fun ChapterCard(
    prompt: SpeakingPrompt,
    unlocked: Boolean,
    recordings: List<Recording>,
    recording: Boolean,
    seconds: Int,
    busy: Boolean,
    playing: String?,
    onRecord: () -> Unit,
    onPlay: (Recording) -> Unit,
    onDelete: (Recording) -> Unit,
) {
    Card(Modifier.fillMaxWidth().alpha(if (unlocked) 1f else 0.55f), shape = RoundedCornerShape(18.dp)) {
        Column(Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
            Text("Kapitel ${prompt.chapter} · ${prompt.title}", fontWeight = FontWeight.ExtraBold, style = MaterialTheme.typography.titleMedium)
            if (!unlocked) {
                Text("🔒 Nach Lektion ${prompt.after}", style = MaterialTheme.typography.bodySmall)
                return@Column
            }
            Text(prompt.task)
            Text("Hilfen: " + prompt.hints.joinToString(" · "), style = MaterialTheme.typography.bodySmall, color = Brand.navyLight)
            BigButton(
                if (recording) "⏹ Stopp · ${SpeakingTests.MAX_SECONDS - seconds} s" else "🎙️ Aufnehmen (1 Minute)",
                onRecord,
                enabled = !busy,
            )
            var confirm by remember { mutableStateOf<String?>(null) }
            recordings.forEach { r ->
                Row(verticalAlignment = Alignment.CenterVertically) {
                    TextButton(onClick = { onPlay(r) }) { Text(if (playing == r.file.name) "❚❚" else "▶", fontSize = 18.sp) }
                    Text(r.label, Modifier.weight(1f), style = MaterialTheme.typography.bodyMedium)
                    TextButton(onClick = {
                        if (confirm == r.file.name) { onDelete(r); confirm = null } else confirm = r.file.name
                    }) { Text(if (confirm == r.file.name) "Wirklich?" else "Löschen", color = if (confirm == r.file.name) Feedback.wrong else Brand.navyLight) }
                }
            }
        }
    }
}
