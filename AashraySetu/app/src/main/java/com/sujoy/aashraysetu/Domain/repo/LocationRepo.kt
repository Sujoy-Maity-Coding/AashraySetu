package com.sujoy.aashraysetu.Domain.repo

import com.sujoy.aashraysetu.Common.ResultState
import com.sujoy.aashraysetu.Domain.model.UserLocation
import kotlinx.coroutines.flow.Flow

interface LocationRepo {

    fun getCurrentLocation(): Flow<ResultState<UserLocation>>
}