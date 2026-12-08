package app.igreen.ui.common

import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.size
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.drawscope.rotate
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import app.igreen.ui.theme.Brand

/** A small farm landscape: sky, sun, hills and rows of young plants. Drawn, so it costs no download. */
@Composable
fun FieldScene(modifier: Modifier = Modifier, sky: Color = Color(0xFFDDF0F7)) {
    Canvas(modifier) {
        val w = size.width
        val h = size.height
        drawRect(Brush.verticalGradient(listOf(sky, Color(0xFFF7F3E3))))
        drawCircle(Brand.Sun.copy(alpha = 0.25f), radius = h * 0.30f, center = Offset(w * 0.18f, h * 0.30f))
        drawCircle(Brand.Sun, radius = h * 0.17f, center = Offset(w * 0.18f, h * 0.30f))
        cloud(Offset(w * 0.62f, h * 0.22f), h * 0.07f)
        cloud(Offset(w * 0.86f, h * 0.36f), h * 0.05f)
        hill(w, h, h * 0.62f, h * 0.48f, Color(0xFF9ED7A9))
        hill(w, h, h * 0.74f, h * 0.60f, Color(0xFF5DB37A))
        val ground = h * 0.80f
        drawRect(Color(0xFF3E9A5F), topLeft = Offset(0f, ground), size = Size(w, h - ground))
        val step = w / 11f
        for (i in 0..11) {
            val x = step * i + step / 2
            plant(Offset(x, ground + (h - ground) * 0.55f), h * 0.07f)
        }
    }
}

private fun DrawScope.cloud(c: Offset, r: Float) {
    val white = Color.White.copy(alpha = 0.9f)
    drawCircle(white, r, c)
    drawCircle(white, r * 0.8f, c + Offset(-r * 1.1f, r * 0.25f))
    drawCircle(white, r * 0.75f, c + Offset(r * 1.05f, r * 0.3f))
}

private fun DrawScope.hill(w: Float, h: Float, base: Float, peak: Float, color: Color) {
    val p = Path().apply {
        moveTo(0f, base)
        cubicTo(w * 0.25f, peak, w * 0.55f, peak, w * 0.75f, base - (base - peak) * 0.4f)
        cubicTo(w * 0.85f, base - (base - peak) * 0.6f, w * 0.95f, base - (base - peak) * 0.2f, w, base)
        lineTo(w, h)
        lineTo(0f, h)
        close()
    }
    drawPath(p, color)
}

private fun DrawScope.plant(root: Offset, s: Float) {
    drawLine(Color(0xFF1F6B3C), root, root + Offset(0f, -s), strokeWidth = s * 0.14f, cap = StrokeCap.Round)
    leaf(root + Offset(0f, -s * 0.6f), s * 0.55f, -40f, Color(0xFFB7E4A3))
    leaf(root + Offset(0f, -s * 0.85f), s * 0.5f, 40f, Color(0xFFCFEFB6))
}

private fun DrawScope.leaf(at: Offset, len: Float, angle: Float, color: Color) {
    rotate(angle, pivot = at) {
        val p = Path().apply {
            moveTo(at.x, at.y)
            quadraticTo(at.x + len * 0.5f, at.y - len * 0.45f, at.x + len, at.y)
            quadraticTo(at.x + len * 0.5f, at.y + len * 0.45f, at.x, at.y)
            close()
        }
        drawPath(p, color)
    }
}

/** The foreign supplier: a person in a suit, drawn in a coloured circle. */
@Composable
fun SupplierAvatar(size: Dp = 44.dp, color: Color = Brand.Sky) {
    Canvas(Modifier.size(size)) {
        val r = this.size.minDimension / 2
        val c = center
        drawCircle(color.copy(alpha = 0.18f), r)
        // shoulders and suit
        val body = Path().apply {
            moveTo(c.x - r * 0.72f, c.y + r)
            cubicTo(c.x - r * 0.72f, c.y + r * 0.35f, c.x - r * 0.35f, c.y + r * 0.22f, c.x, c.y + r * 0.22f)
            cubicTo(c.x + r * 0.35f, c.y + r * 0.22f, c.x + r * 0.72f, c.y + r * 0.35f, c.x + r * 0.72f, c.y + r)
            close()
        }
        drawPath(body, color)
        // shirt and tie
        val shirt = Path().apply {
            moveTo(c.x - r * 0.16f, c.y + r * 0.24f); lineTo(c.x + r * 0.16f, c.y + r * 0.24f); lineTo(c.x, c.y + r * 0.62f); close()
        }
        drawPath(shirt, Color.White)
        val tie = Path().apply {
            moveTo(c.x - r * 0.06f, c.y + r * 0.3f); lineTo(c.x + r * 0.06f, c.y + r * 0.3f)
            lineTo(c.x + r * 0.08f, c.y + r * 0.62f); lineTo(c.x, c.y + r * 0.72f); lineTo(c.x - r * 0.08f, c.y + r * 0.62f); close()
        }
        drawPath(tie, Brand.Sun)
        // head and hair
        drawCircle(Color(0xFFF2C9A0), r * 0.3f, c + Offset(0f, -r * 0.2f))
        drawArc(Color(0xFF6B4A2B), 180f, 180f, true, topLeft = c + Offset(-r * 0.31f, -r * 0.53f), size = Size(r * 0.62f, r * 0.5f))
    }
}

