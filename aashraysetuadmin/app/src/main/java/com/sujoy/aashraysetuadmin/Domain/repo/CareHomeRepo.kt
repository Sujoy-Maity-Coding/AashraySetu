package com.sujoy.aashraysetuadmin.Domain.repo

import com.sujoy.aashraysetuadmin.Common.ResultState
import com.sujoy.aashraysetuadmin.Domain.model.CareHome
import kotlinx.coroutines.flow.Flow

interface CareHomeRepo {

    /** Live updates of the admin's own home. */
    fun observeCareHome(careHomeId: String): Flow<ResultState<CareHome>>
}