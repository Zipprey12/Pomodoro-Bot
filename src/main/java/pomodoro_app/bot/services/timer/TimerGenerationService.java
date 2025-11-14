package pomodoro_app.bot.services.timer;

import pomodoro_app.bot.model.ChatSession;
import pomodoro_app.bot.model.SessionSettings;

public class TimerGenerationService {
    private final TimerSettingsEditor settingsEditor;

    public TimerGenerationService(TimerSettingsEditor settingsEditor) {
        this.settingsEditor = settingsEditor;
    }

    public Timer create(long chatId, SessionSettings settings) {
        var sessionEventHandler = settingsEditor.createNewHandler(settings, chatId);
        var timerEventHandler = sessionEventHandler.getTimerEventsHandler();

        var delay = settings.getWorkingTime().getValue();
        return new Timer(timerEventHandler, delay);
    }

    public void updateSettings(ChatSession session) {
        settingsEditor.update(session);
    }
}
