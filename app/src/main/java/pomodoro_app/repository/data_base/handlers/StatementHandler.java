package pomodoro_app.repository.data_base.handlers;

import java.sql.Statement;

@FunctionalInterface
public interface StatementHandler<T> {
    T process(Statement statement);
}
