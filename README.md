<div align="center">
  <h1>Intelligent-workflow，智能体</h1>
  <h5>C2B2C模式，开发者上架 RAG、多模态、工具、工作流、MCP 等智能体。由Spring Cloud + Spring AI 的智能体应用市集，支持个人订阅使用与企业接入</h5>
</div>

## 配置要求

<div align="center">
    <img src="https://img.shields.io/badge/Java-17+ -6DB33F?style=flat-square&logo=java&logoColor=white" alt="Java" />
    <img src="https://img.shields.io/badge/springCloud-2025.+ -6DB33F?style=flat-square&logo=cloud &logoColor=white" alt="cloud" />
    <img src="https://img.shields.io/badge/SpringBoot-3.+ -6DB33F?style=flat-square&logo=springboot&logoColor=white" alt="Spring Boot" />
    <img src="https://img.shields.io/badge/MySQL-8.+ -6DB33F?style=flat-square&logo=mysql&logoColor=white" alt="mysql" />
    <img src="https://img.shields.io/badge/Redis-7.+ -6DB33F?style=flat-square&logo=redis&logoColor=white" alt="redis" />
    <img src="https://img.shields.io/badge/Spring%20AI-1.1.+ -6DB33F?style=flat-square&logo=spring&logoColor=white" alt="spring ai" />
    <img src="https://img.shields.io/badge/Node.js-20.+ -6DB33F?style=flat-square&logo=vuedotjs&logoColor=white" alt="vue" />
</div>

---

# 前端说明

| 多模态 | <img src="说明/1.png" alt="封面" style="zoom:50%;" /> |
| ------ | ----------------------------------------------------- |
|        |                                                       |

# 后端说明

## RAG智能体

```mermaid
flowchart TD
    %% ==================== 样式定义 ====================
    classDef fe fill:#e1bee7,stroke:#6a1b9a,stroke-width:2px;
    classDef ctrl fill:#bbdefb,stroke:#1565c0,stroke-width:2px;
    classDef svc fill:#c8e6c9,stroke:#2e7d32,stroke-width:2px;
    classDef ag fill:#ffecb3,stroke:#f57f17,stroke-width:2px;
    classDef rd fill:#ffccbc,stroke:#bf360c,stroke-width:2px;
    classDef llm fill:#b2ebf2,stroke:#006064,stroke-width:2px;

    %% ==================== 1. 完整对话请求链路 ====================
    subgraph MAIN ["【完整对话请求链路】"]
        direction TB
        Start(("前端传参<br/>question + sessionId")):::fe
        
        C1["AgentController.chat()"]:::ctrl
        C2["AgentServiceImpl.chat()"]:::svc
        
        S1["1. 调用独立RouteAgent意图识别(无记忆专用routeChatClient)<br/>2. 清洗路由返回文本<br/>解析AgentTypeEnum智			能体标识<br/>3. SpringUtil动态扫描所有Agent实现类<br/>匹配对应业务智能体"]:::svc
        subgraph MATCH ["智能体路由匹配"]
            direction TB
            M1["KNOWLEDGE → KnowledgeAgent<br/>（纯RAG知识库问答）"]:::ag
            M2["RECOMMEND → RecommendAgent<br/>（Tool课程工具调用）"]:::ag
            M3["ROUTE / 无匹配 → chat处理"]:::ag
        end
        
        S4["执行目标Agent.processStream()<br/>返回Flux流式事件流"]:::svc
        
        subgraph FLUX ["Flux 流式事件处理细节"]
            direction TB
            F1["4.1 Redis Hash写入<br/>GENERATE_STATUS_KEY（标记生成中）"]:::rd
            F2["4.2 Reactor流式逐块<br/>返回文本DATA事件"]:::llm
            F3["4.3 前端stop → 删除Redis标识<br/>takeWhile终止流"]:::rd
            F4["4.4 流结束读取ToolResultHolder<br/>封装PARAM结构化事件返回前端"]:::ag
            F5["4.5 会话取消/完成 → 自动清理Redis标记<br/>保存中断对话历史"]:::rd
        end
        
        %% 主链路连线
        Start --> C1 --> C2 --> S1
        S1 --> M1
        S1 --> M2
        S1 --> M3
        M1 --> S4
        M2 --> S4
        M3 --> S4
        S4 --> F1 --> F2
        F2 -->|流正常结束| F4 --> F5
        
        %% 流内中断连线
        F2 -.->|前端stop触发| F3
        F3 -.->|takeWhile终止| F2
    end

    %% ==================== 2. 停止生成流程 ====================
    subgraph STOP_FLOW ["【停止生成流程】"]
        direction LR
        SS(("前端调用stop(sessionId)<br/>RouteAgent.stop()")):::fe
        SD["删除Redis会话生成状态HashKey"]:::rd
        ST["takeWhile判断key不存在<br/>直接终止LLM调用，释放资源"]:::llm
        
        SS --> SD --> ST
    end

    %% ==================== 3. 单智能体内部执行模板 ====================
    subgraph ABSTRACT ["【单智能体内部执行模板 (AbstractAgent抽象封装)】"]
        direction TB
        A1["1. 生成全局唯一requestId，绑定单次请求<br/>2. 构建ChatRequest,注入：系统提示词 / 工具列表 / RAG检索Advisor 				/ 工具上下文<br/>3. 流式调用LLM,逐块封装ChatEventVO事件<br/>4. 完成后读取本次请求全部工具调用结果,追加结构				化参数事件<br/>5. 统一处理会话记忆读写、中断兜底记录"]:::ag
    end

    %% ==================== 跨模块关联 ====================
    %% 业务智能体基于抽象模板执行
    M1 -.-o|执行业务| A1
    
    %% 停止流程与主链路的交互
    F3 -.->|调用| SD
    ST -.->|中断信号| F2
```

