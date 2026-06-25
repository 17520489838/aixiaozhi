# 小智医院助手 — AI 驱动的智能医疗导诊与挂号系统

[![Spring Boot](https://img.shields.io/badge/Spring%20Boot-3.2.6-brightgreen)](https://spring.io/projects/spring-boot)
[![LangChain4j](https://img.shields.io/badge/LangChain4j-1.0.0--beta3-blue)](https://docs.langchain4j.dev/)
[![Vue](https://img.shields.io/badge/Vue-3.4-4FC08D)](https://vuejs.org/)
[![Java](https://img.shields.io/badge/Java-17-orange)](https://www.oracle.com/java/)
[![License](https://img.shields.io/badge/License-MIT-yellow)](LICENSE)

---

## 📖 目录

- [简介](#-简介)
- [项目背景与动机](#-项目背景与动机)
- [核心功能](#-核心功能)
- [技术栈与架构](#-技术栈与架构)
- [快速开始](#-快速开始)
- [使用示例](#-使用示例)
- [测试](#-测试)
- [项目结构](#-项目结构)
- [挑战与解决方案](#-挑战与解决方案)
- [未来改进 / 路线图](#-未来改进--路线图)
- [许可证](#-许可证)

---

## 📋 简介

**小智医院助手**是一个基于 **LangChain4j** + **Spring Boot 3** + **Vue 3** 的全栈 AI 对话应用，模拟三甲医院的智能客服系统。它利用大语言模型（LLM）实现 AI 分导诊、智能预约/取消挂号等功能，并通过 **RAG（检索增强生成）** 技术让 AI 能够基于医院知识库回答患者问询。

适用于：AI 应用开发学习者、Java 全栈开发者、对 **LLM + 企业级后端集成**感兴趣的技术面试展示。

---

## 🎯 项目背景与动机

本项目源于**医疗场景下的 AI 落地实践**，旨在展示以下技术能力：

1. **LangChain4j 框架**在 Spring Boot 生态中的完整集成（AI Service、Tool Calling、Chat Memory、RAG）；
2. **多模型接入**与**流式输出**在真实业务场景中的应用；
3. 将传统 **Java EE 技术栈（MySQL + MyBatis-Plus）** 与现代 **AI 技术栈（向量数据库 + LLM）** 无缝融合。

目标用户：
- **学习者**：通过该项目掌握 LangChain4j 的全链路开发流程；
- **面试官**：评估候选人在 AI 工程化、架构设计、全栈开发等方面的综合能力。

---

## ✨ 核心功能

| 功能模块 | 说明 |
|---------|------|
| **AI 智能对话** | 支持流式（Streaming）对话，用户提问后实时逐字返回回答 |
| **AI 分导诊** | 根据患者病情描述，智能推荐最合适的就诊科室 |
| **智能预约挂号** | AI 收集患者信息（姓名、身份证、科室、日期、时间），通过 Tool Calling 完成数据库预约 |
| **智能取消挂号** | AI 根据用户提供的信息查询预约记录并取消 |
| **号源查询** | 查询指定科室、日期、时间段是否有可用号源 |
| **RAG 知识库问答** | 基于医院知识库（Markdown 文档 → 向量化 → Pinecone）回答医院地址、科室介绍、专家团队等问题 |
| **多会话管理** | 基于 MongoDB 持久化聊天历史，支持多轮对话上下文理解 |

> ![对话界面截图](screenshot-chat.png)
> *聊天界面截图 — 请使用实际截图替换此占位符*

---

## 🛠️ 技术栈与架构

### 技术栈一览

| 层次 | 技术 | 用途 |
|------|------|------|
| **语言** | Java 17 | 后端开发语言，利用 `--enable-preview` 特性 |
| **框架** | Spring Boot 3.2.6 | 应用主框架，IoC 容器 + Web 层 |
| | LangChain4j 1.0.0-beta3 | AI 编排框架：AI Service、Tool、Memory、RAG |
| | MyBatis-Plus 3.5.11 | ORM 持久层 |
| **AI 模型** | DeepSeek Chat（OpenAI 协议） | 主对话模型 |
| | 阿里云百炼 Qwen-Plus | 流式对话 + 嵌入模型 |
| | 通义万相 Wanx 2.1 | AI 图片生成（测试） |
| **数据库** | MySQL | 预约挂号业务数据 |
| | MongoDB | 聊天历史持久化 |
| | Pinecone（向量数据库） | 知识库文档向量存储与语义检索 |
| **流式** | Spring WebFlux + Reactor | SSE 流式响应 |
| **文档** | Knife4j (Swagger) | API 接口文档 |
| **前端** | Vue 3 + Vite 5 | SPA 聊天界面 |
| **构建** | Maven | 后端构建 |
| **工具** | Lombok | 简化 POJO |

### 整体架构

```
┌──────────────────────────────────────────────────────────┐
│                    前端 (Vue 3 + Vite)                    │
│  ┌──────────────────────────────────────────────────────┐ │
│  │          小智医院助手 - 聊天界面 (App.vue)            │ │
│  │  流式响应渲染 · 快捷问题 · 对话气泡 · 加载动画        │ │
│  └──────────────┬───────────────────────────────────────┘ │
│                 │ HTTP POST /api/xiaozhi/chat             │
│                 │ (Vite proxy → localhost:8082)           │
└─────────────────┼────────────────────────────────────────┘
                  │
┌─────────────────┴────────────────────────────────────────┐
│              后端 (Spring Boot 3.2.6)                     │
│                                                           │
│  ┌─────────────────────────────────────────────────────┐  │
│  │  XiaozhiController                                  │  │
│  │  POST /xiaozhi/chat → Flux<String> (SSE 流式)      │  │
│  └────────────────────┬────────────────────────────────┘  │
│                       │                                    │
│  ┌────────────────────▼────────────────────────────────┐  │
│  │  XiaozhiAgent (@AiService)                          │  │
│  │   · System Prompt (xiaozhi-system.txt)              │  │
│  │   · Streaming Chat Model (Qwen-Plus)                │  │
│  │   · Chat Memory (MongoDB, 20 条窗口)                 │  │
│  │   · Tools (预约/取消/查询号源)                        │  │
│  │   · Content Retriever (Pinecone RAG)                │  │
│  └──┬──────────────┬──────────────┬────────────────────┘  │
│     │              │              │                        │
│     ▼              ▼              ▼                        │
│  ┌──────┐   ┌────────────┐  ┌─────────────┐              │
│  │Qwen  │   │Pinecone    │  │Appointment  │              │
│  │LLM   │   │向量数据库  │  │Tools        │              │
│  │      │   │(RAG检索)   │  │(Tool Calling)│              │
│  └──────┘   └────────────┘  └──────┬──────┘              │
│                                     │                      │
│                              ┌──────▼──────┐               │
│                              │ MyBatis-Plus │              │
│                              │ MySQL        │              │
│                              └─────────────┘               │
│                                                           │
│  ┌─────────────────────────────────────────────────────┐  │
│  │  MongoDB (ChatMemoryStore)                          │  │
│  │  持久化每条 memoryId 的对话历史                       │  │
│  └─────────────────────────────────────────────────────┘  │
└───────────────────────────────────────────────────────────┘
```

### 技术选型说明

| 决策 | 理由 |
|------|------|
| **LangChain4j 而非直接调用 API** | 提供声明式 `@AiService`、Tool Calling、Chat Memory、RAG 的一站式抽象，大幅减少样板代码 |
| **双模型（DeepSeek + Qwen）** | DeepSeek 作为主对话模型（性价比高），Qwen-Plus 作为流式模型（阿里云百炼生态支持好），展示多模型适配能力 |
| **Pinecone 而非本地向量存储** | 生产级云向量数据库，免运维，支持 Serverless 模式，适合演示 RAG 架构 |
| **MongoDB 存储聊天记录** | NoSQL 灵活模式，天然适配 JSON 格式的消息序列化，upsert 操作语义简洁 |
| **WebFlux 流式响应** | 避免等待完整 LLM 响应，提升用户体验，同时展示响应式编程技能 |
| **MyBatis-Plus** | 国产 ORM 增强框架，代码生成效率高，适合业务 CRUD 场景 |

### 关键设计模式

- **AI Service 模式**（LangChain4j）：通过接口注解声明式定义 AI 行为，框架自动生成代理实现类
- **Tool Calling 模式**：将预约挂号等业务操作封装为 `@Tool`，LLM 自主决定何时调用
- **RAG（检索增强生成）**：先语义检索知识库，再将检索结果作为上下文注入 LLM 提示词
- **策略模式**：注释掉的 `InMemoryEmbeddingStore` → `PineconeEmbeddingStore` 的平滑演进说明

---

## 🚀 快速开始

### 环境依赖

| 依赖 | 版本要求 |
|------|---------|
| JDK | 17+ |
| Node.js | 18+ |
| Maven | 3.8+ |
| MySQL | 8.0+ |
| MongoDB | 6.0+ |
| Pinecone 账号 | 免费版即可 |

### 1️⃣ 克隆与配置

```bash
# 后端项目
git clone <your-repo-url>/xiaozhiyiliao.git
cd xiaozhiyiliao

# 前端项目（独立目录）
cd ../xiaozhi
```

### 2️⃣ 环境变量设置

后端所需的 API Key 通过环境变量注入（不要硬编码在配置文件中）：

```bash
# DeepSeek API Key（或任意 OpenAI 兼容接口 Key）
export MY_AI_KEY=sk-your-deepseek-api-key

# 阿里云百炼 API Key（用于 Qwen 模型与向量化）
export MY_AI_LANGCHAIN4J_KEY=sk-your-dashscope-api-key

# Pinecone API Key
export PINECONE_KEY=pcsk-your-pinecone-api-key
```

### 3️⃣ 数据库初始化

```sql
-- 创建 MySQL 数据库
CREATE DATABASE guiguxiaozhi CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci;

-- 预约表（启动前需手动创建）
CREATE TABLE appointment (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    username VARCHAR(50) NOT NULL,
    id_card VARCHAR(20) NOT NULL,
    department VARCHAR(50) NOT NULL,
    date VARCHAR(20) NOT NULL,
    time VARCHAR(10) NOT NULL,
    doctor_name VARCHAR(50)
);
```

MongoDB 无需手动建库，应用启动后自动创建 `chat_memory_db` 数据库。

### 4️⃣ 上传知识库（首次启动前执行）

执行 `LLMTest.testUploadKnowledgeLibrary()` 将 `D:/LC4jziliao/knowledge/` 目录下的 Markdown 文档向量化并存入 Pinecone。

### 5️⃣ 启动后端

```bash
cd xiaozhiyiliao
mvn clean compile
mvn spring-boot:run
# 服务启动于 http://localhost:8082
```

### 6️⃣ 启动前端

```bash
cd xiaozhi
npm install
npm run dev
# 开发服务器启动于 http://localhost:8083（自动代理 /api → 8082）
```

### 7️⃣ 验证

打开浏览器访问 `http://localhost:8083`，即可看到聊天界面。

> **注意**：前端通过 Vite 代理将 `/api` 请求转发到后端 8082 端口，所以在 `index.html` 中无需硬编码后端地址。

---

## 💡 使用示例

### 示例 1：AI 分导诊

**用户输入**：
```
我最近头痛得厉害，还伴有视力模糊，应该挂哪个科室？
```

**AI 响应**（流式输出，逐字显示）：
```
您好！根据您的症状（头痛 + 视力模糊），建议您优先挂【神经内科】进行排查。
北京协和医院神经内科是全国顶尖的重点专科，位于东院门诊楼6层。
您需要我帮您预约挂号吗？
```

### 示例 2：智能预约挂号

**用户输入**：
```
帮我挂一个后天上午的神经内科号
```

**AI 响应**：
```
好的，我来帮您预约神经内科的号源。请问您需要提供以下信息：
1. 患者姓名
2. 身份证号
3. 是否有指定的医生？如果没有，我为您推荐一位。
```

当用户提供信息后，AI 调用 `@Tool(name="预约挂号")` 将数据写入 MySQL，并返回预约结果。

### 示例 3：RAG 知识库问答

**用户输入**：
```
协和医院东单院区的门诊时间是多少？
```

**AI 响应**（从 Pinecone 检索 `医院信息.md` 后回答）：
```
北京协和医院东单院区的门诊开放时间为：
工作日：8:00 - 17:30
急诊：24小时开放
地址：北京市东城区帅府园一号
```

### 示例 4：API 调用（直接测试后端）

```bash
curl -X POST http://localhost:8082/xiaozhi/chat \
  -H "Content-Type: application/json" \
  -d '{"memoryId": 1, "message": "你好"}'
```

返回 SSE 流式数据：
```
data:你好！我是硅谷小智，北京协和医院的智能客服助手。

data:有什么可以帮助您的吗？
```

---

## 🧪 测试

项目包含 4 个测试类，覆盖主要功能模块：

```bash
# 运行所有测试
mvn test
```

| 测试类 | 覆盖内容 |
|--------|---------|
| `LLMTest` | GPT-4o-mini 接入、Qwen 对话、通义万相 AI 绘图、Pinecone 向量化与入库、知识库批量上传 |
| `AIServiceTest` | `@AiService` 声明式服务测试（编程式 AiServices.create + Spring Boot 自动注入） |
| `AppointmentServiceTest` | 预约记录的查询、保存、删除 CRUD 测试 |
| `MongoCrudTest` | MongoDB 的插入、查询、修改、删除操作用于验证 ChatMemoryStore 底层存储 |

---

## 📁 项目结构

### 后端（xiaozhiyiliao）

```
xiaozhiyiliao/
├── pom.xml                                    # Maven 依赖管理（Spring Boot、LangChain4j、MyBatis-Plus 等）
├── src/
│   ├── main/
│   │   ├── java/com/atguigu/java/ai/langchain4j/
│   │   │   ├── XiaozhiApp.java                # Spring Boot 入口类
│   │   │   ├── assistant/
│   │   │   │   ├── Assistant.java             # 简单 AI Service 接口（非流式，用于测试）
│   │   │   │   └── XiaozhiAgent.java          # 核心 AI Service：流式、RAG、Tool、Memory 全功能
│   │   │   ├── bean/
│   │   │   │   ├── ChatForm.java              # 请求体（memoryId + message）
│   │   │   │   └── ChatMessages.java          # MongoDB 聊天消息文档映射
│   │   │   ├── config/
│   │   │   │   ├── XiaozhiAgentConfig.java    # AI Agent 装配：ChatMemory、ContentRetriever
│   │   │   │   └── EmbeddingStoreConfig.java  # Pinecone 向量数据库配置
│   │   │   ├── controller/
│   │   │   │   └── XiaozhiController.java     # REST 控制器，暴露 /xiaozhi/chat 流式接口
│   │   │   ├── entity/
│   │   │   │   └── Appointment.java           # 预约挂号实体（@TableId 自增主键）
│   │   │   ├── mapper/
│   │   │   │   └── AppointmentMapper.java     # MyBatis-Plus Mapper（继承 BaseMapper）
│   │   │   ├── service/
│   │   │   │   ├── AppointmentService.java    # 预约业务接口
│   │   │   │   └── impl/AppointmentServiceImpl.java  # 实现：LambdaQueryWrapper 条件查询
│   │   │   ├── store/
│   │   │   │   └── MongoChatMemoryStore.java  # MongoDB 实现 ChatMemoryStore 接口
│   │   │   └── tools/
│   │   │       └── AppointmentTools.java      # AI Tool：预约挂号、取消挂号、查询号源
│   │   └── resources/
│   │       ├── application.properties         # 所有配置（数据源、模型、日志）
│   │       ├── AppointmentMapper.xml          # MyBatis XML（空，使用 MyBatis-Plus 自动 SQL）
│   │       └── xiaozhi-system.txt             # AI 系统提示词（定义角色、规则、功能边界）
│   └── test/
│       └── java/com/atguigu/java/ai/langchain4j/
│           ├── LLMTest.java                   # 大模型集成测试
│           ├── AIServiceTest.java             # AI Service 声明式服务测试
│           ├── AppointmentServiceTest.java    # 预约业务 CRUD 测试
│           └── MongoCrudTest.java             # MongoDB 持久化测试
```

### 前端（xiaozhi）

```
xiaozhi/
├── index.html                     # HTML 入口，标题 "小智医院助手"
├── package.json                   # 依赖：Vue 3.4 + Vite 5
├── vite.config.js                 # Vite 配置：端口 8083，/api 代理到 8082
└── src/
    ├── main.js                    # Vue 应用入口
    ├── App.vue                    # 核心组件：聊天界面全部逻辑（含流式响应处理）
    └── styles/
        └── main.css               # 全局样式：渐变背景、动画、响应式布局
```

### 知识库目录（外部）

```
D:/LC4jziliao/knowledge/
├── 医院信息.md                    # 医院介绍、地址、交通、门诊时间
├── 科室信息.md                    # 全部科室列表（内科/外科/其他）
├── 神经内科.md                    # 科室详情、专家团队介绍
├── 口腔科.md                      # [待补充内容]
├── 医院信息.txt                   # 文本格式备份
└── 科室信息.txt                   # 文本格式备份
```

---

## ⚡ 挑战与解决方案

### 挑战 1：多模型集成与统一抽象

**问题**：项目中需要同时接入 **DeepSeek（OpenAI 协议）** 和 **阿里云百炼 Qwen** 两个不同的 LLM，它们有着不同的 SDK 和认证方式。如何做到统一管理且不耦合具体模型？

**方案**：利用 LangChain4j 的 **Spring Boot Starter** 的多模型注册能力。在 `application.properties` 中分别配置各自的 API Key 和模型名，通过 Bean 名称注入不同场景：

- `openAiChatModel` → 通用对话（默认配置 DeepSeek）
- `qwenChatModel` / `qwenStreamingChatModel` → 流式对话 + 嵌入向量
- `@AiService` 的 `chatModel` / `streamingChatModel` 属性显式绑定到指定 Bean

```java
// XiaozhiAgent.java —— 显式指定流式模型和 RAG 组件
@AiService(
    streamingChatModel = "qwenStreamingChatModel",
    chatMemoryProvider = "chatMemoryProviderXiaozhi",
    tools = "appointmentTools",
    contentRetriever = "contentRetrieverXiaozhiPincone"
)
```

**效果**：新增模型只需要加配置 + 加依赖，无需改动业务代码。

### 挑战 2：对话历史的持久化与多会话管理

**问题**：LangChain4j 默认的 `ChatMemory` 存储在应用内存中，服务重启后对话丢失。且「同一用户不同会话」需要 `memoryId` 隔离。

**方案**：实现 `ChatMemoryStore` 接口，底层使用 MongoDB 持久化：

- 每条对话按 `memoryId` 存储为 JSON 字符串
- 使用 `upsert` 操作，兼顾插入和更新
- 窗口大小限制为 20 条消息，防止 Token 溢出

```java
// MongoChatMemoryStore.java —— upsert 实现增量更新
@Override
public void updateMessages(Object memoryId, List<ChatMessage> messages) {
    Criteria criteria = Criteria.where("memoryId").is(memoryId);
    Update update = new Update();
    update.set("content", ChatMessageSerializer.messagesToJson(messages));
    mongoTemplate.upsert(query, update, ChatMessages.class);
}
```

### 挑战 3：本地嵌入存储到云端向量数据库的演进

**问题**：初期使用 `InMemoryEmbeddingStore` 做 RAG，但每次重启服务都需要重新向量化文档，且数据无法跨实例共享。

**方案**：迁移到 **Pinecone Serverless** 向量数据库。通过 `PineconeEmbeddingStore.builder()` 配置索引参数（维度、云厂商、区域），将知识库文档一次性向量化后云端存储，后续仅做检索。

```java
// EmbeddingStoreConfig.java —— Pinecone 云向量数据库
PineconeEmbeddingStore.builder()
    .apiKey(System.getenv("PINECONE_KEY"))
    .index("my-index")
    .nameSpace("my-xiaozhi")
    .createIndex(PineconeServerlessIndexConfig.builder()
        .cloud("AWS")
        .region("us-east-1")
        .dimension(embeddingModel.dimension())
        .build())
```

注释中保留的 `InMemoryEmbeddingStore` 代码展示了完整的技术演进路线。

### 挑战 4：大模型幻觉对业务数据的影响

**问题**：AI 在调用 `bookAppointment` 工具时，可能"幻觉"出一个不存在的自增 ID，导致 `MyBatis-Plus` 插入时报主键冲突。

**方案**：在工具方法中显式重置 ID 为 null：

```java
// AppointmentTools.java —— 防止大模型幻觉
if (appointmentDB == null) {
    appointment.setId(null);  // 防止大模型幻觉设置了id
    if (appointmentService.save(appointment)) {
        return "预约成功，并返回预约详情";
    }
}
```

### 挑战 5：流式响应的前端消费

**问题**：后端使用 WebFlux `Flux<String>` 返回 SSE 流，前端需要实时渲染增量文本，不能等完整响应。

**方案**：前端使用 `ReadableStream` API 逐块读取：

```javascript
// App.vue —— Web Streams API 消费流式响应
const reader = response.body.getReader();
const decoder = new TextDecoder('utf-8');
while (true) {
    const { done, value } = await reader.read();
    if (done) break;
    const chunk = decoder.decode(value, { stream: true });
    aiMessage += chunk;
    this.messages[tempMessageIndex].content = aiMessage;  // 实时更新 DOM
}
```

---

## 🗺️ 未来改进 / 路线图

- [ ] **医生排班系统**：实现 `queryDepartment` 方法中的 TODO，维护真实排班数据与号源余量
- [ ] **用户认证**：接入 Spring Security / JWT，实现用户登录和会话绑定
- [ ] **多轮对话优化**：引入摘要式记忆，突破 20 条窗口限制
- [ ] **管理后台**：支持查看/管理预约记录、知识库文档上传
- [ ] **模型切换 UI**：前端增加选择 DeepSeek / Qwen 的下拉框
- [ ] **语音交互**：集成语音识别（ASR）+ 语音合成（TTS）
- [ ] **Docker 化部署**：提供 `docker-compose.yml` 一键启动所有服务
- [ ] **前端框架升级**：引入 Element Plus / Naive UI，提升组件复用性

---

## 📄 许可证

本项目基于 **MIT License** 开源。你可以自由使用、修改和分发本项目的代码，但需保留原始版权声明。

---

> **说明**：本项目为学习演示项目，不构成医疗建议。实际部署前请替换所有占位 API Key 和密码，并添加必要的安全措施（如 HTTPS、请求频率限制、敏感数据脱敏）。
