package pomodoro_app.bot.services.actions.callbacks;

import org.telegram.telegrambots.meta.api.objects.message.MaybeInaccessibleMessage;
import pomodoro_app.bot.services.chat_commands.ResettingMessageState;
import pomodoro_app.bot.services.sessions.ChatSessionService;

public abstract class ResettingChangingSettingsAction extends ChangeSessionParameterAction {
    protected final ResettingMessageState actionAfterEnd;

    protected ResettingChangingSettingsAction(ChatSessionService sessionsController, ResettingMessageState actionAfterEnd) {
        super(sessionsController);
        this.actionAfterEnd = actionAfterEnd;
    }

    @Override
    public void invoke(MaybeInaccessibleMessage message) {
        var chatId = message.getChatId();
        var messageId = message.getMessageId();
        var settings = sessionsController.getSettings(chatId);

        changeSettings(settings);

        sessionsController.updateSettings(chatId);
        actionAfterEnd.resetState(chatId, messageId);
    }
}
