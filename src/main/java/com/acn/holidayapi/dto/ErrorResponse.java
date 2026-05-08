package com.acn.holidayapi.dto;

import com.fasterxml.jackson.annotation.JsonInclude;
import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Builder;
import lombok.Value;

import java.time.LocalDateTime;
import java.util.Map;

/**
 * Standardized error response DTO for all API errors.
 *
 * <p>
 * Provides consistent error structure across all endpoints,
 * making it easier for clients to handle errors uniformly.
 *
 * <p>
 * <b>Design Choice:</b> Using dedicated DTO instead of
 * {@code Map<String, Object>} provides:
 * <ul>
 * <li>Type safety at compile time</li>
 * <li>Clear API documentation</li>
 * <li>Consistent error structure</li>
 * <li>Easy to serialize/deserialize</li>
 * </ul>
 *
 * @since 1.0.0
 */
@Value
@Builder
@Schema(description = "Error response")
public class ErrorResponse {

        @Schema(description = "Timestamp when error occurred", example = "2024-05-08T10:15:30", required = true)
        LocalDateTime timestamp;

        @Schema(description = "HTTP status code", example = "400", required = true)
        int status;

        @Schema(description = "Error type/category", example = "Bad Request", required = true)
        String error;

        @Schema(description = "Detailed error message", example = "Invalid country code format", required = true)
        String message;

        @Schema(description = "Request path that caused the error", example = "/api/v1/holidays/last/XX")
        @JsonInclude(JsonInclude.Include.NON_NULL) // Only include if not null
        String path;

        @Schema(description = "Field-level validation errors")
        @JsonInclude(JsonInclude.Include.NON_NULL)
        Map<String, String> validationErrors;
}
