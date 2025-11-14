package pomodoro_app.bot.model.records;

public class NotifyingRecord<T> extends ValueChangeRecord<T> {
    private final RecordChangeObserver observer;

    public NotifyingRecord(T value, RecordChangeObserver observer) {
        super(value);
        this.observer = observer;
    }

    @Override
    public void setValue(T value){
        if(getPreviousValue().equals(value)){
            super.setValue();
            if(observer != null){
                observer.handleChange(this);
            }
        }
    }

    @Override
    public void confirm() {
        super.confirm();
        if(observer != null){
            observer.handleConfirm(this);
        }
    }
}
