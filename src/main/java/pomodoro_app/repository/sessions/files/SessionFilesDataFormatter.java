package pomodoro_app.repository.sessions.files;

import pomodoro_app.bot.model.Period;
import pomodoro_app.bot.model.enums.PeriodType;
import pomodoro_app.repository.files.FilesDataFormatter;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.LocalTime;
import java.util.EnumMap;
import java.util.HashMap;
import java.util.Map;

import static pomodoro_app.utils.DateFormatUtil.RU_ADVANCED_TIME_FORMAT;

public class SessionFilesDataFormatter extends FilesDataFormatter {
    public static final String PERIOD_DATA_PATTERN = "%1$s,%2$s,%3$S\n";
    public static final int TYPE_INDEX = 0;
    public static final int START_INDEX = 1;
    public static final int END_INDEX = 2;

    private static final Map<PeriodType, String> textByType;
    private static final Map<String, PeriodType> typeByText;

    static {
        textByType = new EnumMap<>(PeriodType.class);
        fillTextByType();
        typeByText = new HashMap<>();
        fillTypeByText();
    }

    public static String format(Period value) {
        var type = textByType.get(value.getPeriodType());
        var start = format(value.getStartTime());
        var end = format(value.getEndTime());

        return String.format(PERIOD_DATA_PATTERN.formatted(type, start, end));
    }

    public static String format(LocalDate value) {
        return value.format(RU_ADVANCED_TIME_FORMAT);
    }

    public static String format(LocalDateTime time) {
        return time.format(RU_ADVANCED_TIME_FORMAT);
    }

    public static Period tryParsePeriod(String value, LocalDate date) {
        var parts = value.split(",", 3);
        var type = tryParsePeriodType(parts[TYPE_INDEX]);
        if (type == null) {
            return null;
        }

        LocalTime startTime = tryParseTime(parts[START_INDEX]);
        LocalTime endTime = tryParseTime(parts[END_INDEX]);
        if (startTime == null || endTime == null) {
            return null;
        }
        var start = LocalDateTime.of(date, startTime);
        var end = LocalDateTime.of(date, endTime);

        var period = new Period(start, end);
        period.setPeriodType(type);
        return period;
    }

    public static PeriodType tryParsePeriodType(String value) {
        if (typeByText.containsKey(value)) {
            return typeByText.get(value);
        }
        return null;
    }

    private static void fillTextByType() {
        textByType.put(PeriodType.CANCEL, "cancel");
        textByType.put(PeriodType.PAUSE, "pause");
        textByType.put(PeriodType.WORK, "work");
    }

    private static void fillTypeByText() {
        for (var pair : textByType.entrySet()) {
            var text = pair.getValue();
            var type = pair.getKey();
            typeByText.put(text, type);
        }
    }

    private static LocalTime tryParseTime(String value) {
        try {
            return LocalTime.parse(value, RU_ADVANCED_TIME_FORMAT);
        } catch (Exception e) {
            return null;
        }
    }
}
