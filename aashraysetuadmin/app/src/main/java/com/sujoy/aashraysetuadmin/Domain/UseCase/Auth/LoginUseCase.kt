package com.sujoy.aashraysetuadmin.Domain.UseCase.Auth

import com.sujoy.aashraysetuadmin.Common.ResultState
import com.sujoy.aashraysetuadmin.Domain.model.StaffUser
import com.sujoy.aashraysetuadmin.Domain.repo.AuthRepo
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.flowOf
import javax.inject.Inject

class LoginUseCase @Inject constructor(
    private val authRepo: AuthRepo
) {
    private val emailRegex = Regex("^[^@\\s]+@[^@\\s]+\\.[^@\\s]+$")

    operator fun invoke(
        email: String,
        password: String
    ): Flow<ResultState<StaffUser>> {

        val cleanEmail = email.trim()

        if (!emailRegex.matches(cleanEmail)) {
            return flowOf(ResultState.Error("Enter a valid email address."))
        }

        if (password.isBlank()) {
            return flowOf(ResultState.Error("Enter your password."))
        }

        return authRepo.login(cleanEmail, password)
    }
}