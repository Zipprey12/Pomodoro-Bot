package pomodoro_app.bot.services.actions.stats;

import org.telegram.telegrambots.meta.api.methods.ParseMode;
import org.telegram.telegrambots.meta.api.methods.send.SendMessage;
import org.telegram.telegrambots.meta.api.methods.updatingmessages.EditMessageText;
import org.telegram.telegrambots.meta.api.objects.message.MaybeInaccessibleMessage;
import org.telegram.telegrambots.meta.api.objects.replykeyboard.InlineKeyboardMarkup;
import pomodoro_app.bot.model.Period;
import pomodoro_app.bot.model.WorkingSession;
import pomodoro_app.bot.model.enums.Callbacks;
import pomodoro_app.bot.model.enums.PeriodType;
import pomodoro_app.bot.model.enums.ReportingPeriod;
import pomodoro_app.bot.services.keyboards.InlineButtonInfo;
import pomodoro_app.bot.services.keyboards.KeyboardBuildUtil;
import pomodoro_app.utils.DateFormatUtil;
import pomodoro_app.utils.TimeUtil;

import java.time.Duration;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.EnumMap;
import java.util.List;
import java.util.Map;

public class StatsMessageGenerator {
    private static final List<InlineButtonInfo> BUTTONS_INFO =
            List.of(
                    new InlineButtonInfo("День", Callbacks.SHOW_DAY_STATS.getValue()),
                    new InlineButtonInfo("Неделя", Callbacks.SHOW_WEEK_STATS.getValue()),
                    new InlineButtonInfo("Месяц", Callbacks.SHOW_MONTH_STATS.getValue()),
                    new InlineButtonInfo("30 дней", Callbacks.SHOW_30_DAYS_STATS.getValue())
            );

    private static final Map<ReportingPeriod, Integer> PERIOD_INDEXES = new EnumMap<>(ReportingPeriod.class);

    private static final String ONE_DAY_MESSAGE_PATTERN =
            """
                    <b>Статистика за %s</b>
                    
                    🔄 <b>Рабочих периодов: %d</b>
                    ⏲️ <b>Время в работе: %s</b>
                    ☕ <b>Время на перерывах: %s</b>
                    
                    <i>Чтобы увидеть статистику за другой период, нажмите на кнопку ниже:</i>
                    """;

    private static final String SEVERAL_DAYS_MESSAGE_PATTERN =
            """
                    <b>Статистика с %s по %s</b>
                    
                    📅 <b>Рабочих дней: %d</b>
                    🔄 <b>Рабочих периодов: %d</b>
                    ⏲️ <b>Время в работе: %s</b>
                    🏷️ <b>Количество выходных: %d</b>
                    
                    <i>Чтобы увидеть статистику за другой период, нажмите на кнопку ниже:</i>
                    """;

    static {
        PERIOD_INDEXES.put(ReportingPeriod.DAY, 0);
        PERIOD_INDEXES.put(ReportingPeriod.WEEK, 1);
        PERIOD_INDEXES.put(ReportingPeriod.MONTH, 2);
        PERIOD_INDEXES.put(ReportingPeriod.LAST_30, 3);
    }

    private StatsMessageGenerator() {

    }

    public static SendMessage generateSendMessage(WorkingSession session, long chatId) {
        var text = generateText(session);
        return SendMessage.builder()
                .chatId(chatId)
                .text(text)
                .parseMode(ParseMode.HTML)
                .replyMarkup(createKeyBoard(ReportingPeriod.DAY))
                .build();
    }

    public static EditMessageText generateEditMessage(WorkingSession session,
                                                      MaybeInaccessibleMessage message) {
        var text = generateText(session);
        var keyboard = createKeyBoard(ReportingPeriod.DAY);
        return createEditMessage(text, keyboard, message);
    }

    public static EditMessageText generateEditMessage(List<WorkingSession> sessions,
                                                      MaybeInaccessibleMessage message,
                                                      ReportingPeriod period,
                                                      LocalDate currentDate) {
        var datePeriod = createDatePeriod(currentDate, period);
        var text = generateText(sessions, datePeriod);
        var keyBoard = createKeyBoard(period);
        return createEditMessage(text, keyBoard, message);
    }

    private static EditMessageText createEditMessage(String text,
                                                     InlineKeyboardMarkup keyboardMarkup,
                                                     MaybeInaccessibleMessage message) {
        var chatId = message.getChatId();
        var messageId = message.getMessageId();
        return EditMessageText.builder()
                .chatId(chatId)
                .messageId(messageId)
                .text(text)
                .parseMode(ParseMode.HTML)
                .replyMarkup(keyboardMarkup)
                .build();
    }

    private static String generateText(WorkingSession session) {
        var header = session.getDate().format(DateFormatUtil.RU_DATE_FORMAT);
        var count = session.getPeriods().stream()
                .filter(per -> per.getPeriodType() == PeriodType.WORK)
                .count();
        var workingTime = DateFormatUtil.roundedFormatDuration(session.getTotalWorkingTime());
        var restTime = DateFormatUtil.roundedFormatDuration(session.getTotalRestTime());
        return String.format(ONE_DAY_MESSAGE_PATTERN, header, count, workingTime, restTime);
    }

    private static String generateText(List<WorkingSession> sessions, Period period) {
        var startDate = period.getStartDate();
        var endDate = period.getEndDate();
        var start = startDate.format(DateFormatUtil.RU_DATE_FORMAT);
        var end = endDate.format(DateFormatUtil.RU_DATE_FORMAT);
        var workingDays = sessions.size();
        var workingPeriods = calculateTotalPeriods(sessions);
        var workingTime = DateFormatUtil.roundedFormatDuration(calculateWorkingTime(sessions));
        var weekends = calculateWeekends(sessions, period);
        return String.format(SEVERAL_DAYS_MESSAGE_PATTERN,
                start, end, workingDays, workingPeriods,
                workingTime, weekends);
    }

    private static int calculateWeekends(List<WorkingSession> sessions, Period period) {
        var days = period.getPeriod().getDays();
        return days - sessions.size() + 1;
    }

    private static List<InlineButtonInfo> getButtonsInfo(ReportingPeriod period) {
        ArrayList<InlineButtonInfo> list = new ArrayList<>(BUTTONS_INFO.size());
        list.addAll(BUTTONS_INFO);
        list.remove((int) PERIOD_INDEXES.get(period));
        return list;
    }

    private static InlineKeyboardMarkup createKeyBoard(ReportingPeriod period) {
        List<InlineButtonInfo> list = getButtonsInfo(period);
        return KeyboardBuildUtil.buildInlineKeyboard(list, 2);
    }

    private static int calculateTotalPeriods(List<WorkingSession> sessions) {
        int total = 0;
        for (var session : sessions) {
            total += session.getPeriods().size();
        }
        return total;
    }

    private static Duration calculateWorkingTime(List<WorkingSession> sessions) {
        Duration total = Duration.ZERO;
        for (var session : sessions) {
            Duration current = session.getTotalWorkingTime();
            total = total.plus(current);
        }
        return total;
    }

    private static Period createDatePeriod(LocalDate end, ReportingPeriod period) {
        LocalDate start = TimeUtil.subtractPeriod(end, period);
        return new Period(start, end);
    }
}
