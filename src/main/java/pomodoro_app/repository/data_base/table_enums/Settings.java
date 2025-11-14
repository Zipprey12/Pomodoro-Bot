package pomodoro_app.repository.data_base.table_enums;

import lombok.Getter;

public enum Settings implements TableColumn {
    ID("setting_id"),
    SESSION("session_id"),
    WORKING_DURATION("working_duration"),
    BREAK_DURATION("break_duration"),
    AUTO_STOP("is_auto_stop_work"),
    NOTIFY_BREAK_END("is_notify_break_end");

    @Getter
    private final String value;

    @Getter
    private final String tableName = "settings";

    Settings(String value){
        this.value = value;
    }
}
