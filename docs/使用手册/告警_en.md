<p align="center">
  <a href="告警.md">中文</a>
  &nbsp;|&nbsp;
  <a href="告警_en.md">English</a>
</p>

# User Guide · Alerting

Automatically record and fire alerts when metrics go wrong.

---

## Capabilities

| Capability | Description |
|------------|-------------|
| **Threshold alerts** | Fire when error rate, latency, throughput, etc. cross the line |
| **Change detection** | Catch sudden metric shifts |
| **Scheduled evaluation** | Runs every minute, looking back 5 minutes |
| **Event records** | Track trigger, recovery, handling (auto-resolved when metrics recover) |
| **AI analysis** | Ask for root cause directly from alert details |

Evaluation mechanics: [Architecture · Alerting](../架构设计/告警_en.md).

---

## Menu Paths

| Feature | Path |
|---------|------|
| Detection rules | Configuration → Alert Config |
| Alert list | Alert Center → Alert List |

---

## Workflow

```mermaid
flowchart LR
  A["Create rule"] --> B["Scheduled eval"]
  B --> C["Alert fires"]
  C --> D["Alert Center"]
  D --> E["AI analysis"]
```

### 1. Create a Detection Rule

**Configuration → Alert Config → New Rule**

Configurable fields:

- **Scope**: service or instance
- **Metrics**: error rate, avg latency, P99 latency, request count, etc.
- **Condition**: threshold (above/below) or change detection
- **Severity**: Info / Warning / Critical
- **Evaluation**: follows platform default (every minute)

### 2. View and Handle Alerts

**Alert Center → Alert List**

Filter by service, severity, status. Click an alert for details:

- Abnormal metric trends
- Related traces and logs
- (Optional) AI root cause analysis, or **Alert Center → Manual Root Cause Analysis** for a time-range investigation
- Handling log

Alerts auto-resolve when metrics recover.
---

## Configuration Example

Example: fire when `order-service` error rate stays above 5% for 5 minutes.
Create it under **Configuration → Alert Config → New Rule**:

| Field | Value | Meaning |
|-------|-------|---------|
| Rule name | `order-service error rate too high` | How the row is labeled in the alert list |
| Scope | `order-service` | Service (or an instance) to evaluate |
| Metric | Error rate (`error_rate` / `service.error.pct`) | Percent, not a 0–1 fraction |
| Condition | Threshold, greater than (`gt`) | Or less-than / change detection |
| Threshold | `5` | 5% |
| Lookback | `300` seconds | Each run uses the last 5 minutes; the job itself runs every minute |
| Severity | Critical (`critical`) | Info / Warning also exist |
| Enabled | yes | Disabled rules are not evaluated |

Equivalent YAML:

```yaml
ruleName: order-service error rate too high
enabled: true
service: order-service
metric: error_rate
detectionWay: threshold
comparator: gt
threshold: 5
period: 300          # seconds, last 5 minutes
level: critical
```

Matching evaluation JSON (the block stored in `queryJson`):

```json
{
  "1": {
    "way": "threshold",
    "period": 300,
    "view_unit": "%",
    "thresholds": { "critical": 5 },
    "A": { "metric": "service.error.pct", "from": [] }
  }
}
```

After you save and enable it, evaluation checks the last 5 minutes every minute.
When the rate is above 5%, a row shows up under **Alert Center → Alert List**,
with a description like "error rate 12% exceeded threshold 5%", status open.
Open it for metric trend, related traces and logs. When the metric recovers the
row is marked resolved. Trigger records for that alert sit in the event list on
the detail page.

---

## Working with AI

From alert details or AI Platform:

> "order-service error rate alert — help me analyze the cause"

AI queries metrics, traces, and topology automatically. For Agent integration, use MCP tool `queryServiceAlarms` — see [Agent Integration](Agent集成_en.md).

---

## FAQ

| Symptom | Action |
|---------|--------|
| No alerts after creating rules | Ensure services have metrics; evaluation runs every minute; verify rule scope (see [Docker](../运维参考/Docker运维_en.md#common-issues) / [K8s](../运维参考/K8s运维_en.md#common-issues) ops troubleshooting) |
| No alerts after Demo install | Create and enable a detection rule first; install demo app for traffic; wait 1–2 evaluation cycles |
| Too many alerts | Tune thresholds or narrow the monitoring scope |


## Webhook notifications

Set `apm.alarm.webhook.url` in the server application configuration to enable notifications. A blank URL disables delivery. Omit `template` or set it to `default` to send JSON batches by HTTP POST. Each batch contains `batchId`, `count`, and an `events` array, even for a single alert. Any HTTP 2xx response confirms delivery.

### Feishu custom bot

Add a custom bot to your Feishu group and store its full webhook URL in the `FEISHU_WEBHOOK_URL` environment variable. Keep this URL secret and out of version control. Use a bot that does not require signature verification.

```yaml
apm:
  alarm:
    webhook:
      template: feishu
      url: ${FEISHU_WEBHOOK_URL}
```

The `feishu` template combines firing and resolved alerts into one text message per batch. Each entry includes the status, severity, service, description, and event time when available. To stay within 20 KB, the message marks a truncated first entry and reports the number of omitted alerts, if any.

Delivery requires both HTTP 2xx and a Feishu response code of `0`. DataBuff retries failures twice by default, keeping the same `X-BuffOps-Delivery-Id` across attempts.
