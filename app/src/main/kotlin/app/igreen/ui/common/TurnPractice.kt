package app.igreen.ui.common

import android.Manifest
import android.content.pm.PackageManager
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.Assignment
import androidx.compose.material.icons.outlined.Keyboard
import androidx.compose.material.icons.outlined.Lightbulb
import androidx.compose.material.icons.outlined.WarningAmber
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalLayoutDirection
import androidx.compose.ui.unit.LayoutDirection
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.core.content.ContextCompat
import app.igreen.core.content.Turn
import app.igreen.core.match.AnswerMatcher
import app.igreen.core.match.Hotwords
import app.igreen.core.match.MatchResult
import app.igreen.core.match.Verdict
import app.igreen.core.progress.Gate
import app.igreen.speech.ModelState
import app.igreen.ui.theme.Brand
import kotlinx.coroutines.launch

/**
 * One turn as a short chat: the supplier's bubble, the Arabic task, hints, a big microphone,
 * then the learner's bubble and a coloured verdict. Failed attempts are stored so the typing
 * fallback survives restarts.
 */
@OptIn(ExperimentalLayoutApi::class)
@Composable
fun TurnPractice(
    turnKey: String,
    turn: Turn,
    hints: List<String>,
    speed: Float,
    showSupplierText: Boolean = true,
    autoPlay: Boolean = true,
    onVerdict: (Verdict) -> Unit,
) {
    val c = container()
    val scope = rememberCoroutineScope()
    val context = LocalContext.current
    val ready = c.models.state.collectAsState().value == ModelState.Ready
    var micAllowed by remember {
        mutableStateOf(ContextCompat.checkSelfPermission(context, Manifest.permission.RECORD_AUDIO) == PackageManager.PERMISSION_GRANTED)
    }
    var micDenied by remember { mutableStateOf(false) }
    var busy by remember(turnKey) { mutableStateOf(false) }
    var listening by remember(turnKey) { mutableStateOf(false) }
    var heard by remember(turnKey) { mutableStateOf("") }
    var result by remember(turnKey) { mutableStateOf<MatchResult?>(null) }
    var failed by remember(turnKey) { mutableIntStateOf(0) }
    var problem by remember(turnKey) { mutableStateOf<String?>(null) }

    fun play() = scope.launch {
        if (!ready) return@launch
        busy = true
        problem = null
        runCatching { c.speaker.say(turn.supplier, speed) }
            .onFailure { problem = "تعذر تشغيل الصوت: " + (it.message ?: it.javaClass.simpleName) }
        busy = false
    }

    fun judge(text: String) = scope.launch {
        heard = text
        val r = AnswerMatcher.match(text, turn)
        result = r
        failed = c.progress.recordAttempt(turnKey, r.verdict)
        if (r.verdict == Verdict.GOOD) c.progress.resetAttempts(turnKey)
        onVerdict(r.verdict)
    }

    fun listen() = scope.launch {
        listening = true
        problem = null
        val heardText = runCatching { c.listener.listenOnce(hotwords = Hotwords.of(turn)) }
        listening = false
        heardText.onSuccess { judge(it) }
            .onFailure { problem = "تعذر الاستماع: " + (it.message ?: it.javaClass.simpleName) }
    }

    val permission = rememberLauncherForActivityResult(ActivityResultContracts.RequestPermission()) { ok ->
        micAllowed = ok
        micDenied = !ok
        if (ok) listen()
    }

    LaunchedEffect(turnKey) { failed = c.progress.failedAttempts(turnKey) }
    LaunchedEffect(turnKey, ready) { if (autoPlay && ready) play() }

    Column(verticalArrangement = Arrangement.spacedBy(14.dp)) {
        SupplierBubble(if (showSupplierText) turn.supplier else null, playing = busy, canPlay = ready && !listening) { play() }

        Surface(color = Brand.SunSoft, shape = MaterialTheme.shapes.medium, modifier = Modifier.fillMaxWidth()) {
            Row(Modifier.padding(14.dp), verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                Icon(Icons.Outlined.Assignment, null, tint = Brand.Close, modifier = Modifier.size(24.dp))
                Column {
                    Text("المطلوب منك", fontSize = 12.sp, color = Brand.Close)
                    Text(turn.cueAr, style = MaterialTheme.typography.titleMedium, color = Brand.Ink)
                }
            }
        }

        if (hints.isNotEmpty()) {
            Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                Icon(Icons.Outlined.Lightbulb, null, tint = Brand.Sun, modifier = Modifier.size(18.dp))
                Text("كلمات تساعدك", fontSize = 13.sp, color = Brand.Muted)
            }
            CompositionLocalProvider(LocalLayoutDirection provides LayoutDirection.Ltr) {
                FlowRow(horizontalArrangement = Arrangement.spacedBy(8.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    hints.forEach { h ->
                        Surface(color = Brand.Mint, shape = MaterialTheme.shapes.small) {
                            Text(h, Modifier.padding(horizontal = 12.dp, vertical = 6.dp), fontSize = 15.sp, color = Brand.Forest)
                        }
                    }
                }
            }
        }

        val canSpeak = ready && !micDenied
        if (canSpeak) {
            MicButton("اضغط وتكلم", listening, enabled = !busy) {
                if (micAllowed) listen() else permission.launch(Manifest.permission.RECORD_AUDIO)
            }
        }
        if (!canSpeak || Gate.offerTyping(failed)) {
            if (micDenied) Text("يمكنك السماح بالميكروفون من إعدادات الهاتف.", fontSize = 13.sp, color = Brand.Muted)
            Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                Icon(Icons.Outlined.Keyboard, null, tint = Brand.Muted, modifier = Modifier.size(18.dp))
                Text(if (canSpeak) "أو اكتب إجابتك:" else "اكتب إجابتك:", fontSize = 14.sp, color = Brand.Muted)
            }
            TypeAnswer { judge(it) }
        }

        problem?.let {
            Surface(color = Brand.BadSoft, shape = MaterialTheme.shapes.medium, modifier = Modifier.fillMaxWidth()) {
                Row(Modifier.padding(12.dp), horizontalArrangement = Arrangement.spacedBy(8.dp), verticalAlignment = Alignment.CenterVertically) {
                    Icon(Icons.Outlined.WarningAmber, null, tint = Brand.Bad)
                    Text(it, fontSize = 14.sp, color = Brand.Bad)
                }
            }
        }
        result?.let { r ->
            if (heard.isNotBlank()) LearnerBubble(heard, r.verdict)
            VerdictView(r, turn.accepted.first(), r.missingGroups.map { turn.keywords[it].first() })
        }
    }
}
