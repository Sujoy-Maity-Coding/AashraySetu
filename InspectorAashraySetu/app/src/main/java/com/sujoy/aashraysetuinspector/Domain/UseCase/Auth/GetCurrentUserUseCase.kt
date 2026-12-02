package com.sujoy.aashraysetuinspector.Domain.UseCase.Auth

import com.sujoy.aashraysetuinspector.Domain.repo.AuthRepo
import javax.inject.Inject

class GetCurrentUserUseCase @Inject constructor(
    private val authRepo: AuthRepo
) {
    operator fun invoke() = authRepo.getCurrentUser()
}