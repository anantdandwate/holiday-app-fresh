package com.acn.holidayapi.repository;

import com.acn.holidayapi.dto.CountryDto;

import java.util.List;

/**
 * Abstraction for country data access.
 *
 * <p>
 * Provides access to the list of countries supported by the holiday API.
 * Used for validation to ensure only valid country codes are queried.
 *
 * @since 1.0.0
 */
public interface CountryDataProvider {

    /**
     * Fetches list of supported countries from external API.
     *
     * <p>
     * Implementation should:
     * <ul>
     * <li>Cache the result (countries don't change frequently)</li>
     * <li>Provide fallback list if API is unavailable</li>
     * <li>Return consistent results for the lifetime of the application</li>
     * </ul>
     *
     * @return list of available countries with codes and names
     * @throws com.acn.holidayapi.exception.ApiException if fetch fails and no
     *                                                   fallback available
     */
    List<CountryDto> fetchSupportedCountries();
}
