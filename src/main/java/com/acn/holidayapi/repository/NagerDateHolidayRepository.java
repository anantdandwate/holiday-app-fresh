package com.acn.holidayapi.repository;

import com.acn.holidayapi.exception.ApiException;
import com.acn.holidayapi.exception.UnsupportedCountryException;
import com.acn.holidayapi.model.Holiday;
import com.acn.holidayapi.util.Constants;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.cache.annotation.Cacheable;
import org.springframework.http.HttpStatus;
import org.springframework.retry.annotation.Backoff;
import org.springframework.retry.annotation.Retryable;
import org.springframework.stereotype.Repository;
import org.springframework.web.client.HttpClientErrorException;
import org.springframework.web.client.RestClientException;
import org.springframework.web.client.RestTemplate;

import java.util.Arrays;
import java.util.Collections;
import java.util.List;

/**
 * Nager.Date-backed holiday repository.
 */
@Repository
@RequiredArgsConstructor
@Slf4j
public class NagerDateHolidayRepository implements HolidayDataProvider {

    private final RestTemplate restTemplate;

    @Value("${nager.api.base-url}")
    private String baseUrl;

    /**
     * Fetches public holidays with caching and retry support.
     *
     * @param year        the year to query
     * @param countryCode ISO 3166-1 alpha-2 country code
     * @return list of holidays, empty if none found
     * @throws UnsupportedCountryException if country code not found (404)
     * @throws ApiException                if API call fails after retries
     */
    @Override
    @Cacheable(value = Constants.CACHE_HOLIDAYS, key = "#year + '-' + #countryCode")
    @Retryable(retryFor = {
            RestClientException.class }, maxAttempts = 3, backoff = @Backoff(delay = 1000, multiplier = 2, maxDelay = 5000))
    public List<Holiday> getPublicHolidays(int year, String countryCode) {
        log.debug("Fetching public holidays for year {} and country code: {}", year, countryCode);

        String url = baseUrl + "/PublicHolidays/{year}/{countryCode}";

        try {
            Holiday[] holidays = restTemplate.getForObject(
                    url,
                    Holiday[].class,
                    year,
                    countryCode);

            if (holidays == null) {
                log.warn("Received null response from Nager.Date API for {}/{}", year, countryCode);
                return Collections.emptyList();
            }

            log.debug("Successfully fetched {} holidays for {}/{}", holidays.length, year, countryCode);
            return Arrays.asList(holidays);

        } catch (HttpClientErrorException.NotFound e) {
            log.warn("Country code not found: {}", countryCode);
            throw new UnsupportedCountryException(
                    "Country code '" + countryCode + "' is not supported or data not available");

        } catch (RestClientException e) {
            log.error("Failed to fetch holidays from Nager.Date API for {}/{}", year, countryCode, e);
            throw new ApiException("External holiday API is currently unavailable. Please try again later.", e);
        }
    }
}
