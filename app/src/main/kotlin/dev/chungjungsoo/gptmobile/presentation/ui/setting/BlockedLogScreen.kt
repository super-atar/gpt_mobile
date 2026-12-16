package dev.chungjungsoo.gptmobile.presentation.ui.setting

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material3.Card
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.TopAppBar
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import dev.chungjungsoo.gptmobile.data.safety.BlockedEntry
import dev.chungjungsoo.gptmobile.data.safety.BlockedKind
import dev.chungjungsoo.gptmobile.data.safety.BlockedLog
import java.text.DateFormat
import java.util.Date

/**
 * Screen that lists what the content filter blocked (newest first).
 * Only the user's question is shown; the blocked reply is never stored.
 */
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun BlockedLogScreen(
    modifier: Modifier = Modifier,
    onNavigationClick: () -> Unit
) {
    val entries by BlockedLog.entries.collectAsStateWithLifecycle()

    Scaffold(
        modifier = modifier,
        topBar = {
            TopAppBar(
                title = { Text(text = "מה נחסם") },
                navigationIcon = {
                    IconButton(onClick = onNavigationClick) {
                        Icon(
                            imageVector = Icons.AutoMirrored.Filled.ArrowBack,
                            contentDescription = "חזרה"
                        )
                    }
                },
                actions = {
                    // "Clear" is only useful when there is something to clear.
                    if (entries.isNotEmpty()) {
                        TextButton(onClick = { BlockedLog.clear() }) {
                            Text(text = "נקה")
                        }
                    }
                }
            )
        }
    ) { innerPadding ->
        if (entries.isEmpty()) {
            Box(
                modifier = Modifier
                    .padding(innerPadding)
                    .fillMaxSize(),
                contentAlignment = Alignment.Center
            ) {
                Text(
                    text = "עדיין לא נחסם שום דבר.",
                    style = MaterialTheme.typography.bodyLarge,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
        } else {
            LazyColumn(
                modifier = Modifier
                    .padding(innerPadding)
                    .fillMaxSize(),
                contentPadding = androidx.compose.foundation.layout.PaddingValues(16.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                items(entries) { entry -> BlockedEntryCard(entry) }
            }
        }
    }
}

@Composable
private fun BlockedEntryCard(entry: BlockedEntry) {
    Card(modifier = Modifier.fillMaxWidth()) {
        Column(modifier = Modifier.padding(16.dp)) {
            Text(
                text = kindLabel(entry.kind),
                style = MaterialTheme.typography.titleSmall,
                color = MaterialTheme.colorScheme.primary
            )
            Text(
                text = DateFormat.getDateTimeInstance(DateFormat.SHORT, DateFormat.SHORT).format(Date(entry.timeMillis)),
                style = MaterialTheme.typography.labelMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                modifier = Modifier.padding(top = 2.dp)
            )
            if (entry.question.isNotBlank()) {
                Text(
                    text = entry.question,
                    style = MaterialTheme.typography.bodyMedium,
                    modifier = Modifier.padding(top = 8.dp)
                )
            }
        }
    }
}

/** Hebrew label that explains why the item was blocked. */
private fun kindLabel(kind: BlockedKind): String = when (kind) {
    BlockedKind.INPUT -> "ההודעה נחסמה (מילה אסורה)"
    BlockedKind.REPLY -> "התשובה של ה-AI נחסמה"
    BlockedKind.CHECK_FAILED -> "התשובה לא הוצגה (הבדיקה לא הצליחה)"
}
