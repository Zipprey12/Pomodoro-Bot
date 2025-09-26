package pomodoro_app.bot.services.actions.callbacks.toggle_parameter;

import pomodoro_app.bot.model.ToggleSettingArgs;
import pomodoro_app.bot.model.enums.Callbacks;
import pomodoro_app.bot.model.enums.ToggleOption;
import pomodoro_app.bot.services.message.MessageEditor;

public class SelectRestTimeEndNotification extends ToggleSettingParameter {
    private static final String TEXT = "<b>Получать уведомления об истечении времени перерыва?</b>";

    public SelectRestTimeEndNotification(MessageEditor editor) {
        super(initializeArgs(), editor);
    }

    private static ToggleSettingArgs initializeArgs() {
        return new ToggleSettingArgs(
                Callbacks.ON_REST_TIME_END_NOTIFICATION,
                Callbacks.OFF_REST_TIME_END_NOTIFICATION,
                TEXT,
                ToggleOption.YES_NO
        );
    }
}
