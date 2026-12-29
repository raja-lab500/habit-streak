package com.arpit.habitstreak.ui

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.KeyboardArrowLeft
import androidx.compose.material.icons.filled.KeyboardArrowRight
import androidx.compose.material.icons.filled.ArrowBack
import androidx.compose.material3.FilterChip
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.arpit.habitstreak.domain.DayState
import com.arpit.habitstreak.domain.HabitRecord
import com.arpit.habitstreak.domain.Weekdays
import com.arpit.habitstreak.domain.dayState
import java.time.LocalDate
import java.time.YearMonth
import java.time.format.DateTimeFormatter
import java.util.Locale

/** Background colour for a day, given its state and the habit colour. */
fun dayFill(state: DayState, habit: Color): Color = when (state) {
    DayState.DONE -> habit
    DayState.MISSED -> MissedTint
    DayState.OPEN_TODAY -> Accent.copy(alpha = 0.14f)
    DayState.NOT_SCHEDULED -> NavySurfaceHigh.copy(alpha = 0.5f)
    DayState.FUTURE, DayState.BEFORE_START -> Color.Transparent
}

@Composable
fun HistoryScreen(vm: HabitViewModel, initialHabitId: Long, onBack: () -> Unit) {
    val snap by vm.snapshot.collectAsStateWithLifecycle()
    val today = LocalDate.now()
    var selectedId by rememberSaveable { mutableStateOf(initialHabitId) }
    var month by rememberSaveable { mutableStateOf(YearMonth.from(today).toString()) }

    val habit = snap.habit(selectedId) ?: snap.habits.firstOrNull()
    val record: HabitRecord? = habit?.let { snap.record(it.id) }
    val ym = YearMonth.parse(month)
    val thisMonth = YearMonth.from(today)

    Column(
        modifier = Modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(horizontal = 20.dp, vertical = 12.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp),
    ) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            IconButton(onClick = onBack) {
                Icon(Icons.Filled.ArrowBack, contentDescription = "Back")
            }
            Text("History", style = MaterialTheme.typography.headlineMedium)
        }

        if (habit == null || record == null) {
            Text(
                "Add a habit to see its history here.",
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
            )
            return@Column
        }

        LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            items(snap.habits, key = { it.id }) { h ->
                FilterChip(
                    selected = h.id == habit.id,
                    onClick = { selectedId = h.id },
                    label = { Text(h.name, maxLines = 1) },
                )
            }
        }

        val habitColor = Color(habit.color)

        SoftCard {
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween,
            ) {
                IconButton(onClick = { month = ym.minusMonths(1).toString() }) {
                    Icon(Icons.Filled.KeyboardArrowLeft, contentDescription = "Previous month")
                }
                Text(
                    ym.format(DateTimeFormatter.ofPattern("MMMM yyyy", Locale.getDefault())),
                    style = MaterialTheme.typography.titleMedium,
                )
                IconButton(
                    onClick = { month = ym.plusMonths(1).toString() },
                    enabled = ym < thisMonth,
                ) {
                    Icon(Icons.Filled.KeyboardArrowRight, contentDescription = "Next month")
                }
            }
            Row(modifier = Modifier.fillMaxWidth().padding(top = 8.dp)) {
                for (d in listOf("Mon", "Tue", "Wed", "Thu", "Fri", "Sat", "Sun")) {
                    Text(
                        d.take(1),
                        modifier = Modifier.weight(1f),
                        textAlign = TextAlign.Center,
                        style = MaterialTheme.typography.labelSmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                    )
                }
            }
            val offset = ym.atDay(1).dayOfWeek.value - 1
            val length = ym.lengthOfMonth()
            val rows = (offset + length + 6) / 7
            for (row in 0 until rows) {
                Row(modifier = Modifier.fillMaxWidth()) {
                    for (col in 0 until 7) {
                        val day = row * 7 + col - offset + 1
                        if (day in 1..length) {
                            val date = ym.atDay(day)
                            val state = dayState(record, date, today)
                            val tappable = state == DayState.DONE || state == DayState.MISSED || state == DayState.OPEN_TODAY
                            val shape = RoundedCornerShape(10.dp)
                            Box(
                                modifier = Modifier
                                    .weight(1f)
                                    .padding(3.dp)
                                    .aspectRatio(1f)
                                    .clip(shape)
                                    .background(dayFill(state, habitColor), shape)
                                    .then(if (date == today) Modifier.border(1.5.dp, Accent, shape) else Modifier)
                                    .then(if (tappable) Modifier.clickable { vm.toggle(habit.id, date) } else Modifier),
                                contentAlignment = Alignment.Center,
                            ) {
                                Text(
                                    "$day",
                                    style = MaterialTheme.typography.labelMedium,
                                    color = when (state) {
                                        DayState.DONE -> Color(0xFF0B1020)
                                        DayState.FUTURE, DayState.BEFORE_START -> MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.35f)
                                        else -> MaterialTheme.colorScheme.onSurface
                                    },
                                )
                            }
                        } else {
                            Box(modifier = Modifier.weight(1f).padding(3.dp))
                        }
                    }
                }
            }
            Text(
                "Tap a past day to tick or un-tick it. Grey days are not scheduled.",
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                modifier = Modifier.padding(top = 10.dp),
            )
        }

        SoftCard {
            Text("Last 12 weeks", style = MaterialTheme.typography.titleMedium)
            val thisMonday = today.minusDays((today.dayOfWeek.value - 1).toLong())
            val startMonday = thisMonday.minusWeeks(11)
            Row(modifier = Modifier.fillMaxWidth().padding(top = 10.dp)) {
                for (w in 0 until 12) {
                    Column(modifier = Modifier.weight(1f)) {
                        for (d in 0 until 7) {
                            val date = startMonday.plusWeeks(w.toLong()).plusDays(d.toLong())
                            val state = dayState(record, date, today)
                            val shape = RoundedCornerShape(4.dp)
                            Box(
                                modifier = Modifier
                                    .padding(1.5.dp)
                                    .fillMaxWidth()
                                    .aspectRatio(1f)
                                    .clip(shape)
                                    .background(dayFill(state, habitColor), shape),
                            )
                        }
                    }
                }
            }
            Text(
                "Each column is one week, Monday at the top.",
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                modifier = Modifier.padding(top = 10.dp),
            )
        }
    }
}
