# metric_service_mq

查询前须已具备本 Skill 的公共窗口和指标参数规则；tags 用于 wheres/groupBy，fields 用于聚合，字段大小写原样保留。

- `metric_service_mq`
  - tags: `broker`, `durationRange`, `group`, `isConsume`, `isIn`, `isOut`, `partition`, `resource`, `rootComponentType`, `rootResource`, `service`, `service_id`, `service_instance`, `srcService`, `srcServiceId`, `srcServiceInstance`, `topic`, `type`
  - fields: `cnt`, `cpuTime`, `delay`, `error`, `histogramCount`, `histogramMax`, `maxDuration`, `minDuration`, `mqBodyLength`, `slow`, `sumDuration`
