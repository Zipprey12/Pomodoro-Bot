package pomodoro_app.repository.settings;

import pomodoro_app.bot.model.SessionSettings;

public interface SettingsWriter {
    void saveSettings(SessionSettings settings, long chatId);
}
