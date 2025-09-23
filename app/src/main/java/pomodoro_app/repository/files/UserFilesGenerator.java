package pomodoro_app.repository.files;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.time.LocalDate;

import static pomodoro_app.utils.DateFormatUtil.RU_DATE_FORMAT;

public class UserFilesGenerator {
    private static final String USERS_DATA_FOLDER_PATH = "src/main/resources/chat_sessions";
    private static final Path SESSIONS_CHAT_PATH = Paths.get(USERS_DATA_FOLDER_PATH);
    private static final String WORKING_SESSIONS_DIRECTORY_NAME = "working_sessions";
    private static final String SETTINGS_FILE_NAME = "settings.csv";

    private UserFilesGenerator() {
    }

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
            try {
                Files.createFile(fullPath);
            } catch (IOException e) {
                System.out.println("Не удалось создать файл " + fullPath.getFileName());
                return null;
            }
        }
        return fullPath;
    }

    public static Path getSettingsFilePath(long chatId, boolean createIfMissing) {
        try {
            var path = createSettingsPath(chatId);
            boolean isExist = Files.exists(path);
            if (!isExist) {
                if (!createIfMissing) {
                    return null;
                }
                Files.createFile(path);
            }
            return path;
        } catch (Exception e) {
            System.out.println("Не удалось создать файл для хранения настроек: " + chatId);
            e.printStackTrace();
            return null;
        }
    }

    public static Path getSessionDirectoryPath(long chatId, boolean createIfMissing) {
        try {
            var directoryPath = createWorkingSessionsDirectoryPath(chatId);
            boolean isExist = Files.exists(directoryPath);
            if (!isExist) {
                if (!createIfMissing) {
                    return null;
                }
                Files.createDirectories(directoryPath);
            }
            return directoryPath;
        } catch (IOException e) {
            System.out.println("Не удалось создать папку для хранения данных чата: " + chatId);
            e.printStackTrace();
            return null;
        }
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