package com.sujoy.aashraysetu.Domain.repo

import com.sujoy.aashraysetu.Common.ResultState
import com.sujoy.aashraysetu.Domain.model.AdmissionEnquiry
import com.sujoy.aashraysetu.Domain.model.NewEnquiry
import kotlinx.coroutines.flow.Flow

interface AdmissionEnquiryRepo {

    fun submitEnquiry(
        request: NewEnquiry
    ): Flow<ResultState<AdmissionEnquiry>>

    fun getMyEnquiries(): Flow<ResultState<List<AdmissionEnquiry>>>
}