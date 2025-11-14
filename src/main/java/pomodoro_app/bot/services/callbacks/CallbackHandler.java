package pomodoro_app.bot.services.callbacks;

import org.telegram.telegrambots.meta.api.objects.Update;
import org.telegram.telegrambots.meta.generics.TelegramClient;
import pomodoro_app.bot.model.enums.Callbacks;
import pomodoro_app.bot.services.actions.callbacks.MaybeInaccessibleMessageAction;

import java.util.HashMap;
import java.util.Map;

public abstract class CallbackHandler {
    protected final Map<String, MaybeInaccessibleMessageAction> actions = new HashMap<>();
    protected final TelegramClient client;

    CallbackHandler(TelegramClient client, Map<Callbacks, MaybeInaccessibleMessageAction> actions) {
        this.client = client;
        for (var pair : actions.entrySet()) {
            this.actions.put(pair.getKey().getValue(), pair.getValue());
        }
    }

    public abstract void execute(Update update);
}
