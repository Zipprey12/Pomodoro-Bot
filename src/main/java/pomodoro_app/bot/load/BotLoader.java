package pomodoro_app.bot.load;

import lombok.Getter;
import org.telegram.telegrambots.client.okhttp.OkHttpTelegramClient;
import org.telegram.telegrambots.meta.generics.TelegramClient;
import pomodoro_app.bot.services.callbacks.CallbackHandler;
import pomodoro_app.bot.services.chat_commands.ChatCommand;
import pomodoro_app.bot.services.chat_commands.DefaultCommandExecutor;
import pomodoro_app.bot.services.chat_commands.InitMessageCommand;
import pomodoro_app.bot.services.chat_commands.sessions.*;
import pomodoro_app.bot.services.message.MessageEditor;
import pomodoro_app.bot.services.message.MessageSender;
import pomodoro_app.bot.services.navigator.DefaultNavigator;
import pomodoro_app.bot.services.navigator.Navigator;
import pomodoro_app.bot.services.sessions.ChatSessionService;
import pomodoro_app.bot.services.sessions.SessionEventsHandlerFactory;
import pomodoro_app.bot.services.timer.TimerGenerationService;
import pomodoro_app.bot.services.timer.TimerSettingsEditor;
import pomodoro_app.config.Config;
import pomodoro_app.repository.data_base.DefaultQueryExecutor;
import pomodoro_app.repository.images.ImagesProvider;
import pomodoro_app.repository.images.RandomImagesProvider;
import pomodoro_app.repository.sessions.SessionsDataProvider;
import pomodoro_app.repository.sessions.SessionsDataReader;
import pomodoro_app.repository.sessions.data_base.RepositoryMapper;
import pomodoro_app.repository.sessions.data_base.RepositorySessionReader;
import pomodoro_app.repository.sessions.data_base.RepositorySessionWriter;
import pomodoro_app.repository.settings.SettingsDataProvider;
import pomodoro_app.repository.settings.data_base.RepositorySettingsReader;
import pomodoro_app.repository.settings.data_base.RepositorySettingsWriter;

import java.util.List;

public class BotLoader {
    private static final String PATH_TO_IMAGES_DIRECTORY = "/images_after_rest";

    private final Config config;
    private final ImagesProvider imagesProvider = new RandomImagesProvider(PATH_TO_IMAGES_DIRECTORY);
    private final SettingsDataProvider settingsDataProvider;
    private final SessionsDataProvider sessionsDataProvider;

    private MessageEditor editor;
    private SettingsCommand settingsCommand;
    @Getter
    private TelegramClient telegramClient;
    @Getter
    private Navigator navigator;
    @Getter
    private MessageSender sender;
    @Getter
    private ChatSessionService sessionService;
    @Getter
    private CallbackHandler callbackHandler;
    private SessionsDataReader reader;

    public BotLoader(Config config) {
        this.config = config;
        sessionsDataProvider = initializeSessionDataProvider();
        settingsDataProvider = initializeSettingsDataProvider();
        initialize();
    }

    private void initialize() {
        telegramClient = new OkHttpTelegramClient(config.botApiToken());
        sender = new MessageSender(telegramClient);
        editor = new MessageEditor(telegramClient);

        var factory = initializeSessionEventsHandlerFactory();
        var timerEditor = new TimerSettingsEditor(factory, settingsDataProvider);
        var generator = new TimerGenerationService(timerEditor);

        sessionService =
                new ChatSessionService(sessionsDataProvider, settingsDataProvider, generator);
        initializeNavigator();
        callbackHandler = initializeCallbackHandler();
    }

    private void initializeNavigator() {
        var commands = initializeCommands();
        var helpCommand = new InitMessageCommand(commands, sender);

        var executor = new DefaultCommandExecutor(commands);
        navigator = new DefaultNavigator(commands, helpCommand, executor);
    }

    private List<ChatCommand> initializeCommands() {
        settingsCommand = new SettingsCommand(sender, editor, sessionService);

        return List.of(
                new StartTimerCommand(sender, sessionService),
                new CurrentTimeCommand(sender, sessionService),
                new PauseTimerCommand(sender, sessionService),
                new StatsCommand(sender, sessionService),
                new StopTimerCommand(sender, sessionService),
                new SettingsCommand(sender, editor, sessionService)
        );
    }

    private SessionEventsHandlerFactory initializeSessionEventsHandlerFactory() {
        return new SessionEventsHandlerFactory(settingsDataProvider.getDefaultSettings(),
                sender, imagesProvider);
    }

    private SessionsDataProvider initializeSessionDataProvider() {
        assert config != null;
        var executor = new DefaultQueryExecutor(config);
        var mapper = new RepositoryMapper();

        reader = new RepositorySessionReader(executor, mapper);
        return new SessionsDataProvider(
                reader,
                new RepositorySessionWriter((RepositorySessionReader) reader, executor)
        );
    }

    private SettingsDataProvider initializeSettingsDataProvider() {
        assert config != null;
        var executor = new DefaultQueryExecutor(config);
        var mapper = new RepositoryMapper();

        return new SettingsDataProvider(
                new RepositorySettingsWriter(executor, mapper),
                new RepositorySettingsReader(executor, mapper)
        );
    }

    private CallbackHandler initializeCallbackHandler() {
        var initializer = new CallbackHandlerInitializer(
                settingsCommand, sender, editor, sessionService, telegramClient, reader);
        return initializer.getCallbackHandler();
    }
}
