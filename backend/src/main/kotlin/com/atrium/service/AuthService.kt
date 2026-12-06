package com.atrium.service

import com.atrium.dto.AuthResponse
import com.atrium.dto.LoginRequest
import com.atrium.dto.RegisterRequest
import com.atrium.dto.UserDto
import com.atrium.dto.toDto
import com.atrium.error.ApiException
import com.atrium.model.Account
import com.atrium.model.Role
import com.atrium.repo.AccountRepo
import com.atrium.repo.ClassRepo
import com.atrium.security.CurrentUser
import com.atrium.security.JwtService
import com.atrium.util.parseRole
import org.springframework.http.HttpStatus
import org.springframework.security.core.Authentication
import org.springframework.security.crypto.password.PasswordEncoder
import org.springframework.stereotype.Service
import org.springframework.transaction.annotation.Transactional

@Service
@Transactional(readOnly = true)
class AuthService(
    private val accounts: AccountRepo,
    private val classes: ClassRepo,
    private val encoder: PasswordEncoder,
    private val jwt: JwtService,
    private val current: CurrentUser,
) {
    fun login(body: LoginRequest): AuthResponse {
        val email = body.email.trim().lowercase()
        val account = accounts.findByEmail(email) ?: throw ApiException(HttpStatus.UNAUTHORIZED, "Email or password is incorrect")
        if (!encoder.matches(body.password, account.passwordHash)) {
            throw ApiException(HttpStatus.UNAUTHORIZED, "Email or password is incorrect")
        }
        return AuthResponse(jwt.issue(account), account.toDto())
    }

    @Transactional
    fun register(body: RegisterRequest): AuthResponse {
        val email = body.email.trim().lowercase()
        if (accounts.findByEmail(email) != null) {
            throw ApiException(HttpStatus.CONFLICT, "An account with that email already exists")
        }
        val role = parseRole(body.role)
        val account = Account(
            name = body.name.trim(),
            email = email,
            passwordHash = encoder.encode(body.password) ?: error("Could not hash the password"),
            role = role,
        )
        when (role) {
            Role.STUDENT -> {
                val classId = body.classId ?: throw ApiException(HttpStatus.BAD_REQUEST, "Choose a class")
                account.schoolClass = classes.findById(classId).orElseThrow {
                    ApiException(HttpStatus.BAD_REQUEST, "Choose a class")
                }
            }
            Role.PARENT -> {
                val studentEmail = body.studentEmail?.trim()?.lowercase().orEmpty()
                if (studentEmail.isEmpty()) throw ApiException(HttpStatus.BAD_REQUEST, "Enter the student's email")
                val student = accounts.findByEmail(studentEmail) ?: throw ApiException(HttpStatus.BAD_REQUEST, "No student with that email")
                if (student.role != Role.STUDENT) throw ApiException(HttpStatus.BAD_REQUEST, "That email is not a student")
                account.linkedStudent = student
            }
            Role.TEACHER -> Unit
        }
        val saved = accounts.save(account)
        return AuthResponse(jwt.issue(saved), saved.toDto())
    }

    fun me(auth: Authentication): UserDto = current.get(auth).toDto()
}
