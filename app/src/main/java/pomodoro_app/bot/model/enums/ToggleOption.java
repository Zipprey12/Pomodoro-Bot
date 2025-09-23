package pomodoro_app.bot.model.enums;

import lombok.Getter;

@Getter
public enum ToggleOption {
    ON_OFF("Вкл", "Выкл"),
    YES_NO("Да", "Нет");

    private final String positive;
    private final String negative;

    ToggleOption(String option1, String option2) {
        this.positive = option1;
        this.negative = option2;
    }

}
