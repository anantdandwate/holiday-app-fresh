package com.acn.holidayapi.strategy;

import com.acn.holidayapi.model.Holiday;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import java.time.LocalDate;
import java.util.Arrays;
import java.util.List;

import static org.assertj.core.api.Assertions.assertThat;

@DisplayName("PastHolidaysFilter Unit Tests")
class PastHolidaysFilterTest {

    private PastHolidaysFilter pastHolidaysFilter;

    @BeforeEach
    void setUp() {
        pastHolidaysFilter = new PastHolidaysFilter();
    }

    @Test
    @DisplayName("Should filter holidays to only include past and today's holidays")
    void testApply_FilterPastHolidays() {
        // Arrange
        LocalDate today = LocalDate.now();
        LocalDate yesterday = today.minusDays(1);
        LocalDate tomorrow = today.plusDays(1);
        LocalDate lastWeek = today.minusWeeks(1);

        List<Holiday> holidays = Arrays.asList(
                createHoliday(yesterday, "Yesterday Holiday"),
                createHoliday(today, "Today Holiday"),
                createHoliday(tomorrow, "Tomorrow Holiday"),
                createHoliday(lastWeek, "Last Week Holiday"));

        // Act
        List<Holiday> result = pastHolidaysFilter.apply(holidays);

        // Assert
        assertThat(result).hasSize(3);
        assertThat(result).extracting(Holiday::getLocalName)
                .containsExactlyInAnyOrder("Yesterday Holiday", "Today Holiday", "Last Week Holiday");
    }

    @Test
    @DisplayName("Should include holiday on today's date")
    void testApply_IncludeToday() {
        // Arrange
        LocalDate today = LocalDate.now();
        List<Holiday> holidays = Arrays.asList(
                createHoliday(today, "Today Holiday"));

        // Act
        List<Holiday> result = pastHolidaysFilter.apply(holidays);

        // Assert
        assertThat(result).hasSize(1);
        assertThat(result.get(0).getDate()).isEqualTo(today);
    }

    @Test
    @DisplayName("Should exclude future holidays")
    void testApply_ExcludeFutureHolidays() {
        // Arrange
        LocalDate today = LocalDate.now();
        LocalDate nextWeek = today.plusWeeks(1);
        LocalDate nextMonth = today.plusMonths(1);

        List<Holiday> holidays = Arrays.asList(
                createHoliday(nextWeek, "Next Week Holiday"),
                createHoliday(nextMonth, "Next Month Holiday"));

        // Act
        List<Holiday> result = pastHolidaysFilter.apply(holidays);

        // Assert
        assertThat(result).isEmpty();
    }

    @Test
    @DisplayName("Should handle empty holiday list")
    void testApply_EmptyList() {
        // Arrange
        List<Holiday> holidays = List.of();

        // Act
        List<Holiday> result = pastHolidaysFilter.apply(holidays);

        // Assert
        assertThat(result).isEmpty();
    }

    @Test
    @DisplayName("Should handle list with only past holidays")
    void testApply_OnlyPastHolidays() {
        // Arrange
        LocalDate today = LocalDate.now();
        List<Holiday> holidays = Arrays.asList(
                createHoliday(today.minusDays(1), "Yesterday"),
                createHoliday(today.minusDays(7), "Last Week"),
                createHoliday(today.minusMonths(1), "Last Month"));

        // Act
        List<Holiday> result = pastHolidaysFilter.apply(holidays);

        // Assert
        assertThat(result).hasSize(3);
    }

    @Test
    @DisplayName("Should handle list with only future holidays")
    void testApply_OnlyFutureHolidays() {
        // Arrange
        LocalDate today = LocalDate.now();
        List<Holiday> holidays = Arrays.asList(
                createHoliday(today.plusDays(1), "Tomorrow"),
                createHoliday(today.plusWeeks(1), "Next Week"),
                createHoliday(today.plusMonths(1), "Next Month"));

        // Act
        List<Holiday> result = pastHolidaysFilter.apply(holidays);

        // Assert
        assertThat(result).isEmpty();
    }

    @Test
    @DisplayName("Should filter holidays from different years")
    void testApply_MultipleYears() {
        // Arrange
        LocalDate today = LocalDate.now();
        List<Holiday> holidays = Arrays.asList(
                createHoliday(today.minusYears(2), "2 Years Ago"),
                createHoliday(today.minusYears(1), "Last Year"),
                createHoliday(today, "This Year"),
                createHoliday(today.plusYears(1), "Next Year"));

        // Act
        List<Holiday> result = pastHolidaysFilter.apply(holidays);

        // Assert
        assertThat(result).hasSize(3);
        assertThat(result).extracting(Holiday::getLocalName)
                .containsExactlyInAnyOrder("2 Years Ago", "Last Year", "This Year");
    }

    private Holiday createHoliday(LocalDate date, String name) {
        return Holiday.builder()
                .date(date)
                .localName(name)
                .name(name)
                .countryCode("US")
                .build();
    }
}
