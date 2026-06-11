package pomodoro_app.bot.model.records;

import java.util.Collections;
import java.util.HashSet;
import java.util.Set;

@SuppressWarnings("java:S1452")
public abstract class RecordChangeObserver {
    private final HashSet<ValueChangeRecord<?>> records = new HashSet<>();

    public Set<ValueChangeRecord<?>> getAll() {
        return Collections.unmodifiableSet(records);
    }

    public Set<ValueChangeRecord<?>> getChangedRecords() {
        return Collections.unmodifiableSet(records);
    }

    public void handleChange(ValueChangeRecord<?> valueChangeRecord) {
        if (!valueChangeRecord.isChanged()) {
            records.remove(valueChangeRecord);
            return;
        }
        records.add(valueChangeRecord);
    }

    public void handleConfirm(ValueChangeRecord<?> valueChangeRecord) {
        records.remove(valueChangeRecord);
    }
}
