package app.hablapana

import android.app.Application
import app.hablapana.audio.Speaker
import app.hablapana.data.LessonRepository
import app.hablapana.data.ProgressRepository
import app.hablapana.data.SceneRepository
import app.hablapana.data.StoryRepository
import app.hablapana.data.GrammarRepository
import app.hablapana.data.TrainingRepository
import app.hablapana.run.RunController

class HablaApp : Application() {
    val lessons by lazy { LessonRepository(this) }
    val scenes by lazy { SceneRepository(this) }
    val stories by lazy { StoryRepository(this) }
    val grammar by lazy { GrammarRepository(this) }
    val training by lazy { TrainingRepository(this) }
    val progress by lazy { ProgressRepository(this) }
    val speaker by lazy { Speaker(this) }
    val run by lazy { RunController(this, speaker, progress) }

    override fun onCreate() {
        super.onCreate()
        // Lektionen (rund 750 KB JSON) und Fortschritt sofort im Hintergrund einlesen,
        // während Android noch die Oberfläche aufbaut.
        Thread({ progress; lessons.all; lessons.toolbox }, "habla-preload").apply { priority = Thread.MAX_PRIORITY }.start()
    }
}
