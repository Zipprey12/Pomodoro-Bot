package pomodoro_app.bot.services.actions.callbacks;

import org.telegram.telegrambots.meta.api.objects.message.MaybeInaccessibleMessage;

public interface MaybeInaccessibleMessageAction {
    void invoke(MaybeInaccessibleMessage message);
}
