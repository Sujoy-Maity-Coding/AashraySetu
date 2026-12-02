package com.sujoy.aashraysetusuperadmin.Domain.UseCase.Inspector

import com.sujoy.aashraysetusuperadmin.Domain.repo.InspectorRepo
import javax.inject.Inject

class GetInspectorsUseCase @Inject constructor(
    private val repo: InspectorRepo
) {
    operator fun invoke() = repo.getInspectors()
}