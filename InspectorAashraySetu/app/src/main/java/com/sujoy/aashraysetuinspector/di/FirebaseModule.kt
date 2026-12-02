package com.sujoy.aashraysetuinspector.di

import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.firestore.FirebaseFirestore
import com.sujoy.aashraysetuinspector.Data.Repo.AuthRepoImpl
import com.sujoy.aashraysetuinspector.Data.Repo.CareHomeRepoImpl
import com.sujoy.aashraysetuinspector.Data.Repo.CorrectiveActionRepoImpl
import com.sujoy.aashraysetuinspector.Data.Repo.InspectionRepoImpl
import com.sujoy.aashraysetuinspector.Data.Repo.LocationRepoImpl
import com.sujoy.aashraysetuinspector.Domain.repo.AuthRepo
import com.sujoy.aashraysetuinspector.Domain.repo.CareHomeRepo
import com.sujoy.aashraysetuinspector.Domain.repo.CorrectiveActionRepo
import com.sujoy.aashraysetuinspector.Domain.repo.InspectionRepo
import com.sujoy.aashraysetuinspector.Domain.repo.LocationRepo
import dagger.Binds
import dagger.Module
import dagger.Provides
import dagger.hilt.InstallIn
import dagger.hilt.components.SingletonComponent
import javax.inject.Singleton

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
    abstract fun bindAuthRepo(impl: AuthRepoImpl): AuthRepo

    @Binds
    @Singleton
    abstract fun bindCareHomeRepo(impl: CareHomeRepoImpl): CareHomeRepo

    @Binds
    @Singleton
    abstract fun bindLocationRepo(impl: LocationRepoImpl): LocationRepo

    @Binds
    @Singleton
    abstract fun bindInspectionRepo(impl: InspectionRepoImpl): InspectionRepo

    @Binds
    @Singleton
    abstract fun bindCorrectiveActionRepo(
        impl: CorrectiveActionRepoImpl
    ): CorrectiveActionRepo
}