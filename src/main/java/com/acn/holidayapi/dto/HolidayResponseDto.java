package com.acn.holidayapi.dto;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Builder;
import lombok.Value;

import java.time.LocalDate;

/**
 * Immutable DTO for holiday response in API endpoints.
 *
 * <p>
 * This DTO represents the public API contract and is separate from
 * the internal domain model {@link com.acn.holidayapi.model.Holiday}.
 * This separation allows:
 * <ul>
 * <li>API contracts to evolve independently of domain logic</li>
 * <li>Domain models to have additional fields not exposed in API</li>
 * <li>Clear API documentation boundary</li>
 * </ul>
 *
 * @since 1.0.0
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
