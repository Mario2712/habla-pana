package app.hablapana.ui

import app.hablapana.core.Language
import android.Manifest
import android.app.TimePickerDialog
import android.os.Build
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.runtime.rememberCoroutineScope
import app.hablapana.core.Backup
import app.hablapana.core.BackupFile
import app.hablapana.data.ProgressRepository
import app.hablapana.reminder.Reminder
import java.time.LocalDate
import java.time.format.DateTimeFormatter
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import android.content.Intent
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Slider
import androidx.compose.material3.RadioButton
import androidx.compose.material3.Switch
import androidx.compose.material3.TextButton
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.runtime.mutableStateOf
import androidx.compose.material3.Card
import androidx.compose.material3.AlertDialog
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.layout.heightIn
import app.hablapana.BuildConfig
import app.hablapana.HablaApp
import app.hablapana.audio.VoiceOption
import app.hablapana.core.Lang
import kotlin.math.roundToInt

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun SettingsScreen(app: HablaApp, onBack: () -> Unit) {
    val progress by app.progress.state.collectAsState()
    val settings = progress.settings
    val voice by app.speaker.spanishVoice.collectAsState()
    val context = LocalContext.current
    val player = rememberPlayer()
    val voices by app.speaker.voices.collectAsState()
    var rateEs by remember { mutableFloatStateOf(settings.speechRate) }
    var rateDe by remember { mutableFloatStateOf(settings.germanRate) }

    Scaffold(
        topBar = {
            TopAppBar(
                navigationIcon = {
                    IconButton(onClick = onBack) { Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "Zurück") }
                },
                title = { Text("Einstellungen") },
            )
        },
    ) { padding ->
        Column(
            Modifier.fillMaxSize().padding(padding).padding(20.dp).verticalScroll(rememberScrollState()),
            verticalArrangement = Arrangement.spacedBy(16.dp),
        ) {
            VoiceCard(
                title = "Deutsche Stimme",
                options = voices[Lang.DE].orEmpty(),
                selected = settings.germanVoice,
                onSelect = { name ->
                    app.progress.update { p -> p.copy(settings = p.settings.copy(germanVoice = name)) }
                    app.speaker.apply(app.progress.state.value.settings)
                    player.play { app.speaker.speak(SAMPLE_DE, Lang.DE) }
                },
                onPreview = { player.play { app.speaker.speak(SAMPLE_DE, Lang.DE) } },
                rateTitle = "Tempo",
                rate = rateDe,
                onRate = { rateDe = it; app.speaker.germanRate = it },
                onRateDone = { app.progress.update { p -> p.copy(settings = p.settings.copy(germanRate = rateDe)) } },
                warning = if (voices[Lang.DE].orEmpty().none { it.label.startsWith("Österreich") }) {
                    "Eine österreichische Stimme ist auf diesem Gerät nicht installiert."
                } else null,
            )
            VoiceCard(
                title = Language.current.voiceTitle,
                options = voices[Lang.ES].orEmpty(),
                selected = settings.spanishVoice,
                onSelect = { name ->
                    app.progress.update { p -> p.copy(settings = p.settings.copy(spanishVoice = name)) }
                    app.speaker.apply(app.progress.state.value.settings)
                    player.play { app.speaker.speak(SAMPLE_ES, Lang.ES) }
                },
                onPreview = { player.play { app.speaker.speak(SAMPLE_ES, Lang.ES) } },
                rateTitle = "Tempo",
                rate = rateEs,
                onRate = { rateEs = it; app.speaker.rate = it },
                onRateDone = { app.progress.update { p -> p.copy(settings = p.settings.copy(speechRate = rateEs)) } },
                warning = if (voice == null) Language.current.voiceMissing else null,
            )
            SmallButton("Weitere Stimmen installieren", {
                runCatching {
                    context.startActivity(Intent("com.android.settings.TTS_SETTINGS").addFlags(Intent.FLAG_ACTIVITY_NEW_TASK))
                }
            })
            HorizontalDivider()
            SwitchRow("Automatisch vorlesen", "Erklärungen, Übungen und Dialoge starten von selbst.", settings.autoPlay) { v ->
                app.progress.update { it.copy(settings = it.settings.copy(autoPlay = v)) }
            }
            SwitchRow("Übersetzung in Dialogen sofort zeigen", "Sonst erst auf Knopfdruck.", settings.showTranslations) { v ->
                app.progress.update { it.copy(settings = it.settings.copy(showTranslations = v)) }
            }
            SwitchRow("🤫 Leise-Modus", "Sprechübungen ohne Mikrofon: im Kopf oder flüsternd antworten, Lösung aufdecken und selbst bewerten. Leise Geübtes kommt im täglichen Mix laut dran. Auch über 🔈 oben in jeder Lektion.", settings.quiet) { v ->
                app.progress.update { it.copy(settings = it.settings.copy(quiet = v)) }
            }
            SwitchRow("Lösung zuerst nur hören", "Bei Sprechübungen kommt die Lösung erst als Ton, den Text zeigt ein Antippen. Trainiert das Hörverstehen.", settings.listenFirst) { v ->
                app.progress.update { it.copy(settings = it.settings.copy(listenFirst = v)) }
            }
            SwitchRow("Alle Lektionen freischalten", "Zum Vorausschauen oder Testen.", settings.unlockAll) { v ->
                app.progress.update { it.copy(settings = it.settings.copy(unlockAll = v)) }
            }
            HorizontalDivider()
            ReminderSection(app)
            HorizontalDivider()
            BackupSection(app)
            HorizontalDivider()
            ReportsSection(app)
            HorizontalDivider()
            Text("Habla Pana ${BuildConfig.VERSION_NAME}", style = MaterialTheme.typography.bodySmall)
        }
    }
}

