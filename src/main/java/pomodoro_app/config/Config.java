package pomodoro_app.config;

public record Config(
        String botApiToken,
        DbParams dbParams,
        RepositoryType repositoryType
) {
    public Config {
        if (botApiToken == null || botApiToken.isEmpty()) {
            throw new IllegalArgumentException("Токен не задан");
        }
    }
}
