package app.igreen.ui.settings

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.CloudDownload
import androidx.compose.material.icons.outlined.LockOpen
import androidx.compose.material.icons.outlined.Quiz
import androidx.compose.material.icons.outlined.Settings
import androidx.compose.material.icons.outlined.Speed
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
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import app.igreen.core.progress.Gate
import app.igreen.ui.common.IconBadge
import app.igreen.ui.common.Panel
import app.igreen.ui.common.ScreenHeader
import app.igreen.ui.common.container
import app.igreen.ui.common.learner
import app.igreen.ui.theme.Brand
import kotlinx.coroutines.launch

@OptIn(ExperimentalLayoutApi::class)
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

    Column(Modifier.fillMaxSize().verticalScroll(rememberScrollState()).padding(16.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
        ScreenHeader("الإعدادات", null, Icons.Outlined.Settings, Brand.Forest)
        Section(Icons.Outlined.Speed, "سرعة صوت المورد", Brand.Sky, Color(0xFFDDEBF8)) {
            FlowRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                listOf(0f to "حسب مستواي", 0.8f to "بطيء", 0.9f to "متوسط", 1.0f to "عادي").forEach { (v, label) ->
                    FilterChip(selected = speed == v, onClick = { c.prefs.setSpeed(v) }, label = { Text(label) })
                }
            }
        }
        Section(Icons.Outlined.Quiz, "اختبار تحديد المستوى", Brand.Leaf, Brand.Mint) {
            OutlinedButton(onClick = onRedoPlacement) { Text("أعد الاختبار") }
        }
        Section(Icons.Outlined.LockOpen, "فتح الموقف التالي يدوياً", Brand.Close, Brand.SunSoft) {
            Text("استخدمه فقط إذا كان البرنامج لا يفهم نطقك وأنت متأكد من إجابتك.", color = Brand.Muted, fontSize = 14.sp)
            OutlinedButton(onClick = { confirm = true }, enabled = highestOpen < available) { Text("افتح الموقف ${highestOpen + 1}") }
        }
        Section(Icons.Outlined.CloudDownload, "ملفات الصوت", Color(0xFF7B5CC4), Color(0xFFEAE3F8)) {
            OutlinedButton(onClick = onSetup) { Text("تنزيل أو إصلاح ملفات الصوت") }
        }
    }
    if (confirm) {
        AlertDialog(
            onDismissRequest = { confirm = false },
            title = { Text("فتح الموقف ${highestOpen + 1}") },
            text = { Text("سيُفتح الموقف التالي دون اجتياز المحادثة الطويلة. هل أنت متأكد؟") },
            confirmButton = { Button(onClick = { scope.launch { c.progress.manualUnlock(highestOpen) }; confirm = false }) { Text("نعم، افتحه") } },
            dismissButton = { TextButton(onClick = { confirm = false }) { Text("إلغاء") } },
        )
    }
}

@Composable
private fun Section(icon: ImageVector, title: String, color: Color, soft: Color, content: @Composable () -> Unit) {
    Panel {
        Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(12.dp)) {
            IconBadge(icon, color, soft, 42.dp)
            Text(title, style = MaterialTheme.typography.titleMedium)
        }
        Column(Modifier.padding(start = 54.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) { content() }
    }
}
