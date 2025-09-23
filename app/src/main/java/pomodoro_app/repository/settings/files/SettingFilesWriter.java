package pomodoro_app.repository.settings.files;

import pomodoro_app.bot.model.SessionSettings;
import pomodoro_app.repository.settings.SettingsWriter;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.StandardOpenOption;

import static pomodoro_app.repository.files.UserFilesGenerator.getSettingsFilePath;
import static pomodoro_app.repository.settings.files.SettingFilesFormatter.*;

public class SettingFilesWriter implements SettingsWriter {
    @Override
    public void saveSettings(SessionSettings settings, long chatId) {
        var text = createText(settings);
        var filePath = getSettingsFilePath(chatId, true);

        if (filePath == null) {
            System.out.println("Не удалось создать файл настроек");
            return;
        }
        try {
            Files.writeString(filePath, text, StandardOpenOption.TRUNCATE_EXISTING, StandardOpenOption.CREATE);
        } catch (IOException e) {
            System.out.println("Не удалось переписать настройки");
        }
    }

    public String createText(SessionSettings settings) {
        var restTime = SettingFilesFormatter.format(settings.getRestTime());
        var workingTime = SettingFilesFormatter.format(settings.getWorkingTime());
        var notifyRestEnd = SettingFilesFormatter.format(settings.getNotifyRestEnd());
        var stopWhenWorkEnd = SettingFilesFormatter.format(settings.getStopWhenWorkEnd());

        String[] lines = new String[SETTINGS_COUNT];
        lines[REST_TIME_INDEX] = restTime;
        lines[WORKING_TIME_INDEX] = workingTime;
        lines[NOTIFY_REST_END_INDEX] = notifyRestEnd;
        lines[STOP_WHEN_WORK_END_INDEX] = stopWhenWorkEnd;

        var stringBuilder = new StringBuilder();
        for (String line : lines) {
            stringBuilder.append(line);
            stringBuilder.append("\n");
        }

        return stringBuilder.toString();
    }

}
