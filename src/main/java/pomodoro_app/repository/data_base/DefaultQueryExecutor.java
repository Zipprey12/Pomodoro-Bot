package pomodoro_app.repository.data_base;

import org.postgresql.ds.PGSimpleDataSource;
import pomodoro_app.repository.data_base.handlers.ResultSetHandler;
import pomodoro_app.repository.data_base.handlers.StatementHandler;

import javax.sql.DataSource;
import java.sql.*;
import java.util.Optional;
import java.util.function.Function;

public class DefaultQueryExecutor extends RepositoryQueryExecutor {
    private static final String STATEMENT_FILLING_ERROR = "Не удалось заполнить параметризованный запрос";

    private final DataSource dataSource;

    //todo
    public DefaultQueryExecutor() {
        PGSimpleDataSource ds = new PGSimpleDataSource();
        ds.setServerNames(new String[]{"localhost"});
        ds.setUser("postgres");
        ds.setDatabaseName("pomodorodb");
        ds.setPassword("idiytina88");
        ds.setPortNumbers(new int[]{5432});


        this.dataSource = ds;
    }

    @Override
    public <T> T executeQuery(String sql, ResultSetHandler<T> handler) {
        return execute(statement -> {
            try {
                ResultSet resultSet = statement.executeQuery(sql);
                return processResultSet(resultSet, handler);
            } catch (Exception e) {
                e.printStackTrace();
                return null;
            }
        });
    }

    @Override
    public <T> T executeQuery(String sql, ResultSetHandler<T> handler, Object... params) {
        return executeWithParams(sql, statement -> {
            try {
                ResultSet resultSet = statement.executeQuery();
                return processResultSet(resultSet, handler);
            } catch (SQLException e) {
                e.printStackTrace();
                return null;
            }
        }, params);
    }

    @Override
    public Optional<Integer> executeUpdate(String sql, Object... params) {
        return executeWithParams(sql, statement -> {
            int affectedRows;
            try {
                affectedRows = statement.executeUpdate();
            } catch (SQLException e) {
                e.printStackTrace();
                return Optional.empty();
            }
            return Optional.of(affectedRows);
        }, params);
    }

    @Override
    public <T> T executeUpdate(String sql, StatementHandler<T> handler, Object... params) {
        return executeWithParams(sql, statement ->{
         try {
             statement.executeUpdate();
             return handler.process(statement);
         } catch (SQLException e) {
             e.printStackTrace();
             return null;
         }
        }, params);
    }

    private <T> T execute(Function<Statement, T> function) {
        try (Connection connection = dataSource.getConnection();
             Statement statement = connection.createStatement()
        ) {
            return function.apply(statement);
        } catch (Exception e) {
            e.printStackTrace();
        }
        return null;
    }

    private <T> T executeWithParams(String sql, Function<PreparedStatement, T> function, Object... params) {
        try (Connection connection = dataSource.getConnection();
             PreparedStatement statement = connection.prepareStatement(sql)
        ) {
            if (!fillStatement(statement, params)) {
                System.out.println(STATEMENT_FILLING_ERROR);
                return null;
            }
            return function.apply(statement);
        } catch (Exception e) {
            e.printStackTrace();
        }
        return null;
    }

    private <T> T processResultSet(ResultSet resultSet, ResultSetHandler<T> handler) {
        try {
            var result = handler.process(resultSet);
            resultSet.close();
            return result;
        } catch (SQLException e) {
            e.printStackTrace();
            return null;
        }
    }
}
