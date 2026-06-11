package pomodoro_app.bot.services.actions.timer;

import org.telegram.telegrambots.meta.api.methods.ParseMode;
import org.telegram.telegrambots.meta.api.methods.send.SendPhoto;
import pomodoro_app.bot.model.enums.EventExecutionTime;
import pomodoro_app.bot.model.enums.TimerActionType;
import pomodoro_app.bot.services.message.MessageSender;
import pomodoro_app.bot.services.timer.SessionTimerEventsHandler;
import pomodoro_app.bot.services.timer.Timer;
import pomodoro_app.repository.images.ImagesProvider;

import java.time.Duration;
import java.util.List;
import java.util.Random;

public class SendRestTimeEndNotification extends TimerNotification implements Cancelling {
    public static final TimerActionType TYPE = TimerActionType.SEND_REST_TIME_END_NOTIFICATION;
    private static final List<String> MESSAGES = List.of(
            """
                    ⏰ <b>Время вернуться к работе!</b>
                    💪 <i>Вы отлично справляетесь!</i>
                    """,
            """
                    🎯 <b>Пора продолжить!</b>
                    
                    <i>Каждый шаг приближает вас к цели.
                    Вперёд к новым достижениям!</i>
                    """,
            """
                    ☀️ <b>Время снова за работу!</b>
                    
                    <i>У вас всё получится!
                    Держите курс!</i>
                    """,
            """
                    🔄 <b>Возвращаемся к задачам!</b>
                    
                    <i>Сосредоточьтесь и дайте максимум!</i>
                    """,
            """
                    🚀 <b>Приступаем!</b>
                    
                    <i>Вы на верном пути!</i>
                    """
    );

    private final ImagesProvider imagesProvider;
    private final Random random = new Random();
    private Duration delay;

    private Timer restTimer;

    public SendRestTimeEndNotification(MessageSender sender, ImagesProvider imagesProvider, Duration delay) {
        super(sender);
        this.imagesProvider = imagesProvider;
        this.delay = delay;
    }

    @Override
    public TimerActionType getType() {
        return TYPE;
    }

    @SuppressWarnings("java:S1185")
    @Override
    public String getKey() {
        return super.getKey();
    }

    public void setRestDuration(Duration duration) {
        delay = duration;
        if (restTimer != null) {
            restTimer.setDelay(duration);
        }
    }

    @Override
    public void invoke(long chatId, Timer timer) {
        var restEventHandler = new SessionTimerEventsHandler();
        restEventHandler.setChatId(chatId);
        restTimer = new Timer(restEventHandler, delay);
        restEventHandler.addAction(EventExecutionTime.END,
                (id, t) -> {
                    var message = generateMessage(chatId);
                    sender.send(message);
                }
        );
        restTimer.start();
    }

    public void cancel() {
        if (restTimer != null) {
            restTimer.cancel();
        }
    }

    private SendPhoto generateMessage(long chatId) {
        var messageText = MESSAGES.get(random.nextInt(MESSAGES.size()));

        return SendPhoto.builder()
                .caption(messageText)
                .parseMode(ParseMode.HTML)
                .chatId(chatId)
                .photo(imagesProvider.getNextImage())
                .build();
    }
}
