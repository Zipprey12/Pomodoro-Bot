package pomodoro_app.repository.files;

import pomodoro_app.utils.Parser;

import java.time.Duration;

public class FilesDataFormatter {
    protected FilesDataFormatter() {
    }

    public static Duration tryGetDuration(String string) {
        var value = Parser.parseDuration(string);
        return value.orElse(null);
    }

    public static boolean tryGetBoolean(String string) {
        var value = Parser.parseBoolean(string);
        return value.orElse(false);
    }

    public static String format(Boolean value) {
        return value.toString();
    }

    public static String format(Duration value) {
        return value.toString();
    }
}
