package com.atrium.service

import com.atrium.dto.MeetingDto
import com.atrium.dto.MeetingPatch
import com.atrium.dto.MeetingRequest
import com.atrium.dto.UserDto
import com.atrium.dto.toDto
import com.atrium.error.ApiException
import com.atrium.model.MeetStatus
import com.atrium.model.Meeting
import com.atrium.model.Role
import com.atrium.repo.AccountRepo
import com.atrium.repo.MeetingRepo
import com.atrium.security.CurrentUser
import com.atrium.util.parseStatus
import com.atrium.util.whenAt
import org.springframework.http.HttpStatus
import org.springframework.security.core.Authentication
import org.springframework.stereotype.Service
import org.springframework.transaction.annotation.Transactional
import java.time.LocalDateTime

@Service
@Transactional(readOnly = true)
class MeetingService(
    private val current: CurrentUser,
    private val meetings: MeetingRepo,
    private val accounts: AccountRepo,
) {
    fun list(auth: Authentication): List<MeetingDto> =
        meetings.involving(current.get(auth).id).sortedBy { it.startsAt }.map { it.toDto() }

    fun upcoming(auth: Authentication): List<MeetingDto> {
        val now = LocalDateTime.now()
        return meetings.involving(current.get(auth).id)
            .filter { it.status == MeetStatus.SCHEDULED && !it.startsAt.isBefore(now) }
            .sortedBy { it.startsAt }
            .take(4)
            .map { it.toDto() }
    }

    fun directory(auth: Authentication): List<UserDto> {
        val account = current.get(auth)
        if (account.role != Role.TEACHER) return emptyList()
        return (accounts.findByRole(Role.STUDENT) + accounts.findByRole(Role.PARENT))
            .sortedBy { it.name }
            .map { it.toDto() }
    }

    @Transactional
    fun create(auth: Authentication, body: MeetingRequest): MeetingDto {
        val teacher = teacher(auth)
        if (body.durationMin !in 10..180) throw ApiException(HttpStatus.BAD_REQUEST, "Keep meetings between 10 and 180 minutes")
        val student = accounts.findById(body.studentId).orElseThrow { ApiException(HttpStatus.BAD_REQUEST, "Choose a student") }
        if (student.role != Role.STUDENT) throw ApiException(HttpStatus.BAD_REQUEST, "Choose a student")
        val parent = when {
            body.parentId != null -> accounts.findById(body.parentId).orElseThrow { ApiException(HttpStatus.BAD_REQUEST, "Choose a parent") }
            else -> accounts.findFirstByLinkedStudentId(student.id)
        }
        if (parent != null && parent.role != Role.PARENT) throw ApiException(HttpStatus.BAD_REQUEST, "Choose a parent account")
        if (parent?.linkedStudent != null && parent.linkedStudent?.id != student.id) {
            throw ApiException(HttpStatus.BAD_REQUEST, "That parent is linked to a different student")
        }
        val meeting = meetings.save(
            Meeting(
                teacher = teacher,
                student = student,
                parent = parent,
                parentName = body.parentName.trim().ifBlank { parent?.name ?: "" },
                startsAt = whenAt(body.startsAt),
                durationMin = body.durationMin,
                room = body.room.trim().take(40),
                agenda = body.agenda.trim(),
                status = MeetStatus.SCHEDULED,
            ),
        )
        return meeting.toDto()
    }

    @Transactional
    fun patch(auth: Authentication, id: Long, body: MeetingPatch): MeetingDto {
        val account = current.get(auth)
        val meeting = meetings.findById(id).orElseThrow { ApiException(HttpStatus.NOT_FOUND, "Meeting not found") }
        when (account.role) {
            Role.TEACHER -> {
                if (meeting.teacher?.id != account.id) throw ApiException(HttpStatus.FORBIDDEN, "This meeting is with another teacher")
                body.startsAt?.let { meeting.startsAt = whenAt(it) }
                body.durationMin?.let {
                    if (it !in 10..180) throw ApiException(HttpStatus.BAD_REQUEST, "Keep meetings between 10 and 180 minutes")
                    meeting.durationMin = it
                }
                body.room?.let { meeting.room = it.trim().take(40) }
                body.agenda?.let { meeting.agenda = it.trim() }
                body.notes?.let { meeting.notes = it.trim() }
                body.status?.let { meeting.status = parseStatus(it) }
            }
            Role.PARENT -> {
                val owns = meeting.parent?.id == account.id || meeting.student?.id == account.linkedStudent?.id
                if (!owns) throw ApiException(HttpStatus.FORBIDDEN, "This meeting is not yours")
                body.parentNote?.let { meeting.parentNote = it.trim() }
            }
            Role.STUDENT -> throw ApiException(HttpStatus.FORBIDDEN, "Ask your teacher to change the meeting")
        }
        return meeting.toDto()
    }

    @Transactional
    fun delete(auth: Authentication, id: Long) {
        val teacher = teacher(auth)
        val meeting = meetings.findById(id).orElseThrow { ApiException(HttpStatus.NOT_FOUND, "Meeting not found") }
        if (meeting.teacher?.id != teacher.id) throw ApiException(HttpStatus.FORBIDDEN, "This meeting is with another teacher")
        meetings.delete(meeting)
    }

    private fun teacher(auth: Authentication) = current.get(auth).also {
        if (it.role != Role.TEACHER) throw ApiException(HttpStatus.FORBIDDEN, "Only teachers book parent meetings")
    }
}
