package pomodoro_app.bot.services.commands;

public interface ResettingMessageState {
    void resetState(long chatId, int messageId);
}
