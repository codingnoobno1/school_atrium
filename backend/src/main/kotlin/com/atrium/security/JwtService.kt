package com.atrium.security

import com.atrium.model.Account
import io.jsonwebtoken.Jwts
import io.jsonwebtoken.security.Keys
import org.springframework.beans.factory.annotation.Value
import org.springframework.stereotype.Service
import java.util.Date
import javax.crypto.SecretKey

@Service
class JwtService(
    @Value("\${atrium.jwt-secret}") secret: String,
    @Value("\${atrium.jwt-days:14}") private val days: Long,
) {
    private val key: SecretKey = Keys.hmacShaKeyFor(secret.toByteArray(Charsets.UTF_8))

    fun issue(account: Account): String {
        val now = Date()
        val exp = Date(now.time + days * 86_400_000L)
        return Jwts.builder()
            .subject(account.email)
            .claim("role", account.role.name)
            .issuedAt(now)
            .expiration(exp)
            .signWith(key)
            .compact()
    }

    fun email(token: String): String? = try {
        Jwts.parser().verifyWith(key).build().parseSignedClaims(token).payload.subject
    } catch (_: Exception) {
        null
    }
}
