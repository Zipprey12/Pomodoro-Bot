package pomodoro_app.bot.model;

import lombok.Data;

import java.time.Duration;

@Data
public class SessionSettings {
    private boolean isDefault;

    private final ValueChangeRecord<Duration> workingTime;
    private final ValueChangeRecord<Duration> restTime;
    private final ValueChangeRecord<Boolean> stopWhenWorkEnd;
    private final ValueChangeRecord<Boolean> notifyRestEnd;

    public SessionSettings(boolean isDefault,
                           Duration workingTime,
                           Duration restTime,
                           boolean stopWhenWorkEnd,
                           boolean notifyRestEnd) {
        this.isDefault = isDefault;
        this.workingTime = new ValueChangeRecord<>(workingTime);
        this.restTime = new ValueChangeRecord<>(restTime);
        this.stopWhenWorkEnd = new ValueChangeRecord<>(stopWhenWorkEnd);
        this.notifyRestEnd = new ValueChangeRecord<>(notifyRestEnd);
    }
}
