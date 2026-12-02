package com.sujoy.aashraysetuadmin.Presentation.Navigation

import kotlinx.serialization.Serializable

sealed class HomeAdminRoutes {

    @Serializable
    data object SplashScreen : HomeAdminRoutes()

    @Serializable
    data object LoginScreen : HomeAdminRoutes()

    @Serializable
    data object DashboardScreen : HomeAdminRoutes()

    @Serializable
    data class EnquiryListScreen(
        val careHomeId: String
    ) : HomeAdminRoutes()

    @Serializable
    data class ResidentListScreen(
        val careHomeId: String
    ) : HomeAdminRoutes()

    @Serializable
    data class AdmitScreen(
        val careHomeId: String
    ) : HomeAdminRoutes()

    @Serializable
    data class ActionListScreen(
        val careHomeId: String
    ) : HomeAdminRoutes()
}