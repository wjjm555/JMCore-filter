package com.wjjm.vehicle.filter.filters;

import com.wjjm.vehicle.filter.Filter;

/**
 * 计数间隔 中间数据抛弃 过滤器
 * 每X次返回一次，返回第X次的数据
 */
public class CountAbandonFilter<F> extends Filter<F> {

    private final int count;

    private int order = 0;

    public CountAbandonFilter(int count) {
        if (count <= 0) throw new IllegalArgumentException("count must be greater than 0");
        this.count = count;
    }

    @Override
    public synchronized void fill(F f) {
        if (++order % count == 0) {
            eligible(f);
            order = 0;
        }
    }

    @Override
    public synchronized void cancel() {
        clearFilterListener();
    }
}
