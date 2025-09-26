package pomodoro_app.bot.model;

import lombok.Getter;
import lombok.Setter;

public class ValueChangeRecord<T> {
    @Setter
    @Getter
    private T value;
    @Getter
    private T previousValue;

    public ValueChangeRecord(T value) {
        this.value = value;
        previousValue = value;
    }

    public boolean isChanged() {
        return !previousValue.equals(value);
    }

    public void confirm() {
        previousValue = value;
    }
}
