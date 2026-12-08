package app.igreen.ui.levels

import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import app.igreen.ui.common.Panel
import app.igreen.ui.common.container

/** kind: "terms" | "phrases" */
@Composable
fun LevelScreen(number: Int, onRepeat: (String) -> Unit, onDialogue: (String) -> Unit) {
    val c = container()
    val level = remember(number) { c.content.level(number) }
    val done by c.progress.doneItems(level.id).collectAsState(initial = emptySet())

    LazyColumn(Modifier.fillMaxSize().padding(16.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
        item { Text(level.titleAr, fontSize = 22.sp) }
        item {
            Panel(Modifier.clickable { onRepeat("terms") }) {
                Text("1. المصطلحات", fontSize = 18.sp)
                Text("${level.terms.count { it.id in done }} من ${level.terms.size}", color = MaterialTheme.colorScheme.onSurfaceVariant)
            }
        }
        item {
            Panel(Modifier.clickable { onRepeat("phrases") }) {
                Text("2. الجمل: استمع وكرر", fontSize = 18.sp)
                Text("${level.phrases.count { it.id in done }} من ${level.phrases.size}", color = MaterialTheme.colorScheme.onSurfaceVariant)
            }
        }
        item { Text("3. المحادثات", fontSize = 18.sp, modifier = Modifier.padding(top = 8.dp)) }
        items(level.dialogues) { d ->
            Panel(Modifier.clickable { onDialogue(d.id) }) {
                Text(d.titleAr, fontSize = 17.sp)
                val label = if (d.long) "محادثة طويلة: اجتيازها يفتح المستوى التالي" else "محادثة قصيرة"
                val status = if (d.id in done) " (مكتملة)" else ""
                Text(label + status, fontSize = 13.sp, color = MaterialTheme.colorScheme.onSurfaceVariant)
            }
        }
    }
}
