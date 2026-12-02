package com.sujoy.aashraysetusuperadmin.Domain.UseCase.Inspector

import com.sujoy.aashraysetusuperadmin.Common.ResultState
import com.sujoy.aashraysetusuperadmin.Domain.repo.InspectorRepo
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.flowOf
import javax.inject.Inject

class UpdateInspectorHomesUseCase @Inject constructor(
    private val repo: InspectorRepo
) {
    operator fun invoke(
        uid: String,
        homeIds: List<String>
    ): Flow<ResultState<String>> {

        val clean = homeIds.filter { it.isNotBlank() }.distinct()

        if (clean.isEmpty()) {
            return flowOf(
                ResultState.Error(
                    "Select at least one care home. To stop an inspector, " +
                            "disable the account instead."
                )
            )
        }

        if (clean.size > 50) {
            return flowOf(ResultState.Error("An inspector can have at most 50 homes."))
        }

        return repo.updateAssignedHomes(uid, clean)
    }
}