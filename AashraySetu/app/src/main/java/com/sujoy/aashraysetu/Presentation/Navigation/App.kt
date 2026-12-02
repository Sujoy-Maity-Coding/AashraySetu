package com.sujoy.aashraysetu.Presentation.Navigation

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
import com.sujoy.aashraysetu.Presentation.Screens.Activity.MyActivityScreen
import com.sujoy.aashraysetu.Presentation.Screens.Auth.AuthScreen
import com.sujoy.aashraysetu.Presentation.Screens.Detail.CareHomeDetailScreen
import com.sujoy.aashraysetu.Presentation.Screens.Enquiry.AdmissionEnquiryScreen
import com.sujoy.aashraysetu.Presentation.Screens.Home.HomeScreen
import com.sujoy.aashraysetu.Presentation.Screens.Profile.FamilyProfileScreen
import com.sujoy.aashraysetu.Presentation.State.Auth.AuthSessionState
import com.sujoy.aashraysetu.Presentation.ViewModel.AuthViewModel
import com.sujoy.aashraysetu.ui.components.ErrorView
import com.sujoy.aashraysetu.ui.components.SplashContent

@Composable
fun App(
    modifier: Modifier = Modifier,
    navController: NavHostController
) {
    val authViewModel: AuthViewModel = hiltViewModel()
    val sessionState by authViewModel.authSessionState.collectAsState()

    NavHost(
        navController = navController,
        startDestination = AashraySetuRoutes.SplashScreen,
        modifier = modifier
    ) {

        // ---------------- Splash ----------------
        composable<AashraySetuRoutes.SplashScreen> {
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
                        navController.navigate(AashraySetuRoutes.AuthScreen) {
                            popUpTo<AashraySetuRoutes.SplashScreen> {
                                inclusive = true
                            }
                            launchSingleTop = true
                        }
                    }
                }

                is AuthSessionState.Authenticated -> {
                    LaunchedEffect(state.user.uid, state.user.name) {
                        val destination =
                            if (state.user.name.isBlank()) {
                                AashraySetuRoutes.ProfileScreen
                            } else {
                                AashraySetuRoutes.HomeScreen
                            }

                        navController.navigate(destination) {
                            popUpTo<AashraySetuRoutes.SplashScreen> {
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
        composable<AashraySetuRoutes.AuthScreen> {
            AuthScreen(
                viewModel = authViewModel,
                onLoginSuccess = { user ->
                    val destination =
                        if (user.name.isBlank()) {
                            AashraySetuRoutes.ProfileScreen
                        } else {
                            AashraySetuRoutes.HomeScreen
                        }

                    navController.navigate(destination) {
                        popUpTo<AashraySetuRoutes.AuthScreen> {
                            inclusive = true
                        }
                        launchSingleTop = true
                    }
                }
            )
        }

        // ---------------- Profile ----------------
        composable<AashraySetuRoutes.ProfileScreen> {
            FamilyProfileScreen(
                viewModel = authViewModel,
                onProfileSaved = {
                    navController.navigate(AashraySetuRoutes.HomeScreen) {
                        popUpTo<AashraySetuRoutes.ProfileScreen> {
                            inclusive = true
                        }
                        launchSingleTop = true
                    }
                }
            )
        }

        // ---------------- Home list ----------------
        composable<AashraySetuRoutes.HomeScreen> {
            HomeScreen(
                onCareHomeClick = { careHomeId ->
                    navController.navigate(
                        AashraySetuRoutes.CareHomeDetailScreen(careHomeId)
                    )
                },
                onMyActivityClick = {
                    navController.navigate(AashraySetuRoutes.MyActivityScreen)
                },
                onLogout = {
                    authViewModel.logout()

                    navController.navigate(AashraySetuRoutes.AuthScreen) {
                        popUpTo(0) {
                            inclusive = true
                        }
                        launchSingleTop = true
                    }
                }
            )
        }

        // ---------------- Home detail ----------------
        composable<AashraySetuRoutes.CareHomeDetailScreen> {
            CareHomeDetailScreen(
                onBack = { navController.popBackStack() },
                onEnquire = { careHomeId ->
                    navController.navigate(
                        AashraySetuRoutes.AdmissionEnquiryScreen(careHomeId)
                    )
                }
            )
        }

        // ---------------- Admission enquiry ----------------
        composable<AashraySetuRoutes.AdmissionEnquiryScreen> {
            AdmissionEnquiryScreen(
                onBack = { navController.popBackStack() },
                onSubmitted = { navController.popBackStack() }
            )
        }

        // ---------------- My activity ----------------
        composable<AashraySetuRoutes.MyActivityScreen> {
            MyActivityScreen(
                onBack = { navController.popBackStack() }
            )
        }
    }
}