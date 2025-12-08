package pomodoro_app.repository.settings;

import pomodoro_app.bot.model.settings.SessionSettings;

public interface SettingsWriter {
    void saveSettings(SessionSettings settings);
}
