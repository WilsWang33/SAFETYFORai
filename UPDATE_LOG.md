# SafetyAI 统一更新文档

## 2026-03-24

- **AI 命名**：Sentinel-Arch
- **更新简介**：
  - 新增 `MainActivity` 与首页布局，应用可直接启动并展示威胁风险判定结果。
  - 新增威胁建模对象：`ThreatReport`、`ThreatSource`，统一严重度/置信度/影响范围输入口径。
  - 新增风险评分引擎：`RiskScoringEngine`，输出 `RiskEvaluation`（评分、等级、依据说明）。
  - 新增本地规则仓库：`ThreatRuleRepository`，支持按威胁来源管理拦截规则。
  - 新增单元测试：覆盖风险等级判定与规则仓库关键行为，便于后续迭代回归。
  - 本次变更保持最小侵入，不新增三方依赖。
