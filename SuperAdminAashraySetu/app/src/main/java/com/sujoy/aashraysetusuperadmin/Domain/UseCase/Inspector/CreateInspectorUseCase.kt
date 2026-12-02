package com.sujoy.aashraysetusuperadmin.Domain.UseCase.Inspector

import com.sujoy.aashraysetusuperadmin.Common.ResultState
import com.sujoy.aashraysetusuperadmin.Domain.model.NewInspector
import com.sujoy.aashraysetusuperadmin.Domain.repo.InspectorRepo
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.flowOf
import javax.inject.Inject

class CreateInspectorUseCase @Inject constructor(
    private val repo: InspectorRepo
) {
    private val emailRegex = Regex("^[^@\\s]+@[^@\\s]+\\.[^@\\s]+$")

    operator fun invoke(input: NewInspector): Flow<ResultState<String>> {

        val name = input.name.trim()
        val email = input.email.trim().lowercase()
        val homes = input.assignedHomeIds.filter { it.isNotBlank() }.distinct()

        val error = when {
            name.length !in 2..80 ->
                "Enter the inspector's name."

            !emailRegex.matches(email) ->
                "Enter a valid email address."

            input.password.length !in 8..64 ->
                "Password must be 8 to 64 characters."

            homes.isEmpty() ->
                "Select at least one care home for this inspector."

            homes.size > 50 ->
                "An inspector can have at most 50 homes."

            else -> null
        }

        if (error != null) {
            return flowOf(ResultState.Error(error))
        }

        return repo.createInspector(
            input.copy(name = name, email = email, assignedHomeIds = homes)
        )
    }
}