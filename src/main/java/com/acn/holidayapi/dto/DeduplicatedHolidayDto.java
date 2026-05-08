package com.acn.holidayapi.dto;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Builder;
import lombok.Value;

import java.time.LocalDate;
import java.util.List;

/**
 * DTO representing holidays celebrated on the same date in multiple countries.
 *
 * <p>
 * Used for the "common holidays" endpoint which deduplicates holidays
 * by date and combines local names from both countries.
 *
 * @since 1.0.0
 */
@Value
@Builder
@Schema(description = "Holiday date with combined local names from multiple countries")
public class DeduplicatedHolidayDto {

        @Schema(description = "Holiday date celebrated in both countries", example = "2024-12-25", required = true)
        LocalDate date;

        @Schema(description = "Local names from both countries", example = "[\"Christmas Day\", \"Weihnachten\"]", required = true)
        List<String> localNames;
}
