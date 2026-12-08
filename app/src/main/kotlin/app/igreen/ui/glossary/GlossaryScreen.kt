package app.igreen.ui.glossary

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.VolumeUp
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import app.igreen.speech.ModelState
import app.igreen.ui.common.En
import app.igreen.ui.common.Panel
import app.igreen.ui.common.container
import app.igreen.ui.common.learner
import kotlinx.coroutines.launch

@Composable
fun GlossaryScreen() {
    val c = container()
    val scope = rememberCoroutineScope()
    val ready = c.models.state.collectAsState().value == ModelState.Ready
    val speed = learner().speed
    val all = remember { (1..c.content.levelCount()).flatMap { c.content.level(it).terms } }
    var q by remember { mutableStateOf("") }
    val shown = remember(q) {
        val s = q.trim().lowercase()
        if (s.isEmpty()) all else all.filter { s in it.en.lowercase() || s in it.ar }
    }

    Column(Modifier.fillMaxSize().padding(16.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
        Text("القاموس الفني", fontSize = 24.sp)
        OutlinedTextField(q, { q = it }, Modifier.fillMaxWidth(), singleLine = true, placeholder = { Text("ابحث بالعربي أو بالإنجليزي") })
        LazyColumn(verticalArrangement = Arrangement.spacedBy(8.dp)) {
            items(shown, key = { it.id + it.en }) { t ->
                Panel {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Column(Modifier.weight(1f)) {
                            En(t.en, 19)
                            Text(t.ar, fontSize = 16.sp)
                            En(t.example, 14)
                            Text(t.exampleAr, fontSize = 13.sp, color = MaterialTheme.colorScheme.onSurfaceVariant)
                        }
                        IconButton(enabled = ready, onClick = { scope.launch { runCatching { c.speaker.say(t.en, speed) } } }) {
                            Icon(Icons.Outlined.VolumeUp, "استمع")
                        }
                    }
                }
            }
        }
    }
}
