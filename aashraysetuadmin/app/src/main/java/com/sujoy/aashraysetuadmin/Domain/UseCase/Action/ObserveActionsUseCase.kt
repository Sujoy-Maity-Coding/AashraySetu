package com.sujoy.aashraysetuadmin.Domain.UseCase.Action

import com.sujoy.aashraysetuadmin.Domain.repo.CorrectiveActionRepo
import javax.inject.Inject

class ObserveActionsUseCase @Inject constructor(
    private val repo: CorrectiveActionRepo
) {
    operator fun invoke(careHomeId: String) = repo.observeActions(careHomeId)
}