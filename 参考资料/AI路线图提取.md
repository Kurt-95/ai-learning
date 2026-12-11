# 大模型学习路线（思维导图提取版）

> 来源：code-nav 图片 `Dts6HTxmzcEePkWc.webp`（2762 × 8111，XMind 导出），根节点「学习路线图」。
> 提取方式：原图切 6 块 OCR（每块短边 ≤2160、长边 ≤3840）+ 按原图连线人工校对层级。
> OCR 明显错字已按原图改正（如「量花」→ 量化、「ALAgent」→ AI Agent、「Midiourey」→ Midjourney）。

## 阶段 1：大模型基础

### 大模型的基本信息（5 天）

- 人工智能的演变
  - 什么是 AI
  - AI 1.0
  - AI 2.0
- 大模型和通用人工智能
  - 大模型的定义
  - 人工智能的定义
  - 大模型和人工智能的产品
- 国外大模型：GPT、Claude、Gemini（Bard）、Llama、Gemini、Mistral Large、Grok
- 国产人工智能：DeepSeek、通义千问、豆包、Kimi、文心一言、讯飞星火、ChatGLM 系列、百川 Baichuan、腾讯元宝

### 大模型的原理（60 天）

- 理解生成式模型和大语言模型
  - 什么是生成式模型
  - 什么是大语言模型
  - 生成式模型和大语言模型的区别
- 大模型技术
  - OpenAI 系列：GPT1、GPT2、GPT3、InstructGPT、GPT4
  - LLaMA 系列：LLaMA、Alpaca、Vicuna、Baichuan、LLaMA2、Baichuan2
  - BLOOM 系列：BLOOM、BLOOMZ
  - ChatGLM 系列：ChatGLM、ChatGLM2
- Transformer 架构
  - 什么是 Transformer
  - 为什么会用到 Transformer
  - Transformers 的架构解析
- 关键技术
  - 预训练
    - 预训练模型中的分词器：BPE 详解、WordPiece 详解、Unigram 详解、SentencePiece 详解
    - 分布式训练：分布式训练概述、并行策略、集群架构
  - 推理规划
    - 思维链提示（Chain-of-Thought Prompting）：论文、实战
    - 由少至多提示（Least-to-Most Prompting）
  - LLM 加速
    - 注意力优化：FlashAttention（闪电注意力）、PagedAttention（分页注意力）
    - CPU 推理加速
    - 推理优化框架
  - 强化学习
    - 强化学习概述
    - 强化学习环境
    - 强化学习算法：Q-Learning、DQN、Policy Gradient、Actor-Critic
  - SFT（监督微调，Supervised Fine-Tuning）
  - PPO（近端策略优化算法）
    - PPO 介绍
    - 广义优势估计
    - PPO 算法原理剖析
    - PPO 算法对比
    - 基于 PPO 的正向情感倾向性
- RLHF（基于人类反馈的强化学习，Reinforcement Learning from Human Feedback）
  - InstructGPT 模型分析
  - RLHF 论文
  - RLHF 的流程
  - RLHF 内部剖析
  - 数据收集与模型训练
  - 数据预处理模块
  - 模型训练/生成评估
  - MOSS-RLHF
  - 奖励模型训练
  - PPO 微调
- NLP 基础（自然语言处理）
  - 数学基础：线性代数、概率统计、微积分、最优化
  - 机器学习：TF-IDF（词频-逆文档频率）、朴素贝叶斯、SVM 在文本分类中的应用、线性回归、梯度下降、逻辑回归、Softmax
  - 神经网络基础：RNN/LSTM（时序建模）、CNN（文本分类）、Optimizer 优化器、PyTorch 深度学习框架、CNN 卷积神经网络
  - 了解基本概念：分词、文本预处理、特征提取、语义角色标注、命名实体识别
  - 算法和技术：TF-IDF、Word2Vec（词向量）、BERT（双向编码器表示）、GloVe（全局词向量嵌入）、ELMo（深度上下文词表示）
  - NLP 模型：循环神经网络（RNN）、长短期记忆网络（LSTM）、注意力机制
  - NLP 任务：文本分类、情感分析、机器翻译、文本摘要
