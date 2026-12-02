package com.sujoy.aashraysetuinspector.Domain.repo

import com.sujoy.aashraysetuinspector.Common.ResultState
import com.sujoy.aashraysetuinspector.Domain.model.GpsFix
import kotlinx.coroutines.flow.Flow

interface LocationRepo {

    fun getCurrentLocation(): Flow<ResultState<GpsFix>>
}