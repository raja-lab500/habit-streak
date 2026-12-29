package com.arpit.habitstreak.ui

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.arpit.habitstreak.domain.checkInsOn
import com.arpit.habitstreak.domain.completionRate
import com.arpit.habitstreak.domain.streaks
import com.arpit.habitstreak.domain.totalCheckIns
import com.arpit.habitstreak.domain.Weekdays
import java.time.LocalDate

@Composable
fun StatsScreen(vm: HabitViewModel) {
    val snap by vm.snapshot.collectAsStateWithLifecycle()
    val today = LocalDate.now()
    val week = completionRate(snap.records, 7, today)
    val month = completionRate(snap.records, 30, today)
    val last7 = (6 downTo 0).map { today.minusDays(it.toLong()) }
    val counts = last7.map { checkInsOn(snap.records, it) }
    val labels = last7.map { Weekdays.shortName(it.dayOfWeek.value).take(2) }

    LazyColumn(
        modifier = Modifier.fillMaxSize(),
        contentPadding = PaddingValues(horizontal = 20.dp, vertical = 16.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp),
    ) {
        item {
            Text("Stats", style = MaterialTheme.typography.headlineMedium)
        }
        if (snap.habits.isEmpty()) {
            item {
                EmptyState(
                    title = "No stats yet",
                    body = "Once you tick off a few days, your completion rates and streaks show up here.",
                )
            }
        } else {
            item {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(12.dp),
                ) {
                    SoftCard(modifier = Modifier.weight(1f)) {
                        Text("Last 7 days", style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                        Text(
                            week.percent?.let { "$it%" } ?: "No data",
                            style = MaterialTheme.typography.headlineMedium,
                            color = MaterialTheme.colorScheme.primary,
                        )
                        Text("${week.done} of ${week.total} done", style = MaterialTheme.typography.bodySmall)
                    }
                    SoftCard(modifier = Modifier.weight(1f)) {
                        Text("Last 30 days", style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                        Text(
                            month.percent?.let { "$it%" } ?: "No data",
                            style = MaterialTheme.typography.headlineMedium,
                            color = MaterialTheme.colorScheme.primary,
                        )
                        Text("${month.done} of ${month.total} done", style = MaterialTheme.typography.bodySmall)
                    }
                }
            }
            item {
                SoftCard {
                    Text("Total check-ins", style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                    Text(
                        totalCheckIns(snap.records).toString(),
                        style = MaterialTheme.typography.headlineMedium,
                    )
                }
            }
            item {
                SoftCard {
                    Text("Check-ins per day, last 7 days", style = MaterialTheme.typography.titleMedium)
                    Column(modifier = Modifier.padding(top = 12.dp)) {
                        BarChart(values = counts, labels = labels)
                    }
                }
            }
            item {
                Text("Best streaks", style = MaterialTheme.typography.titleMedium)
            }
            items(snap.habits, key = { it.id }) { habit ->
                val rec = snap.record(habit.id)
                val s = rec?.streaks(today)
                SoftCard {
                    Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                        Text(habit.name, style = MaterialTheme.typography.titleMedium, maxLines = 1, modifier = Modifier.weight(1f))
                        Text(
                            "Best ${dayCount(s?.best ?: 0)}",
                            style = MaterialTheme.typography.bodyMedium,
                            color = MaterialTheme.colorScheme.primary,
                        )
                    }
                    Text(
                        "Current streak ${dayCount(s?.current ?: 0)}",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                    )
                }
            }
        }
    }
}
