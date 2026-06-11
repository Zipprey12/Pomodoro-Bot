package pomodoro_app.bot.load;

import lombok.Getter;
import lombok.extern.slf4j.Slf4j;
import org.telegram.telegrambots.client.okhttp.OkHttpTelegramClient;
import org.telegram.telegrambots.meta.generics.TelegramClient;
import pomodoro_app.bot.services.callbacks.CallbackHandler;
import pomodoro_app.bot.services.commands.ChatCommand;
import pomodoro_app.bot.services.commands.DefaultCommandExecutor;
import pomodoro_app.bot.services.commands.InitMessageCommand;
import pomodoro_app.bot.services.commands.sessions.*;
import pomodoro_app.bot.services.message.MessageEditor;
import pomodoro_app.bot.services.message.MessageSender;
import pomodoro_app.bot.services.navigator.DefaultNavigator;
import pomodoro_app.bot.services.navigator.Navigator;
import pomodoro_app.bot.services.sessions.ChatSessionService;
import pomodoro_app.bot.services.sessions.SessionEventsHandlerFactory;
import pomodoro_app.bot.services.timer.TimerGenerationService;
import pomodoro_app.bot.services.timer.TimerSettingsEditor;
import pomodoro_app.config.Config;
import pomodoro_app.config.RepositoryType;
import pomodoro_app.repository.database.DatabaseMigrationRunner;
import pomodoro_app.repository.database.DefaultQueryExecutor;
import pomodoro_app.repository.images.ImagesProvider;
import pomodoro_app.repository.images.RandomImagesProvider;
import pomodoro_app.repository.sessions.ChatRegistrar;
import pomodoro_app.repository.sessions.SessionsDataProvider;
import pomodoro_app.repository.sessions.SessionsDataReader;
import pomodoro_app.repository.sessions.SessionsDataWriter;
import pomodoro_app.repository.sessions.database.RepositoryChatRegistrar;
import pomodoro_app.repository.sessions.database.RepositoryMapper;
import pomodoro_app.repository.sessions.database.RepositorySessionReader;
import pomodoro_app.repository.sessions.database.RepositorySessionWriter;
import pomodoro_app.repository.sessions.files.FilesChatRegistrar;
import pomodoro_app.repository.sessions.files.SessionFilesReader;
import pomodoro_app.repository.sessions.files.SessionFilesWriter;
import pomodoro_app.repository.settings.SettingsDataProvider;
import pomodoro_app.repository.settings.SettingsReader;
import pomodoro_app.repository.settings.SettingsWriter;
import pomodoro_app.repository.settings.database.RepositorySettingsReader;
import pomodoro_app.repository.settings.database.RepositorySettingsWriter;
import pomodoro_app.repository.settings.files.SettingFilesReader;
import pomodoro_app.repository.settings.files.SettingFilesWriter;

import java.util.List;

@Slf4j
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

    private SessionsDataReader sessionsDataReader;
    private ChatRegistrar chatRegistrar;

    public BotLoader(Config config) {
        this.config = config;

        if(config.repositoryType() == RepositoryType.DB){
            var migrationRunner = new DatabaseMigrationRunner(config.dbParams());
            migrationRunner.run();
        }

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
                new ChatSessionService(sessionsDataProvider, settingsDataProvider, chatRegistrar, generator);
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

        SessionsDataWriter writer;
        if (config.repositoryType() == RepositoryType.FILES) {
            sessionsDataReader = new SessionFilesReader();
            writer = new SessionFilesWriter();
            chatRegistrar = new FilesChatRegistrar();
            log.warn("Приложение работает в режиме хранения информации в файлах");
        } else {
            var executor = new DefaultQueryExecutor(config);
            var mapper = new RepositoryMapper();
            sessionsDataReader = new RepositorySessionReader(executor, mapper);
            writer = new RepositorySessionWriter((RepositorySessionReader) sessionsDataReader, executor);
            chatRegistrar = new RepositoryChatRegistrar(executor, (RepositorySessionReader) sessionsDataReader);
            log.info("Приложение работает в режиме хранения информации в базе данных");
        }
        return new SessionsDataProvider(sessionsDataReader, writer);
    }

    private SettingsDataProvider initializeSettingsDataProvider() {
        assert config != null;

        SettingsWriter writer;
        SettingsReader reader;

        if (config.repositoryType() == RepositoryType.FILES) {
            writer = new SettingFilesWriter();
            reader = new SettingFilesReader();
        } else {
            var executor = new DefaultQueryExecutor(config);
            var mapper = new RepositoryMapper();
            writer = new RepositorySettingsWriter(executor, mapper);
            reader = new RepositorySettingsReader(executor, mapper);
        }
        return new SettingsDataProvider(writer, reader);
    }

    private CallbackHandler initializeCallbackHandler() {
        var initializer = new CallbackHandlerInitializer(
                settingsCommand, sender, editor, sessionService, telegramClient, sessionsDataReader);
        return initializer.getCallbackHandler();
    }
}
