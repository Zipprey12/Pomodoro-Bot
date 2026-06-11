package pomodoro_app.repository.settings.files;

import lombok.extern.slf4j.Slf4j;
import pomodoro_app.bot.model.settings.SessionSettings;
import pomodoro_app.repository.settings.SettingsWriter;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.StandardOpenOption;

import static pomodoro_app.bot.model.enums.SettingTypes.*;
import static pomodoro_app.repository.files.UserFilesGenerator.getSettingsFilePath;
import static pomodoro_app.repository.settings.files.SettingFilesFormatter.*;

@Slf4j
public class SettingFilesWriter implements SettingsWriter {

    @Override
    public void saveSettings(SessionSettings settings) {
        var text = createText(settings);
        var chatId = settings.getChatId();
        var filePath = getSettingsFilePath(chatId, true);

        if (filePath == null) {
            log.error("Не удалось создать файл настроек");
            return;
        }
        try {
            Files.writeString(filePath, text, StandardOpenOption.TRUNCATE_EXISTING, StandardOpenOption.CREATE);
        } catch (IOException e) {
            log.error("Не удалось переписать настройки");
        }
    }

    public String createText(SessionSettings settings) {
        var restTime = SettingFilesFormatter.format(settings.get(REST_DURATION));
        var workingTime = SettingFilesFormatter.format(settings.get(WORKING_DURATION));
        var notifyRestEnd = SettingFilesFormatter.format(settings.get(REST_END_NOTIFICATION));
        var stopWhenWorkEnd = SettingFilesFormatter.format(settings.get(AUTO_STOP_WORK));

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
