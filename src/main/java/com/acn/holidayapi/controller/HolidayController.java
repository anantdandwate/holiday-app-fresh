package com.acn.holidayapi.controller;

import com.acn.holidayapi.dto.DeduplicatedHolidayDto;
import com.acn.holidayapi.dto.HolidayResponseDto;
import com.acn.holidayapi.service.CountryValidationService;
import com.acn.holidayapi.service.HolidayService;
import com.acn.holidayapi.util.Constants;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.media.Content;
import io.swagger.v3.oas.annotations.media.Schema;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.ResponseEntity;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Map;

/**
 * REST controller for holiday-related endpoints.
 *
 * <p>
 * <b>API Version:</b> v1 (supports versioning for future evolution)
 * <p>
 * <b>Base Path:</b> /api/v1/holidays
 *
 * <p>
 * <b>Design Improvements:</b>
 * <ul>
 * <li>API versioning (/v1/) for future-proof evolution</li>
 * <li>Configurable limit parameter (not hardcoded to 3)</li>
 * <li>Better endpoint names (weekday-count vs non-weekend-count, common vs
 * deduplicated)</li>
 * <li>Upper bound validation on year (prevents queries for year 9999)</li>
 * <li>Comprehensive OpenAPI documentation with examples</li>
 * </ul>
 *
 * @since 1.0.0
 */
@RestController
@RequestMapping(Constants.API_BASE_PATH)
@RequiredArgsConstructor
@Slf4j
@Validated
@Tag(name = "Holiday API", description = "Endpoints for querying public holidays from Nager.Date API")
public class HolidayController {

    private final HolidayService holidayService;
    private final CountryValidationService countryValidationService;

    /**
     * Retrieves the last N celebrated holidays for a country.
     *
     * <p>
     * <b>Endpoint:</b> GET /api/v1/holidays/last/{countryCode}
     */
    @GetMapping(Constants.ENDPOINT_LAST_CELEBRATED)
    @Operation(summary = "Get last celebrated holidays", description = "Returns the most recent N holidays that have already occurred (on or before today). "
            +
            "Searches backward from current date through past years until N holidays are found. " +
            "Default limit is 3, maximum is 20.", responses = {
                    @ApiResponse(responseCode = "200", description = "Successfully retrieved holidays"),
                    @ApiResponse(responseCode = "400", description = "Invalid country code format or limit", content = @Content(schema = @Schema(implementation = com.acn.holidayapi.dto.ErrorResponse.class))),
                    @ApiResponse(responseCode = "404", description = "Country code not supported", content = @Content(schema = @Schema(implementation = com.acn.holidayapi.dto.ErrorResponse.class))),
                    @ApiResponse(responseCode = "502", description = "External API unavailable", content = @Content(schema = @Schema(implementation = com.acn.holidayapi.dto.ErrorResponse.class)))
            })
    public ResponseEntity<List<HolidayResponseDto>> getLastCelebratedHolidays(

            @PathVariable @NotBlank(message = Constants.VALIDATION_COUNTRY_CODE_BLANK) @Size(min = 2, max = 2, message = Constants.VALIDATION_COUNTRY_CODE_SIZE) @Parameter(description = "ISO 3166-1 alpha-2 country code", example = "US") String countryCode,

            @RequestParam(defaultValue = "3") @Min(value = 1, message = Constants.VALIDATION_LIMIT_MIN) @Max(value = 20, message = Constants.VALIDATION_LIMIT_MAX) @Parameter(description = "Number of holidays to return (max 20)", example = "3") int limit) {
        log.info("GET /api/v1/holidays/last/{} with limit={}", countryCode, limit);

        countryValidationService.validateCountryCode(countryCode);

        List<HolidayResponseDto> holidays = holidayService.getLastCelebratedHolidays(
                countryCode.toUpperCase(), limit);

        return ResponseEntity.ok(holidays);
    }

