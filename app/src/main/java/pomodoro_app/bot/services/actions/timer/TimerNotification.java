package pomodoro_app.bot.services.actions.timer;

import pomodoro_app.bot.services.message.MessageSender;

public abstract class TimerNotification implements TimerAction {
    protected final MessageSender sender;

    protected TimerNotification(MessageSender sender) {
        this.sender = sender;
    }
}
