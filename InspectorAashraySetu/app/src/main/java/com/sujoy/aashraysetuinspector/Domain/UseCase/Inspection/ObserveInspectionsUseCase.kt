package com.sujoy.aashraysetuinspector.Domain.UseCase.Inspection

import com.sujoy.aashraysetuinspector.Domain.repo.InspectionRepo
import javax.inject.Inject

class ObserveInspectionsUseCase @Inject constructor(
    private val repo: InspectionRepo
) {
    operator fun invoke(careHomeId: String) =
        repo.observeInspections(careHomeId)
}