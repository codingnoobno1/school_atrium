package com.atrium.dto

import com.atrium.model.Account
import com.atrium.model.Discussion
import com.atrium.model.Meeting
import com.atrium.model.Message
import com.atrium.model.Note
import com.atrium.model.Period
import com.atrium.model.StudyBlock
import com.atrium.model.Subject
import jakarta.validation.constraints.Email
import jakarta.validation.constraints.NotBlank
import jakarta.validation.constraints.Size

data class UserDto(
    val id: Long,
    val name: String,
    val email: String,
    val role: String,
    val classId: Long?,
    val className: String?,
    val linkedStudentId: Long?,
    val linkedStudentName: String?,
)

data class AuthResponse(val token: String, val user: UserDto)

data class HealthDto(val ok: Boolean, val classes: List<ClassDto>)

data class ClassDto(val id: Long, val name: String)

data class SubjectDto(val id: Long, val name: String, val code: String, val color: String)

data class NoteDto(
    val id: Long,
    val title: String,
    val content: String,
    val shared: Boolean,
    val subjectId: Long?,
    val subjectName: String?,
    val subjectColor: String?,
    val classId: Long?,
    val className: String?,
    val authorId: Long,
    val authorName: String,
    val updatedAt: String,
)

data class DiscussionDto(
    val id: Long,
    val title: String,
    val classId: Long?,
    val className: String?,
    val topic: String,
    val updatedAt: String,
    val messageCount: Int,
)

data class MessageDto(
    val id: Long,
    val body: String,
    val authorId: Long,
    val authorName: String,
    val authorRole: String,
    val createdAt: String,
)

data class StudyDto(
    val id: Long,
    val subjectId: Long?,
    val subjectName: String,
    val color: String,
    val day: String,
    val startTime: String,
    val endTime: String,
    val focus: String,
    val done: Boolean,
)

data class PeriodDto(
    val id: Long,
    val classId: Long,
    val className: String,
    val teacherId: Long,
    val teacherName: String,
    val subject: String,
    val day: String,
    val startTime: String,
    val endTime: String,
    val room: String,
    val color: String,
)

data class MeetingDto(
    val id: Long,
    val teacherId: Long,
    val teacherName: String,
    val studentId: Long,
    val studentName: String,
    val parentId: Long?,
    val parentName: String,
    val startsAt: String,
    val durationMin: Int,
    val room: String,
    val agenda: String,
    val notes: String,
    val parentNote: String,
    val status: String,
)

data class DashboardDto(
    val focusDay: String,
    val focusLabel: String,
    val periods: List<PeriodDto>,
    val meetings: List<MeetingDto>,
    val notes: List<NoteDto>,
    val study: List<StudyDto>,
    val discussions: Int,
)

data class LoginRequest(
    @field:NotBlank val email: String = "",
    @field:NotBlank val password: String = "",
)

data class RegisterRequest(
    @field:NotBlank @field:Size(max = 80) val name: String = "",
    @field:NotBlank @field:Email val email: String = "",
    @field:NotBlank @field:Size(min = 6, max = 80) val password: String = "",
    @field:NotBlank val role: String = "",
    val classId: Long? = null,
    val studentEmail: String? = null,
)

data class ClassRequest(@field:NotBlank val name: String = "")

data class SubjectRequest(
    @field:NotBlank val name: String = "",
    val code: String = "",
    val color: String = "#1f6b4a",
)

data class NoteRequest(
    @field:NotBlank val title: String = "",
    val content: String = "",
    val subjectId: Long? = null,
)

data class ShareRequest(val classId: Long = 0)

data class DiscussionRequest(
    @field:NotBlank val title: String = "",
    val classId: Long? = null,
    val topic: String = "",
)

data class MessageRequest(@field:NotBlank val body: String = "")

data class StudyRequest(
    val subjectId: Long? = null,
    val subjectName: String = "",
    @field:NotBlank val day: String = "",
    @field:NotBlank val startTime: String = "",
    @field:NotBlank val endTime: String = "",
    val focus: String = "",
    val color: String = "#1f6b4a",
    val done: Boolean = false,
)

data class PeriodRequest(
    val classId: Long = 0,
    @field:NotBlank val subject: String = "",
    @field:NotBlank val day: String = "",
    @field:NotBlank val startTime: String = "",
    @field:NotBlank val endTime: String = "",
    val room: String = "",
    val color: String = "#1f6b4a",
)

data class MeetingRequest(
    val studentId: Long = 0,
    val parentId: Long? = null,
    val parentName: String = "",
    @field:NotBlank val startsAt: String = "",
    val durationMin: Int = 20,
    val room: String = "",
    @field:NotBlank val agenda: String = "",
)

data class MeetingPatch(
    val startsAt: String? = null,
    val durationMin: Int? = null,
    val room: String? = null,
    val agenda: String? = null,
    val notes: String? = null,
    val parentNote: String? = null,
    val status: String? = null,
)

fun Account.toDto() = UserDto(
    id = id,
    name = name,
    email = email,
    role = role.name,
    classId = schoolClass?.id,
    className = schoolClass?.name,
    linkedStudentId = linkedStudent?.id,
    linkedStudentName = linkedStudent?.name,
)

fun Subject.toDto() = SubjectDto(id, name, code, color)

fun Note.toDto(includeContent: Boolean = true): NoteDto {
    val who = checkNotNull(author) { "Note has no author" }
    return NoteDto(
        id = id,
        title = title,
        content = if (includeContent) content else "",
        shared = shared,
        subjectId = subject?.id,
        subjectName = subject?.name,
        subjectColor = subject?.color,
        classId = schoolClass?.id,
        className = schoolClass?.name,
        authorId = who.id,
        authorName = who.name,
        updatedAt = updatedAt.toString(),
    )
}

fun Discussion.toDto(messageCount: Int) = DiscussionDto(
    id = id,
    title = title,
    classId = schoolClass?.id,
    className = schoolClass?.name,
    topic = topic,
    updatedAt = updatedAt.toString(),
    messageCount = messageCount,
)

fun Message.toDto(): MessageDto {
    val who = checkNotNull(author) { "Message has no author" }
    return MessageDto(
        id = id,
        body = body,
        authorId = who.id,
        authorName = who.name,
        authorRole = who.role.name,
        createdAt = createdAt.toString(),
    )
}

fun StudyBlock.toDto() = StudyDto(
    id = id,
    subjectId = subject?.id,
    subjectName = subjectName,
    color = color,
    day = day,
    startTime = startTime,
    endTime = endTime,
    focus = focus,
    done = done,
)

fun Period.toDto(): PeriodDto {
    val cls = checkNotNull(schoolClass) { "Period has no class" }
    val who = checkNotNull(teacher) { "Period has no teacher" }
    return PeriodDto(
        id = id,
        classId = cls.id,
        className = cls.name,
        teacherId = who.id,
        teacherName = who.name,
        subject = subject,
        day = day,
        startTime = startTime,
        endTime = endTime,
        room = room,
        color = color,
    )
}

fun Meeting.toDto(): MeetingDto {
    val who = checkNotNull(teacher) { "Meeting has no teacher" }
    val pupil = checkNotNull(student) { "Meeting has no student" }
    return MeetingDto(
        id = id,
        teacherId = who.id,
        teacherName = who.name,
        studentId = pupil.id,
        studentName = pupil.name,
        parentId = parent?.id,
        parentName = parent?.name?.takeIf { it.isNotBlank() } ?: parentName,
        startsAt = startsAt.toString(),
        durationMin = durationMin,
        room = room,
        agenda = agenda,
        notes = notes,
        parentNote = parentNote,
        status = status.name,
    )
}
