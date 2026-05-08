package com.acn.holidayapi.model;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import lombok.Builder;
import lombok.Value;
import lombok.extern.jackson.Jacksonized;

import java.time.LocalDate;

/**
 * Immutable domain model representing a public holiday.
 *
 * <p>
 * This model maps to the Nager.Date API response schema.
 * Uses Lombok's {@code @Value} for immutability and {@code @Builder}
 * for flexible object construction in tests.
 *
 * <p>
 * <b>Immutability Benefits:</b>
 * <ul>
 * <li>Thread-safe by design - can be safely shared across threads</li>
 * <li>Prevents accidental state mutation bugs</li>
 * <li>Can be safely cached and shared without defensive copying</li>
 * <li>All fields are final, no setters generated</li>
 * </ul>
 *
 * <p>
 * <b>Design Choice:</b> {@code @Value} instead of {@code @Data}
 * because {@code @Data} generates setters making objects mutable.
 *
 * @since 1.0.0
 */
@Value // Creates immutable class with final fields, no setters
@Builder
@Jacksonized // Allows Jackson to deserialize into @Builder
@JsonIgnoreProperties(ignoreUnknown = true) // Ignore extra API fields
public class Holiday {

    /** Date when the holiday occurs */
    LocalDate date;

    /** Local name of the holiday in the country's language */
    String localName;

    /** English name of the holiday */
    String name;

    /** ISO 3166-1 alpha-2 country code (e.g., "US", "GB") */
    String countryCode;

    /** Whether the holiday falls on the same date every year */
    boolean fixed;

    /** Whether the holiday is celebrated nationwide */
    boolean global;

    /** Specific counties/regions where holiday is observed (may be null) */
    String[] counties;

    /** Types of holiday (e.g., "Public", "Bank") */
    String[] types;
}
