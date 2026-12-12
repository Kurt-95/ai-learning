# ai-learning

Java 后端转 AI 应用开发的自学记录。每天 2 小时，**按知识点推进，不排天数**，学完一个、讲得清，再下一个。

主线：大模型调用 → 提示词与上下文 → Spring AI / LangChain4j → RAG → Agent → 项目实战。Python 只作支撑（读 SDK、跑 demo、跑评测），不写业务。

## 怎么用

- `resource/课表.md`：知识点进度，只有 `☐ / ◐ / ✅` 三种状态
- `YYYY-MM-DD/resource/教材.md`：当天知识点，含原理、正确示例、错误示例、典型坑
- `YYYY-MM-DD/resource/操作及记录.md`：只存讨论后的结论，初始为空，由我写
- `YYYY-MM-DD/src/main/java/demo/dayXXXX/`：当天代码
- `pom.xml`：全仓库唯一 pom，所有日期的代码共用

跑某天的示例：

```
mvn -q compile exec:java -Dexec.mainClass=demo.day1212.ChatCall
```

## 一天的流程

**你做的**

1. 读 `教材.md`
2. 读完后告诉我，我们直接对话，或者由我出操作题
3. 你答、你跑，讲不清的地方我重讲

**我做的**

1. 出操作题，或在对话里检验
2. 纠正错的地方，直到你讲对
3. 把讨论结论写进 `操作及记录.md`

## 约定

- 仓库里不放密钥、内网地址、本机绝对路径、个人隐私
- 教材只讲原理与示例，不夹带思考题、不评分
- `操作及记录.md` 只保留结论，过程不写进仓库

## 参考

- 主依据：[Java AI 应用开发学习路线（鱼皮 / 编程导航）](https://github.com/liyupi/codefather/blob/main/%E5%AD%A6%E4%B9%A0%E8%B7%AF%E7%BA%BF/02-%E5%90%8E%E7%AB%AF%E5%BC%80%E5%8F%91/Java%20AI%20%E5%BA%94%E7%94%A8%E5%BC%80%E5%8F%91%E5%AD%A6%E4%B9%A0%E8%B7%AF%E7%BA%BF.md)
- 融合来源：[AI 大模型应用开发学习路线（鱼皮 / 编程导航）](https://github.com/liyupi/codefather/blob/main/%E5%AD%A6%E4%B9%A0%E8%B7%AF%E7%BA%BF/04-AI%E4%BA%BA%E5%B7%A5%E6%99%BA%E8%83%BD/AI%20%E5%A4%A7%E6%A8%A1%E5%9E%8B%E5%BA%94%E7%94%A8%E5%BC%80%E5%8F%91%E5%AD%A6%E4%B9%A0%E8%B7%AF%E7%BA%BF.md)
