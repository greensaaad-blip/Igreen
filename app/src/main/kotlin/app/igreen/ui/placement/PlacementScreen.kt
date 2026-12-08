package app.igreen.ui.placement

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Button
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateListOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import app.igreen.core.match.Verdict
import app.igreen.core.placement.Placement
import app.igreen.core.placement.Tier
import app.igreen.ui.common.TurnPractice
import app.igreen.ui.common.container
import kotlinx.coroutines.launch

@Composable
fun PlacementScreen(onDone: () -> Unit) {
    val c = container()
    val scope = rememberCoroutineScope()
    val items = remember { c.content.placementItems() }
    var started by remember { mutableStateOf(false) }
    var index by remember { mutableIntStateOf(0) }
    val results = remember { mutableStateListOf<Verdict>() }
    var current by remember { mutableStateOf<Verdict?>(null) }

    Column(Modifier.fillMaxSize().padding(20.dp).verticalScroll(rememberScrollState()), verticalArrangement = Arrangement.spacedBy(14.dp)) {
        Text("اختبار تحديد المستوى", fontSize = 24.sp)
        if (!started) {
            Text("حوالي 5 دقائق. سيقول المورد جملة، والمطلوب منك مكتوب بالعربي، ورد بالإنجليزي بصوتك. لا تقلق من الأخطاء، الاختبار فقط ليعرف من أين نبدأ.",
                color = MaterialTheme.colorScheme.onSurfaceVariant)
            Button(onClick = { started = true }) { Text("ابدأ") }
            return@Column
        }
        LinearProgressIndicator(progress = { index / items.size.toFloat() }, modifier = Modifier.padding(vertical = 4.dp))
        Text("${index + 1} من ${items.size}", color = MaterialTheme.colorScheme.onSurfaceVariant)
        val item = items[index]
        TurnPractice(
            turnKey = "placement/${item.id}",
            turn = item.turn,
            hints = emptyList(),
            speed = Tier.STANDARD.speed,
            showSupplierText = item.kind != "listen",
        ) { v -> current = v }

        fun next(v: Verdict) {
            results += v
            current = null
            if (index + 1 < items.size) index++ else scope.launch {
                c.progress.savePlacement(Placement.evaluate(results))
                onDone()
            }
        }
        if (current != null) Button(onClick = { next(current!!) }) { Text("التالي") }
        TextButton(onClick = { next(Verdict.WRONG) }) { Text("لا أعرف، تخطَّ") }
    }
}
