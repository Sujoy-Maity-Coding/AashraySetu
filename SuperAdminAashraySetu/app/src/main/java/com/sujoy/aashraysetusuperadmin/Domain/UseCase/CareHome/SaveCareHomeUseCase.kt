package com.sujoy.aashraysetusuperadmin.Domain.UseCase.CareHome

import com.sujoy.aashraysetusuperadmin.Common.ResultState
import com.sujoy.aashraysetusuperadmin.Domain.model.HomeForm
import com.sujoy.aashraysetusuperadmin.Domain.model.HomeInput
import com.sujoy.aashraysetusuperadmin.Domain.model.HomeType
import com.sujoy.aashraysetusuperadmin.Domain.repo.CareHomeRepo
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.flowOf
import javax.inject.Inject

/** Adds a new home (careHomeId == null) or updates an existing one. */
class SaveCareHomeUseCase @Inject constructor(
    private val repo: CareHomeRepo
) {
    private val locationRegex = Regex(
        "^\\s*(-?\\d+(?:\\.\\d+)?)\\s*[,\\s]\\s*(-?\\d+(?:\\.\\d+)?)\\s*$"
    )

    operator fun invoke(
        careHomeId: String?,
        form: HomeForm
    ): Flow<ResultState<String>> {

        val name = form.name.trim()
        val address = form.address.trim()
        val phone = form.phone.filter { it.isDigit() }

        if (name.length !in 2..100) {
            return fail("Enter the home's name.")
        }

        if (form.type !in HomeType.ALL) {
            return fail("Select the type of home.")
        }

        if (address.length !in 5..200) {
            return fail("Enter the full address (5 to 200 characters).")
        }

        if (phone.length !in 8..13) {
            return fail("Enter a valid phone number.")
        }

        val match = locationRegex.matchEntire(form.location)
        val latitude = match?.groupValues?.get(1)?.toDoubleOrNull()
        val longitude = match?.groupValues?.get(2)?.toDoubleOrNull()

        if (latitude == null || longitude == null) {
            return fail(
                "Enter the location as: latitude, longitude " +
                        "(for example 22.5867, 88.4171)."
            )
        }

        if (latitude !in 6.0..38.0 || longitude !in 68.0..98.0) {
            return fail(
                "This location is outside India. Check that latitude " +
                        "comes first, then longitude."
            )
        }

        val feeText = form.monthlyFee.trim()
        val fee = if (feeText.isEmpty()) 0.0 else feeText.toDoubleOrNull()

        if (fee == null || fee < 0.0 || fee > 1_000_000.0) {
            return fail(
                "Enter the monthly fee in rupees, or leave it empty " +
                        "for a free home."
            )
        }

        val facilities = form.facilities
            .split(",")
            .map { it.trim() }
            .filter { it.isNotEmpty() }
            .distinct()

        if (facilities.size > 15 || facilities.any { it.length > 40 }) {
            return fail(
                "Use at most 15 facilities, each under 40 characters."
            )
        }

        val input = HomeInput(
            name = name,
            type = form.type,
            address = address,
            phone = phone,
            latitude = latitude,
            longitude = longitude,
            monthlyFee = fee,
            facilities = facilities,
            verified = form.verified
        )

        return if (careHomeId == null) {
            repo.addCareHome(input)
        } else {
            repo.updateCareHome(careHomeId, input)
        }
    }

    private fun fail(message: String): Flow<ResultState<String>> =
        flowOf(ResultState.Error(message))
}