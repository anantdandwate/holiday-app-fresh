package com.acn.holidayapi.strategy;

import com.acn.holidayapi.model.Holiday;

import java.util.List;

/**
 * Strategy interface for filtering holidays.
 *
 * <p>
 * <b>Open/Closed Principle:</b> New filtering strategies can be added
 * by implementing this interface, without modifying existing code.
 *
 * <p>
 * <b>Usage Example:</b>
 * 
 * <pre>
 * HolidayFilter pastFilter = new PastHolidaysFilter();
 * HolidayFilter weekdayFilter = new WeekdayHolidaysFilter();
 *
 * List&lt;Holiday&gt; filtered = pastFilter.apply(holidays);
 * </pre>
 *
 * <p>
 * <b>Extensibility:</b> Easy to add new filters like:
 * <ul>
 * <li>FixedHolidaysFilter - only fixed-date holidays</li>
 * <li>GlobalHolidaysFilter - only nationwide holidays</li>
 * <li>RegionalHolidaysFilter - only regional holidays</li>
 * </ul>
 *
 * @since 1.0.0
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
