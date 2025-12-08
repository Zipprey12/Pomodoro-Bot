package pomodoro_app.bot.model.settings;

import lombok.Getter;
import lombok.Setter;
import pomodoro_app.bot.model.SettingChangesHandler;
import pomodoro_app.bot.model.enums.SettingTypes;
import pomodoro_app.bot.model.records.RecordChangeObserver;
import pomodoro_app.bot.model.records.SettingRecord;
import pomodoro_app.bot.model.records.ValueChangeRecord;

import java.util.*;

import static pomodoro_app.bot.model.records.SettingRecord.ILLEGAL_SET_PARAMETER;

public class SessionSettings extends RecordChangeObserver {
    public static final int INVALID_ID_INDEX = -1;

    public static final String ILLEGAL_TYPE_EXCEPTION = "Настройка такого заданного не найдена!";
    public static final String ILLEGAL_CAST_TYPE_EXCEPTION = "Ошибка приведения значения настройки к переданному типу";

    private final EnumMap<SettingTypes, SettingRecord<?>> recordBySettingType;
    private final HashSet<SettingRecord<?>> changedSettings;

    //@Getter
    @Setter
    private SettingChangesHandler changesHandler;

    public SettingChangesHandler getChangesHandler() {
        return null;
    }

    @Getter
    private boolean isDefault;

    @Getter
    @Setter
    private int id = INVALID_ID_INDEX;

    @Getter
    private int chatId = INVALID_ID_INDEX;

    public SessionSettings(boolean isDefault, List<SettingRecord<?>> allSettings) {
        this.isDefault = isDefault;
        recordBySettingType = new EnumMap<>(SettingTypes.class);
        changedSettings = new HashSet<>();

        if (allSettings == null) {
            return;
        }
        allSettings.forEach(setting -> {
            setting.setObserver(this);
            addSetting(setting);
        });
    }

    public void setChatId(int chatId){
        addSetting(new SettingRecord<>(chatId, SettingTypes.CHAT_ID));
    }

    public Collection<SettingRecord<?>> getAllSettings() {
        return Collections.unmodifiableCollection(recordBySettingType.values());
    }

    public boolean isIdCorrect() {
        return id != INVALID_ID_INDEX;
    }

    public ValueChangeRecord<?> get(SettingTypes type) {
        return recordBySettingType.get(type);
    }

    public Object getUncastedValue(SettingTypes type) {
        return recordBySettingType.get(type).getValue();
    }

    @SuppressWarnings("unchecked")
    public <T> T getValue(SettingTypes type) {
        var settingRecord = recordBySettingType.get(type);
        if (settingRecord == null) {
            throw new IllegalArgumentException(ILLEGAL_TYPE_EXCEPTION);
        }
        Object recordValue = settingRecord.getValue();
        try {
            return (T) recordValue;
        } catch (ClassCastException e) {
            throw new IllegalArgumentException(ILLEGAL_CAST_TYPE_EXCEPTION);
        }
    }

    public Set<SettingRecord<?>> getChangedSettings() {
        return Collections.unmodifiableSet(changedSettings);
    }

    @Override
    public void handleChange(ValueChangeRecord<?> valueChangeRecord) {
        super.handleChange(valueChangeRecord);
        var settingRecord = (SettingRecord<?>) valueChangeRecord;
        changedSettings.add(settingRecord);
        isDefault = false;

        if (changesHandler != null) {
            changesHandler.handle(this);
        }
    }

    public void confirmAll() {
        getChangedRecords().forEach(ValueChangeRecord::confirm);
    }

    public <T> void setSettingValue(SettingTypes type, T value) {
        var setting = recordBySettingType.get(type);

        if (!setting.trySetValueWithTypeCheck(value)) {
            throw new IllegalArgumentException(ILLEGAL_SET_PARAMETER);
        }
    }

    private void addSetting(SettingRecord<?> settingRecord) {
        recordBySettingType.put(settingRecord.getType(), settingRecord);
    }
}