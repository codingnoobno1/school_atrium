package com.atrium.service

import com.atrium.dto.DiscussionDto
import com.atrium.dto.DiscussionRequest
import com.atrium.dto.MessageDto
import com.atrium.dto.MessageRequest
import com.atrium.dto.toDto
import com.atrium.error.ApiException
import com.atrium.model.Account
import com.atrium.model.Discussion
import com.atrium.model.Message
import com.atrium.model.Role
import com.atrium.repo.ClassRepo
import com.atrium.repo.DiscussionRepo
import com.atrium.repo.MessageRepo
import com.atrium.security.CurrentUser
import com.atrium.util.title
import org.springframework.http.HttpStatus
import org.springframework.security.core.Authentication
import org.springframework.stereotype.Service
import org.springframework.transaction.annotation.Transactional
import java.time.Instant

@Service
@Transactional(readOnly = true)
class DiscussionService(
    private val current: CurrentUser,
    private val discussions: DiscussionRepo,
    private val messages: MessageRepo,
    private val classes: ClassRepo,
) {
    fun list(auth: Authentication): List<DiscussionDto> =
        accessible(current.get(auth)).map { it.toDto(messages.countByDiscussionId(it.id).toInt()) }

    fun count(auth: Authentication): Int = accessible(current.get(auth)).size

    @Transactional
    fun create(auth: Authentication, body: DiscussionRequest): DiscussionDto {
        val account = member(auth)
        val discussion = Discussion(
            title = title(body.title),
            topic = body.topic.trim().take(80),
            createdBy = account,
        )
        discussion.schoolClass = if (account.role == Role.STUDENT) {
            account.schoolClass ?: throw ApiException(HttpStatus.BAD_REQUEST, "Join a class before starting a discussion")
        } else {
            val classId = body.classId ?: throw ApiException(HttpStatus.BAD_REQUEST, "Choose a class")
            classes.findById(classId).orElseThrow { ApiException(HttpStatus.BAD_REQUEST, "Choose a class") }
        }
        return discussions.save(discussion).toDto(0)
    }

    fun messages(auth: Authentication, id: Long): List<MessageDto> {
        val discussion = open(auth, id)
        return messages.thread(discussion.id).map { it.toDto() }
    }

    @Transactional
    fun post(auth: Authentication, id: Long, body: MessageRequest): MessageDto {
        val account = member(auth)
        val discussion = open(account, id)
        val text = body.body.trim()
        if (text.isEmpty()) throw ApiException(HttpStatus.BAD_REQUEST, "Write a message")
        if (text.length > 4000) throw ApiException(HttpStatus.BAD_REQUEST, "That message is too long")
        val saved = messages.save(Message(discussion = discussion, author = account, body = text))
        discussion.updatedAt = Instant.now()
        discussions.save(discussion)
        return saved.toDto()
    }

    private fun accessible(account: Account): List<Discussion> {
        if (account.role == Role.PARENT) return emptyList()
        val all = discussions.allFetched()
        if (account.role == Role.TEACHER) return all.sortedByDescending { it.updatedAt }
        val classId = account.schoolClass?.id
        return all.filter { it.schoolClass == null || it.schoolClass?.id == classId }.sortedByDescending { it.updatedAt }
    }

    private fun open(auth: Authentication, id: Long): Discussion = open(member(auth), id)

    private fun open(account: Account, id: Long): Discussion {
        val discussion = discussions.findById(id).orElseThrow { ApiException(HttpStatus.NOT_FOUND, "Discussion not found") }
        val classId = discussion.schoolClass?.id
        if (account.role == Role.STUDENT && classId != null && account.schoolClass?.id != classId) {
            throw ApiException(HttpStatus.FORBIDDEN, "This discussion is for another class")
        }
        return discussion
    }

    private fun member(auth: Authentication) = current.get(auth).also {
        if (it.role == Role.PARENT) throw ApiException(HttpStatus.FORBIDDEN, "Discussions are for teachers and students")
    }
}
