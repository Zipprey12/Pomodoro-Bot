package pomodoro_app.repository.settings;

import pomodoro_app.bot.model.records.SettingRecord;
import pomodoro_app.bot.model.settings.SessionSettings;
import pomodoro_app.bot.model.settings.SessionSettingsBuilder;

import java.time.Duration;
import java.time.temporal.ChronoUnit;
import java.util.List;

import static pomodoro_app.bot.model.enums.SettingTypes.*;

public class SettingsDataProvider {
    private final SettingsWriter writer;
    private final SettingsReader reader;

    private final SessionSettingsBuilder settingsBuilder = new SessionSettingsBuilder();

    public SettingsDataProvider(SettingsWriter writer, SettingsReader reader) {
        this.writer = writer;
        this.reader = reader;
    }

    public void saveSettings(SessionSettings settings) {
        writer.saveSettings(settings);
    }

    public SessionSettings getSettings(long chatId) {
        if (chatId < 0) {
            throw new IllegalArgumentException("Chat id must have positive value");
        }
       return  reader.readSettings(chatId);
    }

    public SessionSettings getDefaultSettings() {
        return settingsBuilder
                .setWorkingTime(Duration.of(5, ChronoUnit.MINUTES))
                .setRestTime(Duration.of(2, ChronoUnit.MINUTES))
                .setAutoStop(false)
                .setNotifyRestEnd(true)
                .build(true);
    }
}
