package pomodoro_app.bot.services.chat_commands.sessions;

import org.telegram.telegrambots.meta.api.methods.ParseMode;
import org.telegram.telegrambots.meta.api.objects.Update;
import pomodoro_app.bot.services.message.MessageSender;
import pomodoro_app.bot.services.sessions.ChatSessionService;

public class StopTimerCommand extends WorkingWithSessionCommand {

    public static final String DESCRIPTION = "завершение рабочей сессии";
    public static final String TIMER_STOPPED_MESSAGE = """
            <b>Рабочий период завершен.</b>
            
            <i>Время перерыва не учитывается</i>
            """;
    public static final String TIMER_WAS_NOT_STOPPED_MESSAGE =
            "Не удалось завершить рабочий период, т.к он не был запущен!";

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

        if (workingSessionController.wasStarted() && workingSessionController.isWorking()) {
            workingSessionController.endWork(true);
            sender.sendText(chatId, TIMER_STOPPED_MESSAGE, ParseMode.HTML);
        } else {
            sender.sendText(chatId, TIMER_WAS_NOT_STOPPED_MESSAGE);
        }
    }
}
