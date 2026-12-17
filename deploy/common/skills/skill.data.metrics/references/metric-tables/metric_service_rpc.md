# metric_service_rpc

查询前须已具备本 Skill 的公共窗口和指标参数规则；tags 用于 wheres/groupBy，fields 用于聚合，字段大小写原样保留。

- `metric_service_rpc`
  - tags: `durationRange`, `isIn`, `isOut`, `resource`, `rootComponentType`, `rootResource`, `service`, `service_id`, `service_instance`, `srcService`, `srcServiceId`, `srcServiceInstance`, `statusCode`, `type`
  - fields: `cnt`, `cpuTime`, `error`, `histogramCount`, `histogramMax`, `maxDuration`, `minDuration`, `reqBodyLength`, `respBodyLength`, `slow`, `slowCnt`, `sumDuration`, `verySlowCnt`
