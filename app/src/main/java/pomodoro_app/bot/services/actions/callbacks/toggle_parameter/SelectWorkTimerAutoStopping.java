package pomodoro_app.bot.services.actions.callbacks.toggle_parameter;

import pomodoro_app.bot.model.ToggleSettingArgs;
import pomodoro_app.bot.model.enums.Callbacks;
import pomodoro_app.bot.model.enums.ToggleOption;
import pomodoro_app.bot.services.message.MessageEditor;

public class SelectWorkTimerAutoStopping extends ToggleSettingParameter {
    private static final String TEXT = "<b>⏳ Использовать функцию автоматического завершения сессии?</b>";

    public SelectWorkTimerAutoStopping(MessageEditor editor) {
        super(initializeArgs(), editor);
    }

    private static ToggleSettingArgs initializeArgs() {
        return new ToggleSettingArgs(
                Callbacks.ON_TIMER_AUTO_STOP,
                Callbacks.OFF_TIMER_AUTO_STOP,
                TEXT,
                ToggleOption.YES_NO
        );
    }
}
