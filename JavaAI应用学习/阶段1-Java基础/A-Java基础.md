# A. Java 基础

> 阶段 1 · 模块 A
>
> 返回：[阶段 1 学习导航](./00-学习导航.md)

## 1.1 语法基础（变量、流程控制、面向对象）

**原理**：Java 是静态类型 + 引用语义。基本类型存值，对象存引用；多态靠运行期动态分派（父类引用调方法，实际执行子类实现）。面向对象的三件事在这里的落点是：封装决定可见边界，继承决定复用方式，多态决定扩展点。

**示例**

```java
interface LlmClient { String chat(String prompt); }

class DeepSeekClient implements LlmClient {
    public String chat(String prompt) { return "deepseek:" + prompt; }
}

LlmClient c = new DeepSeekClient();   // 换实现不用改调用方
c.chat("hi");
```

**注意事项**

- `==` 比较引用地址，`equals` 比较内容，字符串比较必须用 `equals`。
- 包装类（Integer 等）参与运算会自动拆箱，为 `null` 时抛 `NullPointerException`。
- `String` 不可变，循环里 `s += x` 会不停建新对象，用 `StringBuilder`。

**反例**

```java
String a = new String("ok");
if (a == "ok") { }          // 恒为 false，编译能过，线上才炸
```

## 1.2 集合框架（List / Map / Set）

**原理**：`ArrayList` 底层数组，随机访问 O(1)，中间插入要搬数据；`HashMap` 是数组 + 链表 + 红黑树，按 key 的 hash 定位桶，负载因子 0.75 触发扩容（容量翻倍）；`HashSet` 就是只用 key 的 `HashMap`。

**示例**

```java
Map<String, Integer> counts = new HashMap<>();
for (String w : words) {
    counts.computeIfAbsent(w, k -> 0);
    counts.put(w, counts.get(w) + 1);
}
```

**注意事项**

- 作为 `HashMap` key 的对象，`equals` 与 `hashCode` 必须同时重写且一致。
- 遍历中改集合会抛 `ConcurrentModificationException`，删除用 `Iterator.remove` 或 `removeIf`。
- `HashMap` 非线程安全，并发读写用 `ConcurrentHashMap`。

**反例**

```java
List<String> ids = new ArrayList<>();
for (String x : bigList) {
    if (!ids.contains(x)) ids.add(x);   // O(n²)，数据量一大就卡死
}
```

## 1.3 多线程与并发

**原理**：线程是 OS 调度单位；`synchronized` 基于对象监视器，`ReentrantLock` 基于 AQS（AbstractQueuedSynchronizer，抽象队列同步器）；`volatile` 只保证可见性和禁止重排序，不保证原子性；线程池 `ThreadPoolExecutor` 的核心是七个参数：核心线程数、最大线程数、空闲存活时间、时间单位、工作队列、线程工厂、拒绝策略。

**示例**

```java
ThreadPoolExecutor pool = new ThreadPoolExecutor(
        4, 16, 60, TimeUnit.SECONDS,
        new ArrayBlockingQueue<>(200),          // 有界队列，防止任务无限堆积
        Executors.defaultThreadFactory(),
        new ThreadPoolExecutor.AbortPolicy());  // 满了直接抛，别静默丢弃
pool.submit(() -> callLlm(prompt));
```

**注意事项**

- 不要用 `Executors.newFixedThreadPool()`，它用无界队列，任务堆积会把内存吃满。
- 共享可变状态要么加锁，要么改成不可变；多把锁的获取顺序必须全局一致，否则死锁。
- 调用大模型是**网络等待**，线程几乎都在阻塞，这正是后面虚拟线程要解决的问题。

**反例**

```java
public class S {
    private static S inst;
    public static S get() {
        if (inst == null) {                 // 少了 volatile，可能拿到半初始化对象
            synchronized (S.class) {
                if (inst == null) inst = new S();
            }
        }
        return inst;
    }
}
```

## 1.4 异常处理

**原理**：`Throwable` 分 `Error`（不该捕获）和 `Exception`；`Exception` 分受检（checked，编译期强制处理）与非受检（unchecked，运行期）。`try-with-resources` 自动关闭实现了 `AutoCloseable` 的资源。

**示例**

```java
try (HttpClient client = ...) {
    return client.send(request, BodyHandlers.ofString()).body();
} catch (IOException e) {
    throw new IllegalStateException("call llm failed", e);   // 保留原因链
}
```

**注意事项**

- 捕获后要么处理、要么包装重抛，不要空 `catch` 吞掉。
- 别用异常做正常流程控制（比如用 `catch` 判断"没找到"）。
- `finally` 里 `return` 会吞掉正在抛出的异常。
- 调模型时区分**可重试**（429、5xx、超时）和**不可重试**（401、400），这决定你要不要退避重试。

**反例**

```java
try { doWork(); } catch (Exception e) { e.printStackTrace(); }   // 上层完全不知道失败了
```

## 1.5 Java 8+ 特性（Lambda、Stream、Optional）

**原理**：Lambda 是函数式接口（只有一个抽象方法的接口）的实例；Stream 是惰性求值的流水线，中间操作（`filter`/`map`）不执行，遇到终止操作（`collect`/`forEach`）才跑；`Optional` 是一个可能为空的容器，不是 `null` 的替代品。

**示例**

```java
List<String> names = users.stream()
        .filter(u -> u.isActive())
        .map(User::name)
        .collect(Collectors.toList());

Optional<User> u = repo.findByEmail(email);
String n = u.map(User::name).orElse("匿名");
```

**注意事项**

- Stream 只能消费一次，重复用抛 `IllegalStateException`。
- `parallelStream` 默认走公共 ForkJoinPool，内部有共享可变状态或阻塞 I/O 时不要用。
- `Optional` 适合返回值，不适合当字段、方法参数或集合元素。
- `Optional.get()` 等价于"我确信有值"，不确信就用 `orElse` / `orElseThrow`。

**反例**

```java
Optional<String> o = Optional.ofNullable(map.get(k));
return o.get().length();     // 空就抛 NoSuchElementException，等于没做空值防护
```

## 二、Java 17/21 新特性

---

[← 返回阶段 1 学习导航](./00-学习导航.md)
