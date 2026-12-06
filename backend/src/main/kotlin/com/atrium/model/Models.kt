package com.atrium.model

import jakarta.persistence.Column
import jakarta.persistence.Entity
import jakarta.persistence.EnumType
import jakarta.persistence.Enumerated
import jakarta.persistence.FetchType
import jakarta.persistence.GeneratedValue
import jakarta.persistence.GenerationType
import jakarta.persistence.Id
import jakarta.persistence.JoinColumn
import jakarta.persistence.ManyToOne
import jakarta.persistence.PrePersist
import jakarta.persistence.PreUpdate
import jakarta.persistence.Table
import java.time.Instant
import java.time.LocalDateTime

enum class Role { TEACHER, STUDENT, PARENT }

enum class MeetStatus { SCHEDULED, DONE, CANCELLED }

@Entity
@Table(name = "school_classes")
class SchoolClass(
    @Column(nullable = false, unique = true)
    var name: String = "",
) {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    var id: Long = 0
}

@Entity
@Table(name = "accounts")
class Account(
    @Column(nullable = false, length = 80)
    var name: String = "",
    @Column(nullable = false, unique = true, length = 160)
    var email: String = "",
    @Column(nullable = false)
    var passwordHash: String = "",
    @Enumerated(EnumType.STRING)
    @Column(nullable = false, length = 20)
    var role: Role = Role.STUDENT,
    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "class_id")
    var schoolClass: SchoolClass? = null,
    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "linked_student_id")
    var linkedStudent: Account? = null,
) {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    var id: Long = 0
}

@Entity
@Table(name = "subjects")
class Subject(
    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "owner_id", nullable = false)
    var owner: Account? = null,
    @Column(nullable = false, length = 80)
    var name: String = "",
    @Column(length = 20)
    var code: String = "",
    @Column(nullable = false, length = 7)
    var color: String = "#1f6b4a",
) {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    var id: Long = 0
}

@Entity
@Table(name = "notes")
class Note(
    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "author_id", nullable = false)
    var author: Account? = null,
    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "subject_id")
    var subject: Subject? = null,
    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "class_id")
    var schoolClass: SchoolClass? = null,
    @Column(nullable = false, length = 200)
    var title: String = "",
    @Column(nullable = false, length = 100000)
    var content: String = "[]",
    var shared: Boolean = false,
    var updatedAt: Instant = Instant.now(),
) {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    var id: Long = 0

    @PrePersist
    @PreUpdate
    fun touch() {
        updatedAt = Instant.now()
    }
}

@Entity
@Table(name = "discussions")
class Discussion(
    @Column(nullable = false, length = 160)
    var title: String = "",
    @Column(length = 80)
    var topic: String = "",
    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "class_id")
    var schoolClass: SchoolClass? = null,
    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "created_by_id", nullable = false)
    var createdBy: Account? = null,
    var updatedAt: Instant = Instant.now(),
) {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    var id: Long = 0

    @PrePersist
    @PreUpdate
    fun touch() {
        updatedAt = Instant.now()
    }
}

@Entity
@Table(name = "chat_messages")
class Message(
    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "discussion_id", nullable = false)
    var discussion: Discussion? = null,
    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "author_id", nullable = false)
    var author: Account? = null,
    @Column(nullable = false, length = 4000)
    var body: String = "",
    var createdAt: Instant = Instant.now(),
) {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    var id: Long = 0
}

@Entity
@Table(name = "study_blocks")
class StudyBlock(
    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "student_id", nullable = false)
    var student: Account? = null,
    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "subject_id")
    var subject: Subject? = null,
    @Column(nullable = false, length = 80)
    var subjectName: String = "",
    @Column(nullable = false, length = 7)
    var color: String = "#1f6b4a",
    @Column(name = "weekday", nullable = false, length = 12)
    var day: String = "MONDAY",
    @Column(nullable = false, length = 5)
    var startTime: String = "16:00",
    @Column(nullable = false, length = 5)
    var endTime: String = "17:00",
    @Column(nullable = false, length = 2000)
    var focus: String = "",
    var done: Boolean = false,
) {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    var id: Long = 0
}

@Entity
@Table(name = "periods")
class Period(
    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "teacher_id", nullable = false)
    var teacher: Account? = null,
    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "class_id", nullable = false)
    var schoolClass: SchoolClass? = null,
    @Column(nullable = false, length = 80)
    var subject: String = "",
    @Column(name = "weekday", nullable = false, length = 12)
    var day: String = "MONDAY",
    @Column(nullable = false, length = 5)
    var startTime: String = "08:30",
    @Column(nullable = false, length = 5)
    var endTime: String = "09:15",
    @Column(length = 40)
    var room: String = "",
    @Column(nullable = false, length = 7)
    var color: String = "#1f6b4a",
) {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    var id: Long = 0
}

@Entity
@Table(name = "meetings")
class Meeting(
    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "teacher_id", nullable = false)
    var teacher: Account? = null,
    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "student_id", nullable = false)
    var student: Account? = null,
    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "parent_id")
    var parent: Account? = null,
    @Column(length = 80)
    var parentName: String = "",
    var startsAt: LocalDateTime = LocalDateTime.now(),
    var durationMin: Int = 20,
    @Column(length = 40)
    var room: String = "",
    @Column(length = 4000)
    var agenda: String = "",
    @Column(length = 4000)
    var notes: String = "",
    @Column(length = 4000)
    var parentNote: String = "",
    @Enumerated(EnumType.STRING)
    @Column(nullable = false, length = 20)
    var status: MeetStatus = MeetStatus.SCHEDULED,
) {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    var id: Long = 0
}
