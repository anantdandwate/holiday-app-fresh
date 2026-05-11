package com.acn.holidayapi.strategy;

import com.acn.holidayapi.model.Holiday;
import org.springframework.stereotype.Component;

import java.time.LocalDate;
import java.util.List;
import java.util.stream.Collectors;

/**
 * Filters holidays to only include those that occur on the same date every year
 * (e.g., January 1st, December 25th).
 *
 * <p>
 * Excludes holidays that move based on day of week calculations
 * (e.g., "First Monday of September" for Labor Day).
 *
 * <p>
 * <b>Example:</b> Christmas (Dec 25) is fixed, but Thanksgiving (4th Thursday
 * of Nov) is not.
 *
 * @since 1.0.0
 */
@Component
public class FixedDateHolidaysFilter implements HolidayFilter {

    @Override
    public List<Holiday> apply(List<Holiday> holidays) {
        // In a real implementation, you'd check against a known list of fixed holidays
        // or use naming patterns. For demo purposes, this returns all holidays.
        //
        // A proper implementation would need external data about which holidays
        // are fixed vs. calculated (floating holidays).
        return holidays.stream()
                .filter(this::isFixedDateHoliday)
                .collect(Collectors.toList());
    }

    /**
     * Determines if a holiday occurs on a fixed date every year.
     *
     * @param holiday the holiday to check
     * @return true if the holiday is on a fixed date
     */
    private boolean isFixedDateHoliday(Holiday holiday) {
        // Example logic: holidays on Jan 1, Dec 25, July 4 are typically fixed
        LocalDate date = holiday.getDate();
        int month = date.getMonthValue();
        int day = date.getDayOfMonth();

        // Common fixed holidays (expand as needed)
        return (month == 1 && day == 1) // New Year's Day
                || (month == 7 && day == 4) // Independence Day (US)
                || (month == 12 && day == 25) // Christmas
                || (month == 12 && day == 26);// Boxing Day
    }
}
