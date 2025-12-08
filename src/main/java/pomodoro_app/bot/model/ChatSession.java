package pomodoro_app.bot.model;

import lombok.Getter;
import lombok.Setter;
import pomodoro_app.bot.model.settings.SessionSettings;
import pomodoro_app.bot.services.actions.input.InputProcessingCommand;
import pomodoro_app.bot.services.sessions.WorkingSessionsService;
import pomodoro_app.bot.services.timer.Timer;
import pomodoro_app.repository.sessions.SessionsDataProvider;

public class ChatSession {
    @Getter
    private final long chatId;
    @Getter
    private final WorkingSessionsService workingSessionsService;
    @Getter
    private final SessionSettings settings;

    @Setter
    @Getter
    private InputProcessingCommand inputInterceptor;

    public ChatSession(long chatId, SessionsDataProvider provider, Timer timer, SessionSettings settings) {
        this.chatId = chatId;
        this.settings = settings;
        this.workingSessionsService = new WorkingSessionsService(chatId, provider, timer);
    }

    public boolean hasInputInterceptor() {
        return inputInterceptor != null;
    }

    public void resetInputInterceptor() {
        inputInterceptor = null;
    }
}
