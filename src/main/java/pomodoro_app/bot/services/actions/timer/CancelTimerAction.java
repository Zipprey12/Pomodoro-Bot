package pomodoro_app.bot.services.actions.timer;

import pomodoro_app.bot.services.timer.Timer;

public class CancelTimerAction implements TimerAction {
    private final Cancelling action;
    private final String key;

    public CancelTimerAction(Cancelling action) {
        this.action = action;
        this.key = createKey(action.getKey());
    }

    public static String createKey(String actionKey) {
        return actionKey + "Canceling";
    }

    @Override
    public String getKey() {
        return key;
    }

    @Override
    public void invoke(long chatId, Timer timer) {
        action.cancel();
    }
}
