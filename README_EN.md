# WJCore · filter

English | [中文](README.md)

## 1. About the Series

**WJCore** is a series of open-source Android / Java framework libraries, unified under the `com.wjjm.vehicle` namespace and released under the Apache License 2.0. Each module has a single responsibility and is loosely coupled; you can depend on them individually.

| Module | Description |
| --- | --- |
| ipccompat | Cross-process communication framework wrapping AIDL/Binder with bidirectional sync, async and callback invocation |
| log | Logging framework (logcat + disk persistence, derived from orhanobut/logger, Apache-2.0) |
| datacenter | Data center, cross-process storage based on ContentProvider + Room |
| https | Network wrapper, unified HTTP/HTTPS client based on OkHttp + Retrofit |
| process | Rule and executor framework (InputRule / Actuator) |
| determiner | Condition evaluation framework (Compare / Determine) |
| **filter**(this repo) | Data filter framework |
| test | Test annotation framework |

See each repository for the other modules. Development environment: Android Studio, minimum **Android 7.0 (API 24) or above**.

## 2. Introduction

filter provides a unified data-filtering abstraction with 5 built-in filters:

- **Pure Java, zero dependencies** —— no Android APIs or third-party libraries, usable in any Java environment
- **Unified abstraction** —— every filter extends `Filter<F>`; feed data with `fill(F)` and stop with `cancel()`
- **Unified listening** —— `FilterListener` callbacks fire via `eligible()`, single or multiple listeners supported
- **Thread-safe** —— all `fill()` / `cancel()` implementations are thread-safe
- Built-in filters:

| Filter | Behavior |
| --- | --- |
| CountAbandonFilter | Fires once every X fills with the X-th value; intermediate data is discarded |
| DifferentFilter | Fires when the value differs from the previous one, ignores equal values |
| FixedTimeIntervalFilter | Fires at a fixed interval with the most recent value |
| MinimumTimeIntervalFilter | Fires only if at least X ms elapsed since the last fire |
| SameDataDurationFilter | Fires when the same value has persisted for X ms |

## 3. API

### 1. Filter base class

```java
public abstract class Filter<F> {
    public abstract void fill(F f);   // feed data
    public abstract void cancel();    // stop filtering

    public final void setFilterListener(FilterListener<F> listener);    // set a single listener
    public final void addFilterListener(FilterListener<F> listener);    // add a listener
    public final void removeFilterListener(FilterListener<F> listener); // remove a listener
    public final void clearFilterListener();                            // clear all listeners

    public interface FilterListener<F> {
        void onEligible(F t);  // called when data meets the filter condition
    }
}
```

### 2. Built-in filter usage

```java
// Fire once every 3 fills with the 3rd value
CountAbandonFilter<Integer> countFilter = new CountAbandonFilter<>(3);

// Fire only when the value changes
DifferentFilter<String> differentFilter = new DifferentFilter<>();

// Fire the latest value every 1000 ms; or after a 500 ms delay, every 1000 ms
FixedTimeIntervalFilter<String> fixedFilter = new FixedTimeIntervalFilter<>(1000);
FixedTimeIntervalFilter<String> fixedFilter2 = new FixedTimeIntervalFilter<>(500, 1000);

// Fire only if at least 1000 ms elapsed since the last fire
MinimumTimeIntervalFilter<String> minFilter = new MinimumTimeIntervalFilter<>(1000);

// Fire when the same value has persisted for 1000 ms
SameDataDurationFilter<String> durationFilter = new SameDataDurationFilter<>(1000);

filter.setFilterListener(data -> Log.i("filter", "eligible:" + data));
filter.fill(data);
```

## 4. Notes (Important)

1. **All `fill()` / `cancel()` implementations are thread-safe** and can be called from multiple threads.
2. **`cancel()` clears listeners.** Except for FixedTimeIntervalFilter, filters remain reusable after `cancel()`, but listeners must be re-registered.
3. **`cancel()` on FixedTimeIntervalFilter is terminal.** The filter cannot be reused afterwards; subsequent `fill()` calls are ignored.
4. **DifferentFilter / SameDataDurationFilter rely on the `equals` method of generic type `F`.** Make sure your data's equals behaves as expected; `F` may be null, and null is treated as equal to null.
5. **SameDataDurationFilter fires periodically while the same data persists** (once per duration), not just once.
6. **Constructor validation**: CountAbandonFilter's count must be > 0; FixedTimeIntervalFilter's interval must be > 0 and delay must not be negative; MinimumTimeIntervalFilter's interval must not be negative; SameDataDurationFilter's duration must be > 0. Invalid arguments throw `IllegalArgumentException`.
7. **FixedTimeIntervalFilter is driven by a single-threaded timer.** If a listener callback takes longer than the interval, the actual interval will exceed the configured value.

## License

Apache License 2.0, see [LICENSE](LICENSE).
