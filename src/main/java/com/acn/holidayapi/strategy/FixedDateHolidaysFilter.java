package com.acn.holidayapi.strategy;

import com.acn.holidayapi.model.Holiday;
import org.springframework.stereotype.Component;

import java.time.LocalDate;
import java.util.List;
import java.util.stream.Collectors;

/**
 * Filters holidays that occur on fixed calendar dates.
 */
@Component
public class FixedDateHolidaysFilter implements HolidayFilter {

    @Override
    public List<Holiday> apply(List<Holiday> holidays) {
        // Uses a simple date-based heuristic for common fixed-date holidays.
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
        LocalDate date = holiday.getDate();
        int month = date.getMonthValue();
        int day = date.getDayOfMonth();

        return (month == 1 && day == 1) // New Year's Day
                || (month == 7 && day == 4) // Independence Day (US)
                || (month == 12 && day == 25) // Christmas
                || (month == 12 && day == 26);// Boxing Day
    }
}
