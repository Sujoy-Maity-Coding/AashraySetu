package com.sujoy.aashraysetusuperadmin.Domain.UseCase.CareHome

import com.sujoy.aashraysetusuperadmin.Domain.repo.CareHomeRepo
import javax.inject.Inject

class GetCareHomesUseCase @Inject constructor(
    private val repo: CareHomeRepo
) {
    operator fun invoke() = repo.getCareHomes()
}