package app.igreen.ui.review

import androidx.compose.animation.AnimatedContent
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.Replay
import androidx.compose.material.icons.outlined.SentimentDissatisfied
import androidx.compose.material.icons.outlined.SentimentSatisfied
import androidx.compose.material.icons.outlined.SentimentVerySatisfied
import androidx.compose.material.icons.outlined.TaskAlt
import androidx.compose.material.icons.outlined.Visibility
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.FilledTonalButton
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import app.igreen.core.review.Card
import app.igreen.core.review.Scheduler
import app.igreen.speech.ModelState
import app.igreen.ui.common.EmptyState
import app.igreen.ui.common.En
import app.igreen.ui.common.PlayButton
import app.igreen.ui.common.ScreenHeader
import app.igreen.ui.common.container
import app.igreen.ui.common.learner
import app.igreen.ui.theme.Brand
import kotlinx.coroutines.launch
import java.time.LocalDate

@Composable
fun ReviewScreen() {
    val c = container()
    val scope = rememberCoroutineScope()
    val ready = c.models.state.collectAsState().value == ModelState.Ready
    val speed = learner().speed
    val today = LocalDate.now().toEpochDay()
    /** "levelId:itemId" to (english, arabic) */
    val texts = remember {
        (1..c.content.levelCount()).map { c.content.level(it) }.flatMap { l ->
            l.terms.map { "${l.id}:${it.id}" to (it.en to it.ar) } + l.phrases.map { "${l.id}:${it.id}" to (it.en to it.ar) }
        }.toMap()
    }
    var queue by remember { mutableStateOf<List<Card>?>(null) }
    var total by remember { mutableStateOf(0) }
    var reveal by remember { mutableStateOf(false) }
    var playing by remember { mutableStateOf(false) }
    LaunchedEffect(Unit) { queue = c.progress.dueCards(today).filter { it.itemId in texts }.also { total = it.size } }

    Column(Modifier.fillMaxSize().verticalScroll(rememberScrollState()).padding(16.dp), verticalArrangement = Arrangement.spacedBy(14.dp)) {
        val q = queue ?: return@Column
        ScreenHeader("المراجعة اليومية", if (q.isEmpty()) "لا شيء مستحق اليوم" else "باقي ${q.size} من $total",
            Icons.Outlined.Replay, Brand.Close)
        if (q.isEmpty()) {
            EmptyState(Icons.Outlined.TaskAlt, "أنهيت مراجعة اليوم",
                "تعلم كلمات وجملاً جديدة وستظهر هنا في موعدها.", Brand.Good, Brand.GoodSoft, confetti = total > 0)
            return@Column
        }
        val card = q.first()
        val (en, ar) = texts.getValue(card.itemId)
        Box(
            Modifier.fillMaxWidth().heightIn(min = 220.dp).clip(MaterialTheme.shapes.large)
                .background(Brush.linearGradient(listOf(Color(0xFF2E8B57), Color(0xFF3A86C8))))
                .padding(22.dp),
        ) {
            Column(verticalArrangement = Arrangement.spacedBy(14.dp)) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    En(en, 26, Modifier.weight(1f), color = Color.White, bold = true)
                    PlayButton(enabled = ready, busy = playing) {
                        scope.launch { playing = true; runCatching { c.speaker.say(en, speed) }; playing = false }
                    }
                }
                AnimatedContent(reveal, label = "reveal") { shown ->
                    if (shown) Text(ar, fontSize = 22.sp, color = Color.White)
                    else FilledTonalButton(onClick = { reveal = true }) { Icon(Icons.Outlined.Visibility, null); Text("  أظهر المعنى") }
                }
            }
        }
        if (reveal) {
            fun rate(quality: Int) = scope.launch {
                c.progress.upsertCard(Scheduler.review(card, quality, today))
                reveal = false
                queue = q.drop(1)
            }
            Text("هل كنت تعرفها؟", style = MaterialTheme.typography.titleMedium)
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                Rate(Modifier.weight(1f), Icons.Outlined.SentimentDissatisfied, "صعبة", Brand.Bad) { rate(2) }
                Rate(Modifier.weight(1f), Icons.Outlined.SentimentSatisfied, "جيدة", Brand.Close) { rate(4) }
                Rate(Modifier.weight(1f), Icons.Outlined.SentimentVerySatisfied, "سهلة", Brand.Good) { rate(5) }
            }
        }
    }
}

@Composable
private fun Rate(modifier: Modifier, icon: ImageVector, label: String, color: Color, onClick: () -> Unit) {
    Button(onClick = onClick, modifier = modifier.height(64.dp), colors = ButtonDefaults.buttonColors(containerColor = color),
        shape = MaterialTheme.shapes.medium) {
        Column(horizontalAlignment = Alignment.CenterHorizontally) {
            Icon(icon, null)
            Text(label, fontSize = 13.sp)
        }
    }
}
