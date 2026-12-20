package app.hablapana.ui

import android.content.Intent
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.RadioButton
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import app.hablapana.HablaApp
import app.hablapana.core.Report
import app.hablapana.core.Reports
import app.hablapana.data.ProgressRepository

/** ⚑ in der oberen Leiste: die gerade gezeigte Stelle als „stimmt nicht“ melden. */
@Composable
fun ReportButton(app: HablaApp, place: String, es: String, de: String) {
    var open by remember { mutableStateOf(false) }
    var sent by remember(place) { mutableStateOf(false) }
    TextButton(onClick = { open = true }) { Text(if (sent) "⚑ ✓" else "⚑") }
    if (open) {
        var reason by remember { mutableStateOf(Reports.REASONS.first()) }
        var note by remember { mutableStateOf("") }
        AlertDialog(
            onDismissRequest = { open = false },
            title = { Text("Stimmt hier etwas nicht?") },
            text = {
                Column(Modifier.verticalScroll(rememberScrollState()), verticalArrangement = Arrangement.spacedBy(6.dp)) {
                    Text(place, style = MaterialTheme.typography.labelMedium)
                    if (es.isNotBlank()) Text(es, fontWeight = FontWeight.Bold, color = MaterialTheme.colorScheme.primary)
                    if (de.isNotBlank()) Text(de, style = MaterialTheme.typography.bodySmall)
                    Reports.REASONS.forEach { r ->
                        Row(Modifier.fillMaxWidth().clickable { reason = r }, verticalAlignment = Alignment.CenterVertically) {
                            RadioButton(selected = reason == r, onClick = { reason = r })
                            Text(r, style = MaterialTheme.typography.bodyMedium)
                        }
                    }
                    OutlinedTextField(note, { note = it }, label = { Text("Notiz, z. B. wie man es richtig sagt") }, modifier = Modifier.fillMaxWidth())
                }
            },
            confirmButton = {
                TextButton(onClick = {
                    val report = Report(ProgressRepository.today(), place, es, de, reason, note.trim())
                    app.progress.update { it.copy(reports = it.reports + report) }
                    sent = true
                    open = false
                }) { Text("Melden") }
            },
            dismissButton = { TextButton(onClick = { open = false }) { Text("Abbrechen") } },
        )
    }
}

/** Einstellungen: gemeldete Stellen ansehen, teilen, löschen. */
@Composable
fun ReportsSection(app: HablaApp) {
    val context = LocalContext.current
    val progress by app.progress.state.collectAsState()
    val reports = progress.reports
    val problems = remember(progress.attempts) { Reports.problems(progress.attempts) }
    var showList by remember { mutableStateOf(false) }
    var showProblems by remember { mutableStateOf(false) }
    var confirmClear by remember { mutableStateOf(false) }

    Text("⚑ Gemeldete Stellen und Problemstellen", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
    Text(
        if (reports.isEmpty()) "Noch nichts gemeldet. Wenn dir in einer Lektion, Szene oder Geschichte etwas falsch vorkommt: oben auf ⚑ tippen."
        else "${reports.size} ${if (reports.size == 1) "Stelle" else "Stellen"} gemeldet. Teile sie, damit sie korrigiert werden können.",
        style = MaterialTheme.typography.bodySmall,
    )
    Text(
        if (problems.isEmpty()) "🧩 Problemstellen: Noch keine. Hier sammelt die App von selbst Sätze, die beim Sprechen immer wieder nicht klappen."
        else "🧩 ${problems.size} Problemstellen, automatisch gesammelt: Sätze, die beim Sprechen hartnäckig nicht klappen. Oft liegt es am Satz oder an der Spracherkennung, nicht an dir.",
        style = MaterialTheme.typography.bodySmall,
    )
    if (problems.isNotEmpty()) SmallButton("Problemstellen ansehen", { showProblems = true }, Modifier.fillMaxWidth())
    if (reports.isNotEmpty()) SmallButton("Liste ansehen", { showList = true }, Modifier.fillMaxWidth())
    if (reports.isNotEmpty() || problems.isNotEmpty()) {
        SmallButton("Teilen (WhatsApp, E-Mail …)", {
            val send = Intent(Intent.ACTION_SEND).setType("text/plain")
                .putExtra(Intent.EXTRA_SUBJECT, "Habla Pana: gemeldete Stellen")
                .putExtra(Intent.EXTRA_TEXT, Reports.asText(reports, problems))
            runCatching { context.startActivity(Intent.createChooser(send, "Gemeldete Stellen teilen")) }
        }, Modifier.fillMaxWidth())
        if (reports.isNotEmpty()) SmallButton("Alle Meldungen löschen", { confirmClear = true }, Modifier.fillMaxWidth())
    }
    if (showProblems) {
        AlertDialog(
            onDismissRequest = { showProblems = false },
            title = { Text("Problemstellen") },
            text = {
                Column(Modifier.heightIn(max = 480.dp).verticalScroll(rememberScrollState()), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    problems.forEach { a ->
                        Column {
                            Text(a.es, fontWeight = FontWeight.Bold)
                            if (a.de.isNotBlank()) Text(a.de, style = MaterialTheme.typography.bodySmall)
                            Text("${a.right}× richtig · ${a.almost}× fast · ${a.wrong}× falsch", style = MaterialTheme.typography.labelSmall)
                            if (a.heard.isNotEmpty()) Text("Gehört: " + a.heard.joinToString(" | ") { "„$it“" }, style = MaterialTheme.typography.bodySmall)
                            TextButton(onClick = { app.progress.update { p -> p.copy(attempts = p.attempts - a.es) } }) { Text("Entfernen") }
                        }
                    }
                }
            },
            confirmButton = { TextButton(onClick = { showProblems = false }) { Text("Fertig") } },
        )
    }
    if (showList) {
        AlertDialog(
            onDismissRequest = { showList = false },
            title = { Text("Gemeldete Stellen") },
            text = {
                Column(Modifier.heightIn(max = 480.dp).verticalScroll(rememberScrollState()), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    reports.forEachIndexed { i, r ->
                        Column {
                            Text("${i + 1}. ${r.place}", style = MaterialTheme.typography.labelMedium)
                            if (r.es.isNotBlank()) Text(r.es, fontWeight = FontWeight.Bold)
                            Text(r.reason + if (r.note.isNotBlank()) " · ${r.note}" else "", style = MaterialTheme.typography.bodySmall)
                            TextButton(onClick = { app.progress.update { p -> p.copy(reports = p.reports - r) } }) { Text("Entfernen") }
                        }
                    }
                }
            },
            confirmButton = { TextButton(onClick = { showList = false }) { Text("Fertig") } },
        )
    }
    if (confirmClear) {
        AlertDialog(
            onDismissRequest = { confirmClear = false },
            title = { Text("Alle Meldungen löschen?") },
            text = { Text("Tipp: Teile sie vorher, sonst sind sie weg.") },
            confirmButton = { TextButton(onClick = { app.progress.update { it.copy(reports = emptyList()) }; confirmClear = false }) { Text("Löschen") } },
            dismissButton = { TextButton(onClick = { confirmClear = false }) { Text("Abbrechen") } },
        )
    }
}
