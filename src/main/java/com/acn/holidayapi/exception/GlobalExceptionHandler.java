package com.acn.holidayapi.exception;

import com.acn.holidayapi.dto.ErrorResponse;
import jakarta.validation.ConstraintViolationException;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.MethodArgumentNotValidException;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;
import org.springframework.web.context.request.WebRequest;

import java.time.LocalDateTime;
import java.util.HashMap;
import java.util.Map;

/**
 * Global exception handler for consistent error responses.
 */
@RestControllerAdvice
@Slf4j
public class GlobalExceptionHandler {

        /**
         * Handles unsupported country code errors (404).
         */
        @ExceptionHandler(UnsupportedCountryException.class)
        public ResponseEntity<ErrorResponse> handleUnsupportedCountry(
                        UnsupportedCountryException ex, WebRequest request) {

                log.warn("Unsupported country requested: {}", ex.getMessage());

                ErrorResponse error = buildErrorResponse(
                                HttpStatus.NOT_FOUND,
                                "Not Found",
                                ex.getMessage(),
                                extractPath(request));

                return ResponseEntity.status(HttpStatus.NOT_FOUND).body(error);
        }

        /**
         * Handles external API failures (502).
         */
        @ExceptionHandler(ApiException.class)
        public ResponseEntity<ErrorResponse> handleApiException(
                        ApiException ex, WebRequest request) {

                log.error("External API error: {}", ex.getMessage(), ex);

                ErrorResponse error = buildErrorResponse(
                                HttpStatus.BAD_GATEWAY,
                                "Bad Gateway",
                                ex.getMessage(),
                                extractPath(request));

                return ResponseEntity.status(HttpStatus.BAD_GATEWAY).body(error);
        }

        /**
         * Handles Bean Validation errors (400).
         */
        @ExceptionHandler(MethodArgumentNotValidException.class)
        public ResponseEntity<ErrorResponse> handleValidationException(
                        MethodArgumentNotValidException ex, WebRequest request) {

                log.warn("Validation failed: {}", ex.getMessage());

                Map<String, String> validationErrors = new HashMap<>();
                ex.getBindingResult().getFieldErrors()
                                .forEach(error -> validationErrors.put(error.getField(), error.getDefaultMessage()));

                ErrorResponse error = ErrorResponse.builder()
                                .timestamp(LocalDateTime.now())
                                .status(HttpStatus.BAD_REQUEST.value())
                                .error("Bad Request")
                                .message("Validation failed for one or more fields")
                                .path(extractPath(request))
                                .validationErrors(validationErrors)
                                .build();

                return ResponseEntity.badRequest().body(error);
        }

        /**
         * Handles constraint violations (400).
         */
        @ExceptionHandler(ConstraintViolationException.class)
        public ResponseEntity<ErrorResponse> handleConstraintViolation(
                        ConstraintViolationException ex, WebRequest request) {

                log.warn("Constraint violation: {}", ex.getMessage());

                Map<String, String> validationErrors = new HashMap<>();
                ex.getConstraintViolations().forEach(violation -> validationErrors.put(
                                violation.getPropertyPath().toString(),
                                violation.getMessage()));

                ErrorResponse error = ErrorResponse.builder()
                                .timestamp(LocalDateTime.now())
                                .status(HttpStatus.BAD_REQUEST.value())
                                .error("Bad Request")
                                .message("Validation failed for one or more parameters")
                                .path(extractPath(request))
                                .validationErrors(validationErrors)
                                .build();

                return ResponseEntity.badRequest().body(error);
        }

        /**
         * Catches all other exceptions (500).
         */
        @ExceptionHandler(Exception.class)
        public ResponseEntity<ErrorResponse> handleGenericException(
                        Exception ex, WebRequest request) {

                log.error("Unexpected error occurred", ex);

                ErrorResponse error = buildErrorResponse(
                                HttpStatus.INTERNAL_SERVER_ERROR,
                                "Internal Server Error",
                                "An unexpected error occurred. Please try again later.",
                                extractPath(request));

                return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).body(error);
        }

        // ==================== Helper Methods ====================

        /**
         * Factory method for creating ErrorResponse.
         */
        private ErrorResponse buildErrorResponse(
                        HttpStatus status, String error, String message, String path) {

                return ErrorResponse.builder()
                                .timestamp(LocalDateTime.now())
                                .status(status.value())
                                .error(error)
                                .message(message)
                                .path(path)
                                .build();
        }

        /**
         * Extracts request path from WebRequest, removing "uri=" prefix.
         */
        private String extractPath(WebRequest request) {
                return request.getDescription(false).replace("uri=", "");
        }
}
