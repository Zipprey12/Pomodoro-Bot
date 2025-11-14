package pomodoro_app.bot.services.chat_commands;

import org.telegram.telegrambots.meta.api.objects.Update;
import pomodoro_app.bot.services.message.MessageSender;

public abstract class ChatCommand {
    protected final MessageSender sender;

    protected ChatCommand(MessageSender sender) {
        this.sender = sender;
    }

    public abstract String getKey();

    public abstract String getDescription();

    public abstract void execute(Update update);
}
