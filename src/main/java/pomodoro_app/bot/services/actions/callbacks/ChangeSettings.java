package pomodoro_app.bot.services.actions.callbacks;

import org.telegram.telegrambots.meta.api.methods.ParseMode;
import org.telegram.telegrambots.meta.api.methods.updatingmessages.EditMessageText;
import org.telegram.telegrambots.meta.api.objects.message.MaybeInaccessibleMessage;
import org.telegram.telegrambots.meta.api.objects.replykeyboard.InlineKeyboardMarkup;
import pomodoro_app.bot.model.enums.Callbacks;
import pomodoro_app.bot.services.keyboards.InlineButtonInfo;
import pomodoro_app.bot.services.keyboards.KeyboardBuildUtil;
import pomodoro_app.bot.services.message.MessageEditor;

import java.util.List;

public class ChangeSettings implements MaybeInaccessibleMessageAction {
    public static final String NEW_MESSAGE_TEXT = "<b>Выберите параметр для изменения:</b>";
    private final MessageEditor editor;

    public ChangeSettings(MessageEditor editor) {
        this.editor = editor;
    }

    @Override
    public void invoke(MaybeInaccessibleMessage message) {
        var keyboard = createKeyboard();

        EditMessageText editMessage = EditMessageText.builder()
                .chatId(message.getChatId())
                .messageId(message.getMessageId())
                .text(NEW_MESSAGE_TEXT)
                .parseMode(ParseMode.HTML)
                .replyMarkup(keyboard)
                .build();

        editor.edit(editMessage);
    }

    private InlineKeyboardMarkup createKeyboard() {
        return KeyboardBuildUtil.buildInlineKeyboard(
                List.of(new InlineButtonInfo("Время работы",
                                Callbacks.CHANGE_WORKING_TIME.getValue()),
                        new InlineButtonInfo("Время отдыха",
                                Callbacks.CHANGE_REST_TIME.getValue()),
                        new InlineButtonInfo("Уведомления",
                                Callbacks.TOGGLE_REST_TIME_END_NOTIFICATION.getValue()),
                        new InlineButtonInfo("Остановка таймера",
                                Callbacks.TOGGLE_TIMER_AUTOSTOP.getValue()))
                , 2
        );
    }
}
