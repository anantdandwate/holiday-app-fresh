package com.acn.holidayapi.service;

import com.acn.holidayapi.dto.DeduplicatedHolidayDto;
import com.acn.holidayapi.dto.HolidayResponseDto;
import com.acn.holidayapi.model.Holiday;
import com.acn.holidayapi.repository.HolidayDataProvider;
import com.acn.holidayapi.strategy.PastHolidaysFilter;
import com.acn.holidayapi.strategy.WeekdayHolidaysFilter;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.test.util.ReflectionTestUtils;

import java.time.DayOfWeek;
import java.time.LocalDate;
import java.util.Arrays;
import java.util.List;
import java.util.Map;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyInt;
import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
@DisplayName("HolidayService Unit Tests")
class HolidayServiceTest {

        @Mock
        private HolidayDataProvider holidayDataProvider;

        @Mock
        private PastHolidaysFilter pastHolidaysFilter;

        @Mock
        private WeekdayHolidaysFilter weekdayHolidaysFilter;

        @InjectMocks
        private HolidayService holidayService;

        private Holiday holiday1;
        private Holiday holiday2;
        private Holiday holiday3;
        private List<Holiday> sampleHolidays;

        @BeforeEach
        void setUp() {
                ReflectionTestUtils.setField(holidayService, "yearsToLookBack", 2);
                ReflectionTestUtils.setField(holidayService, "defaultLimit", 3);

                holiday1 = Holiday.builder()
                                .date(LocalDate.of(2026, 1, 1))
                                .localName("New Year's Day")
                                .name("New Year's Day")
                                .countryCode("US")
                                .build();

                holiday2 = Holiday.builder()
                                .date(LocalDate.of(2026, 7, 4))
                                .localName("Independence Day")
                                .name("Independence Day")
                                .countryCode("US")
                                .build();

                holiday3 = Holiday.builder()
                                .date(LocalDate.of(2026, 12, 25))
                                .localName("Christmas Day")
                                .name("Christmas Day")
                                .countryCode("US")
                                .build();

                sampleHolidays = Arrays.asList(holiday1, holiday2, holiday3);
        }

        @Test
        @DisplayName("Should return last celebrated holidays with default limit")
        void testGetLastCelebratedHolidays_DefaultLimit() {
                // Arrange
                when(holidayDataProvider.getPublicHolidays(anyInt(), eq("US")))
                                .thenReturn(sampleHolidays);
                when(pastHolidaysFilter.apply(any())).thenReturn(sampleHolidays);

                // Act
                List<HolidayResponseDto> result = holidayService.getLastCelebratedHolidays("US");

                // Assert
                assertThat(result).isNotNull();
                assertThat(result).hasSize(3);
                verify(holidayDataProvider, times(3)).getPublicHolidays(anyInt(), eq("US"));
                verify(pastHolidaysFilter, times(1)).apply(any());
        }

        @Test
        @DisplayName("Should return last celebrated holidays with custom limit")
        void testGetLastCelebratedHolidays_CustomLimit() {
                // Arrange
                int customLimit = 2;
                when(holidayDataProvider.getPublicHolidays(anyInt(), eq("US")))
                                .thenReturn(sampleHolidays);
                when(pastHolidaysFilter.apply(any())).thenReturn(sampleHolidays);

                // Act
                List<HolidayResponseDto> result = holidayService.getLastCelebratedHolidays("US", customLimit);

                // Assert
                assertThat(result).hasSize(customLimit);
                assertThat(result.get(0).getDate()).isAfter(result.get(1).getDate());
        }

        @Test
        @DisplayName("Should return holidays sorted by date descending")
        void testGetLastCelebratedHolidays_SortedDescending() {
                // Arrange
                List<Holiday> unsortedHolidays = Arrays.asList(holiday1, holiday3, holiday2);
                when(holidayDataProvider.getPublicHolidays(anyInt(), eq("US")))
                                .thenReturn(unsortedHolidays);
                when(pastHolidaysFilter.apply(any())).thenReturn(unsortedHolidays);

                // Act
                List<HolidayResponseDto> result = holidayService.getLastCelebratedHolidays("US");

                // Assert
                assertThat(result.get(0).getDate()).isEqualTo(LocalDate.of(2026, 12, 25));
                assertThat(result.get(1).getDate()).isEqualTo(LocalDate.of(2026, 7, 4));
                assertThat(result.get(2).getDate()).isEqualTo(LocalDate.of(2026, 1, 1));
        }