    /**
     * Counts non-weekend holidays per country, sorted descending.
     *
     * <p>
     * <b>Endpoint:</b> GET /api/v1/holidays/weekday-count
     */
    @GetMapping(Constants.ENDPOINT_WEEKDAY_COUNT)
    @Operation(summary = "Count weekday holidays", description = "Returns the number of holidays falling on weekdays (Monday-Friday) for each country, "
            +
            "sorted by count in descending order. Weekends are defined as Saturday and Sunday only " +
            "(universal definition, not country-specific).", responses = {
                    @ApiResponse(responseCode = "200", description = "Successfully counted holidays"),
                    @ApiResponse(responseCode = "400", description = "Invalid year or country codes", content = @Content(schema = @Schema(implementation = com.acn.holidayapi.dto.ErrorResponse.class))),
                    @ApiResponse(responseCode = "404", description = "Country code not supported", content = @Content(schema = @Schema(implementation = com.acn.holidayapi.dto.ErrorResponse.class))),
                    @ApiResponse(responseCode = "502", description = "External API unavailable", content = @Content(schema = @Schema(implementation = com.acn.holidayapi.dto.ErrorResponse.class)))
            })
    public ResponseEntity<Map<String, Long>> getWeekdayHolidayCounts(

            @RequestParam @NotNull(message = "Year is required") @Min(value = 1900, message = Constants.VALIDATION_YEAR_MIN) @Max(value = 2100, message = Constants.VALIDATION_YEAR_MAX) @Parameter(description = "Year to query (1900-2100)", example = "2024") Integer year,

            @RequestParam @NotNull(message = "Country codes are required") @Size(min = 1, message = "At least one country code required") @Parameter(description = "Comma-separated country codes", example = "US,GB,DE") List<String> countryCodes) {
        log.info("GET /api/v1/holidays/weekday-count?year={}&countryCodes={}",
                year, countryCodes);

        countryCodes.forEach(countryValidationService::validateCountryCode);

        List<String> upperCaseCodes = countryCodes.stream()
                .map(String::toUpperCase)
                .toList();

        Map<String, Long> counts = holidayService.getNonWeekendHolidayCounts(year, upperCaseCodes);

        return ResponseEntity.ok(counts);
    }

    /**
     * Finds holidays celebrated on the same date in both countries.
     *
     * <p>
     * <b>Endpoint:</b> GET /api/v1/holidays/common
     */
    @GetMapping(Constants.ENDPOINT_COMMON)
    @Operation(summary = "Get common holidays between two countries", description = "Returns holidays celebrated on the same date in both countries, "
            +
            "with local names from both countries combined. Dates are deduplicated " +
            "and sorted chronologically.", responses = {
                    @ApiResponse(responseCode = "200", description = "Successfully retrieved common holidays"),
                    @ApiResponse(responseCode = "400", description = "Invalid year or country codes", content = @Content(schema = @Schema(implementation = com.acn.holidayapi.dto.ErrorResponse.class))),
                    @ApiResponse(responseCode = "404", description = "Country code not supported", content = @Content(schema = @Schema(implementation = com.acn.holidayapi.dto.ErrorResponse.class))),
                    @ApiResponse(responseCode = "502", description = "External API unavailable", content = @Content(schema = @Schema(implementation = com.acn.holidayapi.dto.ErrorResponse.class)))
            })
    public ResponseEntity<List<DeduplicatedHolidayDto>> getCommonHolidays(

            @RequestParam @NotNull(message = "Year is required") @Min(value = 1900, message = Constants.VALIDATION_YEAR_MIN) @Max(value = 2100, message = Constants.VALIDATION_YEAR_MAX) @Parameter(description = "Year to query (1900-2100)", example = "2024") Integer year,

            @RequestParam @NotBlank(message = Constants.VALIDATION_COUNTRY_CODE_BLANK) @Size(min = 2, max = 2, message = Constants.VALIDATION_COUNTRY_CODE_SIZE) @Parameter(description = "First country code", example = "US") String countryCode1,

            @RequestParam @NotBlank(message = Constants.VALIDATION_COUNTRY_CODE_BLANK) @Size(min = 2, max = 2, message = Constants.VALIDATION_COUNTRY_CODE_SIZE) @Parameter(description = "Second country code", example = "GB") String countryCode2) {
        log.info("GET /api/v1/holidays/common?year={}&countryCode1={}&countryCode2={}",
                year, countryCode1, countryCode2);

        countryValidationService.validateCountryCode(countryCode1);
        countryValidationService.validateCountryCode(countryCode2);

        List<DeduplicatedHolidayDto> commonHolidays = holidayService.getCommonHolidays(
                year,
                countryCode1.toUpperCase(),
                countryCode2.toUpperCase());

        return ResponseEntity.ok(commonHolidays);
    }
}
