package com.atrium.repo

import com.atrium.model.Account
import com.atrium.model.Discussion
import com.atrium.model.Meeting
import com.atrium.model.Message
import com.atrium.model.Note
import com.atrium.model.Period
import com.atrium.model.Role
import com.atrium.model.SchoolClass
import com.atrium.model.StudyBlock
import com.atrium.model.Subject
import org.springframework.data.jpa.repository.JpaRepository
import org.springframework.data.jpa.repository.Query

interface AccountRepo : JpaRepository<Account, Long> {
    @Query(
        """
        select a from Account a
        left join fetch a.schoolClass
        left join fetch a.linkedStudent
        where lower(a.email) = lower(:email)
        """,
    )
    fun findByEmail(email: String): Account?

    @Query(
        """
        select a from Account a
        left join fetch a.schoolClass
        left join fetch a.linkedStudent
        where a.role = :role
        """,
    )
    fun findByRole(role: Role): List<Account>

    fun findFirstByLinkedStudentId(studentId: Long): Account?
}

interface ClassRepo : JpaRepository<SchoolClass, Long> {
    fun findByName(name: String): SchoolClass?
}

interface SubjectRepo : JpaRepository<Subject, Long> {
    fun findByOwnerIdOrderByNameAsc(ownerId: Long): List<Subject>
}

interface NoteRepo : JpaRepository<Note, Long> {
    @Query(
        """
        select distinct n from Note n
        join fetch n.author
        left join fetch n.subject
        left join fetch n.schoolClass
        where n.author.id = :authorId
        """,
    )
    fun authored(authorId: Long): List<Note>

    @Query(
        """
        select distinct n from Note n
        join fetch n.author
        left join fetch n.subject
        left join fetch n.schoolClass
        where n.shared = true and n.schoolClass.id = :classId
        """,
    )
    fun sharedWithClass(classId: Long): List<Note>

    @Query(
        """
        select distinct n from Note n
        join fetch n.author
        left join fetch n.subject
        left join fetch n.schoolClass
        where n.shared = true
        """,
    )
    fun allShared(): List<Note>

    fun findBySubjectId(subjectId: Long): List<Note>
}

interface DiscussionRepo : JpaRepository<Discussion, Long> {
    @Query("select distinct d from Discussion d left join fetch d.schoolClass left join fetch d.createdBy")
    fun allFetched(): List<Discussion>
}

interface MessageRepo : JpaRepository<Message, Long> {
    @Query(
        """
        select m from Message m
        join fetch m.author
        where m.discussion.id = :id
        order by m.createdAt asc
        """,
    )
    fun thread(id: Long): List<Message>

    fun countByDiscussionId(discussionId: Long): Long
}

interface StudyRepo : JpaRepository<StudyBlock, Long> {
    @Query("select s from StudyBlock s left join fetch s.subject where s.student.id = :studentId")
    fun forStudent(studentId: Long): List<StudyBlock>

    fun findBySubjectId(subjectId: Long): List<StudyBlock>
}

interface PeriodRepo : JpaRepository<Period, Long> {
    @Query("select distinct p from Period p join fetch p.teacher join fetch p.schoolClass")
    fun allFetched(): List<Period>

    @Query(
        """
        select distinct p from Period p
        join fetch p.teacher
        join fetch p.schoolClass
        where p.schoolClass.id = :classId
        """,
    )
    fun forClass(classId: Long): List<Period>

    @Query("select p from Period p where p.teacher.id = :teacherId")
    fun forTeacher(teacherId: Long): List<Period>

    @Query("select p from Period p where p.schoolClass.id = :classId")
    fun forClassPlain(classId: Long): List<Period>
}

interface MeetingRepo : JpaRepository<Meeting, Long> {
    @Query(
        """
        select distinct m from Meeting m
        join fetch m.teacher
        join fetch m.student
        left join fetch m.parent
        where m.teacher.id = :id or m.student.id = :id or m.parent.id = :id
        """,
    )
    fun involving(id: Long): List<Meeting>
}
