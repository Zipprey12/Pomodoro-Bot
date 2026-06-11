package pomodoro_app.repository.sessions;

public interface ChatRegistrar {

    void registerIfAbsent(long chatId);

}
