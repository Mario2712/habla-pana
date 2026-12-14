package app.hablapana.ui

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
            Text("Deutsche Stimme", style = MaterialTheme.typography.titleLarge)
            Text("Für Erklärungen und Übungssätze. Probier ein paar aus, die Unterschiede sind groß.",
                style = MaterialTheme.typography.bodySmall)
            RateSlider("Tempo Deutsch", rateDe, { rateDe = it; app.speaker.germanRate = it }) {
                app.progress.update { p -> p.copy(settings = p.settings.copy(germanRate = rateDe)) }
            }
            VoicePicker(
                options = voices[Lang.DE].orEmpty(),
                selected = settings.germanVoice,
                onSelect = { name ->
                    app.progress.update { p -> p.copy(settings = p.settings.copy(germanVoice = name)) }
                    app.speaker.apply(app.progress.state.value.settings)
                    player.play { app.speaker.speak(SAMPLE_DE, Lang.DE) }
                },
                onPreview = { player.play { app.speaker.speak(SAMPLE_DE, Lang.DE) } },
            )
            HorizontalDivider()
            Text("Spanische Stimme", style = MaterialTheme.typography.titleLarge)
            if (voice == null) {
                Text("Keine spanische Stimme gefunden. Installiere in den Android-Einstellungen unter „Sprachausgabe“ die Sprache Spanisch (USA oder Mexiko).")
            }
            RateSlider("Tempo Spanisch", rateEs, { rateEs = it; app.speaker.rate = it }) {
                app.progress.update { p -> p.copy(settings = p.settings.copy(speechRate = rateEs)) }
            }
            VoicePicker(
                options = voices[Lang.ES].orEmpty(),
                selected = settings.spanishVoice,
                onSelect = { name ->
                    app.progress.update { p -> p.copy(settings = p.settings.copy(spanishVoice = name)) }
                    app.speaker.apply(app.progress.state.value.settings)
                    player.play { app.speaker.speak(SAMPLE_ES, Lang.ES) }
                },
                onPreview = { player.play { app.speaker.speak(SAMPLE_ES, Lang.ES) } },
            )
            SmallButton("Weitere Stimmen installieren (Sprachausgabe)", {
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
            SwitchRow("Alle Lektionen freischalten", "Zum Vorausschauen oder Testen.", settings.unlockAll) { v ->
                app.progress.update { it.copy(settings = it.settings.copy(unlockAll = v)) }
            }
            HorizontalDivider()
            Text("Habla Pana ${BuildConfig.VERSION_NAME}", style = MaterialTheme.typography.bodySmall)
        }
    }
}

private const val SAMPLE_DE = "Hallo! Schön, dass du da bist. Heute gehen wir mit Andrés in die Arepera und bestellen Frühstück."
private const val SAMPLE_ES = "¡Epa, pana! ¿Qué más? Quiero una arepa de queso y un marrón, por favor."

@Composable
private fun RateSlider(title: String, value: Float, onChange: (Float) -> Unit, onDone: () -> Unit) {
    Column {
        Text("$title: ${(value * 100).roundToInt()} %", style = MaterialTheme.typography.titleMedium)
        Slider(value = value, onValueChange = onChange, onValueChangeFinished = onDone, valueRange = 0.5f..1.5f, steps = 9)
    }
}

@Composable
private fun VoicePicker(
    options: List<VoiceOption>,
    selected: String?,
    onSelect: (String?) -> Unit,
    onPreview: () -> Unit,
) {
    Column {
        VoiceRow("Automatisch (Android-Standard)", selected == null, { onSelect(null) }, onPreview)
        options.forEach { o ->
            VoiceRow(o.label, selected == o.name, { onSelect(o.name) }, onPreview)
        }
        if (options.isEmpty()) Text("Keine Stimmen gefunden.", style = MaterialTheme.typography.bodySmall)
    }
}

@Composable
private fun VoiceRow(label: String, checked: Boolean, onClick: () -> Unit, onPreview: () -> Unit) {
    Row(
        Modifier.fillMaxWidth().clickable(onClick = onClick).padding(vertical = 2.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        RadioButton(selected = checked, onClick = onClick)
        Text(label, modifier = Modifier.weight(1f))
        if (checked) TextButton(onClick = onPreview) { Text("▶ Probe") }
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
