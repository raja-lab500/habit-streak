package com.arpit.habitstreak.ui

import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Icon
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.NavBackStackEntry
import androidx.navigation.NavGraph.Companion.findStartDestination
import androidx.navigation.NavType
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.currentBackStackEntryAsState
import androidx.navigation.compose.rememberNavController
import androidx.navigation.navArgument
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.DateRange
import androidx.compose.material.icons.filled.Home
import androidx.compose.material.icons.filled.List
import androidx.compose.material.icons.filled.Settings
import androidx.compose.material.icons.filled.Star

object Routes {
    const val TODAY = "today"
    const val HABITS = "habits"
    const val STATS = "stats"
    const val SETTINGS = "settings"
    const val HISTORY = "history/{habitId}"
    const val EDIT = "edit/{habitId}"
    const val NEW_HABIT = -1L

    fun history(habitId: Long) = "history/$habitId"
    fun edit(habitId: Long) = "edit/$habitId"
}

private data class Tab(val route: String, val label: String, val icon: ImageVector)

private val Tabs = listOf(
    Tab(Routes.TODAY, "Today", Icons.Filled.Home),
    Tab(Routes.HABITS, "Habits", Icons.Filled.List),
    Tab(Routes.STATS, "Stats", Icons.Filled.Star),
    Tab(Routes.SETTINGS, "Settings", Icons.Filled.Settings),
)

@Composable
fun AppRoot() {
    val nav = rememberNavController()
    val entry by nav.currentBackStackEntryAsState()
    val current = entry?.destination?.route
    val vm: HabitViewModel = viewModel()
    val showBar = Tabs.any { it.route == current }

    Scaffold(
        containerColor = androidx.compose.material3.MaterialTheme.colorScheme.background,
        bottomBar = {
            if (showBar) {
                NavigationBar(containerColor = NavySurface) {
                    Tabs.forEach { tab ->
                        NavigationBarItem(
                            selected = current == tab.route,
                            onClick = {
                                nav.navigate(tab.route) {
                                    popUpTo(nav.graph.findStartDestination().id) { saveState = true }
                                    launchSingleTop = true
                                    restoreState = true
                                }
                            },
                            icon = { Icon(tab.icon, contentDescription = tab.label) },
                            label = { Text(tab.label) },
                        )
                    }
                }
            }
        },
    ) { padding ->
        NavHost(
            navController = nav,
            startDestination = Routes.TODAY,
            modifier = Modifier.padding(padding),
            enterTransition = { fadeIn(tween(260)) },
            exitTransition = { fadeOut(tween(200)) },
        ) {
            composable(Routes.TODAY) {
                TodayScreen(vm = vm, onAddHabit = { nav.navigate(Routes.edit(Routes.NEW_HABIT)) })
            }
            composable(Routes.HABITS) {
                HabitsScreen(
                    vm = vm,
                    onAdd = { nav.navigate(Routes.edit(Routes.NEW_HABIT)) },
                    onEdit = { id -> nav.navigate(Routes.edit(id)) },
                    onHistory = { id -> nav.navigate(Routes.history(id)) },
                )
            }
            composable(
                Routes.HISTORY,
                arguments = listOf(navArgument("habitId") { type = NavType.LongType }),
            ) { backStack ->
                HistoryScreen(
                    vm = vm,
                    initialHabitId = backStack.habitIdArg(),
                    onBack = { nav.popBackStack() },
                )
            }
            composable(Routes.STATS) { StatsScreen(vm = vm) }
            composable(Routes.SETTINGS) { SettingsScreen(vm = vm) }
            composable(
                Routes.EDIT,
                arguments = listOf(navArgument("habitId") { type = NavType.LongType }),
            ) { backStack ->
                val id = backStack.habitIdArg()
                HabitEditScreen(
                    vm = vm,
                    habitId = if (id == Routes.NEW_HABIT) null else id,
                    onBack = { nav.popBackStack() },
                )
            }
        }
    }
}

private fun NavBackStackEntry.habitIdArg(): Long = arguments?.getLong("habitId") ?: Routes.NEW_HABIT
