package com.sujoy.aashraysetuinspector.Domain.repo

import com.sujoy.aashraysetuinspector.Common.ResultState
import com.sujoy.aashraysetuinspector.Domain.model.InspectionInput
import com.sujoy.aashraysetuinspector.Domain.model.InspectionRecord
import kotlinx.coroutines.flow.Flow

interface InspectionRepo {

    /** Saves the inspection and returns its total score (1 to 5). */
    fun submitInspection(
        input: InspectionInput,
        submittedAt: Long
    ): Flow<ResultState<Double>>

    /** Live list of a home's inspections, newest first. */
    fun observeInspections(
        careHomeId: String
    ): Flow<ResultState<List<InspectionRecord>>>
}