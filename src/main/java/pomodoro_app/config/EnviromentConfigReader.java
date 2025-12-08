package pomodoro_app.config;

public class EnviromentConfigReader implements ConfigReader {
    @Override
    public Config read() {
        String token = System.getenv("BOT_TOKEN");
        String serverName = System.getenv("SERVER_NAME");
        String dataBaseName = System.getenv("DB_NAME");
        String dataBasePassword = System.getenv("DB_PASSWORD");
        int port = Integer.parseInt(System.getenv("DB_PORT"));
        String dataBaseUser = System.getenv("DB_USER");

        return new Config(token, serverName, dataBaseName, dataBasePassword, port, dataBaseUser);
    }
}
