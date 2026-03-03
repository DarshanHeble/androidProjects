@file:OptIn(ExperimentalMaterial3Api::class)

package com.example.labexercise3

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.foundation.layout.*
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.unit.dp
import androidx.navigation.NavGraph.Companion.findStartDestination
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.currentBackStackEntryAsState
import androidx.navigation.compose.rememberNavController
import kotlinx.coroutines.launch

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContent {
            MaterialTheme {
                CampusConnectApp()
            }
        }
    }
}

// -----------------------------------------------------------
// 1. Navigation Routes (Sealed Class)
// -----------------------------------------------------------
sealed class Screen(val route: String, val title: String, val icon: ImageVector? = null) {
    object Home : Screen("home", "Home", Icons.Default.Home)
    object Profile : Screen("profile", "Profile", Icons.Default.Person)
    object Notifications : Screen("notifications", "Notifications", Icons.Default.Notifications)
    object Departments : Screen("departments", "Departments", Icons.Default.List)

    // Dynamic Route for Event Details
    object EventDetails : Screen("event_details/{deptName}", "Event Details") {
        fun createRoute(deptName: String) = "event_details/$deptName"
    }
}

// -----------------------------------------------------------
// 2. Main App Composable (Navigation Logic)
// -----------------------------------------------------------
@Composable
fun CampusConnectApp() {
    val navController = rememberNavController()
    val drawerState = rememberDrawerState(initialValue = DrawerValue.Closed)
    val scope = rememberCoroutineScope()

    // Track current route to highlight correct items in Drawer/BottomBar
    val navBackStackEntry by navController.currentBackStackEntryAsState()
    val currentRoute = navBackStackEntry?.destination?.route

    // Define Menu Items
    val bottomNavItems = listOf(Screen.Home, Screen.Notifications, Screen.Profile)
    val drawerItems = listOf(Screen.Home, Screen.Departments, Screen.Profile)

    ModalNavigationDrawer(
        drawerState = drawerState,
        drawerContent = {
            ModalDrawerSheet {
                Spacer(Modifier.height(16.dp))
                Text("Campus Connect", modifier = Modifier.padding(16.dp), style = MaterialTheme.typography.headlineSmall)
                HorizontalDivider()

                drawerItems.forEach { item ->
                    NavigationDrawerItem(
                        label = { Text(item.title) },
                        selected = currentRoute == item.route,
                        icon = { Icon(item.icon!!, contentDescription = null) },
                        onClick = {
                            // Helper for Side Menu Navigation
                            navigateToSingleTop(navController, item.route)
                            scope.launch { drawerState.close() }
                        },
                        modifier = Modifier.padding(NavigationDrawerItemDefaults.ItemPadding)
                    )
                }

                // Logout Button
                NavigationDrawerItem(
                    label = { Text("Logout") },
                    selected = false,
                    icon = { Icon(Icons.Default.ExitToApp, contentDescription = null) },
                    onClick = { /* Handle Logout */ },
                    modifier = Modifier.padding(NavigationDrawerItemDefaults.ItemPadding)
                )
            }
        }
    ) {
        Scaffold(
            topBar = {
                CenterAlignedTopAppBar(
                    title = { Text("Campus Connect") },
                    navigationIcon = {
                        IconButton(onClick = { scope.launch { drawerState.open() } }) {
                            Icon(Icons.Default.Menu, contentDescription = "Menu")
                        }
                    }
                )
            },
            bottomBar = {
                // Check if current route is one of the bottom nav items to decide visibility
                // Logic: Show bottom bar only on main screens (Home, Profile, Notifications)
                val isBottomBarVisible = bottomNavItems.any { it.route == currentRoute }

                if (isBottomBarVisible) {
                    NavigationBar {
                        bottomNavItems.forEach { item ->
                            NavigationBarItem(
                                icon = { Icon(item.icon!!, contentDescription = item.title) },
                                label = { Text(item.title) },
                                selected = currentRoute == item.route,
                                onClick = { navigateToSingleTop(navController, item.route) }
                            )
                        }
                    }
                }
            }
        ) { innerPadding ->
            // Navigation Host
            NavHost(
                navController = navController,
                startDestination = Screen.Home.route,
                modifier = Modifier.padding(innerPadding)
            ) {
                composable(Screen.Home.route) { HomeScreen() }
                composable(Screen.Profile.route) { ProfileScreen() }
                composable(Screen.Notifications.route) { NotificationsScreen() }

                // Departments Screen
                composable(Screen.Departments.route) {
                    DepartmentsScreen(
                        onDepartmentClick = { deptName ->
                            // Navigate to Event Details (Pushes to Back Stack)
                            navController.navigate(Screen.EventDetails.createRoute(deptName))
                        }
                    )
                }

                // Event Details Screen (Accepts Arguments)
                composable(Screen.EventDetails.route) { backStackEntry ->
                    val deptName = backStackEntry.arguments?.getString("deptName")
                    EventDetailsScreen(departmentName = deptName)
                }
            }
        }
    }
}

// -----------------------------------------------------------
// 3. Navigation Helper Function
// -----------------------------------------------------------
fun navigateToSingleTop(navController: androidx.navigation.NavController, route: String) {
    navController.navigate(route) {
        popUpTo(navController.graph.findStartDestination().id) {
            saveState = true
        }
        launchSingleTop = true
        restoreState = true
    }
}

// -----------------------------------------------------------
// 4. Screen Composables
// -----------------------------------------------------------

@Composable
fun HomeScreen() {
    Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
        Text("Home Screen", style = MaterialTheme.typography.headlineMedium)
    }
}

@Composable
fun ProfileScreen() {
    Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
        Text("My Profile", style = MaterialTheme.typography.headlineMedium)
    }
}

@Composable
fun NotificationsScreen() {
    Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
        Text("Notifications", style = MaterialTheme.typography.headlineMedium)
    }
}

@Composable
fun DepartmentsScreen(onDepartmentClick: (String) -> Unit) {
    Column(
        modifier = Modifier.fillMaxSize().padding(16.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.Center
    ) {
        Text("Departments", style = MaterialTheme.typography.headlineMedium, modifier = Modifier.padding(bottom = 24.dp))

        Button(
            onClick = { onDepartmentClick("Computer Science") },
            modifier = Modifier.fillMaxWidth().padding(8.dp)
        ) {
            Text("Computer Science")
        }

        Button(
            onClick = { onDepartmentClick("Management Studies") },
            modifier = Modifier.fillMaxWidth().padding(8.dp)
        ) {
            Text("Management Studies")
        }

        Button(
            onClick = { onDepartmentClick("Data Science") },
            modifier = Modifier.fillMaxWidth().padding(8.dp)
        ) {
            Text("Data Science")
        }
    }
}

@Composable
fun EventDetailsScreen(departmentName: String?) {
    Column(
        modifier = Modifier.fillMaxSize(),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.Center
    ) {
        Text("Event Details", style = MaterialTheme.typography.headlineLarge)
        Spacer(modifier = Modifier.height(16.dp))
        Text("Hosting Department:", style = MaterialTheme.typography.titleMedium)
        Text("$departmentName", style = MaterialTheme.typography.headlineSmall, color = MaterialTheme.colorScheme.primary)
        Spacer(modifier = Modifier.height(24.dp))
        Card(modifier = Modifier.padding(16.dp)) {
            Column(modifier = Modifier.padding(16.dp)) {
                Text("Upcoming Hackathon 2026")
                Text("Venue: Main Auditorium")
                Text("Time: 10:00 AM")
            }
        }
    }
}