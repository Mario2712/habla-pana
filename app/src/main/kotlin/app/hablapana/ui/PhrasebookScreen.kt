package app.hablapana.ui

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
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material3.Card
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.TopAppBar
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import app.hablapana.HablaApp
import app.hablapana.core.Lang
import kotlinx.coroutines.delay

/** 🧳 Urlaubs-Spickzettel: die wichtigsten Reisesätze aller freigeschalteten Lektionen. */
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun PhrasebookScreen(app: HablaApp, onBack: () -> Unit) {
    val progress by app.progress.state.collectAsState()
    val all = app.lessons.all
    val lessons = all.filterIndexed { i, l -> l.travel.isNotEmpty() && progress.isUnlocked(all, i) } +
        app.lessons.toolbox.filter { it.travel.isNotEmpty() && progress.isToolboxUnlocked(it, all) }
    val player = rememberPlayer()

    Scaffold(
        topBar = {
            TopAppBar(
                navigationIcon = { IconButton(onClick = onBack) { Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "Zurück") } },
                title = { Text("🧳 Spickzettel") },
            )
        },
    ) { padding ->
        LazyColumn(
            Modifier.fillMaxSize().padding(padding),
            contentPadding = PaddingValues(16.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp),
        ) {
            item {
                Text("Die wichtigsten Sätze für unterwegs. Antippen zum Anhören. Funktioniert auch ohne Internet.",
                    style = MaterialTheme.typography.bodyMedium)
            }
            items(lessons, key = { it.id }) { lesson ->
                Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Text("${lesson.cover} ${lesson.title}", style = MaterialTheme.typography.titleMedium,
                            fontWeight = FontWeight.Bold, modifier = Modifier.weight(1f))
                        TextButton(onClick = {
                            player.play {
                                lesson.travel.forEach {
                                    app.speaker.speak(it.es, Lang.ES)
                                    delay(400)
                                }
                            }
                        }) { Text("🔊 Alle") }
                    }
                    Card(Modifier.fillMaxWidth()) {
                        Column(Modifier.padding(vertical = 4.dp)) {
                            lesson.travel.forEach { phrase ->
                                Column(
                                    Modifier.fillMaxWidth()
                                        .clickable { player.play { app.speaker.speak(phrase.es, Lang.ES) } }
                                        .padding(horizontal = 14.dp, vertical = 8.dp),
                                ) {
                                    Text(phrase.es, fontWeight = FontWeight.Bold, color = MaterialTheme.colorScheme.primary)
                                    Text(phrase.de, style = MaterialTheme.typography.bodySmall)
                                }
                            }
                        }
                    }
                }
            }
        }
    }
}
