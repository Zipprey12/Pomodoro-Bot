package pomodoro_app.repository.settings.files;

import pomodoro_app.bot.model.records.ValueChangeRecord;
import pomodoro_app.repository.files.FilesDataFormatter;

import java.time.Duration;

public class SettingFilesFormatter extends FilesDataFormatter {
    public static final int SETTINGS_COUNT = 4;
    public static final int WORKING_TIME_INDEX = 0;
    public static final int REST_TIME_INDEX = 1;
    public static final int STOP_WHEN_WORK_END_INDEX = 2;
    public static final int NOTIFY_REST_END_INDEX = 3;

    private SettingFilesFormatter() {
    }

    public static String format(ValueChangeRecord<?> value) {
        return switch (value.getValue()) {
            case Duration d -> format(d);
            case Boolean b -> format(b);
            default -> throw new IllegalArgumentException("Unsupported type");
        };
    }
}
