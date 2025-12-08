package pomodoro_app.bot.services.chat_commands.sessions;

import org.telegram.telegrambots.meta.api.methods.ParseMode;
import org.telegram.telegrambots.meta.api.methods.send.SendMessage;
import org.telegram.telegrambots.meta.api.methods.updatingmessages.EditMessageText;
import org.telegram.telegrambots.meta.api.objects.Update;
import org.telegram.telegrambots.meta.api.objects.replykeyboard.InlineKeyboardMarkup;
import pomodoro_app.bot.model.settings.SessionSettings;
import pomodoro_app.bot.model.enums.Callbacks;
import pomodoro_app.bot.model.enums.SettingTypes;
import pomodoro_app.bot.services.chat_commands.ResettingMessageState;
import pomodoro_app.bot.services.keyboards.InlineButtonInfo;
import pomodoro_app.bot.services.keyboards.KeyboardBuildUtil;
import pomodoro_app.bot.services.message.MessageEditor;
import pomodoro_app.bot.services.message.MessageSender;
import pomodoro_app.bot.services.sessions.ChatSessionService;
import pomodoro_app.utils.DateFormatUtil;

public class SettingsCommand extends WorkingWithSessionCommand implements ResettingMessageState {
    public static final String ON_TEXT = "вкл.";
    public static final String OFF_TEXT = "выкл.";
    public static final String DESCRIPTION = "настройки";
    private static final String MESSAGE_PATTERN =
            """
                    <b>Текущие настройки: </b>
                    
                    <b>⏱️  Рабочее время:</b> %s
                    <b>☕  Время отдыха:</b> %s
                    <b>🛑  Автостоп таймера:</b> %s
                    <b>🔔  Уведомление о завершении перерыва:</b> %s
                    """;
    private final MessageEditor editor;

    public SettingsCommand(MessageSender sender, MessageEditor editor, ChatSessionService service) {
        super(sender, service);
        this.editor = editor;
    }

    @Override
    public String getKey() {
        return "/settings";
    }

    @Override
    public String getDescription() {
        return DESCRIPTION;
    }

    @Override
    public void execute(Update update) {
        long chatId = update.getMessage().getChatId();

        SessionSettings settings = sessionService.getSettings(chatId);
        var keyboard = createKeyboard();
        var text = createMessage(settings);

        SendMessage sendMessage = SendMessage.builder()
                .text(text)
                .chatId(chatId)
                .replyMarkup(keyboard)
                .parseMode(ParseMode.HTML)
                .build();

        sender.send(sendMessage);
    }

    @Override
    public void resetState(long chatId, int messageId) {
        SessionSettings settings = sessionService.getSettings(chatId);
        var text = createMessage(settings);
        var keyboard = createKeyboard();

        EditMessageText editMessageText = EditMessageText.builder()
                .text(text)
                .chatId(chatId)
                .replyMarkup(keyboard)
                .parseMode(ParseMode.HTML)
                .messageId(messageId)
                .build();

        editor.edit(editMessageText);
    }

    private String createMessage(SessionSettings settings) {
        var workingTimeString = DateFormatUtil.formatDuration(settings.getValue(SettingTypes.WORKING_DURATION));
        var restTimeString = DateFormatUtil.formatDuration(settings.getValue(SettingTypes.REST_DURATION));
        boolean isStopWhenWorkEnd = settings.getValue(SettingTypes.AUTO_STOP_WORK);
        boolean isNotifyRestEnd = settings.getValue(SettingTypes.REST_END_NOTIFICATION);
        return MESSAGE_PATTERN.formatted(
                workingTimeString,
                restTimeString,
                isStopWhenWorkEnd ? ON_TEXT : OFF_TEXT,
                isNotifyRestEnd ? ON_TEXT : OFF_TEXT
        );
    }

    private InlineKeyboardMarkup createKeyboard() {
        return KeyboardBuildUtil.buildInlineKeyboard(
                new InlineButtonInfo("Изменить", Callbacks.CHANGE_SETTINGS.getValue()));
    }
}
