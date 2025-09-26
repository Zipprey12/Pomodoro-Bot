package pomodoro_app.bot.services.callbacks;

import org.telegram.telegrambots.meta.api.methods.AnswerCallbackQuery;
import org.telegram.telegrambots.meta.api.objects.Update;
import org.telegram.telegrambots.meta.exceptions.TelegramApiException;
import org.telegram.telegrambots.meta.generics.TelegramClient;
import pomodoro_app.bot.model.enums.Callbacks;
import pomodoro_app.bot.services.actions.callbacks.MaybeInaccessibleMessageAction;

import java.util.Map;

public class DefaultCallbackHandler extends CallbackHandler {
    public DefaultCallbackHandler(TelegramClient client, Map<Callbacks, MaybeInaccessibleMessageAction> actions) {
        super(client, actions);
    }

    @Override
    public void execute(Update update) {
        if (!update.hasCallbackQuery()) {
            throw new IllegalArgumentException("Update не содержит callback");
        }
        var callback = update.getCallbackQuery();

        var action = actions.get(callback.getData());
        action.invoke(callback.getMessage());
        try {
            client.execute(new AnswerCallbackQuery(callback.getId()));
        } catch (TelegramApiException e) {
            System.out.println("Ошибка обработки ответа серверу");
            e.printStackTrace();
        }
    }
}
