package app.hablapana.ui

import app.hablapana.core.Language
import android.Manifest
import android.os.Build
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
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
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.RadioButton
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import app.hablapana.HablaApp
import app.hablapana.core.Lesson
import app.hablapana.core.Episode
import app.hablapana.core.Lang
import app.hablapana.core.RunPlan
import app.hablapana.run.RunController
import app.hablapana.ui.theme.Brand

/** 🏃 Lauf-Modus: Auswahl und Steuerung. Läuft bei gesperrtem Bildschirm weiter. */
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun RunScreen(app: HablaApp, onBack: () -> Unit) {
    val run by app.run.state.collectAsState()
    Scaffold(
        topBar = {
            TopAppBar(
                navigationIcon = { IconButton(onClick = onBack) { Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "Zurück") } },
                title = { Text("🏃 Lauf-Modus") },
            )
        },
    ) { padding ->
        Box(Modifier.fillMaxSize().padding(padding)) {
            if (run.running) Running(app, run) else Setup(app)
        }
    }
}

@Composable
private fun Setup(app: HablaApp) {
    val progress by app.progress.state.collectAsState()
    val settings = progress.settings
    val all = app.lessons.all
    val completed = remember(progress) { app.lessons.everything.filter { progress.isCompleted(it.id) } }
    val unlocked = remember(progress) {
        all.filterIndexed { i, _ -> progress.isUnlocked(all, i) } +
            app.lessons.toolbox.filter { progress.isToolboxUnlocked(it, all) }
    }
    // null = alles gemischt aus abgeschlossenen Lektionen
    val current = remember(progress) { unlocked.firstOrNull { !it.isToolbox && !progress.isCompleted(it.id) } ?: unlocked.lastOrNull() }
    var source by remember {
        mutableStateOf<Lesson?>(if (settings.runEpisode || completed.isEmpty()) current else null)
    }
    val episode = settings.runEpisode
    val episodeCues = remember(source, episode) { source?.takeIf { episode }?.let { Episode.build(it) } }

    fun start() {
        val cues = episodeCues
        if (cues != null) {
            val lesson = source ?: return
            app.run.start("Hörlektion · ${lesson.label} · ${lesson.title}", cues, settings.runPause, settings.runRepeat)
            return
        }
        val lessons = source?.let { listOf(it) } ?: completed
        val items = RunPlan.items(lessons, RunPlan.itemsForMinutes(settings.runMinutes))
        val title = source?.let { "${it.label} · ${it.title}" } ?: "Alles gemischt"
        val hard = if (settings.runHardWords) RunPlan.hardItems(progress.cards.values) else emptyList()
        app.run.start(title, RunPlan.cues(items, hard, settings.runAnnounce), settings.runPause, settings.runRepeat)
    }
    val notifications = rememberLauncherForActivityResult(ActivityResultContracts.RequestPermission()) { start() }
    fun update(change: (app.hablapana.core.Settings) -> app.hablapana.core.Settings) =
        app.progress.update { it.copy(settings = change(it.settings)) }

    LazyColumn(
        contentPadding = PaddingValues(16.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp),
    ) {
        item {
            Card(colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.primaryContainer)) {
                Column(Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
                    Text("So geht's", fontWeight = FontWeight.Bold)
                    Text("Du hörst einen deutschen Satz. In der Pause sagst du ihn laut auf ${Language.current.name}. Dann kommt die Lösung, und du sprichst nach.")
                    Text("Läuft ganz von selbst, auch bei gesperrtem Bildschirm. Wer möchte, steuert über die Kopfhörertaste oder die Benachrichtigung.",
                        style = MaterialTheme.typography.bodySmall)
                }
            }
        }
        item { Text("Art", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold) }
        item {
            ChoiceRow(listOf(true to "🎧 Hörlektion", false to "🔀 Satztraining"), episode) { v ->
                update { it.copy(runEpisode = v) }
                if (v && source == null) source = current
            }
        }
        item {
            Text(
                if (episode) "Eine ganze Lektion zum Anhören, wie eine Podcast-Folge: ${Language.current.mentor} erklärt, du sprichst, er löst auf. Dialoge, Umbauen und „Erzähl mal“ inklusive."
                else "Nur Sätze: deutsch hören, auf ${Language.current.name} sagen. Gemischt aus einer oder allen abgeschlossenen Lektionen.",
                style = MaterialTheme.typography.bodySmall,
            )
        }
        if (!episode) {
            item { Text("Dauer", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold) }
            item {
                ChoiceRow(listOf(10 to "10 Min", 20 to "20 Min", 30 to "30 Min"), settings.runMinutes) { m -> update { it.copy(runMinutes = m) } }
            }
        }
        item { Text("Denkpause", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold) }
        item {
            ChoiceRow(listOf(0.7f to "Kurz", 1.0f to "Mittel", 1.4f to "Lang"), settings.runPause) { f -> update { it.copy(runPause = f) } }
        }
        item {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Text("Lösung zweimal hören", modifier = Modifier.weight(1f), fontWeight = FontWeight.Bold)
                Switch(checked = settings.runRepeat, onCheckedChange = { v -> update { it.copy(runRepeat = v) } })
            }
        }
        if (!episode) item {
            val hardCount = remember(progress.cards) { RunPlan.hardItems(progress.cards.values).size }
            Row(verticalAlignment = Alignment.CenterVertically) {
                Column(Modifier.weight(1f)) {
                    Text("Schwierige Wörter am Ende", fontWeight = FontWeight.Bold)
                    Text(
                        if (hardCount == 0) "Aus deinem Wiederholungsstapel. Im Moment ist nichts schwierig. ${Language.current.phrases.good}"
                        else "$hardCount aus deinem Wiederholungsstapel, möglichst als ganzer Satz",
                        style = MaterialTheme.typography.bodySmall,
                    )
                }
                Switch(checked = settings.runHardWords, onCheckedChange = { v -> update { it.copy(runHardWords = v) } })
            }
        }
        if (!episode) item {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Column(Modifier.weight(1f)) {
                    Text("Zwischenansagen", fontWeight = FontWeight.Bold)
                    Text("Alle 10 Sätze: „Noch 30 Sätze. Weiter so!“", style = MaterialTheme.typography.bodySmall)
                }
                Switch(checked = settings.runAnnounce, onCheckedChange = { v -> update { it.copy(runAnnounce = v) } })
            }
        }
        item { Text(if (episode) "Welche Lektion?" else "Was üben?", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold) }
        if (!episode && completed.isNotEmpty()) {
            item {
                SourceRow("🔀 Alles gemischt", "${completed.size} abgeschlossene Lektionen, immer neue Sätze", source == null) { source = null }
            }
        }
        items(unlocked, key = { it.id }) { lesson ->
            val minutes = remember(lesson.id, episode) {
                if (episode) RunPlan.minutes(Episode.build(lesson), settings.runPause, settings.runRepeat) else 0
            }
            SourceRow(
                "${lesson.cover} ${lesson.shortLabel} · ${lesson.title}",
                if (episode) "${lesson.subtitle} · ca. $minutes Min" else lesson.subtitle,
                source?.id == lesson.id,
            ) { source = lesson }
        }
        item {
            Spacer(Modifier.height(4.dp))
            BigButton("▶ Loslaufen", {
                if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
                    notifications.launch(Manifest.permission.POST_NOTIFICATIONS)
                } else {
                    start()
                }
            }, enabled = source != null || (!episode && completed.isNotEmpty()))
        }
    }
}

