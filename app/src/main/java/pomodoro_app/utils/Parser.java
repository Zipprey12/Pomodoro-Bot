package pomodoro_app.utils;

import java.time.Duration;
import java.util.Optional;
import java.util.function.Function;

public class Parser {
    private Parser() {
    }

    public static Optional<Double> parseDouble(String string) {
        return safeParse(string, Double::parseDouble);
    }

    public static Optional<Duration> parseDuration(String string) {
        return safeParse(string, Duration::parse);
    }

    public static Optional<Boolean> parseBoolean(String string) {
        return safeParse(string, Boolean::parseBoolean);
    }

    private static <T> Optional<T> safeParse(String string, Function<String, T> parser) {
        try {
            return Optional.of(parser.apply(string));
        } catch (Exception e) {
            return Optional.empty();
        }
    }
}
