package pomodoro_app.bot.model;

import pomodoro_app.bot.model.settings.SessionSettings;

@FunctionalInterface
public interface SettingChangesHandler {
    void handle(SessionSettings settings);
}
