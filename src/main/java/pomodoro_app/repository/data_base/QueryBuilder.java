package pomodoro_app.repository.data_base;

import pomodoro_app.repository.data_base.table_enums.TableColumn;

import java.util.Arrays;
import java.util.stream.Collectors;

public class QueryBuilder {
    public static final String INVALID_COLUMNS_COUNT_ERROR =
            "Переданный массив столбцов не может быть пустым";
    public static final String SELECT_CREATION_ERROR =
            "Для выборки необходимо указать хотя бы 1 столбец";
    public static final String JOIN_CREATION_ERROR =
            "Для создания Join-запроса необходиму указать как минимум 2 таблицы";

    public final String buildSelectPart(TableColumn... columns) {
        if (columns == null) {
            throw new IllegalArgumentException(SELECT_CREATION_ERROR);
        }
        return "SELECT " + Arrays.stream(columns)
                .map(this::createFullColumnName)
                .collect(Collectors.joining(", "));
    }

    public String buildFromPart(String table) {
        return "FROM " + table;
    }

    public String buildOneTableSelect(TableColumn... columns) {
        String selectPart = buildSelectPart(columns);
        String fromPart = buildFromPart(columns[0].getTableName());
        return selectPart + " " + fromPart;
    }

    public String buildUpdatePart(TableColumn... columns) {
        if (columns == null || columns.length == 0) {
            throw new IllegalArgumentException(INVALID_COLUMNS_COUNT_ERROR);
        }

        var stringBuilder = new StringBuilder();
        stringBuilder.append("UPDATE ")
                .append(columns[0].getTableName())
                .append(" SET ");

        for (int i = 0; i < columns.length - 1; i++) {
            stringBuilder.append(columns[i].getValue())
                    .append(" = ?, ");
        }

        stringBuilder.append(columns[columns.length - 1].getValue())
                .append(" = ?");

        return stringBuilder.toString();
    }

    public String buildInsertPart(TableColumn... columns) {
        if (columns == null || columns.length == 0) {
            throw new IllegalArgumentException(INVALID_COLUMNS_COUNT_ERROR);
        }
        var insertPart = new StringBuilder();
        var valuesPart = new StringBuilder();

        insertPart.append("INSERT INTO ")
                .append(columns[0].getTableName())
                .append(" (");

        valuesPart.append("VALUES (");

        for (int i = 0; i < columns.length - 1; i++) {
            insertPart.append(columns[i].getValue()).append(" , ");
            valuesPart.append("?, ");
        }

        var lastIndex = columns.length - 1;
        insertPart.append(columns[lastIndex].getValue()).append(") ");
        valuesPart.append("?)");

        return insertPart.append(valuesPart).toString();
    }

    public String buildInnerJoinFrom(TableColumn... columns) {
        if (columns == null || columns.length < 2) {
            throw new IllegalArgumentException(JOIN_CREATION_ERROR);
        }

        TableColumn previous = columns[0];
        TableColumn current;

        var sb = new StringBuilder();
        sb.append("FROM ")
                .append(previous.getTableName());

        for (int i = 1; i < columns.length; i++) {
            current = columns[i];
            sb.append(" INNER JOIN ")
                    .append(current.getTableName())
                    .append(" ON ")
                    .append(createFullColumnName(previous))
                    .append(" = ")
                    .append(createFullColumnName(current));
            previous = columns[i];
        }
        return sb.toString();
    }

    public String buildWherePart(TableColumn... columns) {
        if (columns == null || columns.length == 0) {
            throw new IllegalArgumentException(INVALID_COLUMNS_COUNT_ERROR);
        }

        var mainPart = Arrays.stream(columns)
                .map(column -> createFullColumnName(column) + " = ?")
                .collect(Collectors.joining(" AND "));
        return "WHERE " + mainPart;
    }

    private String createFullColumnName(TableColumn column) {
        return column.getTableName() + "." + column.getValue();
    }
}
