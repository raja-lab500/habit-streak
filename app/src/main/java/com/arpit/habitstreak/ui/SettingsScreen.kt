package com.arpit.habitstreak.ui

import android.content.Context
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.material3.Button
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.unit.dp
import com.arpit.habitstreak.BuildConfig
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import java.time.LocalDate

@Composable
fun SettingsScreen(vm: HabitViewModel) {
    val context = LocalContext.current
    val scope = rememberCoroutineScope()
    val host = remember { SnackbarHostState() }
    var confirmReset by remember { mutableStateOf(false) }

    val exportLauncher = rememberLauncherForActivityResult(
        ActivityResultContracts.CreateDocument("application/json"),
    ) { uri ->
        if (uri != null) {
            scope.launch {
                val json = vm.exportJson()
                val ok = withContext(Dispatchers.IO) {
                    runCatching {
                        context.contentResolver.openOutputStream(uri)!!.bufferedWriter().use { it.write(json) }
                    }.isSuccess
                }
                host.showSnackbar(if (ok) "Backup saved." else "Could not save the backup.")
            }
        }
    }

    val importLauncher = rememberLauncherForActivityResult(
        ActivityResultContracts.OpenDocument(),
    ) { uri ->
        if (uri != null) {
            scope.launch {
                val text = withContext(Dispatchers.IO) { readText(context, uri) }
                if (text == null) {
                    host.showSnackbar("Could not read that file.")
                } else {
                    vm.importJson(text) { msg -> scope.launch { host.showSnackbar(msg) } }
                }
            }
        }
    }

    Box(modifier = Modifier.fillMaxSize()) {
        LazyColumn(
            contentPadding = PaddingValues(horizontal = 20.dp, vertical = 16.dp),
            verticalArrangement = Arrangement.spacedBy(14.dp),
            modifier = Modifier.fillMaxSize(),
        ) {
            item { Text("Settings", style = MaterialTheme.typography.headlineMedium) }
            item {
                SoftCard {
                    Text("Backup", style = MaterialTheme.typography.titleMedium)
                    Text(
                        "Save everything to a file you keep, or restore from one. Nothing is sent online.",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                        modifier = Modifier.padding(top = 4.dp, bottom = 12.dp),
                    )
                    Button(
                        onClick = { exportLauncher.launch("habit-streak-backup-${LocalDate.now()}.json") },
                        modifier = Modifier.fillMaxWidth(),
                    ) { Text("Export backup") }
                    OutlinedButton(
                        onClick = {
                            importLauncher.launch(arrayOf("application/json", "text/plain", "*/*"))
                        },
                        modifier = Modifier.fillMaxWidth().padding(top = 8.dp),
                    ) { Text("Import backup") }
                }
            }
            item {
                SoftCard {
                    Text("Reset data", style = MaterialTheme.typography.titleMedium)
                    Text(
                        "Removes all habits and check-ins, and cancels every reminder.",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                        modifier = Modifier.padding(top = 4.dp, bottom = 12.dp),
                    )
                    OutlinedButton(
                        onClick = { confirmReset = true },
                        modifier = Modifier.fillMaxWidth(),
                    ) { Text("Reset all data") }
                }
            }
            item {
                SoftCard {
                    Text("About", style = MaterialTheme.typography.titleMedium)
                    Text(
                        "Habit Streak ${BuildConfig.VERSION_NAME} (build ${BuildConfig.VERSION_CODE})",
                        style = MaterialTheme.typography.bodyMedium,
                        modifier = Modifier.padding(top = 4.dp),
                    )
                    Text(
                        "Works fully offline. Your habits stay on this phone.",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                        modifier = Modifier.padding(top = 4.dp),
                    )
                }
            }
        }
        SnackbarHost(
            hostState = host,
            modifier = Modifier.align(Alignment.BottomCenter).padding(16.dp),
        )
    }

    if (confirmReset) {
        ConfirmDialog(
            title = "Reset all data?",
            text = "All habits, check-ins and reminders will be deleted. Export a backup first if you want to keep them.",
            confirmLabel = "Reset",
            onConfirm = {
                confirmReset = false
                vm.resetAll { scope.launch { host.showSnackbar("All data was reset.") } }
            },
            onDismiss = { confirmReset = false },
        )
    }
}

private fun readText(context: Context, uri: android.net.Uri): String? = runCatching {
    context.contentResolver.openInputStream(uri)!!.bufferedReader().use { it.readText() }
}.getOrNull()
