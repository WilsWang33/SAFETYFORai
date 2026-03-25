# SafetyAI 统一更新文档

## 2026-03-25

- **AI 命名**：Sentinel-Arch
- **更新简介**：
  - 引入 **Room** 持久化：`threats`、`threat_timeline`、`blocked_rules` 三张表；`SafetyAiApplication` 启动时 `AppBootstrap` 空库种子数据（样例威胁 + 默认拦截规则）。
  - 首页改为 **威胁列表**（`RecyclerView` + `ThreatListViewModel`），支持 FAB 添加随机样例威胁；点击条目进入详情。
  - **威胁详情**：展示评分与依据、**处置状态**（`ThreatStatus`：OPEN/TRIAGED/MITIGATED/CLOSED）Spinner + 应用按钮写入时间线、备注输入写入时间线、时间线列表。
  - **拦截规则页**（菜单进入）：按 `ThreatSource` 切换来源，列表展示规则 ID，支持 FAB 弹窗添加、行内删除；`ThreatRuleRepository` 改为基于 `BlockedRuleDao`。
  - Gradle：`kapt` + Room / Lifecycle / Activity KTX / RecyclerView / Coroutines；开启 **ViewBinding**。
  - 规则相关单测迁至 **androidTest**（内存数据库 + `runBlocking`）。
  - **注意**：当前环境若使用 JDK 11，AGP 8.12 会要求 **JDK 17**，本地需切换 `JAVA_HOME` 或在 `gradle.properties` 指定 `org.gradle.java.home` 后再编译。

## 2026-03-24

- **AI 命名**：Sentinel-Arch
- **更新简介**：
  - 新增 `MainActivity` 与首页布局，应用可直接启动并展示威胁风险判定结果。
  - 新增威胁建模对象：`ThreatReport`、`ThreatSource`，统一严重度/置信度/影响范围输入口径。
  - 新增风险评分引擎：`RiskScoringEngine`，输出 `RiskEvaluation`（评分、等级、依据说明）。
  - 新增本地规则仓库：`ThreatRuleRepository`，支持按威胁来源管理拦截规则。
  - 新增单元测试：覆盖风险等级判定与规则仓库关键行为，便于后续迭代回归。
  - 本次变更保持最小侵入，不新增三方依赖。

