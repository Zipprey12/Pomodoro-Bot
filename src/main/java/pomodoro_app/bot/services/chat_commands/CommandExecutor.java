package pomodoro_app.bot.services.chat_commands;

import org.telegram.telegrambots.meta.api.objects.Update;

public interface CommandExecutor {
    boolean tryExecuteCommand(Update update, String text);
}
