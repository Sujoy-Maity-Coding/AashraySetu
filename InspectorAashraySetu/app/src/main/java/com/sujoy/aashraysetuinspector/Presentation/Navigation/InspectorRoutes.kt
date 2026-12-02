package com.sujoy.aashraysetuinspector.Presentation.Navigation

import kotlinx.serialization.Serializable

sealed class InspectorRoutes {

    @Serializable
    data object SplashScreen : InspectorRoutes()

    @Serializable
    data object LoginScreen : InspectorRoutes()

    @Serializable
    data object DashboardScreen : InspectorRoutes()

    @Serializable
    data class InspectionScreen(
        val careHomeId: String
    ) : InspectorRoutes()

    @Serializable
    data class InspectionHistoryScreen(
        val careHomeId: String
    ) : InspectorRoutes()

    @Serializable
    data object FollowUpScreen : InspectorRoutes()
}