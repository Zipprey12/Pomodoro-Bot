package pomodoro_app.bot.model.enums;

import lombok.Getter;

@Getter
public enum Callbacks {
    CHANGE_SETTINGS("change_settings"),
    CHANGE_WORKING_TIME("change_working_time"),
    CHANGE_REST_TIME("change_rest_time"),
    TOGGLE_TIMER_AUTOSTOP("change_timer_auto_stop"),
    ON_TIMER_AUTO_STOP("on_timer_auto_stop"),
    OFF_TIMER_AUTO_STOP("off_timer_auto_stop"),
    TOGGLE_REST_TIME_END_NOTIFICATION("change_show_rest_time_end_notification"),
    ON_REST_TIME_END_NOTIFICATION("on_rest_time_end_notification"),
    OFF_REST_TIME_END_NOTIFICATION("off_rest_time_end_notification"),
    SHOW_DAY_STATS("show_day_stats"),
    SHOW_WEEK_STATS("show_week_stats"),
    SHOW_MONTH_STATS("show_month_stats"),
    SHOW_30_DAYS_STATS("show_30_days_stats");

    private final String value;

    Callbacks(String value) {
        this.value = value;
    }

}
