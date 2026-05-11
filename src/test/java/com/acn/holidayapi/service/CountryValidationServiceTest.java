package com.acn.holidayapi.service;

import com.acn.holidayapi.dto.CountryDto;
import com.acn.holidayapi.exception.UnsupportedCountryException;
import com.acn.holidayapi.repository.CountryDataProvider;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.util.Arrays;
import java.util.List;
import java.util.Set;

import static org.assertj.core.api.Assertions.*;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
@DisplayName("CountryValidationService Unit Tests")
class CountryValidationServiceTest {

    @Mock
    private CountryDataProvider countryDataProvider;

    @InjectMocks
    private CountryValidationService countryValidationService;

    private List<CountryDto> sampleCountries;

    @BeforeEach
    void setUp() {
        sampleCountries = Arrays.asList(
                CountryDto.builder().countryCode("US").name("United States").build(),
                CountryDto.builder().countryCode("DE").name("Germany").build(),
                CountryDto.builder().countryCode("GB").name("United Kingdom").build());
    }

    @Test
    @DisplayName("Should initialize supported countries on PostConstruct")
    void testInitializeSupportedCountries() {
        // Arrange
        when(countryDataProvider.fetchSupportedCountries()).thenReturn(sampleCountries);

        // Act
        countryValidationService.initializeSupportedCountries();

        // Assert
        Set<String> supportedCodes = countryValidationService.getSupportedCountryCodes();
        assertThat(supportedCodes).hasSize(3);
        assertThat(supportedCodes).containsExactlyInAnyOrder("US", "DE", "GB");
        verify(countryDataProvider, times(1)).fetchSupportedCountries();
    }

    @Test
    @DisplayName("Should validate uppercase country code correctly")
    void testIsValidCountryCode_Uppercase() {
        // Arrange
        when(countryDataProvider.fetchSupportedCountries()).thenReturn(sampleCountries);
        countryValidationService.initializeSupportedCountries();

        // Act & Assert
        assertThat(countryValidationService.isValidCountryCode("US")).isTrue();
        assertThat(countryValidationService.isValidCountryCode("DE")).isTrue();
        assertThat(countryValidationService.isValidCountryCode("GB")).isTrue();
    }

    @Test
    @DisplayName("Should validate lowercase country code correctly (case-insensitive)")
    void testIsValidCountryCode_Lowercase() {
        // Arrange
        when(countryDataProvider.fetchSupportedCountries()).thenReturn(sampleCountries);
        countryValidationService.initializeSupportedCountries();

        // Act & Assert
        assertThat(countryValidationService.isValidCountryCode("us")).isTrue();
        assertThat(countryValidationService.isValidCountryCode("de")).isTrue();
        assertThat(countryValidationService.isValidCountryCode("gb")).isTrue();
    }

    @Test
    @DisplayName("Should validate mixed case country code correctly")
    void testIsValidCountryCode_MixedCase() {
        // Arrange
        when(countryDataProvider.fetchSupportedCountries()).thenReturn(sampleCountries);
        countryValidationService.initializeSupportedCountries();

        // Act & Assert
        assertThat(countryValidationService.isValidCountryCode("Us")).isTrue();
        assertThat(countryValidationService.isValidCountryCode("dE")).isTrue();
        assertThat(countryValidationService.isValidCountryCode("Gb")).isTrue();
    }

    @Test
    @DisplayName("Should return false for invalid country code")
    void testIsValidCountryCode_Invalid() {
        // Arrange
        when(countryDataProvider.fetchSupportedCountries()).thenReturn(sampleCountries);
        countryValidationService.initializeSupportedCountries();

        // Act & Assert
        assertThat(countryValidationService.isValidCountryCode("XX")).isFalse();
        assertThat(countryValidationService.isValidCountryCode("ZZ")).isFalse();
        assertThat(countryValidationService.isValidCountryCode("INVALID")).isFalse();
    }

