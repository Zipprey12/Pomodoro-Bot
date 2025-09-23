package pomodoro_app.bot.services.actions.timer;

import pomodoro_app.bot.model.enums.TimerActionType;
import pomodoro_app.bot.services.timer.Timer;

import static pomodoro_app.bot.model.enums.TimerActionType.STOP_TIMER;

public class StopTimer implements TimerAction {
    public static final TimerActionType TYPE = STOP_TIMER;

    @Override
    public void invoke(long chatId, Timer timer) {
        timer.stop();
    }

    @Override
    public TimerActionType getType() {
        return TYPE;
    }
}
