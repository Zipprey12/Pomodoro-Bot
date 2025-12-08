package pomodoro_app.repository.data_base.table_enums;

import pomodoro_app.bot.model.enums.SettingTypes;

import java.util.EnumMap;

public class SettingTypesMapper {
    private static final EnumMap<SettingTypes, Settings> SETTING_TYPE_TO_SETTINGS = new EnumMap<>(SettingTypes.class);
    private static final EnumMap<Settings, SettingTypes> SETTINGS_TO_SETTING_TYPE = new EnumMap<>(Settings.class);

    static {
        initialize();
    }

    public Settings toSetting(SettingTypes type) {
        return SETTING_TYPE_TO_SETTINGS.get(type);
    }

    public SettingTypes toType(Settings settings){
        return SETTINGS_TO_SETTING_TYPE.get(settings);
    }

    private static void initialize() {
        add(SettingTypes.AUTO_STOP_WORK, Settings.AUTO_STOP);
        add(SettingTypes.REST_DURATION, Settings.BREAK_DURATION);
        add(SettingTypes.REST_END_NOTIFICATION, Settings.NOTIFY_BREAK_END);
        add(SettingTypes.WORKING_DURATION, Settings.WORKING_DURATION);
        add(SettingTypes.CHAT_ID, Settings.SESSION);
    }

    private static void add(SettingTypes type, Settings setting) {
        SETTING_TYPE_TO_SETTINGS.put(type, setting);
        SETTINGS_TO_SETTING_TYPE.put(setting, type);
    }
}