/** The learner, shown next to their own answers. */
@Composable
fun LearnerAvatar(size: Dp = 44.dp, color: Color = Brand.Leaf) {
    Canvas(Modifier.size(size)) {
        val r = this.size.minDimension / 2
        val c = center
        drawCircle(color.copy(alpha = 0.18f), r)
        val body = Path().apply {
            moveTo(c.x - r * 0.72f, c.y + r)
            cubicTo(c.x - r * 0.72f, c.y + r * 0.35f, c.x - r * 0.35f, c.y + r * 0.22f, c.x, c.y + r * 0.22f)
            cubicTo(c.x + r * 0.35f, c.y + r * 0.22f, c.x + r * 0.72f, c.y + r * 0.35f, c.x + r * 0.72f, c.y + r)
            close()
        }
        drawPath(body, color)
        drawCircle(Color(0xFFD9A877), r * 0.3f, c + Offset(0f, -r * 0.2f))
        drawArc(Color(0xFF2B2018), 180f, 180f, true, topLeft = c + Offset(-r * 0.31f, -r * 0.52f), size = Size(r * 0.62f, r * 0.44f))
    }
}

/** Circular progress with content in the middle. */
@Composable
fun ProgressRing(progress: Float, color: Color, size: Dp = 56.dp, stroke: Dp = 6.dp, content: @Composable () -> Unit = {}) {
    Box(Modifier.size(size), contentAlignment = Alignment.Center) {
        Canvas(Modifier.size(size)) {
            val s = stroke.toPx()
            val box = Size(this.size.width - s, this.size.height - s)
            val tl = Offset(s / 2, s / 2)
            drawArc(color.copy(alpha = 0.15f), 0f, 360f, false, tl, box, style = Stroke(s))
            drawArc(color, -90f, 360f * progress.coerceIn(0f, 1f), false, tl, box, style = Stroke(s, cap = StrokeCap.Round))
        }
        content()
    }
}

/** Soft rings that grow out from behind the microphone while it listens. */
@Composable
fun PulseHalo(active: Boolean, color: Color, size: Dp) {
    if (!active) return
    val t = rememberInfiniteTransition(label = "halo")
    val a by t.animateFloat(0f, 1f, infiniteRepeatable(tween(1400, easing = LinearEasing), RepeatMode.Restart), label = "a")
    Canvas(Modifier.size(size)) {
        val max = this.size.minDimension / 2
        for (k in 0..1) {
            val f = (a + k * 0.5f) % 1f
            drawCircle(color.copy(alpha = 0.35f * (1f - f)), radius = max * (0.55f + 0.45f * f))
        }
    }
}

/** Confetti dots around a centre, for finished lessons. */
@Composable
fun Confetti(modifier: Modifier = Modifier) {
    val colors = listOf(Brand.Sun, Brand.Leaf, Brand.Sky, Color(0xFFE0607E), Color(0xFF7B5CC4))
    Canvas(modifier) {
        val c = center
        val r = size.minDimension / 2
        for (i in 0 until 26) {
            val ang = Math.toRadians(i * 360.0 / 26 + (i % 3) * 7).toFloat()
            val d = r * (0.62f + (i % 4) * 0.1f)
            val p = c + Offset(kotlin.math.cos(ang) * d, kotlin.math.sin(ang) * d)
            if (i % 2 == 0) drawCircle(colors[i % colors.size], r * 0.035f, p)
            else drawRect(colors[i % colors.size], topLeft = p, size = Size(r * 0.06f, r * 0.025f))
        }
    }
}
