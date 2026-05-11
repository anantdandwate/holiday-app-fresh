package com.acn.holidayapi.repository;

import com.acn.holidayapi.model.Holiday;

import java.util.List;

/**
 * Abstraction for holiday data access.
 */
public interface HolidayDataProvider {

    /**
     * Retrieves all public holidays for a given year and country.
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
