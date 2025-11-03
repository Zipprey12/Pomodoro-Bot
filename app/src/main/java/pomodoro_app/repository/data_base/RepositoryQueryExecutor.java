package pomodoro_app.repository.data_base;

import pomodoro_app.repository.data_base.handlers.ResultSetHandler;
import pomodoro_app.repository.data_base.handlers.StatementHandler;

import java.sql.PreparedStatement;
import java.util.Optional;

public abstract class RepositoryQueryExecutor {
    public  abstract <T> T executeQuery(String sql, ResultSetHandler<T> handler);

    public abstract  <T> T executeQuery(String sql, ResultSetHandler<T> handler, Object... params);

    public abstract  Optional<Integer> executeUpdate(String sql, Object... params);

    public abstract <T> T executeUpdate(String sql, StatementHandler<T> handler, Object... params);

    protected boolean fillStatement(PreparedStatement statement, Object... params) {
        if (params == null) {
            return true;
        }
        try {
            for (int i = 0; i < params.length; i++) {
                statement.setObject(i + 1, params[i]);
            }
        } catch (Exception e) {
            e.printStackTrace();
            return false;
        }
        return true;
    }
}
