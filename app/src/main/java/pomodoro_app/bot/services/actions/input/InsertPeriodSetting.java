package pomodoro_app.bot.services.actions.input;

import org.telegram.telegrambots.meta.api.methods.ParseMode;
import org.telegram.telegrambots.meta.api.objects.message.Message;
import pomodoro_app.bot.model.SessionSettings;
import pomodoro_app.bot.services.message.MessageSender;
import pomodoro_app.bot.services.sessions.ChatSessionService;
import pomodoro_app.utils.TimeUtil;

import java.time.Duration;
import java.time.temporal.ChronoUnit;


public abstract class InsertPeriodSetting extends InputDouble {
    protected static final ChronoUnit TIME_UNIT = ChronoUnit.MINUTES;
    protected static final Duration MAX_DURATION = Duration.of(1, ChronoUnit.DAYS);
    protected static final String DEFAULT_INCORRECT_INPUT_MESSAGE =
            """
                    <b>🔍</b> Похоже, значение не соответствует ожидаемому формату.
                    Проверьте, пожалуйста, и отправьте данные ещё раз.
                    """;

    private final MessageSender sender;

    protected InsertPeriodSetting(ChatSessionService sessionsController, MessageSender sender) {
        super(sessionsController);
        this.sender = sender;
    }

    protected abstract String getSuccessMessage();

    protected abstract void updateSettings(SessionSettings settings, Duration duration);

    @Override
    protected boolean isCorrect(double value) {
        var duration = TimeUtil.createDuration(value, TIME_UNIT);
        return value >= 0 &&
                duration.compareTo(MAX_DURATION) < 0;
    }

    protected String getIncorrectInputMessage() {
        return DEFAULT_INCORRECT_INPUT_MESSAGE;
    }

    @Override
    protected void processInvalidValue(Message message) {
        var chatId = message.getChatId();
        sender.sendText(chatId, getIncorrectInputMessage(), ParseMode.HTML);
        resetInterceptor(chatId);
    }

    @Override
    protected void processCorrectValue(Message message, double units) {
        var duration = TimeUtil.createDuration(units, TIME_UNIT);
        var chatId = message.getChatId();
        var settings = sessionsController.getSettings(chatId);

        resetInterceptor(chatId);
        updateSettings(settings, duration);
        sessionsController.updateSettings(chatId);

        sender.sendText(chatId, getSuccessMessage(), ParseMode.HTML);
    }

    private void resetInterceptor(long chatId) {
        var session = sessionsController.getSession(chatId);
        session.resetInputInterceptor();
    }
}
