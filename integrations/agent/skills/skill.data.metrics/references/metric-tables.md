# 物理指标表索引

下面是 `queryMetricData` 可直接查询的业务指标物理表及完整列清单。`tags` 只能用于 `wheres.field`/`groupBy`；`fields` 用于 `aggregations.field`。列名大小写和点号必须原样保留：

- `metric_time`、`ts` 是内部时间列，不作为 tag/field 传入；时间过滤和分桶使用 `start`、`end`、`interval`、`intervalUnit`。
- 物理列名是 `service_id`、`service_instance`；不要传配置层名称 `serviceId`、`serviceInstance`。
- `config.type`、`read.rate`、`write.rate` 是包含点号的完整物理列名，不要拆分或改成下划线。
- JVM 表名只有 `metric_jvm`；不要在表名后添加星号或其他通配符。
- 本清单来自 Doris 物理表结构，不以 `config_metric_core` 的逻辑元数据替代。只能使用下列 measurement、tag 和 field；清单外的名称按契约缺失处理，不猜测。

每个 measurement 的完整 tags/fields 独立在下表链接中。只读取本次所选表；列名不跨表借用。已知表名时可直读对应文件，并确保 [指标参数与聚合](query-metrics.md) 已在上下文中。

## 按服务类型选表（批量对比多个服务时）

| 服务类型 | measurement |
|----------|-------------|
| service / web | `metric_service`（自身视角） |
| db | `metric_service_db` |
| cache | `metric_service_redis` |
| mq | `metric_service_mq` |
| remote | `metric_service_http` 或 `metric_service_remote`（出口概览） |

已知多个 `service_id` 时：`INLIST` 过滤 + `groupBy: ["service_id", "service"]`，每种 measurement 各一条 QueryRequest，放入同一 `queryRequests` 数组一次调用。

**注意**：`db`/`cache`/`mq`/`remote` 类型服务的指标在各自表（如 `metric_service_db`），不在 `metric_service`。不要把 7 种不同类型服务的 id 全塞进 `metric_service` 一次查——按类型分组，分别用对应 measurement。

## 逐表契约

- [metric_jvm](metric-tables/metric_jvm.md)
- [metric_service](metric-tables/metric_service.md)
- [metric_service_config](metric-tables/metric_service_config.md)
- [metric_service_cpu](metric-tables/metric_service_cpu.md)
- [metric_service_db](metric-tables/metric_service_db.md)
- [metric_service_db_connection_pool](metric-tables/metric_service_db_connection_pool.md)
- [metric_service_db_connection_pool_get](metric-tables/metric_service_db_connection_pool_get.md)
- [metric_service_exception](metric-tables/metric_service_exception.md)
- [metric_service_flow](metric-tables/metric_service_flow.md)
- [metric_service_health_status](metric-tables/metric_service_health_status.md)
- [metric_service_http](metric-tables/metric_service_http.md)
- [metric_service_http_connection_pool](metric-tables/metric_service_http_connection_pool.md)
- [metric_service_http_connection_pool_get](metric-tables/metric_service_http_connection_pool_get.md)
- [metric_service_instance](metric-tables/metric_service_instance.md)
- [metric_service_io](metric-tables/metric_service_io.md)
- [metric_service_mem](metric-tables/metric_service_mem.md)
- [metric_service_mq](metric-tables/metric_service_mq.md)
- [metric_service_net](metric-tables/metric_service_net.md)
- [metric_service_object_pool](metric-tables/metric_service_object_pool.md)
- [metric_service_object_pool_get](metric-tables/metric_service_object_pool_get.md)
- [metric_service_redis](metric-tables/metric_service_redis.md)
- [metric_service_remote](metric-tables/metric_service_remote.md)
- [metric_service_rpc](metric-tables/metric_service_rpc.md)
- [metric_service_tcp](metric-tables/metric_service_tcp.md)
- [metric_service_thread_pool](metric-tables/metric_service_thread_pool.md)
- [metric_service_thread_pool_cost](metric-tables/metric_service_thread_pool_cost.md)
- [metric_service_trace](metric-tables/metric_service_trace.md)
