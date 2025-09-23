package pomodoro_app.repository.settings;

import pomodoro_app.bot.model.SessionSettings;

public interface SettingsReader {
    SessionSettings readSettings(long chatId);
}
