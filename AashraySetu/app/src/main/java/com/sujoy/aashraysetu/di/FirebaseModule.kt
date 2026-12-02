package com.sujoy.aashraysetu.di

import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.firestore.FirebaseFirestore
import com.sujoy.aashraysetu.Data.Repo.AuthRepoImpl
import com.sujoy.aashraysetu.Data.Repo.CareHomeRepoImpl
import com.sujoy.aashraysetu.Data.Repo.LocationRepoImpl
import com.sujoy.aashraysetu.Data.Repo.VisitRepoImpl
import com.sujoy.aashraysetu.Domain.repo.AuthRepo
import com.sujoy.aashraysetu.Domain.repo.CareHomeRepo
import com.sujoy.aashraysetu.Domain.repo.LocationRepo
import com.sujoy.aashraysetu.Domain.repo.VisitRepo
import dagger.Binds
import dagger.Module
import dagger.Provides
import dagger.hilt.InstallIn
import dagger.hilt.components.SingletonComponent
import javax.inject.Singleton
import com.sujoy.aashraysetu.Data.Repo.ReviewRepoImpl
import com.sujoy.aashraysetu.Domain.repo.ReviewRepo
import com.sujoy.aashraysetu.Data.Repo.AdmissionEnquiryRepoImpl
import com.sujoy.aashraysetu.Domain.repo.AdmissionEnquiryRepo
import com.sujoy.aashraysetu.Presentation.Navigation.AashraySetuRoutes

@Module
@InstallIn(SingletonComponent::class)
object FirebaseModule {

    @Provides
    @Singleton
    fun provideFirebaseAuth(): FirebaseAuth =
        FirebaseAuth.getInstance()

    @Provides
    @Singleton
    fun provideFirestore(): FirebaseFirestore =
        FirebaseFirestore.getInstance()
}

@Module
@InstallIn(SingletonComponent::class)
abstract class RepositoryModule {

    @Binds
    @Singleton
    abstract fun bindAuthRepo(
        authRepoImpl: AuthRepoImpl
    ): AuthRepo

    @Binds
    @Singleton
    abstract fun bindCareHomeRepo(
        careHomeRepoImpl: CareHomeRepoImpl
    ): CareHomeRepo

    @Binds
    @Singleton
    abstract fun bindLocationRepo(
        locationRepoImpl: LocationRepoImpl
    ): LocationRepo

    @Binds
    @Singleton
    abstract fun bindVisitRepo(
        visitRepoImpl: VisitRepoImpl
    ): VisitRepo

    @Binds
    @Singleton
    abstract fun bindReviewRepo(
        reviewRepoImpl: ReviewRepoImpl
    ): ReviewRepo

    @Binds
    @Singleton
    abstract fun bindAdmissionEnquiryRepo(
        admissionEnquiryRepoImpl: AdmissionEnquiryRepoImpl
    ): AdmissionEnquiryRepo
}