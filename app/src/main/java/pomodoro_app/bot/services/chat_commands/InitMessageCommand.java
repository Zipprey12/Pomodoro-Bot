package pomodoro_app.bot.services.chat_commands;

import org.telegram.telegrambots.meta.api.methods.ParseMode;
import org.telegram.telegrambots.meta.api.methods.send.SendMessage;
import org.telegram.telegrambots.meta.api.objects.Update;
import org.telegram.telegrambots.meta.api.objects.replykeyboard.ReplyKeyboard;
import pomodoro_app.bot.services.keyboards.KeyboardBuildUtil;
import pomodoro_app.bot.services.message.MessageSender;

import java.util.List;

public class InitMessageCommand extends ChatCommand {
    public static final String INIT_MESSAGE_HEADER =
            """
                    <b>Привет!</b> Я твой персональный помощник в борьбе с прокрастинацией 🧠
                    
                    
                    <b>Что я умею:</b>
                    
                    <b>•  Отслеживаю</b> время работы и перерывов
                    <b>•  Помогаю</b> эффективно распределять нагрузку
                    <b>•  Напоминаю</b> о необходимости отдохнуть
                    <b>•  Мотивирую</b> вернуться к работе
                    
                    
                    <b>Как это работает?</b>
                    
                    Просто используй специальные команды, и я помогу тебе:
                    •  Организовать рабочий процесс
                    •  Соблюдать баланс работы и отдыха
                    •  Достигать поставленных целей
                    
                    <b>Готов начать работу</b> прямо сейчас? 🚀
                    
                    Выбери команду, и мы приступим к продуктивному дню! 🕒""";
    public static final int COLUMNS_COUNT = 2;
    public static final String DESCRIPTION = "вывод информации о приложении";

    private final String initMessage;
    private final ReplyKeyboard replyKeyboard;

    public InitMessageCommand(List<ChatCommand> commands, MessageSender sender) {
        super(sender);
        initMessage = createInitMessage(commands);
        replyKeyboard = KeyboardBuildUtil.buildReplyKeyboard(commands, COLUMNS_COUNT, false);
    }

    @Override
    public String getKey() {
        return "/help";
    }

    @Override
    public String getDescription() {
        return DESCRIPTION;
    }

    @Override
    public void execute(Update update) {
        var message = update.getMessage();

        SendMessage sendMessage = SendMessage.builder()
                .text(initMessage)
                .chatId(message.getChatId())
                .replyMarkup(replyKeyboard)
                .parseMode(ParseMode.HTML)
                .build();

        sender.send(sendMessage);
    }

    private String createInitMessage(List<ChatCommand> commands) {
        StringBuilder builder = new StringBuilder();
        builder.append(INIT_MESSAGE_HEADER);
        builder.append("\n");
        for (var command : commands) {
            builder.append(command.getKey());
            builder.append(" - ");
            builder.append(command.getDescription());
            builder.append("\n");
        }
        return builder.toString();
    }
}
