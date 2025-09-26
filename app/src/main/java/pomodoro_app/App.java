package pomodoro_app;

import org.telegram.telegrambots.longpolling.TelegramBotsLongPollingApplication;
import pomodoro_app.bot.PomodoroBot;
import pomodoro_app.bot.load.BotLoader;
import pomodoro_app.bot.services.config.Config;
import pomodoro_app.bot.services.config.ConfigReader;
import pomodoro_app.bot.services.config.EnviromentConfigReader;

public class App {
    private static PomodoroBot bot;
    private static Config config;

    public static void main(String[] args) {
        initialize();
        start();
    }

    private static void initialize() {
        ConfigReader reader = new EnviromentConfigReader();
        config = reader.read();

        BotLoader loader = new BotLoader(config);
        System.out.println("Loader created");
        bot = new PomodoroBot(loader);
        System.out.println("Bot created");
    }

    private static void start() {
        try (TelegramBotsLongPollingApplication application = new TelegramBotsLongPollingApplication()) {
            System.out.println("Trying register bot");
            application.registerBot(config.botApiToken(), bot);

            System.out.println("Бот запущен!");
            Thread.currentThread().join();
        } catch (Exception e) {
            Thread.currentThread().interrupt();
            e.printStackTrace();
        }
    }
}
