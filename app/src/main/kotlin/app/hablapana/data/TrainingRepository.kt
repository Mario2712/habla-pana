package app.hablapana.data

import android.content.Context
import app.hablapana.core.Content
import app.hablapana.core.Drill
import kotlinx.serialization.builtins.ListSerializer

/** Trainingsaufgaben (Fragen stellen, andere Personen, Fehlerjagd) aus den App-Assets. */
class TrainingRepository(private val context: Context) {
    val drills: List<Drill> by lazy {
        context.assets.open("training/drills.json").bufferedReader().use {
            Content.json.decodeFromString(ListSerializer(Drill.serializer()), it.readText())
        }
    }
}
