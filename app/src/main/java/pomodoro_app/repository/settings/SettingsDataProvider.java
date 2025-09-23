package pomodoro_app.repository.settings;

import pomodoro_app.bot.model.SessionSettings;

import java.time.Duration;
import java.time.temporal.ChronoUnit;

public class SettingsDataProvider {
    private final SettingsWriter writer;
    private final SettingsReader reader;

    public SettingsDataProvider(SettingsWriter writer, SettingsReader reader){
        this.writer = writer;
        this.reader = reader;
    }

    public void saveSettings(SessionSettings settings, long chatId){
        if(chatId < 0){
            throw new IllegalArgumentException("Chat id must have positive value");
        }
        writer.saveSettings(settings, chatId);
    }

    public SessionSettings getSettings(long chatId){
        if(chatId < 0){
            throw new IllegalArgumentException("Chat id must have positive value");
        }
        return reader.readSettings(chatId);
    }

    //todo
    public SessionSettings getDefaultSettings() {
        return new SessionSettings(
                true,
                Duration.of(5, ChronoUnit.SECONDS),
                Duration.of(2, ChronoUnit.SECONDS),
                false,
                true
        );
    }
}
