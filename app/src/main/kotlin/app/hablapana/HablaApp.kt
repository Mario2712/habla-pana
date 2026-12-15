package app.hablapana

import android.app.Application
import app.hablapana.audio.Speaker
import app.hablapana.data.LessonRepository
import app.hablapana.data.ProgressRepository
import app.hablapana.run.RunController

class HablaApp : Application() {
    val lessons by lazy { LessonRepository(this) }
    val progress by lazy { ProgressRepository(this) }
    val speaker by lazy { Speaker(this) }
    val run by lazy { RunController(this, speaker, progress) }
}
