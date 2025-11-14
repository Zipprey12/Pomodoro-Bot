package pomodoro_app.bot.services.actions.callbacks;

import org.telegram.telegrambots.meta.api.objects.message.MaybeInaccessibleMessage;
import pomodoro_app.bot.model.SessionSettings;
import pomodoro_app.bot.services.sessions.ChatSessionService;

public abstract class ChangeSessionParameterAction implements MaybeInaccessibleMessageAction {
    protected final ChatSessionService sessionsController;

    protected ChangeSessionParameterAction(ChatSessionService sessionsController) {
        this.sessionsController = sessionsController;
    }

    @Override
    public void invoke(MaybeInaccessibleMessage message) {
        var chatId = message.getChatId();
        var settings = sessionsController.getSettings(chatId);

        changeSettings(settings);

        sessionsController.updateSettings(chatId);
    }

    protected abstract void changeSettings(SessionSettings settings);
}
