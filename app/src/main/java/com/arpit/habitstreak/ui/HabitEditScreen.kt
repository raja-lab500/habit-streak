package com.arpit.habitstreak.ui

import android.Manifest
import android.os.Build
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilterChip
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.TimePicker
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.rememberTimePickerState
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.material.icons.Icons as AllIcons
import androidx.compose.material.icons.filled.ArrowBack
import androidx.compose.material3.TopAppBarDefaults
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.arpit.habitstreak.data.Habit
import com.arpit.habitstreak.data.scheduledDays
import com.arpit.habitstreak.domain.ReminderTime
import com.arpit.habitstreak.domain.Weekdays
import com.arpit.habitstreak.reminders.Reminders

private const val DEFAULT_REMINDER = 8 * 60

private fun Habit.toForm() = HabitForm(
    id = id,
    name = name,
    emoji = emoji,
    color = color,
    weekdays = scheduledDays(),
    reminderMinutes = reminderMinutes,
)

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun HabitEditScreen(vm: HabitViewModel, habitId: Long?, onBack: () -> Unit) {
    val snap by vm.snapshot.collectAsStateWithLifecycle()
    val context = androidx.compose.ui.platform.LocalContext.current
    val existing = habitId?.let { snap.habit(it) }
    var form by remember { mutableStateOf(if (habitId == null) HabitForm() else null) }
    var showTime by remember { mutableStateOf(false) }
    var confirmDelete by remember { mutableStateOf(false) }

    LaunchedEffect(existing) {
        if (form == null && existing != null) form = existing.toForm()
    }

    val permission = rememberLauncherForActivityResult(ActivityResultContracts.RequestPermission()) { }

    Scaffold(
        containerColor = MaterialTheme.colorScheme.background,
        topBar = {
            TopAppBar(
                title = { Text(if (habitId == null) "New habit" else "Edit habit") },
                navigationIcon = {
                    IconButton(onClick = onBack) {
                        Icon(AllIcons.Filled.ArrowBack, contentDescription = "Back")
                    }
                },
                actions = {
                    if (form != null && form!!.id != 0L) {
                        IconButton(onClick = { confirmDelete = true }) {
                            Icon(Icons.Filled.Delete, contentDescription = "Delete habit")
                        }
                    }
                },
                colors = TopAppBarDefaults.topAppBarColors(containerColor = MaterialTheme.colorScheme.background),
            )
        },
    ) { padding ->
        val current = form
        if (current == null) {
            Box(modifier = Modifier.fillMaxSize().padding(padding), contentAlignment = Alignment.Center) {
                CircularProgressIndicator()
            }
            return@Scaffold
        }
        fun update(f: HabitForm) {
            form = f
        }
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(padding)
                .verticalScroll(rememberScrollState())
                .padding(horizontal = 20.dp, vertical = 8.dp),
            verticalArrangement = Arrangement.spacedBy(18.dp),
        ) {
            OutlinedTextField(
                value = current.name,
                onValueChange = { update(current.copy(name = it.take(40))) },
                label = { Text("Name") },
                placeholder = { Text("Read 10 pages") },
                singleLine = true,
                modifier = Modifier.fillMaxWidth(),
            )
            OutlinedTextField(
                value = current.emoji,
                onValueChange = { update(current.copy(emoji = it.take(4))) },
                label = { Text("Emoji (optional)") },
                singleLine = true,
                keyboardOptions = KeyboardOptions.Default,
                modifier = Modifier.fillMaxWidth(),
            )

            Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                Text("Colour", style = MaterialTheme.typography.titleMedium)
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                ) {
                    HabitPalette.forEach { c ->
                        val selected = c == current.color
                        Box(
                            modifier = Modifier
                                .size(34.dp)
                                .clip(CircleShape)
                                .background(Color(c), CircleShape)
                                .then(
                                    if (selected) Modifier.border(3.dp, MaterialTheme.colorScheme.onBackground, CircleShape)
                                    else Modifier
                                )
                                .clickable { update(current.copy(color = c)) },
                        )
                    }
                }
            }

            Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                Text("Repeats", style = MaterialTheme.typography.titleMedium)
                val everyDay = current.weekdays.size == 7
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    FilterChip(
                        selected = everyDay,
                        onClick = { update(current.copy(weekdays = (1..7).toSet())) },
                        label = { Text("Every day") },
                    )
                }
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                ) {
                    (1..7).forEach { d ->
                        val on = d in current.weekdays
                        Box(
                            modifier = Modifier
                                .size(40.dp)
                                .clip(CircleShape)
                                .background(
                                    if (on) MaterialTheme.colorScheme.primary
                                    else MaterialTheme.colorScheme.surfaceVariant,
                                    CircleShape,
                                )
                                .clickable {
                                    val next = if (on) current.weekdays - d else current.weekdays + d
                                    if (next.isNotEmpty()) update(current.copy(weekdays = next))
                                },
                            contentAlignment = Alignment.Center,
                        ) {
                            Text(
                                Weekdays.shortName(d).take(2),
                                style = MaterialTheme.typography.labelMedium,
                                fontWeight = FontWeight.SemiBold,
                                color = if (on) MaterialTheme.colorScheme.onPrimary else MaterialTheme.colorScheme.onSurfaceVariant,
                            )
                        }
                    }
                }
            }

            Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    Text("Reminder", style = MaterialTheme.typography.titleMedium, modifier = Modifier.weight(1f))
                    Switch(
                        checked = current.reminderMinutes != null,
                        onCheckedChange = { on ->
                            if (on) {
                                update(current.copy(reminderMinutes = current.reminderMinutes ?: DEFAULT_REMINDER))
                                if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU &&
                                    !Reminders.hasNotificationPermission(context)
                                ) {
                                    permission.launch(Manifest.permission.POST_NOTIFICATIONS)
                                }
                            } else {
                                update(current.copy(reminderMinutes = null))
                            }
                        },
                    )
                }
                val minutes = current.reminderMinutes
                if (minutes != null) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        verticalAlignment = Alignment.CenterVertically,
                    ) {
                        Text(
                            "Time",
                            style = MaterialTheme.typography.bodyMedium,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                            modifier = Modifier.weight(1f),
                        )
                        TextButton(onClick = { showTime = true }) {
                            Text(ReminderTime.label(minutes), style = MaterialTheme.typography.titleMedium)
                        }
                    }
                }
            }

            Spacer(Modifier.height(8.dp))
            Button(
                onClick = { vm.save(current) { onBack() } },
                enabled = current.canSave,
                modifier = Modifier.fillMaxWidth().height(52.dp),
            ) {
                Text("Save habit")
            }
            if (!current.canSave) {
                Text(
                    if (current.name.isBlank()) "Give the habit a name to save it."
                    else "Pick at least one day.",
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    textAlign = TextAlign.Center,
                    modifier = Modifier.fillMaxWidth(),
                )
            }
            Spacer(Modifier.height(16.dp))
        }

        if (showTime && current.reminderMinutes != null) {
            val initial = current.reminderMinutes
            val state = rememberTimePickerState(
                initialHour = initial / 60,
                initialMinute = initial % 60,
                is24Hour = false,
            )
            AlertDialog(
                onDismissRequest = { showTime = false },
                confirmButton = {
                    TextButton(onClick = {
                        update(current.copy(reminderMinutes = state.hour * 60 + state.minute))
                        showTime = false
                    }) { Text("OK") }
                },
                dismissButton = { TextButton(onClick = { showTime = false }) { Text("Cancel") } },
                text = { TimePicker(state = state) },
            )
        }

        if (confirmDelete && current.id != 0L) {
            ConfirmDialog(
                title = "Delete this habit?",
                text = "Its check-ins and reminder will be removed too. This cannot be undone.",
                confirmLabel = "Delete",
                onConfirm = {
                    confirmDelete = false
                    vm.delete(current.id)
                    onBack()
                },
                onDismiss = { confirmDelete = false },
            )
        }
    }
}
