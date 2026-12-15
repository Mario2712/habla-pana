package app.hablapana

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import app.hablapana.ui.AppRoot
import app.hablapana.ui.theme.HablaTheme

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        val app = application as HablaApp
        app.speaker.apply(app.progress.state.value.settings)
        setContent {
            HablaTheme {
                AppRoot(app)
            }
        }
    }

    override fun onStop() {
        super.onStop()
        // Im Lauf-Modus weiterlesen, auch bei gesperrtem Bildschirm
        val app = application as HablaApp
        if (!app.run.state.value.running) app.speaker.stop()
    }
}
