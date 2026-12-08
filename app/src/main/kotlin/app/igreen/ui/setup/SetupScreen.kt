package app.igreen.ui.setup

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Button
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import app.igreen.speech.ModelState
import app.igreen.speech.ModelStore
import app.igreen.ui.common.container
import kotlinx.coroutines.launch

@Composable
fun SetupScreen(onSkip: () -> Unit) {
    val c = container()
    val scope = rememberCoroutineScope()
    val state by c.models.state.collectAsState()
    LaunchedEffect(Unit) { if (state is ModelState.Missing) c.models.ensure() }
    val mb = ModelStore.TOTAL_BYTES / 1_000_000

    Column(
        Modifier.fillMaxSize().padding(24.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp, Alignment.CenterVertically),
    ) {
        Text("تجهيز البرنامج لأول مرة", fontSize = 24.sp)
        Text(
            "يحتاج البرنامج إلى تنزيل ملفات الصوت مرة واحدة فقط (حوالي $mb ميجابايت). بعدها يعمل دون إنترنت.",
            color = MaterialTheme.colorScheme.onSurfaceVariant,
        )
        when (val s = state) {
            is ModelState.Downloading -> {
                LinearProgressIndicator(progress = { s.percent / 100f }, modifier = Modifier.fillMaxWidth())
                Text("${s.percent}٪")
            }
            is ModelState.Failed -> {
                Text(s.messageAr, color = MaterialTheme.colorScheme.error)
                Button(onClick = { scope.launch { c.models.ensure() } }) { Text("إعادة المحاولة") }
            }
            ModelState.Missing -> LinearProgressIndicator(Modifier.fillMaxWidth())
            ModelState.Ready -> Text("تم التجهيز.")
        }
        TextButton(onClick = onSkip) { Text("تخطي الآن (الدروس بدون صوت)") }
    }
}
