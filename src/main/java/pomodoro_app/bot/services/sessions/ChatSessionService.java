package pomodoro_app.bot.services.sessions;

import lombok.Getter;
import lombok.RequiredArgsConstructor;
import pomodoro_app.bot.model.ChatSession;
import pomodoro_app.bot.model.settings.SessionSettings;
import pomodoro_app.bot.services.timer.TimerGenerationService;
import pomodoro_app.repository.sessions.ChatRegistrar;
import pomodoro_app.repository.sessions.SessionsDataProvider;
import pomodoro_app.repository.settings.SettingsDataProvider;

import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;

@RequiredArgsConstructor
public class ChatSessionService {

    private final Map<Long, ChatSession> sessions = new ConcurrentHashMap<>();

    private final SessionsDataProvider dataProvider;
    private final SettingsDataProvider settingsProvider;
    private final ChatRegistrar chatRegistrar;

    @Getter
    private final TimerGenerationService timerGenerationService;

    public ChatSession getOrCreateSession(long chatId) {
        var session = sessions.get(chatId);
        if (session == null) {
            return createNewSession(chatId);
        }
        return sessions.get(chatId);
    }

    public ChatSession createNewSession(long chatId) {
        chatRegistrar.registerIfAbsent(chatId);

        var settings = settingsProvider.getSettings(chatId);
        if (settings == null) {
            settings = settingsProvider.getDefaultSettings();
            settings.setChatId((int) chatId);
        }

        var timer = timerGenerationService.create(chatId, settings);

        ChatSession session = new ChatSession(chatId, dataProvider, timer, settings);
        addSession(chatId, session);

        settings.setChangesHandler(s -> timerGenerationService.updateSettings(session));
        return session;
    }

    public SessionSettings getSettings(long chatId) {
        var session = sessions.get(chatId);
        if (session == null) {
            session = createNewSession(chatId);
        }
        return session.getSettings();
    }

    private void addSession(long chatId, ChatSession session) {
        sessions.put(chatId, session);
    }
}
