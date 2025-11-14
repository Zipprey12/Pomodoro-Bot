package pomodoro_app.bot.services.navigator;

import org.telegram.telegrambots.meta.api.objects.Update;
import pomodoro_app.bot.services.chat_commands.ChatCommand;

import java.util.List;

public abstract class Navigator {
    protected final List<ChatCommand> commands;

    Navigator(List<ChatCommand> commands) {
        this.commands = commands;
    }

    public abstract void showInitMessage(Update update);

    public abstract void executeCommand(Update update);
}
