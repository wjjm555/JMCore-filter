package com.wjjm.vehicle.filter.filters;

import com.wjjm.vehicle.filter.Filter;

import java.util.Objects;

/**
 * 注意泛型F的equal方法
 * 数据不同则返回，相同则忽略
 * F 可以为 null，null 与 null 视为相同数据
 *
 * @param <F>
 */
public class DifferentFilter<F> extends Filter<F> {

    private F old;

    @Override
    public synchronized void fill(F f) {
        if (!Objects.equals(old, f)) {
            old = f;
            eligible(f);
        }
    }

    @Override
    public synchronized void cancel() {
        clearFilterListener();
    }
}
