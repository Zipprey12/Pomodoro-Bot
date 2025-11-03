package pomodoro_app.repository.data_base.handlers;

import java.sql.ResultSet;

@FunctionalInterface
public interface ResultSetHandler<T> {
    T process(ResultSet resultSet);
}
