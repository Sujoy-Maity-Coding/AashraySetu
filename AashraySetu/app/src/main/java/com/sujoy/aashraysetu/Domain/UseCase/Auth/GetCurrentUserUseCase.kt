package com.sujoy.aashraysetu.Domain.UseCase.Auth

import com.sujoy.aashraysetu.Domain.repo.AuthRepo
import javax.inject.Inject

class GetCurrentUserUseCase @Inject constructor(
    private val repo: AuthRepo
) {
    operator fun invoke() = repo.getCurrentUser()
}