@Composable
private fun <T> ChoiceRow(options: List<Pair<T, String>>, selected: T, onSelect: (T) -> Unit) {
    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
        options.forEach { (value, label) ->
            val on = value == selected
            Box(
                Modifier.weight(1f).clip(RoundedCornerShape(14.dp))
                    .background(if (on) Brand.navy else MaterialTheme.colorScheme.surfaceVariant)
                    .clickable { onSelect(value) }
                    .padding(vertical = 12.dp),
                contentAlignment = Alignment.Center,
            ) {
                Text(label, color = if (on) Color.White else MaterialTheme.colorScheme.onSurface, fontWeight = FontWeight.Bold)
            }
        }
    }
}

@Composable
private fun SourceRow(title: String, subtitle: String, selected: Boolean, onClick: () -> Unit) {
    Row(Modifier.fillMaxWidth().clickable(onClick = onClick), verticalAlignment = Alignment.CenterVertically) {
        RadioButton(selected = selected, onClick = onClick)
        Column {
            Text(title, fontWeight = FontWeight.Bold)
            Text(subtitle, style = MaterialTheme.typography.bodySmall)
        }
    }
}

@Composable
private fun Running(app: HablaApp, s: RunController.State) {
    val item = s.item
    val (label, color) = when (s.phase) {
        RunController.Phase.INTRO -> "Gleich geht's los …" to Brand.navyLight
        RunController.Phase.NARRATE -> (if (s.textLang == Lang.ES) "${Language.current.flag} Hör zu" else "🎧 ${Language.current.mentor} erklärt") to Brand.navy
        RunController.Phase.PROMPT -> "🇩🇪 Hör zu" to Brand.navyLight
        RunController.Phase.THINK -> "🗣️ Jetzt du! Auf ${Language.current.name}" to Brand.sun
        RunController.Phase.SOLUTION -> "🇪🇸 Lösung" to Color(0xFF2E7D4F)
        RunController.Phase.REPEAT -> "🔁 Nachsprechen" to Color(0xFF2E7D4F)
        RunController.Phase.DONE -> "🎉 Geschafft!" to Brand.gold
    }
    val showSolution = s.phase == RunController.Phase.SOLUTION || s.phase == RunController.Phase.REPEAT
    Column(Modifier.fillMaxSize().padding(20.dp), verticalArrangement = Arrangement.spacedBy(16.dp)) {
        Text(s.title, style = MaterialTheme.typography.titleMedium, color = MaterialTheme.colorScheme.onSurfaceVariant)
        LinearProgressIndicator(progress = { (s.index + 1f) / s.total.coerceAtLeast(1) }, modifier = Modifier.fillMaxWidth())
        Text("${(s.index + 1) * 100 / s.total.coerceAtLeast(1)} %${if (s.paused) " · pausiert" else ""}", style = MaterialTheme.typography.labelLarge)
        Box(
            Modifier.fillMaxWidth().weight(1f).clip(RoundedCornerShape(28.dp))
                .background(Brush.verticalGradient(listOf(color, color.copy(alpha = 0.75f))))
                .padding(24.dp),
            contentAlignment = Alignment.Center,
        ) {
            Column(horizontalAlignment = Alignment.CenterHorizontally, verticalArrangement = Arrangement.spacedBy(18.dp)) {
                Text(label, color = Color.White, style = MaterialTheme.typography.titleLarge, fontWeight = FontWeight.ExtraBold)
                val text = s.text
                if (item == null && text != null) {
                    Text(text, color = Color.White, textAlign = TextAlign.Center,
                        style = if (s.textLang == Lang.ES) MaterialTheme.typography.headlineSmall else MaterialTheme.typography.titleMedium,
                        fontWeight = if (s.textLang == Lang.ES) FontWeight.ExtraBold else FontWeight.Normal)
                }
                if (item != null) {
                    Text(item.de, color = Color.White, style = MaterialTheme.typography.headlineSmall, textAlign = TextAlign.Center)
                    item.from?.let { Text("🔄 $it", color = Color.White, style = MaterialTheme.typography.titleLarge, textAlign = TextAlign.Center) }
                    Text(if (showSolution) item.es else "…", color = Color.White, style = MaterialTheme.typography.headlineMedium,
                        fontWeight = FontWeight.ExtraBold, textAlign = TextAlign.Center)
                }
            }
        }
        Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceEvenly, verticalAlignment = Alignment.CenterVertically) {
            RoundButton("⏮", 60) { app.run.again() }
            RoundButton(if (s.paused) "▶" else "❚❚", 84, Brand.sun) { app.run.togglePause() }
            RoundButton("⏭", 60) { app.run.next() }
        }
        SmallButton("⏹ Beenden", { app.run.stop() }, Modifier.fillMaxWidth())
    }
}

@Composable
private fun RoundButton(text: String, size: Int, color: Color = Brand.navy, onClick: () -> Unit) {
    Box(
        Modifier.size(size.dp).clip(CircleShape).background(color).clickable(onClick = onClick),
        contentAlignment = Alignment.Center,
    ) { Text(text, color = Color.White, fontSize = (size * 0.36f).sp) }
}
