package com.arpit.habitstreak.ui

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.DateRange
import androidx.compose.material3.FloatingActionButton
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.arpit.habitstreak.data.scheduledDays
import com.arpit.habitstreak.domain.Weekdays
import com.arpit.habitstreak.domain.ReminderTime
import com.arpit.habitstreak.domain.streaks
import java.time.LocalDate

@Composable
fun HabitsScreen(
    vm: HabitViewModel,
    onAdd: () -> Unit,
    onEdit: (Long) -> Unit,
    onHistory: (Long) -> Unit,
) {
    val snap by vm.snapshot.collectAsStateWithLifecycle()
    val today = LocalDate.now()
    Box(modifier = Modifier.fillMaxSize()) {
        LazyColumn(
            contentPadding = PaddingValues(horizontal = 20.dp, vertical = 16.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp),
            modifier = Modifier.fillMaxSize(),
        ) {
            item {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween,
                ) {
                    Text("Habits", style = MaterialTheme.typography.headlineMedium)
                    if (snap.habits.isNotEmpty()) {
                        IconButton(onClick = { onHistory(snap.habits.first().id) }) {
                            Icon(Icons.Filled.DateRange, contentDescription = "History")
                        }
                    }
                }
            }
            if (snap.habits.isEmpty()) {
                item {
                    EmptyState(
                        title = "Start with one habit",
                        body = "Give it a name, a colour and the days it repeats. You can add a reminder too.",
                        actionLabel = "Add habit",
                        onAction = onAdd,
                    )
                }
            }
            items(snap.habits, key = { it.id }) { habit ->
                val rec = snap.record(habit.id)
                val streak = rec?.streaks(today)
                SoftCard(onClick = { onEdit(habit.id) }) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        HabitBadge(emoji = habit.emoji, color = habit.color)
                        Column(
                            modifier = Modifier
                                .weight(1f)
                                .padding(horizontal = 14.dp),
                        ) {
                            Text(habit.name, style = MaterialTheme.typography.titleMedium, maxLines = 1)
                            val reminder = habit.reminderMinutes?.let { " · ${ReminderTime.label(it)}" } ?: ""
                            Text(
                                Weekdays.summary(habit.scheduledDays()) + reminder,
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant,
                            )
                        }
                        Column(horizontalAlignment = Alignment.End) {
                            Text(
                                dayCount(streak?.current ?: 0),
                                style = MaterialTheme.typography.titleMedium,
                                color = MaterialTheme.colorScheme.primary,
                            )
                            Text(
                                "streak",
                                style = MaterialTheme.typography.labelSmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant,
                            )
                        }
                    }
                }
            }
        }
        if (snap.habits.isNotEmpty()) {
            FloatingActionButton(
                onClick = onAdd,
                containerColor = MaterialTheme.colorScheme.primary,
                contentColor = MaterialTheme.colorScheme.onPrimary,
                modifier = Modifier
                    .align(Alignment.BottomEnd)
                    .padding(20.dp),
            ) {
                Icon(Icons.Filled.Add, contentDescription = "Add habit")
            }
        }
    }
}
