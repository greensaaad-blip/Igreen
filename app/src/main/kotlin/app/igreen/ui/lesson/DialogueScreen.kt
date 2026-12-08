package app.igreen.ui.lesson

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.outlined.ArrowForward
import androidx.compose.material.icons.outlined.EmojiEvents
import androidx.compose.material.icons.outlined.Refresh
import androidx.compose.material.icons.outlined.SkipNext
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.unit.dp
import app.igreen.core.match.Verdict
import app.igreen.ui.common.EmptyState
import app.igreen.ui.common.ScreenHeader
import app.igreen.ui.common.TurnPractice
import app.igreen.ui.common.container
import app.igreen.ui.common.learner
import app.igreen.ui.theme.Brand
import app.igreen.ui.theme.situationLook
import kotlinx.coroutines.launch

/** Role play: the app speaks as the supplier, the learner answers each turn. */
@Composable
fun DialogueScreen(number: Int, dialogueId: String, onBack: () -> Unit) {
    val c = container()
    val scope = rememberCoroutineScope()
    val level = remember(number) { c.content.level(number) }
    val dialogue = remember(dialogueId) { level.dialogues.first { it.id == dialogueId } }
    val who = learner()
    val look = situationLook(number)
    val saveKey = "${level.id}/$dialogueId"
    var index by rememberSaveable { mutableIntStateOf(c.prefs.dialogueIndex(saveKey)) }
    var good by remember(index) { mutableStateOf(false) }
    var allGood by rememberSaveable { mutableStateOf(c.prefs.dialogueAllGood(saveKey)) }

    Column(Modifier.fillMaxSize().verticalScroll(rememberScrollState()).padding(16.dp), verticalArrangement = Arrangement.spacedBy(14.dp)) {
        ScreenHeader(dialogue.titleAr, "محادثة مع المورد", look.icon, look.color)
        if (index >= dialogue.turns.size) {
            EmptyState(
                Icons.Outlined.EmojiEvents,
                if (allGood) "أحسنت! أكملت المحادثة" else "أكملت المحادثة",
                when {
                    dialogue.long && allGood -> "اجتزت هذا الموقف وفُتح لك الموقف التالي."
                    allGood -> "ردودك كانت مفهومة كلها."
                    else -> "أعدها مرة أخرى لتتقنها أكثر."
                },
                Brand.Close, Brand.SunSoft, confetti = allGood,
            ) {
                Button(onClick = { c.prefs.saveDialogue(saveKey, 0, true); onBack() }) { Text("رجوع إلى الموقف") }
                if (!allGood) TextButton(onClick = { allGood = true; index = 0; c.prefs.saveDialogue(saveKey, 0, true) }) {
                    Icon(Icons.Outlined.Refresh, null); Text(" أعد المحادثة")
                }
            }
            return@Column
        }
        // one segment per turn: filled for passed turns, coloured for the current one
        Row(horizontalArrangement = Arrangement.spacedBy(4.dp)) {
            dialogue.turns.indices.forEach { i ->
                val col = when {
                    i < index -> look.color
                    i == index -> look.color.copy(alpha = 0.5f)
                    else -> look.color.copy(alpha = 0.15f)
                }
                Box(Modifier.weight(1f).height(6.dp).clip(CircleShape).background(col))
            }
        }
        val turn = dialogue.turns[index]
        TurnPractice(
            turnKey = "${level.id}/${dialogue.id}/$index",
            turn = turn,
            hints = who.tier.visibleHints(turn.hints),
            speed = who.speed,
        ) { v -> if (v == Verdict.GOOD) good = true }

        fun next(passed: Boolean) {
            if (!passed) allGood = false
            index++
            c.prefs.saveDialogue(saveKey, index, allGood)
            if (index >= dialogue.turns.size) scope.launch {
                if (allGood) {
                    c.progress.markItemDone(level.id, dialogue.id)
                    if (dialogue.long) c.progress.passLongDialogue(number)
                }
            }
        }
        if (good) Button(onClick = { next(true) }, modifier = Modifier.fillMaxWidth().height(52.dp),
            colors = ButtonDefaults.buttonColors(containerColor = Brand.Good)) {
            Text("الرد التالي"); Icon(Icons.AutoMirrored.Outlined.ArrowForward, null, Modifier.padding(start = 6.dp))
        }
        else TextButton(onClick = { next(false) }, modifier = Modifier.align(Alignment.CenterHorizontally)) {
            Icon(Icons.Outlined.SkipNext, null); Text(" تخطَّ هذا الرد")
        }
    }
}
