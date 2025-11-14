package pomodoro_app.bot.services.chat_commands.sessions;

import lombok.Getter;
import lombok.Setter;
import org.telegram.telegrambots.meta.api.methods.ParseMode;
import org.telegram.telegrambots.meta.api.objects.Update;
import pomodoro_app.bot.services.message.MessageSender;
import pomodoro_app.bot.services.sessions.ChatSessionService;
import pomodoro_app.bot.services.timer.SessionTimerEventsHandler;

public class StartTimerCommand extends WorkingWithSessionCommand {
    public static final String TIMER_ALREADY_STARTED_MESSAGE = "<b>Рабочая сессия уже запущена!</b>";
    public static final String TIMER_STARTED_MESSAGE = "<b>Таймер запущен. Время работы началось!</b>";
    public static final String DESCRIPTION = "начать работу";

    @Getter
    @Setter
    private SessionTimerEventsHandler handler;

    public StartTimerCommand(MessageSender sender, ChatSessionService sessionsController) {
        super(sender, sessionsController);
    }

    @Override
    public String getKey() {
        return "/start_work";
    }

    @Override
    public String getDescription() {
        return DESCRIPTION;
    }

    @Override
    public void execute(Update update) {
        var workingSessionController = getWorkingSessionController(update);

        long chatId = update.getMessage().getChatId();
        String text;
        if (!workingSessionController.isWorking()) {
            text = TIMER_STARTED_MESSAGE;
            workingSessionController.startWork();

        } else {
            text = TIMER_ALREADY_STARTED_MESSAGE;
        }
        sender.sendText(chatId, text, ParseMode.HTML);
    }
}
