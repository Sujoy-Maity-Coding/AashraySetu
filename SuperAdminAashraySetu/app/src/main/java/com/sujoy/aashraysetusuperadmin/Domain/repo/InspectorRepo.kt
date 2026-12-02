package com.sujoy.aashraysetusuperadmin.Domain.repo

import com.sujoy.aashraysetusuperadmin.Common.ResultState
import com.sujoy.aashraysetusuperadmin.Domain.model.NewInspector
import com.sujoy.aashraysetusuperadmin.Domain.model.StaffUser
import kotlinx.coroutines.flow.Flow

interface InspectorRepo {

    /** Live list of all inspector accounts. */
    fun getInspectors(): Flow<ResultState<List<StaffUser>>>

    /** Returns the new account's uid. */
    fun createInspector(input: NewInspector): Flow<ResultState<String>>

    fun setActive(uid: String, active: Boolean): Flow<ResultState<Boolean>>

    fun updateAssignedHomes(
        uid: String,
        homeIds: List<String>
    ): Flow<ResultState<String>>
}