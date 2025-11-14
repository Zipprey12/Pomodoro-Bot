package pomodoro_app.repository.data_base.table_enums;

import lombok.Getter;

public enum Periods implements TableColumn {
    ID("period_id"),
    TYPE("period_type_id"),
    START_TIME("start_time"),
    END_TIME("end_time"),
    SESSION("session_id");

    @Getter
    private final String value;

    @Getter
    private final String tableName = "periods";

    Periods(String value) {
        this.value = value;
    }
}
