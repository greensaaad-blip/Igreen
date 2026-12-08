package app.igreen.ui.theme

import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalLayoutDirection
import androidx.compose.ui.unit.LayoutDirection

private val Colors = lightColorScheme(
    primary = Color(0xFF2F5D50),
    onPrimary = Color.White,
    primaryContainer = Color(0xFFDDE8E3),
    onPrimaryContainer = Color(0xFF16332B),
    secondary = Color(0xFF55606A),
    background = Color(0xFFF6F7F8),
    surface = Color.White,
    surfaceVariant = Color(0xFFEDEFF1),
    onSurface = Color(0xFF1F2328),
    onSurfaceVariant = Color(0xFF5F6670),
    outline = Color(0xFFC8CCD2),
    error = Color(0xFFB42318),
)

@Composable
fun IgreenTheme(content: @Composable () -> Unit) {
    CompositionLocalProvider(LocalLayoutDirection provides LayoutDirection.Rtl) {
        MaterialTheme(colorScheme = Colors, content = content)
    }
}
