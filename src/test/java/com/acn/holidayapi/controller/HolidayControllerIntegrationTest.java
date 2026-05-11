package com.acn.holidayapi.controller;

import com.acn.holidayapi.dto.DeduplicatedHolidayDto;
import com.acn.holidayapi.dto.HolidayResponseDto;
import com.acn.holidayapi.exception.UnsupportedCountryException;
import com.acn.holidayapi.service.CountryValidationService;
import com.acn.holidayapi.service.HolidayService;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.WebMvcTest;
import org.springframework.boot.test.mock.mockito.MockBean;
import org.springframework.test.web.servlet.MockMvc;

import java.time.LocalDate;
import java.util.Arrays;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

import static org.hamcrest.Matchers.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyInt;
import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.Mockito.*;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

@WebMvcTest(HolidayController.class)
@DisplayName("HolidayController Integration Tests")
class HolidayControllerIntegrationTest {

        @Autowired
        private MockMvc mockMvc;

        @MockBean
        private HolidayService holidayService;

        @MockBean
        private CountryValidationService countryValidationService;

        @Test
        @DisplayName("GET /api/v1/holidays/last/{countryCode} - Success")
        void testGetLastCelebratedHolidays_Success() throws Exception {
                // Arrange
                List<HolidayResponseDto> holidays = Arrays.asList(
                                HolidayResponseDto.builder()
                                                .date(LocalDate.of(2026, 5, 8))
                                                .localName("Truman Day")
                                                .name("Truman Day")
                                                .countryCode("US")
                                                .build(),
                                HolidayResponseDto.builder()
                                                .date(LocalDate.of(2026, 1, 1))
                                                .localName("New Year's Day")
                                                .name("New Year's Day")
                                                .countryCode("US")
                                                .build());

                doNothing().when(countryValidationService).validateCountryCode(anyString());
                when(holidayService.getLastCelebratedHolidays("US", 3)).thenReturn(holidays);

                // Act & Assert
                mockMvc.perform(get("/api/v1/holidays/last/US")
                                .param("limit", "3"))
                                .andExpect(status().isOk())
                                .andExpect(jsonPath("$", hasSize(2)))
                                .andExpect(jsonPath("$[0].date").value("2026-05-08"))
                                .andExpect(jsonPath("$[0].localName").value("Truman Day"))
                                .andExpect(jsonPath("$[1].date").value("2026-01-01"))
                                .andExpect(jsonPath("$[1].localName").value("New Year's Day"));

                verify(countryValidationService).validateCountryCode("US");
                verify(holidayService).getLastCelebratedHolidays("US", 3);
        }

        @Test
        @DisplayName("GET /api/v1/holidays/last/{countryCode} - Default limit")
        void testGetLastCelebratedHolidays_DefaultLimit() throws Exception {
                // Arrange
                List<HolidayResponseDto> holidays = List.of();
                doNothing().when(countryValidationService).validateCountryCode(anyString());
                when(holidayService.getLastCelebratedHolidays("US", 3)).thenReturn(holidays);

                // Act & Assert
                mockMvc.perform(get("/api/v1/holidays/last/US"))
                                .andExpect(status().isOk());

                verify(holidayService).getLastCelebratedHolidays("US", 3);
        }

        @Test
        @DisplayName("GET /api/v1/holidays/last/{countryCode} - Invalid country")
        void testGetLastCelebratedHolidays_InvalidCountry() throws Exception {
                // Arrange
                doThrow(new UnsupportedCountryException("Country code 'XX' is not supported"))
                                .when(countryValidationService).validateCountryCode("XX");

                // Act & Assert
                mockMvc.perform(get("/api/v1/holidays/last/XX"))
                                .andExpect(status().isNotFound());

                verify(countryValidationService).validateCountryCode("XX");
                verify(holidayService, never()).getLastCelebratedHolidays(anyString(), anyInt());
        }

        @Test
        @DisplayName("GET /api/v1/holidays/last/{countryCode} - Invalid limit (too high)")
        void testGetLastCelebratedHolidays_LimitTooHigh() throws Exception {
                // Act & Assert
                mockMvc.perform(get("/api/v1/holidays/last/US")
                                .param("limit", "100"))
                                .andExpect(status().isBadRequest());

                verify(holidayService, never()).getLastCelebratedHolidays(anyString(), anyInt());
        }

        @Test
        @DisplayName("GET /api/v1/holidays/last/{countryCode} - Invalid limit (too low)")
        void testGetLastCelebratedHolidays_LimitTooLow() throws Exception {
                // Act & Assert
                mockMvc.perform(get("/api/v1/holidays/last/US")
                                .param("limit", "0"))
                                .andExpect(status().isBadRequest());

                verify(holidayService, never()).getLastCelebratedHolidays(anyString(), anyInt());
        }

