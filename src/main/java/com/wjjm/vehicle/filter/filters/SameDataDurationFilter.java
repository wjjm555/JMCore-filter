package com.wjjm.vehicle.filter.filters;

import com.wjjm.vehicle.filter.Filter;

import java.util.Objects;

/**
 * 注意泛型F的equal方法
 * <p>
 * 相同的数据持续X时长满足触发
 * F 可以为 null，null 与 null 视为相同数据
 *
 * @param <F>
 */
public class SameDataDurationFilter<F> extends Filter<F> {

    private F old;

    private final long durationMs;

    private long time;

    private boolean armed = false;

    public SameDataDurationFilter(long durationMs) {
        if (durationMs <= 0) throw new IllegalArgumentException("durationMs must be greater than 0");
        this.durationMs = durationMs;
    }

    @Override
    public synchronized void fill(F f) {
        long now = System.currentTimeMillis();

        if (!armed) {
            armed = true;
            time = now;
            old = f;
        } else if (Objects.equals(old, f)) {
            if (now - time >= durationMs) {
                eligible(old);
                armed = false;
                old = null;
            }
        } else {
            time = now;
            old = f;
        }
    }

    @Override
    public synchronized void cancel() {
        clearFilterListener();
        armed = false;
        old = null;
        time = 0;
    }
}
