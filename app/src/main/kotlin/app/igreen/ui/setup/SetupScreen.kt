package app.igreen.ui.setup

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
import androidx.compose.material.icons.outlined.CheckCircle
import androidx.compose.material.icons.outlined.CloudDownload
import androidx.compose.material.icons.outlined.WifiOff
import androidx.compose.material.icons.outlined.Lock
import androidx.compose.material3.Button
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import app.igreen.speech.ModelState
import app.igreen.speech.ModelStore
import app.igreen.ui.common.Bar
import app.igreen.ui.common.FieldScene
import app.igreen.ui.common.Panel
import app.igreen.ui.common.container
import app.igreen.ui.theme.Brand

@Composable
fun SetupScreen(onSkip: () -> Unit) {
    val c = container()
    val state by c.models.state.collectAsState()
    LaunchedEffect(Unit) { if (state !is ModelState.Ready) c.models.start() }
    val mb = ModelStore.TOTAL_BYTES / 1_000_000

    Column(Modifier.fillMaxSize().verticalScroll(rememberScrollState()).padding(16.dp), verticalArrangement = Arrangement.spacedBy(16.dp)) {
        Box(Modifier.fillMaxWidth().height(200.dp).clip(MaterialTheme.shapes.large)) {
            FieldScene(Modifier.fillMaxSize())
            Column(Modifier.align(Alignment.TopStart).padding(18.dp)) {
                Text("مرحباً بك في آي جرين", style = MaterialTheme.typography.headlineMedium, color = Brand.Forest)
                Text("إنجليزي التجارة مع الموردين، بالممارسة", color = Brand.Forest)
            }
        }
        Panel {
            Text("تجهيز البرنامج لأول مرة", style = MaterialTheme.typography.titleLarge)
            Point(Icons.Outlined.CloudDownload, "تنزيل ملفات الصوت مرة واحدة فقط، حوالي $mb ميجابايت.")
            Point(Icons.Outlined.WifiOff, "بعدها يعمل البرنامج كاملاً دون إنترنت.")
            Point(Icons.Outlined.Lock, "صوتك لا يخرج من هاتفك أبداً.")
            when (val s = state) {
                is ModelState.Downloading -> {
                    Bar(s.percent / 100f, Brand.Leaf, height = 12.dp)
                    Text("جاري التنزيل ${s.percent}٪", color = Brand.Leaf, style = MaterialTheme.typography.titleMedium)
                }
                is ModelState.Failed -> {
                    Text(s.messageAr, color = MaterialTheme.colorScheme.error)
                    Button(onClick = { c.models.start() }) { Text("إعادة المحاولة") }
                }
                ModelState.Missing -> Bar(0f, Brand.Leaf, height = 12.dp)
                ModelState.Ready -> Row(verticalAlignment = Alignment.CenterVertically) {
                    Icon(Icons.Outlined.CheckCircle, null, tint = Brand.Good); Text("  تم التجهيز.", color = Brand.Good)
                }
            }
        }
        TextButton(onClick = onSkip, modifier = Modifier.align(Alignment.CenterHorizontally)) { Text("تخطي الآن (الدروس بدون صوت)") }
    }
}

@Composable
private fun Point(icon: ImageVector, text: String) {
    Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(10.dp)) {
        Icon(icon, null, tint = Brand.Leaf, modifier = Modifier.size(22.dp))
        Text(text, fontSize = 15.sp)
    }
}
