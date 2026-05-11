package com.acn.holidayapi.strategy;

import com.acn.holidayapi.model.Holiday;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import java.time.DayOfWeek;
import java.time.LocalDate;
import java.util.Arrays;
import java.util.List;

import static org.assertj.core.api.Assertions.assertThat;

@DisplayName("WeekdayHolidaysFilter Unit Tests")
class WeekdayHolidaysFilterTest {

    private WeekdayHolidaysFilter weekdayHolidaysFilter;

    @BeforeEach
    void setUp() {
        weekdayHolidaysFilter = new WeekdayHolidaysFilter();
    }

    @Test
    @DisplayName("Should filter holidays to only include weekdays (Monday-Friday)")
    void testApply_FilterWeekdayHolidays() {
        // Arrange - Use fixed dates to know day of week
        LocalDate monday = LocalDate.of(2026, 5, 11); // Monday
        LocalDate tuesday = LocalDate.of(2026, 5, 12); // Tuesday
        LocalDate saturday = LocalDate.of(2026, 5, 16); // Saturday
        LocalDate sunday = LocalDate.of(2026, 5, 17); // Sunday

        List<Holiday> holidays = Arrays.asList(
                createHoliday(monday, "Monday Holiday"),
                createHoliday(tuesday, "Tuesday Holiday"),
                createHoliday(saturday, "Saturday Holiday"),
                createHoliday(sunday, "Sunday Holiday"));

        // Act
        List<Holiday> result = weekdayHolidaysFilter.apply(holidays);

        // Assert
        assertThat(result).hasSize(2);
        assertThat(result).extracting(Holiday::getLocalName)
                .containsExactlyInAnyOrder("Monday Holiday", "Tuesday Holiday");
    }

    @Test
    @DisplayName("Should include all weekdays")
    void testApply_AllWeekdays() {
        // Arrange
        LocalDate monday = LocalDate.of(2026, 5, 11);
        LocalDate tuesday = LocalDate.of(2026, 5, 12);
        LocalDate wednesday = LocalDate.of(2026, 5, 13);
        LocalDate thursday = LocalDate.of(2026, 5, 14);
        LocalDate friday = LocalDate.of(2026, 5, 15);

        List<Holiday> holidays = Arrays.asList(
                createHoliday(monday, "Monday"),
                createHoliday(tuesday, "Tuesday"),
                createHoliday(wednesday, "Wednesday"),
                createHoliday(thursday, "Thursday"),
                createHoliday(friday, "Friday"));

        // Act
        List<Holiday> result = weekdayHolidaysFilter.apply(holidays);

        // Assert
        assertThat(result).hasSize(5);
    }

    @Test
    @DisplayName("Should exclude Saturday")
    void testApply_ExcludeSaturday() {
        // Arrange
        LocalDate saturday = LocalDate.of(2026, 5, 16); // Saturday
        List<Holiday> holidays = Arrays.asList(
                createHoliday(saturday, "Saturday Holiday"));

        // Act
        List<Holiday> result = weekdayHolidaysFilter.apply(holidays);

        // Assert
        assertThat(result).isEmpty();
    }

    @Test
    @DisplayName("Should exclude Sunday")
    void testApply_ExcludeSunday() {
        // Arrange
        LocalDate sunday = LocalDate.of(2026, 5, 17); // Sunday
        List<Holiday> holidays = Arrays.asList(
                createHoliday(sunday, "Sunday Holiday"));

        // Act
        List<Holiday> result = weekdayHolidaysFilter.apply(holidays);

        // Assert
        assertThat(result).isEmpty();
    }

    @Test
    @DisplayName("Should exclude both weekend days")
    void testApply_ExcludeBothWeekendDays() {
        // Arrange
        LocalDate saturday = LocalDate.of(2026, 5, 16);
        LocalDate sunday = LocalDate.of(2026, 5, 17);

        List<Holiday> holidays = Arrays.asList(
                createHoliday(saturday, "Saturday Holiday"),
                createHoliday(sunday, "Sunday Holiday"));

        // Act
        List<Holiday> result = weekdayHolidaysFilter.apply(holidays);

        // Assert
        assertThat(result).isEmpty();
    }

    @Test
    @DisplayName("Should handle empty holiday list")
    void testApply_EmptyList() {
        // Arrange
        List<Holiday> holidays = List.of();

        // Act
        List<Holiday> result = weekdayHolidaysFilter.apply(holidays);

        // Assert
        assertThat(result).isEmpty();
    }

    @Test
    @DisplayName("Should handle list with only weekday holidays")
    void testApply_OnlyWeekdays() {
        // Arrange
        LocalDate monday = LocalDate.of(2026, 5, 11);
        LocalDate wednesday = LocalDate.of(2026, 5, 13);
        LocalDate friday = LocalDate.of(2026, 5, 15);

        List<Holiday> holidays = Arrays.asList(
                createHoliday(monday, "Monday"),
                createHoliday(wednesday, "Wednesday"),
                createHoliday(friday, "Friday"));

        // Act
        List<Holiday> result = weekdayHolidaysFilter.apply(holidays);

        // Assert
        assertThat(result).hasSize(3);
    }

    @Test
    @DisplayName("Should handle list with only weekend holidays")
    void testApply_OnlyWeekends() {
        // Arrange
        LocalDate saturday1 = LocalDate.of(2026, 5, 16);
        LocalDate sunday1 = LocalDate.of(2026, 5, 17);
        LocalDate saturday2 = LocalDate.of(2026, 5, 23);
        LocalDate sunday2 = LocalDate.of(2026, 5, 24);

        List<Holiday> holidays = Arrays.asList(
                createHoliday(saturday1, "Saturday 1"),
                createHoliday(sunday1, "Sunday 1"),
                createHoliday(saturday2, "Saturday 2"),
                createHoliday(sunday2, "Sunday 2"));

        // Act
        List<Holiday> result = weekdayHolidaysFilter.apply(holidays);

        // Assert
        assertThat(result).isEmpty();
    }

    @Test
    @DisplayName("Should verify correct day of week filtering")
    void testApply_VerifyDayOfWeekLogic() {
        // Arrange
        LocalDate monday = LocalDate.of(2026, 5, 11);

        Holiday holiday = createHoliday(monday, "Test Holiday");
        assertThat(holiday.getDate().getDayOfWeek()).isEqualTo(DayOfWeek.MONDAY);

        List<Holiday> holidays = Arrays.asList(holiday);

        // Act
        List<Holiday> result = weekdayHolidaysFilter.apply(holidays);

        // Assert
        assertThat(result).hasSize(1);
        assertThat(result.get(0).getDate().getDayOfWeek()).isNotIn(DayOfWeek.SATURDAY, DayOfWeek.SUNDAY);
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
