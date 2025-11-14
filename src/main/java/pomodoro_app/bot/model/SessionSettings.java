package pomodoro_app.bot.model;

import lombok.Getter;
import lombok.Setter;
import pomodoro_app.bot.model.enums.SettingType;
import pomodoro_app.bot.model.records.NotifyingRecord;
import pomodoro_app.bot.model.records.RecordChangeObserver;
import pomodoro_app.bot.model.records.ValueChangeRecord;

import java.time.Duration;
import java.util.EnumMap;

import static pomodoro_app.bot.model.enums.SettingType.*;

public class SessionSettings extends RecordChangeObserver {
    private final EnumMap<SettingType, ValueChangeRecord<?>> settings;
    private boolean isDefault;

    @Getter
    @Setter
    private int id;

    public SessionSettings(boolean isDefault,
                           Duration workingTime,
                           Duration restTime,
                           boolean stopWhenWorkEnd,
                           boolean notifyRestEnd) {
        this.isDefault = isDefault;

        settings = new EnumMap<>(SettingType.class);
        settings.put(WORKING_DURATION, new NotifyingRecord<>(workingTime, this));
        settings.put(REST_DURATION, new NotifyingRecord<>(restTime, this));
        settings.put(AUTO_STOP_WORK, new NotifyingRecord<>(stopWhenWorkEnd, this));
        settings.put(REST_END_NOTIFICATION, new NotifyingRecord<>(notifyRestEnd, this));
    }

    public ValueChangeRecord<?> get(SettingType type) {
        return settings.get(type);
    }

    public T getValue(SettingType type) {
        return settings.get(type).getValue();
    }

    @Override
    public void handleChange(ValueChangeRecord<?> valueChangeRecord) {
        super.handleChange(valueChangeRecord);
        isDefault = false;
    }

    public void confirmAll() {
        getChangedRecords();
    }

}
