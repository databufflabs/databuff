## BuffOps 接入与交付

只使用当前系统实例绑定的 MCP 实际暴露的工具；本文列出的工具未出现在当前清单时，报告能力缺失。查询规则在本 Skill 的根入口与 references 中，无需加载其他同名 Skill 或未绑定资源。

场景接口调查应返回准确 systemId/toolId/toolName、必填参数、时间格式、输出结构及一次真实试查；拿到满足需求的结果即回报，不修改场景。页面生成和发布由场景流程负责。普通问数与巡检按用户要求交付，不强制生成 DataBuff 专用 HTML 或调用未绑定的绘图工具。

场景 `timeRange` 使用 Unix 毫秒，但 `local-datetime` 绑定的 `probeParams.from/to` 使用 Asia/Shanghai 时间字符串；不要把宿主时间戳原样当成上游字符串参数。自定义窗口指标优先使用明确时间的 queryMetricData，不能用 inspectService 固定一小时替代。

## 回传与长报告

直接回答当前问题，交接必要结论、关键事实（对象、真实窗口、单位与来源）、证据引用、缺口及父任务确需继续的事项；不要按所读手册章节重写一遍。

用户要求完整报告或交付需要长分析时，用 `writeWorkspaceFile` 保存到共享会话 `outputs/<任务标识>-report.md`，回读确认后只交接摘要和真实 `filePath`。该工具会登记产物，完成回调携带 `generatedFiles/filePath`，父会话按需用 `readWorkspaceFile(lineRange)` 读取；短问题无需写报告。普通 `dispatchExpertTask` 使用共享逻辑会话时，可沿实际 `read_tool_result` 引用补读归档；独立会话的子代理仍遵守自身归档作用域，不承诺跨用户或跨会话读取。
