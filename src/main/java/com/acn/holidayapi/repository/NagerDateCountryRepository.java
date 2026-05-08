package com.acn.holidayapi.repository;

import com.acn.holidayapi.dto.CountryDto;
import com.acn.holidayapi.util.Constants;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.cache.annotation.Cacheable;
import org.springframework.stereotype.Repository;
import org.springframework.web.client.RestClientException;
import org.springframework.web.client.RestTemplate;

import java.util.Arrays;
import java.util.List;

/**
 * Repository for fetching supported countries from Nager.Date API.
 *
 * <p>
 * <b>Design Decisions:</b>
 * <ul>
 * <li><b>Caching:</b> Countries are cached indefinitely (they rarely
 * change)</li>
 * <li><b>Fallback:</b> If API fails, returns hardcoded list of 30+ common
 * countries</li>
 * <li><b>Graceful Degradation:</b> Service remains functional even if API is
 * down</li>
 * </ul>
 *
 * @since 1.0.0
 */
@Repository
@RequiredArgsConstructor
@Slf4j
public class NagerDateCountryRepository implements CountryDataProvider {

    private final RestTemplate restTemplate;

    @Value("${nager.api.base-url}")
    private String baseUrl;

    /**
     * Fetches supported countries with caching and fallback.
     *
     * <p>
     * <b>Cache Strategy:</b> Cache indefinitely since country list is stable
     *
     * <p>
     * <b>Fallback Strategy:</b> If API fails, return hardcoded list of
     * 30+ major countries to ensure service availability.
     *
     * @return list of supported countries
     */
    @Override
    @Cacheable(value = Constants.CACHE_COUNTRIES)
    public List<CountryDto> fetchSupportedCountries() {
        log.debug("Fetching supported countries from Nager.Date API");

        String url = baseUrl + "/AvailableCountries";

        try {
            CountryDto[] countries = restTemplate.getForObject(url, CountryDto[].class);

            if (countries == null || countries.length == 0) {
                log.warn("Received empty country list from API, using fallback");
                return getFallbackCountries();
            }

            log.info("Successfully fetched {} supported countries from API", countries.length);
            return Arrays.asList(countries);

        } catch (RestClientException e) {
            log.error("Failed to fetch countries from Nager.Date API, using fallback list", e);
            return getFallbackCountries();
        }
    }

    /**
     * Provides fallback list of major countries if API is unavailable.
     *
     * <p>
     * This ensures the service remains operational even when the external
     * API is down. Includes 30+ major countries covering most use cases.
     *
     * @return fallback list of countries
     */
    private List<CountryDto> getFallbackCountries() {
        log.info("Using fallback country list (30+ major countries)");

        return Arrays.asList(
                CountryDto.builder().countryCode("US").name("United States").build(),
                CountryDto.builder().countryCode("GB").name("United Kingdom").build(),
                CountryDto.builder().countryCode("DE").name("Germany").build(),
                CountryDto.builder().countryCode("FR").name("France").build(),
                CountryDto.builder().countryCode("CA").name("Canada").build(),
                CountryDto.builder().countryCode("AU").name("Australia").build(),
                CountryDto.builder().countryCode("NZ").name("New Zealand").build(),
                CountryDto.builder().countryCode("JP").name("Japan").build(),
                CountryDto.builder().countryCode("BR").name("Brazil").build(),
                CountryDto.builder().countryCode("MX").name("Mexico").build(),
                CountryDto.builder().countryCode("IT").name("Italy").build(),
                CountryDto.builder().countryCode("ES").name("Spain").build(),
                CountryDto.builder().countryCode("NL").name("Netherlands").build(),
                CountryDto.builder().countryCode("CH").name("Switzerland").build(),
                CountryDto.builder().countryCode("AT").name("Austria").build(),
                CountryDto.builder().countryCode("BE").name("Belgium").build(),
                CountryDto.builder().countryCode("SE").name("Sweden").build(),
                CountryDto.builder().countryCode("NO").name("Norway").build(),
                CountryDto.builder().countryCode("DK").name("Denmark").build(),
                CountryDto.builder().countryCode("FI").name("Finland").build(),
                CountryDto.builder().countryCode("PL").name("Poland").build(),
                CountryDto.builder().countryCode("PT").name("Portugal").build(),
                CountryDto.builder().countryCode("IE").name("Ireland").build(),
                CountryDto.builder().countryCode("CZ").name("Czech Republic").build(),
                CountryDto.builder().countryCode("GR").name("Greece").build(),
                CountryDto.builder().countryCode("HU").name("Hungary").build(),
                CountryDto.builder().countryCode("RO").name("Romania").build(),
                CountryDto.builder().countryCode("SK").name("Slovakia").build(),
                CountryDto.builder().countryCode("BG").name("Bulgaria").build(),
                CountryDto.builder().countryCode("HR").name("Croatia").build(),
                CountryDto.builder().countryCode("IN").name("India").build(),
                CountryDto.builder().countryCode("CN").name("China").build(),
                CountryDto.builder().countryCode("KR").name("South Korea").build(),
                CountryDto.builder().countryCode("SG").name("Singapore").build(),
                CountryDto.builder().countryCode("ZA").name("South Africa").build());
    }
}
