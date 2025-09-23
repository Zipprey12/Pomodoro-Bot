package pomodoro_app.bot.services.message;

import org.telegram.telegrambots.meta.api.methods.updatingmessages.EditMessageText;
import org.telegram.telegrambots.meta.exceptions.TelegramApiException;
import org.telegram.telegrambots.meta.generics.TelegramClient;

public class MessageEditor {
    public static final String LOGGING_ERROR_MESSAGE_PATTERN = "Нe удалось изменить сообщение: \"%s$1\" в чате %s$2%n";
    private final TelegramClient client;

    public MessageEditor(TelegramClient client) {
        this.client = client;
    }

    public void edit(EditMessageText editMessageText) {
        try {
            client.execute(editMessageText);
        } catch (TelegramApiException e) {
            String messageText = editMessageText.getText();
            String chatId = editMessageText.getChatId();
            System.out.printf(LOGGING_ERROR_MESSAGE_PATTERN, messageText, chatId);
            e.printStackTrace();
        }
    }
}
