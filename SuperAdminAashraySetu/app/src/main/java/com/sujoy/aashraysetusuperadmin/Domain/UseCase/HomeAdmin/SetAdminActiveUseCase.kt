package com.sujoy.aashraysetusuperadmin.Domain.UseCase.HomeAdmin

import com.sujoy.aashraysetusuperadmin.Domain.repo.HomeAdminRepo
import javax.inject.Inject

class SetAdminActiveUseCase @Inject constructor(
    private val repo: HomeAdminRepo
) {
    operator fun invoke(uid: String, active: Boolean) =
        repo.setAdminActive(uid, active)
}