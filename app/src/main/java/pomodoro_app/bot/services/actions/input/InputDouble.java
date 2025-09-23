package pomodoro_app.bot.services.actions.input;

import org.telegram.telegrambots.meta.api.objects.message.Message;
import pomodoro_app.bot.services.sessions.ChatSessionService;
import pomodoro_app.utils.Parser;

public abstract class InputDouble extends InputProcessingCommand {
    protected InputDouble(ChatSessionService sessionsController) {
        super(sessionsController);
    }

    @Override
    public void invoke(Message message) {
        var text = message.getText();
        if (text == null) {
            processInvalidValue(message);
            return;
        }
        text = validate(text);

        var inputOptional = Parser.parseDouble(text);
        if (inputOptional.isEmpty()) {
            processInvalidValue(message);
            return;
        }
        double value = inputOptional.get();
        if (isCorrect(value)) {
            processCorrectValue(message, value);
        } else processInvalidValue(message);
    }

    protected abstract boolean isCorrect(double value);

    protected abstract void processInvalidValue(Message message);

    protected abstract void processCorrectValue(Message message, double duration);
}
