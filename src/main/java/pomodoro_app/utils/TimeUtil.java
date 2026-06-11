package pomodoro_app.utils;

import pomodoro_app.bot.model.enums.ReportingPeriod;

import java.time.DayOfWeek;
import java.time.Duration;
import java.time.LocalDate;
import java.time.temporal.TemporalAdjusters;
import java.time.temporal.TemporalUnit;

public class TimeUtil {
    private TimeUtil() {
    }

    public static Duration createDuration(double value, TemporalUnit unit) {
        long mainPart;
        double fractionalPart;
        Duration mainDuration;

        try {
            mainPart = (long) value;
            fractionalPart = value - mainPart;
            mainDuration = Duration.of(mainPart, unit);
        } catch (Exception e) {
            return null;
        }
        if (fractionalPart == 0) {
            return mainDuration;
        }
        long nanos = Math.round(fractionalPart * unit.getDuration().toNanos());
        return mainDuration.plusNanos(nanos);
    }

    public static LocalDate subtractPeriod(LocalDate date, ReportingPeriod period) {
        return switch (period) {
            case DAY -> date.minusDays(1);
            case WEEK -> date.with(TemporalAdjusters.previousOrSame(DayOfWeek.MONDAY));
            case MONTH -> date.with(TemporalAdjusters.firstDayOfMonth());
            case LAST_30 -> date.minusDays(29);
        };
    }
}