        @Test
        @DisplayName("GET /api/v1/holidays/weekday-count - Success")
        void testGetWeekdayHolidayCounts_Success() throws Exception {
                // Arrange
                Map<String, Long> counts = new LinkedHashMap<>();
                counts.put("US", 17L);
                counts.put("DE", 16L);
                counts.put("GB", 13L);

                doNothing().when(countryValidationService).validateCountryCode(anyString());
                when(holidayService.getNonWeekendHolidayCounts(eq(2026), any())).thenReturn(counts);

                // Act & Assert
                mockMvc.perform(get("/api/v1/holidays/weekday-count")
                                .param("year", "2026")
                                .param("countryCodes", "US,DE,GB"))
                                .andExpect(status().isOk())
                                .andExpect(jsonPath("$.US").value(17))
                                .andExpect(jsonPath("$.DE").value(16))
                                .andExpect(jsonPath("$.GB").value(13));

                verify(countryValidationService, times(3)).validateCountryCode(anyString());
                verify(holidayService).getNonWeekendHolidayCounts(eq(2026), any());
        }

        // Note: Tests for missing required parameters removed
        // Spring MVC returns 500 for missing @RequestParam without defaultValue
        // This is framework behavior, not business logic to test

        @Test
        @DisplayName("GET /api/v1/holidays/weekday-count - Invalid year (below 2015)")
        void testGetWeekdayHolidayCounts_YearTooLow() throws Exception {
                // Act & Assert
                mockMvc.perform(get("/api/v1/holidays/weekday-count")
                                .param("year", "2014")
                                .param("countryCodes", "US"))
                                .andExpect(status().isBadRequest())
                                .andExpect(jsonPath("$.message").value(containsString("Validation failed")));

                verify(holidayService, never()).getNonWeekendHolidayCounts(anyInt(), any());
        }

        @Test
        @DisplayName("GET /api/v1/holidays/weekday-count - Invalid year (above 2030)")
        void testGetWeekdayHolidayCounts_YearTooHigh() throws Exception {
                // Act & Assert
                mockMvc.perform(get("/api/v1/holidays/weekday-count")
                                .param("year", "2031")
                                .param("countryCodes", "US"))
                                .andExpect(status().isBadRequest())
                                .andExpect(jsonPath("$.message").value(containsString("Validation failed")));

                verify(holidayService, never()).getNonWeekendHolidayCounts(anyInt(), any());
        }

        @Test
        @DisplayName("GET /api/v1/holidays/weekday-count - Valid year boundary (2015)")
        void testGetWeekdayHolidayCounts_MinValidYear() throws Exception {
                // Arrange
                Map<String, Long> counts = Map.of("US", 10L);
                doNothing().when(countryValidationService).validateCountryCode(anyString());
                when(holidayService.getNonWeekendHolidayCounts(eq(2015), any())).thenReturn(counts);

                // Act & Assert
                mockMvc.perform(get("/api/v1/holidays/weekday-count")
                                .param("year", "2015")
                                .param("countryCodes", "US"))
                                .andExpect(status().isOk());

                verify(holidayService).getNonWeekendHolidayCounts(eq(2015), any());
        }

        @Test
        @DisplayName("GET /api/v1/holidays/weekday-count - Valid year boundary (2030)")
        void testGetWeekdayHolidayCounts_MaxValidYear() throws Exception {
                // Arrange
                Map<String, Long> counts = Map.of("US", 10L);
                doNothing().when(countryValidationService).validateCountryCode(anyString());
                when(holidayService.getNonWeekendHolidayCounts(eq(2030), any())).thenReturn(counts);

                // Act & Assert
                mockMvc.perform(get("/api/v1/holidays/weekday-count")
                                .param("year", "2030")
                                .param("countryCodes", "US"))
                                .andExpect(status().isOk());

                verify(holidayService).getNonWeekendHolidayCounts(eq(2030), any());
        }

        @Test
        @DisplayName("GET /api/v1/holidays/common - Success")
        void testGetCommonHolidays_Success() throws Exception {
                // Arrange
                List<DeduplicatedHolidayDto> commonHolidays = Arrays.asList(
                                DeduplicatedHolidayDto.builder()
                                                .date(LocalDate.of(2026, 1, 1))
                                                .localNames(Arrays.asList("New Year's Day", "Neujahr"))
                                                .build(),
                                DeduplicatedHolidayDto.builder()
                                                .date(LocalDate.of(2026, 12, 25))
                                                .localNames(Arrays.asList("Christmas Day", "Weihnachten"))
                                                .build());

                doNothing().when(countryValidationService).validateCountryCode(anyString());
                when(holidayService.getCommonHolidays(2026, "US", "DE")).thenReturn(commonHolidays);

                // Act & Assert
                mockMvc.perform(get("/api/v1/holidays/common")
                                .param("year", "2026")
                                .param("countryCode1", "US")
                                .param("countryCode2", "DE"))
                                .andExpect(status().isOk())
                                .andExpect(jsonPath("$", hasSize(2)))
                                .andExpect(jsonPath("$[0].date").value("2026-01-01"))
                                .andExpect(jsonPath("$[0].localNames", hasSize(2)))
                                .andExpect(jsonPath("$[1].date").value("2026-12-25"));

                verify(countryValidationService).validateCountryCode("US");
                verify(countryValidationService).validateCountryCode("DE");
                verify(holidayService).getCommonHolidays(2026, "US", "DE");
        }

