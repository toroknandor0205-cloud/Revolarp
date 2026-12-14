package com.revolarp.simulator.ui

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.CompareArrows
import androidx.compose.material.icons.filled.Home
import androidx.compose.material.icons.filled.Savings
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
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
import com.revolarp.simulator.ui.screens.HomeScreen
import com.revolarp.simulator.ui.screens.PaymentsScreen
import com.revolarp.simulator.ui.screens.SaveScreen
import com.revolarp.simulator.ui.theme.*
import com.revolarp.simulator.viewmodel.MainViewModel

sealed class Tab(val route: String, val label: String, val icon: ImageVector) {
    data object Home : Tab("home", "Home", Icons.Default.Home)
    data object Payments : Tab("payments", "Payments", Icons.AutoMirrored.Filled.CompareArrows)
    data object Save : Tab("save", "Save", Icons.Default.Savings)
}

val tabs = listOf(Tab.Home, Tab.Payments, Tab.Save)

@Composable
fun RevolarpNavHost(vm: MainViewModel) {
    val nav = rememberNavController()
    val backStack by nav.currentBackStackEntryAsState()
    val current = backStack?.destination

    Box(modifier = Modifier.fillMaxSize().background(RevolarpBlack)) {
        NavHost(
            navController = nav,
            startDestination = Tab.Home.route,
            modifier = Modifier.fillMaxSize()
        ) {
            composable(Tab.Home.route) { HomeScreen(vm) }
            composable(Tab.Payments.route) { PaymentsScreen(vm) }
            composable(Tab.Save.route) { SaveScreen(vm) }
        }

        // Floating bottom bar matching screenshots
        Box(
            modifier = Modifier
                .align(Alignment.BottomCenter)
                .padding(bottom = 20.dp, start = 24.dp, end = 24.dp)
                .fillMaxWidth()
        ) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(28.dp))
                    .background(Color(0xFF12141A))
                    .padding(horizontal = 8.dp, vertical = 8.dp),
                horizontalArrangement = Arrangement.SpaceEvenly,
                verticalAlignment = Alignment.CenterVertically
            ) {
                tabs.forEach { tab ->
                    val selected = current?.hierarchy?.any { it.route == tab.route } == true
                    val bg = if (selected) Color(0xFF2A2F36) else Color.Transparent
                    Column(
                        horizontalAlignment = Alignment.CenterHorizontally,
                        modifier = Modifier
                            .clip(RoundedCornerShape(20.dp))
                            .background(bg)
                            .padding(horizontal = 20.dp, vertical = 8.dp)
                            .clickableNav {
                                nav.navigate(tab.route) {
                                    popUpTo(nav.graph.findStartDestination().id) { saveState = true }
                                    launchSingleTop = true
                                    restoreState = true
                                }
                            }
                    ) {
                        if (tab == Tab.Home) {
                            Text(
                                "R",
                                color = if (selected) Color.White else RevolarpMuted,
                                fontWeight = FontWeight.Bold,
                                fontSize = 18.sp
                            )
                        } else {
                            Icon(
                                tab.icon,
                                contentDescription = tab.label,
                                tint = if (selected) Color.White else RevolarpMuted,
                                modifier = Modifier.size(22.dp)
                            )
                        }
                        Text(
                            tab.label,
                            color = if (selected) Color.White else RevolarpMuted,
                            fontSize = 11.sp
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun Modifier.clickableNav(onClick: () -> Unit): Modifier =
    this.then(
        androidx.compose.foundation.clickable(onClick = onClick)
    )
