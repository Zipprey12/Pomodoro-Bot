package pomodoro_app.repository.sessions.database;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import pomodoro_app.repository.database.QueryBuilder;
import pomodoro_app.repository.database.RepositoryQueryExecutor;
import pomodoro_app.repository.database.table.enums.Chats;
import pomodoro_app.repository.sessions.ChatRegistrar;

@Slf4j
@RequiredArgsConstructor
public class RepositoryChatRegistrar implements ChatRegistrar {

    private static final String INSERT_CHAT_SQL =
            new QueryBuilder().buildInsertPart(Chats.ID);

    private final RepositoryQueryExecutor executor;
    private final RepositorySessionReader reader;

    @Override
    public void registerIfAbsent(long chatId) {
        if (reader.isChatExist((int) chatId)) {
            return;
        }
        var result = executor.executeUpdate(INSERT_CHAT_SQL, chatId);
        if (result.isEmpty()) {
            log.error("Не удалось зарегистрировать чат {}", chatId);
        }
    }

}
