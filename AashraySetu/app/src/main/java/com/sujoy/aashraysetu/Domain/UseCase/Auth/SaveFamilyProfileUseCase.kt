
package com.sujoy.aashraysetu.Domain.UseCase.Auth

import com.sujoy.aashraysetu.Domain.model.FamilyUser
import com.sujoy.aashraysetu.Domain.repo.AuthRepo
import javax.inject.Inject

class SaveFamilyProfileUseCase @Inject constructor(
    private val authRepo: AuthRepo
) {
    operator fun invoke(
        familyUser: FamilyUser
    ) = authRepo.saveFamilyProfile(familyUser)
}
