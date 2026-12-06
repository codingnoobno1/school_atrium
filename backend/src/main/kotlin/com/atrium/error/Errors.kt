package com.atrium.error

import org.springframework.http.HttpStatus
import org.springframework.http.ResponseEntity
import org.springframework.http.converter.HttpMessageNotReadableException
import org.springframework.security.access.AccessDeniedException
import org.springframework.web.bind.MethodArgumentNotValidException
import org.springframework.web.bind.annotation.ExceptionHandler
import org.springframework.web.bind.annotation.RestControllerAdvice

class ApiException(val status: HttpStatus, message: String) : RuntimeException(message)

@RestControllerAdvice
class ApiErrors {
    @ExceptionHandler(ApiException::class)
    fun api(ex: ApiException): ResponseEntity<Map<String, String>> =
        ResponseEntity.status(ex.status).body(mapOf("error" to (ex.message ?: "Request failed")))

    @ExceptionHandler(MethodArgumentNotValidException::class)
    fun invalid(ex: MethodArgumentNotValidException): ResponseEntity<Map<String, String>> {
        val message = ex.bindingResult.fieldErrors.joinToString("; ") { err ->
            "${err.field} ${err.defaultMessage ?: "is invalid"}"
        }.ifBlank { "Check the form" }
        return ResponseEntity.badRequest().body(mapOf("error" to message))
    }

    @ExceptionHandler(HttpMessageNotReadableException::class)
    fun unreadable(): ResponseEntity<Map<String, String>> =
        ResponseEntity.badRequest().body(mapOf("error" to "Check the form and try again"))

    @ExceptionHandler(AccessDeniedException::class)
    fun denied(): ResponseEntity<Map<String, String>> =
        ResponseEntity.status(HttpStatus.FORBIDDEN).body(mapOf("error" to "Not allowed"))

    @ExceptionHandler(Exception::class)
    fun unexpected(ex: Exception): ResponseEntity<Map<String, String>> {
        ex.printStackTrace()
        val detail = ex.message?.take(300)?.ifBlank { null } ?: "Something went wrong on the school server"
        return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).body(mapOf("error" to detail))
    }
}
