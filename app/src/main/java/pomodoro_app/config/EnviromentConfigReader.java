package pomodoro_app.config;

public class EnviromentConfigReader implements ConfigReader {
    @Override
    public Config read() {
        String token = System.getenv("BOT_TOKEN");
        return new Config(token);
    }
}
