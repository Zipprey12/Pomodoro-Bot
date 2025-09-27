package pomodoro_app.bot.load;

import lombok.Getter;
import org.telegram.telegrambots.meta.generics.TelegramClient;
import pomodoro_app.bot.model.enums.Callbacks;
import pomodoro_app.bot.model.enums.ReportingPeriod;
import pomodoro_app.bot.services.actions.callbacks.*;
import pomodoro_app.bot.services.actions.callbacks.toggle_parameter.SelectRestTimeEndNotification;
import pomodoro_app.bot.services.actions.callbacks.toggle_parameter.SelectWorkTimerAutoStopping;
import pomodoro_app.bot.services.actions.input.InputProcessingCommand;
import pomodoro_app.bot.services.actions.input.InputRestTime;
import pomodoro_app.bot.services.actions.input.InputWorkingTime;
import pomodoro_app.bot.services.actions.stats.ShowStats;
import pomodoro_app.bot.services.callbacks.CallbackHandler;
import pomodoro_app.bot.services.callbacks.DefaultCallbackHandler;
import pomodoro_app.bot.services.chat_commands.ResettingMessageState;
import pomodoro_app.bot.services.message.MessageEditor;
import pomodoro_app.bot.services.message.MessageSender;
import pomodoro_app.bot.services.sessions.ChatSessionService;
import pomodoro_app.repository.sessions.SessionsDataReader;

import java.util.EnumMap;
import java.util.Map;

public class CallbackHandlerInitializer {
    public static final String SUGGEST_INPUT_REST_TIME_MESSAGE =
            """
                    ⏰ <b>Укажите длительность рабочего периода</b>
                    
                    🔍 <u>Формат ввода</u>: минуты (с возможностью указания секунд через точку)
                    
                    💡 <i>Например: 25,5 (25 минут 30 секунд)</i>
                    """;
    public static final String SUGGEST_INPUT_WORKING_TIME_MESSAGE =
            """
                    ⏰ <b>Укажите длительность перерыва</b>
                    
                    🔍 <u>Формат ввода</u>: минуты (с возможностью указания секунд через точку)
                    
                    💡 <i>Например: 5,5 (5 минут 30 секунд)</i>
                    """;
    @Getter
    private final CallbackHandler callbackHandler;

    private final ResettingMessageState resettingAction;
    private final MessageSender sender;
    private final MessageEditor editor;
    private final ChatSessionService sessionService;
    private final TelegramClient telegramClient;
    private final SessionsDataReader reader;


    public CallbackHandlerInitializer(ResettingMessageState action, MessageSender sender, MessageEditor editor,
                                      ChatSessionService service, TelegramClient telegramClient,
                                      SessionsDataReader reader) {
        resettingAction = action;
        this.sender = sender;
        this.editor = editor;
        sessionService = service;
        this.telegramClient = telegramClient;
        this.reader = reader;
        callbackHandler = initializeHandler();
    }

    private CallbackHandler initializeHandler() {
        var map = new EnumMap<Callbacks, MaybeInaccessibleMessageAction>(Callbacks.class);
        map.put(Callbacks.CHANGE_SETTINGS, new ChangeSettings(editor));
        map.put(Callbacks.TOGGLE_TIMER_AUTOSTOP, new SelectWorkTimerAutoStopping(editor));
        map.put(Callbacks.TOGGLE_REST_TIME_END_NOTIFICATION, new SelectRestTimeEndNotification(editor));

        addChangeSettingCallbacks(map);
        addInputCallbacks(map);
        addStatsCallbacks(map);

        return new DefaultCallbackHandler(telegramClient, map);
    }

    private void addChangeSettingCallbacks(Map<Callbacks, MaybeInaccessibleMessageAction> map) {

        map.put(Callbacks.ON_TIMER_AUTO_STOP,
                new ChangeTimerAutoStop(sessionService, resettingAction, true));
        map.put(Callbacks.OFF_TIMER_AUTO_STOP,
                new ChangeTimerAutoStop(sessionService, resettingAction, false));
        map.put(Callbacks.ON_REST_TIME_END_NOTIFICATION,
                new ChangeRestTimeEndNotification(sessionService, resettingAction, true));
        map.put(Callbacks.OFF_REST_TIME_END_NOTIFICATION,
                new ChangeRestTimeEndNotification(sessionService, resettingAction, false));
    }

    private void addInputCallbacks(Map<Callbacks, MaybeInaccessibleMessageAction> map) {
        var inputRest = createSuggestInput(
                SUGGEST_INPUT_REST_TIME_MESSAGE, new InputRestTime(sessionService, sender));
        var inputWorkingTime = createSuggestInput(
                SUGGEST_INPUT_WORKING_TIME_MESSAGE, new InputWorkingTime(sessionService, sender));

        map.put(Callbacks.CHANGE_REST_TIME, inputRest);
        map.put(Callbacks.CHANGE_WORKING_TIME, inputWorkingTime);
    }

    private void addStatsCallbacks(Map<Callbacks, MaybeInaccessibleMessageAction> map) {
        map.put(Callbacks.SHOW_DAY_STATS, new ShowStats(editor, ReportingPeriod.DAY, reader));
        map.put(Callbacks.SHOW_WEEK_STATS, new ShowStats(editor, ReportingPeriod.WEEK, reader));
        map.put(Callbacks.SHOW_MONTH_STATS, new ShowStats(editor, ReportingPeriod.MONTH, reader));
        map.put(Callbacks.SHOW_30_DAYS_STATS, new ShowStats(editor, ReportingPeriod.LAST_30, reader));
    }

    private SuggestInput createSuggestInput(String description, InputProcessingCommand command) {
        return new SuggestInput(description, command, sender, sessionService);
    }
}
