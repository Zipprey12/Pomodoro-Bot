package pomodoro_app.repository.data_base.table_enums;

import lombok.Getter;

public enum WorkingSessions implements TableColumn {
    ID("session_id"),
    CHAT("chat_id"),
    DATE("session_date");

    @Getter
    private final String value;

    @Getter
    private final String tableName = "working_sessions";

    WorkingSessions(String value) {
        this.value = value;
    }
}