        @Test
        @DisplayName("Should handle empty holiday list")
        void testGetLastCelebratedHolidays_EmptyList() {
                // Arrange
                when(holidayDataProvider.getPublicHolidays(anyInt(), eq("US")))
                                .thenReturn(List.of());
                when(pastHolidaysFilter.apply(any())).thenReturn(List.of());

                // Act
                List<HolidayResponseDto> result = holidayService.getLastCelebratedHolidays("US");

                // Assert
                assertThat(result).isEmpty();
        }

        @Test
        @DisplayName("Should count non-weekend holidays correctly")
        void testGetNonWeekendHolidayCounts() {
                // Arrange
                List<String> countryCodes = Arrays.asList("US", "DE", "GB");

                List<Holiday> usWeekdayHolidays = Arrays.asList(holiday1, holiday2);
                List<Holiday> deWeekdayHolidays = Arrays.asList(holiday1, holiday2, holiday3);
                List<Holiday> gbWeekdayHolidays = Arrays.asList(holiday1);

                when(holidayDataProvider.getPublicHolidays(2026, "US")).thenReturn(sampleHolidays);
                when(holidayDataProvider.getPublicHolidays(2026, "DE")).thenReturn(sampleHolidays);
                when(holidayDataProvider.getPublicHolidays(2026, "GB")).thenReturn(sampleHolidays);

                when(weekdayHolidaysFilter.apply(any()))
                                .thenReturn(usWeekdayHolidays)
                                .thenReturn(deWeekdayHolidays)
                                .thenReturn(gbWeekdayHolidays);

                // Act
                Map<String, Long> result = holidayService.getNonWeekendHolidayCounts(2026, countryCodes);

                // Assert
                assertThat(result).hasSize(3);
                assertThat(result.get("DE")).isEqualTo(3L);
                assertThat(result.get("US")).isEqualTo(2L);
                assertThat(result.get("GB")).isEqualTo(1L);

                // Verify sorted in descending order
                List<String> keys = List.copyOf(result.keySet());
                assertThat(keys.get(0)).isEqualTo("DE");
                assertThat(keys.get(1)).isEqualTo("US");
                assertThat(keys.get(2)).isEqualTo("GB");
        }

        @Test
        @DisplayName("Should handle single country for non-weekend count")
        void testGetNonWeekendHolidayCounts_SingleCountry() {
                // Arrange
                List<String> countryCodes = Arrays.asList("US");
                when(holidayDataProvider.getPublicHolidays(2026, "US")).thenReturn(sampleHolidays);
                when(weekdayHolidaysFilter.apply(any())).thenReturn(sampleHolidays);

                // Act
                Map<String, Long> result = holidayService.getNonWeekendHolidayCounts(2026, countryCodes);

                // Assert
                assertThat(result).hasSize(1);
                assertThat(result.get("US")).isEqualTo(3L);
        }

        @Test
        @DisplayName("Should find common holidays between two countries")
        void testGetCommonHolidays() {
                // Arrange
                Holiday usNewYear = Holiday.builder()
                                .date(LocalDate.of(2026, 1, 1))
                                .localName("New Year's Day")
                                .name("New Year's Day")
                                .countryCode("US")
                                .build();

                Holiday usChristmas = Holiday.builder()
                                .date(LocalDate.of(2026, 12, 25))
                                .localName("Christmas Day")
                                .name("Christmas Day")
                                .countryCode("US")
                                .build();

                Holiday deNewYear = Holiday.builder()
                                .date(LocalDate.of(2026, 1, 1))
                                .localName("Neujahr")
                                .name("New Year's Day")
                                .countryCode("DE")
                                .build();

                Holiday deChristmas = Holiday.builder()
                                .date(LocalDate.of(2026, 12, 25))
                                .localName("Weihnachten")
                                .name("Christmas Day")
                                .countryCode("DE")
                                .build();

                List<Holiday> usHolidays = Arrays.asList(usNewYear, usChristmas);
                List<Holiday> deHolidays = Arrays.asList(deNewYear, deChristmas);

                when(holidayDataProvider.getPublicHolidays(2026, "US")).thenReturn(usHolidays);
                when(holidayDataProvider.getPublicHolidays(2026, "DE")).thenReturn(deHolidays);

                // Act
                List<DeduplicatedHolidayDto> result = holidayService.getCommonHolidays(2026, "US", "DE");

                // Assert
                assertThat(result).hasSize(2);
                assertThat(result.get(0).getDate()).isEqualTo(LocalDate.of(2026, 1, 1));
                assertThat(result.get(0).getLocalNames()).containsExactly("Neujahr", "New Year's Day");
                assertThat(result.get(1).getDate()).isEqualTo(LocalDate.of(2026, 12, 25));
                assertThat(result.get(1).getLocalNames()).containsExactly("Weihnachten", "Christmas Day");
        }

