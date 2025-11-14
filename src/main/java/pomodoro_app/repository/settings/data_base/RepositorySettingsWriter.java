package pomodoro_app.repository.settings.data_base;

import pomodoro_app.bot.model.SessionSettings;
import pomodoro_app.repository.data_base.QueryBuilder;
import pomodoro_app.repository.data_base.RepositoryQueryExecutor;
import pomodoro_app.repository.data_base.table_enums.Settings;
import pomodoro_app.repository.sessions.data_base.RepositoryMapper;
import pomodoro_app.repository.settings.SettingsReader;
import pomodoro_app.repository.settings.SettingsWriter;

import java.time.Duration;
import java.util.EnumMap;

public class RepositorySettingsWriter implements SettingsWriter {
    private static final QueryBuilder BUILDER = new QueryBuilder();

    private static final String INSERT_SETTINGS_SQL = createInsertSql();

    private final SettingsReader reader;
    private final RepositoryQueryExecutor executor;
    private final RepositoryMapper mapper;

    public RepositorySettingsWriter(SettingsReader reader, RepositoryQueryExecutor executor, RepositoryMapper mapper) {
        this.reader = reader;
        this.executor = executor;
        this.mapper = mapper;
    }

    @Override
    public void saveSettings(SessionSettings settings, long chatId) {
        var writtenSettings = reader.readSettings(chatId);
        if (writtenSettings != null) {
            updateSettings(writtenSettings, settings);
            return;
        }
        insert(settings, chatId);
    }

    //todo Тут сделать через equals. В идеале сами настройки должны хранить список измененных
    //Лучше всего сохдать отдельыный класс, который
    // 1) подтверждает все изменения
    // 2) выводит список изменений
    private void updateSettings(SessionSettings oldSettings, SessionSettings newSettings) {
        EnumMap<Settings, Object> modified = new EnumMap<>(Settings.class);

        if (!oldSettings.getWorkingTime().equals(newSettings.getWorkingTime())) {
            var newWorkingTime = mapper.toPGInterval(newSettings.getWorkingTime().getValue());
            modified.put(Settings.WORKING_DURATION, newWorkingTime);
        }
        if (!oldSettings.getRestTime().equals(newSettings.getRestTime())) {
            var newRestTime = mapper.toPGInterval(newSettings.getRestTime().getValue());
            modified.put(Settings.BREAK_DURATION, newRestTime);
        }
        if (oldSettings.getStopWhenWorkEnd().equals(newSettings.getStopWhenWorkEnd())) {
            modified.put(Settings.AUTO_STOP, newSettings.getStopWhenWorkEnd().getValue());
        }
        if (oldSettings.getNotifyRestEnd().equals(newSettings.getNotifyRestEnd())) {
            modified.put(Settings.NOTIFY_BREAK_END, newSettings.getNotifyRestEnd().getValue());
        }
        if (modified.isEmpty()) {
            return;
        }

        int id = oldSettings.getId();
        var args = new Object[modified.size() + 1];
        var values = modified.values().toArray();

        System.arraycopy(values, 0, args, 0, values.length);
        args[args.length - 1] = id;

        Settings[] modifiedColumns = modified.keySet().toArray(new Settings[0]);
        String query = BUILDER.buildUpdatePart(modifiedColumns) + " " +
                BUILDER.buildWherePart(Settings.ID);

        var rows = executor.executeUpdate(query, args);
        if (rows.isEmpty() || rows.get() == 0) {
            System.out.println("Произошла ошибка во время обновления настроек");
        }
    }

    private void insert(SessionSettings settings, long chatId) {
        Duration workingTime = settings.getWorkingTime().getValue();
        Duration restTime = settings.getRestTime().getValue();
        var castedWorkingTime = mapper.toPGInterval(workingTime);
        var castedRestTime = mapper.toPGInterval(restTime);

        var updatedRows = executor.executeUpdate(INSERT_SETTINGS_SQL,
                chatId,
                castedWorkingTime,
                castedRestTime,
                settings.getStopWhenWorkEnd().getValue(),
                settings.getNotifyRestEnd().getValue());

        if(updatedRows.isEmpty()){
            System.out.println("Не удалось записать настройки");
        }
    }

    private static String createInsertSql() {
        return BUILDER.buildInsertPart(
                Settings.SESSION,
                Settings.WORKING_DURATION,
                Settings.BREAK_DURATION,
                Settings.AUTO_STOP,
                Settings.NOTIFY_BREAK_END);
    }
}
