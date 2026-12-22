package io.github.mbaliga.clavis.ui.components

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import io.github.mbaliga.clavis.core.Copy
import io.github.mbaliga.clavis.store.ClavisStore
import io.github.mbaliga.clavis.store.UiState
import io.github.mbaliga.clavis.ui.nav.LocalCompact
import io.github.mbaliga.clavis.ui.theme.ClavisTheme
import kotlinx.coroutines.launch

/**
 * Shown on the first screen and in Settings while a previous record that could not be read is set
 * aside: what happened, and what can be done about it. Stays until it is dismissed or read after all.
 */
@OptIn(ExperimentalLayoutApi::class)
@Composable
fun UnreadableRecordCard(store: ClavisStore, ui: UiState, modifier: Modifier = Modifier) {
    val path = ui.unreadableCopy ?: return
    val p = ClavisTheme.palette
    val t = ClavisTheme.type
    val scope = rememberCoroutineScope()
    SoftCard(modifier.tagged("unreadable-record")) {
        Eyebrow(Copy.UNREADABLE_EYEBROW)
        Text(Copy.UNREADABLE_COPY, style = t.body, color = p.ink)
        // a path in an app's private storage means nothing on a phone; on a computer the file can be opened
        if (!LocalCompact.current) Text(path, style = t.tiny, color = p.ink3, modifier = Modifier.padding(top = 6.dp))
        FlowRow(Modifier.padding(top = 10.dp), horizontalArrangement = Arrangement.spacedBy(8.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
            QuietButton(Copy.UNREADABLE_RETRY, onClick = store::retryUnreadableCopy, testTag = "unreadable-retry")
            if (store.services.backup != null) QuietButton(Copy.UNREADABLE_SAVE, onClick = { scope.launch { store.saveUnreadableCopy() } }, testTag = "unreadable-save")
            LinkButton(Copy.DISMISS, onClick = store::dismissUnreadableCopy, testTag = "unreadable-dismiss")
        }
    }
}
