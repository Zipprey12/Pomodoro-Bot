package pomodoro_app.repository.sessions;

import pomodoro_app.bot.model.Period;
import pomodoro_app.bot.model.WorkingSession;

import java.time.LocalDate;
import java.util.List;

public interface SessionsDataReader {
    WorkingSession getWorkingSession(long chatId, LocalDate date);

    List<Period> getWorkingPeriods(long chatId, LocalDate date);

    List<WorkingSession> getWorkingSessions(long chatId, LocalDate startDate, LocalDate endDate);
}
