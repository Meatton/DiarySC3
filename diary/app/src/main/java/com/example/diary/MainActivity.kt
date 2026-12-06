package com.example.diary

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Home
import androidx.compose.material.icons.filled.Schedule
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.navigation.NavHostController
import androidx.navigation.NavType
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.currentBackStackEntryAsState
import androidx.navigation.compose.rememberNavController
import androidx.navigation.navArgument
import com.example.diary.data.entity.ScheduleItem
import com.example.diary.ui.edit.EditScreen
import com.example.diary.ui.now.NowScreen
import com.example.diary.ui.schedule.ScheduleScreen

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            SchoolDiaryTheme {
                Surface(modifier = Modifier.fillMaxSize()) {
                    DiaryApp()
                }
            }
        }
    }
}

// Bottom navigation items
sealed class BottomNavItem(
    val route: String,
    val label: String,
    val icon: ImageVector
) {
    object Now : BottomNavItem("now", "Now", Icons.Default.Home)
    object Schedule : BottomNavItem("schedule", "Schedule", Icons.Default.Schedule)
}

@Composable
fun DiaryApp() {
    val navController = rememberNavController()
    val navItems = listOf(BottomNavItem.Now, BottomNavItem.Schedule)
    val currentRoute = navController.currentBackStackEntryAsState().value?.destination?.route

    Scaffold(
        bottomBar = {
            NavigationBar(
                containerColor = MaterialTheme.colorScheme.surface,
                tonalElevation = SurfaceProviderDefaults.NavigationBarTonalElevation
            ) {
                navItems.forEach { item ->
                    NavigationBarItem(
                        icon = { Icon(item.icon, contentDescription = item.label) },
                        label = { Text(item.label) },
                        selected = currentRoute == item.route,
                        onClick = {
                            navController.navigate(item.route) {
                                popUpTo(navController.graph.startDestinationId) { saveState = true }
                                launchSingleTop = true
                                restoreState = true
                            }
                        }
                    )
                }
            }
        }
    ) { padding ->
        NavHost(
            navController = navController,
            startDestination = BottomNavItem.Now.route,
            modifier = Modifier.padding(bottom = padding.calculateBottomPadding())
        ) {
            composable(BottomNavItem.Now.route) {
                NowScreen(
                    onNavigateToSchedule = { navController.navigate(BottomNavItem.Schedule.route) },
                    onNavigateToAdd = { navController.navigate("edit") }
                )
            }
            composable(BottomNavItem.Schedule.route) {
                ScheduleScreen(
                    onNavigateBack = { /* bottom nav, no back needed */ },
                    onNavigateToAdd = { navController.navigate("edit") },
                    onNavigateToEdit = { item ->
                        navController.navigate("edit/${item.id}")
                    }
                )
            }
            composable(
                route = "edit/{itemId}",
                arguments = listOf(navArgument("itemId") { defaultValue = 0 })
            ) { backStackEntry ->
                val itemId = backStackEntry.arguments?.getInt("itemId") ?: 0
                val item = if (itemId > 0) ScheduleItem(
                    id = itemId, name = "Item",
                    startHour = 8, startMinute = 0,
                    endHour = 9, endMinute = 45,
                    days = listOf(1, 2, 3, 4, 5)
                ) else null
                EditScreen(
                    item = item,
                    onNavigateBack = { navController.popBackStack() }
                )
            }
        }
    }
}
