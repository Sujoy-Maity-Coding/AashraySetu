package com.sujoy.aashraysetuadmin.Domain.UseCase.Enquiry

import com.sujoy.aashraysetuadmin.Common.ResultState
import com.sujoy.aashraysetuadmin.Domain.repo.EnquiryRepo
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.flowOf
import javax.inject.Inject

class ScheduleMeetingUseCase @Inject constructor(
    private val repo: EnquiryRepo
) {
    operator fun invoke(
        enquiryId: String,
        meetingAt: Long,
        note: String,
        now: Long = System.currentTimeMillis()
    ): Flow<ResultState<String>> {

        val cleanNote = note.trim()

        val error = when {
            meetingAt <= now ->
                "Choose a time that is still in the future."

            meetingAt > now + 30 * DAY_MS ->
                "The meeting must be within the next 30 days."

            cleanNote.length > 300 ->
                "The message must be 300 characters or fewer."

            else -> null
        }

        if (error != null) {
            return flowOf(ResultState.Error(error))
        }

        return repo.scheduleMeeting(enquiryId, meetingAt, cleanNote)
    }

    private companion object {
        const val DAY_MS = 86_400_000L
    }
}