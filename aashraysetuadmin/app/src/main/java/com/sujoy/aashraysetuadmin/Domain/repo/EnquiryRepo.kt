package com.sujoy.aashraysetuadmin.Domain.repo

import com.sujoy.aashraysetuadmin.Common.ResultState
import com.sujoy.aashraysetuadmin.Domain.model.AdmissionEnquiry
import kotlinx.coroutines.flow.Flow

interface EnquiryRepo {

    /** Live list of all enquiries sent to this home. */
    fun observeEnquiries(
        careHomeId: String
    ): Flow<ResultState<List<AdmissionEnquiry>>>

    fun scheduleMeeting(
        enquiryId: String,
        meetingAt: Long,
        note: String
    ): Flow<ResultState<String>>

    fun declineEnquiry(
        enquiryId: String,
        reason: String
    ): Flow<ResultState<String>>
}