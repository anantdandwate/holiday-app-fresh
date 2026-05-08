package com.acn.holidayapi.strategy;

import com.acn.holidayapi.model.Holiday;
import org.springframework.stereotype.Component;

import java.time.LocalDate;
import java.util.List;
import java.util.stream.Collectors;

/**
 * Filters holidays to only include those that have already occurred.
 *
 * <p>
 * A holiday is considered "past" if its date is on or before today.
 * This filter is used for the "last celebrated holidays" endpoint.
 *
 * <p>
 * <b>Algorithm:</b> O(n) time complexity
 *
 * @since 1.0.0
 */
@Component
public class PastHolidaysFilter implements HolidayFilter {

    @Override
    public List<Holiday> apply(List<Holiday> holidays) {
        LocalDate today = LocalDate.now();
        return holidays.stream()
                .filter(holiday -> !holiday.getDate().isAfter(today))
                .collect(Collectors.toList());
    }
}
