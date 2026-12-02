package com.sujoy.aashraysetuinspector.Presentation.Navigation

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
import com.sujoy.aashraysetuinspector.Presentation.Screens.Action.FollowUpScreen
import com.sujoy.aashraysetuinspector.Presentation.Screens.Auth.LoginScreen
import com.sujoy.aashraysetuinspector.Presentation.Screens.Dashboard.DashboardScreen
import com.sujoy.aashraysetuinspector.Presentation.Screens.Inspection.InspectionHistoryScreen
import com.sujoy.aashraysetuinspector.Presentation.Screens.Inspection.InspectionScreen
import com.sujoy.aashraysetuinspector.Presentation.State.Auth.AuthSessionState
import com.sujoy.aashraysetuinspector.Presentation.ViewModel.AuthViewModel
import com.sujoy.aashraysetuinspector.ui.components.ErrorView
import com.sujoy.aashraysetuinspector.ui.components.SplashContent

@Composable
fun App(
    modifier: Modifier = Modifier,
    navController: NavHostController
) {
    val authViewModel: AuthViewModel = hiltViewModel()
    val sessionState by authViewModel.authSessionState.collectAsState()

    NavHost(
        navController = navController,
        startDestination = InspectorRoutes.SplashScreen,
        modifier = modifier
    ) {

        // ---------------- Splash ----------------
        composable<InspectorRoutes.SplashScreen> {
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
                        navController.navigate(InspectorRoutes.LoginScreen) {
                            popUpTo<InspectorRoutes.SplashScreen> {
                                inclusive = true
                            }
                            launchSingleTop = true
                        }
                    }
                }

                is AuthSessionState.Authenticated -> {
                    LaunchedEffect(state.user.uid) {
                        navController.navigate(InspectorRoutes.DashboardScreen) {
                            popUpTo<InspectorRoutes.SplashScreen> {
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
        composable<InspectorRoutes.LoginScreen> {
            LoginScreen(
                viewModel = authViewModel,
                onLoginSuccess = {
                    navController.navigate(InspectorRoutes.DashboardScreen) {
                        popUpTo<InspectorRoutes.LoginScreen> {
                            inclusive = true
                        }
                        launchSingleTop = true
                    }
                }
            )
        }

        // ---------------- Dashboard ----------------
        composable<InspectorRoutes.DashboardScreen> {
            val user = (sessionState as? AuthSessionState.Authenticated)?.user

            if (user != null) {
                DashboardScreen(
                    user = user,
                    onInspect = { careHomeId ->
                        navController.navigate(
                            InspectorRoutes.InspectionScreen(careHomeId)
                        )
                    },
                    onHistory = { careHomeId ->
                        navController.navigate(
                            InspectorRoutes.InspectionHistoryScreen(careHomeId)
                        )
                    },
                    onOpenFollowUps = {
                        navController.navigate(InspectorRoutes.FollowUpScreen)
                    },
                    onLogout = {
                        authViewModel.logout()

                        navController.navigate(InspectorRoutes.LoginScreen) {
                            popUpTo(0) {
                                inclusive = true
                            }
                            launchSingleTop = true
                        }
                    }
                )
            }
        }

        // ---------------- Inspection ----------------
        composable<InspectorRoutes.InspectionScreen> {
            InspectionScreen(
                onBack = { navController.popBackStack() },
                onDone = { navController.popBackStack() }
            )
        }

        // ---------------- History ----------------
        composable<InspectorRoutes.InspectionHistoryScreen> {
            InspectionHistoryScreen(
                onBack = { navController.popBackStack() }
            )
        }

        // ---------------- Follow-ups ----------------
        composable<InspectorRoutes.FollowUpScreen> {
            FollowUpScreen(
                onBack = { navController.popBackStack() }
            )
        }
    }
}