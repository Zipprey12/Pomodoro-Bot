package pomodoro_app.repository.settings.files;

import lombok.extern.slf4j.Slf4j;
import pomodoro_app.bot.model.settings.SessionSettings;
import pomodoro_app.bot.model.settings.SessionSettingsBuilder;
import pomodoro_app.repository.files.FilesDataFormatter;
import pomodoro_app.repository.settings.SettingsReader;

import java.nio.file.Files;
import java.util.List;

import static pomodoro_app.repository.files.UserFilesGenerator.getSettingsFilePath;
import static pomodoro_app.repository.settings.files.SettingFilesFormatter.*;

@Slf4j
public class SettingFilesReader implements SettingsReader {
    private final SessionSettingsBuilder settingsBuilder = new SessionSettingsBuilder();

    @Override
    public SessionSettings readSettings(long chatId) {
        var filePath = getSettingsFilePath(chatId, false);
        if (filePath == null) {
            return null;
        }

        List<String> lines;
        try {
            lines = Files.readAllLines(filePath);
        } catch (Exception e) {
            log.error("Не удалось прочитать файл {}", filePath, e);
            return null;
        }

        if (lines.size() < SETTINGS_COUNT) {
            return null;
        }

        return createSettings(chatId, lines);
    }

    private SessionSettings createSettings(long chatId, List<String> lines) {
        var workingTimeString = lines.get(WORKING_TIME_INDEX);
        var restTimeString = lines.get(REST_TIME_INDEX);
        var notifyRestEndString = lines.get(NOTIFY_REST_END_INDEX);
        var stopWhenEndString = lines.get(STOP_WHEN_WORK_END_INDEX);

        var workingTime = FilesDataFormatter.tryGetDuration(workingTimeString);
        var restTime = FilesDataFormatter.tryGetDuration(restTimeString);
        var notifyRestEnd = FilesDataFormatter.tryGetBoolean(notifyRestEndString);
        var stopWhenEnd = FilesDataFormatter.tryGetBoolean(stopWhenEndString);

        var settings = settingsBuilder
                .setWorkingTime(workingTime)
                .setRestTime(restTime)
                .setAutoStop(stopWhenEnd)
                .setNotifyRestEnd(notifyRestEnd)
                .build(false);

        settings.setChatId(chatId);
        return settings;
    }
}
