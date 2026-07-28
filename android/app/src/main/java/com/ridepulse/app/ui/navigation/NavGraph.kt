package com.ridepulse.app.ui.navigation

import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Scaffold
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import androidx.navigation.NavType
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.currentBackStackEntryAsState
import androidx.navigation.compose.rememberNavController
import androidx.navigation.navArgument
import com.ridepulse.app.ui.AppViewModelFactory
import com.ridepulse.app.ui.components.RidePulseBottomBar
import com.ridepulse.app.ui.screens.auth.LoginScreen
import com.ridepulse.app.ui.screens.auth.RegisterScreen
import com.ridepulse.app.ui.screens.bookings.BookingsScreen
import com.ridepulse.app.ui.screens.home.HomeScreen
import com.ridepulse.app.ui.screens.livetrack.LiveTrackHubScreen
import com.ridepulse.app.ui.screens.livetrack.LiveTrackScreen
import com.ridepulse.app.ui.screens.profile.ProfileScreen
import com.ridepulse.app.ui.screens.routes.RouteDetailScreen
import com.ridepulse.app.ui.screens.routes.RoutesScreen

sealed class Screen(val route: String) {
    data object Login : Screen("login")
    data object Register : Screen("register")
    data object Home : Screen("home")
    data object Routes : Screen("routes")
    data object RouteDetail : Screen("route_detail/{routeId}") {
        fun build(routeId: String) = "route_detail/$routeId"
    }
    data object Bookings : Screen("bookings")
    data object LiveTrackHub : Screen("live_track_hub")
    data object LiveTrack : Screen("live_track/{routeId}") {
        fun build(routeId: String) = "live_track/$routeId"
    }
    data object Profile : Screen("profile")
}

private val bottomBarRoutes = setOf(
    Screen.Home.route, Screen.Routes.route, Screen.Bookings.route,
    Screen.LiveTrackHub.route, Screen.Profile.route
)

@Composable
fun RidePulseNavGraph(factory: AppViewModelFactory, startLoggedIn: Boolean) {
    val navController = rememberNavController()
    val backStackEntry by navController.currentBackStackEntryAsState()
    val currentRoute = backStackEntry?.destination?.route

    Scaffold(
        bottomBar = {
            if (currentRoute in bottomBarRoutes) {
                RidePulseBottomBar(navController)
            }
        }
    ) { padding ->
        NavHost(
            navController = navController,
            startDestination = if (startLoggedIn) Screen.Home.route else Screen.Login.route,
            modifier = Modifier.padding(if (currentRoute in bottomBarRoutes) padding else androidx.compose.foundation.layout.PaddingValues(0.dp)),
        ) {
            composable(Screen.Login.route) {
                LoginScreen(
                    factory = factory,
                    onLoginSuccess = {
                        navController.navigate(Screen.Home.route) {
                            popUpTo(Screen.Login.route) { inclusive = true }
                        }
                    },
                    onNavigateToRegister = { navController.navigate(Screen.Register.route) }
                )
            }
            composable(Screen.Register.route) {
                RegisterScreen(
                    factory = factory,
                    onRegisterSuccess = {
                        navController.navigate(Screen.Home.route) {
                            popUpTo(Screen.Login.route) { inclusive = true }
                        }
                    },
                    onNavigateToLogin = { navController.popBackStack() }
                )
            }
            composable(Screen.Home.route) {
                HomeScreen(factory = factory, onOpenRoute = { navController.navigate(Screen.RouteDetail.build(it)) })
            }
            composable(Screen.Routes.route) {
                RoutesScreen(factory = factory, onOpenRoute = { navController.navigate(Screen.RouteDetail.build(it)) })
            }
            composable(
                Screen.RouteDetail.route,
                arguments = listOf(navArgument("routeId") { type = NavType.StringType })
            ) { entry ->
                val routeId = entry.arguments?.getString("routeId").orEmpty()
                RouteDetailScreen(
                    routeId = routeId,
                    factory = factory,
                    onBack = { navController.popBackStack() },
                    onBooked = { bookedRouteId ->
                        navController.navigate(Screen.LiveTrack.build(bookedRouteId))
                    }
                )
            }
            composable(Screen.Bookings.route) {
                BookingsScreen(factory = factory)
            }
            composable(Screen.LiveTrackHub.route) {
                LiveTrackHubScreen(factory = factory, onTrackRoute = { navController.navigate(Screen.LiveTrack.build(it)) })
            }
            composable(
                Screen.LiveTrack.route,
                arguments = listOf(navArgument("routeId") { type = NavType.StringType })
            ) { entry ->
                val routeId = entry.arguments?.getString("routeId").orEmpty()
                LiveTrackScreen(routeId = routeId, factory = factory, onBack = { navController.popBackStack() })
            }
            composable(Screen.Profile.route) {
                ProfileScreen(
                    factory = factory,
                    onLoggedOut = {
                        navController.navigate(Screen.Login.route) {
                            popUpTo(0)
                        }
                    }
                )
            }
        }
    }
}
