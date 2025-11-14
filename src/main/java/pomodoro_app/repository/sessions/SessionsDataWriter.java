package pomodoro_app.repository.sessions;

import pomodoro_app.bot.model.Period;

public interface SessionsDataWriter {
    void write(long chatId, Period period);
}
