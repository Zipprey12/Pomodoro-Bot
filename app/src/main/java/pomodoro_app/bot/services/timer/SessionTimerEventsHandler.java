package pomodoro_app.bot.services.timer;

import lombok.Getter;
import lombok.Setter;
import pomodoro_app.bot.model.enums.EventExecutionTime;
import pomodoro_app.bot.services.actions.timer.Cancelling;
import pomodoro_app.bot.services.actions.timer.TimerAction;

import java.util.EnumMap;
import java.util.HashMap;
import java.util.Map;

public class SessionTimerEventsHandler {
    private final Map<EventExecutionTime, Map<String, TimerAction>> actions = new EnumMap<>(EventExecutionTime.class);

    @Getter
    @Setter
    private long chatId = -1;

    public SessionTimerEventsHandler() {
        initMaps();
    }

    public SessionTimerEventsHandler(long chatId) {
        initMaps();
        this.chatId = chatId;
    }

    public SessionTimerEventsHandler(SessionTimerEventsHandler original) {
        chatId = original.chatId;
        initMaps();
        original.actions.forEach((type, map)
                -> actions.get(type).putAll(map));
    }

    private void initMaps() {
        actions.put(EventExecutionTime.END, new HashMap<>());
        actions.put(EventExecutionTime.CANCEL, new HashMap<>());
        actions.put(EventExecutionTime.START, new HashMap<>());
        actions.put(EventExecutionTime.STOP, new HashMap<>());
    }

    public TimerAction getAction(EventExecutionTime time, String key) {
        return actions.get(time).get(key);
    }

    public void addAction(EventExecutionTime type, TimerAction action) {
        actions.get(type).put(action.getKey(), action);
    }

    public void removeAction(EventExecutionTime executionTime, String key) {
        var action = actions.get(executionTime).get(key);
        if (action == null) {
            return;
        }
        if (action instanceof Cancelling cancelling) {
            cancelling.cancel();
        }
        actions.get(executionTime).remove(key);
    }

    public void doActions(EventExecutionTime type, Timer timer) {
        invoke(timer, actions.get(type));
    }

    private void invoke(Timer timer, Map<String, TimerAction> actions) {
        if (chatId == -1) {
            return;
        }
        for (var action : actions.values()) {
            action.invoke(chatId, timer);
        }
    }
}
