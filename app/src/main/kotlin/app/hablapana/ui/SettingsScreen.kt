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
                title = "Spanische Stimme",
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
                warning = if (voice == null) "Keine spanische Stimme gefunden. Installiere unter „Weitere Stimmen“ Spanisch (USA oder Mexiko)." else null,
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
