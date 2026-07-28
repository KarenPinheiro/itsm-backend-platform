package com.karen.itsm.service;

import com.karen.itsm.enums.IncidentPriority;
import com.karen.itsm.exception.BadRequestException;
import org.springframework.stereotype.Service;

import java.time.DayOfWeek;
import java.time.LocalDateTime;
import java.time.LocalTime;

// Pulled out into its own class rather than left as a private method
// inside IncidentService, since this is a genuinely separate concern
// (a calendar/time algorithm) that's worth being able to unit test
// on its own, independent of the database or any HTTP layer.
@Service
public class SlaDeadlineCalculator {

    private static final LocalTime BUSINESS_START = LocalTime.of(9, 0);
    private static final LocalTime BUSINESS_END = LocalTime.of(18, 0);

    // How many business hours each priority level gets, before
    // weekends/nights are accounted for. LOW gets multiple business
    // days; CRITICAL is meant to still be fast, but "2 hours" no longer
    // means "2 hours even if that lands at 1am Sunday" - it means
    // "2 hours of actual working time."
    private static final int LOW_HOURS = 48;
    private static final int MEDIUM_HOURS = 24;
    private static final int HIGH_HOURS = 8;
    private static final int CRITICAL_HOURS = 2;

    public LocalDateTime calculateDeadline(IncidentPriority priority, LocalDateTime from) {
        if (priority == null) {
            throw new BadRequestException("Priority must be provided");
        }

        int businessHoursNeeded = switch (priority) {
            case LOW -> LOW_HOURS;
            case MEDIUM -> MEDIUM_HOURS;
            case HIGH -> HIGH_HOURS;
            case CRITICAL -> CRITICAL_HOURS;
        };

        return addBusinessHours(from, businessHoursNeeded);
    }

    // Walks forward from `start`, counting only time that falls within
    // business hours on business days. Whenever the walk would land
    // outside business hours (evening, weekend), it jumps forward to
    // the next business-day start instead of counting that idle time.
    private LocalDateTime addBusinessHours(LocalDateTime start, int hoursToAdd) {

        LocalDateTime current = rollForwardIfOutsideBusinessHours(start);
        int minutesRemaining = hoursToAdd * 60;

        while (minutesRemaining > 0) {

            LocalDateTime endOfCurrentBusinessDay =
                    current.toLocalDate().atTime(BUSINESS_END);

            long minutesLeftToday =
                    java.time.Duration.between(current, endOfCurrentBusinessDay).toMinutes();

            if (minutesRemaining <= minutesLeftToday) {
                // The remaining time fits within today's business hours -
                // we're done, just add it directly.
                return current.plusMinutes(minutesRemaining);
            }

            // Otherwise, use up the rest of today's business hours and
            // roll over to the start of the next business day.
            minutesRemaining -= minutesLeftToday;
            current = nextBusinessDayStart(current.toLocalDate());
        }

        return current;
    }

    // If `dateTime` falls outside business hours or on a weekend, moves
    // it forward to the next valid business-hours moment. If it's
    // already inside business hours on a business day, returns it
    // unchanged.
    private LocalDateTime rollForwardIfOutsideBusinessHours(LocalDateTime dateTime) {

        if (isWeekend(dateTime.getDayOfWeek())) {
            return nextBusinessDayStart(dateTime.toLocalDate());
        }

        LocalTime time = dateTime.toLocalTime();

        if (time.isBefore(BUSINESS_START)) {
            return dateTime.toLocalDate().atTime(BUSINESS_START);
        }

        if (!time.isBefore(BUSINESS_END)) {
            return nextBusinessDayStart(dateTime.toLocalDate());
        }

        return dateTime;
    }

    private LocalDateTime nextBusinessDayStart(java.time.LocalDate afterDate) {
        java.time.LocalDate next = afterDate.plusDays(1);
        while (isWeekend(next.getDayOfWeek())) {
            next = next.plusDays(1);
        }
        return next.atTime(BUSINESS_START);
    }

    private boolean isWeekend(DayOfWeek day) {
        return day == DayOfWeek.SATURDAY || day == DayOfWeek.SUNDAY;
    }
}