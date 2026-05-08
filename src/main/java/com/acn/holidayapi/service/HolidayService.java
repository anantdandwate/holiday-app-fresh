package com.acn.holidayapi.service;

import com.acn.holidayapi.dto.DeduplicatedHolidayDto;
import com.acn.holidayapi.dto.HolidayResponseDto;
import com.acn.holidayapi.model.Holiday;
import com.acn.holidayapi.repository.HolidayDataProvider;
import com.acn.holidayapi.strategy.PastHolidaysFilter;
import com.acn.holidayapi.strategy.WeekdayHolidaysFilter;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;

import java.time.LocalDate;
import java.util.*;
import java.util.stream.Collectors;

/**
 * Service for managing holiday-related business operations.
 *
 * <p>
 * This service coordinates between {@link HolidayDataProvider} for data
 * retrieval
 * and uses Strategy pattern (filters) for flexible holiday processing.
 *
 * <p>
 * <b>SOLID Principles Applied:</b>
 * <ul>
 * <li><b>SRP:</b> Only handles business logic, delegates data access to
 * repository</li>
 * <li><b>OCP:</b> Uses Strategy pattern for extensible filtering (can add new
 * filters without modification)</li>
 * <li><b>DIP:</b> Depends on HolidayDataProvider interface, not concrete
 * class</li>
 * </ul>
 *
 * <p>
 * <b>Thread Safety:</b> This service is stateless and thread-safe.
 * All dependencies are immutable or thread-safe Spring beans.
 *
 * <p>
 * <b>Method Complexity:</b> All methods kept under 20 lines by extracting
 * helper methods for better readability and testability.
 *
 * @since 1.0.0
 */
@Service
@RequiredArgsConstructor
@Slf4j
public class HolidayService {

    private final HolidayDataProvider holidayDataProvider;
    private final PastHolidaysFilter pastHolidaysFilter;
    private final WeekdayHolidaysFilter weekdayHolidaysFilter;

    @Value("${holiday.last-celebrated.years-to-look-back:2}")
    private int yearsToLookBack;

    @Value("${holiday.last-celebrated.limit:3}")
    private int defaultLimit;

    /**
     * Retrieves the last N celebrated holidays for a country.
     *
     * <p>
     * <b>Algorithm:</b>
     * <ol>
     * <li>Fetch holidays from current year and past N years</li>
     * <li>Filter to only past holidays (on or before today)</li>
     * <li>Sort by date descending (most recent first)</li>
     * <li>Take top N results</li>
     * </ol>
     *
     * <p>
     * <b>Complexity:</b> O(n log n) time, O(n) space where n = total holidays
     * fetched
     *
     * @param countryCode ISO 3166-1 alpha-2 country code
     * @return list of last N celebrated holidays
     */
    public List<HolidayResponseDto> getLastCelebratedHolidays(String countryCode) {
        return getLastCelebratedHolidays(countryCode, defaultLimit);
    }

    /**
     * Retrieves the last N celebrated holidays for a country with custom limit.
     */
    public List<HolidayResponseDto> getLastCelebratedHolidays(String countryCode, int limit) {
        log.debug("Fetching last {} celebrated holidays for country: {}", limit, countryCode);

        List<Holiday> allHolidays = fetchHolidaysFromPastYears(countryCode, yearsToLookBack);
        List<Holiday> pastHolidays = pastHolidaysFilter.apply(allHolidays);
        List<Holiday> sorted = sortByDateDescending(pastHolidays);
        List<Holiday> limited = sorted.stream().limit(limit).collect(Collectors.toList());

        return mapToResponseDto(limited);
    }

    /**
     * Counts non-weekend holidays per country and returns in descending order.
     *
     * <p>
     * <b>Algorithm:</b>
     * <ol>
     * <li>Fetch holidays for each country</li>
     * <li>Filter to weekdays only (Monday-Friday)</li>
     * <li>Count holidays per country</li>
     * <li>Sort by count descending</li>
     * </ol>
     *
     * <p>
     * <b>Complexity:</b> O(n × m) time where n = countries, m = avg holidays per
     * country
     *
     * @param year         the year to query
     * @param countryCodes list of country codes
     * @return map of country code to non-weekend holiday count, sorted descending
     */
    public Map<String, Long> getNonWeekendHolidayCounts(int year, List<String> countryCodes) {
        log.debug("Counting non-weekend holidays for year {} and countries: {}", year, countryCodes);

        Map<String, Long> counts = countryCodes.stream()
                .collect(Collectors.toMap(
                        countryCode -> countryCode,
                        countryCode -> countNonWeekendHolidays(year, countryCode)));

        return sortMapByValueDescending(counts);
    }

