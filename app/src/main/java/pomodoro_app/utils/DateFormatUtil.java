package pomodoro_app.utils;

import java.time.Duration;
import java.time.format.DateTimeFormatter;

public class DateFormatUtil {
    public static final String RU_DATE_PATTERN = "dd.MM.yyyy";
    public static final String RU_TIME_PATTERN = "HH:mm:ss";
    public static final String RU_ADVANCED_TIME_PATTERN = "HH:mm:ss.SSS";

    public static final DateTimeFormatter RU_DATE_FORMAT = DateTimeFormatter.ofPattern(RU_DATE_PATTERN);
    public static final DateTimeFormatter RU_TIME_FORMAT = DateTimeFormatter.ofPattern(RU_TIME_PATTERN);
    public static final DateTimeFormatter RU_ADVANCED_TIME_FORMAT = DateTimeFormatter.ofPattern(RU_ADVANCED_TIME_PATTERN);

    private DateFormatUtil() {
    }

    public static String formatDuration(Duration duration) {
        return duration.toString()
                .replaceFirst("PT", "")
                .replace("H", " часов ")
                .replace("M", " минут ")
                .replace("S", " секунд");
    }

    public static String roundedFormatDuration(Duration duration) {
        int seconds = (int) duration.getSeconds();
        int hours = seconds / 3600;
        seconds -= hours * 3600;

        int minutes = seconds / 60;
        seconds -= minutes * 60;

        StringBuilder result = new StringBuilder();
        if (hours > 0) {
            result.append(hours).append(" ").append(getHourForm(hours)).append(" ");
        }
        if (minutes > 0) {
            result.append(minutes).append(" ").append(getMinuteForm(minutes)).append(" ");
        }
        result.append(seconds).append(" ").append(getSecondForm(seconds));

        return result.toString();
    }

    private static String getHourForm(int hours) {
        if (hours % 100 >= 5 && hours % 100 <= 20) return "часов";
        return switch (hours % 10) {
            case 1 -> "час";
            case 2, 3, 4 -> "часа";
            default -> "часов";
        };
    }

    private static String getMinuteForm(int minutes) {
        if (minutes % 100 >= 5 && minutes % 100 <= 20) return "минут";
        return switch (minutes % 10) {
            case 1 -> "минута";
            case 2, 3, 4 -> "минуты";
            default -> "минут";
        };
    }

    private static String getSecondForm(int seconds) {
        if (seconds % 100 >= 5 && seconds % 100 <= 20) return "секунд";
        return switch (seconds % 10) {
            case 1 -> "секунда";
            case 2, 3, 4 -> "секунды";
            default -> "секунд";
        };
    }
}
