package pomodoro_app.repository.settings.data_base;

import pomodoro_app.bot.model.settings.SessionSettings;
import pomodoro_app.repository.data_base.QueryBuilder;
import pomodoro_app.repository.data_base.RepositoryQueryExecutor;
import pomodoro_app.repository.sessions.data_base.RepositoryMapper;
import pomodoro_app.repository.data_base.table_enums.Settings;
import pomodoro_app.repository.settings.SettingsReader;

public class RepositorySettingsReader implements SettingsReader {
    private static final QueryBuilder BUILDER = new QueryBuilder();

    private static final String SELECT_SETTINGS_SQL = createSelectSettingsSql();

    private final RepositoryQueryExecutor executor;
    private final RepositoryMapper mapper;

    public RepositorySettingsReader(RepositoryQueryExecutor executor, RepositoryMapper mapper) {
        this.executor = executor;
        this.mapper = mapper;
    }

    @Override
    public SessionSettings readSettings(long chatId) {
        return executor.executeQuery(
                SELECT_SETTINGS_SQL,
                mapper::mapSettings,
                (int) chatId);
    }

    private static String createSelectSettingsSql() {
        return String.format("%s %s",
                BUILDER.buildOneTableSelect(
                        Settings.ID,
                        Settings.WORKING_DURATION,
                        Settings.BREAK_DURATION,
                        Settings.NOTIFY_BREAK_END,
                        Settings.AUTO_STOP),
                BUILDER.buildWherePart(Settings.SESSION));
    }

}
