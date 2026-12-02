package com.sujoy.aashraysetuadmin.Domain.UseCase.Resident

import com.sujoy.aashraysetuadmin.Common.ResultState
import com.sujoy.aashraysetuadmin.Domain.repo.ResidentRepo
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.flowOf
import javax.inject.Inject

class DischargeResidentUseCase @Inject constructor(
    private val repo: ResidentRepo
) {
    operator fun invoke(
        careHomeId: String,
        residentId: String,
        note: String
    ): Flow<ResultState<String>> {

        val cleanNote = note.trim()

        if (cleanNote.length !in 3..300) {
            return flowOf(
                ResultState.Error(
                    "Write the reason for leaving (3 to 300 characters), " +
                            "for example: went home with family."
                )
            )
        }

        return repo.dischargeResident(careHomeId, residentId, cleanNote)
    }
}