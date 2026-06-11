package pomodoro_app;

import lombok.extern.slf4j.Slf4j;
import org.telegram.telegrambots.longpolling.TelegramBotsLongPollingApplication;
import pomodoro_app.bot.PomodoroBot;
import pomodoro_app.bot.load.BotLoader;
import pomodoro_app.config.Config;
import pomodoro_app.config.ConfigReader;
import pomodoro_app.config.EnviromentConfigReader;

@Slf4j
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

        if(config == null){
            log.error("Запуск приложения был отменен, т.к не удалось прочитать конфигурацию");
            return;
        }

        BotLoader loader = new BotLoader(config);
        log.debug("Loader created");
        bot = new PomodoroBot(loader);
        log.debug("Bot created");
    }

    private static void start() {
        if(config == null){
            return;
        }

        try (TelegramBotsLongPollingApplication application = new TelegramBotsLongPollingApplication()) {
            log.debug("Trying register bot");
            application.registerBot(config.botApiToken(), bot);

            log.info("Бот запущен!");
            Thread.currentThread().join();
        } catch (Exception e) {
            Thread.currentThread().interrupt();
            e.printStackTrace();
        }
    }
}
