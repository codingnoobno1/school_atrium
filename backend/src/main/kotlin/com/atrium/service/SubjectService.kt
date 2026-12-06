package com.atrium.service

import com.atrium.dto.SubjectDto
import com.atrium.dto.SubjectRequest
import com.atrium.dto.toDto
import com.atrium.error.ApiException
import com.atrium.model.Role
import com.atrium.model.Subject
import com.atrium.repo.NoteRepo
import com.atrium.repo.StudyRepo
import com.atrium.repo.SubjectRepo
import com.atrium.security.CurrentUser
import com.atrium.util.color
import com.atrium.util.title
import org.springframework.http.HttpStatus
import org.springframework.security.core.Authentication
import org.springframework.stereotype.Service
import org.springframework.transaction.annotation.Transactional

@Service
@Transactional(readOnly = true)
class SubjectService(
    private val current: CurrentUser,
    private val subjects: SubjectRepo,
    private val notes: NoteRepo,
    private val studies: StudyRepo,
) {
    fun list(auth: Authentication): List<SubjectDto> {
        val account = current.get(auth)
        if (account.role == Role.PARENT) return emptyList()
        return subjects.findByOwnerIdOrderByNameAsc(account.id).map { it.toDto() }
    }

    @Transactional
    fun create(auth: Authentication, body: SubjectRequest): SubjectDto {
        val account = owner(auth)
        val subject = subjects.save(
            Subject(
                owner = account,
                name = title(body.name, "Subject name"),
                code = body.code.trim().uppercase().take(20),
                color = color(body.color),
            ),
        )
        return subject.toDto()
    }

    @Transactional
    fun update(auth: Authentication, id: Long, body: SubjectRequest): SubjectDto {
        val account = owner(auth)
        val subject = own(account.id, id)
        subject.name = title(body.name, "Subject name")
        subject.code = body.code.trim().uppercase().take(20)
        subject.color = color(body.color)
        return subject.toDto()
    }

    @Transactional
    fun delete(auth: Authentication, id: Long) {
        val account = owner(auth)
        val subject = own(account.id, id)
        notes.findBySubjectId(id).forEach {
            it.subject = null
            notes.save(it)
        }
        notes.flush()
        studies.findBySubjectId(id).forEach {
            it.subject = null
            studies.save(it)
        }
        studies.flush()
        subjects.delete(subject)
    }

    private fun owner(auth: Authentication) = current.get(auth).also {
        if (it.role == Role.PARENT) {
            throw ApiException(HttpStatus.FORBIDDEN, "Parents read the notes a teacher has shared")
        }
    }

    private fun own(ownerId: Long, id: Long): Subject {
        val subject = subjects.findById(id).orElseThrow { ApiException(HttpStatus.NOT_FOUND, "Subject not found") }
        if (subject.owner?.id != ownerId) throw ApiException(HttpStatus.FORBIDDEN, "You can change your own subjects")
        return subject
    }
}
