package com.gym.membership.exceptions

import org.springframework.dao.DataIntegrityViolationException
import org.springframework.http.HttpStatus
import org.springframework.http.ResponseEntity
import org.springframework.web.bind.annotation.ExceptionHandler
import org.springframework.web.bind.annotation.RestControllerAdvice
import java.time.LocalDateTime

@RestControllerAdvice
class GlobalExceptionHandler {

    // 400 BAD REQUEST (Validaciones de negocio)
    @ExceptionHandler(IllegalArgumentException::class)
    fun handleBadRequest(e: IllegalArgumentException): ResponseEntity<Map<String, Any>> {
        return buildResponse(HttpStatus.BAD_REQUEST, e.message ?: "Invalid request")
    }

    // 409 CONFLICT (Reglas de estado)
    @ExceptionHandler(IllegalStateException::class)
    fun handleConflict(e: IllegalStateException): ResponseEntity<Map<String, Any>> {
        return buildResponse(HttpStatus.CONFLICT, e.message ?: "State conflict")
    }

    // 409 CONFLICT (Errores de Base de Datos / Duplicados) - NUEVO
    @ExceptionHandler(DataIntegrityViolationException::class)
    fun handleDatabaseError(e: DataIntegrityViolationException): ResponseEntity<Map<String, Any>> {
        return buildResponse(HttpStatus.CONFLICT, "Database error: Duplicate entry or constraint violation")
    }

    // 404 NOT FOUND o 500 GENÉRICO
    @ExceptionHandler(RuntimeException::class)
    fun handleNotFound(e: RuntimeException): ResponseEntity<Map<String, Any>> {
        if (e.message?.contains("not found", ignoreCase = true) == true) {
            return buildResponse(HttpStatus.NOT_FOUND, e.message!!)
        }
        return buildResponse(HttpStatus.INTERNAL_SERVER_ERROR, e.message ?: "Internal Error")
    }

    private fun buildResponse(status: HttpStatus, message: String): ResponseEntity<Map<String, Any>> {
        val body = mapOf(
            "timestamp" to LocalDateTime.now(),
            "status" to status.value(),
            "error" to status.reasonPhrase,
            "message" to message
        )
        return ResponseEntity(body, status)
    }
}