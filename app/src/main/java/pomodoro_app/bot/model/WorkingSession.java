package pomodoro_app.bot.model;

import lombok.Getter;
import pomodoro_app.bot.model.enums.PeriodType;

import java.time.Duration;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

public class WorkingSession {
    @Getter
    private final LocalDate date;
    @Getter
    private final long chatId;

    private final List<Period> periods = new ArrayList<>();

    public WorkingSession(LocalDate date, long chatId) {
        this.date = date;
        this.chatId = chatId;
    }

    public void addPeriod(Period period) {
        periods.add(period);
    }

    public void addPeriods(List<Period> periods) {
        if (periods == null) {
            return;
        }
        this.periods.addAll(periods);
    }

    public List<Period> getPeriods() {
        return List.copyOf(periods);
    }

    public Duration getTotalWorkingTime() {
        Duration total = Duration.ZERO;
        Duration current;
        for (var period : periods) {
            if (period.getPeriodType() != PeriodType.WORK) {
                continue;
            }
            var start = period.getStartTime();
            var end = period.getEndTime() == null ? LocalDateTime.now() : period.getEndTime();
            current = Duration.between(start, end);
            total = total.plus(current);
        }
        return total;
    }

    public Duration getTotalRestTime() {
        Duration total = Duration.ZERO;
        Duration current;
        for (var period : periods) {
            if (period.getPeriodType() != PeriodType.PAUSE) {
                continue;
            }
            var start = period.getStartTime();
            var end = period.getEndTime() == null ? LocalDateTime.now() : period.getEndTime();
            current = Duration.between(start, end);
            total = total.plus(current);
        }
        return total;
    }
}
