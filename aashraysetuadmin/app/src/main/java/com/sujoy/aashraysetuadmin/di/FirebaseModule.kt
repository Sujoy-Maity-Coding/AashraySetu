package com.sujoy.aashraysetuadmin.di

import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.firestore.FirebaseFirestore
import com.sujoy.aashraysetuadmin.Data.Repo.AuthRepoImpl
import com.sujoy.aashraysetuadmin.Data.Repo.CareHomeRepoImpl
import com.sujoy.aashraysetuadmin.Data.Repo.CorrectiveActionRepoImpl
import com.sujoy.aashraysetuadmin.Data.Repo.EnquiryRepoImpl
import com.sujoy.aashraysetuadmin.Data.Repo.ResidentRepoImpl
import com.sujoy.aashraysetuadmin.Data.Repo.RoomRepoImpl
import com.sujoy.aashraysetuadmin.Data.Repo.VisitCodeRepoImpl
import com.sujoy.aashraysetuadmin.Domain.repo.AuthRepo
import com.sujoy.aashraysetuadmin.Domain.repo.CareHomeRepo
import com.sujoy.aashraysetuadmin.Domain.repo.CorrectiveActionRepo
import com.sujoy.aashraysetuadmin.Domain.repo.EnquiryRepo
import com.sujoy.aashraysetuadmin.Domain.repo.ResidentRepo
import com.sujoy.aashraysetuadmin.Domain.repo.RoomRepo
import com.sujoy.aashraysetuadmin.Domain.repo.VisitCodeRepo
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
    abstract fun bindVisitCodeRepo(impl: VisitCodeRepoImpl): VisitCodeRepo

    @Binds
    @Singleton
    abstract fun bindEnquiryRepo(impl: EnquiryRepoImpl): EnquiryRepo

    @Binds
    @Singleton
    abstract fun bindRoomRepo(impl: RoomRepoImpl): RoomRepo

    @Binds
    @Singleton
    abstract fun bindResidentRepo(impl: ResidentRepoImpl): ResidentRepo

    @Binds
    @Singleton
    abstract fun bindCorrectiveActionRepo(
        impl: CorrectiveActionRepoImpl
    ): CorrectiveActionRepo
}