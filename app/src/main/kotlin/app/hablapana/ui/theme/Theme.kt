package app.hablapana.ui.theme

import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color

// Farben aus dem Logo: Flaggen-Blau, Arepa-Gold, Flaggen-Rot
private val Navy = Color(0xFF2B3F7E)
private val NavyDark = Color(0xFF172452)
private val Gold = Color(0xFFE5A23E)
private val Red = Color(0xFFCF2E2E)

private val Light = lightColorScheme(
    primary = Navy,
    onPrimary = Color.White,
    primaryContainer = Color(0xFFDCE2FF),
    onPrimaryContainer = NavyDark,
    secondary = Color(0xFF8A5A12),
    onSecondary = Color.White,
    secondaryContainer = Color(0xFFFFE2B5),
    onSecondaryContainer = Color(0xFF2C1700),
    tertiary = Red,
    background = Color(0xFFFBF8F2),
    surface = Color(0xFFFBF8F2),
    surfaceVariant = Color(0xFFEDE7DC),
)

private val Dark = darkColorScheme(
    primary = Color(0xFFB7C4FF),
    onPrimary = NavyDark,
    primaryContainer = Color(0xFF34488A),
    onPrimaryContainer = Color(0xFFDCE2FF),
    secondary = Gold,
    onSecondary = Color(0xFF2C1700),
    secondaryContainer = Color(0xFF5E3F0A),
    onSecondaryContainer = Color(0xFFFFE2B5),
    tertiary = Color(0xFFFFB4A8),
    background = Color(0xFF12151F),
    surface = Color(0xFF12151F),
)

@Composable
fun HablaTheme(content: @Composable () -> Unit) {
    MaterialTheme(colorScheme = if (isSystemInDarkTheme()) Dark else Light, content = content)
}

/** Farben für richtig / fast / falsch */
object Feedback {
    val good = Color(0xFF2E7D4F)
    val almost = Color(0xFFB7791F)
    val wrong = Color(0xFFC0392B)
}

/** Markenfarben aus dem Logo, für Akzente auf Startseite, Chat und Mikrofon */
object Brand {
    val navy = Color(0xFF1E2D5E)
    val navyLight = Color(0xFF2B3F7E)
    val indigo = Color(0xFF3B3F8F)
    val gold = Color(0xFFE5A23E)
    val goldInk = Color(0xFF2A1A00)
    val sun = Color(0xFFF06A3B)
    val sunLight = Color(0xFFFF8A5B)
    val cream = Color(0xFFFBF6EC)
    val sand = Color(0xFFE5DED0)
    val covers = listOf(Color(0xFFFFE2B5), Color(0xFFDCE4FF), Color(0xFFFFD9CC), Color(0xFFD7F0E1))

    private val people = mapOf(
        "Andrés" to navyLight, "Carmen" to sun, "Valentina" to Color(0xFF1F8A70),
        "Lukas" to Color(0xFFB7791F), "Señora" to Color(0xFFC0392B),
    )
    private val fallback = listOf(Color(0xFF6C5CE7), Color(0xFF00897B), Color(0xFF8E24AA), Color(0xFF5D6D7E))

    fun person(name: String): Color = people[name] ?: fallback[(name.hashCode() and 0x7fffffff) % fallback.size]
}
