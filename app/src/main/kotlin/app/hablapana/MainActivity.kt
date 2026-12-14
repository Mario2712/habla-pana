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
        app.speaker.rate = app.progress.state.value.settings.speechRate
        setContent {
            HablaTheme {
                AppRoot(app)
            }
        }
    }

    override fun onStop() {
        super.onStop()
        (application as HablaApp).speaker.stop()
    }
}
