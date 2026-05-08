package com.acn.holidayapi.exception;

/**
 * Exception thrown when a country code is not supported by the API.
 *
 * <p>
 * This occurs when:
 * <ul>
 * <li>Country code doesn't exist in Nager.Date API</li>
 * <li>Country code is malformed</li>
 * <li>Country is not in the supported countries list</li>
 * </ul>
 *
 * <p>
 * Typically results in HTTP 404 Not Found response to clients.
 *
 * @since 1.0.0
 */
public class UnsupportedCountryException extends RuntimeException {

    public UnsupportedCountryException(String message) {
        super(message);
    }

    public UnsupportedCountryException(String message, Throwable cause) {
        super(message, cause);
    }
}
