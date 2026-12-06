package com.atrium.seed

import com.atrium.model.Account
import com.atrium.model.Discussion
import com.atrium.model.MeetStatus
import com.atrium.model.Meeting
import com.atrium.model.Message
import com.atrium.model.Note
import com.atrium.model.Period
import com.atrium.model.Role
import com.atrium.model.SchoolClass
import com.atrium.model.StudyBlock
import com.atrium.model.Subject
import com.atrium.repo.AccountRepo
import com.atrium.repo.ClassRepo
import com.atrium.repo.DiscussionRepo
import com.atrium.repo.MeetingRepo
import com.atrium.repo.MessageRepo
import com.atrium.repo.NoteRepo
import com.atrium.repo.PeriodRepo
import com.atrium.repo.StudyRepo
import com.atrium.repo.SubjectRepo
import org.springframework.boot.CommandLineRunner
import org.springframework.security.crypto.password.PasswordEncoder
import org.springframework.stereotype.Component
import org.springframework.transaction.annotation.Transactional
import java.time.Instant
import java.time.LocalDateTime

@Component
class DataSeeder(
    private val accounts: AccountRepo,
    private val classes: ClassRepo,
    private val subjects: SubjectRepo,
    private val notes: NoteRepo,
    private val periods: PeriodRepo,
    private val discussions: DiscussionRepo,
    private val messages: MessageRepo,
    private val studies: StudyRepo,
    private val meetings: MeetingRepo,
    private val encoder: PasswordEncoder,
) : CommandLineRunner {
    @Transactional
    override fun run(vararg args: String) {
        if (accounts.count() > 0) return
        val hash = encoder.encode("atrium123") ?: error("Could not hash the sample password")
        val classA = classes.save(SchoolClass(name = "10-A"))
        val classB = classes.save(SchoolClass(name = "10-B"))

        fun person(name: String, email: String, role: Role, schoolClass: SchoolClass? = null, student: Account? = null) =
            accounts.save(
                Account(
                    name = name,
                    email = email,
                    passwordHash = hash,
                    role = role,
                    schoolClass = schoolClass,
                    linkedStudent = student,
                ),
            )

        val rao = person("Meera Rao", "rao@atrium.school", Role.TEACHER)
        val iyer = person("Arun Iyer", "iyer@atrium.school", Role.TEACHER)
        val qureshi = person("Laila Qureshi", "qureshi@atrium.school", Role.TEACHER)
        val aanya = person("Aanya Shah", "aanya@atrium.school", Role.STUDENT, classA)
        val kabir = person("Kabir Menon", "kabir@atrium.school", Role.STUDENT, classA)
        val vikram = person("Vikram Shah", "vikram@atrium.school", Role.PARENT, student = aanya)

        fun subject(owner: Account, name: String, code: String, color: String) =
            subjects.save(Subject(owner = owner, name = name, code = code, color = color))

        val math = "#1f6b4a"
        val english = "#b85a32"
        val physics = "#243e66"
        val history = "#6b4c7a"
        val raoMath = subject(rao, "Mathematics", "MATH", math)
        val raoPhysics = subject(rao, "Physics", "PHY", physics)
        subject(iyer, "English", "ENG", english)
        subject(qureshi, "History", "HIST", history)
        val aanyaMath = subject(aanya, "Mathematics", "MATH", math)
        subject(aanya, "Physics", "PHY", physics)
        subject(aanya, "English", "ENG", english)
        subject(aanya, "History", "HIST", history)
        subject(aanya, "Art journal", "ART", "#8a5a2c")
        subject(kabir, "Mathematics", "MATH", math)
        val kabirPhysics = subject(kabir, "Physics", "PHY", physics)
        subject(kabir, "English", "ENG", english)

        fun period(teacher: Account, schoolClass: SchoolClass, subjectName: String, day: String, start: String, end: String, room: String, color: String) {
            periods.save(
                Period(
                    teacher = teacher,
                    schoolClass = schoolClass,
                    subject = subjectName,
                    day = day,
                    startTime = start,
                    endTime = end,
                    room = room,
                    color = color,
                ),
            )
        }

        period(rao, classA, "Mathematics", "MONDAY", "08:30", "09:15", "Room 12", math)
        period(iyer, classA, "English", "MONDAY", "09:20", "10:05", "Room 4", english)
        period(rao, classA, "Physics", "MONDAY", "10:25", "11:10", "Lab 1", physics)
        period(rao, classB, "Mathematics", "MONDAY", "12:00", "12:45", "Room 12", math)

        period(iyer, classA, "English", "TUESDAY", "08:30", "09:15", "Room 4", english)
        period(rao, classA, "Mathematics", "TUESDAY", "09:20", "10:05", "Room 12", math)
        period(qureshi, classA, "History", "TUESDAY", "10:25", "11:10", "Room 9", history)

        period(rao, classA, "Physics", "WEDNESDAY", "08:30", "09:15", "Lab 1", physics)
        period(iyer, classA, "English", "WEDNESDAY", "09:20", "10:05", "Room 4", english)
        period(rao, classA, "Mathematics", "WEDNESDAY", "10:25", "11:10", "Room 12", math)
        period(rao, classB, "Mathematics", "WEDNESDAY", "12:00", "12:45", "Room 12", math)

        period(rao, classA, "Mathematics", "THURSDAY", "08:30", "09:15", "Room 12", math)
        period(qureshi, classA, "History", "THURSDAY", "09:20", "10:05", "Room 9", history)
        period(iyer, classA, "English", "THURSDAY", "10:25", "11:10", "Room 4", english)

        period(iyer, classA, "English", "FRIDAY", "08:30", "09:15", "Room 4", english)
        period(rao, classA, "Physics", "FRIDAY", "09:20", "10:05", "Lab 1", physics)
        period(rao, classA, "Mathematics", "FRIDAY", "10:25", "11:10", "Room 12", math)
        period(rao, classB, "Mathematics", "FRIDAY", "12:00", "12:45", "Room 8", math)

        fun note(author: Account, subject: Subject, noteTitle: String, content: String, shared: Boolean, schoolClass: SchoolClass?) {
            notes.save(
                Note(
                    author = author,
                    subject = subject,
                    title = noteTitle,
                    content = content.trim(),
                    shared = shared,
                    schoolClass = schoolClass,
                ),
            )
        }

        note(rao, raoMath, "Quadratics", QUADRATICS, true, classA)
        note(rao, raoPhysics, "Pendulum lab", PENDULUM, true, classA)
        note(iyer, subjects.findByOwnerIdOrderByNameAsc(iyer.id).first(), "How a paragraph earns its place", PARAGRAPH, true, classA)
        note(aanya, aanyaMath, "Formula sheet", FORMULA, false, null)
        note(kabir, kabirPhysics, "Lab questions I still have", LAB_QUESTIONS, false, null)

        val homework = discussions.save(Discussion(title = "Homework desk", topic = "Homework", schoolClass = classA, createdBy = rao))
        val lab = discussions.save(Discussion(title = "Physics lab", topic = "Lab", schoolClass = classA, createdBy = rao))

        fun say(discussion: Discussion, author: Account, body: String) {
            messages.save(Message(discussion = discussion, author = author, body = body))
            discussion.updatedAt = Instant.now()
            discussions.save(discussion)
        }

        say(homework, aanya, "Is exercise 4.2, questions 6 to 10, due on Wednesday?")
        say(homework, rao, "Yes. Show the discriminant check, not only the final roots.")
        say(homework, kabir, "I got two roots for question 7. I'll bring the working.")
        say(homework, iyer, "Essay drafts: bring a printed introduction on Thursday.")
        say(lab, rao, "Measure ten swings, then divide. Don't start the stopwatch on the first swing.")
        say(lab, aanya, "Do we submit the graph on paper or in the notebook?")
        say(lab, rao, "In the notebook, with the length in centimetres.")

        fun study(student: Account, subject: Subject, day: String, start: String, end: String, focus: String) {
            studies.save(
                StudyBlock(
                    student = student,
                    subject = subject,
                    subjectName = subject.name,
                    color = subject.color,
                    day = day,
                    startTime = start,
                    endTime = end,
                    focus = focus,
                ),
            )
        }

        study(aanya, aanyaMath, "MONDAY", "16:30", "17:30", "Finish exercise 4.2, questions 6 to 10")
        study(aanya, subjects.findByOwnerIdOrderByNameAsc(aanya.id).first { it.name == "English" }, "WEDNESDAY", "17:00", "18:00", "Draft the introduction paragraph")
        study(aanya, subjects.findByOwnerIdOrderByNameAsc(aanya.id).first { it.name == "Physics" }, "THURSDAY", "16:00", "17:15", "Average the three pendulum timings")
        study(kabir, subjects.findByOwnerIdOrderByNameAsc(kabir.id).first { it.name == "Mathematics" }, "TUESDAY", "18:00", "19:00", "Redo the exercises I missed")
        study(kabir, kabirPhysics, "THURSDAY", "17:30", "18:15", "Draw the period graph in the notebook")

        meetings.save(
            Meeting(
                teacher = rao,
                student = aanya,
                parent = vikram,
                parentName = vikram.name,
                startsAt = LocalDateTime.of(2026, 12, 8, 16, 30),
                durationMin = 25,
                room = "Staff room 2",
                agenda = "Term progress: quadratics target and the lab book",
                parentNote = "Aanya has football until 4:10. Starting at 4:30 is right.",
                status = MeetStatus.SCHEDULED,
            ),
        )
        meetings.save(
            Meeting(
                teacher = iyer,
                student = aanya,
                parent = vikram,
                parentName = vikram.name,
                startsAt = LocalDateTime.of(2026, 12, 10, 15, 40),
                durationMin = 20,
                room = "Room 4",
                agenda = "Look at the essay introduction together",
                status = MeetStatus.SCHEDULED,
            ),
        )
        meetings.save(
            Meeting(
                teacher = rao,
                student = kabir,
                parentName = "Smt. Menon",
                startsAt = LocalDateTime.of(2026, 12, 3, 16, 0),
                durationMin = 15,
                room = "Staff room 2",
                agenda = "Catch up on the missed exercises",
                notes = "Kabir will submit exercise 4.1 by Monday.",
                status = MeetStatus.DONE,
            ),
        )
    }
}

