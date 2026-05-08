package com.acn.holidayapi.exception;

/**
 * Exception thrown when external Nager.Date API is unavailable or returns
 * errors.
 *
 * <p>
 * This exception wraps underlying HTTP client exceptions and provides
 * a consistent way to handle external API failures.
 *
 * <p>
 * Typically results in HTTP 502 Bad Gateway response to clients.
 *
 * @since 1.0.0
 */
public class ApiException extends RuntimeException {

    public ApiException(String message) {
        super(message);
    }

    public ApiException(String message, Throwable cause) {
        super(message, cause);
    }
}
