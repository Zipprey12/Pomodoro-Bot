package pomodoro_app.bot;

import org.telegram.telegrambots.longpolling.util.LongPollingSingleThreadUpdateConsumer;
import org.telegram.telegrambots.meta.api.objects.Update;
import pomodoro_app.bot.load.BotLoader;
import pomodoro_app.bot.services.callbacks.CallbackHandler;
import pomodoro_app.bot.services.navigator.Navigator;
import pomodoro_app.bot.services.sessions.ChatSessionService;

public class PomodoroBot implements LongPollingSingleThreadUpdateConsumer {
    private final Navigator navigator;
    private final CallbackHandler callbackHandler;
    private final ChatSessionService sessionsController;

    public PomodoroBot(BotLoader loader) {
        this.navigator = loader.getNavigator();
        this.callbackHandler = loader.getCallbackHandler();
        this.sessionsController = loader.getSessionService();
    }

    @Override
    public void consume(Update update) {
        if (update.hasCallbackQuery()) {
            callbackHandler.execute(update);
            return;
        }
        if (!update.hasMessage()) {
            return;
        }
        if (handleInputInterception(update)) {
            return;
        }
        navigator.executeCommand(update);
    }

    private boolean handleInputInterception(Update update) {
        var message = update.getMessage();
        var chatId = message.getChatId();
        var session = sessionsController.getOrCreateSession(chatId);
        if (session == null || !session.hasInputInterceptor()) {
            return false;
        }
        var interceptor = session.getInputInterceptor();
        interceptor.invoke(message);
        return true;
    }
}
