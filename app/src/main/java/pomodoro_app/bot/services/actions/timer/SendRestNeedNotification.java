package pomodoro_app.bot.services.actions.timer;

import org.telegram.telegrambots.meta.api.methods.ParseMode;
import org.telegram.telegrambots.meta.api.methods.send.SendMessage;
import pomodoro_app.bot.model.enums.TimerActionType;
import pomodoro_app.bot.services.message.MessageSender;
import pomodoro_app.bot.services.timer.Timer;
import pomodoro_app.utils.DateFormatUtil;

import java.time.Duration;
import java.time.LocalDateTime;
import java.util.List;
import java.util.Random;

public class SendRestNeedNotification extends TimerNotification {
    public static final TimerActionType TYPE = TimerActionType.SEND_REST_NEED_NOTIFICATION;

    private static final String MESSAGE_FOOTER_PATTERN = "\n<b>Прошло: %s</b>";

    private static final List<String> MESSAGES = List.of(
            """
                    <b>🚴 Время отдохнуть!</b>
                    
                    <i>Сделайте паузу для восстановления сил.</i>
                    """,
            """
                    <b>🧘‍♀️ Перерыв!</b>
                    
                    <u>Что сделать:</u>
                    • Встаньте и разомнитесь
                    • Посмотрите вдаль
                    • Выпейте воды
                    """,
            """
                    <b>☕ Время передохнуть!</b>
                    
                    <i>Позаботьтесь о себе.</i>
                    """,
            """
                    <b>🌿 Отдых!</b>
                    
                    <i>Наберитесь сил для новых свершений.</i>
                    """,
            """
                    <b>🌤 Перерыв!</b>
                    
                    <u>Рекомендации:</u>
                    • Прогуляйтесь
                    • Сделайте гимнастику для глаз
                    • Перекусите
                    """
    );
    public static final String NAME = "WorkEndNotification";

    private final Random random = new Random();

    public SendRestNeedNotification(MessageSender sender) {
        super(sender);
    }

    @Override
    public TimerActionType getType() {
        return TYPE;
    }

    @Override
    public void invoke(long chatId, Timer timer) {
        var start = timer.getLastWorkingPeriod().getStartTime();
        var duration = Duration.between(start, LocalDateTime.now());
        var outPutDuration = DateFormatUtil.roundedFormatDuration(duration);
        var footer = MESSAGE_FOOTER_PATTERN.formatted(outPutDuration);

        var messageText = MESSAGES.get(random.nextInt(MESSAGES.size())) + footer;
        SendMessage message = SendMessage.builder()
                .text(messageText)
                .parseMode(ParseMode.HTML)
                .chatId(chatId)
                .build();
        sender.send(message);
    }
}
