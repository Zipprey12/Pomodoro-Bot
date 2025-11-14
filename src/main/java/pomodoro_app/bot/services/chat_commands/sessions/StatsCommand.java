package pomodoro_app.bot.services.chat_commands.sessions;

import org.telegram.telegrambots.meta.api.methods.send.SendMessage;
import org.telegram.telegrambots.meta.api.objects.Update;
import pomodoro_app.bot.services.actions.stats.StatsMessageGenerator;
import pomodoro_app.bot.services.message.MessageSender;
import pomodoro_app.bot.services.sessions.ChatSessionService;
import pomodoro_app.bot.services.sessions.WorkingSessionsService;

public class StatsCommand extends WorkingWithSessionCommand {

    public static final String DESCRIPTION = "просмотр статистики";

    public StatsCommand(MessageSender sender, ChatSessionService controller) {
        super(sender, controller);
    }

    @Override
    public String getKey() {
        return "/stats";
    }

    @Override
    public String getDescription() {
        return DESCRIPTION;
    }

    @Override
    public void execute(Update update) {
        WorkingSessionsService controller = getWorkingSessionController(update);
        var session = controller.getCurrentWorkingSession();
        long chatId = update.getMessage().getChatId();

        SendMessage sendMessage = StatsMessageGenerator.generateSendMessage(session, chatId);
        sender.send(sendMessage);
    }
}
