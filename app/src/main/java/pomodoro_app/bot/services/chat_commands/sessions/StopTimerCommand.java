package pomodoro_app.bot.services.chat_commands.sessions;

import org.telegram.telegrambots.meta.api.objects.Update;
import pomodoro_app.bot.services.message.MessageSender;
import pomodoro_app.bot.services.sessions.ChatSessionService;

public class StopTimerCommand extends WorkingWithSessionCommand {

    public static final String DESCRIPTION = "завершение рабочей сессии";

    public StopTimerCommand(MessageSender sender, ChatSessionService sessionsController) {
        super(sender, sessionsController);
    }

    @Override
    public String getKey() {
        return "/end_work";
    }

    @Override
    public String getDescription() {
        return DESCRIPTION;
    }

    @Override
    public void execute(Update update) {
        var workingSessionController = getWorkingSessionController(update);
        long chatId = update.getMessage().getChatId();

        if (workingSessionController.wasStarted()) {
            workingSessionController.endWork(true);
            sender.sendText(chatId, "Завершение работы...");
        }
    }
}
