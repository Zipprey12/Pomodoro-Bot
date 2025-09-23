package pomodoro_app.bot.services.timer;

import lombok.Getter;
import pomodoro_app.bot.model.Period;
import pomodoro_app.bot.model.enums.EventExecutionTime;
import pomodoro_app.bot.model.enums.PeriodType;

import java.time.Duration;
import java.time.LocalDateTime;
import java.util.concurrent.Executors;
import java.util.concurrent.Future;
import java.util.concurrent.ScheduledExecutorService;
import java.util.concurrent.TimeUnit;

public class Timer {
    private static final ScheduledExecutorService executor = Executors.newScheduledThreadPool(
            Runtime.getRuntime().availableProcessors());
    public static final int INACCURACY_SECONDS = 2;

    private Duration delay;

    @Getter
    private SessionTimerEventsHandler eventsHandler;
    @Getter
    private Period lastWorkingPeriod;
    @Getter
    private Period currentPeriod;

    private LocalDateTime endingTime;
    private Future<?> futureTask;

    public Timer(Duration delay) {
        this.delay = delay;
    }

    public Timer(SessionTimerEventsHandler eventsHandler, Duration delay) {
        this.eventsHandler = eventsHandler;
        this.delay = delay;
    }

    public void setDelay(Duration delay) {
        var difference = delay.minus(this.delay);
        this.delay = delay;
        if (lastWorkingPeriod == null || !lastWorkingPeriod.isContinues()) {
            return;
        }
        var now = LocalDateTime.now();
        var newEndingTime = endingTime.plus(difference);
        var remains = Duration.between(now, newEndingTime);
        if (remains.compareTo(Duration.ofSeconds(INACCURACY_SECONDS)) > 0) {
            restartQuietly(remains);
        } else {
            terminate();
            endingTime = now;
        }
    }

    public void start() {
        lastWorkingPeriod = createNewPeriod(PeriodType.WORK);
        currentPeriod = lastWorkingPeriod;
        start(delay, true);
    }

    public void stop() {
        stop(false);
    }

    public void cancel() {
        stop(true);
    }

    private void stop(boolean isCancel){
        if (lastWorkingPeriod.isContinues()) {
            lastWorkingPeriod.end();
        }
        if (futureTask == null) {
            throw new IllegalStateException("Таймер не был запущен!");
        }
        futureTask.cancel(isCancel);

        if(isCancel){
            eventsHandler.doActions(EventExecutionTime.CANCEL, this);
            currentPeriod = createNewPeriod(PeriodType.CANCEL);
        }
        else {
            eventsHandler.doActions(EventExecutionTime.STOP, this);
            currentPeriod = createNewPeriod(PeriodType.PAUSE);
        }
    }

    private void start(Duration duration, boolean notifyStart) {
        endingTime = lastWorkingPeriod.getStartTime().plus(duration);
        if (notifyStart) {
            eventsHandler.doActions(EventExecutionTime.START, this);
        }
        futureTask = executor.schedule(() -> {
            if (eventsHandler == null) {
                return;
            }
            eventsHandler.doActions(EventExecutionTime.END, this);
        }, duration.getSeconds(), TimeUnit.SECONDS);
    }

    private void restartQuietly(Duration duration) {
        futureTask.cancel(true);
        start(duration, false);
    }

    private void terminate() {
        futureTask.cancel(true);
        eventsHandler.doActions(EventExecutionTime.END, this);
    }

    private Period createNewPeriod(PeriodType type) {
        this.lastWorkingPeriod = new Period();
        lastWorkingPeriod.start();
        lastWorkingPeriod.setPeriodType(type);
        return lastWorkingPeriod;
    }
}