- Prompt（20 天）
  - AI 开发环境：Python 快速入门、IDE 环境的搭建、pip 工具的安装和使用
  - 提示词工程：提示词和 Prompt 提示工程、Prompt 的典型构成要素、Prompt 的类型（零样本、少样本 → 上下文学习）
  - 提示词工程进阶：思维链（Chain-of-thought）、自洽性（Self-Consistency）、思维树（Tree-of-thought）
  - 提示词攻击和防范：提示词注入、提示词防范
  - 提示词的未来展望：Prompt 和 RAG 的关系、Prompt 和 Agent 的关系、Prompt 和微调的关系
- 大模型 API（5 天）
  - 概念介绍
  - 专业术语：Endpoints、Token、Prompt、APIKey
  - 提示词（Prompt）优化
  - 流式输出（WebSocket、SSE）
  - Token 计算

## 阶段 2：RAG 应用开发工程

### RAG（15 天）

- LLM 的缺陷分析
- RAG 的定义
- RAG 应用场景分析
- RAG 的三大范式：Naive RAG、Advanced RAG、Modular RAG
- RAG 的三大部件：检索器 Retriever、生成器 Generator、增强方法 Augmentation Method
- Naive RAG Pipeline（朴素检索增强生成流程）
  - 知识库构建：文档加载与分块、分块方案详解
  - Embeddings 向量化
    - 向量化的意义
    - 向量化实践：OpenAI Embedding 模型、百度文心 Embedding-V1、GLM Embedding 模型、bge-large-zh-v1.5
    - 向量相似度算法：余弦距离 Cosine、点积 IP、欧式距离 L2
    - 向量数据库：作用、类型、主流向量数据库与功能对比
  - Prompt 上下文增强设计

### RAG 的三大范式和优化（10 天）

- 三大范式
  - Naive RAG：索引、检索、生成
  - Advanced RAG：预检索、检索增强、后检索
  - Modular RAG：混合检索、智能编排、技术融合
- RAG 技术的变体：T-RAG（时序感知 RAG）、CRAG（纠错增强 RAG）、Self-RAG（自反思 RAG）、RAG-Fusion（多查询融合 RAG）、Rewrite-Retrieve-Read RAG（查询重写 RAG）
- RAG 分析
  - 文档加载准确性和效率
  - 文档切分的粒度
  - 错过排名靠前的文档
  - 提取上下文与答案无关
  - 格式错误
  - 答案不完整
  - 未提取到答案
  - 答案太具体或太笼统
  - 幻觉问题
- RAG 分析与优化方案
  - 索引优化：改善数据细节度（原文如此）、优化索引结构、元数据索引原理、摘要索引原理、父子索引原理、假设性问题索引原理
  - 检索前优化：微调 Embedding 模型、混合检索、问题转换
  - 检索后优化：召回重排、信息压缩、知识融合

### RAG 项目评估（5 天）

- RAG 效果评估
  - 质量指标：上下文相关性、答案忠实度、答案相关性
  - 能力指标：对噪声的鲁棒性、负面信息的排除能力、信息整合能力
  - 评估工具：RAGAS、ARES、TruLens

### RAG 项目（7 天）

## 阶段 3：大模型 Agent 应用架构

### LangChain（15 天）

- 什么是 LangChain
- LangGraph：提示词管理、监控、链定义和管理
- Langchain 和 Tavily 检索
- LangChain 的核心组件
  - 模型 I/O 封装
    - Chat models vs LLMs：流式输出、token 追踪、结构性输出
    - Prompts 模版：Prompts 模版、自定义 Prompts 模版、序列化模版
  - 数据连接
    - 文本向量化实现方式
    - 向量数据库：Chroma、ES、FAISS、Milvus
    - 文档转换切割
  - Memory 记忆封装：内置链、Memory 工具使用、为链增加 Memory、多轮对话的历史记录
  - 链（chain）：LCEL 表达式、LCEL Runnable 协议设计与使用、LCEL 进阶使用（整合复杂逻辑的多链）、LCEL 添加记忆、LCEL 中 chain 与 prompt 结合

### LlamaIndex（5 天）

- LlamaIndex 是什么
- LlamaIndex 的优势和劣势
- LlamaIndex 与 RAG 检索增强联合应用实践
- LlamaIndex 与 LangChain 对比分析

### Agent（20 天）

- Agents 介绍
- Agents 流程、决策图
- Agents 关键技术分析
  - 规划（Planning）：子任务拆解、反思与改进
  - 记忆（Memory）
  - 工具使用（Tools）：预制工具（Tool）、预制工具集（Toolkits）、自定义工具
  - 执行（Action）
