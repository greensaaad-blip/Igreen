package app.igreen.ui.common

import android.Manifest
import android.content.pm.PackageManager
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.core.content.ContextCompat
import app.igreen.core.content.Turn
import app.igreen.core.match.AnswerMatcher
import app.igreen.core.match.MatchResult
import app.igreen.core.match.Verdict
import app.igreen.core.progress.Gate
import app.igreen.speech.ModelState
import kotlinx.coroutines.launch

/**
 * One turn: play the line, show the Arabic cue and hints, take a spoken (or typed) answer,
 * and report the verdict. Failed attempts are stored so the typing fallback survives restarts.
 */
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
        val heardText = runCatching { c.listener.listenOnce() }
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

    Panel {
        if (showSupplierText) En(turn.supplier, 20)
        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            PlayButton(enabled = ready && !listening, busy = busy) { play() }
        }
        Text(turn.cueAr, fontSize = 18.sp, color = MaterialTheme.colorScheme.primary)
        if (hints.isNotEmpty()) {
            Column(verticalArrangement = Arrangement.spacedBy(2.dp)) {
                Text("تلميح:", fontSize = 13.sp, color = MaterialTheme.colorScheme.onSurfaceVariant)
                hints.forEach { En(it, 15) }
            }
        }
        val canSpeak = ready && !micDenied
        if (canSpeak) {
            MicButton("تكلم", listening, enabled = !busy) { if (micAllowed) listen() else permission.launch(Manifest.permission.RECORD_AUDIO) }
        }
        if (!canSpeak || Gate.offerTyping(failed)) {
            if (micDenied) Text("يمكنك السماح بالميكروفون من الإعدادات.", fontSize = 13.sp, color = MaterialTheme.colorScheme.onSurfaceVariant)
            if (canSpeak) Text("اكتب بدلاً من الكلام:", fontSize = 14.sp)
            TypeAnswer { judge(it) }
        }
        problem?.let { Text(it, fontSize = 14.sp, color = MaterialTheme.colorScheme.error) }
        result?.let { r -> VerdictView(heard, r, turn.accepted.first(), r.missingGroups.map { turn.keywords[it].first() }) }
    }
}
