package com.acn.holidayapi.strategy;

import com.acn.holidayapi.model.Holiday;

import java.util.List;

/**
 * Strategy interface for filtering holidays.
 */
@FunctionalInterface
public interface HolidayFilter {

    /**
     * Applies filtering logic to a list of holidays.
     *
     * @param holidays the holidays to filter (must not be null)
     * @return filtered list of holidays (never null, may be empty)
     */
    List<Holiday> apply(List<Holiday> holidays);
}
