package com.example.ui

import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Assignment
import androidx.compose.material.icons.filled.CalendarMonth
import androidx.compose.material.icons.filled.Category
import androidx.compose.material.icons.filled.Home
import androidx.compose.material.icons.filled.Info
import androidx.compose.material.icons.filled.MedicalServices
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.NavigationBarItemDefaults
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.LocalLayoutDirection
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.unit.LayoutDirection
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.navigation.NavType
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.currentBackStackEntryAsState
import androidx.navigation.compose.rememberNavController
import androidx.navigation.navArgument
import com.example.viewmodel.MedicalViewModel

// String Constants for routes
const val ROUTE_HOME = "home"
const val ROUTE_SPECIALTIES = "specialties"
const val ROUTE_BOOKING = "booking"
const val ROUTE_APPOINTMENTS = "appointments"
const val ROUTE_ABOUT = "about"

sealed class Screen(val route: String, val title: String, val icon: ImageVector) {
    object Home : Screen(ROUTE_HOME, "الرئيسية", Icons.Default.Home)
    object Specialties : Screen(ROUTE_SPECIALTIES, "العيادات", Icons.Default.Category)
    object Booking : Screen(ROUTE_BOOKING, "احجز الآن", Icons.Default.CalendarMonth)
    object Appointments : Screen(ROUTE_APPOINTMENTS, "حجوزاتي", Icons.Default.Assignment)
    object About : Screen(ROUTE_ABOUT, "عن المركز", Icons.Default.Info)
}

@Composable
fun MedicalAppContainer(
    viewModel: MedicalViewModel,
    modifier: Modifier = Modifier
) {
    // 1. FORCE ARABIC RIGHT-TO-LEFT (RTL) LOCALE FLOW SYSTEM-WIDE
    CompositionLocalProvider(LocalLayoutDirection provides LayoutDirection.Rtl) {
        val navController = rememberNavController()
        val navBackStackEntry by navController.currentBackStackEntryAsState()
        val currentRoute = navBackStackEntry?.destination?.route

        val items = listOf(
            Screen.Home,
            Screen.Specialties,
            Screen.Booking,
            Screen.Appointments,
            Screen.About
        )

        Scaffold(
            modifier = modifier.fillMaxSize(),
            bottomBar = {
                NavigationBar(
                    containerColor = MaterialTheme.colorScheme.surface,
                    tonalElevation = 0.dp,
                    modifier = Modifier.testTag("app_navigation_bar")
                ) {
                    items.forEach { screen ->
                        val isSelected = currentRoute == screen.route || 
                                (screen.route == ROUTE_SPECIALTIES && currentRoute?.startsWith(ROUTE_SPECIALTIES) == true)
                        
                        NavigationBarItem(
                            icon = {
                                Icon(
                                    imageVector = screen.icon,
                                    contentDescription = screen.title,
                                    modifier = Modifier.size(24.dp)
                                )
                            },
                            label = {
                                Text(
                                    text = screen.title,
                                    fontSize = 11.sp,
                                    lineHeight = 14.sp
                                )
                            },
                            selected = isSelected,
                            onClick = {
                                if (currentRoute != screen.route) {
                                    // Handle correct navigation backstack pop-up properties to avoid screen accumulation
                                    navController.navigate(screen.route) {
                                        popUpTo(ROUTE_HOME) { saveState = true }
                                        launchSingleTop = true
                                        restoreState = true
                                    }
                                }
                            },
                            colors = NavigationBarItemDefaults.colors(
                                selectedIconColor = Color.White,
                                selectedTextColor = androidx.compose.material3.MaterialTheme.colorScheme.primary,
                                indicatorColor = androidx.compose.material3.MaterialTheme.colorScheme.primary,
                                unselectedIconColor = Color.Gray,
                                unselectedTextColor = Color.Gray
                            ),
                            modifier = Modifier.testTag("nav_item_${screen.route}")
                        )
                    }
                }
            }
        ) { innerPadding ->
            // NavHost mapping routes to Composables
            NavHost(
                navController = navController,
                startDestination = ROUTE_HOME,
                modifier = Modifier.padding(innerPadding)
            ) {
                composable(ROUTE_HOME) {
                    HomeScreen(
                        viewModel = viewModel,
                        onNavigateToBooking = {
                            viewModel.resetForm()
                            navController.navigate(ROUTE_BOOKING)
                        },
                        onNavigateToSpecialties = { specId ->
                            if (specId != null) {
                                navController.navigate("$ROUTE_SPECIALTIES?specId=$specId")
                            } else {
                                navController.navigate(ROUTE_SPECIALTIES)
                            }
                        },
                        onNavigateToAppointments = {
                            navController.navigate(ROUTE_APPOINTMENTS)
                        },
                        onNavigateToAbout = {
                            navController.navigate(ROUTE_ABOUT)
                        }
                    )
                }

                composable(
                    route = "$ROUTE_SPECIALTIES?specId={specId}",
                    arguments = listOf(
                        navArgument("specId") {
                            type = NavType.StringType
                            nullable = true
                            defaultValue = null
                        }
                    )
                ) { backStackEntry ->
                    val specId = backStackEntry.arguments?.getString("specId")
                    SpecialtiesScreen(
                        viewModel = viewModel,
                        initialSpecialtyId = specId,
                        onNavigateToBooking = {
                            navController.navigate(ROUTE_BOOKING)
                        }
                    )
                }

                // Standard Specialties route without args
                composable(ROUTE_SPECIALTIES) {
                    SpecialtiesScreen(
                        viewModel = viewModel,
                        initialSpecialtyId = null,
                        onNavigateToBooking = {
                            navController.navigate(ROUTE_BOOKING)
                        }
                    )
                }

                composable(ROUTE_BOOKING) {
                    BookingScreen(
                        viewModel = viewModel,
                        onBookingSuccess = {
                            // Redirect to My Appointments upon successful booking
                            navController.navigate(ROUTE_APPOINTMENTS) {
                                popUpTo(ROUTE_HOME)
                            }
                        }
                    )
                }

                composable(ROUTE_APPOINTMENTS) {
                    AppointmentsScreen(
                        viewModel = viewModel,
                        onNavigateToBooking = {
                            viewModel.resetForm()
                            navController.navigate(ROUTE_BOOKING)
                        }
                    )
                }

                composable(ROUTE_ABOUT) {
                    AboutScreen(viewModel = viewModel)
                }
            }
        }
    }
}
