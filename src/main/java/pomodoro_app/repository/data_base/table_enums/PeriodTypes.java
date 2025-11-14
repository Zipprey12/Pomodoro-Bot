package pomodoro_app.repository.data_base.table_enums;

import lombok.Getter;
import pomodoro_app.bot.model.enums.PeriodType;

public enum PeriodTypes implements TableColumn {
    WORK(1),
    PAUSE(2);

    @Getter
    private final int id;

    @Getter
    private final String tableName = "period_types";

    PeriodTypes(int id) {
        this.id = id;
    }

    public PeriodType getType() {
        return this == WORK ? PeriodType.WORK : PeriodType.PAUSE;
    }

    public static PeriodTypes byId(int value) {
        return switch (value) {
            case 1 -> WORK;
            case 2 -> PAUSE;
            default -> throw new IllegalArgumentException("Не существует PeriodType с id: " + value);
        };
    }

    public static PeriodTypes byType(PeriodType type) {
        return type == PeriodType.PAUSE ? PeriodTypes.PAUSE : PeriodTypes.WORK;
    }

    @Override
    public String getValue() {
        return String.valueOf(id);
    }
}
