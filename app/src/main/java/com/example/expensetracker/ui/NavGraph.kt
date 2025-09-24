package com.example.expensetracker.ui

import androidx.compose.foundation.layout.width
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Menu
import androidx.compose.material3.DrawerValue
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.ModalNavigationDrawer
import androidx.compose.material3.ModalDrawerSheet
import androidx.compose.material3.NavigationDrawerItem
import androidx.compose.material3.NavigationDrawerItemDefaults
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.rememberDrawerState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalConfiguration
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.NavHostController
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.currentBackStackEntryAsState
import androidx.navigation.compose.rememberNavController
import kotlinx.coroutines.launch

private object Routes {
    const val Home = "home"
    const val Insights = "insights"
}

@Composable
fun ExpenseApp(modifier: Modifier = Modifier) {
    val navController = rememberNavController()
    val vm: ExpensesViewModel = viewModel()
    AppWithDrawer(navController = navController, vm = vm, modifier = modifier)
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun AppWithDrawer(navController: NavHostController, vm: ExpensesViewModel, modifier: Modifier = Modifier) {
    val drawerState = rememberDrawerState(initialValue = DrawerValue.Closed)
    val scope = rememberCoroutineScope()
    val backStackEntry by navController.currentBackStackEntryAsState()
    val currentRoute = backStackEntry?.destination?.route ?: Routes.Home

    val screenWidthDp = LocalConfiguration.current.screenWidthDp.dp
    val drawerWidth: Dp = screenWidthDp / 2

    ModalNavigationDrawer(
        drawerState = drawerState,
        drawerContent = {
            ModalDrawerSheet(modifier = Modifier.width(drawerWidth)) {
                DrawerContent(
                    currentRoute = currentRoute,
                    onNavigate = { route ->
                        scope.launch { drawerState.close() }
                        if (route != currentRoute) navController.navigate(route) { launchSingleTop = true }
                    }
                )
            }
        }
    ) {
        Scaffold(
            topBar = {
                TopAppBar(
                    title = { Text(if (currentRoute == Routes.Home) "Expenses" else "Insights") },
                    navigationIcon = {
                        IconButton(onClick = { scope.launch { drawerState.open() } }) {
                            Icon(Icons.Default.Menu, contentDescription = "Menu")
                        }
                    }
                )
            }
        ) { inner ->
            ExpenseNavHost(navController = navController, vm = vm, modifier = modifier)
        }
    }
}

@Composable
private fun DrawerContent(currentRoute: String, onNavigate: (String) -> Unit) {
    val items = listOf(Routes.Home to "Home", Routes.Insights to "Insights")
    androidx.compose.foundation.layout.Column(modifier = Modifier) {
        items.forEach { (route, label) ->
            NavigationDrawerItem(
                label = { Text(label) },
                selected = currentRoute == route,
                onClick = { onNavigate(route) },
                modifier = Modifier,
                colors = NavigationDrawerItemDefaults.colors()
            )
        }
    }
}

@Composable
fun ExpenseNavHost(
    navController: NavHostController,
    vm: ExpensesViewModel,
    modifier: Modifier = Modifier
) {
    NavHost(navController = navController, startDestination = Routes.Home, modifier = modifier) {
        composable(Routes.Home) {
            HomeScreen(vm = vm, onAdd = { vm.openAdd() })
        }
        composable(Routes.Insights) {
            val uiState by vm.state.collectAsStateWithLifecycle()
            PieChartScreen(categoryTotals = uiState.categoryTotals)
        }
    }
}
