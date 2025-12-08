package pomodoro_app.repository.sessions.data_base;

import pomodoro_app.bot.model.Period;
import pomodoro_app.bot.model.WorkingSession;
import pomodoro_app.repository.data_base.QueryBuilder;
import pomodoro_app.repository.data_base.RepositoryQueryExecutor;
import pomodoro_app.repository.data_base.table_enums.Chats;
import pomodoro_app.repository.data_base.table_enums.PeriodTypes;
import pomodoro_app.repository.data_base.table_enums.Periods;
import pomodoro_app.repository.data_base.table_enums.WorkingSessions;
import pomodoro_app.repository.sessions.SessionsDataWriter;

import java.time.LocalDate;

public class RepositorySessionWriter implements SessionsDataWriter {
    private static final QueryBuilder BUILDER = new QueryBuilder();

    private static final int INVALID_ID_INDEX = -1;
    public static final String CHAT_INSERT_ERROR = "Не удалось записать новую чат-сессию";
    public static final String SESSION_INSERT_ERROR = "Не удалось записать рабочую сессию!";
    public static final String PERIOD_INSERT_ERROR = "Ошибка записи периода";

    private static final String INSERT_WORKING_SESSION_SQL = createInsertWorkingSessionSql();
    private static final String INSERT_CHAT_SQL = createInsertChatSql();
    private static final String INSERT_PERIOD_SQL = createInsertPeriodSql();

    private final RepositorySessionReader reader;
    private final RepositoryQueryExecutor executor;

    public RepositorySessionWriter(RepositorySessionReader reader, RepositoryQueryExecutor executor) {
        this.reader = reader;
        this.executor = executor;
    }

    @Override
    public void write(long chatId, Period period) {
        var date = period.getStartDate();
        var isExist = reader.isChatExist((int) chatId);
        WorkingSession session;
        if (!isExist) {
            if (insertChatSession(chatId) == INVALID_ID_INDEX) {
                System.out.println(CHAT_INSERT_ERROR);
                return;
            }
            session = insertWorkingSession(chatId, period.getStartDate());
        } else session = reader.getWorkingSession(chatId, date);
        if (session == null) {
            session = insertWorkingSession(chatId, date);
        }
        if (session == null) {
            System.out.println(SESSION_INSERT_ERROR);
            return;
        }
        if (insertPeriod(period, session.getId()) == INVALID_ID_INDEX) {
            System.out.println(PERIOD_INSERT_ERROR);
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

    private WorkingSession insertWorkingSession(long chatId, LocalDate date) {
        var id = executor.executeUpdate(
                INSERT_WORKING_SESSION_SQL,
                statement ->
                        executor.getGeneratedId(statement, WorkingSessions.ID),
                chatId, date
        );

        return id.map(integer -> new WorkingSession(integer, date, chatId)).orElse(null);
    }

    private int insertPeriod(Period period, int sessionId) {
        return executor.executeUpdate(
                INSERT_PERIOD_SQL,
                statement ->
                        executor.getGeneratedId(statement, Periods.ID)
                                .orElse(INVALID_ID_INDEX),
                period.getStartTime(), period.getEndTime(),
                sessionId, PeriodTypes.byType(period.getPeriodType()).getId()
        );
    }
}
