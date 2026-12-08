package app.igreen.ui.theme

import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Shapes
import androidx.compose.material3.Typography
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalLayoutDirection
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.LayoutDirection
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp

/** Brand colours: field green, deep leaf, harvest amber, on a warm paper background. */
object Brand {
    val Leaf = Color(0xFF2E8B57)
    val Forest = Color(0xFF14432A)
    val Mint = Color(0xFFDDF2E4)
    val Sun = Color(0xFFF4A62A)
    val SunSoft = Color(0xFFFFF1D6)
    val Sky = Color(0xFF3A86C8)
    val Paper = Color(0xFFF6F4EE)
    val Ink = Color(0xFF1B2420)
    val Muted = Color(0xFF66706B)
    val Good = Color(0xFF1E8E4E)
    val GoodSoft = Color(0xFFE2F5E9)
    val Close = Color(0xFFC77700)
    val CloseSoft = Color(0xFFFFF0D9)
    val Bad = Color(0xFFC8372D)
    val BadSoft = Color(0xFFFDE7E5)
}

private val Colors = lightColorScheme(
    primary = Brand.Leaf,
    onPrimary = Color.White,
    primaryContainer = Brand.Mint,
    onPrimaryContainer = Brand.Forest,
    secondary = Brand.Sun,
    onSecondary = Brand.Ink,
    secondaryContainer = Brand.SunSoft,
    onSecondaryContainer = Color(0xFF5A3A00),
    tertiary = Brand.Sky,
    background = Brand.Paper,
    onBackground = Brand.Ink,
    surface = Color.White,
    onSurface = Brand.Ink,
    surfaceVariant = Color(0xFFEDEBE4),
    onSurfaceVariant = Brand.Muted,
    surfaceContainer = Color.White,
    outline = Color(0xFFD5D2C8),
    error = Brand.Bad,
)

private val Type = Typography(
    headlineMedium = TextStyle(fontSize = 26.sp, fontWeight = FontWeight.Bold, lineHeight = 34.sp),
    titleLarge = TextStyle(fontSize = 21.sp, fontWeight = FontWeight.Bold, lineHeight = 28.sp),
    titleMedium = TextStyle(fontSize = 17.sp, fontWeight = FontWeight.SemiBold, lineHeight = 24.sp),
    bodyLarge = TextStyle(fontSize = 16.sp, lineHeight = 24.sp),
    bodyMedium = TextStyle(fontSize = 14.sp, lineHeight = 21.sp),
    labelLarge = TextStyle(fontSize = 15.sp, fontWeight = FontWeight.SemiBold),
)

private val Shape = Shapes(
    small = RoundedCornerShape(12.dp),
    medium = RoundedCornerShape(18.dp),
    large = RoundedCornerShape(24.dp),
)

@Composable
fun IgreenTheme(content: @Composable () -> Unit) {
    CompositionLocalProvider(LocalLayoutDirection provides LayoutDirection.Rtl) {
        MaterialTheme(colorScheme = Colors, typography = Type, shapes = Shape, content = content)
    }
}
