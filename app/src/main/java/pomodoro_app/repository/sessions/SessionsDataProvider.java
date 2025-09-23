package pomodoro_app.repository.sessions;

import pomodoro_app.bot.model.Period;

import java.time.LocalDate;
import java.util.List;

public class SessionsDataProvider {
    private final SessionsDataReader reader;
    private final SessionsDataWriter writer;

    public SessionsDataProvider(SessionsDataReader reader, SessionsDataWriter writer) {
        this.reader = reader;
        this.writer = writer;
    }

    public void write(long chatId, Period period) {
        writer.write(chatId, period);
    }

    public List<Period> getWorkingPeriods(long chatId, LocalDate date) {
        return reader.getWorkingPeriods(chatId, date);
    }
}
