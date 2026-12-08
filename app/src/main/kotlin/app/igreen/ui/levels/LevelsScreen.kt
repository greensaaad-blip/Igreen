package app.igreen.ui.levels

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.AutoStories
import androidx.compose.material.icons.outlined.CheckCircle
import androidx.compose.material.icons.outlined.EmojiEvents
import androidx.compose.material.icons.outlined.Lock
import androidx.compose.material.icons.outlined.Replay
import androidx.compose.material.icons.outlined.Schedule
import androidx.compose.material.icons.outlined.TrendingUp
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.produceState
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import app.igreen.core.placement.Tier
import app.igreen.core.progress.Gate
import app.igreen.ui.common.FieldScene
import app.igreen.ui.common.LevelTitles
import app.igreen.ui.common.Panel
import app.igreen.ui.common.ProgressRing
import app.igreen.ui.common.container
import app.igreen.ui.common.learner
import app.igreen.ui.theme.Brand
import app.igreen.ui.theme.situationLook
import kotlinx.coroutines.flow.first
import java.time.LocalDate

fun tierNameAr(t: Tier): String = when (t) {
    Tier.SUPPORTED -> "بداية مع دعم"
    Tier.STANDARD -> "مستوى متوسط"
    Tier.CHALLENGE -> "مستوى متقدم"
}

/** Home: a greeting over a field scene, today's numbers, then the eight situations as a journey. */
@Composable
fun LevelsScreen(onOpen: (Int) -> Unit, onReview: () -> Unit = {}) {
    val c = container()
    val states by c.progress.levelStates().collectAsState(initial = emptyList())
    val who = learner()
    val available = c.content.levelCount()
    /** per level: done count to total count */
    val progress by produceState(emptyMap<Int, Pair<Int, Int>>(), states) {
        value = (1..available).associateWith { n ->
            val l = c.content.level(n)
            val done = c.progress.doneItems(l.id).first()
            done.size to (l.terms.size + l.phrases.size + l.dialogues.size)
        }
    }
    val due by produceState(0) { value = c.progress.dueCards(LocalDate.now().toEpochDay()).size }
    val learned = progress.values.sumOf { it.first }

    LazyColumn(Modifier.fillMaxSize(), contentPadding = androidx.compose.foundation.layout.PaddingValues(16.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)) {
        item {
            Box(Modifier.fillMaxWidth().height(190.dp).clip(MaterialTheme.shapes.large)) {
                FieldScene(Modifier.fillMaxSize())
                Column(Modifier.align(Alignment.TopStart).padding(18.dp), verticalArrangement = Arrangement.spacedBy(4.dp)) {
                    Text("أهلاً بك 👋", style = MaterialTheme.typography.headlineMedium, color = Brand.Forest)
                    Text("كل يوم محادثة صغيرة تقرّبك من صفقتك القادمة", style = MaterialTheme.typography.bodyMedium, color = Brand.Forest)
                    Surface(color = Color.White.copy(alpha = 0.85f), shape = CircleShape, modifier = Modifier.padding(top = 6.dp)) {
                        Row(Modifier.padding(horizontal = 12.dp, vertical = 5.dp), verticalAlignment = Alignment.CenterVertically) {
                            Icon(Icons.Outlined.TrendingUp, null, tint = Brand.Leaf, modifier = Modifier.size(16.dp))
                            Text("  " + tierNameAr(who.tier), fontSize = 13.sp, color = Brand.Forest)
                        }
                    }
                }
            }
        }
        item {
            Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                Stat(Modifier.weight(1f), Icons.Outlined.AutoStories, "$learned", "تعلمتها", Brand.Leaf, Brand.Mint)
                Stat(Modifier.weight(1f).clickable(onClick = onReview), Icons.Outlined.Replay, "$due", "للمراجعة اليوم", Brand.Close, Brand.SunSoft)
                Stat(Modifier.weight(1f), Icons.Outlined.EmojiEvents, "${states.count { it.longDialoguePassed }}", "مواقف أتقنتها", Brand.Sky, Color(0xFFDDEBF8))
            }
        }
        item { Text("رحلتك مع المورد", style = MaterialTheme.typography.titleLarge, modifier = Modifier.padding(top = 6.dp)) }
        itemsIndexed(LevelTitles) { i, title ->
            val n = i + 1
            val look = situationLook(n)
            val hasContent = n <= available
            val open = hasContent && Gate.isUnlocked(n, states, who.skipBasics)
            val passed = states.firstOrNull { it.number == n }?.longDialoguePassed == true
            val (done, total) = progress[n] ?: (0 to 1)
            Panel(Modifier.alpha(if (open) 1f else 0.6f).clickable(enabled = open) { onOpen(n) }) {
                Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(14.dp)) {
                    ProgressRing(if (hasContent) done / total.toFloat() else 0f, look.color, 60.dp) {
                        Box(Modifier.size(44.dp).clip(CircleShape).background(look.soft), contentAlignment = Alignment.Center) {
                            Icon(if (open) look.icon else Icons.Outlined.Lock, null, tint = look.color, modifier = Modifier.size(24.dp))
                        }
                    }
                    Column(Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(2.dp)) {
                        Text("الموقف $n", fontSize = 12.sp, color = look.color)
                        Text(title, style = MaterialTheme.typography.titleMedium)
                        val (label, color) = when {
                            !hasContent -> "قريباً" to Brand.Muted
                            !open -> "أكمل المحادثة الطويلة في الموقف السابق" to Brand.Muted
                            passed -> "مكتمل" to Brand.Good
                            else -> "$done من $total" to Brand.Muted
                        }
                        Text(label, fontSize = 13.sp, color = color)
                    }
                    when {
                        passed -> Icon(Icons.Outlined.CheckCircle, null, tint = Brand.Good)
                        !hasContent -> Icon(Icons.Outlined.Schedule, null, tint = Brand.Muted)
                    }
                }
            }
        }
    }
}

@Composable
private fun Stat(modifier: Modifier, icon: ImageVector, value: String, label: String, color: Color, soft: Color) {
    Surface(modifier, color = soft, shape = MaterialTheme.shapes.medium) {
        Column(Modifier.padding(12.dp), horizontalAlignment = Alignment.CenterHorizontally, verticalArrangement = Arrangement.spacedBy(2.dp)) {
            Icon(icon, null, tint = color)
            Text(value, style = MaterialTheme.typography.titleLarge, color = color)
            Text(label, fontSize = 12.sp, color = Brand.Ink)
        }
    }
}
