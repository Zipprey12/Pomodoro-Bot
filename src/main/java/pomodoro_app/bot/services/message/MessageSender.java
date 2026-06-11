package pomodoro_app.bot.services.message;

import lombok.extern.slf4j.Slf4j;
import org.telegram.telegrambots.meta.api.methods.send.SendMessage;
import org.telegram.telegrambots.meta.api.methods.send.SendPhoto;
import org.telegram.telegrambots.meta.exceptions.TelegramApiException;
import org.telegram.telegrambots.meta.generics.TelegramClient;

@Slf4j
public class MessageSender {

    public static final String SENDING_ERROR_MESSAGE = "Нe удалось отправить сообщение: \"{}\" в чат {}";

    private final TelegramClient client;

    public MessageSender(TelegramClient client) {
        this.client = client;
    }

    public void sendText(long chatId, String text) {
        SendMessage sendMessage = SendMessage.builder()
                .chatId(chatId)
                .text(text)
                .build();
        send(sendMessage);
    }

    public void sendText(long chatId, String text, String parseMode) {
        SendMessage sendMessage = SendMessage.builder()
                .chatId(chatId)
                .text(text)
                .parseMode(parseMode)
                .build();
        send(sendMessage);
    }

    public void send(SendMessage sendMessage) {
        try {
            client.execute(sendMessage);
        } catch (TelegramApiException e) {
            String text = sendMessage.getText();
            String chatId = sendMessage.getChatId();
            log.error(SENDING_ERROR_MESSAGE, text, chatId, e);
        }
    }

    public void send(SendPhoto sendPhoto) {
        try {
            client.execute(sendPhoto);
        } catch (TelegramApiException e) {
            String text = sendPhoto.getCaption();
            String chatId = sendPhoto.getChatId();
            log.error(SENDING_ERROR_MESSAGE, text, chatId, e);
        }
    }
}
