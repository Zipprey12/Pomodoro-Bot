package pomodoro_app.bot.services.keyboards;

import org.telegram.telegrambots.meta.api.objects.replykeyboard.InlineKeyboardMarkup;
import org.telegram.telegrambots.meta.api.objects.replykeyboard.ReplyKeyboard;
import org.telegram.telegrambots.meta.api.objects.replykeyboard.ReplyKeyboardMarkup;
import org.telegram.telegrambots.meta.api.objects.replykeyboard.buttons.InlineKeyboardButton;
import org.telegram.telegrambots.meta.api.objects.replykeyboard.buttons.InlineKeyboardRow;
import org.telegram.telegrambots.meta.api.objects.replykeyboard.buttons.KeyboardButton;
import org.telegram.telegrambots.meta.api.objects.replykeyboard.buttons.KeyboardRow;
import pomodoro_app.bot.model.enums.Callbacks;
import pomodoro_app.bot.model.enums.ToggleOption;
import pomodoro_app.bot.services.chat_commands.ChatCommand;

import java.util.ArrayList;
import java.util.List;

public class KeyboardBuildUtil {
    private KeyboardBuildUtil() {
    }

    public static ReplyKeyboard buildReplyKeyboard(List<ChatCommand> commands,
                                                   int columnsCount,
                                                   boolean isOneTime) {
        List<KeyboardRow> keyboardRows = new ArrayList<>();

        int index = 0;
        while (index < commands.size()) {
            KeyboardRow row = new KeyboardRow();
            for (int i = 0; i < columnsCount && index < commands.size(); i++) {
                var command = commands.get(index++);
                row.add(new KeyboardButton(command.getKey()));
            }
            keyboardRows.add(row);
        }

        return ReplyKeyboardMarkup.builder()
                .keyboard(keyboardRows)
                .resizeKeyboard(true)
                .oneTimeKeyboard(isOneTime)
                .build();
    }

    public static InlineKeyboardMarkup buildInlineKeyboard(InlineButtonInfo info) {
        List<InlineKeyboardRow> keyboardRows = new ArrayList<>();
        var row = new InlineKeyboardRow();
        keyboardRows.add(row);
        row.add(createInlineButton(info));
        return new InlineKeyboardMarkup(keyboardRows);
    }

    public static InlineKeyboardMarkup buildInlineKeyboard(List<InlineButtonInfo> buttonsInfo, int columnCount) {
        List<InlineKeyboardRow> keyboardRows = new ArrayList<>();

        int index = 0;
        var rowIndex = -1;
        for (var info : buttonsInfo) {
            if (index % columnCount == 0) {
                keyboardRows.add(new InlineKeyboardRow());
                rowIndex++;
            }
            var button = createInlineButton(info);
            keyboardRows.get(rowIndex).add(button);
            index++;
        }
        return new InlineKeyboardMarkup(keyboardRows);
    }

    public static InlineKeyboardMarkup buildToggleInlineKeyboard(ToggleOption toggleOption,
                                                                 Callbacks positive, Callbacks negative) {
        List<InlineKeyboardRow> keyboardRows = new ArrayList<>();
        var row = new InlineKeyboardRow();
        keyboardRows.add(row);

        var onButton = new InlineKeyboardButton(toggleOption.getPositive());
        var offButton = new InlineKeyboardButton(toggleOption.getNegative());
        onButton.setCallbackData(positive.getValue());
        offButton.setCallbackData(negative.getValue());

        row.add(onButton);
        row.add(offButton);
        return new InlineKeyboardMarkup(keyboardRows);
    }

    private static InlineKeyboardButton createInlineButton(InlineButtonInfo info) {
        var button = new InlineKeyboardButton(info.text());
        button.setCallbackData(info.callback());
        return button;
    }
}
