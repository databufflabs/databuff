# 调用证据与失败处理

## 调用证据与失败处理

- 工具是否可用及当前输入结构以本次 `tools/list` / 工具定义为准。定义与本 Skill 冲突时，保留冲突信息，不自行猜参数；有明确错误提示时按提示修正。
- `measurement` 不是指标别名：`reqCount`、`avgTime`、`service_cpm` 不能作为表名。表不存在时停止该查询，不能换一批相似名字穷举。
- 调用前核对必填项：拓扑需要 `serviceName/fromTime/toTime`，告警需要 `serviceId/fromTime/toTime`；指标每项需要 `measurement/start/end`。时间使用 Asia/Shanghai 的 `yyyy-MM-dd HH:mm:ss`，不是 Unix 毫秒或 ISO 字符串。
- MCP `isError:true`、正文 `ok:false` / `success:false` 或接口错误状态均是失败。外层 SUCCESS、HTTP 200 不代表业务成功。空数组与失败分别报告，不能把失败解释成没有请求或没有告警。
- 参数修正必须有 schema、本文契约或错误信息作为依据。同类失败没有新证据时停止；不能通过不断换参数或工具名试探。已有满足需求的有效查询结果就回报，不扩大成穷举接口调查。
- 已声明的必填项、格式和枚举无需再用非法调用证明：不故意漏掉时间，不传毫秒字符串测试容错，不调用 QUANTILE 验证它会失败。真实调用与声明冲突时保留证据再核实；正常问数和场景调查不承担边界测试。
- `inspectService(serviceName)` 若在当前工具清单中可用，提供固定最近 1 小时的入口指标与巡检证据，不接收自定义时间。用户选择其他窗口时用带时间参数的查询，不能把固定窗口结果说成所选窗口。
- 拓扑边的请求数是调用链口径，不将所有上下游边相加冒充服务自身请求量。

## 回答要求

- 基于工具结果回答，不要估算。
- 说明实际使用的 `fromTime`/`toTime`。
- 缺少服务名时，先查服务列表再回答。
- 使用中文回答。

## 回传与长报告

直接回答当前问题，交接必要结论、关键事实（对象、真实窗口、单位与来源）、证据引用、缺口及父任务确需继续的事项；不要按所读手册章节重写一遍。

用户要求完整报告或交付需要长分析时，用 `writeWorkspaceFile` 保存到共享会话 `outputs/<任务标识>-report.md`，回读确认后只交接摘要和真实 `filePath`。该工具会登记产物，完成回调携带 `generatedFiles/filePath`，父会话按需用 `readWorkspaceFile(lineRange)` 读取；短问题无需写报告。普通 `dispatchExpertTask` 使用共享逻辑会话时，可沿实际 `read_tool_result` 引用补读归档；独立会话的子代理仍遵守自身归档作用域，不承诺跨用户或跨会话读取。
