package pomodoro_app.repository.database;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.flywaydb.core.Flyway;
import pomodoro_app.config.DbParams;

@Slf4j
@RequiredArgsConstructor
public class DatabaseMigrationRunner {

    private static final String MIGRATIONS_LOCATION = "classpath:migrations";

    private final DbParams dbParams;

    public void run() {
        String url = String.format("jdbc:postgresql://%s:%d/%s",
                dbParams.getServerName(),
                dbParams.getDataBasePort(),
                dbParams.getDataBaseName());

        Flyway flyway = Flyway.configure(Thread.currentThread().getContextClassLoader())
                .dataSource(url, dbParams.getDataBaseUser(), dbParams.getDataBasePassword())
                .locations(MIGRATIONS_LOCATION)
                .load();

        var result = flyway.migrate();
        log.info("Миграции БД: применено {}", result.migrationsExecuted);
    }
}