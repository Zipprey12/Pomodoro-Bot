package pomodoro_app.bot.services.chat_commands.sessions;

import org.telegram.telegrambots.meta.api.methods.ParseMode;
import org.telegram.telegrambots.meta.api.objects.Update;
import pomodoro_app.bot.services.message.MessageSender;
import pomodoro_app.bot.services.sessions.ChatSessionService;
import pomodoro_app.utils.DateFormatUtil;

import java.time.Duration;

public class CurrentTimeCommand extends WorkingWithSessionCommand {

    public static final String DESCRIPTION = "вывод текущего времени";
    public static final String WORKING_PERIOD_DESCRIPTION = "Текущее время работы: <b>%s</b>";
    public static final String WORK_WAS_NOT_STARTED_MESSAGE = "Сегодня Вы не начинали работу для вывода статистики";
    public static final String REST_DESCRIPTION = "Вывод текущего времени отдыха: <b>%s</b>";

    public CurrentTimeCommand(MessageSender sender, ChatSessionService controller) {
        super(sender, controller);
    }

    @Override
    public String getKey() {
        return "/current_time";
    }

    @Override
    public String getDescription() {
        return DESCRIPTION;
    }

    @Override
    public void execute(Update update) {
        var message = update.getMessage();
        var chatId = message.getChatId();

        var workingSessionController = getWorkingSessionController(update);

        var duration = workingSessionController.getCurrentWorkingDuration();
        String description;

        if (!duration.equals(Duration.ZERO)) {
            description = WORKING_PERIOD_DESCRIPTION;
        } else {
            duration = workingSessionController.getCurrentRestDuration();

            if (duration.equals(Duration.ZERO)) {
                sender.sendText(chatId, WORK_WAS_NOT_STARTED_MESSAGE);
                return;
            }

            description = REST_DESCRIPTION;
        }

        var text = description.formatted(DateFormatUtil.roundedFormatDuration(duration));
        sender.sendText(chatId, text, ParseMode.HTML);
    }
}
