package pomodoro_app.bot.model;

import lombok.Getter;
import lombok.Setter;
import pomodoro_app.bot.model.enums.PeriodType;

import java.time.Duration;
import java.time.LocalDate;
import java.time.LocalDateTime;

public class Period {
    @Getter
    private LocalDateTime startTime;
    @Getter
    private LocalDateTime endTime;

    @Getter
    @Setter
    private PeriodType periodType;

    public Period() {
    }

    public Period(LocalDateTime startTime, LocalDateTime endTime) {
        this.startTime = startTime;
        this.endTime = endTime;
    }

    public Period(LocalDate startTime, LocalDate endTime) {
        this.startTime = startTime.atStartOfDay();
        this.endTime = endTime.atStartOfDay();
    }

    public LocalDate getStartDate() {
        if (startTime == null) {
            return LocalDate.MIN;
        }
        return startTime.toLocalDate();
    }

    public LocalDate getEndDate() {
        if (endTime == null) {
            return LocalDate.MIN;
        }
        return endTime.toLocalDate();
    }

    public boolean isContinues() {
        return startTime != null && endTime == null;
    }

    public Duration getDuration() {
        if (startTime == null) {
            throw new IllegalStateException("Период не был запущен");
        }
        if (endTime == null) {
            throw new IllegalStateException("Период не был завершен");
        }
        return Duration.between(startTime, endTime);
    }

    public java.time.Period getPeriod() {
        if (startTime == null) {
            throw new IllegalStateException("Период не был запущен");
        }
        if (endTime == null) {
            throw new IllegalStateException("Период не был завершен");
        }
        return java.time.Period.between(startTime.toLocalDate(), endTime.toLocalDate());
    }

    public void start() {
        if (startTime != null) {
            endTime = null;
        }
        startTime = LocalDateTime.now();
    }

    public void end() {
        LocalDateTime now = LocalDateTime.now();
        if (endTime != null) {
            startTime = now;
        }
        endTime = now;
    }
}
