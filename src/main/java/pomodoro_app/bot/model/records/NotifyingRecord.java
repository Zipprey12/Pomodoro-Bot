package pomodoro_app.bot.model.records;

import lombok.Getter;
import lombok.Setter;

public class NotifyingRecord<T> extends ValueChangeRecord<T> {

    @Getter
    @Setter
    private RecordChangeObserver observer;

    public NotifyingRecord(T value) {
        super(value);
    }

    public NotifyingRecord(T value, RecordChangeObserver observer) {
        super(value);
        this.observer = observer;
    }

    @Override
    public void setValue(T value) {
        if (!getPreviousValue().equals(value)) {
            super.setValue(value);
            if (observer != null) {
                observer.handleChange(this);
            }
        }
    }

    @Override
    public void confirm() {
        super.confirm();
        if (observer != null) {
            observer.handleConfirm(this);
        }
    }
}
