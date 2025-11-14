package pomodoro_app.bot.services.actions.timer;

import pomodoro_app.bot.model.enums.TimerActionType;
import pomodoro_app.bot.services.message.MessageSender;
import pomodoro_app.bot.services.timer.Timer;

public class SendRestStartedNotification extends TimerNotification {
    public static final TimerActionType TYPE = TimerActionType.SEND_REST_STARTED_NOTIFICATION;

    private static final String MESSAGE = "Рабочая сессия автоматически завершена. Сделайте перерыв!";

    public SendRestStartedNotification(MessageSender sender) {
        super(sender);
    }

    @Override
    public TimerActionType getType() {
        return TYPE;
    }

    @Override
    public void invoke(long chatId, Timer timer) {
        System.out.println(TYPE);
        sender.sendText(chatId, MESSAGE);
    }
}
