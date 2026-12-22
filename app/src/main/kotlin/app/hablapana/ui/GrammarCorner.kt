package app.hablapana.ui

import app.hablapana.core.Language
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.IntrinsicSize
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material3.AssistChip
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
import androidx.compose.runtime.mutableStateMapOf
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.text.font.FontStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import app.hablapana.HablaApp
import app.hablapana.core.GrammarBlock
import app.hablapana.core.GrammarTopic
import app.hablapana.core.Lang
import app.hablapana.core.Verb
import app.hablapana.ui.theme.Brand
import app.hablapana.ui.theme.Feedback

@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun Page(title: String, onBack: () -> Unit, content: @Composable () -> Unit) {
    Scaffold(
        topBar = {
            TopAppBar(
                navigationIcon = { IconButton(onClick = onBack) { Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "Zurück") } },
                title = { Text(title) },
            )
        },
    ) { padding -> Column(Modifier.fillMaxSize().padding(padding)) { content() } }
}

/** Übersicht der Grammatikecke. */
@Composable
fun GrammarCornerScreen(
    app: HablaApp,
    openTopic: (String) -> Unit,
    openVerbs: () -> Unit,
    openTrainer: () -> Unit,
    openBook: () -> Unit,
    onBack: () -> Unit,
) {
    val progress by app.progress.state.collectAsState()
    val reached = progress.reachedLesson(app.lessons.all)
    Page("📐 Grammatik", onBack) {
        LazyColumn(contentPadding = PaddingValues(16.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
            item {
                Text("Zum Nachschlagen, wenn du es genau wissen willst. Gelernt wird weiter in den Lektionen, hier ist der Nebenraum. Themen und Abschnitte erscheinen, sobald sie in einer Lektion vorgekommen sind.",
                    style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
            }
            item {
                val anyVerb = app.grammar.verbs.verbs.any { it.lesson <= reached }
                Row(Modifier.height(IntrinsicSize.Min), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    MenuCard("🏋️", "Konjugieren", Modifier.weight(1f), reached >= 2, openTrainer)
                    MenuCard("📚", "Verbtabellen", Modifier.weight(1f), anyVerb, openVerbs)
                    MenuCard("📐", "Musterbuch", Modifier.weight(1f), true, openBook)
                }
            }
            item { Text("THEMEN", style = MaterialTheme.typography.labelLarge, fontWeight = FontWeight.ExtraBold, color = MaterialTheme.colorScheme.onSurfaceVariant) }
            items(app.grammar.topics, key = { it.id }) { t ->
                val best = progress.grammar[t.id]
                val open = t.after <= reached
                Card(onClick = { openTopic(t.id) }, enabled = open, modifier = Modifier.fillMaxWidth().alpha(if (open) 1f else 0.5f),
                    shape = RoundedCornerShape(16.dp)) {
                    Row(Modifier.padding(14.dp), verticalAlignment = Alignment.CenterVertically) {
                        Text(if (open) t.cover else "🔒", fontSize = 26.sp)
                        Column(Modifier.padding(start = 12.dp).weight(1f)) {
                            Text(t.title, fontWeight = FontWeight.Bold)
                            Text(
                                when {
                                    !open -> "Nach Lektion ${t.after}"
                                    t.complete > reached -> "Teilweise · weitere Teile nach Lektion ${t.upcoming(reached).joinToString(", ")}"
                                    else -> t.intro
                                },
                                style = MaterialTheme.typography.bodySmall, maxLines = 1,
                            )
                        }
                        if (best != null) Text("$best/5", fontWeight = FontWeight.Bold, color = if (best == 5) Feedback.good else Brand.navyLight)
                    }
                }
            }
        }
    }
}

@Composable
private fun MenuCard(icon: String, label: String, modifier: Modifier, enabled: Boolean, onClick: () -> Unit) {
    Card(onClick = onClick, enabled = enabled, modifier = modifier.fillMaxHeight().alpha(if (enabled) 1f else 0.5f), shape = RoundedCornerShape(16.dp),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.primaryContainer)) {
        Column(Modifier.fillMaxWidth().padding(12.dp), horizontalAlignment = Alignment.CenterHorizontally) {
            Text(icon, fontSize = 26.sp)
            Text(label, style = MaterialTheme.typography.labelMedium, fontWeight = FontWeight.Bold, textAlign = TextAlign.Center, maxLines = 1, softWrap = false)
        }
    }
}

/** Ein Thema: Regeln, Tabellen, Beispiele, Lektionen, Kurztest. */
@Composable
fun GrammarTopicScreen(app: HablaApp, topic: GrammarTopic, openLesson: (String) -> Unit, onBack: () -> Unit) {
    val progress by app.progress.state.collectAsState()
    val reached = progress.reachedLesson(app.lessons.all)
    val player = rememberPlayer()
    val answers = remember(topic.id) { mutableStateMapOf<Int, Int>() }
    val orders = remember(topic.id) { topic.quiz.map { it.options.indices.shuffled() } }
    Page("${topic.cover} ${topic.title}", onBack) {
        Column(Modifier.verticalScroll(rememberScrollState()).padding(16.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
            Text(topic.intro, style = MaterialTheme.typography.bodyLarge, fontWeight = FontWeight.SemiBold)
            topic.visibleBlocks(reached).forEach { b -> Block(b) { text -> player.play { app.speaker.speak(text, Lang.ES) } } }
            val upcoming = topic.upcoming(reached)
            if (upcoming.isNotEmpty()) {
                Text("🔒 Mehr dazu kommt nach Lektion ${upcoming.joinToString(", ")}.", style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant)
            }
            val lessons = topic.lessons.filter { it <= maxOf(reached, topic.after) }.mapNotNull { n -> app.lessons.all.getOrNull(n - 1) }
            if (lessons.isNotEmpty()) {
                Text("Geübt in", style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.Bold)
                Row(Modifier.horizontalScroll(rememberScrollState()), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    lessons.forEach { l ->
                        val i = app.lessons.all.indexOf(l)
                        AssistChip(onClick = { openLesson(l.id) }, enabled = progress.isUnlocked(app.lessons.all, i),
                            label = { Text("${l.cover} ${l.number} · ${l.title}") })
                    }
                }
            }
            HorizontalDivider()
            Label("Kurztest · 5 Fragen")
            if (topic.complete > reached) {
                Text("Den Kurztest gibt es, sobald das ganze Thema dran war: nach Lektion ${topic.complete}.", style = MaterialTheme.typography.bodySmall)
            } else topic.quiz.forEachIndexed { qi, q ->
                Text(q.question, fontWeight = FontWeight.Bold)
                val chosen = answers[qi]
                orders[qi].forEach { oi ->
                    val state = when { chosen == null -> null; oi == q.answer -> true; oi == chosen -> false; else -> null }
                    ChoiceButton(q.options[oi], state) {
                        if (chosen == null) {
                            answers[qi] = oi
                            if (answers.size == topic.quiz.size) {
                                val right = answers.count { (k, v) -> topic.quiz[k].answer == v }
                                app.progress.update { p -> p.copy(grammar = p.grammar + (topic.id to maxOf(right, p.grammar[topic.id] ?: 0))) }
                            }
                        }
                    }
                }
                if (chosen != null && q.explanation.isNotBlank()) Text("💡 ${q.explanation}", style = MaterialTheme.typography.bodySmall)
            }
            if (answers.size == topic.quiz.size) {
                val right = answers.count { (k, v) -> topic.quiz[k].answer == v }
                Text("$right von 5 richtig. " + if (right == 5) Language.current.phrases.perfect else "Schau dir die Regeln oben nochmal an.",
                    fontWeight = FontWeight.Bold, color = if (right == 5) Feedback.good else MaterialTheme.colorScheme.onSurface)
                SmallButton("Nochmal", { answers.clear() }, Modifier.fillMaxWidth())
            }
        }
    }
}

@Composable
private fun Block(b: GrammarBlock, speak: (String) -> Unit) {
    when (b.type) {
        "text" -> Text(b.de)
        "examples" -> Card(Modifier.fillMaxWidth(), colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.secondaryContainer)) {
            Column(Modifier.padding(12.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
                b.items.forEach { e ->
                    Column(Modifier.fillMaxWidth().clickable { speak(e.es) }) {
                        Text("🔊 ${e.es}", fontWeight = FontWeight.Bold, color = MaterialTheme.colorScheme.primary)
                        Text(e.de, style = MaterialTheme.typography.bodySmall)
                    }
                }
            }
        }
        "table" -> Card(Modifier.fillMaxWidth()) {
            Column(Modifier.horizontalScroll(rememberScrollState()).padding(10.dp)) {
                Table(b.header, b.rows) { row -> b.speak.mapNotNull { row.getOrNull(it) }.filter { it.isNotBlank() }.joinToString(", ").takeIf { it.isNotBlank() }?.let(speak) }
            }
        }
    }
}

@Composable
private fun Table(header: List<String>, rows: List<List<String>>, onRow: (List<String>) -> Unit) {
    val width = 118.dp
    Row {
        header.forEach { h -> Text(h, Modifier.width(width).padding(4.dp), fontWeight = FontWeight.Bold, style = MaterialTheme.typography.labelMedium) }
    }
    rows.forEach { r ->
        Row(Modifier.clickable { onRow(r) }) {
            r.forEachIndexed { i, c ->
                Text(c, Modifier.width(width).padding(4.dp),
                    fontWeight = if (i == 0) FontWeight.Normal else FontWeight.SemiBold,
                    color = if (i == 0) MaterialTheme.colorScheme.onSurfaceVariant else MaterialTheme.colorScheme.onSurface,
                    style = MaterialTheme.typography.bodyMedium)
            }
        }
    }
}


/** Alle Verben, regelmäßig und unregelmäßig. */
@Composable
fun VerbsScreen(app: HablaApp, openVerb: (String) -> Unit, onBack: () -> Unit) {
    val book = app.grammar.verbs
    val progress by app.progress.state.collectAsState()
    val reached = progress.reachedLesson(app.lessons.all)
    Page("📚 Verbtabellen", onBack) {
        LazyColumn(contentPadding = PaddingValues(16.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
            item { Text("Tipp auf ein Verb für alle Zeiten. Die Form für „ihr“ (vosotros) fehlt bewusst: In Lateinamerika sagt man ustedes.", style = MaterialTheme.typography.bodySmall) }
            listOf(true to "UNREGELMÄSSIG", false to "REGELMÄSSIG (mit Schreibbesonderheiten)").forEach { (irr, label) ->
                item { Text(label, style = MaterialTheme.typography.labelLarge, fontWeight = FontWeight.ExtraBold, modifier = Modifier.padding(top = 8.dp)) }
                items(book.verbs.filter { it.irregular == irr }.sortedBy { it.lesson }, key = { it.infinitive }) { v ->
                    val open = v.lesson <= reached
                    Card(onClick = { openVerb(v.infinitive) }, enabled = open, modifier = Modifier.fillMaxWidth().alpha(if (open) 1f else 0.5f)) {
                        Row(Modifier.padding(horizontal = 14.dp, vertical = 10.dp)) {
                            Text(if (open) v.infinitive else "🔒 ${v.infinitive}", fontWeight = FontWeight.Bold, modifier = Modifier.weight(1f))
                            Text(if (open) v.de else "nach Lektion ${v.lesson}", style = MaterialTheme.typography.bodySmall)
                        }
                    }
                }
            }
        }
    }
}

/** Ein Verb in allen Zeiten. */
@Composable
fun VerbScreen(app: HablaApp, verb: Verb, onBack: () -> Unit) {
    val book = app.grammar.verbs
    val progress by app.progress.state.collectAsState()
    val reached = progress.reachedLesson(app.lessons.all)
    val player = rememberPlayer()
    val pronouns = listOf("yo", "tú", "él", "nosotros", "ellos")
    Page("${verb.infinitive} · ${verb.de}", onBack) {
        Column(Modifier.verticalScroll(rememberScrollState()).padding(16.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
            Text("Tipp auf eine Zeile zum Anhören.", style = MaterialTheme.typography.bodySmall)
            val later = book.tenses.filter { it.lesson > reached }
            book.tenses.filter { it.lesson <= reached }.forEach { t ->
                val forms = verb.forms[t.id] ?: return@forEach
                Card(Modifier.fillMaxWidth()) {
                    Column(Modifier.padding(12.dp)) {
                        Text(t.de, fontWeight = FontWeight.ExtraBold, color = MaterialTheme.colorScheme.primary)
                        Text("seit Lektion ${t.lesson}", style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                        // Nur zum Verstehen (Spanisch: vosotros), grau und mit Hinweis, Stimme der Region
                        val extra = book.extraPerson?.takeIf { reached >= it.lesson }
                        val extraForm = extra?.let { verb.extra[t.id] }
                        val extraRow: @Composable () -> Unit = {
                            if (extra != null && extraForm != null) ExtraPersonRow(extra.name, extra.note, extraForm) {
                                player.play { app.speaker.speak(if (forms.size == 1) extraForm else "${extra.name} $extraForm", Lang.ES, region = "ES") }
                            }
                        }
                        if (forms.size == 1) {
                            Text(forms[0], Modifier.clickable { player.play { app.speaker.speak(forms[0], Lang.ES) } }.padding(vertical = 4.dp),
                                style = MaterialTheme.typography.titleMedium)
                            extraRow()
                        } else forms.forEachIndexed { i, f ->
                            Row(Modifier.fillMaxWidth().clickable { player.play { app.speaker.speak("${pronouns[i]} $f", Lang.ES) } }.padding(vertical = 3.dp)) {
                                Text(book.persons[i], Modifier.weight(1f), color = MaterialTheme.colorScheme.onSurfaceVariant)
                                Text(f, Modifier.weight(1f), fontWeight = FontWeight.SemiBold)
                            }
                            if (i == 3) extraRow()
                        }
                    }
                }
            }
            if (later.isNotEmpty()) {
                Text("🔒 Später: " + later.joinToString(" · ") { "${it.de} (Lektion ${it.lesson})" },
                    style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
            }
        }
    }
}

/** Zeile für eine Person, die man nur verstehen soll (vosotros): grau, kursiv, mit Hinweis. */
@Composable
private fun ExtraPersonRow(name: String, note: String, form: String, onClick: () -> Unit) {
    val muted = MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.75f)
    Row(Modifier.fillMaxWidth().clickable(onClick = onClick).padding(vertical = 3.dp)) {
        Text("$name · $note", Modifier.weight(1f), color = muted, style = MaterialTheme.typography.bodySmall)
        Text(form, Modifier.weight(1f), color = muted, fontStyle = FontStyle.Italic)
    }
}
