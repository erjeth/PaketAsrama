package com.example.paketasrama.ui.navigation

import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.padding
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.BarChart
import androidx.compose.material.icons.filled.Home
import androidx.compose.material.icons.filled.Inventory2
import androidx.compose.material.icons.filled.Settings
import androidx.compose.material3.Icon
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.navigation.NavGraph.Companion.findStartDestination
import androidx.navigation.NavType
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.currentBackStackEntryAsState
import androidx.navigation.compose.rememberNavController
import androidx.navigation.navArgument
import com.example.paketasrama.ui.screens.DashboardScreen
import com.example.paketasrama.ui.screens.PackageDetailScreen
import com.example.paketasrama.ui.screens.PackageFormScreen
import com.example.paketasrama.ui.screens.PackageListScreen
import com.example.paketasrama.ui.screens.SettingsScreen
import com.example.paketasrama.ui.screens.StatsScreen
import com.example.paketasrama.viewmodel.PackageViewModel

private object Routes {
    const val DASHBOARD = "dashboard"
    const val LIST = "list"
    const val STATS = "stats"
    const val SETTINGS = "settings"
    const val DETAIL = "detail/{id}"
    const val FORM = "form?id={id}"

    fun detail(id: Long) = "detail/$id"
    fun form(id: Long = -1L) = "form?id=$id"
}

private data class NavItem(val route: String, val label: String, val icon: ImageVector)

private val bottomItems = listOf(
    NavItem(Routes.DASHBOARD, "Dashboard", Icons.Default.Home),
    NavItem(Routes.LIST, "Daftar Paket", Icons.Default.Inventory2),
    NavItem(Routes.STATS, "Statistik", Icons.Default.BarChart),
    NavItem(Routes.SETTINGS, "Pengaturan", Icons.Default.Settings)
)

@Composable
fun AppNav(vm: PackageViewModel) {
    val nav = rememberNavController()
    val backStack by nav.currentBackStackEntryAsState()
    val currentRoute = backStack?.destination?.route
    val showBottomBar = bottomItems.any { it.route == currentRoute }

    fun switchTab(route: String) {
        nav.navigate(route) {
            popUpTo(nav.graph.findStartDestination().id) { saveState = true }
            launchSingleTop = true
            restoreState = true
        }
    }

    Scaffold(
        bottomBar = {
            if (showBottomBar) {
                NavigationBar {
                    bottomItems.forEach { item ->
                        NavigationBarItem(
                            selected = currentRoute == item.route,
                            onClick = { switchTab(item.route) },
                            icon = { Icon(item.icon, contentDescription = item.label) },
                            label = { Text(item.label) }
                        )
                    }
                }
            }
        },
        contentWindowInsets = WindowInsets(0)
    ) { inner ->
        NavHost(
            navController = nav,
            startDestination = Routes.DASHBOARD,
            modifier = Modifier.padding(inner)
        ) {
            composable(Routes.DASHBOARD) {
                DashboardScreen(
                    vm = vm,
                    onOpenDetail = { nav.navigate(Routes.detail(it)) },
                    onAdd = { nav.navigate(Routes.form()) },
                    onSeeAll = { switchTab(Routes.LIST) }
                )
            }
            composable(Routes.LIST) {
                PackageListScreen(
                    vm = vm,
                    onOpenDetail = { nav.navigate(Routes.detail(it)) },
                    onAdd = { nav.navigate(Routes.form()) }
                )
            }
            composable(Routes.STATS) { StatsScreen(vm) }
            composable(Routes.SETTINGS) { SettingsScreen(vm) }
            composable(
                route = Routes.DETAIL,
                arguments = listOf(navArgument("id") { type = NavType.LongType })
            ) { entry ->
                PackageDetailScreen(
                    vm = vm,
                    packageId = entry.arguments?.getLong("id") ?: 0L,
                    onBack = { nav.popBackStack() },
                    onEdit = { nav.navigate(Routes.form(it)) }
                )
            }
            composable(
                route = Routes.FORM,
                arguments = listOf(navArgument("id") {
                    type = NavType.LongType
                    defaultValue = -1L
                })
            ) { entry ->
                PackageFormScreen(
                    vm = vm,
                    packageId = entry.arguments?.getLong("id") ?: -1L,
                    onBack = { nav.popBackStack() }
                )
            }
        }
    }
}
