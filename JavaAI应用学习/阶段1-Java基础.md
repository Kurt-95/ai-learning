# 阶段 1：Java 基础

> 目标：具备"独立开发一个 Spring Boot 项目"的能力。因为读者本身是 Java 后端，本文不铺开讲语法，而是按官方知识点逐条列出**原理 → 示例 → 注意事项 → 反例**，并把每条和 AI 应用开发的关系点出来。

## 一、Java 基础

### 1.1 语法基础（变量、流程控制、面向对象）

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

### 1.2 集合框架（List / Map / Set）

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

### 1.3 多线程与并发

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

### 1.4 异常处理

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

### 1.5 Java 8+ 特性（Lambda、Stream、Optional）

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

### 2.1 Record 类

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

### 2.2 Switch 表达式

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

### 2.3 虚拟线程（Virtual Threads）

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

### 2.4 Pattern Matching（模式匹配）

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

### 3.1 项目创建

**原理**：Spring Boot = 起步依赖（starter，聚合常用依赖）+ 自动配置（按 classpath 推断默认 Bean）+ 内嵌容器（默认 Tomcat）。版本由 BOM（Bill of Materials，依赖版本清单）统一管理。

**示例**

```xml
<parent>
    <groupId>org.springframework.boot</groupId>
    <artifactId>spring-boot-starter-parent</artifactId>
    <version>3.5.0</version>
</parent>
<dependencies>
    <dependency>
        <groupId>org.springframework.boot</groupId>
        <artifactId>spring-boot-starter-web</artifactId>
    </dependency>
</dependencies>
```

```java
@SpringBootApplication
public class App { public static void main(String[] a) { SpringApplication.run(App.class, a); } }
```

**注意事项**

- 主类所在包是组件扫描的根，其他类必须放在它的子包里。
- 依赖不要自己写版本号，交给 parent 的 BOM，否则冲突排查成本极高。

**反例**

手动给十几个依赖各写一个版本，结果 Jackson、Logback 版本互斥，启动就报 `NoSuchMethodError`。

### 3.2 依赖注入（DI）与 IoC

**原理**：IoC 容器（Spring 的 `ApplicationContext`）负责创建 Bean、管理生命周期、按类型注入依赖。推荐**构造器注入**：依赖显式、可 final、便于测试。

**示例**

```java
@Service
public class ChatService {
    private final LlmClient client;
    public ChatService(LlmClient client) { this.client = client; }   // 单构造器可省略 @Autowired
}
```

**注意事项**

- 两个 Bean 互相注入会循环依赖，启动失败；拆出第三个类或改用事件。
- `@Transactional` 基于代理，**同类内部方法自调用不经过代理，事务失效**。
- 单例 Bean 不能持有请求级可变状态（比如把用户 ID 存成成员变量）。

**反例**

```java
@Service
public class Bad {
    @Autowired private Repo repo;
    public void save() { new Repo().insert(); }   // 自己 new，容器管不到，注入白做了
}
```

### 3.3 Spring MVC

**原理**：请求先到 `DispatcherServlet`（前端控制器），按处理器映射找到 Controller 方法，做参数绑定、调用、再用消息转换器（HttpMessageConverter）把返回值序列化成 JSON。

**示例**

```java
@RestController
@RequestMapping("/api/chat")
public class ChatController {
    private final ChatService service;
    public ChatController(ChatService s) { this.service = s; }

    @PostMapping
    public ChatResp chat(@RequestBody @Valid ChatReq req) {
        return new ChatResp(service.ask(req.question()));
    }
}
```

**注意事项**

- Controller 只做参数校验和转发，业务逻辑放 Service。
- 统一异常处理用 `@RestControllerAdvice`，否则异常细节直接漏给前端。
- 流式接口要返回 `SseEmitter` 或 `Flux`，不能用普通返回值（会等全部生成完才响应）。

**反例**

在 Controller 里写 200 行 `if/else` 拼 prompt、直接调 HTTP 客户端、自己处理重试。

### 3.4 Spring Data JPA / MyBatis

**原理**：JPA 是 ORM（Object-Relational Mapping，对象关系映射），用实体类和接口方法名推导 SQL；MyBatis 是 SQL 映射，SQL 由你写、参数由框架绑定。前者省事、后者可控。

**示例**

```java
public interface UserRepo extends JpaRepository<User, Long> {
    Optional<User> findByEmail(String email);
}
```

```java
@Mapper
public interface UserMapper {
    @Select("select id, email from users where email = #{email}")
    Optional<User> findByEmail(String email);
}
```

**注意事项**

- JPA 的懒加载（lazy）在事务外访问关联对象会抛 `LazyInitializationException`。
- 循环里逐条查子表就是 N+1 问题，用 `join fetch` 或批量查询。
- 事务边界放在 Service 层，不要在 Repository 上开事务。

**反例**

```java
for (Order o : orderRepo.findAll()) {
    o.getItems().size();    // 每个订单一次查询，1 万条订单 = 1 万次 SQL
}
```

### 3.5 配置文件管理（application.yml）

**原理**：Spring Boot 按 profile 加载配置，优先级：命令行参数 > 环境变量 > `application-{profile}.yml` > `application.yml`。`@ConfigurationProperties` 把配置绑定成类型安全的对象。

**示例**

```yaml
llm:
  base-url: ${LLM_BASE_URL}
  model: ${LLM_MODEL:deepseek-chat}
  api-key: ${LLM_API_KEY}
```

```java
@ConfigurationProperties(prefix = "llm")
public record LlmProps(String baseUrl, String model, String apiKey) {}
```

**注意事项**

- 密钥一律走环境变量或配置中心，**不要提交进仓库**。
- 同一份配置在测试和线上必须能区分，至少留 `application-dev.yml` / `application-prod.yml`。
- 有默认值的用 `${VAR:default}`，没有默认值就让它启动失败——比带着空 key 跑到线上更好。

**反例**

```yaml
llm:
  api-key: sk-xxxxxxxxxxxxxxxx    # 明文进 Git，等于把账单交给别人
```
