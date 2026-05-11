package com.acn.holidayapi.repository;

import com.acn.holidayapi.exception.ApiException;
import com.acn.holidayapi.exception.UnsupportedCountryException;
import com.acn.holidayapi.model.Holiday;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.test.util.ReflectionTestUtils;
import org.springframework.http.HttpStatus;
import org.springframework.web.client.HttpClientErrorException;
import org.springframework.web.client.RestClientException;
import org.springframework.web.client.RestTemplate;

import java.nio.charset.StandardCharsets;
import java.time.LocalDate;
import java.util.List;

import static org.assertj.core.api.Assertions.*;
import static org.mockito.ArgumentMatchers.*;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
@DisplayName("NagerDateHolidayRepository Unit Tests")
class NagerDateHolidayRepositoryTest {

        @Mock
        private RestTemplate restTemplate;

        @InjectMocks
        private NagerDateHolidayRepository holidayRepository;

        private String baseUrl = "https://date.nager.at/api/v3";
        private Holiday[] sampleHolidays;

        @BeforeEach
        void setUp() {
                ReflectionTestUtils.setField(holidayRepository, "baseUrl", baseUrl);

                sampleHolidays = new Holiday[] {
                                Holiday.builder()
                                                .date(LocalDate.of(2026, 1, 1))
                                                .localName("New Year's Day")
                                                .name("New Year's Day")
                                                .countryCode("US")
                                                .build(),
                                Holiday.builder()
                                                .date(LocalDate.of(2026, 7, 4))
                                                .localName("Independence Day")
                                                .name("Independence Day")
                                                .countryCode("US")
                                                .build()
                };
        }

        @Test
        @DisplayName("Should fetch public holidays successfully")
        void testGetPublicHolidays_Success() {
                // Arrange
                when(restTemplate.getForObject(anyString(), eq(Holiday[].class), anyInt(), anyString()))
                                .thenReturn(sampleHolidays);

                // Act
                List<Holiday> result = holidayRepository.getPublicHolidays(2026, "US");

                // Assert
                assertThat(result).hasSize(2);
                assertThat(result.get(0).getLocalName()).isEqualTo("New Year's Day");
                assertThat(result.get(1).getLocalName()).isEqualTo("Independence Day");
                verify(restTemplate, times(1)).getForObject(anyString(), eq(Holiday[].class), eq(2026), eq("US"));
        }

        @Test
        @DisplayName("Should return empty list when API returns null")
        void testGetPublicHolidays_NullResponse() {
                // Arrange
                when(restTemplate.getForObject(anyString(), eq(Holiday[].class), anyInt(), anyString()))
                                .thenReturn(null);

                // Act
                List<Holiday> result = holidayRepository.getPublicHolidays(2026, "US");

                // Assert
                assertThat(result).isEmpty();
        }

        @Test
        @DisplayName("Should return empty list when API returns empty array")
        void testGetPublicHolidays_EmptyArray() {
                // Arrange
                when(restTemplate.getForObject(anyString(), eq(Holiday[].class), anyInt(), anyString()))
                                .thenReturn(new Holiday[0]);

                // Act
                List<Holiday> result = holidayRepository.getPublicHolidays(2026, "US");

                // Assert
                assertThat(result).isEmpty();
        }

        @Test
        @DisplayName("Should throw UnsupportedCountryException on 404")
        void testGetPublicHolidays_CountryNotFound() {
                // Arrange
                when(restTemplate.getForObject(anyString(), eq(Holiday[].class), anyInt(), anyString()))
                                .thenThrow(HttpClientErrorException.create(
                                                HttpStatus.NOT_FOUND,
                                                "Not Found",
                                                null,
                                                null,
                                                StandardCharsets.UTF_8));

                // Act & Assert
                assertThatThrownBy(() -> holidayRepository.getPublicHolidays(2026, "XX"))
                                .isInstanceOf(UnsupportedCountryException.class)
                                .hasMessageContaining("Country code 'XX' is not supported or data not available");

                verify(restTemplate, times(1)).getForObject(anyString(), eq(Holiday[].class), eq(2026), eq("XX"));
        }

