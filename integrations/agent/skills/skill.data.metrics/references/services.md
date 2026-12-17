# 服务发现与工具选择

## 服务列表

- 用户问服务列表/有哪些服务/全部服务时，用 `queryServicesAll` 或 `queryServicesByServiceType`，**禁止**用 `queryMetricData` 查服务列表。
- 带时间窗口（如「最近1小时的服务列表」）：先确定 `fromTime`/`toTime`，再传给服务列表工具。
- 未指定时间时，不传 `fromTime`/`toTime` 会使用最近 1 小时；不是无限时间的全量目录。`queryServicesAll` 最多返回 20 项，不能把这批结果宣称为全部服务。

## 工具选择

| 场景 | 工具 |
|------|------|
| 全部服务 | `queryServicesAll(keyword, fromTime, toTime)` |
| 按类型查服务 | `queryServicesByServiceType(serviceType, keyword, size, fromTime, toTime)`，类型：`service`/`web`、`db`、`mq`、`cache`、`remote` |
| 服务上下游拓扑 | `queryServiceTopology(serviceName, serviceInstance, fromTime, toTime)`，参数是服务名 |
| 条件查 Trace 列表 | `queryTraceListByCondition(...)` |
| Trace 详情 | `queryTraceDetail(traceId)` |
| 服务告警 | `queryServiceAlarms(serviceId, status, fromTime, toTime)` |
| 指标明细/聚合/趋势 | `queryMetricData(queryRequests, size)` |
| 日志量趋势 | `queryLogTrend(fromTime, toTime, services, serviceIds, serviceInstances, severities, query, interval)` |
| 日志明细检索 | `queryLogDetail(...)`，**禁止**传 traceId/spanId |
| 某 trace 的日志 | `queryLogsByTraceId(traceId, ...)` |
| 某 span 的日志 | `queryLogsBySpanId(spanId, traceId, ...)` |

普通服务分析先确认真实身份与窗口，用当前问题所需的请求、错误、耗时等事实判断下一步；对比、实例、依赖、Trace、日志只在证据缺口或用户要求时展开，不把全面调查作为每次前置流程。服务列表在未提供时间时默认最近 1 小时，但调用仍应显式传入本轮已确定的窗口。
