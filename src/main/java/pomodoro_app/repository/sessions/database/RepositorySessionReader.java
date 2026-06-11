package pomodoro_app.repository.sessions.database;

import lombok.extern.slf4j.Slf4j;
import pomodoro_app.bot.model.Period;
import pomodoro_app.bot.model.WorkingSession;
import pomodoro_app.repository.database.QueryBuilder;
import pomodoro_app.repository.database.RepositoryQueryExecutor;
import pomodoro_app.repository.sessions.SessionsDataReader;
import pomodoro_app.repository.database.table.enums.Chats;
import pomodoro_app.repository.database.table.enums.Periods;
import pomodoro_app.repository.database.table.enums.WorkingSessions;

import java.sql.SQLException;
import java.time.LocalDate;
import java.util.List;

@Slf4j
public class RepositorySessionReader implements SessionsDataReader {
    private static final QueryBuilder BUILDER = new QueryBuilder();

    private static final String GET_PERIODS_SQL = createSelectPeriodsSql();
    private static final String GET_WORKING_SESSION_SQL = createSelectWorkingSessionSql();
    private static final String GET_SESSIONS_BETWEEN_DATES_SQL =
            createSelectSessionsBetweenDatesSql();
    private static final String GET_CHAT_BY_ID_SQL = createGetChatByIdSql();
    private static final String GET_PERIODS_BY_SESSION_SQL = createGetPeriodsBySessionSql();

    private final RepositoryQueryExecutor executor;
    private final RepositoryMapper mapper;

    public RepositorySessionReader(RepositoryQueryExecutor executor, RepositoryMapper mapper) {
        this.executor = executor;
        this.mapper = mapper;
    }

    @Override
    public WorkingSession getWorkingSession(long chatId, LocalDate date) {
        var sessions = executor.executeQuery(
                GET_WORKING_SESSION_SQL,
                mapper::mapWorkingSessions,
                chatId, date
        );
        if (sessions.isEmpty()) {
            return null;
        }
        var session = sessions.getFirst();
        var periods = getWorkingPeriods(session.getId());
        session.addPeriods(periods);
        return session;
    }

    @Override
    public List<WorkingSession> getWorkingSessions(long chatId, LocalDate startDate, LocalDate endDate) {
        return executor.executeQuery(
                GET_SESSIONS_BETWEEN_DATES_SQL,
                mapper::mapWorkingSessionsWithPeriods,
                chatId, startDate, endDate
        );
    }

    @Override
    public List<Period> getWorkingPeriods(long chatId, LocalDate date) {
        return executor.executeQuery(
                GET_PERIODS_SQL,
                mapper::mapPeriods,
                chatId, date);
    }

    public boolean isChatExist(int id) {
        return executor.executeQuery(
                GET_CHAT_BY_ID_SQL,
                set -> {
                    try {
                        return set.next();
                    } catch (SQLException e) {
                        log.error("Не удалось выполнить запрос к базе данных", e);
                    }
                    return false;
                }, id);
    }

    private List<Period> getWorkingPeriods(int sessionId) {
        return executor.executeQuery(
                GET_PERIODS_BY_SESSION_SQL,
                mapper::mapPeriods,
                sessionId);
    }

    private static String createSelectPeriodsSql() {
        return String.format("%s WHERE %s = (%s WHERE %s = ? AND %s = ? LIMIT 1)",
                BUILDER.buildOneTableSelect(Periods.TYPE, Periods.START_TIME, Periods.END_TIME),
                Periods.SESSION.getValue(),
                BUILDER.buildOneTableSelect(WorkingSessions.ID),
                WorkingSessions.CHAT.getValue(), WorkingSessions.DATE.getValue());
    }

    private static String createSelectWorkingSessionSql() {
        return String.format("%s WHERE %s = ? AND %s = ? LIMIT 1",
                BUILDER.buildOneTableSelect(WorkingSessions.ID,
                        WorkingSessions.CHAT,
                        WorkingSessions.DATE),
                WorkingSessions.CHAT.getValue(), WorkingSessions.DATE.getValue());
    }

    private static String createSelectSessionsBetweenDatesSql() {
        return String.format("%s %s WHERE %s = ? AND %s BETWEEN ? AND ?",
                BUILDER.buildSelectPart(WorkingSessions.ID,
                        WorkingSessions.CHAT,
                        WorkingSessions.DATE,
                        Periods.TYPE,
                        Periods.START_TIME,
                        Periods.END_TIME),
                BUILDER.buildInnerJoinFrom(Periods.SESSION, WorkingSessions.ID),
                WorkingSessions.CHAT.getValue(), WorkingSessions.DATE.getValue());
    }

    private static String createGetChatByIdSql() {
        return String.format("%s WHERE %s = ?",
                BUILDER.buildOneTableSelect(Chats.ID),
                Chats.ID.getValue());
    }

    private static String createGetPeriodsBySessionSql() {
        return String.format("%s WHERE %s = ?",
                BUILDER.buildOneTableSelect(
                        Periods.TYPE,
                        Periods.END_TIME,
                        Periods.START_TIME),
                Periods.SESSION.getValue());
    }
}