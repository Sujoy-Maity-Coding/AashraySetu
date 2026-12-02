package com.sujoy.aashraysetuinspector.Domain.UseCase.Action

import com.sujoy.aashraysetuinspector.Domain.repo.CorrectiveActionRepo
import javax.inject.Inject

class ObserveActionsUseCase @Inject constructor(
    private val repo: CorrectiveActionRepo
) {
    operator fun invoke(homeIds: List<String>) = repo.observeActions(homeIds)
}