    /**
     * Finds holidays celebrated on the same date in both countries.
     *
     * <p>
     * <b>Algorithm:</b>
     * <ol>
     * <li>Fetch holidays for both countries</li>
     * <li>Create HashMap of country1 holidays keyed by date</li>
     * <li>For each country2 holiday, check if date exists in map</li>
     * <li>Combine local names from both countries (deduplication)</li>
     * <li>Sort by date chronologically</li>
     * </ol>
     *
     * <p>
     * <b>Complexity:</b> O(n + m) time, O(min(n, m)) space
     *
     * @param year         the year to query
     * @param countryCode1 first country code
     * @param countryCode2 second country code
     * @return list of common holidays with combined local names
     */
    public List<DeduplicatedHolidayDto> getCommonHolidays(
            int year, String countryCode1, String countryCode2) {

        log.debug("Finding common holidays for year {} between {} and {}",
                year, countryCode1, countryCode2);

        List<Holiday> holidaysCountry1 = holidayDataProvider.getPublicHolidays(year, countryCode1);
        List<Holiday> holidaysCountry2 = holidayDataProvider.getPublicHolidays(year, countryCode2);

        Map<LocalDate, Holiday> country1Map = createHolidayDateMap(holidaysCountry1);

        List<DeduplicatedHolidayDto> commonHolidays = holidaysCountry2.stream()
                .filter(h2 -> country1Map.containsKey(h2.getDate()))
                .map(h2 -> buildDeduplicatedDto(h2, country1Map.get(h2.getDate())))
                .sorted(Comparator.comparing(DeduplicatedHolidayDto::getDate))
                .collect(Collectors.toList());

        log.debug("Found {} common holidays", commonHolidays.size());
        return commonHolidays;
    }

    // ==================== Private Helper Methods ====================

    /**
     * Fetches holidays from current year and past N years.
     */
    private List<Holiday> fetchHolidaysFromPastYears(String countryCode, int yearsBack) {
        int currentYear = LocalDate.now().getYear();
        List<Holiday> allHolidays = new ArrayList<>();

        for (int year = currentYear; year >= currentYear - yearsBack; year--) {
            List<Holiday> yearHolidays = holidayDataProvider.getPublicHolidays(year, countryCode);
            allHolidays.addAll(yearHolidays);
        }

        return allHolidays;
    }

    /**
     * Sorts holidays by date in descending order (most recent first).
     */
    private List<Holiday> sortByDateDescending(List<Holiday> holidays) {
        return holidays.stream()
                .sorted(Comparator.comparing(Holiday::getDate).reversed())
                .collect(Collectors.toList());
    }

    /**
     * Counts non-weekend holidays for a specific year and country.
     */
    private long countNonWeekendHolidays(int year, String countryCode) {
        List<Holiday> holidays = holidayDataProvider.getPublicHolidays(year, countryCode);
        List<Holiday> weekdayHolidays = weekdayHolidaysFilter.apply(holidays);
        return weekdayHolidays.size();
    }

    /**
     * Sorts a map by value in descending order, preserving insertion order.
     */
    private Map<String, Long> sortMapByValueDescending(Map<String, Long> map) {
        return map.entrySet().stream()
                .sorted(Map.Entry.<String, Long>comparingByValue().reversed())
                .collect(Collectors.toMap(
                        Map.Entry::getKey,
                        Map.Entry::getValue,
                        (e1, e2) -> e1,
                        LinkedHashMap::new // Preserve order
                ));
    }

    /**
     * Creates a map of holidays keyed by date for efficient lookup.
     */
    private Map<LocalDate, Holiday> createHolidayDateMap(List<Holiday> holidays) {
        return holidays.stream()
                .collect(Collectors.toMap(
                        Holiday::getDate,
                        h -> h,
                        (h1, h2) -> h1 // In case of duplicate dates, keep first
                ));
    }

    /**
     * Builds a DeduplicatedHolidayDto by combining local names from both countries.
     */
    private DeduplicatedHolidayDto buildDeduplicatedDto(Holiday h1, Holiday h2) {
        List<String> combinedNames = combineLocalNames(h1.getLocalName(), h2.getLocalName());
        return DeduplicatedHolidayDto.builder()
                .date(h1.getDate())
                .localNames(combinedNames)
                .build();
    }

    /**
     * Combines local names, removing duplicates while preserving order.
     */
    private List<String> combineLocalNames(String name1, String name2) {
        Set<String> uniqueNames = new LinkedHashSet<>();
        uniqueNames.add(name1);
        if (!name1.equals(name2)) {
            uniqueNames.add(name2);
        }
        return new ArrayList<>(uniqueNames);
    }

    /**
     * Maps Holiday domain models to HolidayResponseDto.
     */
    private List<HolidayResponseDto> mapToResponseDto(List<Holiday> holidays) {
        return holidays.stream()
                .map(h -> HolidayResponseDto.builder()
                        .date(h.getDate())
                        .localName(h.getLocalName())
                        .name(h.getName())
                        .countryCode(h.getCountryCode())
                        .build())
                .collect(Collectors.toList());
    }
}
