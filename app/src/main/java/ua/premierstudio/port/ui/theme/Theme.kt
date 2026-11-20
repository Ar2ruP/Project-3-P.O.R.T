package ua.premierstudio.port.ui.theme

import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color

// Фірмові кольори P.O.R.T. (Premier-Studio)
val PortDarkBackground = Color(0xFF121518)   // Глибокий темний графіт
val PortSurfaceCard = Color(0xFF1C2127)      // Фон карток та панелей
val PortCyanAccent = Color(0xFF00E5FF)       // Неоново-бірюзовий акцент
val PortOrangeAccent = Color(0xFFFF6D00)     // Помаранчевий акцент
val PortTextPrimary = Color(0xFFF5F7FA)      // Основний білий текст
val PortTextSecondary = Color(0xFF9AA5B1)    // Допоміжний сірий текст

// Кольори статусів обладнання
val StatusAvailable = Color(0xFF00E676)      // Вільне
val StatusInUse = Color(0xFFFF9100)          // На трансляції
val StatusRepair = Color(0xFFFF5252)         // У ремонті / надламане

private val PortColorScheme = darkColorScheme(
    primary = PortCyanAccent,
    secondary = PortOrangeAccent,
    background = PortDarkBackground,
    surface = PortSurfaceCard,
    onPrimary = Color(0xFF001F24),
    onSecondary = Color.White,
    onBackground = PortTextPrimary,
    onSurface = PortTextPrimary
)

@Composable
fun PortAppTheme(content: @Composable () -> Unit) {
    MaterialTheme(
        colorScheme = PortColorScheme,
        content = content
    )
}