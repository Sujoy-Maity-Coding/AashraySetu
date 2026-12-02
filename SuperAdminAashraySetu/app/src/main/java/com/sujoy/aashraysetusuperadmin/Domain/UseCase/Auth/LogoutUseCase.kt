package com.sujoy.aashraysetusuperadmin.Domain.UseCase.Auth

import com.sujoy.aashraysetusuperadmin.Domain.repo.AuthRepo
import javax.inject.Inject

class LogoutUseCase @Inject constructor(
    private val authRepo: AuthRepo
) {
    operator fun invoke() = authRepo.logout()
}