
package com.sujoy.aashraysetu.Presentation.Navigation

import kotlinx.serialization.Serializable

sealed class AashraySetuRoutes {

    @Serializable
    data object AuthScreen : AashraySetuRoutes()

    @Serializable
    data object ProfileScreen : AashraySetuRoutes()

    @Serializable
    data object HomeScreen : AashraySetuRoutes()

    @Serializable
    data object SplashScreen : AashraySetuRoutes()

    @Serializable
    data class CareHomeDetailScreen(
        val careHomeId: String
    ) : AashraySetuRoutes()

    @Serializable
    data class AdmissionEnquiryScreen(
        val careHomeId: String
    ) : AashraySetuRoutes()

    @Serializable
    data object MyActivityScreen : AashraySetuRoutes()
}