package pomodoro_app.repository.database.table.enums;

import lombok.Getter;

public enum Chats implements TableColumn {
    ID("chat_id");

    @Getter
    private final String value;

    @Getter
    private final String tableName = "chat_sessions";

    Chats(String value) {
        this.value = value;
    }
}
