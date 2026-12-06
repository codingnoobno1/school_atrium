package com.atrium.service

import com.atrium.dto.DashboardDto
import org.springframework.security.core.Authentication
import org.springframework.stereotype.Service
import org.springframework.transaction.annotation.Transactional
import java.time.DayOfWeek
import java.time.LocalDate

@Service
class DashboardService(
    private val notes: NoteService,
    private val discussions: DiscussionService,
    private val study: StudyService,
    private val planner: PlannerService,
    private val meetings: MeetingService,
) {
    @Transactional(readOnly = true)
    fun load(auth: Authentication): DashboardDto {
        val today = LocalDate.now()
        val weekend = today.dayOfWeek == DayOfWeek.SATURDAY || today.dayOfWeek == DayOfWeek.SUNDAY
        val focus = if (weekend) DayOfWeek.MONDAY else today.dayOfWeek
        return DashboardDto(
            focusDay = focus.name,
            focusLabel = if (weekend) "Monday" else "Today",
            periods = planner.onDay(auth, focus.name),
            meetings = meetings.upcoming(auth),
            notes = notes.recent(auth),
            study = study.onDay(auth, focus.name),
            discussions = discussions.count(auth),
        )
    }
}
