package pomodoro_app.repository.sessions.data_base;

import pomodoro_app.bot.model.Period;
import pomodoro_app.bot.model.WorkingSession;
import pomodoro_app.repository.sessions.SessionsDataReader;

import java.time.LocalDate;
import java.util.List;

public class RepositorySessionReader implements SessionsDataReader {
    private static final String GET_SESSIONS_SQL = "SELECT ";


    @Override
    public WorkingSession getWorkingSession(long chatId, LocalDate date) {
        return null;
    }

    @Override
    public List<Period> getWorkingPeriods(long chatId, LocalDate date) {
        return List.of();
    }

    @Override
    public List<WorkingSession> getWorkingSessions(long chatId, LocalDate startDate, LocalDate endDate) {
        return List.of();
    }
}
