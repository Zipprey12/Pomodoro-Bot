package pomodoro_app.repository.sessions.data_base;

import pomodoro_app.bot.model.Period;
import pomodoro_app.repository.data_base.QueryBuilder;
import pomodoro_app.repository.data_base.RepositoryQueryExecutor;
import pomodoro_app.repository.data_base.table_enums.*;
import pomodoro_app.repository.sessions.SessionsDataWriter;

import java.sql.Statement;
import java.time.LocalDate;
import java.util.Optional;

public class RepositorySessionWriter implements SessionsDataWriter {
    private static final QueryBuilder BUILDER = new QueryBuilder();

    private static final int INVALID_ID_INDEX = -1;

    private static final String INSERT_WORKING_SESSION_SQL = createInsertWorkingSessionSql();
    private static final String INSERT_CHAT_SQL = createInsertChatSql();
    private static final String INSERT_PERIOD_SQL = createInsertPeriodSql();

    //todo
    private final RepositorySessionReader reader;
    private final RepositoryQueryExecutor executor;

    public RepositorySessionWriter(RepositorySessionReader reader, RepositoryQueryExecutor executor) {
        this.reader = reader;
        this.executor = executor;
    }

    //todo записывать чат, если его нет в базе
    @Override
    public void write(long chatId, Period period) {
        var date = period.getStartDate();
        var isExist = reader.isChatExist((int) chatId);
        if (!isExist) {
            //todo
            insertChatSession(chatId);
            insertWorkingSession(chatId, period.getStartDate());
        }
        var session = reader.getWorkingSession(chatId, date);
        if (session != null) {
            var id = session.getId();
            insertPeriod(period, id);
            return;
        }
        var newSessionId = insertWorkingSession(chatId, date);
        insertPeriod(period, newSessionId);
        if (newSessionId == INVALID_ID_INDEX) {
            System.out.println("Ошибка записи рабочей сессии!");
        }
    }

    private static String createInsertWorkingSessionSql() {
        return BUILDER.buildInsertPart(
                WorkingSessions.CHAT,
                WorkingSessions.DATE);
    }

    private static String createInsertChatSql() {
        return BUILDER.buildInsertPart(Chats.ID);
    }

    private static String createInsertPeriodSql() {
        return BUILDER.buildInsertPart(
                Periods.START_TIME, Periods.END_TIME,
                Periods.SESSION, Periods.TYPE);
    }

    private int insertChatSession(long chatId) {
        return executor.executeUpdate(
                INSERT_CHAT_SQL,
                chatId
        ).orElse(INVALID_ID_INDEX);
    }

    private int insertWorkingSession(long chatId, LocalDate date) {
        return executor.executeUpdate(
                INSERT_WORKING_SESSION_SQL,
                statement ->
                        getGeneratedKey(statement, WorkingSessions.ID)
                                .orElse(INVALID_ID_INDEX),
                chatId, date
        );
    }

    private int insertPeriod(Period period, int sessionId) {
        return executor.executeUpdate(
                INSERT_PERIOD_SQL,
                statement ->
                        getGeneratedKey(statement, Periods.ID)
                                .orElse(INVALID_ID_INDEX),
                period.getStartTime(), period.getEndTime(),
                sessionId, PeriodTypes.byType(period.getPeriodType()).getId()
        );
    }

    private static Optional<Integer> getGeneratedKey(Statement statement, TableColumn column) {
        try {
            var keys = statement.getGeneratedKeys();
            var next = keys.next();
            if (next) {
                return Optional.of(keys.getInt(column.getValue()));
            }
            System.out.println(next);
        } catch (Exception e) {
            System.out.println("Не удалось выполнить запрос к базе данных");
            e.printStackTrace();
        }
        return Optional.empty();
    }
}
