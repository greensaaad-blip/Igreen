package app.igreen.ui.common

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.fadeIn
import androidx.compose.animation.slideInVertically
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.outlined.Send
import androidx.compose.material.icons.outlined.CheckCircle
import androidx.compose.material.icons.outlined.ErrorOutline
import androidx.compose.material.icons.outlined.HearingDisabled
import androidx.compose.material.icons.outlined.Lightbulb
import androidx.compose.material.icons.outlined.Mic
import androidx.compose.material.icons.outlined.TipsAndUpdates
import androidx.compose.material.icons.outlined.VolumeUp
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.FilledIconButton
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButtonDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalLayoutDirection
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextDirection
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.LayoutDirection
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import app.igreen.AppContainer
import app.igreen.IgreenApp
import app.igreen.core.match.MatchResult
import app.igreen.core.match.Verdict
import app.igreen.ui.theme.Brand

@Composable
fun container(): AppContainer = (LocalContext.current.applicationContext as IgreenApp).container

/** English text, always left to right. */
@Composable
fun En(text: String, size: Int = 20, modifier: Modifier = Modifier, color: Color = Color.Unspecified, bold: Boolean = false) {
    CompositionLocalProvider(LocalLayoutDirection provides LayoutDirection.Ltr) {
        Text(
            text,
            modifier = modifier.fillMaxWidth(),
            fontSize = size.sp,
            color = color,
            fontWeight = if (bold) FontWeight.SemiBold else null,
            style = MaterialTheme.typography.bodyLarge.copy(textDirection = TextDirection.Ltr, lineHeight = (size * 1.4).sp),
        )
    }
}

/** White rounded card with a soft shadow. */
@Composable
fun Panel(modifier: Modifier = Modifier, color: Color = MaterialTheme.colorScheme.surface, content: @Composable () -> Unit) {
    Card(
        modifier = modifier.fillMaxWidth(),
        shape = MaterialTheme.shapes.large,
        colors = CardDefaults.cardColors(containerColor = color),
        elevation = CardDefaults.cardElevation(defaultElevation = 2.dp),
    ) { Column(Modifier.padding(18.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) { content() } }
}

/** A coloured rounded square holding an icon. */
@Composable
fun IconBadge(icon: ImageVector, color: Color, soft: Color, size: Dp = 48.dp) {
    Box(Modifier.size(size).clip(RoundedCornerShape(size * 0.3f)).background(soft), contentAlignment = Alignment.Center) {
        Icon(icon, null, tint = color, modifier = Modifier.size(size * 0.55f))
    }
}

/** Gradient banner at the top of a screen: icon, title, optional subtitle and extra content. */
@Composable
fun ScreenHeader(
    title: String,
    subtitle: String? = null,
    icon: ImageVector? = null,
    color: Color = Brand.Leaf,
    trailing: @Composable () -> Unit = {},
) {
    Box(
        Modifier.fillMaxWidth().clip(MaterialTheme.shapes.large)
            .background(Brush.linearGradient(listOf(color, color.copy(alpha = 0.78f))))
            .padding(20.dp),
    ) {
        Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(14.dp)) {
            if (icon != null) {
                Box(Modifier.size(54.dp).clip(CircleShape).background(Color.White.copy(alpha = 0.22f)), contentAlignment = Alignment.Center) {
                    Icon(icon, null, tint = Color.White, modifier = Modifier.size(30.dp))
                }
            }
            Column(Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(2.dp)) {
                Text(title, style = MaterialTheme.typography.titleLarge, color = Color.White)
                if (subtitle != null) Text(subtitle, style = MaterialTheme.typography.bodyMedium, color = Color.White.copy(alpha = 0.88f))
            }
            trailing()
        }
    }
}

/** Thin rounded progress bar. */
@Composable
fun Bar(progress: Float, color: Color, modifier: Modifier = Modifier, height: Dp = 8.dp) {
    Box(modifier.fillMaxWidth().height(height).clip(CircleShape).background(color.copy(alpha = 0.15f))) {
        Box(Modifier.fillMaxWidth(progress.coerceIn(0f, 1f)).height(height).clip(CircleShape).background(color))
    }
}

