package pomodoro_app.repository.database.handlers;

import java.sql.Statement;

@FunctionalInterface
public interface StatementHandler<T> {
    T process(Statement statement);
}
