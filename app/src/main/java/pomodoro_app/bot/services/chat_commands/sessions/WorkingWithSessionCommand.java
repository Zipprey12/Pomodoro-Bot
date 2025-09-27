package pomodoro_app.bot.services.chat_commands.sessions;

import org.telegram.telegrambots.meta.api.objects.Update;
import pomodoro_app.bot.model.ChatSession;
import pomodoro_app.bot.services.chat_commands.ChatCommand;
import pomodoro_app.bot.services.message.MessageSender;
import pomodoro_app.bot.services.sessions.ChatSessionService;
import pomodoro_app.bot.services.sessions.WorkingSessionsService;

public abstract class WorkingWithSessionCommand extends ChatCommand {
    protected final ChatSessionService sessionService;

    WorkingWithSessionCommand(MessageSender sender, ChatSessionService sessionService) {
        super(sender);
        this.sessionService = sessionService;
    }

    protected ChatSession getChatSession(Update update) {
        var chatId = update.getMessage().getChatId();
        var session = sessionService.getSession(chatId);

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
