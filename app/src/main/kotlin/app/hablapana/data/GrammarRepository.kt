package app.hablapana.data

import android.content.Context
import app.hablapana.core.Content
import app.hablapana.core.GrammarTopic
import app.hablapana.core.VerbBook
import kotlinx.serialization.builtins.ListSerializer

/** Grammatikecke: Verbtabellen und Themen aus den App-Assets. */
class GrammarRepository(private val context: Context) {
    val verbs: VerbBook by lazy {
        context.assets.open("grammar/verbs.json").bufferedReader().use { Content.json.decodeFromString(VerbBook.serializer(), it.readText()) }
    }
    val topics: List<GrammarTopic> by lazy {
        context.assets.open("grammar/topics.json").bufferedReader().use {
            Content.json.decodeFromString(ListSerializer(GrammarTopic.serializer()), it.readText())
        }.sortedBy { it.after }
    }

    fun topic(id: String) = topics.firstOrNull { it.id == id }
    fun verb(infinitive: String) = verbs.verbs.firstOrNull { it.infinitive == infinitive }
}
