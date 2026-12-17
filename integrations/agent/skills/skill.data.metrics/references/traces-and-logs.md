# Trace 与日志

公共窗口沿 [短入口](../SKILL.md)，未具备时同批读取。按当前 schema 传入已确定的窗口。

## 日志查询

- 服务实例参数名：`serviceInstances`（对应 Doris `service_instance`、OTel `service.instance.id`）。
- **禁止**用 `hostname` 代替服务实例；`hostname` 是主机（如 K8s Node），不是 Pod/进程实例。
- 与 `queryMetricData` 的 `service_instance`、`queryTraceDetail` 返回的 `serviceInstance` 同一口径。
- 用户问 trace/调用链日志 → `queryLogsByTraceId`；问 span 日志 → `queryLogsBySpanId`（尽量同时传 traceId）。
- 搜日志、按服务/实例/级别查 → `queryLogDetail`；看日志量趋势 → `queryLogTrend`。
- 日志明细默认 `size=50`，最大 200；需要翻页时增大 `offset`。
- `queryLogTrend` / `queryLogDetail` 需先确定 `fromTime`/`toTime`；trace/span 专用工具未传时间时有最近 24 小时的工具默认值，普通分析仍按当前 schema 显式传入本轮窗口；若某工具不能接收该窗口，说明实际覆盖，不把其结果冒充同窗口证据。
- 日志趋势可接 `drawTrendCharts` 画图。

Trace 列表按当前服务、窗口与问题筛选，再用返回的 traceId 查详情；错误、耗时和共同下游用真实样本核对，单个样本不证明全局根因。
