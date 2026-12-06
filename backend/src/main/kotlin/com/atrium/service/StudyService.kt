package com.atrium.service

import com.atrium.dto.StudyDto
import com.atrium.dto.StudyRequest
import com.atrium.dto.toDto
import com.atrium.error.ApiException
import com.atrium.model.Account
import com.atrium.model.Role
import com.atrium.model.StudyBlock
import com.atrium.repo.StudyRepo
import com.atrium.repo.SubjectRepo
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
class StudyService(
    private val current: CurrentUser,
    private val studies: StudyRepo,
    private val subjects: SubjectRepo,
) {
    fun mine(auth: Authentication): List<StudyDto> {
        val account = current.get(auth)
        if (account.role != Role.STUDENT) return emptyList()
        return sortByDay(studies.forStudent(account.id).map { it.toDto() }, { it.day }, { it.startTime })
    }

    fun onDay(auth: Authentication, day: String): List<StudyDto> = mine(auth).filter { it.day == day }

    @Transactional
    fun create(auth: Authentication, body: StudyRequest): StudyDto {
        val account = student(auth)
        return save(account, StudyBlock(student = account), body, null)
    }

    @Transactional
    fun update(auth: Authentication, id: Long, body: StudyRequest): StudyDto {
        val account = student(auth)
        val block = studies.findById(id).orElseThrow { ApiException(HttpStatus.NOT_FOUND, "Study block not found") }
        if (block.student?.id != account.id) throw ApiException(HttpStatus.FORBIDDEN, "This study block is yours to change")
        return save(account, block, body, block.id)
    }

    @Transactional
    fun delete(auth: Authentication, id: Long) {
        val account = student(auth)
        val block = studies.findById(id).orElseThrow { ApiException(HttpStatus.NOT_FOUND, "Study block not found") }
        if (block.student?.id != account.id) throw ApiException(HttpStatus.FORBIDDEN, "This study block is yours to change")
        studies.delete(block)
    }

    private fun save(account: Account, block: StudyBlock, body: StudyRequest, ignoreId: Long?): StudyDto {
        val day = dayName(body.day)
        val start = clock(body.startTime)
        val end = clock(body.endTime)
        if (!TimeRanges.ordered(start, end)) throw ApiException(HttpStatus.BAD_REQUEST, "End time must be after the start time")
        val clash = studies.forStudent(account.id).any {
            it.id != ignoreId && it.day == day && TimeRanges.overlaps(start, end, it.startTime, it.endTime)
        }
        if (clash) throw ApiException(HttpStatus.BAD_REQUEST, "That study block overlaps another one")
        if (body.focus.length > 2000) throw ApiException(HttpStatus.BAD_REQUEST, "Keep the focus shorter")
        block.student = account
        block.day = day
        block.startTime = start
        block.endTime = end
        block.focus = body.focus.trim()
        block.done = body.done
        if (body.subjectId != null) {
            val subject = subjects.findById(body.subjectId).orElseThrow { ApiException(HttpStatus.NOT_FOUND, "Subject not found") }
            if (subject.owner?.id != account.id) throw ApiException(HttpStatus.FORBIDDEN, "That subject belongs to someone else")
            block.subject = subject
            block.subjectName = subject.name
            block.color = subject.color
        } else {
            block.subject = null
            block.subjectName = body.subjectName.trim().ifBlank { "Study" }
            block.color = color(body.color)
        }
        return studies.save(block).toDto()
    }

    private fun student(auth: Authentication) = current.get(auth).also {
        if (it.role != Role.STUDENT) throw ApiException(HttpStatus.FORBIDDEN, "Study tables belong to students")
    }
}
