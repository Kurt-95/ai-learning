# C. Spring Boot 基础

> 阶段 1 · 模块 C
>
> 返回：[阶段 1 学习导航](./00-学习导航.md)

## 3.1 项目创建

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

## 3.2 依赖注入（DI）与 IoC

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

## 3.3 Spring MVC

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

## 3.4 Spring Data JPA / MyBatis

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

## 3.5 配置文件管理（application.yml）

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

---

[← 返回阶段 1 学习导航](./00-学习导航.md)
