package pomodoro_app.repository.database;

import lombok.extern.slf4j.Slf4j;
import pomodoro_app.repository.database.handlers.ResultSetHandler;
import pomodoro_app.repository.database.handlers.StatementHandler;
import pomodoro_app.repository.database.table.enums.TableColumn;

import java.sql.PreparedStatement;
import java.sql.SQLException;
import java.sql.Statement;
import java.util.Optional;

@Slf4j
public abstract class RepositoryQueryExecutor {
    public abstract <T> T executeQuery(String sql, ResultSetHandler<T> handler);

    public abstract <T> T executeQuery(String sql, ResultSetHandler<T> handler, Object... params);

    public abstract Optional<Integer> executeUpdate(String sql, Object... params);

    public abstract <T> T executeUpdate(String sql, StatementHandler<T> handler, Object... params);
    
    public Optional<Integer> getGeneratedId (Statement statement){
        try{
            var keys = statement.getGeneratedKeys();
            if(keys.next()){
                return Optional.of(keys.getInt(1));
            }
        } catch (SQLException e) {
            log.error(e.getMessage(), e);
        }
        return Optional.empty();
    }

    public Optional<Integer> getGeneratedId (Statement statement, TableColumn column){
        try{
            var keys = statement.getGeneratedKeys();
            if(keys.next()){
                return Optional.of(keys.getInt(column.getValue()));
            }
        } catch (SQLException e) {
            log.error(e.getMessage(), e);
        }
        return Optional.empty();
    }

    protected boolean fillStatement(PreparedStatement statement, Object... params) {
        if (params == null) {
            return true;
        }
        try {
            for (int i = 0; i < params.length; i++) {
                statement.setObject(i + 1, params[i]);
            }
        } catch (Exception e) {
            log.error(e.getMessage(), e);
            return false;
        }
        return true;
    }
}
