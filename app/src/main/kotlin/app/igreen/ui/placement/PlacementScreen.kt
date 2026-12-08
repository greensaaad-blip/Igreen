package app.igreen.ui.placement

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.outlined.ArrowForward
import androidx.compose.material.icons.outlined.Mic
import androidx.compose.material.icons.outlined.Quiz
import androidx.compose.material.icons.outlined.SentimentSatisfied
import androidx.compose.material.icons.outlined.Timer
import androidx.compose.material3.Button
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import app.igreen.core.match.Verdict
import app.igreen.core.placement.Placement
import app.igreen.core.placement.Tier
import app.igreen.speech.ModelState
import app.igreen.ui.common.Bar
import app.igreen.ui.common.FieldScene
import app.igreen.ui.common.Panel
import app.igreen.ui.common.ScreenHeader
import app.igreen.ui.common.TurnPractice
import app.igreen.ui.common.container
import app.igreen.ui.theme.Brand
import kotlinx.coroutines.launch

@Composable
fun PlacementScreen(onDone: () -> Unit) {
    val c = container()
    val scope = rememberCoroutineScope()
    val items = remember { c.content.placementItems() }
    var started by rememberSaveable { mutableStateOf(false) }
    var index by rememberSaveable { mutableIntStateOf(0) }
    var saved by rememberSaveable { mutableStateOf(listOf<String>()) }
    var current by remember(index) { mutableStateOf<Verdict?>(null) }
    val ready = c.models.state.collectAsState().value == ModelState.Ready

    Column(Modifier.fillMaxSize().verticalScroll(rememberScrollState()).padding(16.dp), verticalArrangement = Arrangement.spacedBy(14.dp)) {
        if (!started) {
            Box(Modifier.fillMaxWidth().height(170.dp).clip(MaterialTheme.shapes.large)) {
                FieldScene(Modifier.fillMaxSize())
                Text("قبل أن نبدأ", style = MaterialTheme.typography.headlineMedium, color = Brand.Forest,
                    modifier = Modifier.align(Alignment.TopStart).padding(18.dp))
            }
            Panel {
                Text("اختبار قصير لتحديد المستوى", style = MaterialTheme.typography.titleLarge)
                Point(Icons.Outlined.Timer, "حوالي 5 دقائق فقط.")
                Point(Icons.Outlined.Mic, "يقول المورد جملة، والمطلوب منك مكتوب بالعربي، فترد بالإنجليزي بصوتك.")
                Point(Icons.Outlined.SentimentSatisfied, "لا تقلق من الأخطاء، الاختبار فقط ليعرف من أين نبدأ.")
                Button(onClick = { started = true }, modifier = Modifier.fillMaxWidth().height(52.dp)) {
                    Text("ابدأ الاختبار"); Icon(Icons.AutoMirrored.Outlined.ArrowForward, null, Modifier.padding(start = 6.dp))
                }
            }
            return@Column
        }
        ScreenHeader("اختبار تحديد المستوى", "السؤال ${index + 1} من ${items.size}", Icons.Outlined.Quiz)
        Bar(index / items.size.toFloat(), Brand.Leaf, height = 10.dp)
        val item = items[index]
        TurnPractice(
            turnKey = "placement/${item.id}",
            turn = item.turn,
            hints = emptyList(),
            speed = Tier.STANDARD.speed,
            showSupplierText = item.kind != "listen" || !ready,
        ) { v -> current = v }

        fun next(v: Verdict) {
            saved = saved + v.name
            current = null
            if (index + 1 < items.size) index++ else scope.launch {
                c.progress.savePlacement(Placement.evaluate(saved.map { Verdict.valueOf(it) }))
                onDone()
            }
        }
        if (current != null) Button(onClick = { next(current!!) }, modifier = Modifier.fillMaxWidth().height(52.dp)) {
            Text("التالي"); Icon(Icons.AutoMirrored.Outlined.ArrowForward, null, Modifier.padding(start = 6.dp))
        }
        TextButton(onClick = { next(Verdict.WRONG) }, modifier = Modifier.align(Alignment.CenterHorizontally)) { Text("لا أعرف، تخطَّ") }
    }
}

@Composable
private fun Point(icon: ImageVector, text: String) {
    Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(10.dp)) {
        Icon(icon, null, tint = Brand.Leaf, modifier = Modifier.size(22.dp))
        Text(text, fontSize = 15.sp)
    }
}
