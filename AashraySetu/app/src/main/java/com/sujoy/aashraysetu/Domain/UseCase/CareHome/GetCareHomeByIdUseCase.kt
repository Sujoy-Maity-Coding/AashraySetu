package com.sujoy.aashraysetu.Domain.UseCase.CareHome

import com.sujoy.aashraysetu.Domain.repo.CareHomeRepo
import javax.inject.Inject

class GetCareHomeByIdUseCase @Inject constructor(
    private val careHomeRepo: CareHomeRepo
) {
    operator fun invoke(careHomeId: String) =
        careHomeRepo.getCareHomeById(careHomeId)
}
