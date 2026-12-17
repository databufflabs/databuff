# metric_service_db

查询前须已具备本 Skill 的公共窗口和指标参数规则；tags 用于 wheres/groupBy，fields 用于聚合，字段大小写原样保留。

- `metric_service_db`
  - tags: `dbType`, `durationRange`, `isIn`, `isOut`, `isSlow`, `resource`, `rootComponentType`, `rootResource`, `service`, `service_id`, `service_instance`, `sqlContent`, `sqlDatabase`, `sqlOperation`, `srcService`, `srcServiceId`, `srcServiceInstance`
  - fields: `cnt`, `error`, `histogramCount`, `histogramMax`, `maxDuration`, `minDuration`, `readRows`, `readRowsCnt`, `slow`, `slowCnt`, `sumDuration`, `updateRows`, `updateRowsCnt`
