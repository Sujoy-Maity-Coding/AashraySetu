package com.sujoy.aashraysetusuperadmin.Domain.UseCase.HomeAdmin

import com.sujoy.aashraysetusuperadmin.Common.ResultState
import com.sujoy.aashraysetusuperadmin.Domain.model.NewHomeAdmin
import com.sujoy.aashraysetusuperadmin.Domain.repo.HomeAdminRepo
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.flowOf
import javax.inject.Inject

class CreateHomeAdminUseCase @Inject constructor(
    private val repo: HomeAdminRepo
) {
    private val emailRegex = Regex("^[^@\\s]+@[^@\\s]+\\.[^@\\s]+$")

    operator fun invoke(input: NewHomeAdmin): Flow<ResultState<String>> {

        val name = input.name.trim()
        val email = input.email.trim().lowercase()

        val error = when {
            name.length !in 2..80 ->
                "Enter the admin's name."

            !emailRegex.matches(email) ->
                "Enter a valid email address."

            input.password.length !in 8..64 ->
                "Password must be 8 to 64 characters."

            input.careHomeId.isBlank() ->
                "Select the care home this admin will manage."

            else -> null
        }

        if (error != null) {
            return flowOf(ResultState.Error(error))
        }

        return repo.createHomeAdmin(input.copy(name = name, email = email))
    }
}