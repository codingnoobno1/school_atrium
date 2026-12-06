package com.atrium.service

import com.atrium.dto.ClassDto
import com.atrium.dto.PeriodDto
import com.atrium.dto.PeriodRequest
import com.atrium.dto.toDto
import com.atrium.error.ApiException
import com.atrium.model.Account
import com.atrium.model.Period
import com.atrium.model.Role
import com.atrium.model.SchoolClass
import com.atrium.repo.ClassRepo
import com.atrium.repo.PeriodRepo
import com.atrium.security.CurrentUser
import com.atrium.time.TimeRanges
import com.atrium.util.clock
import com.atrium.util.color
import com.atrium.util.dayName
import com.atrium.util.sortByDay
import org.springframework.http.HttpStatus
import org.springframework.security.core.Authentication
import org.springframework.stereotype.Service
import org.springframework.transaction.annotation.Transactional

@Service
@Transactional(readOnly = true)
class PlannerService(
    private val current: CurrentUser,
    private val classRepo: ClassRepo,
    private val periods: PeriodRepo,
) {
    fun classes(): List<ClassDto> = classRepo.findAll().sortedBy { it.name }.map { ClassDto(it.id, it.name) }

    @Transactional
    fun createClass(auth: Authentication, name: String): ClassDto {
        teacher(auth)
        val clean = name.trim()
        if (clean.isEmpty()) throw ApiException(HttpStatus.BAD_REQUEST, "Name the class")
        if (clean.length > 40) throw ApiException(HttpStatus.BAD_REQUEST, "That class name is too long")
        if (classRepo.findByName(clean) != null) throw ApiException(HttpStatus.CONFLICT, "That class already exists")
        val saved = classRepo.save(SchoolClass(name = clean))
        return ClassDto(saved.id, saved.name)
    }

    fun visible(auth: Authentication): List<PeriodDto> {
        val account = current.get(auth)
        val rows = when (account.role) {
            Role.STUDENT -> account.schoolClass?.let { periods.forClass(it.id) }.orEmpty()
            Role.PARENT -> account.linkedStudent?.schoolClass?.let { periods.forClass(it.id) }.orEmpty()
            Role.TEACHER -> periods.allFetched()
        }
        return sortByDay(rows.map { it.toDto() }, { it.day }, { it.startTime })
    }

    fun onDay(auth: Authentication, day: String): List<PeriodDto> = visible(auth).filter { it.day == day }

    @Transactional
    fun create(auth: Authentication, body: PeriodRequest): PeriodDto {
        val who = teacher(auth)
        return apply(Period(), who, body, null).toDto()
    }

    @Transactional
    fun update(auth: Authentication, id: Long, body: PeriodRequest): PeriodDto {
        val who = teacher(auth)
        val period = periods.findById(id).orElseThrow { ApiException(HttpStatus.NOT_FOUND, "Period not found") }
        if (period.teacher?.id != who.id) throw ApiException(HttpStatus.FORBIDDEN, "You can edit your own periods")
        return apply(period, who, body, period.id).toDto()
    }

    @Transactional
    fun delete(auth: Authentication, id: Long) {
        val who = teacher(auth)
        val period = periods.findById(id).orElseThrow { ApiException(HttpStatus.NOT_FOUND, "Period not found") }
        if (period.teacher?.id != who.id) throw ApiException(HttpStatus.FORBIDDEN, "You can remove your own periods")
        periods.delete(period)
    }

    private fun apply(period: Period, teacher: Account, body: PeriodRequest, ignoreId: Long?): Period {
        val day = dayName(body.day)
        val start = clock(body.startTime)
        val end = clock(body.endTime)
        if (!TimeRanges.ordered(start, end)) throw ApiException(HttpStatus.BAD_REQUEST, "End time must be after the start time")
        val cls = classRepo.findById(body.classId).orElseThrow { ApiException(HttpStatus.BAD_REQUEST, "Choose a class") }
        val clash = periods.forTeacher(teacher.id).any { hit(it, ignoreId, day, start, end) } ||
            periods.forClassPlain(cls.id).any { hit(it, ignoreId, day, start, end) }
        if (clash) throw ApiException(HttpStatus.BAD_REQUEST, "That time overlaps another period for this teacher or class")
        period.teacher = teacher
        period.schoolClass = cls
        period.subject = body.subject.trim()
        period.day = day
        period.startTime = start
        period.endTime = end
        period.room = body.room.trim().take(40)
        period.color = color(body.color)
        return periods.save(period)
    }

    private fun hit(period: Period, ignoreId: Long?, day: String, start: String, end: String) =
        period.id != ignoreId && period.day == day && TimeRanges.overlaps(start, end, period.startTime, period.endTime)

    private fun teacher(auth: Authentication) = current.get(auth).also {
        if (it.role != Role.TEACHER) throw ApiException(HttpStatus.FORBIDDEN, "Only teachers plan periods")
    }
}
