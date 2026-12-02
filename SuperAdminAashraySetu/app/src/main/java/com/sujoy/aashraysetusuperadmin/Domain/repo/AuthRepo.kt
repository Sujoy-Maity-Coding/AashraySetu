package com.sujoy.aashraysetusuperadmin.Domain.repo

import com.sujoy.aashraysetusuperadmin.Common.ResultState
import com.sujoy.aashraysetusuperadmin.Domain.model.StaffUser
import kotlinx.coroutines.flow.Flow

interface AuthRepo {

    fun login(email: String, password: String): Flow<ResultState<StaffUser>>

    /** Success(null) means nobody is logged in. */
    fun getCurrentUser(): Flow<ResultState<StaffUser?>>

    fun logout()
}