    @Test
    @DisplayName("Should pass validation for valid country code")
    void testValidateCountryCode_Valid() {
        // Arrange
        when(countryDataProvider.fetchSupportedCountries()).thenReturn(sampleCountries);
        countryValidationService.initializeSupportedCountries();

        // Act & Assert - should not throw exception
        assertThatCode(() -> countryValidationService.validateCountryCode("US"))
                .doesNotThrowAnyException();
        assertThatCode(() -> countryValidationService.validateCountryCode("de"))
                .doesNotThrowAnyException();
    }

    @Test
    @DisplayName("Should throw UnsupportedCountryException for invalid country code")
    void testValidateCountryCode_Invalid() {
        // Arrange
        when(countryDataProvider.fetchSupportedCountries()).thenReturn(sampleCountries);
        countryValidationService.initializeSupportedCountries();

        // Act & Assert
        assertThatThrownBy(() -> countryValidationService.validateCountryCode("XX"))
                .isInstanceOf(UnsupportedCountryException.class)
                .hasMessageContaining("Country code 'XX' is not supported")
                .hasMessageContaining("/api/v1/holidays/countries");
    }

    @Test
    @DisplayName("Should return immutable set of supported country codes")
    void testGetSupportedCountryCodes() {
        // Arrange
        when(countryDataProvider.fetchSupportedCountries()).thenReturn(sampleCountries);
        countryValidationService.initializeSupportedCountries();

        // Act
        Set<String> supportedCodes = countryValidationService.getSupportedCountryCodes();

        // Assert
        assertThat(supportedCodes).hasSize(3);
        assertThat(supportedCodes).containsExactlyInAnyOrder("US", "DE", "GB");

        // Verify immutability - should throw UnsupportedOperationException
        assertThatThrownBy(() -> supportedCodes.add("FR"))
                .isInstanceOf(UnsupportedOperationException.class);
    }

    @Test
    @DisplayName("Should handle empty country list from provider")
    void testInitializeSupportedCountries_EmptyList() {
        // Arrange
        when(countryDataProvider.fetchSupportedCountries()).thenReturn(List.of());

        // Act
        countryValidationService.initializeSupportedCountries();

        // Assert
        Set<String> supportedCodes = countryValidationService.getSupportedCountryCodes();
        assertThat(supportedCodes).isEmpty();
    }

    @Test
    @DisplayName("Should normalize country codes to uppercase during initialization")
    void testInitializeSupportedCountries_NormalizesToUppercase() {
        // Arrange
        List<CountryDto> mixedCaseCountries = Arrays.asList(
                CountryDto.builder().countryCode("us").name("United States").build(),
                CountryDto.builder().countryCode("De").name("Germany").build(),
                CountryDto.builder().countryCode("GB").name("United Kingdom").build());
        when(countryDataProvider.fetchSupportedCountries()).thenReturn(mixedCaseCountries);

        // Act
        countryValidationService.initializeSupportedCountries();

        // Assert
        Set<String> supportedCodes = countryValidationService.getSupportedCountryCodes();
        assertThat(supportedCodes).containsExactlyInAnyOrder("US", "DE", "GB");
    }

    @Test
    @DisplayName("Should handle duplicate country codes during initialization")
    void testInitializeSupportedCountries_DuplicateCodes() {
        // Arrange
        List<CountryDto> duplicateCountries = Arrays.asList(
                CountryDto.builder().countryCode("US").name("United States").build(),
                CountryDto.builder().countryCode("US").name("USA").build(),
                CountryDto.builder().countryCode("DE").name("Germany").build());
        when(countryDataProvider.fetchSupportedCountries()).thenReturn(duplicateCountries);

        // Act
        countryValidationService.initializeSupportedCountries();

        // Assert - Set automatically handles duplicates
        Set<String> supportedCodes = countryValidationService.getSupportedCountryCodes();
        assertThat(supportedCodes).hasSize(2);
        assertThat(supportedCodes).containsExactlyInAnyOrder("US", "DE");
    }
}
