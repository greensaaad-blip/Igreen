package app.igreen.ui.common

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.Mic
import androidx.compose.material.icons.outlined.VolumeUp
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.FilledTonalButton
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalLayoutDirection
import androidx.compose.ui.text.style.TextDirection
import androidx.compose.ui.unit.LayoutDirection
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.runtime.CompositionLocalProvider
import app.igreen.AppContainer
import app.igreen.IgreenApp
import app.igreen.core.match.MatchResult
import app.igreen.core.match.Verdict

@Composable
fun container(): AppContainer = (LocalContext.current.applicationContext as IgreenApp).container

/** English text, always left to right. */
@Composable
fun En(text: String, size: Int = 20, modifier: Modifier = Modifier) {
    CompositionLocalProvider(LocalLayoutDirection provides LayoutDirection.Ltr) {
        Text(
            text,
            modifier = modifier.fillMaxWidth(),
            fontSize = size.sp,
            style = MaterialTheme.typography.bodyLarge.copy(textDirection = TextDirection.Ltr),
        )
    }
}

@Composable
fun Panel(modifier: Modifier = Modifier, content: @Composable () -> Unit) {
    Card(
        modifier = modifier.fillMaxWidth(),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
        border = androidx.compose.foundation.BorderStroke(1.dp, MaterialTheme.colorScheme.outline),
    ) { Column(Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) { content() } }
}

@Composable
fun PlayButton(enabled: Boolean, busy: Boolean, onClick: () -> Unit) {
    FilledTonalButton(onClick = onClick, enabled = enabled && !busy) {
        Icon(Icons.Outlined.VolumeUp, null)
        Spacer(Modifier.width(6.dp))
        Text("استمع")
    }
}

@Composable
fun MicButton(label: String, listening: Boolean, enabled: Boolean = true, onClick: () -> Unit) {
    Button(onClick = onClick, enabled = enabled && !listening) {
        if (listening) CircularProgressIndicator(Modifier.padding(end = 6.dp).width(18.dp), strokeWidth = 2.dp)
        else Icon(Icons.Outlined.Mic, null)
        Spacer(Modifier.width(6.dp))
        Text(if (listening) "أستمع إليك..." else label)
    }
}

/** Text field shown instead of (or after) speaking. */
@Composable
fun TypeAnswer(onSubmit: (String) -> Unit) {
    var text by remember { mutableStateOf("") }
    CompositionLocalProvider(LocalLayoutDirection provides LayoutDirection.Ltr) {
        Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            OutlinedTextField(text, { text = it }, Modifier.weight(1f), singleLine = true, placeholder = { Text("Type your answer") })
            Button(onClick = { onSubmit(text); text = "" }, enabled = text.isNotBlank()) { Text("تحقق") }
        }
    }
}

private val Good = Color(0xFF1F7A45)
private val Close = Color(0xFFB06D00)
private val Bad = Color(0xFFB42318)

/** Shows what was heard and the verdict in plain words. */
@Composable
fun VerdictView(heard: String, result: MatchResult, expectedHint: String?, missingWords: List<String> = emptyList()) {
    Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
        if (heard.isNotBlank()) {
            Text("ما فهمته منك:", color = MaterialTheme.colorScheme.onSurfaceVariant, fontSize = 13.sp)
            En(heard, 16)
        }
        val (msg, color) = when (result.verdict) {
            Verdict.GOOD -> "ممتاز، كلامك مفهوم." to Good
            Verdict.CLOSE -> "قريب جداً، ينقصه جزء." to Close
            Verdict.WRONG -> "لم يصل المعنى، جرب مرة أخرى." to Bad
            Verdict.EMPTY -> "لم أسمعك جيداً، حاول مرة أخرى." to Bad
        }
        Text(msg, color = color, fontSize = 16.sp)
        if (result.verdict == Verdict.CLOSE && missingWords.isNotEmpty()) {
            Text("ينقصك أن تقول:", color = MaterialTheme.colorScheme.onSurfaceVariant, fontSize = 13.sp)
            En(missingWords.joinToString("  ·  "), 16)
        }
        if (expectedHint != null && (result.verdict == Verdict.WRONG || result.verdict == Verdict.CLOSE)) {
            Text("يمكنك أن تقول:", color = MaterialTheme.colorScheme.onSurfaceVariant, fontSize = 13.sp)
            En(expectedHint, 16)
        }
    }
}
