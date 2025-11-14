package pomodoro_app.bot.services.operations;

import pomodoro_app.bot.model.ChatSession;

public abstract class ChatInputOperation {
    protected final ChatSession session;

    protected ChatInputOperation(ChatSession session) {
        this.session = session;
    }

    public abstract void execute(String input);
}