## 循环智能体



## 路由智能体

迭代过程

|               业务难点               |                         业务场景                         |                           解决方案                           |                           选型理由                           |
| :----------------------------------: | :------------------------------------------------------: | :----------------------------------------------------------: | :----------------------------------------------------------: |
| 意图识别受历史会话干扰，路由判断错误 | RouteAgent 复用全局带记忆 ChatClient，上下文污染意图判断 | 单独注入 routeChatClient，路由智能体 advisors 返回空，关闭会话记忆 | 路由仅做单次输入意图分类，不需要历史上下文，独立客户端彻底隔离干扰 |
| 前端停止按钮无效，后端持续消耗 token |         无全局状态管控，LLM 流式调用无法外部终止         | Redis Hash 存储会话生成标记，Reactor takeWhile 循环判断 key 存在性；stop 接口删除 key 终止流 | 纯内存变量集群多实例失效，Redis 分布式管控全实例会话状态，轻量无锁 |
|    工具调用结构化数据前端无法获取    |      LLM 内部调用工具，结果仅参与上下文，无透传通道      | ThreadLocal 全局容器 ToolResultHolder 绑定 requestId 存储工具实体，流结束封装 PARAM 事件返回 | 不污染对话文本流，结构化数据单独事件分发，前端区分文本与业务数据 |

**优化迭代过程**

1. 早期路由共用全局 ChatClient，多轮对话后意图识别准确率不足 60%；拆分独立无记忆 routeChatClient，识别准确率提升至 95% 以上。
2. 最初无生成状态管控，前端停止后 LLM 继续输出，造成 token 资源浪费；引入 Redis 分布式状态开关，中断后立刻终止模型调用，月 token 消耗下降 30%。
3. 工具调用结果仅内部使用，前端无法展示课程结构化信息；新增 ToolResultHolder + 参数事件透传，实现图文混合展示页面。

- 路由意图识别单次平均耗时 25ms；
- 普通闲聊流式首块输出 P95 < 120ms；

## image智能体

