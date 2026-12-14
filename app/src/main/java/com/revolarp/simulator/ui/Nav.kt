package com.revolarp.simulator.ui

import androidx.compose.foundation.layout.padding
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.AccountBalanceWallet
import androidx.compose.material.icons.filled.Analytics
import androidx.compose.material.icons.filled.CreditCard
import androidx.compose.material.icons.filled.Home
import androidx.compose.material.icons.filled.Person
import androidx.compose.material.icons.filled.SwapHoriz
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.unit.dp
import androidx.navigation.NavDestination.Companion.hierarchy
import androidx.navigation.NavGraph.Companion.findStartDestination
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.currentBackStackEntryAsState
import androidx.navigation.compose.rememberNavController
import com.revolarp.simulator.ui.screens.*
import com.revolarp.simulator.ui.theme.RevolarpBlack
import com.revolarp.simulator.ui.theme.RevolarpPurple
import com.revolarp.simulator.ui.theme.RevolarpText
import com.revolarp.simulator.viewmodel.MainViewModel

sealed class Screen(val route: String, val label: String, val icon: ImageVector) {
    data object Home : Screen("home", "Home", Icons.Default.Home)
    data object Transactions : Screen("transactions", "Activity", Icons.Default.AccountBalanceWallet)
    data object Cards : Screen("cards", "Cards", Icons.Default.CreditCard)
    data object Transfers : Screen("transfers", "Send", Icons.Default.SwapHoriz)
    data object Analytics : Screen("analytics", "Insights", Icons.Default.Analytics)
    data object Profile : Screen("profile", "Profile", Icons.Default.Person)
    data object TxDetail : Screen("tx/{id}", "Detail", Icons.Default.AccountBalanceWallet) {
        fun create(id: Long) = "tx/$id"
    }
}

val bottomItems = listOf(
    Screen.Home, Screen.Transactions, Screen.Cards, Screen.Transfers, Screen.Analytics, Screen.Profile
)

@Composable
fun RevolarpNavHost(vm: MainViewModel) {
    val nav = rememberNavController()
    val backStack by nav.currentBackStackEntryAsState()
    val current = backStack?.destination

    Scaffold(
        containerColor = RevolarpBlack,
        bottomBar = {
            if (bottomItems.any { current?.hierarchy?.any { d -> d.route == it.route } == true }) {
                NavigationBar(containerColor = RevolarpBlack, tonalElevation = 0.dp) {
                    bottomItems.forEach { screen ->
                        val selected = current?.hierarchy?.any { it.route == screen.route } == true
                        NavigationBarItem(
                            selected = selected,
                            onClick = {
                                nav.navigate(screen.route) {
                                    popUpTo(nav.graph.findStartDestination().id) { saveState = true }
                                    launchSingleTop = true
                                    restoreState = true
                                }
                            },
                            icon = { Icon(screen.icon, contentDescription = screen.label) },
                            label = { Text(screen.label, style = MaterialTheme.typography.labelSmall) },
                            colors = NavigationBarItemDefaults.colors(
                                selectedIconColor = RevolarpPurple,
                                selectedTextColor = RevolarpPurple,
                                unselectedIconColor = RevolarpText.copy(alpha = 0.5f),
                                unselectedTextColor = RevolarpText.copy(alpha = 0.5f),
                                indicatorColor = RevolarpPurple.copy(alpha = 0.15f)
                            )
                        )
                    }
                }
            }
        }
    ) { padding ->
        NavHost(
            navController = nav,
            startDestination = Screen.Home.route,
            modifier = Modifier.padding(padding)
        ) {
            composable(Screen.Home.route) { HomeScreen(vm, nav) }
            composable(Screen.Transactions.route) { TransactionsScreen(vm, nav) }
            composable(Screen.Cards.route) { CardsScreen(vm) }
            composable(Screen.Transfers.route) { TransfersScreen(vm) }
            composable(Screen.Analytics.route) { AnalyticsScreen(vm) }
            composable(Screen.Profile.route) { ProfileScreen(vm) }
            composable("tx/{id}") { entry ->
                val id = entry.arguments?.getString("id")?.toLongOrNull() ?: 0L
                TransactionDetailScreen(vm, id, nav)
            }
        }
    }
}
