package com.portfolio.llmgateway.exception

import org.springframework.http.HttpStatus
import org.springframework.http.ResponseEntity
import org.springframework.web.bind.MethodArgumentNotValidException
import org.springframework.web.bind.annotation.ExceptionHandler
import org.springframework.web.bind.annotation.RestControllerAdvice
import java.time.Instant

@RestControllerAdvice
class GlobalExceptionHandler {
    @ExceptionHandler(TenantNotFoundException::class)
    fun handleTenantNotFound(exception: TenantNotFoundException): ResponseEntity<Map<String, Any?>> =
        error(HttpStatus.NOT_FOUND, exception.message ?: "Tenant not found")

    @ExceptionHandler(DuplicateTenantNameException::class)
    fun handleDuplicateTenantName(exception: DuplicateTenantNameException): ResponseEntity<Map<String, Any?>> =
        error(HttpStatus.CONFLICT, exception.message ?: "Tenant name already exists")

    @ExceptionHandler(InvalidApiKeyException::class)
    fun handleInvalidApiKey(exception: InvalidApiKeyException): ResponseEntity<Map<String, Any?>> =
        error(HttpStatus.UNAUTHORIZED, exception.message ?: "Invalid or inactive API key")

    @ExceptionHandler(RateLimitExceededException::class)
    fun handleRateLimitExceeded(exception: RateLimitExceededException): ResponseEntity<Map<String, Any?>> =
        error(HttpStatus.TOO_MANY_REQUESTS, exception.message ?: "Rate limit exceeded")

    @ExceptionHandler(BudgetExceededException::class)
    fun handleBudgetExceeded(exception: BudgetExceededException): ResponseEntity<Map<String, Any?>> =
        error(HttpStatus.PAYMENT_REQUIRED, exception.message ?: "Daily budget exceeded")

    @ExceptionHandler(MethodArgumentNotValidException::class)
    fun handleValidation(exception: MethodArgumentNotValidException): ResponseEntity<Map<String, Any?>> {
        val details = exception.bindingResult.fieldErrors.associate {
            it.field to (it.defaultMessage ?: "Invalid value")
        }
        return ResponseEntity.status(HttpStatus.BAD_REQUEST).body(
            linkedMapOf(
                "status" to HttpStatus.BAD_REQUEST.value(),
                "message" to "Validation failed",
                "timestamp" to Instant.now(),
                "errors" to details,
            ),
        )
    }

    private fun error(status: HttpStatus, message: String): ResponseEntity<Map<String, Any?>> =
        ResponseEntity.status(status).body(
            linkedMapOf(
                "status" to status.value(),
                "message" to message,
                "timestamp" to Instant.now(),
            ),
        )
}
