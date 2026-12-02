package com.sujoy.aashraysetuadmin.Domain.UseCase.VisitCode

import com.sujoy.aashraysetuadmin.Common.ResultState
import com.sujoy.aashraysetuadmin.Domain.model.VisitCode
import com.sujoy.aashraysetuadmin.Domain.repo.VisitCodeRepo
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.flowOf
import java.security.SecureRandom
import java.util.Calendar
import java.util.TimeZone
import javax.inject.Inject

class GenerateVisitCodeUseCase @Inject constructor(
    private val repo: VisitCodeRepo
) {
    operator fun invoke(
        careHomeId: String,
        now: Long = System.currentTimeMillis()
    ): Flow<ResultState<VisitCode>> {

        if (careHomeId.isBlank()) {
            return flowOf(
                ResultState.Error("Your account is not linked to a care home.")
            )
        }

        val code = (100_000 + SecureRandom().nextInt(900_000)).toString()

        return repo.saveVisitCode(
            careHomeId = careHomeId,
            visitCode = VisitCode(
                code = code,
                expiresAt = endOfDayIst(now),
                generatedAt = now
            )
        )
    }

    /** Midnight at the end of today, India time. */
    private fun endOfDayIst(now: Long): Long {
        val calendar = Calendar.getInstance(TimeZone.getTimeZone("Asia/Kolkata"))

        calendar.timeInMillis = now
        calendar.set(Calendar.HOUR_OF_DAY, 0)
        calendar.set(Calendar.MINUTE, 0)
        calendar.set(Calendar.SECOND, 0)
        calendar.set(Calendar.MILLISECOND, 0)
        calendar.add(Calendar.DAY_OF_YEAR, 1)

        return calendar.timeInMillis
    }
}