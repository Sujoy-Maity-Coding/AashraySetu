package com.sujoy.aashraysetusuperadmin.Domain.UseCase.Inspector

import com.sujoy.aashraysetusuperadmin.Domain.repo.InspectorRepo
import javax.inject.Inject

class SetInspectorActiveUseCase @Inject constructor(
    private val repo: InspectorRepo
) {
    operator fun invoke(uid: String, active: Boolean) =
        repo.setActive(uid, active)
}