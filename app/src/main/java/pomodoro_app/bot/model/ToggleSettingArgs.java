package pomodoro_app.bot.model;

import pomodoro_app.bot.model.enums.Callbacks;
import pomodoro_app.bot.model.enums.ToggleOption;

public record ToggleSettingArgs(
                                Callbacks positiveAnswer,
                                Callbacks negativeAnswer,
                                String message,
                                ToggleOption toggleOption) {
}
