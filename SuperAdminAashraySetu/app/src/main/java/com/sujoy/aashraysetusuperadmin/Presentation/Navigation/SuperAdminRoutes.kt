package com.sujoy.aashraysetusuperadmin.Presentation.Navigation

import kotlinx.serialization.Serializable

sealed class SuperAdminRoutes {

    @Serializable
    data object SplashScreen : SuperAdminRoutes()

    @Serializable
    data object LoginScreen : SuperAdminRoutes()

    @Serializable
    data object DashboardScreen : SuperAdminRoutes()

    @Serializable
    data object CareHomeListScreen : SuperAdminRoutes()

    @Serializable
    data class CareHomeFormScreen(
        val careHomeId: String? = null
    ) : SuperAdminRoutes()

    @Serializable
    data object HomeAdminListScreen : SuperAdminRoutes()

    @Serializable
    data object HomeAdminFormScreen : SuperAdminRoutes()

    @Serializable
    data class RoomListScreen(
        val careHomeId: String
    ) : SuperAdminRoutes()

    @Serializable
    data class RoomFormScreen(
        val careHomeId: String,
        val roomId: String? = null
    ) : SuperAdminRoutes()

    @Serializable
    data object InspectorListScreen : SuperAdminRoutes()

    @Serializable
    data object InspectorFormScreen : SuperAdminRoutes()
}