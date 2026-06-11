package pomodoro_app.bot.services.sessions;

import lombok.extern.slf4j.Slf4j;
import pomodoro_app.bot.model.enums.EventExecutionTime;
import pomodoro_app.bot.model.enums.SettingTypes;
import pomodoro_app.bot.model.records.SettingRecord;
import pomodoro_app.bot.model.records.ValueChangeRecord;
import pomodoro_app.bot.model.settings.SessionSettings;
import pomodoro_app.bot.services.actions.timer.*;
import pomodoro_app.bot.services.message.MessageSender;
import pomodoro_app.bot.services.timer.SessionTimerEventsHandler;
import pomodoro_app.repository.images.ImagesProvider;

import java.time.Duration;
import java.util.HashMap;
import java.util.Map;

@Slf4j
public class SessionEventsHandlerFactory {
    public static final String ILLEGAL_TYPE_CAST_MESSAGE = "Ошибка преобразования типа параметра Setting";

    private final Map<Long, ChatSessionEventHandler> chatSessionEventHandlers = new HashMap<>();
    private final MessageSender sender;
    private final SessionTimerEventsHandler defaultTimerEventsHandler;
    private final ImagesProvider imagesProvider;

    public SessionEventsHandlerFactory(SessionSettings defaultSettings, MessageSender sender,
                                       ImagesProvider imagesProvider) {
        this.sender = sender;
        this.imagesProvider = imagesProvider;
        this.defaultTimerEventsHandler = createTimerEventsHandler(defaultSettings, -1);
    }

    public ChatSessionEventHandler getHandler(long chatId) {
        return chatSessionEventHandlers.get(chatId);
    }

    public ChatSessionEventHandler createNewHandler(SessionSettings settings, long chatId) {
        ChatSessionEventHandler handler;
        if (settings.isDefault()) {
            handler = createDefaultHandler(chatId);
        } else {
            handler = createHandler(settings, chatId);
        }

        chatSessionEventHandlers.put(chatId, handler);
        return handler;
    }

    public void update(long chatId, SessionSettings settings) {
        var handler = chatSessionEventHandlers.get(chatId);
        if (handler == null) {
            throw new IllegalStateException("Для переданного chatId обработчик не проинициализирован");
        }
        var timerHandler = handler.getTimerEventsHandler();
        processChangedSettings(settings, timerHandler);
    }

    private void processChangedSettings(SessionSettings settings, SessionTimerEventsHandler handler) {
        settings.getChangedSettings().forEach(setting ->
                processSetting(setting, handler, settings));
    }

    private void processSetting(SettingRecord<?> setting, SessionTimerEventsHandler handler,
                                SessionSettings settings) {
        switch (setting.getType()) {
            case REST_DURATION -> changeRestTime(setting, handler);
            case AUTO_STOP_WORK -> {
                boolean autoStop = (boolean) setting.getValue();
                setStopWhenWorkEnd(autoStop, handler);
            }
            case REST_END_NOTIFICATION -> setNotifyRestEnd(settings, handler);
            default -> log.debug("Вызвано изменение параметра {}", setting.getType());
        }
    }

    private void changeRestTime(ValueChangeRecord<?> restTime, SessionTimerEventsHandler timerHandler) {
        if (!(restTime.getValue() instanceof Duration newTime)) {
            throw new IllegalArgumentException(ILLEGAL_TYPE_CAST_MESSAGE);
        }
        var key = SendRestTimeEndNotification.TYPE.getValue();
        var action = timerHandler.getAction(EventExecutionTime.STOP, key);
        if (action != null) {
            ((SendRestTimeEndNotification) action).setRestDuration(newTime);
        }
    }

    private ChatSessionEventHandler createHandler(SessionSettings settings, long chatId) {
        var timerEventsHandler = createTimerEventsHandler(settings, chatId);
        return new ChatSessionEventHandler(chatId, timerEventsHandler);
    }

    private SessionTimerEventsHandler createTimerEventsHandler(SessionSettings settings, long chatId) {
        var timerEventsHandler = new SessionTimerEventsHandler(chatId);
        fillTimerActions(settings, timerEventsHandler);
        return timerEventsHandler;
    }

    private void fillTimerActions(SessionSettings settings, SessionTimerEventsHandler eventsHandler) {
        setStopWhenWorkEnd(settings.getValue(SettingTypes.AUTO_STOP_WORK), eventsHandler);
        setNotifyRestEnd(settings, eventsHandler);
    }

    private void setStopWhenWorkEnd(boolean value, SessionTimerEventsHandler eventsHandler) {
        if (value) {
            onStopWhenWorkEnd(eventsHandler);
        } else {
            offStopWhenWorkEnd(eventsHandler);
        }
    }

    private void setNotifyRestEnd(SessionSettings settings, SessionTimerEventsHandler eventsHandler) {
        boolean value = settings.getValue(SettingTypes.REST_END_NOTIFICATION);
        if (value) {
            addNotifyAfterRestEnd(eventsHandler, settings);
        } else {
            removeNotifyAfterRestEnd(eventsHandler);
        }
    }

    private void onStopWhenWorkEnd(SessionTimerEventsHandler handler) {
        handler.addAction(EventExecutionTime.END, new SendRestStartedNotification(sender));
        handler.addAction(EventExecutionTime.END, new StopTimer());

        handler.removeAction(EventExecutionTime.END, SendRestNeedNotification.TYPE.getValue());
    }

    private void offStopWhenWorkEnd(SessionTimerEventsHandler handler) {
        handler.addAction(EventExecutionTime.END, new SendRestNeedNotification(sender));

        handler.removeAction(EventExecutionTime.END, SendRestStartedNotification.TYPE.getValue());
        handler.removeAction(EventExecutionTime.END, StopTimer.TYPE.getValue());
    }

    private void addNotifyAfterRestEnd(SessionTimerEventsHandler handler, SessionSettings settings) {
        Duration delay = settings.getValue(SettingTypes.REST_DURATION);
        var notification = new SendRestTimeEndNotification(sender, imagesProvider, delay);

        handler.addAction(EventExecutionTime.STOP, notification);
        CancelTimerAction actionCancel = new CancelTimerAction(notification);
        handler.addAction(EventExecutionTime.START, actionCancel);
        handler.addAction(EventExecutionTime.CANCEL, actionCancel);
    }

    private void removeNotifyAfterRestEnd(SessionTimerEventsHandler handler) {
        handler.removeAction(EventExecutionTime.STOP, SendRestTimeEndNotification.TYPE.getValue());
        var key = CancelTimerAction.createKey(SendRestTimeEndNotification.TYPE.getValue());
        handler.removeAction(EventExecutionTime.START, key);
        handler.removeAction(EventExecutionTime.CANCEL, key);
    }

    private ChatSessionEventHandler createDefaultHandler(long chatId) {
        var copy = new SessionTimerEventsHandler(defaultTimerEventsHandler);
        copy.setChatId(chatId);
        return new ChatSessionEventHandler(chatId, copy);
    }
}