package pomodoro_app.bot.services.actions.input;

import pomodoro_app.bot.model.settings.SessionSettings;
import pomodoro_app.bot.model.enums.SettingTypes;
import pomodoro_app.bot.services.message.MessageSender;
import pomodoro_app.bot.services.sessions.ChatSessionService;

import java.time.Duration;

public class InputWorkingTime extends InsertPeriodSetting {
    public static final String SUCCESS_MESSAGE = "<b>✅ Время работы успешно изменено!</b>";

    public InputWorkingTime(ChatSessionService sessionsController, MessageSender sender) {
        super(sessionsController, sender);
    }

    @Override
    protected String getSuccessMessage() {
        return SUCCESS_MESSAGE;
    }

    @Override
    protected void updateSettings(SessionSettings settings, Duration duration) {
        settings.setSettingValue(SettingTypes.WORKING_DURATION, duration);
    }
}
