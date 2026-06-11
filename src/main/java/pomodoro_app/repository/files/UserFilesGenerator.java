package pomodoro_app.repository.files;

import lombok.experimental.UtilityClass;
import lombok.extern.slf4j.Slf4j;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.time.LocalDate;

import static pomodoro_app.utils.DateFormatUtil.RU_DATE_FORMAT;

@Slf4j
@UtilityClass
public class UserFilesGenerator {
    private static final String USERS_DATA_FOLDER_PATH = "Telegram_API/files/";
    private static final Path SESSIONS_CHAT_PATH = Paths.get(USERS_DATA_FOLDER_PATH);
    private static final String WORKING_SESSIONS_DIRECTORY_NAME = "working_sessions";
    private static final String SETTINGS_FILE_NAME = "settings.csv";

    public static Path getSessionFilePath(long chatId, LocalDate date, boolean createIfMissing) {
        var directory = getSessionDirectoryPath(chatId, createIfMissing);
        if (directory == null) {
            return null;
        }
        String fileName = createFileName(date);
        var fullPath = directory.resolve(fileName);
        if (!Files.exists(fullPath)) {
            if (!createIfMissing) {
                return null;
            }
            var parentDir = fullPath.getParent();
            try {
                if (parentDir != null && !Files.exists(parentDir)) {
                    Files.createDirectories(parentDir);
                }
                Files.createFile(fullPath);
            } catch (IOException e) {
                log.error("Не удалось создать файл {}", fullPath.getFileName());
                return null;
            }
        }
        return fullPath;
    }

    public static Path getSettingsFilePath(long chatId, boolean createIfMissing) {
        return createPath(createSettingsPath(chatId), createIfMissing);
    }

    public static Path getSessionDirectoryPath(long chatId, boolean createIfMissing) {
        return createPath(createWorkingSessionsDirectoryPath(chatId), createIfMissing);
    }

    public static LocalDate getDateByFileName(String fileName) {
        var index = fileName.lastIndexOf('.');
        if (index == -1) {
            return null;
        }
        var dateString = fileName.substring(0, index);
        LocalDate date;
        try {
            date = LocalDate.parse(dateString, RU_DATE_FORMAT);
        } catch (Exception e) {
            return null;
        }
        return date;
    }

    private static Path createPath(Path path, boolean createIfMissing) {
        try {
            boolean exists = Files.exists(path);
            if (!exists) {
                if (!createIfMissing) {
                    return null;
                }
                ensureDirectoriesExist(path);
            }
            return path;
        } catch (Exception e) {
            log.error("Не удалось создать путь: {}", path, e);
            return null;
        }
    }

    private static void ensureDirectoriesExist(Path path) throws IOException {
        if (path.toString().endsWith(".csv")) {
            Path parent = path.getParent();
            if (parent != null && !Files.exists(parent)) {
                Files.createDirectories(parent);
            }
            Files.createFile(path);
        } else {
            Files.createDirectories(path);
        }
    }

    private static String createFileName(LocalDate date) {
        return date.format(RU_DATE_FORMAT) + ".csv";
    }

    private static Path createWorkingSessionsDirectoryPath(long chatId) {
        return SESSIONS_CHAT_PATH.resolve(String.valueOf(chatId)).resolve(WORKING_SESSIONS_DIRECTORY_NAME);
    }

    private static Path createSettingsPath(long chatId) {
        return SESSIONS_CHAT_PATH.resolve(String.valueOf(chatId)).resolve(SETTINGS_FILE_NAME);
    }
}