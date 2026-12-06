package com.atrium.security

import com.atrium.error.ApiException
import com.atrium.model.Account
import com.atrium.repo.AccountRepo
import org.springframework.http.HttpStatus
import org.springframework.security.core.Authentication
import org.springframework.stereotype.Component
import org.springframework.transaction.annotation.Transactional

@Component
class CurrentUser(private val accounts: AccountRepo) {
    @Transactional(readOnly = true)
    fun get(auth: Authentication?): Account {
        val email = auth?.name ?: throw ApiException(HttpStatus.UNAUTHORIZED, "Sign in again")
        return accounts.findByEmail(email) ?: throw ApiException(HttpStatus.UNAUTHORIZED, "Sign in again")
    }
}