private const val QUADRATICS =
    """[{"insert":"Quadratics"},{"insert":"\n","attributes":{"header":1}},{"insert":"The standard form is ax² + bx + c = 0. The "},{"insert":"discriminant","attributes":{"bold":true}},{"insert":" is b² − 4ac."},{"insert":"\n"},{"insert":"If the discriminant is positive, there are two real roots."},{"insert":"\n","attributes":{"list":"bullet"}},{"insert":"If it is zero, the root repeats."},{"insert":"\n","attributes":{"list":"bullet"}},{"insert":"If it is negative, the roots are not real."},{"insert":"\n","attributes":{"list":"bullet"}},{"insert":"For homework, questions 6 to 10 need the discriminant written out, not only the final answer."},{"insert":"\n"}]"""

private const val PENDULUM =
    """[{"insert":"Pendulum lab"},{"insert":"\n","attributes":{"header":1}},{"insert":"Record the length in centimetres and the time for 10 swings, then divide. Do not start the stopwatch on the first swing."},{"insert":"\n"},{"insert":"Take three timings and average them."},{"insert":"\n","attributes":{"list":"bullet"}},{"insert":"Keep the angle small."},{"insert":"\n","attributes":{"list":"bullet"}},{"insert":"Graph period against length in the notebook."},{"insert":"\n","attributes":{"list":"bullet"}}]"""