- Function Calling：诞生背景、如何理解 Function Calling、实现过程、远程 Function Calling 调用、支持 Function Calling 的国产模型
- Agent 认知框架：ReAct（思考-行动-观察）、Plan-and-Execute、Self-Ask、Thinking and Self-Reflection
- 多 Agent 系统：AutoGPT 快速打造智能体、CAMEL 策略、AutoGen、MetaGPT

### 可视化开发框架 / Agent IDE（10 天）

- GPTs
  - 应用场景
  - Assistants API：Assistants thread 和 messages、原生 API
  - 开源大模型
- Coze（扣子）
  - Coze 概述
  - Coze 基础：AI Agent 的人设、AI Agent 插件系统、AI Agent 工作流、知识库/数据库和变量 - AI Agent 的记忆、AI Agent 发布
  - Coze 实操：构建知识库
- Dify
  - Dify：开源的应用编排工具
  - Dify 基础架构
  - Dify 实操

## 阶段 4：大模型微调与私有化部署

### Transformer（10 天）

- Transformer 结构理解
- Transformer 模型总体架构
- 理解 Self-Attention
- 理解 Encoder 与 Decoder
- Multi-head Attention
- 不同 Decoding 方法

### 开源模型（20 天）

- 国外开源模型和框架：Llama、Falcon、vLLM、OpenLLM、Ollama、Mistral
- 国内开源模型：ChatGLM、Qwen、Deepseek、Baichuan、Moss、InternLM

### Fine-Tuning（模型微调）（15 天）

- 模型微调介绍
- 如何选择合适的基座模型
- 数据集的收集与预处理：数据增强、数据清洗、数据去重
- 微调训练框架：HuggingFace Transformers、PyTorch、DeepSpeed

### PEFT fine-tuning（参数高效微调）（20 天）

- PEFT fine-tuning 介绍
- PEFT 主流技术：Adapter Tuning、Prompt Tuning、Prefix Tuning、P-Tuning V2（原理介绍）
- LoRA 低秩适配微调：算法原理、性能效果
- LoRA 的改进和扩展：AdaLoRA（自适应权重矩阵微调算法解析）、QLoRA（量化低秩适配微调算法解析）、LongLoRA（长上下文低秩适配微调算法解析）、SLoRA（低秩适配微调算法解析）

### Quantization（量化）（10 天）

- 模型显存占用与量化技术：微调中 GPU 算力测算算法、GPU 芯片性能分析、模型运行算力要求
- Transformers 原生支持的大模型量化算法：PTQ（训练后量化）、QAT（量化感知训练）
- AWQ（激活感知权重量化算法）
- GPTQ（专为 GPT 设计的模型量化算法）

### 语言模型训练数据（5 天）

- 数据来源：通用数据、专业数据
- 数据处理：低质过滤、冗余去除、隐私消除
- 数据影响分析：数据规模影响、数据质量影响、数据多样性影响
- 开源数据集合：Pile、ROOTS、RefinedWeb、SlimPajama

### 大模型评估（5 天）

- 模型评估介绍
- 大语言模型评估体系：知识与能力、伦理与安全、垂直领域评估
- 大语言模型评估方法：评估指标、评估方法
- 大语言模型评估实践：基础模型评估、SFT/RL 模型评估

### Multimodal（多模态）（20 天）

- 什么是多模态模型
- 多模态的应用场景
- AIGC 是什么
- AIGC 的应用场景
- 图像生成算法
- 基于扩散模型的算法
- DALLE-3 与 Midjourney
- Stable Diffusion 与 ControlNet
- 语音生成技术
- 主流 TTS 技术

---

## 附：提取口径

- 原图 2762 × 8111 px，OCR 共识别 508 个文本块，按位置去重后 491 个节点。
- 图片本身没有可复制的文本层，所以走「分块 OCR + 坐标归并 + 看连线校层级」三步；不靠纯 OCR 猜缩进，因为 XMind 节点的横坐标受父节点宽度影响，单看 x 会错判层级。
- 4 个一级分支：阶段 1 大模型基础（红）、阶段 2 RAG 应用开发工程（橙）、阶段 3 Agent 应用架构（黄）、阶段 4 微调与私有化部署（绿）。
- 每个二级分支后的天数（5 天 / 60 天 / 20 天…）是原图标注的课程时长，已保留。
