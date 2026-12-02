package com.sujoy.aashraysetuadmin.Domain.UseCase.Resident

import com.sujoy.aashraysetuadmin.Common.ResultState
import com.sujoy.aashraysetuadmin.Domain.model.AdmitInput
import com.sujoy.aashraysetuadmin.Domain.model.CareNeed
import com.sujoy.aashraysetuadmin.Domain.model.ResidentGender
import com.sujoy.aashraysetuadmin.Domain.repo.ResidentRepo
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.flowOf
import javax.inject.Inject

class AdmitResidentUseCase @Inject constructor(
    private val repo: ResidentRepo
) {
    operator fun invoke(input: AdmitInput): Flow<ResultState<String>> {

        val name = input.name.trim()
        val notes = input.notes.trim()

        val error = when {
            name.length !in 2..80 ->
                "Enter the resident's name."

            input.age !in 40..120 ->
                "Enter a valid age between 40 and 120."

            input.gender !in ResidentGender.ALL ->
                "Select the resident's gender."

            input.careNeed !in CareNeed.ALL ->
                "Select the care needed."

            input.roomId.isBlank() ->
                "Choose a room for the resident."

            notes.length > 300 ->
                "Notes must be 300 characters or fewer."

            else -> null
        }

        if (error != null) {
            return flowOf(ResultState.Error(error))
        }

        return repo.admitResident(input.copy(name = name, notes = notes))
    }
}