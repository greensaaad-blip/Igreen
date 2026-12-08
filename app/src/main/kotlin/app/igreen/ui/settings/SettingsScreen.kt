package app.igreen.ui.settings

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.FilterChip
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import app.igreen.core.progress.Gate
import app.igreen.ui.common.Panel
import app.igreen.ui.common.container
import app.igreen.ui.common.learner
import kotlinx.coroutines.launch

@Composable
fun SettingsScreen(onRedoPlacement: () -> Unit, onSetup: () -> Unit) {
    val c = container()
    val scope = rememberCoroutineScope()
    val speed by c.prefs.speed.collectAsState()
    val states by c.progress.levelStates().collectAsState(initial = emptyList())
    val who = learner()
    val available = c.content.levelCount()
    val highestOpen = (1..available).last { Gate.isUnlocked(it, states, who.skipBasics) }
    var confirm by remember { mutableStateOf(false) }

    Column(Modifier.fillMaxSize().padding(16.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
        Text("الإعدادات", fontSize = 24.sp)
        Panel {
            Text("سرعة صوت المورد", fontSize = 18.sp)
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                listOf(0f to "حسب مستواي", 0.8f to "بطيء", 0.9f to "متوسط", 1.0f to "عادي").forEach { (v, label) ->
                    FilterChip(selected = speed == v, onClick = { c.prefs.setSpeed(v) }, label = { Text(label) })
                }
            }
        }
        Panel {
            Text("اختبار تحديد المستوى", fontSize = 18.sp)
            OutlinedButton(onClick = onRedoPlacement) { Text("أعد الاختبار") }
        }
        Panel {
            Text("فتح المستوى التالي يدوياً", fontSize = 18.sp)
            Text("استخدمه فقط إذا كان البرنامج لا يفهم نطقك وأنت متأكد من إجابتك.",
                color = MaterialTheme.colorScheme.onSurfaceVariant, fontSize = 14.sp)
            OutlinedButton(onClick = { confirm = true }, enabled = highestOpen < available) {
                Text("افتح المستوى ${highestOpen + 1}")
            }
        }
        Panel {
            Text("ملفات الصوت", fontSize = 18.sp)
            OutlinedButton(onClick = onSetup) { Text("تنزيل أو إصلاح ملفات الصوت") }
        }
    }
    if (confirm) {
        AlertDialog(
            onDismissRequest = { confirm = false },
            title = { Text("فتح المستوى ${highestOpen + 1}") },
            text = { Text("سيُفتح المستوى التالي دون اجتياز المحادثة الطويلة. هل أنت متأكد؟") },
            confirmButton = { Button(onClick = { scope.launch { c.progress.manualUnlock(highestOpen) }; confirm = false }) { Text("نعم، افتحه") } },
            dismissButton = { TextButton(onClick = { confirm = false }) { Text("إلغاء") } },
        )
    }
}
