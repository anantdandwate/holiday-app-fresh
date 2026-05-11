package com.acn.holidayapi.model;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import lombok.Builder;
import lombok.Value;
import lombok.extern.jackson.Jacksonized;

import java.time.LocalDate;

/**
 * Immutable domain model representing a public holiday.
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
