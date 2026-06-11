package pomodoro_app.bot.services.sessions;

import lombok.Getter;
import pomodoro_app.bot.model.Period;
import pomodoro_app.bot.model.WorkingSession;
import pomodoro_app.bot.model.enums.EventExecutionTime;
import pomodoro_app.bot.model.enums.PeriodType;
import pomodoro_app.bot.services.actions.timer.TimerAction;
import pomodoro_app.bot.services.timer.Timer;
import pomodoro_app.repository.sessions.SessionsDataProvider;

import java.time.Duration;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.LocalTime;
import java.util.LinkedList;
import java.util.List;

public class WorkingSessionsService {
    public static final int MINIMUM_PERIOD_DURATION = 1;
    private final SessionsDataProvider dataProvider;
    private final long chatId;

    @Getter
    private final Timer timer;
    @Getter
    private WorkingSession currentWorkingSession;

    public WorkingSessionsService(long chatId, SessionsDataProvider provider, Timer timer) {
        this.dataProvider = provider;
        this.chatId = chatId;
        this.timer = timer;
        addEventHandlers(timer);
        updateSession(true);
    }

    public boolean isWorking() {
        var period = timer.getCurrentPeriod();
        if (period == null) {
            return false;
        }
        return period.getPeriodType() == PeriodType.WORK && period.isContinues();
    }

    public boolean wasStarted() {
        return timer.getCurrentPeriod() != null;
    }

    public Duration getCurrentWorkingDuration() {
        if (!isWorking()) {
            return Duration.ZERO;
        }
        var period = timer.getCurrentPeriod();
        return Duration.between(period.getStartTime(), LocalDateTime.now());
    }

    public Duration getCurrentRestDuration() {
        if (isWorking() || !wasStarted()) {
            return Duration.ZERO;
        }

        var now = LocalDateTime.now();
        var period = timer.getCurrentPeriod();
        return Duration.between(period.getStartTime(), now);
    }

    public void startWork() {
        var period = timer.getCurrentPeriod();
        LocalDateTime start;
        if (isWorking()) {
            endWork();
        } else if (period != null) {
            start = period.getStartTime();
            var end = LocalDateTime.now();
            var type = period.getPeriodType();
            period = createPeriod(start, end, type);
            savePeriod(period);
        }
        timer.start();
        var newPeriod = timer.getCurrentPeriod();
        var periodStartDate = newPeriod.getStartTime().toLocalDate();
        if (currentWorkingSession == null || !currentWorkingSession.getDate().isEqual(periodStartDate)) {
            updateSession(true);
        }
    }

    public void endWork() {
        endWork(false);
    }

    public void endWork(boolean isCancelled) {
        var lastPeriod = timer.getCurrentPeriod();
        if (lastPeriod == null) {
            throw new IllegalStateException("Необходимо начать работу перед ее завершением");
        }
        if (isCancelled) {
            timer.cancel();
        } else {
            timer.stop();
        }
    }

    private void addEventHandlers(Timer timer) {
        var eventsHandler = timer.getEventsHandler();
        TimerAction saveAction = (id, t) -> saveAndStop();
        eventsHandler.addAction(EventExecutionTime.STOP, saveAction);
        eventsHandler.addAction(EventExecutionTime.CANCEL, saveAction);
    }

    private void saveAndStop() {
        savePeriod(timer.getCurrentPeriod());
    }

    private void updateSession(boolean useDataFromProvider) {
        var currentDate = LocalDate.now();
        currentWorkingSession = new WorkingSession(currentDate, chatId);
        if (useDataFromProvider) {
            var periods = dataProvider.getWorkingPeriods(chatId, currentDate);
            currentWorkingSession.addPeriods(periods);
        }
    }

    private void savePeriod(Period period) {
        var periods = splitPeriod(period);
        var first = periods.getFirst();

        if (periods.size() > 1) {
            updateSession(false);
        }
        if (first.getPeriodType() == PeriodType.CANCEL) {
            return;
        }
        writeAll(periods);
        var currentLastPeriod = periods.getLast();
        if (currentLastPeriod.getDuration().toSeconds() > MINIMUM_PERIOD_DURATION) {
            currentWorkingSession.addPeriod(currentLastPeriod);
        }
    }

    private void writeAll(List<Period> periods) {
        for (var period : periods) {
            if (period.getDuration().toSeconds() <= MINIMUM_PERIOD_DURATION) {
                continue;
            }
            writePeriod(period);
        }
    }

    private List<Period> splitPeriod(Period period) {
        var start = period.getStartTime();
        var end = period.getEndTime();
        var type = period.getPeriodType();

        List<Period> periods = new LinkedList<>();

        if (start.toLocalDate().isEqual(end.toLocalDate())) {
            periods.add(period);
            return periods;
        }

        LocalDateTime firstSessionEnd = LocalDateTime.of(start.toLocalDate(), LocalTime.MAX);
        var newPeriod = createPeriod(start, firstSessionEnd, type);
        periods.add(newPeriod);

        LocalDate currentDate = start.toLocalDate().plusDays(1);

        while (currentDate.isBefore(end.toLocalDate())) {
            LocalDateTime dayStart = LocalDateTime.of(currentDate, LocalTime.MIN);
            LocalDateTime dayEnd = LocalDateTime.of(currentDate, LocalTime.MAX);
            newPeriod = createPeriod(dayStart, dayEnd, type);
            periods.add(newPeriod);
            currentDate = currentDate.plusDays(1);
        }

        LocalDateTime lastSessionStart = LocalDateTime.of(end.toLocalDate(), LocalTime.MIN);
        newPeriod = createPeriod(lastSessionStart, end, type);
        periods.add(newPeriod);

        return periods;
    }

    private void writePeriod(Period period) {
        dataProvider.write(chatId, period);
    }

    private Period createPeriod(LocalDateTime start, LocalDateTime end, PeriodType type) {
        var period = new Period(start, end);
        period.setPeriodType(type);
        return period;
    }
}
