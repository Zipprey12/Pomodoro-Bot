package pomodoro_app.bot.services.chat_commands;

public interface ResettingMessageState {
    void resetState(long chatId, int messageId);
}