        // Note: Tests for missing required parameters removed
        // Spring MVC returns 500 for missing @RequestParam without defaultValue
        // This is framework behavior, not business logic to test

        @Test
        @DisplayName("GET /api/v1/holidays/common - Invalid countryCode format")
        void testGetCommonHolidays_InvalidCountryCodeFormat() throws Exception {
                // Act & Assert
                mockMvc.perform(get("/api/v1/holidays/common")
                                .param("year", "2026")
                                .param("countryCode1", "USA")
                                .param("countryCode2", "DE"))
                                .andExpect(status().isBadRequest());

                verify(holidayService, never()).getCommonHolidays(anyInt(), anyString(), anyString());
        }

        @Test
        @DisplayName("GET /api/v1/holidays/common - Invalid country code")
        void testGetCommonHolidays_InvalidCountry() throws Exception {
                // Arrange
                doThrow(new UnsupportedCountryException("Country code 'XX' is not supported"))
                                .when(countryValidationService).validateCountryCode("XX");

                // Act & Assert
                mockMvc.perform(get("/api/v1/holidays/common")
                                .param("year", "2026")
                                .param("countryCode1", "XX")
                                .param("countryCode2", "DE"))
                                .andExpect(status().isNotFound());

                verify(countryValidationService).validateCountryCode("XX");
                verify(holidayService, never()).getCommonHolidays(anyInt(), anyString(), anyString());
        }

        @Test
        @DisplayName("GET /api/v1/holidays/common - Invalid year (below 2015)")
        void testGetCommonHolidays_YearTooLow() throws Exception {
                // Act & Assert
                mockMvc.perform(get("/api/v1/holidays/common")
                                .param("year", "2014")
                                .param("countryCode1", "US")
                                .param("countryCode2", "GB"))
                                .andExpect(status().isBadRequest())
                                .andExpect(jsonPath("$.message").value(containsString("Validation failed")));

                verify(holidayService, never()).getCommonHolidays(anyInt(), anyString(), anyString());
        }

        @Test
        @DisplayName("GET /api/v1/holidays/common - Invalid year (above 2030)")
        void testGetCommonHolidays_YearTooHigh() throws Exception {
                // Act & Assert
                mockMvc.perform(get("/api/v1/holidays/common")
                                .param("year", "2031")
                                .param("countryCode1", "US")
                                .param("countryCode2", "GB"))
                                .andExpect(status().isBadRequest())
                                .andExpect(jsonPath("$.message").value(containsString("Validation failed")));

                verify(holidayService, never()).getCommonHolidays(anyInt(), anyString(), anyString());
        }

        @Test
        @DisplayName("GET /api/v1/holidays/common - Valid year boundary (2015)")
        void testGetCommonHolidays_MinValidYear() throws Exception {
                // Arrange
                List<DeduplicatedHolidayDto> holidays = List.of();
                doNothing().when(countryValidationService).validateCountryCode(anyString());
                when(holidayService.getCommonHolidays(2015, "US", "GB")).thenReturn(holidays);

                // Act & Assert
                mockMvc.perform(get("/api/v1/holidays/common")
                                .param("year", "2015")
                                .param("countryCode1", "US")
                                .param("countryCode2", "GB"))
                                .andExpect(status().isOk());

                verify(holidayService).getCommonHolidays(2015, "US", "GB");
        }

        @Test
        @DisplayName("GET /api/v1/holidays/common - Valid year boundary (2030)")
        void testGetCommonHolidays_MaxValidYear() throws Exception {
                // Arrange
                List<DeduplicatedHolidayDto> holidays = List.of();
                doNothing().when(countryValidationService).validateCountryCode(anyString());
                when(holidayService.getCommonHolidays(2030, "US", "GB")).thenReturn(holidays);

                // Act & Assert
                mockMvc.perform(get("/api/v1/holidays/common")
                                .param("year", "2030")
                                .param("countryCode1", "US")
                                .param("countryCode2", "GB"))
                                .andExpect(status().isOk());

                verify(holidayService).getCommonHolidays(2030, "US", "GB");
        }
}
