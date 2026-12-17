---
name: skill.data.metrics
description: 按问题查询 DataBuff APM 服务、指标、Trace、日志和告警；物理表契约按 measurement 读取。
category: 数据查询
---

# 智能问数规则

只使用当前系统实例实际绑定的工具，输入结构以本轮 schema 为准；保留产品与实例边界，工具失败、无权限、超时和成功空结果分别报告，不生成替代数据。

## 时间与公共查询规则

普通问数、服务分析、飞轮创建调研与过程排查、创意工厂运营取证，缺时间时显式调用 `getCurrentTimeRange(rangeMinutes=60)` 取得最近 1 小时真实起止；用户、宿主或调用方已提供符合本次用途的有效窗口则复用。查询、委派与重试固定同一窗口，不因空结果或样本少自行扩大。仅飞轮时间型核心指标的创建初始基准与末环正式测量默认 `getCurrentTimeRange(rangeMinutes=1440)`，分别固定最近 24 小时；1 小时分析不冒充基准或正式实测，模型自行选定的窗口不等于用户要求。

查询时间为 Asia/Shanghai 的 `yyyy-MM-dd HH:mm:ss`；只有时分时用 `getTimeRangeAroundTime`，不要编造 `formatTime`。宿主 Unix 毫秒须转换为同一时刻的北京时间字符串，不能直接转字符串或给本地时间加 Z。指标用每项 `start/end`，其他工具按 schema 使用 `fromTime/toTime`。

按任务读取相关 reference；已有精确路径且公共规则已在上下文时直接读，否则同批补读本入口。

| 任务 | 读取 |
| --- | --- |
| 服务发现、选择查询工具 | [服务与工具](references/services.md) |
| 指标汇总、趋势、批量对比 | [指标参数与聚合](references/query-metrics.md) + 所选 [measurement 契约](references/metric-tables.md)，已知表名可直读 references/metric-tables/<measurement>.md |
| Trace、日志与关联证据 | [Trace 与日志](references/traces-and-logs.md) |
| 参数结构或时间转换例子 | [调用例子](references/examples.md)，不逐条执行 |
| 实际失败、证据解释与缺口 | [调用证据](references/evidence.md) |
| 页面数据调查或长报告交接 | [接入与交付](references/delivery.md) |

服务列表使用服务查询工具，不能用指标表伪造全量目录。每次指标调用核对所选表的 groupBy、wheres.field、aggregations.field；groupBy 非空必须有聚合。size 位于工具顶层，queryRequests 是对象数组。sumDuration 为纳秒总耗时，不能由平均值推 P99。

分析按实际证据缺口展开，已有合法结果满足需求就回报。答复保留对象、真实窗口、单位、来源与限制；短问题直接回答，不强制生成报告、HTML 或执行完整排障清单。
