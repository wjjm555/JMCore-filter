# JMCore · filter

[English](README_EN.md) | 中文

## 一、系列介绍

**JMCore** 是一系列面向 Android / Java 的开源框架库,统一使用 `com.wjjm.vehicle` 命名空间,全部采用 Apache License 2.0 协议发布。系列内模块职责单一、低耦合,可按需单独引用。

| 模块 | 说明 |
| --- | --- |
| ipccompat | 跨进程通信框架,封装 AIDL/Binder,提供双向同步、异步、回调调用 |
| log | 日志框架(logcat + 磁盘落盘,源自 orhanobut/logger,Apache-2.0) |
| datacenter | 数据中心,基于 ContentProvider + Room 的跨进程数据存储 |
| https | 网络封装,基于 OkHttp + Retrofit 的统一 HTTP/HTTPS 客户端 |
| process | 规则与执行器框架(InputRule / Actuator) |
| determiner | 条件判定框架(Compare / Determine) |
| **filter**(本仓库) | 过滤器框架 |
| test | 测试注解框架 |

其余模块的介绍与文档见各自仓库。本仓库开发环境:Android Studio,最低支持 **Android 7.0(API 24)及以上**。

## 二、框架介绍

filter 提供统一的数据过滤抽象与 5 种内置过滤器,特点如下:

- **纯 Java 实现,零依赖** —— 不依赖任何 Android API 与第三方库,可直接用于任意 Java 环境
- **统一抽象** —— 所有过滤器继承 `Filter<F>`,`fill(F)` 输入数据、`cancel()` 停止
- **统一监听** —— `FilterListener` 回调通过 `eligible()` 触发,支持单个 / 多个监听器
- **线程安全** —— 所有 `fill()` / `cancel()` 均为线程安全实现
- 内置过滤器:

| 过滤器 | 行为 |
| --- | --- |
| CountAbandonFilter | 每 X 次 fill 触发一次,返回第 X 次数据,中间数据抛弃 |
| DifferentFilter | 数据与上次不同则触发,相同则忽略 |
| FixedTimeIntervalFilter | 每固定 X 时间触发一次,返回最近一次 fill 的数据 |
| MinimumTimeIntervalFilter | 每次触发距上次最少 X 时间 |
| SameDataDurationFilter | 相同数据持续 X 时长才触发 |

## 三、API

### 1. Filter 基类

```java
public abstract class Filter<F> {
    public abstract void fill(F f);   // 输入数据
    public abstract void cancel();    // 停止过滤

    public final void setFilterListener(FilterListener<F> listener);    // 设置单个监听器
    public final void addFilterListener(FilterListener<F> listener);    // 追加监听器
    public final void removeFilterListener(FilterListener<F> listener); // 移除监听器
    public final void clearFilterListener();                            // 清空监听器

    public interface FilterListener<F> {
        void onEligible(F t);  // 数据符合过滤条件时回调
    }
}
```

### 2. 内置过滤器用法

```java
// 每 3 次返回一次,返回第 3 次的数据
CountAbandonFilter<Integer> countFilter = new CountAbandonFilter<>(3);

// 数据变化才返回
DifferentFilter<String> differentFilter = new DifferentFilter<>();

// 每 1000ms 返回一次最近数据;或延迟 500ms 后每 1000ms 一次
FixedTimeIntervalFilter<String> fixedFilter = new FixedTimeIntervalFilter<>(1000);
FixedTimeIntervalFilter<String> fixedFilter2 = new FixedTimeIntervalFilter<>(500, 1000);

// 每次返回距上次至少 1000ms
MinimumTimeIntervalFilter<String> minFilter = new MinimumTimeIntervalFilter<>(1000);

// 相同数据持续 1000ms 才返回
SameDataDurationFilter<String> durationFilter = new SameDataDurationFilter<>(1000);

filter.setFilterListener(data -> Log.i("filter", "eligible:" + data));
filter.fill(data);
```

## 四、注意事项(重要)

1. **所有 `fill()` / `cancel()` 均为线程安全实现**,可从多线程直接调用。
2. **`cancel()` 会清空监听器。** 除 FixedTimeIntervalFilter 外,其余过滤器 cancel 后仍可复用,但需重新注册监听器。
3. **FixedTimeIntervalFilter 的 `cancel()` 是终态操作**,cancel 后过滤器不可复用,再调用 `fill()` 会被忽略。
4. **DifferentFilter / SameDataDurationFilter 依赖泛型 F 的 `equals` 方法**,请确保业务数据的 equals 符合预期;`F` 可以为 null,null 与 null 视为相同数据。
5. **SameDataDurationFilter 在数据持续相同时会周期性触发**(每次满一个时长触发一次),不是只触发一次。
6. **构造参数校验**:CountAbandonFilter 的 count 必须大于 0;FixedTimeIntervalFilter 的 interval 必须大于 0、delay 不允许为负;MinimumTimeIntervalFilter 的 interval 不允许为负;SameDataDurationFilter 的 duration 必须大于 0。参数非法会抛 `IllegalArgumentException`。
7. **FixedTimeIntervalFilter 的触发由单线程定时器驱动**,若监听器回调处理时长超过间隔时长,实际间隔会大于设定值。

## 许可证

Apache License 2.0,详见 [LICENSE](LICENSE)。
