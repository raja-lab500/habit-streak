package com.arpit.habitstreak.ui

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.Spring
import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.spring
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.scaleIn
import androidx.compose.animation.scaleOut
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Check
import androidx.compose.material3.Button
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.arpit.habitstreak.data.Habit
import com.arpit.habitstreak.domain.StreakResult
import com.arpit.habitstreak.domain.Weekdays
import com.arpit.habitstreak.domain.streaks
import com.arpit.habitstreak.domain.todayRate
import java.time.LocalDate
import java.time.LocalTime
import java.time.format.DateTimeFormatter
import java.util.Locale

fun dayCount(n: Int): String = if (n == 1) "1 day" else "$n days"

@Composable
fun TodayScreen(vm: HabitViewModel, onAddHabit: () -> Unit) {
    val snap by vm.snapshot.collectAsStateWithLifecycle()
    val today = LocalDate.now()
    val rate = todayRate(snap.records, today)
    val fraction = if (rate.total == 0) 0f else rate.done.toFloat() / rate.total
    val hour = LocalTime.now().hour
    val greeting = when {
        hour < 12 -> "Good morning"
        hour < 17 -> "Good afternoon"
        else -> "Good evening"
    }
    val dateText = today.format(DateTimeFormatter.ofPattern("EEEE, d MMMM", Locale.getDefault()))
    val due = snap.records.filter { Weekdays.isScheduled(it.scheduled, today) && !today.isBefore(it.createdOn) }

    LazyColumn(
        modifier = Modifier.fillMaxSize(),
        contentPadding = PaddingValues(horizontal = 20.dp, vertical = 16.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp),
    ) {
        item {
            Column {
                Text(greeting, style = MaterialTheme.typography.headlineMedium)
                Text(
                    dateText,
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
            }
        }
        if (snap.habits.isEmpty()) {
            item {
                EmptyState(
                    title = "No habits yet",
                    body = "Pick one small thing you want to do every day. Tap a habit here to tick it off.",
                    actionLabel = "Add a habit",
                    onAction = onAddHabit,
                )
            }
        } else {
            item {
                SoftCard {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.SpaceEvenly,
                    ) {
                        ProgressRing(
                            fraction = fraction,
                            headline = if (rate.total == 0) "-" else "${rate.done}/${rate.total}",
                            caption = "done",
                            size = 132.dp,
                        )
                        Column(modifier = Modifier.width(140.dp)) {
                            Text("Today", style = MaterialTheme.typography.titleMedium)
                            Text(
                                when {
                                    rate.total == 0 -> "Nothing scheduled today."
                                    rate.done == rate.total -> "All done. Nice work."
                                    else -> "${rate.total - rate.done} left to go."
                                },
                                style = MaterialTheme.typography.bodyMedium,
                                color = MaterialTheme.colorScheme.onSurfaceVariant,
                            )
                        }
                    }
                }
            }
            if (due.isEmpty()) {
                item {
                    Text(
                        "No habits are scheduled for today.",
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                        textAlign = TextAlign.Center,
                        modifier = Modifier.fillMaxWidth().padding(top = 12.dp),
                    )
                }
            }
            items(due, key = { it.id }) { rec ->
                val habit = snap.habit(rec.id)
                if (habit != null) {
                    CheckRow(
                        habit = habit,
                        streak = rec.streaks(today),
                        done = today in rec.checkIns,
                        onToggle = { vm.toggle(habit.id, today) },
                    )
                }
            }
        }
    }
}

@Composable
private fun CheckRow(
    habit: Habit,
    streak: StreakResult,
    done: Boolean,
    onToggle: () -> Unit,
) {
    val color = Color(habit.color)
    val fill by animateColorAsState(
        targetValue = if (done) color else Color.Transparent,
        animationSpec = tween(260),
        label = "fill",
    )
    val checkAlpha by animateFloatAsState(
        targetValue = if (done) 1f else 0f,
        animationSpec = tween(200),
        label = "check",
    )
    val scale by animateFloatAsState(
        targetValue = if (done) 1f else 0.94f,
        animationSpec = spring(dampingRatio = Spring.DampingRatioMediumBouncy),
        label = "scale",
    )
    SoftCard(onClick = onToggle) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            HabitBadge(emoji = habit.emoji, color = habit.color)
            Column(
                modifier = Modifier
                    .weight(1f)
                    .padding(horizontal = 14.dp),
            ) {
                Text(habit.name, style = MaterialTheme.typography.titleMedium, maxLines = 1)
                Text(
                    "Streak ${dayCount(streak.current)} · Best ${dayCount(streak.best)}",
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
            }
            Box(
                modifier = Modifier
                    .size(46.dp)
                    .graphicsLayer {
                        scaleX = scale
                        scaleY = scale
                    }
                    .clip(CircleShape)
                    .background(fill, CircleShape)
                    .border(2.dp, color, CircleShape),
                contentAlignment = Alignment.Center,
            ) {
                Icon(
                    Icons.Filled.Check,
                    contentDescription = if (done) "Done" else null,
                    tint = Color(0xFF0B1020),
                    modifier = Modifier.graphicsLayer {
                        alpha = checkAlpha
                        scaleX = checkAlpha
                        scaleY = checkAlpha
                    },
                )
            }
        }
    }
}
