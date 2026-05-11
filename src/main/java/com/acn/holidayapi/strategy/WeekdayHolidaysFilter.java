package com.acn.holidayapi.strategy;

import com.acn.holidayapi.model.Holiday;
import org.springframework.stereotype.Component;

import java.time.DayOfWeek;
import java.util.List;
import java.util.stream.Collectors;

/**
 * Filters holidays that fall on weekdays.
 */
@Component
public class WeekdayHolidaysFilter implements HolidayFilter {

    @Override
    public List<Holiday> apply(List<Holiday> holidays) {
        return holidays.stream()
                .filter(holiday -> {
                    DayOfWeek dayOfWeek = holiday.getDate().getDayOfWeek();
                    return dayOfWeek != DayOfWeek.SATURDAY && dayOfWeek != DayOfWeek.SUNDAY;
                })
                .collect(Collectors.toList());
    }
}
