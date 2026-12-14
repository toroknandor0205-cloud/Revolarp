package com.revolarp.simulator.ui

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Savings
import androidx.compose.material.icons.filled.SwapHoriz
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.navigation.NavDestination.Companion.hierarchy
import androidx.navigation.NavGraph.Companion.findStartDestination
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.currentBackStackEntryAsState
import androidx.navigation.compose.rememberNavController
import com.revolarp.simulator.ui.screens.*
import com.revolarp.simulator.ui.theme.*
import com.revolarp.simulator.viewmodel.MainViewModel

sealed class Tab(val route: String, val label: String, val icon: ImageVector?) {
    data object Home : Tab("home", "Home", null)
    data object Payments : Tab("payments", "Payments", Icons.Default.SwapHoriz)
    data object Save : Tab("save", "Save", Icons.Default.Savings)
}

object Routes {
    const val ACCOUNTS = "accounts"
    const val REQUEST = "request"
    const val MOVE = "move"
}

private val tabs = listOf(Tab.Home, Tab.Payments, Tab.Save)

@Composable
fun RevolarpNavHost(vm: MainViewModel) {
    val nav = rememberNavController()
    val backStack by nav.currentBackStackEntryAsState()
    val current = backStack?.destination
    val showBottomBar = tabs.any { current?.route == it.route }

    Box(modifier = Modifier.fillMaxSize().background(RevolarpBlack)) {
        NavHost(
            navController = nav,
            startDestination = Tab.Home.route,
            modifier = Modifier.fillMaxSize()
        ) {
            composable(Tab.Home.route) {
                HomeScreen(
                    vm = vm,
                    onAccounts = { nav.navigate(Routes.ACCOUNTS) },
                    onRequest = { nav.navigate(Routes.REQUEST) },
                    onMove = { nav.navigate(Routes.MOVE) }
                )
            }
            composable(Tab.Payments.route) { PaymentsScreen(vm) }
            composable(Tab.Save.route) {
                SaveScreen(vm, onAccounts = { nav.navigate(Routes.ACCOUNTS) })
            }
            composable(Routes.ACCOUNTS) {
                AccountsScreen(vm, onClose = { nav.popBackStack() })
            }
            composable(Routes.REQUEST) {
                RequestMoneyScreen(vm, onBack = { nav.popBackStack() })
            }
            composable(Routes.MOVE) {
                MoveMoneyScreen(vm, onBack = { nav.popBackStack() })
            }
        }

        if (showBottomBar) {
            Box(
                modifier = Modifier
                    .align(Alignment.BottomCenter)
                    .padding(bottom = 16.dp)
                    .fillMaxWidth(),
                contentAlignment = Alignment.Center
            ) {
                Row(
                    modifier = Modifier
                        .clip(RoundedCornerShape(32.dp))
                        .background(RevolarpNavBar)
                        .padding(horizontal = 6.dp, vertical = 6.dp),
                    horizontalArrangement = Arrangement.spacedBy(4.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    tabs.forEach { tab ->
                        val selected = current?.hierarchy?.any { it.route == tab.route } == true
                        val interaction = remember { MutableInteractionSource() }
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.Center,
                            modifier = Modifier
                                .clip(RoundedCornerShape(26.dp))
                                .background(if (selected) RevolarpNavSelected else Color.Transparent)
                                .clickable(interactionSource = interaction, indication = null) {
                                    nav.navigate(tab.route) {
                                        popUpTo(nav.graph.findStartDestination().id) { saveState = true }
                                        launchSingleTop = true
                                        restoreState = true
                                    }
                                }
                                .padding(horizontal = 18.dp, vertical = 10.dp)
                        ) {
                            if (tab == Tab.Home) {
                                Text(
                                    "R",
                                    color = if (selected) Color.White else RevolarpMuted,
                                    fontWeight = FontWeight.Bold,
                                    fontSize = 17.sp
                                )
                            } else if (tab.icon != null) {
                                Icon(
                                    tab.icon,
                                    contentDescription = tab.label,
                                    tint = if (selected) Color.White else RevolarpMuted,
                                    modifier = Modifier.size(20.dp)
                                )
                            }
                            Spacer(Modifier.width(6.dp))
                            Text(
                                tab.label,
                                color = if (selected) Color.White else RevolarpMuted,
                                fontSize = 13.sp,
                                fontWeight = if (selected) FontWeight.SemiBold else FontWeight.Normal
                            )
                        }
                    }
                }
            }
        }
    }
}
