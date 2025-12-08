package pomodoro_app.bot.services.actions.callbacks;

import pomodoro_app.bot.model.settings.SessionSettings;
import pomodoro_app.bot.model.enums.SettingTypes;
import pomodoro_app.bot.services.chat_commands.ResettingMessageState;
import pomodoro_app.bot.services.sessions.ChatSessionService;

public class ChangeRestTimeEndNotification extends ResettingChangingSettingsAction {
    private final boolean state;

    public ChangeRestTimeEndNotification(ChatSessionService sessionsController, ResettingMessageState actionAfterEnd, boolean state) {
        super(sessionsController, actionAfterEnd);
        this.state = state;
    }

    @Override
    protected void changeSettings(SessionSettings settings) {
        settings.setSettingValue(SettingTypes.REST_END_NOTIFICATION, state);
    }
}
