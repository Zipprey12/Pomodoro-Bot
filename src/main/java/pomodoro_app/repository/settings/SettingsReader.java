package pomodoro_app.repository.settings;

import pomodoro_app.bot.model.settings.SessionSettings;

public interface SettingsReader {
    SessionSettings readSettings(long chatId);
}
