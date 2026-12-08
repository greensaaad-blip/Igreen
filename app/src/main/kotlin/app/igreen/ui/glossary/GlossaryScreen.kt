package app.igreen.ui.glossary

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.outlined.MenuBook
import androidx.compose.material.icons.outlined.Search
import androidx.compose.material.icons.outlined.SearchOff
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Icon
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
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
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import app.igreen.speech.ModelState
import app.igreen.ui.common.EmptyState
import app.igreen.ui.common.En
import app.igreen.ui.common.Panel
import app.igreen.ui.common.PlayButton
import app.igreen.ui.common.Pill
import app.igreen.ui.common.ScreenHeader
import app.igreen.ui.common.container
import app.igreen.ui.common.learner
import app.igreen.ui.theme.Brand
import app.igreen.ui.theme.situationLook
import kotlinx.coroutines.launch

@Composable
fun GlossaryScreen() {
    val c = container()
    val scope = rememberCoroutineScope()
    val ready = c.models.state.collectAsState().value == ModelState.Ready
    val speed = learner().speed
    /** each term with the number of the situation it belongs to */
    val all = remember { (1..c.content.levelCount()).flatMap { n -> c.content.level(n).terms.map { n to it } } }
    var q by remember { mutableStateOf("") }
    var playing by remember { mutableStateOf<String?>(null) }
    val shown = remember(q) {
        val s = q.trim().lowercase()
        if (s.isEmpty()) all else all.filter { (_, t) -> s in t.en.lowercase() || s in t.ar }
    }

    LazyColumn(Modifier.fillMaxSize(), contentPadding = PaddingValues(16.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
        item { ScreenHeader("القاموس الفني", "${all.size} مصطلح من مجال المبيدات والتجارة", Icons.AutoMirrored.Outlined.MenuBook, Brand.Sky) }
        item {
            OutlinedTextField(q, { q = it }, Modifier.fillMaxWidth(), singleLine = true,
                shape = RoundedCornerShape(16.dp),
                leadingIcon = { Icon(Icons.Outlined.Search, null) },
                colors = OutlinedTextFieldDefaults.colors(unfocusedContainerColor = Color.White, focusedContainerColor = Color.White),
                placeholder = { Text("ابحث بالعربي أو بالإنجليزي") })
        }
        if (shown.isEmpty()) item {
            EmptyState(Icons.Outlined.SearchOff, "لا توجد نتائج", "جرب كلمة أخرى.", Brand.Muted, Color(0xFFEDEBE4), confetti = false)
        }
        items(shown, key = { (n, t) -> "$n/${t.id}/${t.en}" }) { (n, t) ->
            val look = situationLook(n)
            Panel {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Column(Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(4.dp)) {
                        En(t.en, 20, color = look.color, bold = true)
                        Text(t.ar, style = MaterialTheme.typography.titleMedium)
                    }
                    PlayButton(enabled = ready, busy = playing == t.en) {
                        scope.launch { playing = t.en; runCatching { c.speaker.say(t.en, speed) }; playing = null }
                    }
                }
                En(t.example, 15, color = Brand.Ink)
                Text(t.exampleAr, fontSize = 13.sp, color = Brand.Muted)
                Pill("الموقف $n", look.color, look.soft, look.icon)
            }
        }
    }
}
