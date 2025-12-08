package pomodoro_app.bot.services.timer;

import pomodoro_app.bot.model.ChatSession;
import pomodoro_app.bot.model.settings.SessionSettings;
import pomodoro_app.bot.model.enums.SettingTypes;

import java.time.Duration;

public class TimerGenerationService {
    private final TimerSettingsEditor settingsEditor;

    public TimerGenerationService(TimerSettingsEditor settingsEditor) {
        this.settingsEditor = settingsEditor;
    }

    public Timer create(long chatId, SessionSettings settings) {
        var sessionEventHandler = settingsEditor.createNewHandler(settings, chatId);
        var timerEventHandler = sessionEventHandler.getTimerEventsHandler();

        Duration delay = settings.getValue(SettingTypes.WORKING_DURATION);
        return new Timer(timerEventHandler, delay);
    }

    public void updateSettings(ChatSession session) {
        settingsEditor.update(session);
    }
}
