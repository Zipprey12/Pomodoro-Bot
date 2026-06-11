package pomodoro_app.repository.database.handlers;

import java.sql.ResultSet;

@FunctionalInterface
public interface ResultSetHandler<T> {
    T process(ResultSet resultSet);
}
