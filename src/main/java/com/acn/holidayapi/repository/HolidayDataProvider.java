package com.acn.holidayapi.repository;

import com.acn.holidayapi.model.Holiday;

import java.util.List;

/**
 * Abstraction for holiday data access.
 *
 * <p>
 * <b>Dependency Inversion Principle:</b> Services depend on this interface,
 * not on concrete implementations. This design provides:
 * <ul>
 * <li>Easy mocking in tests - no need for complex WebClient mocking</li>
 * <li>Swappable implementations - can add database caching layer later</li>
 * <li>Clear contract - defines what operations are available</li>
 * <li>Loose coupling - service layer is independent of API client details</li>
 * </ul>
 *
 * <p>
 * <b>Design Choice:</b> Interface instead of direct concrete class dependency
 * makes the codebase more flexible and testable.
 *
 * @since 1.0.0
 */
public interface HolidayDataProvider {

    /**
     * Retrieves all public holidays for a given year and country.
     *
     * <p>
     * Implementation should:
     * <ul>
     * <li>Cache results to minimize external API calls</li>
     * <li>Retry on transient failures</li>
     * <li>Throw {@link com.acn.holidayapi.exception.UnsupportedCountryException}
     * if country code is invalid (404 from API)</li>
     * <li>Throw {@link com.acn.holidayapi.exception.ApiException}
     * if API is unavailable or returns errors</li>
     * </ul>
     *
     * @param year        the year to query (typically 1900-2100)
     * @param countryCode ISO 3166-1 alpha-2 country code (e.g., "US", "GB")
     * @return list of holidays for the year, empty list if none found
     * @throws com.acn.holidayapi.exception.UnsupportedCountryException if country
     *                                                                  not
     *                                                                  supported
     * @throws com.acn.holidayapi.exception.ApiException                if API call
     *                                                                  fails
     */
    List<Holiday> getPublicHolidays(int year, String countryCode);
}
