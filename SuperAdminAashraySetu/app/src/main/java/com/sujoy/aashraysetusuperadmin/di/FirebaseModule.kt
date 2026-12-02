package com.sujoy.aashraysetusuperadmin.di

import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.firestore.FirebaseFirestore
import com.google.firebase.functions.FirebaseFunctions
import com.sujoy.aashraysetusuperadmin.Data.Repo.AuthRepoImpl
import com.sujoy.aashraysetusuperadmin.Data.Repo.CareHomeRepoImpl
import com.sujoy.aashraysetusuperadmin.Data.Repo.HomeAdminRepoImpl
import com.sujoy.aashraysetusuperadmin.Data.Repo.InspectorRepoImpl
import com.sujoy.aashraysetusuperadmin.Data.Repo.RoomRepoImpl
import com.sujoy.aashraysetusuperadmin.Domain.repo.AuthRepo
import com.sujoy.aashraysetusuperadmin.Domain.repo.CareHomeRepo
import com.sujoy.aashraysetusuperadmin.Domain.repo.HomeAdminRepo
import com.sujoy.aashraysetusuperadmin.Domain.repo.InspectorRepo
import com.sujoy.aashraysetusuperadmin.Domain.repo.RoomRepo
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

    @Provides
    @Singleton
    fun provideFirebaseFunctions(): FirebaseFunctions =
        FirebaseFunctions.getInstance("us-central1")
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
    abstract fun bindHomeAdminRepo(impl: HomeAdminRepoImpl): HomeAdminRepo

    @Binds
    @Singleton
    abstract fun bindRoomRepo(impl: RoomRepoImpl): RoomRepo

    @Binds
    @Singleton
    abstract fun bindInspectorRepo(impl: InspectorRepoImpl): InspectorRepo
}