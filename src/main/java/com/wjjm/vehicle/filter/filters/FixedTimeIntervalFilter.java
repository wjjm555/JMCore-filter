package com.wjjm.vehicle.filter.filters;

import com.wjjm.vehicle.filter.Filter;

import java.util.concurrent.Executors;
import java.util.concurrent.ScheduledExecutorService;
import java.util.concurrent.TimeUnit;

/**
 * 固定时间间隔返回过滤器
 * 每固定X时间返回一次（返回最近一次 fill 的数据）
 * <p>
 * 因为用timer实现，处理时长如果超过间隔时长，会导致间隔时间不确定
 * <p>
 * cancel 为终态操作，cancel 后过滤器不可复用
 */
public class FixedTimeIntervalFilter<F> extends Filter<F> {

    protected final long delay;
    protected final long interval;

    protected volatile F f;
    protected ScheduledExecutorService executor;

    private volatile boolean stopped = false;

    private final Runnable task = () -> {
        if (stopped) return;
        eligible(f);
    };

    public FixedTimeIntervalFilter(long intervalMs) {
        this(0, intervalMs);
    }

    public FixedTimeIntervalFilter(long delayMs, long intervalMs) {
        if (delayMs < 0) throw new IllegalArgumentException("delayMs must not be negative");
        if (intervalMs <= 0) throw new IllegalArgumentException("intervalMs must be greater than 0");
        this.delay = delayMs;
        this.interval = intervalMs;
    }

    @Override
    public synchronized void fill(F f) {
        if (stopped) return;
        this.f = f;
        if (executor == null) {
            executor = Executors.newSingleThreadScheduledExecutor();
            executor.scheduleAtFixedRate(task, delay, interval, TimeUnit.MILLISECONDS);
        }
    }

    @Override
    public synchronized void cancel() {
        if (stopped) return;
        stopped = true;
        if (executor != null) executor.shutdown();
        executor = null;
        f = null;
        clearFilterListener();
    }

}
