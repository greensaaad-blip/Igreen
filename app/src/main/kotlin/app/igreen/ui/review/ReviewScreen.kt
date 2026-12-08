package app.igreen.ui.review

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Button
import androidx.compose.material3.FilledTonalButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import app.igreen.core.review.Card
import app.igreen.core.review.Scheduler
import app.igreen.speech.ModelState
import app.igreen.ui.common.En
import app.igreen.ui.common.Panel
import app.igreen.ui.common.PlayButton
import app.igreen.ui.common.container
import app.igreen.ui.common.learner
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
    var reveal by remember { mutableStateOf(false) }
    var playing by remember { mutableStateOf(false) }
    LaunchedEffect(Unit) { queue = c.progress.dueCards(today).filter { it.itemId in texts } }

    Column(Modifier.fillMaxSize().padding(16.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
        Text("المراجعة", fontSize = 24.sp)
        val q = queue ?: return@Column
        if (q.isEmpty()) {
            Text("لا توجد مراجعة اليوم. تعلم كلمات وجملاً جديدة وستظهر هنا في موعدها.", color = MaterialTheme.colorScheme.onSurfaceVariant)
            return@Column
        }
        val card = q.first()
        val (en, ar) = texts.getValue(card.itemId)
        Text("باقي ${q.size}", color = MaterialTheme.colorScheme.onSurfaceVariant)
        Panel {
            En(en, 24)
            PlayButton(enabled = ready, busy = playing) {
                scope.launch { playing = true; runCatching { c.speaker.say(en, speed) }; playing = false }
            }
            if (reveal) Text(ar, fontSize = 20.sp)
            else FilledTonalButton(onClick = { reveal = true }) { Text("أظهر المعنى") }
        }
        if (reveal) {
            fun rate(quality: Int) = scope.launch {
                c.progress.upsertCard(Scheduler.review(card, quality, today))
                reveal = false
                queue = q.drop(1)
            }
            Text("هل كنت تعرفها؟")
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                OutlinedButton(onClick = { rate(2) }) { Text("صعب") }
                Button(onClick = { rate(4) }) { Text("جيد") }
                OutlinedButton(onClick = { rate(5) }) { Text("سهل") }
            }
        }
    }
}