        @Test
        @DisplayName("Should throw ApiException on RestClientException")
        void testGetPublicHolidays_RestClientException() {
                // Arrange
                when(restTemplate.getForObject(anyString(), eq(Holiday[].class), anyInt(), anyString()))
                                .thenThrow(new RestClientException("Connection timeout"));

                // Act & Assert
                assertThatThrownBy(() -> holidayRepository.getPublicHolidays(2026, "US"))
                                .isInstanceOf(ApiException.class)
                                .hasMessageContaining("External holiday API is currently unavailable")
                                .hasCauseInstanceOf(RestClientException.class);

                verify(restTemplate, times(1)).getForObject(anyString(), eq(Holiday[].class), eq(2026), eq("US"));
        }

        @Test
        @DisplayName("Should construct correct URL for API call")
        void testGetPublicHolidays_CorrectUrlFormat() {
                // Arrange
                String expectedUrl = baseUrl + "/PublicHolidays/{year}/{countryCode}";
                when(restTemplate.getForObject(eq(expectedUrl), eq(Holiday[].class), eq(2026), eq("US")))
                                .thenReturn(sampleHolidays);

                // Act
                holidayRepository.getPublicHolidays(2026, "US");

                // Assert
                verify(restTemplate).getForObject(eq(expectedUrl), eq(Holiday[].class), eq(2026), eq("US"));
        }

        @Test
        @DisplayName("Should handle different country codes")
        void testGetPublicHolidays_DifferentCountries() {
                // Arrange
                when(restTemplate.getForObject(anyString(), eq(Holiday[].class), anyInt(), anyString()))
                                .thenReturn(sampleHolidays);

                // Act
                holidayRepository.getPublicHolidays(2026, "DE");
                holidayRepository.getPublicHolidays(2026, "GB");

                // Assert
                verify(restTemplate).getForObject(anyString(), eq(Holiday[].class), eq(2026), eq("DE"));
                verify(restTemplate).getForObject(anyString(), eq(Holiday[].class), eq(2026), eq("GB"));
        }

        @Test
        @DisplayName("Should handle different years")
        void testGetPublicHolidays_DifferentYears() {
                // Arrange
                when(restTemplate.getForObject(anyString(), eq(Holiday[].class), anyInt(), anyString()))
                                .thenReturn(sampleHolidays);

                // Act
                holidayRepository.getPublicHolidays(2024, "US");
                holidayRepository.getPublicHolidays(2025, "US");
                holidayRepository.getPublicHolidays(2026, "US");

                // Assert
                verify(restTemplate).getForObject(anyString(), eq(Holiday[].class), eq(2024), eq("US"));
                verify(restTemplate).getForObject(anyString(), eq(Holiday[].class), eq(2025), eq("US"));
                verify(restTemplate).getForObject(anyString(), eq(Holiday[].class), eq(2026), eq("US"));
        }

        @Test
        @DisplayName("Should preserve holiday data integrity")
        void testGetPublicHolidays_DataIntegrity() {
                // Arrange
                Holiday specificHoliday = Holiday.builder()
                                .date(LocalDate.of(2026, 12, 25))
                                .localName("Christmas Day")
                                .name("Christmas")
                                .countryCode("US")
                                .build();

                when(restTemplate.getForObject(anyString(), eq(Holiday[].class), anyInt(), anyString()))
                                .thenReturn(new Holiday[] { specificHoliday });

                // Act
                List<Holiday> result = holidayRepository.getPublicHolidays(2026, "US");

                // Assert
                assertThat(result).hasSize(1);
                Holiday retrieved = result.get(0);
                assertThat(retrieved.getDate()).isEqualTo(LocalDate.of(2026, 12, 25));
                assertThat(retrieved.getLocalName()).isEqualTo("Christmas Day");
                assertThat(retrieved.getName()).isEqualTo("Christmas");
                assertThat(retrieved.getCountryCode()).isEqualTo("US");
        }
}
