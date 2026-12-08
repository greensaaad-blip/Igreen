package app.igreen.ui.theme

import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.Description
import androidx.compose.material.icons.outlined.Flight
import androidx.compose.material.icons.outlined.Handshake
import androidx.compose.material.icons.outlined.LocalShipping
import androidx.compose.material.icons.outlined.Payments
import androidx.compose.material.icons.outlined.ReportProblem
import androidx.compose.material.icons.outlined.Science
import androidx.compose.material.icons.outlined.WavingHand
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector

/** Each of the eight situations has its own colour and icon, used on its card and its header. */
data class SituationLook(val icon: ImageVector, val color: Color, val soft: Color)

val SituationLooks = listOf(
    SituationLook(Icons.Outlined.WavingHand, Color(0xFF2E8B57), Color(0xFFDDF2E4)),
    SituationLook(Icons.Outlined.Science, Color(0xFF3A86C8), Color(0xFFDDEBF8)),
    SituationLook(Icons.Outlined.Description, Color(0xFF7B5CC4), Color(0xFFEAE3F8)),
    SituationLook(Icons.Outlined.Payments, Color(0xFFD08A10), Color(0xFFFFF0D6)),
    SituationLook(Icons.Outlined.Handshake, Color(0xFF0F8C8C), Color(0xFFD9F1F1)),
    SituationLook(Icons.Outlined.LocalShipping, Color(0xFF4A6FA5), Color(0xFFE0E8F4)),
    SituationLook(Icons.Outlined.ReportProblem, Color(0xFFC8572D), Color(0xFFFBE5DC)),
    SituationLook(Icons.Outlined.Flight, Color(0xFFB0407A), Color(0xFFF7E0EC)),
)

fun situationLook(number: Int): SituationLook = SituationLooks[(number - 1).coerceIn(0, SituationLooks.lastIndex)]