迭代过程

|            业务难点            |                   业务场景                   |                           解决方案                           |                           选型理由                           |
| :----------------------------: | :------------------------------------------: | :----------------------------------------------------------: | :----------------------------------------------------------: |
|   超大图片识别超时、内存溢出   |    用户上传高清大图，二进制加载占用堆内存    |        控制器前置校验尺寸上限 2048*2048，超限直接拒绝        |  提前拦截，避免无效调用 LLM，降低接口超时概率，控制内存占用  |
|    输入文本存在敏感违规内容    |   提问附带涉敏文字，送入大模型输出违规内容   | 全局拦截器 SensitiveWordBs 预处理参数，命中敏感词直接拦截返回 | Web 层前置拦截，无需进入 AI 业务逻辑，减少 token 消耗，满足内容安全规范 |
| 图片二进制跨节点传递路径不兼容 | 本地文件路径容器间无法共享，直接传文件易丢失 | 全局统一 Base64 编码在 State 状态内流转，纯文本字符串无环境依赖 | Base64 是多模态 LLM 标准入参格式，跨节点序列化无丢失，适配分布式场景 |

**优化迭代过程**

1. 初期无图片尺寸校验，大量大图导致视觉接口超时率 15%；增加 2048 尺寸限制，超时率降至 1% 以内。
2. 敏感词校验放在 AI 服务内部，大量违规请求消耗 token；前置拦截器，直接阻断非法请求，节省模型调用成本。
3. 本地文件直接传递 File 对象，容器多实例部署路径不存在；统一 Base64 流转，彻底解决路径兼容问题。

## MCP

MCP（Model Context Protocol）把「工具能力」与「对话应用」彻底拆开：**mcp-serve 只负责暴露工具**，**mcp-client 只负责消费工具**。客户端启动时自动拉取服务端工具清单，注册为 `ToolCallbackProvider` 挂到 `ChatClient`，模型即可在对话中按需调用远程工具，无需在客户端硬编码任何工具实现。

### model

| 模块      | 端口 | 角色           | 技术要点                                                            |
| :-------- | :--- | :------------- | :------------------------------------------------------------------ |
| mcp-serve | 8081 | MCP 工具提供方 | `spring-ai-starter-mcp-server-webflux`，`@Tool` + `@ToolParam` 声明工具，Streamable HTTP `/mcp` 对外提供服务 |
| mcp-client | 8080 | MCP 工具调用方 | `spring-ai-starter-mcp-client-webflux` + `spring-ai-starter-model-openai`，自动装配 `ToolCallbackProvider` 注入 `ChatClient` |

### 调用链路

1. **启动期（服务端）**：[McpConfig](file:///d:/a.github/intelligent-workflow/spring-intelligent/mcp-serve/src/main/java/start/config/McpConfig.java) 通过 `List<ToolCallback> mcpTools(...)` 把 `Tool1`、`Tool2` 中所有 `@Tool` 方法注册为可对外暴露的 MCP 工具，服务端以 `stateless` 模式在 `/mcp` 端点提供 Streamable HTTP 服务。
2. **启动期（客户端）**：`spring-ai-starter-mcp-client-webflux` 依据 `spring.ai.mcp.client.streamable-http.connections.weather-server` 配置连接 `http://localhost:8081/mcp`，自动装配 `ToolCallbackProvider` 并完成 `tools/list` 拉取。
3. **对话期**：`ChatClient` 携带 MCP 工具定义发送给模型；模型决定调用某工具并返回 `tool_call`（工具名 + 参数）；客户端经 MCP 协议下发 `tools/call`，服务端执行对应 `@Tool` 方法并返回结果；结果回填对话上下文后由模型生成最终回答。
4. **结果透传**：服务端工具均以结构化对象/文本返回（如 `WeatherDTO` 的字段通过 `@JsonPropertyDescription` 描述），保证模型能稳定理解字段语义，而非依赖自然语言猜测。



