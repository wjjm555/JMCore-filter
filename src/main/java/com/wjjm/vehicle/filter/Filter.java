package com.wjjm.vehicle.filter;

import java.util.List;
import java.util.concurrent.CopyOnWriteArrayList;

/**
 * 过滤器基类
 * <p>
 * fill 与 cancel 均为线程安全实现
 */
public abstract class Filter<F> {

    private final List<FilterListener<F>> filterListenerList = new CopyOnWriteArrayList<>();

    private FilterListener<F> filterListener;

    public abstract void fill(F f);

    public abstract void cancel();

    protected final void eligible(F f) {
        if (filterListener != null) filterListener.onEligible(f);
        for (FilterListener<F> listener : filterListenerList) {
            if (listener != null) listener.onEligible(f);
        }
    }

    public final void setFilterListener(FilterListener<F> listener) {
        this.filterListener = listener;
    }

    public final void addFilterListener(FilterListener<F> listener) {
        filterListenerList.add(listener);
    }

    public final void removeFilterListener(FilterListener<F> listener) {
        filterListenerList.remove(listener);
        if (this.filterListener == listener) filterListener = null;
    }

    public final void clearFilterListener() {
        this.filterListener = null;
        filterListenerList.clear();
    }

    public interface FilterListener<F> {
        void onEligible(F t);
    }
}