/** Small pill label. */
@Composable
fun Pill(text: String, color: Color, soft: Color, icon: ImageVector? = null) {
    Surface(color = soft, shape = CircleShape) {
        Row(Modifier.padding(horizontal = 10.dp, vertical = 4.dp), verticalAlignment = Alignment.CenterVertically) {
            if (icon != null) { Icon(icon, null, tint = color, modifier = Modifier.size(15.dp)); Spacer(Modifier.width(4.dp)) }
            Text(text, color = color, fontSize = 13.sp, fontWeight = FontWeight.SemiBold)
        }
    }
}

/** The supplier's line as a chat bubble from the left (English side), with their avatar and a play button. */
@Composable
fun SupplierBubble(text: String?, playing: Boolean, canPlay: Boolean, onPlay: () -> Unit) {
    CompositionLocalProvider(LocalLayoutDirection provides LayoutDirection.Ltr) {
        Row(verticalAlignment = Alignment.Bottom, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            SupplierAvatar(42.dp)
            Surface(
                color = Color(0xFFE6F0FA),
                shape = RoundedCornerShape(topStart = 20.dp, topEnd = 20.dp, bottomEnd = 20.dp, bottomStart = 4.dp),
                modifier = Modifier.weight(1f, fill = false).widthIn(min = 120.dp),
            ) {
                Row(Modifier.padding(start = 14.dp, end = 6.dp, top = 8.dp, bottom = 8.dp), verticalAlignment = Alignment.CenterVertically) {
                    Box(Modifier.weight(1f, fill = false)) {
                        if (text != null) Text(text, fontSize = 19.sp, color = Brand.Ink,
                            style = MaterialTheme.typography.bodyLarge.copy(textDirection = TextDirection.Ltr))
                        else CompositionLocalProvider(LocalLayoutDirection provides LayoutDirection.Rtl) {
                            Text("استمع لما يقوله المورد", fontSize = 15.sp, color = Brand.Muted)
                        }
                    }
                    Spacer(Modifier.width(6.dp))
                    PlayButton(enabled = canPlay, busy = playing, onClick = onPlay)
                }
            }
        }
    }
}

/** The learner's answer as a bubble from the right, tinted by the verdict. */
@Composable
fun LearnerBubble(text: String, verdict: Verdict?) {
    val tint = when (verdict) {
        Verdict.GOOD -> Brand.GoodSoft
        Verdict.CLOSE -> Brand.CloseSoft
        Verdict.WRONG, Verdict.EMPTY -> Brand.BadSoft
        null -> Brand.Mint
    }
    Row(verticalAlignment = Alignment.Bottom, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
        LearnerAvatar(42.dp)
        Surface(
            color = tint,
            shape = RoundedCornerShape(topStart = 20.dp, topEnd = 20.dp, bottomStart = 4.dp, bottomEnd = 20.dp),
            modifier = Modifier.weight(1f, fill = false),
        ) {
            Column(Modifier.padding(horizontal = 14.dp, vertical = 10.dp)) {
                Text("أنت قلت", fontSize = 12.sp, color = Brand.Muted)
                CompositionLocalProvider(LocalLayoutDirection provides LayoutDirection.Ltr) {
                    Text(text.ifBlank { "..." }, fontSize = 18.sp, color = Brand.Ink,
                        style = MaterialTheme.typography.bodyLarge.copy(textDirection = TextDirection.Ltr))
                }
            }
        }
    }
}

/** Round "listen" button. */
@Composable
fun PlayButton(enabled: Boolean, busy: Boolean, onClick: () -> Unit) {
    FilledIconButton(
        onClick = onClick,
        enabled = enabled && !busy,
        colors = IconButtonDefaults.filledIconButtonColors(containerColor = Brand.Sky, contentColor = Color.White),
    ) {
        if (busy) CircularProgressIndicator(Modifier.size(20.dp), color = Brand.Sky, strokeWidth = 2.dp)
        else Icon(Icons.Outlined.VolumeUp, "استمع")
    }
}

/** Big round microphone with a pulsing halo while listening. */
@Composable
fun MicButton(label: String, listening: Boolean, enabled: Boolean = true, onClick: () -> Unit) {
    Column(Modifier.fillMaxWidth(), horizontalAlignment = Alignment.CenterHorizontally, verticalArrangement = Arrangement.spacedBy(4.dp)) {
        Box(Modifier.size(120.dp), contentAlignment = Alignment.Center) {
            PulseHalo(listening, Brand.Leaf, 120.dp)
            FilledIconButton(
                onClick = onClick,
                enabled = enabled && !listening,
                modifier = Modifier.size(78.dp),
                colors = IconButtonDefaults.filledIconButtonColors(
                    containerColor = Brand.Leaf, contentColor = Color.White,
                    disabledContainerColor = if (listening) Brand.Leaf else Color(0xFFCFD8D2), disabledContentColor = Color.White,
                ),
            ) { Icon(Icons.Outlined.Mic, null, modifier = Modifier.size(38.dp)) }
        }
        Text(if (listening) "أستمع إليك الآن، تكلم..." else label,
            style = MaterialTheme.typography.titleMedium, color = if (listening) Brand.Leaf else Brand.Muted)
    }
}