private const val PARAGRAPH =
    """[{"insert":"How a paragraph earns its place"},{"insert":"\n","attributes":{"header":1}},{"insert":"A paragraph in this essay does one job. The first sentence names that job. The last sentence hands the reader to the next idea."},{"insert":"\n"},{"insert":"Start from the text, not from a moral."},{"insert":"\n","attributes":{"list":"ordered"}},{"insert":"Quote a short line, then say what it does."},{"insert":"\n","attributes":{"list":"ordered"}},{"insert":"Cut any sentence that repeats the sentence before it."},{"insert":"\n","attributes":{"list":"ordered"}},{"insert":"Thursday's draft is the introduction only. Print it."},{"insert":"\n"}]"""

private const val FORMULA =
    """[{"insert":"Formula sheet"},{"insert":"\n","attributes":{"header":1}},{"insert":"I mix up the quadratic formula when I rush. Write the discriminant on its own line first."},{"insert":"\n"},{"insert":"Discriminant before the formula."},{"insert":"\n","attributes":{"list":"bullet"}},{"insert":"Units on every physics answer."},{"insert":"\n","attributes":{"list":"bullet"}},{"insert":"English: one job per paragraph."},{"insert":"\n","attributes":{"list":"bullet"}}]"""

private const val LAB_QUESTIONS =
    """[{"insert":"Lab questions I still have"},{"insert":"\n","attributes":{"header":1}},{"insert":"Is the length to the centre of the bob, or to the end of the string? Ask before Thursday."},{"insert":"\n"}]"""
