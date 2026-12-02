package com.sujoy.aashraysetuadmin.Presentation.Navigation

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
import com.sujoy.aashraysetuadmin.Presentation.Screens.Action.ActionListScreen
import com.sujoy.aashraysetuadmin.Presentation.Screens.Auth.LoginScreen
import com.sujoy.aashraysetuadmin.Presentation.Screens.Dashboard.DashboardScreen
import com.sujoy.aashraysetuadmin.Presentation.Screens.Enquiry.EnquiryListScreen
import com.sujoy.aashraysetuadmin.Presentation.Screens.Resident.AdmitScreen
import com.sujoy.aashraysetuadmin.Presentation.Screens.Resident.ResidentListScreen
import com.sujoy.aashraysetuadmin.Presentation.State.Auth.AuthSessionState
import com.sujoy.aashraysetuadmin.Presentation.ViewModel.AuthViewModel
import com.sujoy.aashraysetuadmin.ui.components.ErrorView
import com.sujoy.aashraysetuadmin.ui.components.SplashContent

@Composable
fun App(
    modifier: Modifier = Modifier,
    navController: NavHostController
) {
    val authViewModel: AuthViewModel = hiltViewModel()
    val sessionState by authViewModel.authSessionState.collectAsState()

    NavHost(
        navController = navController,
        startDestination = HomeAdminRoutes.SplashScreen,
        modifier = modifier
    ) {

        // ---------------- Splash ----------------
        composable<HomeAdminRoutes.SplashScreen> {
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
                        navController.navigate(HomeAdminRoutes.LoginScreen) {
                            popUpTo<HomeAdminRoutes.SplashScreen> {
                                inclusive = true
                            }
                            launchSingleTop = true
                        }
                    }
                }

                is AuthSessionState.Authenticated -> {
                    LaunchedEffect(state.user.uid) {
                        navController.navigate(HomeAdminRoutes.DashboardScreen) {
                            popUpTo<HomeAdminRoutes.SplashScreen> {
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
        composable<HomeAdminRoutes.LoginScreen> {
            LoginScreen(
                viewModel = authViewModel,
                onLoginSuccess = {
                    navController.navigate(HomeAdminRoutes.DashboardScreen) {
                        popUpTo<HomeAdminRoutes.LoginScreen> {
                            inclusive = true
                        }
                        launchSingleTop = true
                    }
                }
            )
        }

        // ---------------- Dashboard ----------------
        composable<HomeAdminRoutes.DashboardScreen> {
            val user = (sessionState as? AuthSessionState.Authenticated)?.user

            if (user != null) {
                DashboardScreen(
                    user = user,
                    onOpenEnquiries = {
                        navController.navigate(
                            HomeAdminRoutes.EnquiryListScreen(user.careHomeId)
                        )
                    },
                    onOpenResidents = {
                        navController.navigate(
                            HomeAdminRoutes.ResidentListScreen(user.careHomeId)
                        )
                    },
                    onOpenActions = {
                        navController.navigate(
                            HomeAdminRoutes.ActionListScreen(user.careHomeId)
                        )
                    },
                    onLogout = {
                        authViewModel.logout()

                        navController.navigate(HomeAdminRoutes.LoginScreen) {
                            popUpTo(0) {
                                inclusive = true
                            }
                            launchSingleTop = true
                        }
                    }
                )
            }
        }

        // ---------------- Admission enquiries ----------------
        composable<HomeAdminRoutes.EnquiryListScreen> {
            EnquiryListScreen(
                onBack = { navController.popBackStack() }
            )
        }

        // ---------------- Residents ----------------
        composable<HomeAdminRoutes.ResidentListScreen> { entry ->
            val route = entry.toRoute<HomeAdminRoutes.ResidentListScreen>()

            ResidentListScreen(
                onBack = { navController.popBackStack() },
                onAdmit = {
                    navController.navigate(
                        HomeAdminRoutes.AdmitScreen(route.careHomeId)
                    )
                }
            )
        }

        composable<HomeAdminRoutes.AdmitScreen> {
            AdmitScreen(
                onBack = { navController.popBackStack() },
                onDone = { navController.popBackStack() }
            )
        }

        // ---------------- Corrective actions ----------------
        composable<HomeAdminRoutes.ActionListScreen> {
            ActionListScreen(
                onBack = { navController.popBackStack() }
            )
        }
    }
}