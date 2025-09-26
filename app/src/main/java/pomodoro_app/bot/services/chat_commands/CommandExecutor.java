package pomodoro_app.bot.services.chat_commands;

import org.telegram.telegrambots.meta.api.objects.Update;

import java.util.List;

public interface CommandExecutor {
    List<ChatCommand> getCommands();

    boolean hasCommand(String text);

    boolean tryExecuteCommand(Update update, String text);
}
