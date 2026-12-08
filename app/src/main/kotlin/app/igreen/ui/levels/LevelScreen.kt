package app.igreen.ui.levels

import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.outlined.ArrowForward
import androidx.compose.material.icons.outlined.CheckCircle
import androidx.compose.material.icons.outlined.Forum
import androidx.compose.material.icons.outlined.RecordVoiceOver
import androidx.compose.material.icons.outlined.Spellcheck
import androidx.compose.material.icons.outlined.Star
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import app.igreen.ui.common.Bar
import app.igreen.ui.common.IconBadge
import app.igreen.ui.common.Panel
import app.igreen.ui.common.Pill
import app.igreen.ui.common.ScreenHeader
import app.igreen.ui.common.container
import app.igreen.ui.theme.Brand
import app.igreen.ui.theme.situationLook

/** One situation: words, phrases, then the role plays. kind: "terms" | "phrases" */
@Composable
fun LevelScreen(number: Int, onRepeat: (String) -> Unit, onDialogue: (String) -> Unit) {
    val c = container()
    val level = remember(number) { c.content.level(number) }
    val done by c.progress.doneItems(level.id).collectAsState(initial = emptySet())
    val look = situationLook(number)

    LazyColumn(Modifier.fillMaxSize(), contentPadding = PaddingValues(16.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
        item { ScreenHeader(level.titleAr, "الموقف $number", look.icon, look.color) }
        item {
            Step(1, Icons.Outlined.Spellcheck, "المصطلحات", "كلمات المهنة الأساسية",
                level.terms.count { it.id in done }, level.terms.size, look.color, look.soft) { onRepeat("terms") }
        }
        item {
            Step(2, Icons.Outlined.RecordVoiceOver, "الجمل", "استمع وكرر بصوتك",
                level.phrases.count { it.id in done }, level.phrases.size, look.color, look.soft) { onRepeat("phrases") }
        }
        item {
            Row(Modifier.padding(top = 8.dp), verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                Icon(Icons.Outlined.Forum, null, tint = look.color)
                Text("المحادثات مع المورد", style = MaterialTheme.typography.titleLarge)
            }
        }
        items(level.dialogues) { d ->
            val finished = d.id in done
            Panel(Modifier.clickable { onDialogue(d.id) }) {
                Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                    IconBadge(if (d.long) Icons.Outlined.Star else Icons.Outlined.Forum,
                        if (d.long) Brand.Close else look.color, if (d.long) Brand.SunSoft else look.soft, 46.dp)
                    Column(Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(4.dp)) {
                        Text(d.titleAr, style = MaterialTheme.typography.titleMedium)
                        Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                            if (d.long) Pill("تفتح الموقف التالي", Brand.Close, Brand.SunSoft)
                            Pill("${d.turns.size} ردود", Brand.Muted, Color(0xFFEDEBE4))
                        }
                    }
                    if (finished) Icon(Icons.Outlined.CheckCircle, null, tint = Brand.Good)
                    else Icon(Icons.AutoMirrored.Outlined.ArrowForward, null, tint = Brand.Muted)
                }
            }
        }
    }
}

@Composable
private fun Step(n: Int, icon: ImageVector, title: String, sub: String, done: Int, total: Int, color: Color, soft: Color, onClick: () -> Unit) {
    Panel(Modifier.clickable(onClick = onClick)) {
        Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(12.dp)) {
            IconBadge(icon, color, soft, 50.dp)
            Column(Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(4.dp)) {
                Text(title, style = MaterialTheme.typography.titleMedium)
                Text(sub, fontSize = 13.sp, color = Brand.Muted)
                Bar(if (total == 0) 0f else done / total.toFloat(), color)
                Text("$done من $total", fontSize = 12.sp, color = Brand.Muted)
            }
            if (total > 0 && done == total) Icon(Icons.Outlined.CheckCircle, null, tint = Brand.Good)
        }
    }
}
