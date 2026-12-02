package com.sujoy.aashraysetusuperadmin.Presentation.Navigation

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.navigation.NavHostController
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.toRoute
import com.sujoy.aashraysetusuperadmin.Presentation.Screens.Auth.LoginScreen
import com.sujoy.aashraysetusuperadmin.Presentation.Screens.CareHome.CareHomeFormScreen
import com.sujoy.aashraysetusuperadmin.Presentation.Screens.CareHome.CareHomeListScreen
import com.sujoy.aashraysetusuperadmin.Presentation.Screens.Dashboard.DashboardScreen
import com.sujoy.aashraysetusuperadmin.Presentation.Screens.HomeAdmin.HomeAdminFormScreen
import com.sujoy.aashraysetusuperadmin.Presentation.Screens.HomeAdmin.HomeAdminListScreen
import com.sujoy.aashraysetusuperadmin.Presentation.Screens.Inspector.InspectorFormScreen
import com.sujoy.aashraysetusuperadmin.Presentation.Screens.Inspector.InspectorListScreen
import com.sujoy.aashraysetusuperadmin.Presentation.Screens.Room.RoomFormScreen
import com.sujoy.aashraysetusuperadmin.Presentation.Screens.Room.RoomListScreen
import com.sujoy.aashraysetusuperadmin.Presentation.State.Auth.AuthSessionState
import com.sujoy.aashraysetusuperadmin.Presentation.ViewModel.AuthViewModel
import com.sujoy.aashraysetusuperadmin.ui.components.ErrorView
import com.sujoy.aashraysetusuperadmin.ui.components.SplashContent

@Composable
fun App(
    modifier: Modifier = Modifier,
    navController: NavHostController
) {
    val authViewModel: AuthViewModel = hiltViewModel()
    val sessionState by authViewModel.authSessionState.collectAsState()

    NavHost(
        navController = navController,
        startDestination = SuperAdminRoutes.SplashScreen,
        modifier = modifier
    ) {

        // ---------------- Splash ----------------
        composable<SuperAdminRoutes.SplashScreen> {
            LaunchedEffect(Unit) {
                authViewModel.restoreSession()
            }

            when (val state = sessionState) {
                AuthSessionState.Loading -> {
                    SplashContent(
                        appName = "Aashray Setu",
                        message = "Checking your session..."
                    )
                }

                AuthSessionState.Unauthenticated -> {
                    LaunchedEffect(state) {
                        navController.navigate(SuperAdminRoutes.LoginScreen) {
                            popUpTo<SuperAdminRoutes.SplashScreen> {
                                inclusive = true
                            }
                            launchSingleTop = true
                        }
                    }
                }

                is AuthSessionState.Authenticated -> {
                    LaunchedEffect(state.user.uid) {
                        navController.navigate(SuperAdminRoutes.DashboardScreen) {
                            popUpTo<SuperAdminRoutes.SplashScreen> {
                                inclusive = true
                            }
                            launchSingleTop = true
                        }
                    }
                }

                is AuthSessionState.Error -> {
                    Box(
                        modifier = Modifier
                            .fillMaxSize()
                            .background(MaterialTheme.colorScheme.background),
                        contentAlignment = Alignment.Center
                    ) {
                        ErrorView(
                            message = state.message,
                            onRetry = { authViewModel.restoreSession() }
                        )
                    }
                }
            }
        }

        // ---------------- Login ----------------
        composable<SuperAdminRoutes.LoginScreen> {
            LoginScreen(
                viewModel = authViewModel,
                onLoginSuccess = {
                    navController.navigate(SuperAdminRoutes.DashboardScreen) {
                        popUpTo<SuperAdminRoutes.LoginScreen> {
                            inclusive = true
                        }
                        launchSingleTop = true
                    }
                }
            )
        }

        // ---------------- Dashboard ----------------
        composable<SuperAdminRoutes.DashboardScreen> {
            val user = (sessionState as? AuthSessionState.Authenticated)?.user

            if (user != null) {
                DashboardScreen(
                    user = user,
                    onOpenCareHomes = {
                        navController.navigate(SuperAdminRoutes.CareHomeListScreen)
                    },
                    onOpenHomeAdmins = {
                        navController.navigate(SuperAdminRoutes.HomeAdminListScreen)
                    },
                    onOpenInspectors = {
                        navController.navigate(SuperAdminRoutes.InspectorListScreen)
                    },
                    onLogout = {
                        authViewModel.logout()

                        navController.navigate(SuperAdminRoutes.LoginScreen) {
                            popUpTo(0) {
                                inclusive = true
                            }
                            launchSingleTop = true
                        }
                    }
                )
            }
        }

        // ---------------- Care homes ----------------
        composable<SuperAdminRoutes.CareHomeListScreen> {
            CareHomeListScreen(
                onBack = { navController.popBackStack() },
                onAdd = {
                    navController.navigate(SuperAdminRoutes.CareHomeFormScreen())
                },
                onEdit = { careHomeId ->
                    navController.navigate(
                        SuperAdminRoutes.CareHomeFormScreen(careHomeId)
                    )
                },
                onRooms = { careHomeId ->
                    navController.navigate(
                        SuperAdminRoutes.RoomListScreen(careHomeId)
                    )
                }
            )
        }

        composable<SuperAdminRoutes.CareHomeFormScreen> {
            CareHomeFormScreen(
                onBack = { navController.popBackStack() },
                onSaved = { navController.popBackStack() }
            )
        }

        // ---------------- Home admins ----------------
        composable<SuperAdminRoutes.HomeAdminListScreen> {
            HomeAdminListScreen(
                onBack = { navController.popBackStack() },
                onAdd = {
                    navController.navigate(SuperAdminRoutes.HomeAdminFormScreen)
                }
            )
        }

        composable<SuperAdminRoutes.HomeAdminFormScreen> {
            HomeAdminFormScreen(
                onBack = { navController.popBackStack() },
                onDone = { navController.popBackStack() }
            )
        }

        // ---------------- Rooms and beds ----------------
        composable<SuperAdminRoutes.RoomListScreen> { entry ->
            val route = entry.toRoute<SuperAdminRoutes.RoomListScreen>()

            RoomListScreen(
                onBack = { navController.popBackStack() },
                onAdd = {
                    navController.navigate(
                        SuperAdminRoutes.RoomFormScreen(route.careHomeId)
                    )
                },
                onEdit = { roomId ->
                    navController.navigate(
                        SuperAdminRoutes.RoomFormScreen(route.careHomeId, roomId)
                    )
                }
            )
        }

        composable<SuperAdminRoutes.RoomFormScreen> {
            RoomFormScreen(
                onBack = { navController.popBackStack() },
                onSaved = { navController.popBackStack() }
            )
        }

        // ---------------- Inspectors ----------------
        composable<SuperAdminRoutes.InspectorListScreen> {
            InspectorListScreen(
                onBack = { navController.popBackStack() },
                onAdd = {
                    navController.navigate(SuperAdminRoutes.InspectorFormScreen)
                }
            )
        }

        composable<SuperAdminRoutes.InspectorFormScreen> {
            InspectorFormScreen(
                onBack = { navController.popBackStack() },
                onDone = { navController.popBackStack() }
            )
        }
    }
}