/** Text field shown instead of (or after) speaking. */
@Composable
fun TypeAnswer(onSubmit: (String) -> Unit) {
    var text by remember { mutableStateOf("") }
    CompositionLocalProvider(LocalLayoutDirection provides LayoutDirection.Ltr) {
        Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            OutlinedTextField(text, { text = it }, Modifier.weight(1f), singleLine = true,
                shape = RoundedCornerShape(16.dp), placeholder = { Text("Type your answer") })
            FilledIconButton(onClick = { onSubmit(text); text = "" }, enabled = text.isNotBlank(), modifier = Modifier.size(52.dp)) {
                Icon(Icons.AutoMirrored.Outlined.Send, "تحقق")
            }
        }
    }
}

/** Coloured result card: icon, message, then what was missing and what could be said. */
@Composable
fun VerdictView(result: MatchResult, expectedHint: String?, missingWords: List<String> = emptyList()) {
    val (msg, color, soft) = when (result.verdict) {
        Verdict.GOOD -> Triple("ممتاز، كلامك مفهوم!", Brand.Good, Brand.GoodSoft)
        Verdict.CLOSE -> Triple("قريب جداً، ينقصه جزء.", Brand.Close, Brand.CloseSoft)
        Verdict.WRONG -> Triple("لم يصل المعنى، جرب مرة أخرى.", Brand.Bad, Brand.BadSoft)
        Verdict.EMPTY -> Triple("لم أسمعك جيداً، حاول مرة أخرى.", Brand.Bad, Brand.BadSoft)
    }
    val icon = when (result.verdict) {
        Verdict.GOOD -> Icons.Outlined.CheckCircle
        Verdict.CLOSE -> Icons.Outlined.TipsAndUpdates
        Verdict.WRONG -> Icons.Outlined.ErrorOutline
        Verdict.EMPTY -> Icons.Outlined.HearingDisabled
    }
    AnimatedVisibility(true, enter = fadeIn() + slideInVertically { it / 3 }) {
        Surface(color = soft, shape = MaterialTheme.shapes.medium, modifier = Modifier.fillMaxWidth()) {
            Column(Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
                Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    Icon(icon, null, tint = color, modifier = Modifier.size(26.dp))
                    Text(msg, color = color, style = MaterialTheme.typography.titleMedium)
                }
                if (result.verdict == Verdict.CLOSE && missingWords.isNotEmpty()) {
                    Text("ينقصك أن تقول:", color = Brand.Muted, fontSize = 13.sp)
                    En(missingWords.joinToString("  ·  "), 17, color = Brand.Ink, bold = true)
                }
                if (expectedHint != null && (result.verdict == Verdict.WRONG || result.verdict == Verdict.CLOSE)) {
                    Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                        Icon(Icons.Outlined.Lightbulb, null, tint = Brand.Sun, modifier = Modifier.size(18.dp))
                        Text("يمكنك أن تقول:", color = Brand.Muted, fontSize = 13.sp)
                    }
                    En(expectedHint, 17, color = Brand.Ink)
                }
            }
        }
    }
}

/** Big centred message with an icon and confetti, for empty or finished states. */
@Composable
fun EmptyState(icon: ImageVector, title: String, body: String, color: Color = Brand.Leaf, soft: Color = Brand.Mint,
               confetti: Boolean = true, extra: @Composable () -> Unit = {}) {
    Column(Modifier.fillMaxWidth().padding(vertical = 24.dp), horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(10.dp)) {
        Box(Modifier.size(150.dp), contentAlignment = Alignment.Center) {
            if (confetti) Confetti(Modifier.size(150.dp))
            IconBadge(icon, color, soft, 88.dp)
        }
        Text(title, style = MaterialTheme.typography.titleLarge)
        Text(body, style = MaterialTheme.typography.bodyLarge, color = Brand.Muted)
        extra()
    }
}