private val SAMPLE_DE = Language.current.sampleGerman
private val SAMPLE_ES = Language.current.sampleTarget

/**
 * Kompakte Stimmenauswahl: mit ‹ › durch die Stimmen blättern (jede wird sofort vorgelesen),
 * oder auf den Namen tippen für die ganze Liste.
 */
@Composable
private fun VoiceCard(
    title: String,
    options: List<VoiceOption>,
    selected: String?,
    onSelect: (String?) -> Unit,
    onPreview: () -> Unit,
    rateTitle: String,
    rate: Float,
    onRate: (Float) -> Unit,
    onRateDone: () -> Unit,
    warning: String? = null,
) {
    val all = listOf<VoiceOption?>(null) + options
    val index = all.indexOfFirst { it?.name == selected }.coerceAtLeast(0)
    var showList by remember { mutableStateOf(false) }
    fun label(o: VoiceOption?) = o?.label ?: "Automatisch (Android-Standard)"

    Card(Modifier.fillMaxWidth()) {
        Column(Modifier.padding(horizontal = 12.dp, vertical = 10.dp)) {
            Text(title, style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
            warning?.let { Text(it, style = MaterialTheme.typography.bodySmall) }
            Row(verticalAlignment = Alignment.CenterVertically) {
                TextButton(onClick = { onSelect(all[index - 1]?.name) }, enabled = index > 0) { Text("‹", fontSize = 24.sp) }
                Column(Modifier.weight(1f).clickable { showList = true }.padding(vertical = 4.dp)) {
                    Text(label(all[index]), fontWeight = FontWeight.Medium)
                    Text("${index + 1} von ${all.size} · Liste öffnen", style = MaterialTheme.typography.bodySmall)
                }
                TextButton(onClick = { onSelect(all[index + 1]?.name) }, enabled = index < all.lastIndex) { Text("›", fontSize = 24.sp) }
                TextButton(onClick = onPreview) { Text("▶") }
            }
            Text("$rateTitle: ${(rate * 100).roundToInt()} %", style = MaterialTheme.typography.bodyMedium)
            Slider(value = rate, onValueChange = onRate, onValueChangeFinished = onRateDone, valueRange = 0.5f..1.5f, steps = 9)
        }
    }

    if (showList) {
        AlertDialog(
            onDismissRequest = { showList = false },
            confirmButton = { TextButton(onClick = { showList = false }) { Text("Fertig") } },
            title = { Text(title) },
            text = {
                LazyColumn(Modifier.heightIn(max = 420.dp)) {
                    items(all) { o ->
                        Row(
                            Modifier.fillMaxWidth().clickable { onSelect(o?.name) },
                            verticalAlignment = Alignment.CenterVertically,
                        ) {
                            RadioButton(selected = o?.name == selected, onClick = { onSelect(o?.name) })
                            Text(label(o))
                        }
                    }
                }
            },
        )
    }
}

@Composable
private fun SwitchRow(title: String, subtitle: String, checked: Boolean, onChange: (Boolean) -> Unit) {
    Row(Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically) {
        Column(Modifier.weight(1f).padding(end = 12.dp)) {
            Text(title, fontWeight = FontWeight.Bold)
            Text(subtitle, style = MaterialTheme.typography.bodySmall)
        }
        Switch(checked = checked, onCheckedChange = onChange)
    }
}

/** Tägliche Erinnerung: an/aus und Uhrzeit. */
@Composable
private fun ReminderSection(app: HablaApp) {
    val context = LocalContext.current
    val progress by app.progress.state.collectAsState()
    val settings = progress.settings
    fun set(on: Boolean, minute: Int = settings.reminderMinute) {
        app.progress.update { it.copy(settings = it.settings.copy(reminder = on, reminderMinute = minute)) }
        Reminder.schedule(context, app.progress.state.value.settings)
    }
    val permission = rememberLauncherForActivityResult(ActivityResultContracts.RequestPermission()) { granted -> set(granted) }

    Text("⏰ Tägliche Erinnerung", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
    SwitchRow(
        "Erinnern um ${Reminder.label(settings.reminderMinute)}",
        "Nur an Tagen, an denen du noch nicht gelernt hast.",
        settings.reminder,
    ) { on ->
        if (on && Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) permission.launch(Manifest.permission.POST_NOTIFICATIONS) else set(on)
    }
    SmallButton("Uhrzeit ändern", {
        TimePickerDialog(context, { _, h, m -> set(settings.reminder, h * 60 + m) },
            settings.reminderMinute / 60, settings.reminderMinute % 60, true).show()
    }, Modifier.fillMaxWidth())
}

/** Sicherung: Lernstand als Datei speichern (z. B. auf Google Drive) und wiederherstellen. */
@Composable
private fun BackupSection(app: HablaApp) {
    val context = LocalContext.current
    val scope = rememberCoroutineScope()
    val progress by app.progress.state.collectAsState()
    var message by remember { mutableStateOf<String?>(null) }
    var pending by remember { mutableStateOf<BackupFile?>(null) }
    val today = ProgressRepository.today()

    val exporter = rememberLauncherForActivityResult(ActivityResultContracts.CreateDocument("application/json")) { uri ->
        if (uri == null) return@rememberLauncherForActivityResult
        scope.launch {
            val p = app.progress.state.value
            val ok = withContext(Dispatchers.IO) {
                runCatching {
                    context.contentResolver.openOutputStream(uri, "wt")!!.use { it.write(Backup.write(p, today).toByteArray()) }
                }.isSuccess
            }
            if (ok) app.progress.update { it.copy(lastBackup = today) }
            message = if (ok) "✅ Gesichert. Bewahre die Datei gut auf, z. B. auf Google Drive." else "Speichern hat nicht geklappt."
        }
    }
    val importer = rememberLauncherForActivityResult(ActivityResultContracts.OpenDocument()) { uri ->
        if (uri == null) return@rememberLauncherForActivityResult
        scope.launch {
            val result = withContext(Dispatchers.IO) {
                runCatching { Backup.read(context.contentResolver.openInputStream(uri)!!.use { it.readBytes().decodeToString() }) }
            }
            result.onSuccess { pending = it }.onFailure { message = it.message ?: "Die Datei konnte nicht gelesen werden." }
        }
    }

    Text("💾 Sicherung", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
    Text(
        if (progress.lastBackup < 0) "Noch nie gesichert. Dein Lernstand liegt nur auf diesem Handy."
        else "Zuletzt gesichert: ${LocalDate.ofEpochDay(progress.lastBackup).format(DateTimeFormatter.ofPattern("d.M.yyyy"))}",
        style = MaterialTheme.typography.bodySmall,
    )
    SmallButton("Lernstand sichern …", {
        exporter.launch("habla-pana-lernstand-${LocalDate.ofEpochDay(today)}.json")
    }, Modifier.fillMaxWidth())
    SmallButton("Sicherung wiederherstellen …", { importer.launch(arrayOf("application/json", "application/octet-stream", "text/plain")) }, Modifier.fillMaxWidth())
    message?.let { Text(it, style = MaterialTheme.typography.bodySmall) }

    pending?.let { file ->
        AlertDialog(
            onDismissRequest = { pending = null },
            title = { Text("Sicherung wiederherstellen?") },
            text = {
                Text(
                    "Gesichert am ${LocalDate.ofEpochDay(file.exported).format(DateTimeFormatter.ofPattern("d.M.yyyy"))}: " +
                        "${Backup.summary(file.progress)}.\n\nDein jetziger Lernstand (${Backup.summary(progress)}) wird ersetzt.",
                )
            },
            confirmButton = {
                TextButton(onClick = {
                    app.progress.replace(file.progress)
                    app.speaker.apply(file.progress.settings)
                    Reminder.schedule(context, file.progress.settings)
                    pending = null
                    message = "✅ Lernstand wiederhergestellt."
                }) { Text("Wiederherstellen") }
            },
            dismissButton = { TextButton(onClick = { pending = null }) { Text("Abbrechen") } },
        )
    }
}
