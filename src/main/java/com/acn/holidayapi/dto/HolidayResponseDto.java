package com.acn.holidayapi.dto;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Builder;
import lombok.Value;

import java.time.LocalDate;

/**
 * API response DTO for holiday data.
 */
@Value
@Builder
@Schema(description = "Holiday information")
public class HolidayResponseDto {

        @Schema(description = "Holiday date", example = "2024-07-04", required = true)
        LocalDate date;

        @Schema(description = "Local name of holiday in country's language", example = "Independence Day", required = true)
        String localName;

        @Schema(description = "English name of holiday", example = "Independence Day", required = true)
        String name;

        @Schema(description = "ISO 3166-1 alpha-2 country code", example = "US", required = true)
        String countryCode;
}
