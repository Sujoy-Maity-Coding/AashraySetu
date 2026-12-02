package com.sujoy.aashraysetuadmin.Domain.repo

import com.sujoy.aashraysetuadmin.Common.ResultState
import com.sujoy.aashraysetuadmin.Domain.model.AdmitInput
import com.sujoy.aashraysetuadmin.Domain.model.Resident
import kotlinx.coroutines.flow.Flow

interface ResidentRepo {

    fun observeResidents(careHomeId: String): Flow<ResultState<List<Resident>>>

    /** Creates the resident, fills a bed, and closes the enquiry, together. */
    fun admitResident(input: AdmitInput): Flow<ResultState<String>>

    /** Marks the resident as discharged and frees the bed. */
    fun dischargeResident(
        careHomeId: String,
        residentId: String,
        note: String
    ): Flow<ResultState<String>>
}