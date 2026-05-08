package com.acn.holidayapi.service;

import com.acn.holidayapi.dto.CountryDto;
import com.acn.holidayapi.exception.UnsupportedCountryException;
import com.acn.holidayapi.repository.CountryDataProvider;
import jakarta.annotation.PostConstruct;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.Set;
import java.util.stream.Collectors;

/**
 * Service for validating country codes against supported countries.
 *
 * <p>
 * <b>Single Responsibility:</b> Only handles country validation logic.
 * Data fetching is delegated to {@link CountryDataProvider}.
 *
 * <p>
 * <b>Thread Safety:</b> This service is stateless and thread-safe.
 * The supported countries set is populated once at startup via
 * {@code @PostConstruct}.
 *
 * @since 1.0.0
 */
@Service
@RequiredArgsConstructor
@Slf4j
public class CountryValidationService {

    private final CountryDataProvider countryDataProvider;

    private Set<String> supportedCountryCodes;

    /**
     * Initializes the supported countries list at application startup.
     *
     * <p>
     * Called once by Spring after dependency injection.
     * Fetches countries from API (with fallback if API unavailable).
     */
    @PostConstruct
    public void initializeSupportedCountries() {
        log.info("Initializing supported countries list");
        List<CountryDto> countries = countryDataProvider.fetchSupportedCountries();

        supportedCountryCodes = countries.stream()
                .map(CountryDto::getCountryCode)
                .map(String::toUpperCase)
                .collect(Collectors.toSet());

        log.info("Loaded {} supported countries", supportedCountryCodes.size());
    }

    /**
     * Validates if a country code is supported.
     *
     * @param countryCode the country code to validate (case-insensitive)
     * @return true if supported, false otherwise
     */
    public boolean isValidCountryCode(String countryCode) {
        return supportedCountryCodes.contains(countryCode.toUpperCase());
    }

    /**
     * Validates country code and throws exception if not supported.
     *
     * @param countryCode the country code to validate
     * @throws UnsupportedCountryException if country code is not supported
     */
    public void validateCountryCode(String countryCode) {
        if (!isValidCountryCode(countryCode)) {
            log.warn("Unsupported country code requested: {}", countryCode);
            throw new UnsupportedCountryException(
                    "Country code '" + countryCode + "' is not supported. " +
                            "Please check available countries at /api/v1/holidays/countries");
        }
    }

    /**
     * Gets the list of all supported country codes.
     *
     * @return set of supported country codes (uppercase)
     */
    public Set<String> getSupportedCountryCodes() {
        return Set.copyOf(supportedCountryCodes);
    }
}
