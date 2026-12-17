# metric_service

查询前须已具备本 Skill 的公共窗口和指标参数规则；tags 用于 wheres/groupBy，fields 用于聚合，字段大小写原样保留。

- `metric_service`
  - tags: `errorType`, `service`, `service_id`, `service_instance`
  - fields: `apdex`, `cnt`, `error`, `healthStatus`, `histogramCount`, `histogramMax`, `maxDuration`, `minDuration`, `reqBodyLength`, `respBodyLength`, `slowCnt`, `sumCpuTime`, `sumDuration`, `verySlowCnt`
