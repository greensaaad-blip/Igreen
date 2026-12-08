package app.igreen.ui.lesson

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.outlined.ArrowBack
import androidx.compose.material.icons.automirrored.outlined.ArrowForward
import androidx.compose.material.icons.outlined.Celebration
import androidx.compose.material.icons.outlined.FormatQuote
import androidx.compose.material3.Button
import androidx.compose.material3.Icon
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
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import app.igreen.core.match.RepeatTurn
import app.igreen.core.match.Verdict
import app.igreen.core.review.Card
import app.igreen.ui.common.Bar
import app.igreen.ui.common.EmptyState
import app.igreen.ui.common.En
import app.igreen.ui.common.TurnPractice
import app.igreen.ui.common.container
import app.igreen.ui.common.learner
import app.igreen.ui.theme.Brand
import app.igreen.ui.theme.situationLook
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
    val look = situationLook(number)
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
        Column(Modifier.fillMaxSize().padding(24.dp), verticalArrangement = Arrangement.Center) {
            EmptyState(Icons.Outlined.Celebration, "أحسنت، أنهيت هذا الجزء",
                "ستظهر لك هذه الكلمات في المراجعة في الأيام القادمة.", look.color, look.soft) {
                Button(onClick = onBack) { Text("رجوع إلى الموقف") }
            }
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

    Column(Modifier.fillMaxSize().verticalScroll(rememberScrollState()).padding(16.dp), verticalArrangement = Arrangement.spacedBy(14.dp)) {
        Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(10.dp)) {
            Bar((index + 1) / items.size.toFloat(), look.color, Modifier.weight(1f), 10.dp)
            Text("${index + 1} / ${items.size}", fontSize = 13.sp, color = Brand.Muted)
        }
        // the word card
        Box(
            Modifier.fillMaxWidth().clip(MaterialTheme.shapes.large)
                .background(Brush.linearGradient(listOf(look.color, look.color.copy(alpha = 0.75f))))
                .padding(22.dp),
        ) {
            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                Text(if (kind == "terms") "مصطلح" else "جملة", fontSize = 13.sp, color = Color.White.copy(alpha = 0.85f))
                En(item.en, 28, color = Color.White, bold = true)
                Text(item.ar, fontSize = 19.sp, color = Color.White)
                item.note?.let {
                    Row(verticalAlignment = Alignment.Top, horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                        Icon(Icons.Outlined.FormatQuote, null, tint = Color.White.copy(alpha = 0.8f))
                        En(it, 15, color = Color.White.copy(alpha = 0.92f))
                    }
                }
            }
        }
        TurnPractice(
            turnKey = "${level.id}/$kind/${item.id}",
            turn = RepeatTurn.of(item.en, if (kind == "terms") "كرر الكلمة بعد المورد بصوتك" else "كرر الجملة بعد المورد بصوتك"),
            hints = emptyList(),
            speed = speed,
            showSupplierText = false,
        ) { v -> if (v == Verdict.GOOD) Unit }
        Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
            Button(onClick = { finish() }, modifier = Modifier.weight(1f).height(50.dp)) {
                Text("التالي"); Icon(Icons.AutoMirrored.Outlined.ArrowForward, null, Modifier.padding(start = 6.dp))
            }
            if (index > 0) OutlinedButton(onClick = { index-- }, modifier = Modifier.height(50.dp)) {
                Icon(Icons.AutoMirrored.Outlined.ArrowBack, null); Text(" السابق")
            }
        }
    }
}
