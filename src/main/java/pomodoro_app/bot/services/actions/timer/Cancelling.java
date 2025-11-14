package pomodoro_app.bot.services.actions.timer;

public interface Cancelling {
    String getKey();

    void cancel();
}
