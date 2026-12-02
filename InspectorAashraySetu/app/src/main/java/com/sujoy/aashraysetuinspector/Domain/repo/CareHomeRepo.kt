package com.sujoy.aashraysetuinspector.Domain.repo

import com.sujoy.aashraysetuinspector.Common.ResultState
import com.sujoy.aashraysetuinspector.Domain.model.CareHome
import kotlinx.coroutines.flow.Flow

interface CareHomeRepo {

    /** Live updates of the homes assigned to this inspector. */
    fun observeHomes(homeIds: List<String>): Flow<ResultState<List<CareHome>>>
}