package app.hablapana.ui

import android.content.Intent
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
import androidx.compose.material3.Switch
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
    var rate by remember { mutableFloatStateOf(settings.speechRate) }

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
            Text("Sprechtempo: ${(rate * 100).roundToInt()} %", style = MaterialTheme.typography.titleMedium)
            Slider(
                value = rate,
                onValueChange = {
                    rate = it
                    app.speaker.rate = it
                },
                onValueChangeFinished = { app.progress.update { p -> p.copy(settings = p.settings.copy(speechRate = rate)) } },
                valueRange = 0.5f..1.3f,
                steps = 7,
            )
            SmallButton("🔊 Probe hören", {
                player.play { app.speaker.speak("¡Epa, pana! ¿Qué más? Quiero una arepa de queso, por favor.", Lang.ES) }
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
            Text("Spanische Stimme", style = MaterialTheme.typography.titleMedium)
            if (voice != null) {
                Text("Verwendet: $voice")
            } else {
                Text("Keine spanische Stimme gefunden. Installiere in den Android-Einstellungen unter „Sprachausgabe“ die Sprache Spanisch (USA oder Mexiko).")
            }
            SmallButton("Sprachausgabe-Einstellungen öffnen", {
                runCatching {
                    context.startActivity(Intent("com.android.settings.TTS_SETTINGS").addFlags(Intent.FLAG_ACTIVITY_NEW_TASK))
                }
            })
            HorizontalDivider()
            Text("Habla Pana ${BuildConfig.VERSION_NAME}", style = MaterialTheme.typography.bodySmall)
        }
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
