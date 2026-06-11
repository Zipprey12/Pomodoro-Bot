package pomodoro_app.config;

import lombok.extern.slf4j.Slf4j;

import java.util.Optional;

@Slf4j
public class EnviromentConfigReader implements ConfigReader {

    @Override
    public Config read() {
        try {
            String token = getEnvOrThrow("BOT_TOKEN");
            var params = tryReadDbConnectionArgs();
            return params.map(dbParams -> new Config(token, dbParams, RepositoryType.DB))
                    .orElseGet(() -> new Config(token, null, RepositoryType.FILES));
        } catch (Exception e) {
            log.error("Для запуска приложения необходимо указать BOT_TOKEN в переменных среды");
            return null;
        }
    }

    private String getEnvOrThrow(String key) {
        String value = System.getenv(key);
        if (value == null || value.isEmpty()) {
            throw new IllegalStateException(
                    String.format("Required environment variable '%s' is not set or empty", key)
            );
        }
        return value;
    }

    private Optional<DbParams> tryReadDbConnectionArgs() {
        try {
            String serverName = System.getenv().getOrDefault("SERVER_NAME", "localhost");
            String dataBaseName = getEnvOrThrow("DB_NAME");
            String dataBasePassword = getEnvOrThrow("DB_PASSWORD");
            int port = Integer.parseInt(System.getenv().getOrDefault("DB_PORT", "5432"));
            String dataBaseUser = getEnvOrThrow("DB_USER");

            var params = DbParams.builder()
                    .serverName(serverName)
                    .dataBaseName(dataBaseName)
                    .dataBasePassword(dataBasePassword)
                    .dataBasePort(port)
                    .dataBaseUser(dataBaseUser)
                    .build();
            return Optional.of(params);
        } catch (NumberFormatException e) {
            log.error("Ошибка конфигурации: DB_PORT должен быть числом");
            return Optional.empty();
        } catch (Exception e) {
            return Optional.empty();
        }
    }
}
