package pomodoro_app.bot.services.navigator;

import lombok.extern.slf4j.Slf4j;
import org.telegram.telegrambots.meta.api.objects.Update;
import pomodoro_app.bot.services.commands.ChatCommand;
import pomodoro_app.bot.services.commands.CommandExecutor;

import java.util.List;

@Slf4j
public class DefaultNavigator extends Navigator {
    private final CommandExecutor executor;
    private final ChatCommand helpCommand;

    public DefaultNavigator(List<ChatCommand> commands, ChatCommand helpCommand, CommandExecutor executor) {
        super(commands);
        this.helpCommand = helpCommand;
        this.executor = executor;
    }

    @Override
    public void showInitMessage(Update update) {
        helpCommand.execute(update);
    }

    @Override
    public void executeCommand(Update update) {
        var message = update.getMessage();
        if (message.hasText()) {
            var input = message.getText();
            if (!executor.tryExecuteCommand(update, input)) {
                showInitMessage(update);
            }
            log.info("Message \"{}\" from {}", message.getText(), message.getChatId());
        }
    }

}
