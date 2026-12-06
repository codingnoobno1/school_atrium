package com.atrium.service

import com.atrium.dto.NoteDto
import com.atrium.dto.NoteRequest
import com.atrium.dto.toDto
import com.atrium.error.ApiException
import com.atrium.model.Account
import com.atrium.model.Note
import com.atrium.model.Role
import com.atrium.repo.ClassRepo
import com.atrium.repo.NoteRepo
import com.atrium.repo.SubjectRepo
import com.atrium.security.CurrentUser
import com.atrium.util.title
import org.springframework.http.HttpStatus
import org.springframework.security.core.Authentication
import org.springframework.stereotype.Service
import org.springframework.transaction.annotation.Transactional

@Service
@Transactional(readOnly = true)
class NoteService(
    private val current: CurrentUser,
    private val notes: NoteRepo,
    private val subjects: SubjectRepo,
    private val classes: ClassRepo,
) {
    fun list(auth: Authentication): List<NoteDto> = visible(current.get(auth)).map { it.toDto() }

    fun recent(auth: Authentication): List<NoteDto> = visible(current.get(auth)).take(4).map { it.toDto(includeContent = false) }

    fun get(auth: Authentication, id: Long): NoteDto {
        val account = current.get(auth)
        val note = notes.findById(id).orElseThrow { ApiException(HttpStatus.NOT_FOUND, "Note not found") }
        if (!canRead(account, note)) throw ApiException(HttpStatus.FORBIDDEN, "You can't open this note")
        return note.toDto()
    }

    @Transactional
    fun create(auth: Authentication, body: NoteRequest): NoteDto {
        val account = writer(auth)
        val note = Note(
            author = account,
            title = title(body.title),
            content = document(body.content),
        )
        attachSubject(note, account, body.subjectId)
        return notes.save(note).toDto()
    }

    @Transactional
    fun update(auth: Authentication, id: Long, body: NoteRequest): NoteDto {
        val account = writer(auth)
        val note = owned(account, id)
        note.title = title(body.title)
        note.content = document(body.content)
        attachSubject(note, account, body.subjectId)
        return note.toDto()
    }

    @Transactional
    fun delete(auth: Authentication, id: Long) {
        val account = writer(auth)
        notes.delete(owned(account, id))
    }

    @Transactional
    fun share(auth: Authentication, id: Long, classId: Long): NoteDto {
        val account = writer(auth)
        if (account.role != Role.TEACHER) throw ApiException(HttpStatus.FORBIDDEN, "Teachers share notes with a class")
        val note = owned(account, id)
        note.schoolClass = classes.findById(classId).orElseThrow { ApiException(HttpStatus.BAD_REQUEST, "Choose a class") }
        note.shared = true
        return note.toDto()
    }

    @Transactional
    fun unshare(auth: Authentication, id: Long): NoteDto {
        val account = writer(auth)
        if (account.role != Role.TEACHER) throw ApiException(HttpStatus.FORBIDDEN, "Teachers share notes with a class")
        val note = owned(account, id)
        note.shared = false
        note.schoolClass = null
        return note.toDto()
    }

    private fun visible(account: Account): List<Note> {
        val own = notes.authored(account.id)
        val shared = when (account.role) {
            Role.TEACHER -> notes.allShared()
            Role.STUDENT -> account.schoolClass?.let { notes.sharedWithClass(it.id) }.orEmpty()
            Role.PARENT -> account.linkedStudent?.schoolClass?.let { notes.sharedWithClass(it.id) }.orEmpty()
        }
        return (own + shared).distinctBy { it.id }.sortedWith(compareByDescending<Note> { it.updatedAt }.thenByDescending { it.id })
    }

    private fun canRead(account: Account, note: Note): Boolean {
        if (note.author?.id == account.id) return true
        if (!note.shared) return false
        val classId = note.schoolClass?.id ?: return false
        return when (account.role) {
            Role.TEACHER -> true
            Role.STUDENT -> account.schoolClass?.id == classId
            Role.PARENT -> account.linkedStudent?.schoolClass?.id == classId
        }
    }

    private fun writer(auth: Authentication) = current.get(auth).also {
        if (it.role == Role.PARENT) throw ApiException(HttpStatus.FORBIDDEN, "Parents can read shared notes")
    }

    private fun owned(account: Account, id: Long): Note {
        val note = notes.findById(id).orElseThrow { ApiException(HttpStatus.NOT_FOUND, "Note not found") }
        if (note.author?.id != account.id) throw ApiException(HttpStatus.FORBIDDEN, "You can edit your own notes")
        return note
    }

    private fun attachSubject(note: Note, owner: Account, subjectId: Long?) {
        if (subjectId == null) {
            note.subject = null
            return
        }
        val subject = subjects.findById(subjectId).orElseThrow { ApiException(HttpStatus.NOT_FOUND, "Subject not found") }
        if (subject.owner?.id != owner.id) throw ApiException(HttpStatus.FORBIDDEN, "That subject belongs to someone else")
        note.subject = subject
    }

    private fun document(raw: String): String {
        val content = raw.trim().ifBlank { """[{"insert":"\n"}]""" }
        if (content.length > 100000) throw ApiException(HttpStatus.BAD_REQUEST, "This note is too long")
        return content
    }
}
