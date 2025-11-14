package pomodoro_app.bot.services.sessions;

import lombok.Getter;
import pomodoro_app.bot.model.ChatSession;
import pomodoro_app.bot.model.SessionSettings;
import pomodoro_app.bot.services.timer.TimerGenerationService;
import pomodoro_app.repository.sessions.SessionsDataProvider;
import pomodoro_app.repository.settings.SettingsDataProvider;

import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;

public class ChatSessionService {
    private final Map<Long, ChatSession> sessions = new ConcurrentHashMap<>();
    private final SessionsDataProvider dataProvider;
    private final SettingsDataProvider settingsProvider;

    @Getter
    private final TimerGenerationService timerGenerationService;

    public ChatSessionService(
            SessionsDataProvider dataProvider,
            SettingsDataProvider settingsDataProvider,
            TimerGenerationService timerGenerationService) {
        this.dataProvider = dataProvider;
        this.settingsProvider = settingsDataProvider;
        this.timerGenerationService = timerGenerationService;
    }

    public ChatSession getSession(long chatId) {
        return sessions.get(chatId);
    }

    public ChatSession createNewSession(long chatId) {
        var settings = settingsProvider.getSettings(chatId);
        if (settings == null) {
            settings = settingsProvider.getDefaultSettings();
        }

        var timer = timerGenerationService.create(chatId, settings);

        ChatSession session = new ChatSession(chatId, dataProvider, timer, settings);
        sessions.put(chatId, session);
        return session;
    }

    public void updateSettings(long chatId) {
        var session = getSession(chatId);
        timerGenerationService.updateSettings(session);
    }

    public SessionSettings getSettings(long chatId) {
        var session = sessions.get(chatId);
        if (session == null) {
            session = createNewSession(chatId);
        }
        return session.getSettings();
    }
}
