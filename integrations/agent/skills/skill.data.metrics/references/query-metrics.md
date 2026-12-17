# 指标参数与聚合

公共窗口规则沿 [短入口](../SKILL.md)，未具备时同批读取。调用前只读所选 measurement 的 [物理表契约](metric-tables.md)；多表任务同批读取相关表，不加载全部表。

## queryMetricData 参数

- `queryRequests`：QueryRequest 对象列表（不是 JSON 字符串）。
- `size`：工具顶层参数，统一限制每项查询的返回行数；不放在 `queryRequests` 单项中，不支持为单项独立设置。
- Doris 库名由服务端配置固定（当前为 `databuff`），**不要传** `databaseName` / `database`；`config_metric_core.app`（如 `apm`）不是库名。
- `measurement`：Doris 表名，如 `metric_service`、`metric_service_http`，不要用 `service.db` 这类抽象名。
- `aggregations`：`{ "function": "SUM|AVG|MAX|MIN|COUNT", "field": "<字段>", "alias": "<别名>" }`。
- **禁止**使用 `QUANTILE`、`PERCENTILE`、`P99`、`TP99` 等分位数函数——本工具的受支持查询契约不包含这些函数，可能报错 `No matching function with signature: quantile(DOUBLE)`。
- 只允许上述 5 种聚合函数；不要编造其它 function 名。
- `wheres`：`{ "field": "<tag列>", "operator": "=", "value": "..." }`，field 必须来自该表的 tags 列表。
- `INLIST` / `IN` 的 `value` 必须是 **JSON 数组** `["id1","id2"]`，**禁止**写成字符串 `"[\"id1\",\"id2\"]"`（会被当成一个整体匹配，导致查不到数据）。
- `groupBy`：分组字段，必须来自该表的 tags 列表；非空时 `aggregations` 也必须非空。
- `interval`：时间桶，0 或不传表示单次聚合；正数表示时序。
- `intervalUnit`：`s`、`m`、`h`、`ms`，默认秒。
- `start`、`end`：查询时间范围。

## 批量查询

- 对比多个实体时，用 `groupBy` 一次查完，不要逐个循环调用。
- 已知多个服务时用 `INLIST` 过滤 + `groupBy`。
- 同一 measurement、时间、过滤条件下，多个指标合并到一个 QueryRequest 的多个 `aggregations`。
- 只有 measurement、时间、interval 或过滤逻辑不同时，才放多个 queryRequests。

## 维度规则

- 每次调用先确定 `measurement`，再按该表清单逐项核对全部 `wheres.field`、`groupBy`、`aggregations.field`；不能借用其他表的列。委派任务给出的候选字段也须独立核对，与当前表冲突的字段不执行，并说明纠正依据。
- 只有 `serviceId`→`service_id`、`serviceInstance`→`service_instance` 两种列名映射；其余 tag 用目录原名（camelCase）。
- HTTP/RPC/DB/Redis/MQ 表的调用方向和 `srcService*` 以各表 tags 清单为准，不能推及其他调用链表。
- `metric_service_flow` 的父节点是 `parentService` / `parentServiceId`，当前节点是 `service` / `service_id`；本表不支持 `srcService*`、`isOut`、`service_instance`。查询节点关系时按这四列分组并聚合 `cnt`；空父节点不能填造成调用关系。
- 自身/JVM/系统表没有 `srcService*`、`isIn`/`isOut`。
- 不要编造 tag 或 field 名。

## 关键指标（默认口径）

用户问「请求量、错误数、错误率、耗时」时，先用下面 3 个聚合字段回答这些口径；其他明确问题按实际契约追加所需字段，不要查 TP99/P99/分位数，也不要对 `sumDuration` 用 `AVG`/`MAX` 冒充平均或最大耗时：

| 别名 | function | field | 含义 |
|------|----------|-------|------|
| `total_cnt` | SUM | cnt | 请求量 |
| `error_cnt` | SUM | error | 错误数 |
| `sum_duration_ns` | SUM | sumDuration | 总耗时（纳秒） |

查询后在回答里计算：

- 平均耗时（毫秒）= `sum_duration_ns / total_cnt / 1_000_000`（`total_cnt` 为 0 时写「无请求」）
- 错误率 = `error_cnt / total_cnt`（百分比，保留 2 位小数）

同一 measurement、时间、过滤条件下，把上述 3 个 aggregation 合并进**一个** QueryRequest。

## 指标视角

- **入口**：谁调用了该服务、入口流量、URL/状态码/耗时 → 被调服务 + `isIn=1`
- **自身**：请求量、耗时、错误率、实例、JVM、CPU、内存等 → `metric_service` 等
- **出口**：该服务访问 DB/Redis/MQ/下游 → 主调服务 + `isOut=1`
