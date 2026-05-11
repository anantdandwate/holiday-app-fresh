package com.acn.holidayapi.strategy;

import com.acn.holidayapi.model.Holiday;
import org.springframework.stereotype.Component;

import java.time.LocalDate;
import java.util.List;
import java.util.stream.Collectors;

/**
 * Filters holidays that are on or before today.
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
