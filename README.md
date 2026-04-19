# langgraph-study

## 项目介绍

本仓库是个人 **Java AI Agent** 学习与实践项目，基于 **Spring Boot**、**LangChain4j** 与 **LangGraph4j**，探索多模型路由、意图与场景分类、**ReAct**（`AgentExecutor`）与 **Plan-and-Execute**（自定义 `StateGraph`）、RAG（Milvus + 向量检索）以及联网搜索（Tavily）等能力的组合方式。

代码按包划分职责：`llm`（模型工厂与路由）、`act`（意图、执行器、HTTP 管理接口）、`knowledge`（检索与编排入口 `IntelligentAgentService`）、`config`（向量与 LLM Bean）、`common`（枚举与图状态）。

更完整的方法论与架构说明见 [`docs/`](docs/) 下三篇文档（上下文双表、提示词与技能管理、开发指南）。

## 项目规划

### 中长期（与文档路线图对齐）

与 [企业级 Java AI Agent 项目开发指南简化版](docs/企业级%20Java%20AI%20Agent%20项目开发指南简化版.md) 第五节一致，可分阶段推进：

| 阶段 | 目标 |
|:---|:---|
| Phase 1 | 跑通 ReAct、工具调用、动态模型配置 |
| Phase 2 | Checkpoint 持久化、对话恢复、**MySQL 双表**（脚本见 [`docs/mysql/`](docs/mysql/)） |
| Phase 3 | RAG 与 Milvus、文档摄入管道 |
| Phase 4 | 多模式编排（Plan-and-Execute 深化） |
| Phase 5 | 提示词/工具版本化、可观测性与生产增强 |

### 近期

- 保持工程可编译、可运行测试；按需配置 `OPENAI_API_KEY`、Milvus、Tavily。
- 将应用侧与 **MySQL** 的 JDBC/JPA 接入与 Phase 2 对齐（表结构以 `docs/mysql/schema.sql` 为准）。

## 运行与配置

- **构建**：`./mvnw.cmd clean verify`（Windows）或 `./mvnw clean verify`。
- **模型**：在环境或配置中提供 `OPENAI_API_KEY`；可选 `TAVILY_API_KEY` / `tavily.api-key` 用于联网搜索。
- **Milvus**：默认连接 `localhost:19530`（见 `application.yaml`）。
- **演示 Runner**：使用 Spring Profile `demo` 时启动会跑两条示例问题（`act.AgentRunner`）。

## 文档与数据库脚本

| 资源 | 说明 |
|:---|:---|
| [docs/企业级 Java AI Agent 项目开发指南简化版.md](docs/企业级%20Java%20AI%20Agent%20项目开发指南简化版.md) | 总览与路线图 |
| [docs/企业级 AI Agent 上下文工程范式详解v0.1：双表双模型架构.md](docs/企业级%20AI%20Agent%20上下文工程范式详解v0.1：双表双模型架构.md) | A/B 表与压缩模型 |
| [docs/企业级 AI Agent 系统提示词工程与技能管理范式详解v0.1.md](docs/企业级%20AI%20Agent%20系统提示词工程与技能管理范式详解v0.1.md) | 提示词与技能注册 |
| [docs/mysql/schema.sql](docs/mysql/schema.sql) | MySQL 建表 |
| [docs/mysql/seed.sql](docs/mysql/seed.sql) | 测试数据示例 |

## 许可证

学习用途；如需开源许可证请自行补充。
