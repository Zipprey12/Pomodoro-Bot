package pomodoro_app.bot.model.settings;

import lombok.Getter;
import lombok.Setter;
import pomodoro_app.bot.model.enums.SettingTypes;
import pomodoro_app.bot.model.records.SettingRecord;

import java.time.Duration;
import java.util.LinkedList;
import java.util.List;

public class SessionSettingsBuilder {
    private final List<SettingRecord<?>> settingsList = new LinkedList<>();

    @Getter
    @Setter
    private boolean isAutoResetting = true;

    public void reset() {
        settingsList.clear();
    }

    public SessionSettings build(boolean isDefault) {
        var settings = new SessionSettings(isDefault, settingsList);
        if (isAutoResetting) {
            reset();
        }
        return settings;
    }

    public SessionSettingsBuilder setWorkingTime(Duration duration) {
        return add(SettingTypes.WORKING_DURATION, duration);
    }

    public SessionSettingsBuilder setRestTime(Duration duration) {
        return add(SettingTypes.REST_DURATION, duration);
    }

    public SessionSettingsBuilder setAutoStop(boolean value){
        return add(SettingTypes.AUTO_STOP_WORK, value);
    }

    public SessionSettingsBuilder setNotifyRestEnd(boolean value){
        return add(SettingTypes.REST_END_NOTIFICATION, value);
    }

    private SessionSettingsBuilder add(SettingTypes type, Object value) {
        settingsList.add(new SettingRecord<>(value, type));
        return this;
    }
}
