package com.wjjm.vehicle.filter.filters;

import com.wjjm.vehicle.filter.Filter;

/**
 * 最小时间间隔返回过滤器，设定的时间是过滤间隔返回最小间隔
 * <p>
 * 每次触发距离上次最少X时间
 */
public class MinimumTimeIntervalFilter<F> extends Filter<F> {

    private final long intervalMs;

    private long time = -1;

    public MinimumTimeIntervalFilter(long intervalMs) {
        if (intervalMs < 0) throw new IllegalArgumentException("intervalMs must not be negative");
        this.intervalMs = intervalMs;
    }

    @Override
    public synchronized void fill(F f) {
        long now = System.currentTimeMillis();

        if (time < 0 || (now - time) >= intervalMs) {
            time = now;
            eligible(f);
        }
    }

    @Override
    public synchronized void cancel() {
        clearFilterListener();
    }
}