        @Test
        @DisplayName("Should deduplicate identical local names in common holidays")
        void testGetCommonHolidays_DeduplicateIdenticalNames() {
                // Arrange
                Holiday usNewYear = Holiday.builder()
                                .date(LocalDate.of(2026, 1, 1))
                                .localName("New Year's Day")
                                .name("New Year's Day")
                                .countryCode("US")
                                .build();

                Holiday gbNewYear = Holiday.builder()
                                .date(LocalDate.of(2026, 1, 1))
                                .localName("New Year's Day")
                                .name("New Year's Day")
                                .countryCode("GB")
                                .build();

                when(holidayDataProvider.getPublicHolidays(2026, "US")).thenReturn(Arrays.asList(usNewYear));
                when(holidayDataProvider.getPublicHolidays(2026, "GB")).thenReturn(Arrays.asList(gbNewYear));

                // Act
                List<DeduplicatedHolidayDto> result = holidayService.getCommonHolidays(2026, "US", "GB");

                // Assert
                assertThat(result).hasSize(1);
                assertThat(result.get(0).getLocalNames()).containsExactly("New Year's Day");
        }

        @Test
        @DisplayName("Should return empty list when no common holidays exist")
        void testGetCommonHolidays_NoCommonHolidays() {
                // Arrange
                Holiday usIndependence = Holiday.builder()
                                .date(LocalDate.of(2026, 7, 4))
                                .localName("Independence Day")
                                .name("Independence Day")
                                .countryCode("US")
                                .build();

                Holiday deUnity = Holiday.builder()
                                .date(LocalDate.of(2026, 10, 3))
                                .localName("Tag der Deutschen Einheit")
                                .name("German Unity Day")
                                .countryCode("DE")
                                .build();

                when(holidayDataProvider.getPublicHolidays(2026, "US")).thenReturn(Arrays.asList(usIndependence));
                when(holidayDataProvider.getPublicHolidays(2026, "DE")).thenReturn(Arrays.asList(deUnity));

                // Act
                List<DeduplicatedHolidayDto> result = holidayService.getCommonHolidays(2026, "US", "DE");

                // Assert
                assertThat(result).isEmpty();
        }

        @Test
        @DisplayName("Should return common holidays sorted by date chronologically")
        void testGetCommonHolidays_SortedChronologically() {
                // Arrange
                Holiday christmas = Holiday.builder()
                                .date(LocalDate.of(2026, 12, 25))
                                .localName("Christmas Day")
                                .countryCode("US")
                                .build();

                Holiday newYear = Holiday.builder()
                                .date(LocalDate.of(2026, 1, 1))
                                .localName("New Year's Day")
                                .countryCode("US")
                                .build();

                when(holidayDataProvider.getPublicHolidays(2026, "US"))
                                .thenReturn(Arrays.asList(christmas, newYear));
                when(holidayDataProvider.getPublicHolidays(2026, "GB"))
                                .thenReturn(Arrays.asList(christmas, newYear));

                // Act
                List<DeduplicatedHolidayDto> result = holidayService.getCommonHolidays(2026, "US", "GB");

                // Assert
                assertThat(result).hasSize(2);
                assertThat(result.get(0).getDate()).isBefore(result.get(1).getDate());
                assertThat(result.get(0).getDate()).isEqualTo(LocalDate.of(2026, 1, 1));
        }
}
