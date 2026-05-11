package com.acn.holidayapi.repository;

import com.acn.holidayapi.dto.CountryDto;

import java.util.List;

/**
 * Abstraction for country data access.
 */
public interface CountryDataProvider {

    /**
     * Fetches list of supported countries from external API.
     *
     * @return list of available countries with codes and names
     * @throws com.acn.holidayapi.exception.ApiException if fetch fails and no
     *                                                   fallback available
     */
    List<CountryDto> fetchSupportedCountries();
}
