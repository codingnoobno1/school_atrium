package com.atrium.web

import com.atrium.dto.ClassRequest
import com.atrium.dto.DiscussionRequest
import com.atrium.dto.LoginRequest
import com.atrium.dto.MeetingPatch
import com.atrium.dto.MeetingRequest
import com.atrium.dto.MessageRequest
import com.atrium.dto.NoteRequest
import com.atrium.dto.PeriodRequest
import com.atrium.dto.RegisterRequest
import com.atrium.dto.ShareRequest
import com.atrium.dto.StudyRequest
import com.atrium.dto.SubjectRequest
import com.atrium.service.AuthService
import com.atrium.service.DashboardService
import com.atrium.service.DiscussionService
import com.atrium.service.MeetingService
import com.atrium.service.NoteService
import com.atrium.service.PlannerService
import com.atrium.service.StudyService
import com.atrium.service.SubjectService
import jakarta.validation.Valid
import org.springframework.http.HttpStatus
import org.springframework.http.ResponseEntity
import org.springframework.security.core.Authentication
import org.springframework.web.bind.annotation.DeleteMapping
import org.springframework.web.bind.annotation.GetMapping
import org.springframework.web.bind.annotation.PatchMapping
import org.springframework.web.bind.annotation.PathVariable
import org.springframework.web.bind.annotation.PostMapping
import org.springframework.web.bind.annotation.PutMapping
import org.springframework.web.bind.annotation.RequestBody
import org.springframework.web.bind.annotation.RequestMapping
import org.springframework.web.bind.annotation.RestController

@RestController
@RequestMapping("/api/auth")
class AuthController(
    private val auth: AuthService,
    private val planner: PlannerService,
) {
    @GetMapping("/health")
    fun health() = com.atrium.dto.HealthDto(true, planner.classes())

    @PostMapping("/login")
    fun login(@Valid @RequestBody body: LoginRequest) = auth.login(body)

    @PostMapping("/register")
    fun register(@Valid @RequestBody body: RegisterRequest) = auth.register(body)
}

@RestController
class MeController(private val auth: AuthService) {
    @GetMapping("/api/me")
    fun me(authentication: Authentication) = auth.me(authentication)
}

@RestController
@RequestMapping("/api/classes")
class ClassController(private val planner: PlannerService) {
    @GetMapping
    fun list() = planner.classes()

    @PostMapping
    fun create(@Valid @RequestBody body: ClassRequest, authentication: Authentication) =
        ResponseEntity.status(HttpStatus.CREATED).body(planner.createClass(authentication, body.name))
}

@RestController
@RequestMapping("/api/subjects")
class SubjectController(private val subjects: SubjectService) {
    @GetMapping
    fun list(authentication: Authentication) = subjects.list(authentication)

    @PostMapping
    fun create(@Valid @RequestBody body: SubjectRequest, authentication: Authentication) =
        ResponseEntity.status(HttpStatus.CREATED).body(subjects.create(authentication, body))

    @PutMapping("/{id}")
    fun update(@PathVariable id: Long, @Valid @RequestBody body: SubjectRequest, authentication: Authentication) =
        subjects.update(authentication, id, body)

    @DeleteMapping("/{id}")
    fun delete(@PathVariable id: Long, authentication: Authentication): ResponseEntity<Void> {
        subjects.delete(authentication, id)
        return ResponseEntity.noContent().build()
    }
}

@RestController
@RequestMapping("/api/notes")
class NoteController(private val notes: NoteService) {
    @GetMapping
    fun list(authentication: Authentication) = notes.list(authentication)

    @GetMapping("/{id}")
    fun get(@PathVariable id: Long, authentication: Authentication) = notes.get(authentication, id)

    @PostMapping
    fun create(@Valid @RequestBody body: NoteRequest, authentication: Authentication) =
        ResponseEntity.status(HttpStatus.CREATED).body(notes.create(authentication, body))

    @PutMapping("/{id}")
    fun update(@PathVariable id: Long, @Valid @RequestBody body: NoteRequest, authentication: Authentication) =
        notes.update(authentication, id, body)

