package com.acn.holidayapi.strategy;

import com.acn.holidayapi.model.Holiday;
import org.springframework.stereotype.Component;

import java.time.DayOfWeek;
import java.util.List;
import java.util.stream.Collectors;

/**
 * Filters holidays to only include those falling on weekdays (Monday-Friday).
 *
 * <p>
 * <b>Weekend Definition:</b> Saturday and Sunday (universal definition,
 * not country-specific as per assessment requirements).
 *
 * <p>
 * <b>Design Decision:</b> Does NOT consider country-specific weekends
 * (e.g., Friday-Saturday in some Middle Eastern countries) because the
 * assessment specifies universal Saturday/Sunday definition.
 *
 * <p>
 * <b>Algorithm:</b> O(n) time complexity
 *
 * @since 1.0.0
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
