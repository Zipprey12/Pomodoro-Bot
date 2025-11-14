package pomodoro_app.bot.services.actions.input;

import org.telegram.telegrambots.meta.api.objects.message.Message;
import pomodoro_app.bot.services.sessions.ChatSessionService;

public abstract class InputProcessingCommand {
    protected final ChatSessionService sessionsController;

    protected InputProcessingCommand(ChatSessionService sessionsController) {
        this.sessionsController = sessionsController;
    }

    public abstract void invoke(Message message);

    protected String validate(String input) {
        return input.trim().toLowerCase();
    }
}