    @DeleteMapping("/{id}")
    fun delete(@PathVariable id: Long, authentication: Authentication): ResponseEntity<Void> {
        notes.delete(authentication, id)
        return ResponseEntity.noContent().build()
    }

    @PostMapping("/{id}/share")
    fun share(@PathVariable id: Long, @RequestBody body: ShareRequest, authentication: Authentication) =
        notes.share(authentication, id, body.classId)

    @PostMapping("/{id}/unshare")
    fun unshare(@PathVariable id: Long, authentication: Authentication) = notes.unshare(authentication, id)
}

@RestController
@RequestMapping("/api/discussions")
class DiscussionController(private val discussions: DiscussionService) {
    @GetMapping
    fun list(authentication: Authentication) = discussions.list(authentication)

    @PostMapping
    fun create(@Valid @RequestBody body: DiscussionRequest, authentication: Authentication) =
        ResponseEntity.status(HttpStatus.CREATED).body(discussions.create(authentication, body))

    @GetMapping("/{id}/messages")
    fun messages(@PathVariable id: Long, authentication: Authentication) = discussions.messages(authentication, id)

    @PostMapping("/{id}/messages")
    fun post(@PathVariable id: Long, @Valid @RequestBody body: MessageRequest, authentication: Authentication) =
        ResponseEntity.status(HttpStatus.CREATED).body(discussions.post(authentication, id, body))
}

@RestController
@RequestMapping("/api/study")
class StudyController(private val study: StudyService) {
    @GetMapping
    fun list(authentication: Authentication) = study.mine(authentication)

    @PostMapping
    fun create(@Valid @RequestBody body: StudyRequest, authentication: Authentication) =
        ResponseEntity.status(HttpStatus.CREATED).body(study.create(authentication, body))

    @PutMapping("/{id}")
    fun update(@PathVariable id: Long, @Valid @RequestBody body: StudyRequest, authentication: Authentication) =
        study.update(authentication, id, body)

    @DeleteMapping("/{id}")
    fun delete(@PathVariable id: Long, authentication: Authentication): ResponseEntity<Void> {
        study.delete(authentication, id)
        return ResponseEntity.noContent().build()
    }
}

@RestController
@RequestMapping("/api/periods")
class PeriodController(private val planner: PlannerService) {
    @GetMapping
    fun list(authentication: Authentication) = planner.visible(authentication)

    @PostMapping
    fun create(@Valid @RequestBody body: PeriodRequest, authentication: Authentication) =
        ResponseEntity.status(HttpStatus.CREATED).body(planner.create(authentication, body))

    @PutMapping("/{id}")
    fun update(@PathVariable id: Long, @Valid @RequestBody body: PeriodRequest, authentication: Authentication) =
        planner.update(authentication, id, body)

    @DeleteMapping("/{id}")
    fun delete(@PathVariable id: Long, authentication: Authentication): ResponseEntity<Void> {
        planner.delete(authentication, id)
        return ResponseEntity.noContent().build()
    }
}

@RestController
@RequestMapping("/api/meetings")
class MeetingController(private val meetings: MeetingService) {
    @GetMapping
    fun list(authentication: Authentication) = meetings.list(authentication)

    @PostMapping
    fun create(@Valid @RequestBody body: MeetingRequest, authentication: Authentication) =
        ResponseEntity.status(HttpStatus.CREATED).body(meetings.create(authentication, body))

    @PatchMapping("/{id}")
    fun patch(@PathVariable id: Long, @RequestBody body: MeetingPatch, authentication: Authentication) =
        meetings.patch(authentication, id, body)

    @DeleteMapping("/{id}")
    fun delete(@PathVariable id: Long, authentication: Authentication): ResponseEntity<Void> {
        meetings.delete(authentication, id)
        return ResponseEntity.noContent().build()
    }
}

@RestController
class DirectoryController(private val meetings: MeetingService) {
    @GetMapping("/api/directory")
    fun directory(authentication: Authentication) = meetings.directory(authentication)
}

@RestController
class DashboardController(private val dashboard: DashboardService) {
    @GetMapping("/api/dashboard")
    fun load(authentication: Authentication) = dashboard.load(authentication)
}
