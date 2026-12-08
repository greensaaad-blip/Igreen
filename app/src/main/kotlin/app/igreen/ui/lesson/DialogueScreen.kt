package app.igreen.ui.lesson

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Button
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
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import app.igreen.core.match.Verdict
import app.igreen.ui.common.TurnPractice
import app.igreen.ui.common.container
import app.igreen.ui.common.learner
import kotlinx.coroutines.launch

/** Role play: the app speaks as the supplier, the learner answers each turn. */
@Composable
fun DialogueScreen(number: Int, dialogueId: String, onBack: () -> Unit) {
    val c = container()
    val scope = rememberCoroutineScope()
    val level = remember(number) { c.content.level(number) }
    val dialogue = remember(dialogueId) { level.dialogues.first { it.id == dialogueId } }
    val who = learner()
    val saveKey = "${level.id}/$dialogueId"
    var index by rememberSaveable { mutableIntStateOf(c.prefs.dialogueIndex(saveKey)) }
    var good by remember(index) { mutableStateOf(false) }
    var allGood by rememberSaveable { mutableStateOf(c.prefs.dialogueAllGood(saveKey)) }

    Column(Modifier.fillMaxSize().padding(16.dp).verticalScroll(rememberScrollState()), verticalArrangement = Arrangement.spacedBy(12.dp)) {
        Text(dialogue.titleAr, fontSize = 22.sp)
        if (index >= dialogue.turns.size) {
            Text(if (allGood) "أحسنت! أكملت المحادثة." else "أكملت المحادثة. أعدها لتتقنها أكثر.", fontSize = 20.sp)
            if (dialogue.long && allGood) Text("اجتزت هذا المستوى.", color = MaterialTheme.colorScheme.primary)
            Button(onClick = { c.prefs.saveDialogue(saveKey, 0, true); onBack() }) { Text("رجوع") }
            return@Column
        }
        Text("المورد يقول (${index + 1} من ${dialogue.turns.size}):", color = MaterialTheme.colorScheme.onSurfaceVariant)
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
        if (good) Button(onClick = { next(true) }) { Text("التالي") }
        else TextButton(onClick = { next(false) }) { Text("تخطَّ هذه الجملة") }
    }
}
