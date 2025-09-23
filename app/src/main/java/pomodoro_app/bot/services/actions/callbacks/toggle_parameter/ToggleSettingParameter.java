package pomodoro_app.bot.services.actions.callbacks.toggle_parameter;

import org.telegram.telegrambots.meta.api.methods.ParseMode;
import org.telegram.telegrambots.meta.api.methods.updatingmessages.EditMessageText;
import org.telegram.telegrambots.meta.api.objects.message.MaybeInaccessibleMessage;
import pomodoro_app.bot.model.ToggleSettingArgs;
import pomodoro_app.bot.services.message.MessageEditor;
import pomodoro_app.bot.services.actions.callbacks.MaybeInaccessibleMessageAction;
import pomodoro_app.bot.services.keyboards.KeyboardBuildUtil;

public abstract class ToggleSettingParameter implements MaybeInaccessibleMessageAction {
    protected final ToggleSettingArgs args;
    private final MessageEditor editor;

    protected ToggleSettingParameter(ToggleSettingArgs args, MessageEditor editor) {
        this.args = args;
        this.editor = editor;
    }

    @Override
    public void invoke(MaybeInaccessibleMessage message) {
        var keyboard = KeyboardBuildUtil.buildToggleInlineKeyboard(
                args.toggleOption(), args.positiveAnswer(), args.negativeAnswer());

        EditMessageText editMessage = EditMessageText.builder()
                .chatId(message.getChatId())
                .messageId(message.getMessageId())
                .text(args.message())
                .parseMode(ParseMode.HTML)
                .replyMarkup(keyboard)
                .build();

        editor.edit(editMessage);
    }
}
