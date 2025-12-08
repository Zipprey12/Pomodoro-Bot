package pomodoro_app.config;

public record Config(
        String botApiToken,
        String serverName,
        String dataBaseName,
        String dataBasePassword,
        int dataBasePort,
        String dataBaseUser
) {
    public Config {
        if (botApiToken == null || botApiToken.isEmpty()) {
            throw new IllegalArgumentException("Токен не задан");
        }
    }
}
