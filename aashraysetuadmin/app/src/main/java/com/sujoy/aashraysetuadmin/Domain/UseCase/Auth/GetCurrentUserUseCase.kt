package com.sujoy.aashraysetuadmin.Domain.UseCase.Auth

import com.sujoy.aashraysetuadmin.Domain.repo.AuthRepo
import javax.inject.Inject

class GetCurrentUserUseCase @Inject constructor(
    private val authRepo: AuthRepo
) {
    operator fun invoke() = authRepo.getCurrentUser()
}