package pomodoro_app.repository.sessions.files;

import pomodoro_app.bot.model.Period;
import pomodoro_app.repository.sessions.SessionsDataWriter;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.StandardOpenOption;
import java.time.LocalDate;

import static pomodoro_app.repository.files.UserFilesGenerator.*;
import static pomodoro_app.repository.sessions.files.SessionFilesDataFormatter.format;

public class SessionFilesWriter implements SessionsDataWriter {
    public static final java.time.Period FILES_EXISTING_PERIOD = java.time.Period.ofMonths(1);

    public void write(long chatId, Period period) {
        var startTime = period.getStartTime();
        var startDate = startTime.toLocalDate();
        String start = format(startTime);
        String end = format(period.getEndTime());

        var filePath = getSessionFilePath(chatId, startDate, false);
        if (filePath == null) {
            removeOldFiles(chatId);
            filePath = getSessionFilePath(chatId, startDate, true);
        }
        if (filePath == null) {
            System.out.println("Не удалось записать сессию " + chatId + " " + start);
            return;
        }
        addPeriod(period, filePath);
        System.out.printf("Добавлен период. Начало: %s%nКонец: %s%n", start, end);
    }

    private void removeOldFiles(long chatId) {
        var directoryPath = getSessionDirectoryPath(chatId, false);
        if (directoryPath == null) {
            return;
        }

        LocalDate currentDate = LocalDate.now();
        LocalDate minDate = currentDate.minus(FILES_EXISTING_PERIOD);
        try (var list = Files.list(directoryPath)) {
            list.filter(Files::isRegularFile)
                    .forEach(path -> {
                        LocalDate date = getDateByFileName(path.getFileName().toString());
                        if (date == null) {
                            return;
                        }
                        if (date.isBefore(minDate)) {
                            var fileName = path.getFileName();
                            try {
                                Files.delete(path);
                            } catch (IOException e) {
                                System.out.println("Не удалось удалить " + fileName);
                            }
                            System.out.println("Файл + " + fileName + " удален");
                        }
                    });
        } catch (Exception e) {
            System.out.println("Не удалось удалить старые файлы!");
            e.printStackTrace();
        }
    }

    private void addPeriod(Period period, Path filePath) {
        String text = format(period);
        try {
            Files.writeString(filePath, text, StandardOpenOption.APPEND);
        } catch (IOException e) {
            System.out.println("Не удалось записать период");
        }
    }
}
