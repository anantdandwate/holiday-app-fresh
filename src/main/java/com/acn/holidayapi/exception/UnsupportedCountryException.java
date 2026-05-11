package com.acn.holidayapi.exception;

/**
 * Thrown when a country code is not supported.
 */
public class UnsupportedCountryException extends RuntimeException {

    public UnsupportedCountryException(String message) {
        super(message);
    }

    public UnsupportedCountryException(String message, Throwable cause) {
        super(message, cause);
    }
}
