package com.acn.holidayapi.dto;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Builder;
import lombok.Value;
import lombok.extern.jackson.Jacksonized;

/**
 * DTO representing a country with its code and name.
 *
 * <p>
 * Used for country validation to ensure only supported
 * countries are queried from the Nager.Date API.
 *
 * @since 1.0.0
 */
@Value
@Builder
@Jacksonized
@JsonIgnoreProperties(ignoreUnknown = true)
@Schema(description = "Country information")
public class CountryDto {

        @Schema(description = "ISO 3166-1 alpha-2 country code", example = "US", required = true)
        String countryCode;

        @Schema(description = "English name of the country", example = "United States", required = true)
        String name;
}
