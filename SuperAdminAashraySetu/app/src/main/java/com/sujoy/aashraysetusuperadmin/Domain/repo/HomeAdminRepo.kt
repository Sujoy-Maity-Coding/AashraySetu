package com.sujoy.aashraysetusuperadmin.Domain.repo

import com.sujoy.aashraysetusuperadmin.Common.ResultState
import com.sujoy.aashraysetusuperadmin.Domain.model.NewHomeAdmin
import com.sujoy.aashraysetusuperadmin.Domain.model.StaffUser
import kotlinx.coroutines.flow.Flow

interface HomeAdminRepo {

    /** Live list of all Home Admin accounts. */
    fun getHomeAdmins(): Flow<ResultState<List<StaffUser>>>

    /** Returns the new account's uid. */
    fun createHomeAdmin(input: NewHomeAdmin): Flow<ResultState<String>>

    fun setAdminActive(uid: String, active: Boolean): Flow<ResultState<Boolean>>
}