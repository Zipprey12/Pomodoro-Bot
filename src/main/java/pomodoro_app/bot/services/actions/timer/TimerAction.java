package pomodoro_app.bot.services.actions.timer;

import pomodoro_app.bot.model.enums.TimerActionType;
import pomodoro_app.bot.services.timer.Timer;

public interface TimerAction {

    default TimerActionType getType() {
        return TimerActionType.UNKNOWN;
    }

    default String getKey() {
        return getType().getValue();
    }

    void invoke(long chatId, Timer timer);
}
