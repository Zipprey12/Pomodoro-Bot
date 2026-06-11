package pomodoro_app.bot.services.actions.callbacks;

import org.telegram.telegrambots.meta.api.methods.ParseMode;
import org.telegram.telegrambots.meta.api.objects.message.MaybeInaccessibleMessage;
import pomodoro_app.bot.model.ChatSession;
import pomodoro_app.bot.services.actions.input.InputProcessingCommand;
import pomodoro_app.bot.services.message.MessageSender;
import pomodoro_app.bot.services.sessions.ChatSessionService;

public class SuggestInput implements MaybeInaccessibleMessageAction {
    private final String message;
    private final InputProcessingCommand interceptor;
    private final MessageSender sender;
    private final ChatSessionService sessionsController;

    public SuggestInput(String message, InputProcessingCommand command,
                        MessageSender sender, ChatSessionService sessionsController) {
        this.message = message;
        this.interceptor = command;
        this.sender = sender;
        this.sessionsController = sessionsController;
    }

    @Override
    public void invoke(MaybeInaccessibleMessage message) {
        long chatId = message.getChatId();
        ChatSession session = sessionsController.getOrCreateSession(chatId);
        if (session == null) {
            session = sessionsController.createNewSession(chatId);
        }
        session.setInputInterceptor(interceptor);
        sender.sendText(chatId, this.message, ParseMode.HTML);
    }
}
