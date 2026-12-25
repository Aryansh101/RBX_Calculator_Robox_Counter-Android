package com.aryansh.rbxvaluecalculator.navigation

import androidx.compose.foundation.layout.padding
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.History
import androidx.compose.material.icons.filled.Inventory2
import androidx.compose.material.icons.filled.MonetizationOn
import androidx.compose.material.icons.filled.Savings
import androidx.compose.material.icons.filled.SwapHoriz
import androidx.compose.material3.Icon
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.NavDestination.Companion.hierarchy
import androidx.navigation.NavGraph.Companion.findStartDestination
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.currentBackStackEntryAsState
import androidx.navigation.compose.rememberNavController
import com.aryansh.rbxvaluecalculator.ui.screens.ConverterScreen
import com.aryansh.rbxvaluecalculator.ui.screens.DevExScreen
import com.aryansh.rbxvaluecalculator.ui.screens.HistoryScreen
import com.aryansh.rbxvaluecalculator.ui.screens.PackFinderScreen
import com.aryansh.rbxvaluecalculator.ui.screens.SavingsScreen
import com.aryansh.rbxvaluecalculator.viewmodel.CalculatorViewModel
import androidx.compose.runtime.getValue

sealed class Screen(val route: String, val label: String, val icon: ImageVector) {
    data object Convert : Screen("convert", "Convert", Icons.Default.SwapHoriz)
    data object DevEx : Screen("devex", "DevEx", Icons.Default.MonetizationOn)
    data object Packs : Screen("packs", "Packs", Icons.Default.Inventory2)
    data object Savings : Screen("savings", "Savings", Icons.Default.Savings)
    data object History : Screen("history", "History", Icons.Default.History)
}

private val bottomNavItems = listOf(Screen.Convert, Screen.DevEx, Screen.Packs, Screen.Savings, Screen.History)

@Composable
fun AppNavigation() {
    val navController = rememberNavController()
    val viewModel: CalculatorViewModel = viewModel()

    Scaffold(
        bottomBar = {
            NavigationBar {
                val navBackStackEntry by navController.currentBackStackEntryAsState()
                val currentDestination = navBackStackEntry?.destination

                bottomNavItems.forEach { screen ->
                    val selected = currentDestination?.hierarchy?.any { it.route == screen.route } == true
                    NavigationBarItem(
                        selected = selected,
                        onClick = {
                            navController.navigate(screen.route) {
                                popUpTo(navController.graph.findStartDestination().id) { saveState = true }
                                launchSingleTop = true
                                restoreState = true
                            }
                        },
                        icon = { Icon(screen.icon, contentDescription = screen.label) },
                        label = { Text(screen.label) }
                    )
                }
            }
        }
    ) { innerPadding ->
        NavHost(
            navController = navController,
            startDestination = Screen.Convert.route,
            modifier = Modifier.padding(innerPadding)
        ) {
            composable(Screen.Convert.route) { ConverterScreen(viewModel) }
            composable(Screen.DevEx.route) { DevExScreen(viewModel) }
            composable(Screen.Packs.route) { PackFinderScreen(viewModel) }
            composable(Screen.Savings.route) { SavingsScreen(viewModel) }
            composable(Screen.History.route) { HistoryScreen(viewModel) }
        }
    }
}