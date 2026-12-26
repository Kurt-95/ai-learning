# B. Java 17 / 21 新特性

> 阶段 1 · 模块 B
>
> 返回：[阶段 1 学习导航](./00-学习导航.md)

## 2.1 Record 类

**原理**：`record` 是"不可变数据载体"的语法糖。编译器自动生成全参构造器、访问器（不是 getXxx，而是 `x()`）、`equals` / `hashCode` / `toString`，所有字段 `final`。

**示例**

```java
public record ChatMessage(String role, String content) {}

ChatMessage m = new ChatMessage("user", "你好");
m.role();    // "user"
```

**注意事项**

- 不能继承别的类，也不能被继承；字段不可变，需要可变状态就用普通类。
- 校验逻辑写在**紧凑构造器**里：`public ChatMessage { if (content == null) throw ... }`。
- 适合做 DTO、请求/响应体、消息体——AI 应用里 messages 数组的元素就该是它。

**反例**

```java
record Msg(String role, String content) {}
Msg m = new Msg("user", "hi");
// m.setContent("x");   // 编译不过：record 没有 setter，别硬加
```

## 2.2 Switch 表达式

**原理**：`switch` 从语句升级成表达式，用 `->` 消除贯穿（fall-through），用 `yield` 从块里返回值，编译器对枚举和密封类做**穷尽性检查**。

**示例**

```java
String level = switch (severity) {
    case "high"   -> "P0";
    case "medium" -> "P1";
    case "low"    -> "P2";
    default       -> "unknown";
};
```

**注意事项**

- 用 `->` 后不再需要 `break`；需要多行逻辑就用 `{ ... yield ... }`。
- 对密封类（sealed）做 switch 时不要写 `default`，否则新增子类不会报错，漏处理。

**反例**

```java
switch (code) {
    case 401: log("auth");      // 少了 break，会继续执行下一分支
    case 429: retry();
}
```

## 2.3 虚拟线程（Virtual Threads）

**原理**：JDK 21 正式特性。虚拟线程由 JVM 调度，成千上万个虚拟线程共享少量"载体线程"（carrier thread）；遇到阻塞 I/O 时虚拟线程被**卸载**，载体线程去跑别的虚拟线程。适合 I/O 密集型（调模型、查库、调 HTTP），不适合 CPU 密集型。

**示例**

```java
try (var executor = Executors.newVirtualThreadPerTaskExecutor()) {
    for (String p : prompts) {
        executor.submit(() -> callLlm(p));    // 几千个并发也不用调大线程池
    }
}
```

**注意事项**

- 不要给虚拟线程建固定大小的池，它本来就是"一任务一线程"。
- 在 `synchronized` 块里阻塞会"钉住"（pin）载体线程，该用 `ReentrantLock`。
- 别把虚拟线程当性能银弹：CPU 密集任务用它没有收益。
- AI 应用最典型的价值：一个请求里并发调多个模型/多次检索，用虚拟线程写起来是同步代码，跑起来是并发。

**反例**

```java
ExecutorService pool = Executors.newFixedThreadPool(4);  // 又池化又限制，虚拟线程的优势全没了
```

## 2.4 Pattern Matching（模式匹配）

**原理**：`instanceof` 支持模式变量，判断类型的同时完成转换；`switch` 支持类型模式加守卫（`when`）。

**示例**

```java
Object o = payload;
if (o instanceof ChatMessage m && m.content().length() > 10) {
    handle(m);
}

String kind = switch (event) {
    case TextEvent t -> "text";
    case ImageEvent i when i.size() > 0 -> "image";
    default -> "other";
};
```

**注意事项**

- 模式变量只在"确定匹配"的分支内可见。
- `switch` 模式匹配按顺序判断，宽泛的类型写前面会遮住后面的分支。
- `null` 不会被任何类型模式匹配，先判空。

**反例**

```java
if (o instanceof String) {
    String s = (String) o;    // 多余强转，且忘了判 null
    s.length();
}
```

## 三、Spring Boot 基础

---

[← 返回阶段 1 学习导航](./00-学习导航.md)
