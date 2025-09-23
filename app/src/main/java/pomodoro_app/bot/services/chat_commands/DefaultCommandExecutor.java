package pomodoro_app.bot.services.chat_commands;

import org.telegram.telegrambots.meta.api.objects.Update;

import java.util.HashMap;
import java.util.List;
import java.util.Map;

public class DefaultCommandExecutor implements CommandExecutor {
    private final Map<String, ChatCommand> commands;

    public DefaultCommandExecutor(List<ChatCommand> commands) {
        this.commands = new HashMap<>();
        for (var command : commands) {
            this.commands.put(command.getKey(), command);
        }
    }

    @Override
    public List<ChatCommand> getCommands() {
        return commands.values().stream().toList();
    }

    @Override
    public boolean hasCommand(String value) {
        return commands.containsKey(value);
    }

    @Override
    public boolean tryExecuteCommand(Update update, String value) {
        value = validate(value);
        if (!commands.containsKey(value)) {
            return false;
        }
        commands.get(value).execute(update);
        return true;
    }

    private String validate(String inputMessage) {
        return inputMessage.trim().toLowerCase();
    }
}
