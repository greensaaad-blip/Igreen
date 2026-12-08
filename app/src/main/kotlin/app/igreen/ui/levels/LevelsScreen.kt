package app.igreen.ui.levels

import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.Lock
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import app.igreen.core.progress.Gate
import app.igreen.ui.common.LevelTitles
import app.igreen.ui.common.Panel
import app.igreen.ui.common.container
import app.igreen.ui.common.learner

@Composable
fun LevelsScreen(onOpen: (Int) -> Unit) {
    val c = container()
    val states by c.progress.levelStates().collectAsState(initial = emptyList())
    val skip = learner().skipBasics
    val available = c.content.levelCount()

    LazyColumn(Modifier.fillMaxSize().padding(16.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
        item { Text("المواقف", fontSize = 24.sp, modifier = Modifier.padding(bottom = 4.dp)) }
        itemsIndexed(LevelTitles) { i, title ->
            val n = i + 1
            val hasContent = n <= available
            val open = hasContent && Gate.isUnlocked(n, states, skip)
            val passed = states.firstOrNull { it.number == n }?.longDialoguePassed == true
            Panel(Modifier.clickable(enabled = open) { onOpen(n) }) {
                Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                    Column(Modifier.weight(1f)) {
                        Text("المستوى $n", fontSize = 13.sp, color = MaterialTheme.colorScheme.onSurfaceVariant)
                        Text(title, fontSize = 18.sp)
                        when {
                            !hasContent -> Text("قريباً", fontSize = 13.sp, color = MaterialTheme.colorScheme.onSurfaceVariant)
                            !open -> Text("أكمل المحادثة الطويلة في المستوى السابق", fontSize = 13.sp, color = MaterialTheme.colorScheme.onSurfaceVariant)
                            passed -> Text("مكتمل", fontSize = 13.sp, color = MaterialTheme.colorScheme.primary)
                        }
                    }
                    if (!open) Icon(Icons.Outlined.Lock, null, tint = MaterialTheme.colorScheme.onSurfaceVariant)
                }
            }
        }
    }
}
