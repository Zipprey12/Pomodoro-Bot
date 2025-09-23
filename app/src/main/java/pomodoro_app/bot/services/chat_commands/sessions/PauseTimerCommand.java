package pomodoro_app.bot.services.chat_commands.sessions;

import org.telegram.telegrambots.meta.api.methods.ParseMode;
import org.telegram.telegrambots.meta.api.objects.Update;
import pomodoro_app.bot.services.message.MessageSender;
import pomodoro_app.bot.services.sessions.ChatSessionService;

public class PauseTimerCommand extends WorkingWithSessionCommand {
    public static final String TIMER_WAS_NOT_STARTED_MESSAGE =
            "Я не могу остановить таймер, так как ты его не запустил!";
    public static final String TIMER_PAUSED_MESSAGE = """
            <b>\uD83D\uDD70\uFE0F Перерыв начался.</b>
            
            <i>Расслабьтесь и восстановите силы.</i>
            """;
    public static final String DESCRIPTION = "сделать перерыв";

    public PauseTimerCommand(MessageSender sender, ChatSessionService controller) {
        super(sender, controller);
    }

    @Override
    public String getKey() {
        return "/pause";
    }

    @Override
    public String getDescription() {
        return DESCRIPTION;
    }

    @Override
    public void execute(Update update) {
        var workingSessionController = getWorkingSessionController(update);
        long chatId = update.getMessage().getChatId();

        if (workingSessionController.isWorking()) {
            workingSessionController.endWork();
            sender.sendText(chatId, TIMER_PAUSED_MESSAGE, ParseMode.HTML);
        } else {
            sender.sendText(chatId, TIMER_WAS_NOT_STARTED_MESSAGE, ParseMode.HTML);
        }
    }
}
