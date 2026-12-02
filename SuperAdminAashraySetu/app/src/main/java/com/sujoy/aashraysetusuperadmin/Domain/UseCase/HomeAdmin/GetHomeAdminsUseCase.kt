package com.sujoy.aashraysetusuperadmin.Domain.UseCase.HomeAdmin

import com.sujoy.aashraysetusuperadmin.Domain.repo.HomeAdminRepo
import javax.inject.Inject

class GetHomeAdminsUseCase @Inject constructor(
    private val repo: HomeAdminRepo
) {
    operator fun invoke() = repo.getHomeAdmins()
}