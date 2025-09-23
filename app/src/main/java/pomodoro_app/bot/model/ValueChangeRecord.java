package pomodoro_app.bot.model;

import lombok.Getter;

public class ValueChangeRecord<T> {
    @Getter
    private T value;
    @Getter
    private T previousValue;

    public ValueChangeRecord(){

    }

    public ValueChangeRecord(T value) {
        this.value = value;
        previousValue = value;
    }

    public boolean isChanged() {
        return !previousValue.equals(value);
    }

    public void setValue(T value) {
        this.value = value;
    }

    public void confirm() {
        previousValue = value;
    }
}
