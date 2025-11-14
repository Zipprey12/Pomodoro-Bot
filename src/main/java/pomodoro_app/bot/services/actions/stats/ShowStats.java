package pomodoro_app.bot.services.actions.stats;

import org.telegram.telegrambots.meta.api.methods.updatingmessages.EditMessageText;
import org.telegram.telegrambots.meta.api.objects.message.MaybeInaccessibleMessage;
import pomodoro_app.bot.model.enums.ReportingPeriod;
import pomodoro_app.bot.services.actions.callbacks.MaybeInaccessibleMessageAction;
import pomodoro_app.bot.services.message.MessageEditor;
import pomodoro_app.repository.sessions.SessionsDataReader;
import pomodoro_app.utils.TimeUtil;

import java.time.LocalDate;

public class ShowStats implements MaybeInaccessibleMessageAction {
    private final ReportingPeriod period;
    private final SessionsDataReader reader;
    private final MessageEditor editor;

    public ShowStats(MessageEditor editor, ReportingPeriod period, SessionsDataReader reader) {
        this.period = period;
        this.reader = reader;
        this.editor = editor;
    }

    @Override
    public void invoke(MaybeInaccessibleMessage message) {
        var date = LocalDate.now();
        var chatId = message.getChatId();
        EditMessageText editMessageText;

        if (period == ReportingPeriod.DAY) {
            var session = reader.getWorkingSession(chatId, date);
            editMessageText = StatsMessageGenerator.generateEditMessage(session, message);
        } else {
            var startDate = TimeUtil.subtractPeriod(date, period);
            var sessions = reader.getWorkingSessions(chatId, startDate, date);
            editMessageText = StatsMessageGenerator.generateEditMessage(sessions, message, period, date);
        }

        editor.edit(editMessageText);
    }
}
