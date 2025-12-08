package pomodoro_app.repository.sessions.data_base;

import org.postgresql.util.PGInterval;
import pomodoro_app.bot.model.Period;
import pomodoro_app.bot.model.settings.SessionSettings;
import pomodoro_app.bot.model.WorkingSession;
import pomodoro_app.bot.model.enums.SettingTypes;
import pomodoro_app.bot.model.records.SettingRecord;
import pomodoro_app.repository.data_base.table_enums.PeriodTypes;
import pomodoro_app.repository.data_base.table_enums.Periods;
import pomodoro_app.repository.data_base.table_enums.WorkingSessions;

import java.sql.ResultSet;
import java.sql.SQLException;
import java.time.Duration;
import java.util.HashMap;
import java.util.LinkedList;
import java.util.List;

import static pomodoro_app.repository.data_base.table_enums.Settings.*;

public class RepositoryMapper {
    public List<WorkingSession> mapWorkingSessions(ResultSet set) {
        List<WorkingSession> sessions = new LinkedList<>();
        try {
            while (set.next()) {
                var session = readWorkingSessions(set);
                sessions.add(session);
            }
        } catch (Exception e) {
            e.printStackTrace();
            return List.of();
        }
        return sessions;
    }

    public List<Period> mapPeriods(ResultSet set) {
        List<Period> periods = new LinkedList<>();
        try {
            while (set.next()) {
                var period = readPeriod(set);
                periods.add(period);
            }
        } catch (SQLException e) {
            e.printStackTrace();
            return List.of();
        }
        return periods;
    }

    public List<WorkingSession> mapWorkingSessionsWithPeriods(ResultSet set) {
        HashMap<Integer, WorkingSession> sessions = new HashMap<>();
        try {
            while (set.next()) {
                var sessionId = set.getInt(WorkingSessions.ID.getValue());
                if (!sessions.containsKey(sessionId)) {
                    var session = readWorkingSessions(set);
                    sessions.put(sessionId, session);
                }
                var period = readPeriod(set);
                sessions.get(sessionId).addPeriod(period);
            }
        } catch (Exception e) {
            e.printStackTrace();
            return List.of();
        }
        return sessions.values().stream().toList();
    }

    public SessionSettings mapSettings(ResultSet set) {
        try {
            if (set.next()) {
                var workingInterval = set.getObject(WORKING_DURATION.getValue(),
                        PGInterval.class);
                var restInterval = set.getObject(BREAK_DURATION.getValue(),
                        PGInterval.class);
                var autoStop = set.getBoolean(AUTO_STOP.getValue());
                var restEndNotification = set.getBoolean(NOTIFY_BREAK_END.getValue());

                SessionSettings settings = new SessionSettings(
                        false,
                        List.of(
                                createRecord(SettingTypes.WORKING_DURATION, toDuration(workingInterval)),
                                createRecord(SettingTypes.REST_DURATION, toDuration(restInterval)),
                                createRecord(SettingTypes.AUTO_STOP_WORK, autoStop),
                                createRecord(SettingTypes.REST_END_NOTIFICATION, restEndNotification)
                        ));

                var id = set.getInt(ID.getValue());
                settings.setId(id);
                return settings;
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return null;
    }

    public Object toValidType(Object object) {
        if (object instanceof Duration duration) {
            return toPGInterval(duration);
        }
        return object;
    }

    public PGInterval toPGInterval(Duration duration) {
        PGInterval interval = new PGInterval();
        interval.setHours((int) duration.toHours());
        interval.setMinutes(duration.toMinutesPart());
        interval.setSeconds(duration.toSecondsPart());
        return interval;
    }

    public Duration toDuration(PGInterval interval) {
        return Duration.ZERO
                .plusHours(interval.getHours())
                .plusMinutes(interval.getMinutes())
                .plusSeconds((long) interval.getSeconds());
    }

    private <T> SettingRecord<T> createRecord(SettingTypes type, T value) {
        return new SettingRecord<>(value, type);
    }

    private WorkingSession readWorkingSessions(ResultSet set) throws SQLException {
        return new WorkingSession(
                set.getInt(WorkingSessions.ID.getValue()),
                set.getDate(WorkingSessions.DATE.getValue()).toLocalDate(),
                set.getInt(WorkingSessions.CHAT.getValue())
        );
    }

    private Period readPeriod(ResultSet set) throws SQLException {
        var period = new Period(
                set.getTimestamp(Periods.START_TIME.getValue()).toLocalDateTime(),
                set.getTimestamp(Periods.END_TIME.getValue()).toLocalDateTime()
        );
        var typeId = set.getInt(Periods.TYPE.getValue());
        period.setPeriodType(PeriodTypes.byId(typeId).getType());
        return period;
    }
}
