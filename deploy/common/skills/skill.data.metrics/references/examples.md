# 查询参数例子

先具备 [公共时间规则](../SKILL.md) 与 [指标契约](query-metrics.md)，只使用当前任务有关的例子；示例对象、日期和结果不是当前实例数据。

## 示例

- 「查询最近1小时的服务列表」：`getCurrentTimeRange(rangeMinutes=60)` → `queryServicesAll(null, fromTime, toTime)`
- 「服务 A 访问 DB」：`metric_service_db`，filter service=A，groupBy resource/sqlContent
- 「哪些服务在访问服务 A」：`metric_service_http`，service=A + isIn=1，groupBy srcService
- 「对比 A/B/C 请求量」：一次查询，`INLIST` + groupBy service，不要分别查三次
- 「7 个服务的关键指标概览」：按上表选 measurement，每条 QueryRequest 仅含 `total_cnt`/`error_cnt`/`sum_duration_ns` 三个 SUM 聚合，一次 `queryMetricData` 提交多条 queryRequests
- 「各实例请求量趋势」：`metric_service`，groupBy service_instance，设 interval
- 「order-api 最近 ERROR 日志」：`getCurrentTimeRange(rangeMinutes=60)` → `queryLogDetail(services=["order-api"], severities=["ERROR"])`
- 「trace abc 的日志」：`queryLogsByTraceId(traceId="abc")`，可选再 `queryTraceDetail`

## 易错调用对照

以下示例沿用一次已验证的窗口和服务，仅示范参数形状。实际调用使用本轮真实服务与起止时间；已经拿到满足需求的查询结果后，不逐条执行这些示例。

### 拓扑：完整传入服务名和起止时间

调用 `queryServiceTopology`：

```json
{
  "serviceName": "service-a",
  "fromTime": "2026-09-09 19:13:00",
  "toTime": "2026-09-09 20:13:00"
}
```

不要只传 `serviceName` 再观察缺参报错。服务告警使用另一个工具 `queryServiceAlarms`，其目标参数是服务列表返回的 `serviceId`，不能把服务名原样填进 ID。

### 同一个窗口：毫秒值先转换，不能直接变成字符串

| 本轮宿主 timeRange（Unix 毫秒） | 传给 DataBuff 查询的北京时间字符串 |
| --- | --- |
| fromTime = 1788952380000 | `2026-09-09 19:13:00` |
| toTime = 1788955980000 | `2026-09-09 20:13:00` |

不要传 `"1788952380000"`。拓扑使用顶层 `fromTime/toTime`；指标使用每个 `queryRequests` 元素里的 `start/end`，不能因为值相同就混用参数名或层级。

也不要把本地时间直接加 `Z`：上述开始时刻对应 UTC `2026-09-09T11:13:00Z`，不是 `2026-09-09T19:13:00Z`。本工具仍按表中的北京时间格式调用；用错误时刻查到空结果，不能证明另一种格式不受支持。

### 请求量与耗时：使用支持的聚合，不试探非法函数

| 需求或错法 | 正确调用与交付 |
| --- | --- |
| 请求量、错误数、平均耗时 | 一次查询合并 SUM(cnt)、SUM(error)、SUM(sumDuration)，见下面完整示例 |
| `QUANTILE(sumDuration)` 求 P99 | 当前聚合枚举不提供该能力，直接说明；不发明函数、不用平均值替代 P99 |
| `AVG(sumDuration)` 求平均耗时 | sumDuration 是总耗时；使用总耗时除以请求数，再从纳秒换算毫秒 |
| 查询成功后再省略时间或扩大跨度“验证一下” | 已有契约与有效样例就回报；除非新的业务问题需要另一窗口，不追加测试 |

## 指标查询完整示例

### flow 父节点到当前节点的请求量

使用本轮真实时间窗替换示例时间。`srcService*` 是其他表的查询维度，不是可忽略的 JSON 属性；传入本表会造成未知列错误。已有满足需求的合法结果时，不再用清单外字段试探。

```json
{
  "queryRequests": [{
    "measurement": "metric_service_flow",
    "aggregations": [{"function": "SUM", "field": "cnt", "alias": "total_cnt"}],
    "groupBy": ["parentService", "parentServiceId", "service", "service_id"],
    "interval": 0,
    "start": "2026-09-22 10:00:00",
    "end": "2026-09-22 10:15:00"
  }],
  "size": 50
}
```

### 服务请求量、错误数与平均耗时

以下查询参数形状可直接参考；服务名与起止时间必须来自本次真实对象和时间范围，不能固定沿用示例值：

```json
{
  "queryRequests": [{
    "measurement": "metric_service",
    "aggregations": [
      {"function": "SUM", "field": "cnt", "alias": "total_cnt"},
      {"function": "SUM", "field": "error", "alias": "error_cnt"},
      {"function": "SUM", "field": "sumDuration", "alias": "sum_duration_ns"}
    ],
    "wheres": [{"field": "service", "operator": "=", "value": "service-a"}],
    "groupBy": ["service"],
    "start": "2026-09-09 19:13:00",
    "end": "2026-09-09 20:13:00"
  }],
  "size": 200
}
```

`size` 是工具顶层参数，不放在 queryRequests 的单项中。当前返回按请求排列的结果数组；按真实返回的时间列和聚合别名取值，不猜 `data/values` 层次。

该结构用于窗口汇总。需要分钟趋势时，在同一个 QueryRequest 中增加 `"interval":1,"intervalUnit":"m"`；仅为确认参数可用时不必再追加趋势查询。

本次窗口汇总的真实返回样例为：

```json
[[{"service":"service-a","total_cnt":1,"error_cnt":0,"sum_duration_ns":240000000}]]
```

据此得到请求量 1、错误数 0、平均耗时 240 毫秒。数值仅是该次试查证据，不写入页面默认数据；后续以本轮真实结果计算。空数组、聚合值为 null 和 total_cnt 为 0 分别按实际结果说明，不从无数据推导平均耗时为 0。
