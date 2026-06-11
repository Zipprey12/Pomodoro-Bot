package pomodoro_app.bot.services.commands.sessions;

import org.telegram.telegrambots.meta.api.objects.Update;
import pomodoro_app.bot.model.ChatSession;
import pomodoro_app.bot.services.commands.ChatCommand;
import pomodoro_app.bot.services.message.MessageSender;
import pomodoro_app.bot.services.sessions.ChatSessionService;
import pomodoro_app.bot.services.sessions.WorkingSessionsService;

public abstract class AbstractSessionCommand extends ChatCommand {
    protected final ChatSessionService sessionService;

    AbstractSessionCommand(MessageSender sender, ChatSessionService sessionService) {
        super(sender);
        this.sessionService = sessionService;
    }

    protected ChatSession getChatSession(Update update) {
        var chatId = update.getMessage().getChatId();
        var session = sessionService.getOrCreateSession(chatId);

        if (session == null) {
            session = sessionService.createNewSession(chatId);
        }
        return session;
    }

    protected WorkingSessionsService getWorkingSessionController(Update update) {
        var chatSession = getChatSession(update);
        return chatSession.getWorkingSessionsService();
    }
}
