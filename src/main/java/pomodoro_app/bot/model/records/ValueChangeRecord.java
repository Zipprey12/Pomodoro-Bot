package pomodoro_app.bot.model.records;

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

    @Override
    public boolean equals(Object object) {
        if (object == null || object.getClass() != getClass()) {
            return false;
        }
        return ((ValueChangeRecord<?>) object).getValue().equals(value);
    }

    @Override
    public int hashCode() {
        return super.hashCode();
    }
}
