package pomodoro_app.bot.services.sessions;

import lombok.Getter;
import pomodoro_app.bot.services.timer.SessionTimerEventsHandler;

public class ChatSessionEventHandler {
    @Getter
    private SessionTimerEventsHandler timerEventsHandler;

    @Getter
    private final long chatId;

    public ChatSessionEventHandler(long chatId) {
        this.chatId = chatId;
    }

    public ChatSessionEventHandler(long chatId, SessionTimerEventsHandler timerEventsHandler){
        this.chatId = chatId;
        this.timerEventsHandler = timerEventsHandler;
    }
}
