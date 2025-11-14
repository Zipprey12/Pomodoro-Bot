package pomodoro_app.repository.sessions.files;

import pomodoro_app.bot.model.Period;
import pomodoro_app.bot.model.WorkingSession;
import pomodoro_app.repository.sessions.SessionsDataReader;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.time.LocalDate;
import java.util.LinkedList;
import java.util.List;

import static pomodoro_app.repository.files.UserFilesGenerator.*;

public class SessionFilesReader implements SessionsDataReader {
    @Override
    public List<Period> getWorkingPeriods(long chatId, LocalDate date) {
        var filePath = getSessionFilePath(chatId, date, false);
        if (filePath == null || !Files.exists(filePath)) {
            return List.of();
        }
        return read(filePath, date);
    }

    @Override
    public WorkingSession getWorkingSession(long chatId, LocalDate date) {
        var periods = getWorkingPeriods(chatId, date);
        var session = new WorkingSession(date, chatId);
        session.addPeriods(periods);
        return session;
    }

    @Override
    public List<WorkingSession> getWorkingSessions(long chatId, LocalDate startDate, LocalDate endDate) {
        var directoryPath = getSessionDirectoryPath(chatId, false);
        if (directoryPath == null) {
            return List.of();
        }

        List<WorkingSession> sessions = new LinkedList<>();
        try (var list = Files.list(directoryPath)) {
            list.filter(Files::isRegularFile)
                    .forEach(path ->
                    {
                        LocalDate date = getDateByFileName(path.getFileName().toString());
                        if (date == null) {
                            return;
                        }
                        if (!date.isBefore(startDate) && !date.isAfter(endDate)) {
                            var session = createSession(path, date, chatId);
                            sessions.add(session);
                        }
                    });
        } catch (IOException e) {
            System.out.println("Не удалось прочитать файлы.");
            e.printStackTrace();
            return List.of();
        }

        return sessions;
    }

    private WorkingSession createSession(Path filePath, LocalDate date, long chatId) {
        var periods = read(filePath, date);
        if (periods.isEmpty()) {
            return null;
        }
        var session = new WorkingSession(date, chatId);
        session.addPeriods(periods);
        return session;
    }

    private List<Period> read(Path filePath, LocalDate date) {
        List<Period> periods = new LinkedList<>();
        List<String> lines;
        try {
            lines = Files.readAllLines(filePath);
        } catch (Exception e) {
            System.out.println("Не удалось прочитать файл " + filePath);
            e.printStackTrace();
            return List.of();
        }

        for (var line : lines) {
            var period = SessionFilesDataFormatter.tryParsePeriod(line, date);
            if (period != null) {
                periods.add(period);
            }
        }
        return periods;
    }
}
