package pomodoro_app.repository.settings.data_base;

import pomodoro_app.bot.model.settings.SessionSettings;
import pomodoro_app.bot.model.records.SettingRecord;
import pomodoro_app.bot.model.records.ValueChangeRecord;
import pomodoro_app.repository.data_base.QueryBuilder;
import pomodoro_app.repository.data_base.RepositoryQueryExecutor;
import pomodoro_app.repository.data_base.table_enums.SettingTypesMapper;
import pomodoro_app.repository.data_base.table_enums.Settings;
import pomodoro_app.repository.data_base.table_enums.TableColumn;
import pomodoro_app.repository.sessions.data_base.RepositoryMapper;
import pomodoro_app.repository.settings.SettingsWriter;

public class RepositorySettingsWriter implements SettingsWriter {
    private static final QueryBuilder BUILDER = new QueryBuilder();

    private final RepositoryQueryExecutor executor;
    private final RepositoryMapper mapper;
    private final SettingTypesMapper typesMapper = new SettingTypesMapper();

    public RepositorySettingsWriter(RepositoryQueryExecutor executor, RepositoryMapper mapper) {
        this.executor = executor;
        this.mapper = mapper;
    }

    @Override
    public void saveSettings(SessionSettings settings) {
        if (settings.isIdCorrect()) {
            updateSettings(settings);
            return;
        }
        insert(settings);
    }

    private void updateSettings(SessionSettings settings) {
        var changed = settings.getChangedSettings();

        int id = settings.getId();
        var args = new Object[changed.size() + 1];

        TableColumn[] columns = changed
                .stream()
                .map(SettingRecord::getType)
                .map(typesMapper::toSetting)
                .toArray(TableColumn[]::new);

        int index = 0;
        for (ValueChangeRecord<?> valueRecord : changed) {
            args[index++] =  mapper.toValidType(valueRecord.getValue());
        }

        args[index] = id;
        String query = BUILDER.buildUpdatePart(columns) + " " +
                BUILDER.buildWherePart(Settings.ID);

        var rows = executor.executeUpdate(query, args);
        if (rows.isEmpty() || rows.get() == 0) {
            System.out.println("Произошла ошибка во время обновления настроек");
            return;
        }

        settings.confirmAll();
    }

    private void insert(SessionSettings settings) {
        var allSettings = settings.getAllSettings();
        TableColumn[] columns = allSettings.stream()
                .map(rec -> {
                    var type = rec.getType();
                    return typesMapper.toSetting(type);
                })
                .toArray(TableColumn[]::new);

        Object[] values = new Object[allSettings.size()];
        int index = 0;
        for(var setting : allSettings){
            var value = setting.getValue();
            var validated = mapper.toValidType(value);
            values[index++] = validated;
        }

        var insertPart = BUILDER.buildInsertPart(columns);
        var generatedKey = executor.executeUpdate(insertPart, executor::getGeneratedId,values);

        if (generatedKey.isEmpty()) {
            System.out.println("Не удалось записать настройки");
            return;
        }

        settings.confirmAll();
        settings.setId(generatedKey.get());
    }
}
