package com.acn.holidayapi.util;

/**
 * Application-wide constants.
 *
 * <p>
 * Centralizes magic values and configuration constants
 * that are used across multiple classes.
 *
 */
public final class Constants {

    private Constants() {
        // Prevent instantiation
        throw new UnsupportedOperationException("This is a utility class and cannot be instantiated");
    }

    // Cache Names
    public static final String CACHE_HOLIDAYS = "holidays";
    public static final String CACHE_COUNTRIES = "countries";

    // API Endpoints (relative paths)
    public static final String API_BASE_PATH = "/api/v1/holidays";
    public static final String ENDPOINT_LAST_CELEBRATED = "/last/{countryCode}";
    public static final String ENDPOINT_WEEKDAY_COUNT = "/weekday-count";
    public static final String ENDPOINT_COMMON = "/common";

    // Default Values (overridable via properties)
    public static final int DEFAULT_LAST_HOLIDAYS_LIMIT = 3;
    public static final int DEFAULT_YEARS_TO_LOOK_BACK = 2;

    // Validation Messages
    public static final String VALIDATION_COUNTRY_CODE_BLANK = "Country code cannot be blank";
    public static final String VALIDATION_COUNTRY_CODE_SIZE = "Country code must be exactly 2 characters";
    public static final String VALIDATION_YEAR_MIN = "Year must be 2015 or later (Nager.Date API data limitation)";
    public static final String VALIDATION_YEAR_MAX = "Year must be 2030 or earlier (Nager.Date API data limitation)";
    public static final String VALIDATION_LIMIT_MIN = "Limit must be at least 1";
    public static final String VALIDATION_LIMIT_MAX = "Limit cannot exceed 20";
}
