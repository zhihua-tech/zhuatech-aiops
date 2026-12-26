# ZhuaTech AIOps｜知华科技企业智能运维与可观测平台

## 事件单台账与执行历史

通过正式工作台下达、查询和反馈事件单。进度取自真实数据；按部门隔离，提交支持回执重放与并发冲突检查。详情关联同部门同编号的核算异常。主管可暂停执行、调整数量与截止日、记录原因并恢复，历史回执保留提交时的进度。升级依次执行 Flyway 至 V4。[操作和回执说明](docs/EXECUTION.md)。

## 双时间窗错误预算燃烧核对：异常处理与独立复核

在 [专项核算工作台](docs/REVIEW-DESK.md) 查看结果，选择异常条目登记、修正和提交复核。填写事件编号和长短窗口恢复情况。支持退回重提、逾期筛选和逐版查阅，提交人不能复核自己的记录。执行核算不写库，确认登记后保存选中记录及处置历史。升级需执行 Flyway V2。

## 本次升级：双时间窗错误预算燃烧核对

同时核对长、短时间窗的SLO错误预算燃烧倍数，仅双窗同时越线时给出阻断级别，单窗越线提示复核。不执行自动处置。

新增已认证的结构化录入工作台（`/operations.html`），支持批量核算、逐条结果依据、分级复核和CSV/完整JSON导出。结果由真实后端算法计算，不是预置演示数字。所有数值精确传递，不调用外部模型。

**单独执行核算**时：不写库、不审批、不自动执行财务、签署、销毁或设备控制。输入条件满足不是执行授权。[算法、输入边界与接口说明](docs/OPERATIONS-REVIEW.md)。
## 本次功能更新：告警时间窗去重

按环境、服务、指纹及首条告警起算的固定窗口去重，保留全部源编号、首末时间和最高严重度，不执行修复或发送通知。 登录后从「业务计算工具」进入，支持真实后端校验与结果导出。详见[接口、示例与边界说明](docs/AI_BUSINESS_UPGRADE_20261023.md)。本次不改变既有许可及联系方式。

[简体中文](README.md) | [English](README.en.md)

> 用可观测数据、AI 根因分析与受控自动化，构建从异常发现到恢复验证的运维闭环。

[知华科技官网](https://www.zhuatech.cn/) · [架构说明](docs/architecture.md) · [API 文档](docs/api.md) · [部署指南](deploy/README.md)

![AIOps 智能运维指挥中心](docs/images/aiops-operations-dashboard.png)

## 平台解决什么问题

ZhuaTech AIOps 面向 SRE、运维中心与业务技术团队，将指标、日志、调用链、变更和告警统一为智能事件。平台提供告警聚合、异常检测、变更关联、根因建议、运行手册匹配、审批执行和恢复验证，并保留完整操作证据。

- 多源可观测数据与服务拓扑
- 告警降噪、事件聚合和影响分析
- AI 根因候选、证据链和置信度
- Runbook 推荐、审批、执行与回滚
- SLO、错误预算、MTTR 和复盘分析
- 可插拔 `AiProvider`，演示环境不包含真实模型密钥

![AIOps 一线值守工作台](docs/images/aiops-incident-h5.png)

新增的事件关联引擎可将错误率、时延、受影响服务和近期变更统一评分，输出 P1–P4 事件等级、疑似根因与可执行处置清单。接口结果保留原始信号数量，便于接入告警中心后形成可解释的关联证据。

告警路由能力在事件关联之前先处理噪声：相同指纹可自动分组，登记过的维护窗口可限时抑制；一旦确认客户影响或受影响实例达到阈值，则跳过抑制并立即升级值班通知。所有决策都会返回原因、分组键和下一步动作。

## 工程结构

后端使用 Java 21、Spring Boot、Spring Security、JWT、JPA 与 Flyway，包名为 `cn.zhuatech.aiops`；前端使用 Vue 3、Pinia、Vue Router、Axios 与 Vite；生产数据库为 MySQL 8，测试数据库为 H2。

```bash
cd frontend
npm install
npm run dev:demo
```

访问 `http://localhost:5173`。演示账号：`planner / Demo@2026`（管理端）、`operator / Demo@2026`（值守端）。全栈运行可执行 `cp .env.example .env && docker compose up --build`。

## 使用边界

本工程仅限个人学习、研究与非商业技术交流，**不得商用**。企业内部使用、生产部署、SaaS 服务、项目交付、收费培训、品牌替换或商业再分发，均须事先取得上海如静知华信息科技有限公司书面授权，具体以 [LICENSE](LICENSE) 为准。

深度开发、私有化部署、模型接入或商业授权，请访问[知华科技官网](https://www.zhuatech.cn/)或扫码咨询：

| 微信咨询一 | 微信咨询二 |
| --- | --- |
| ![知华科技微信咨询二维码一](docs/images/zhuatech-wechat-consulting.png) | ![知华科技微信咨询二维码二](docs/images/zhuatech-wechat-consulting-2.png) |

SEO 关键词：AIOps 源码、智能运维平台、可观测性、告警降噪、根因分析、Java AIOps、Vue 运维系统、知华科技。

## 变更失败风险

新增 `POST /api/aiops/insights/change-failure-risk`，结合影响服务、变更组件、测试、历史事故、回滚、业务高峰和依赖变更，输出 `LOW_RISK`、`REVIEW` 或 `BLOCK`。

## 企业级自动修复执行门禁

新增 `POST /api/enterprise/aiops/auto-remediation-execution`，覆盖运行手册、影响范围、预演、回滚、命令权限、集群健康和影响上限，返回 `EXECUTE / SUPERVISED / BLOCKED`。详见 [自动修复说明](docs/ENTERPRISE_AUTO_REMEDIATION.md)。

## SLO 错误预算与发布控制

`POST /api/enterprise/aiops/slo-error-budget` 计算周期错误预算和短/长窗口燃烧率，把稳定性目标直接转换为正常发布、SRE 复核、冻结变更、事件响应或回滚决策。接口可接入 CI/CD 发布门禁，详见 [SLO 错误预算说明](docs/ENTERPRISE_SLO_ERROR_BUDGET.md)。

## 错误预算耗尽预测

`POST /api/enterprise/aiops/slo-budget-forecast` 使用同一 SLO 周期的剩余失败次数和长窗口实际失败速率，估算指定分钟数内的失败量、剩余预算和预计耗尽时间；输出 `STABLE / WATCH / FORECAST_BREACH / EXHAUSTED` 以及发布建议。预测采用固定周期预算和恒定近期失败速率假设，不替代实时告警与人工事件响应。

## 输入对照与版本化快照

在既有「双时间窗错误预算燃烧核对」基础上，新增 `/comparison.html`：基准与候选两组数据都由当前真实算法重算，按编号展示新增、移除、逐字段变化和精确数值差，支持筛选、分页和全量导出。原核算入口可导出输入快照，对照页经后端完整校验后整体导入；失败不覆盖当前输入。

快照区分项目、字段契约及算法版本。建议较宽松不代表风险已下降，输入摘要不是签名；操作人和时间仅为响应元数据，不是持久化审计。本次未新增模型调用或业务写入，也不代表全系统生产认证。详见[输入对照操作与接口说明](docs/INPUT-COMPARISON.md)。
