package pomodoro_app.bot.services.timer;

import pomodoro_app.bot.model.ChatSession;
import pomodoro_app.bot.model.SessionSettings;
import pomodoro_app.bot.services.sessions.ChatSessionEventHandler;
import pomodoro_app.bot.services.sessions.SessionEventsHandlerFactory;
import pomodoro_app.repository.settings.SettingsDataProvider;

public class TimerSettingsEditor {
    private final SessionEventsHandlerFactory eventHandlerFactory;
    private final SettingsDataProvider settingsProvider;

    public TimerSettingsEditor(SessionEventsHandlerFactory eventHandlerFactory,
                               SettingsDataProvider settingsProvider) {
        this.eventHandlerFactory = eventHandlerFactory;
        this.settingsProvider = settingsProvider;
    }

    public ChatSessionEventHandler getEventHandler(long chatId) {
        return eventHandlerFactory.getHandler(chatId);
    }

    public ChatSessionEventHandler createNewHandler(SessionSettings settings, long chatId) {
        return eventHandlerFactory.createNewHandler(settings, chatId);
    }

    public void update(ChatSession session) {
        var chatId = session.getChatId();
        var settings = session.getSettings();

        eventHandlerFactory.update(chatId, settings);
        var workingSessionController = session.getWorkingSessionsService();
        Timer timer = workingSessionController.getTimer();

        var workingTime = settings.getWorkingTime();
        if (workingTime.isChanged()) {
            timer.setDelay(workingTime.getValue());
            workingTime.confirm();
        }

        settingsProvider.saveSettings(settings, chatId);
    }
}
