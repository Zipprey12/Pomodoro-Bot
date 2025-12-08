package pomodoro_app.bot.model.records;

import lombok.Getter;
import pomodoro_app.bot.model.enums.SettingTypes;

public class SettingRecord<T> extends NotifyingRecord<T> {
    public static final String ILLEGAL_SET_PARAMETER =
            "Неверный тип при попытке присвоить значения параметра настройки";

    @Getter
    private final SettingTypes type;

    public SettingRecord(T value, SettingTypes type){
        super(value);
        this.type = type;
    }

    public SettingRecord(T value, SettingTypes type, RecordChangeObserver observer) {
        super(value, observer);
        this.type = type;
    }

    @SuppressWarnings("unchecked")
    public boolean trySetValueWithTypeCheck(Object newValue) {
        if (getValue() != null && !getValue().getClass().isInstance(newValue)) {
            return false;
        }
        try {
            setValue((T) newValue);
        } catch (ClassCastException e) {
            return false;
        }
        return true;
    }
}
