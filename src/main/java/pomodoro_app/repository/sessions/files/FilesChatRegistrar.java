package pomodoro_app.repository.sessions.files;

import lombok.extern.slf4j.Slf4j;
import pomodoro_app.repository.sessions.ChatRegistrar;

import java.nio.file.Files;

import static pomodoro_app.repository.files.UserFilesGenerator.getSessionDirectoryPath;

@Slf4j
public class FilesChatRegistrar implements ChatRegistrar {

    @Override
    public void registerIfAbsent(long chatId) {
        var directory = getSessionDirectoryPath(chatId, false);
        if (directory != null && Files.exists(directory)) {
            return;
        }
        var created = getSessionDirectoryPath(chatId, true);
        if (created == null) {
            log.error("Не удалось создать директорию для чата {}", chatId);
        }
    }
}
