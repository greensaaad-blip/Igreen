package app.igreen.ui.lesson

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Button
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import app.igreen.core.match.RepeatTurn
import app.igreen.core.match.Verdict
import app.igreen.core.review.Card
import app.igreen.ui.common.En
import app.igreen.ui.common.TurnPractice
import app.igreen.ui.common.container
import app.igreen.ui.common.learner
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.launch
import java.time.LocalDate

data class RepeatItem(val id: String, val en: String, val ar: String, val note: String?)

/** Listen and repeat for a level's terms or phrases. Each item is saved as soon as it is done. */
@Composable
fun RepeatScreen(number: Int, kind: String, onBack: () -> Unit) {
    val c = container()
    val scope = rememberCoroutineScope()
    val level = remember(number) { c.content.level(number) }
    val items = remember(number, kind) {
        if (kind == "terms") level.terms.map { RepeatItem(it.id, it.en, it.ar, it.example) }
        else level.phrases.map { RepeatItem(it.id, it.en, it.ar, null) }
    }
    var index by rememberSaveable { mutableIntStateOf(-1) }
    LaunchedEffect(number, kind) {
        if (index < 0) {
            val done = c.progress.doneItems(level.id).first()
            index = items.indexOfFirst { it.id !in done }.let { if (it < 0) 0 else it }
        }
    }
    if (index < 0) return
    val speed = learner().speed

    if (index >= items.size) {
        Column(Modifier.fillMaxSize().padding(24.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
            Text("أحسنت، أنهيت هذا الجزء.", fontSize = 22.sp)
            Text("ستظهر لك هذه الكلمات في المراجعة في الأيام القادمة.", color = MaterialTheme.colorScheme.onSurfaceVariant)
            Button(onClick = onBack) { Text("رجوع") }
        }
        return
    }
    val item = items[index]

    fun finish() = scope.launch {
        c.progress.markItemDone(level.id, item.id)
        val key = "${level.id}:${item.id}"
        if (c.progress.card(key) == null) {
            c.progress.upsertCard(Card(key, dueEpochDay = LocalDate.now().toEpochDay() + 1))
        }
        index++
    }

    Column(Modifier.fillMaxSize().padding(16.dp).verticalScroll(rememberScrollState()), verticalArrangement = Arrangement.spacedBy(12.dp)) {
        Text("${index + 1} من ${items.size}", color = MaterialTheme.colorScheme.onSurfaceVariant)
        En(item.en, 26)
        Text(item.ar, fontSize = 18.sp)
        item.note?.let { En(it, 15) }
        TurnPractice(
            turnKey = "${level.id}/$kind/${item.id}",
            turn = RepeatTurn.of(item.en, "كرر بعده"),
            hints = emptyList(),
            speed = speed,
            showSupplierText = false,
        ) { v -> if (v == Verdict.GOOD) Unit }
        Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
            Button(onClick = { finish() }) { Text("التالي") }
            if (index > 0) OutlinedButton(onClick = { index-- }) { Text("السابق") }
        }
    }
}
