package pomodoro_app.bot.model.enums;

import lombok.Getter;

public enum TimerActionType {
    UNKNOWN("unknown"),
    SEND_REST_STARTED_NOTIFICATION("sendRestStartedNotification"),
    STOP_TIMER("stopTimer"),
    SEND_REST_NEED_NOTIFICATION("sendRestNeedNotification"),
    SEND_REST_TIME_END_NOTIFICATION("sendRestTimeEndNotification");

    @Getter
    private final String value;

    TimerActionType(String value) {
        this.value = value;
    }
}
