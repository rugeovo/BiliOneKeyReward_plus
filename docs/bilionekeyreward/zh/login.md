---
title: 登录轮询与限流
id: login
order: 0
---

# 登录轮询与限流

## 轮询设置

在 `config.yml` 的 `biliLogin.loginPoll` 中设置 `waitTime` 和 `number`。随包配置为每隔 100 tick 查询一次，最多 12 轮。按 20 TPS 估算约一分钟，实际还受网络耗时影响。删除 `number` 或填非正数时，代码回退到 30 轮。

| `&code` | `pollAction.actions` 下的键 | 含义 |
| --- | --- | --- |
| `86101` | `waiting` | 等待扫码 |
| `86090` | `scanned` | 已扫码，等待手机确认 |
| `0` | `success` | 登录成功 |
| `86038` | `expired` | 二维码过期 |

`&counter` 是包含本轮在内的剩余轮数。只想取消等待消息时，清空 `actions.waiting`。`pollAction.enable: false` 关闭这些脚本，登录仍会轮询。

## 取码限制

```yaml
biliLogin:
  rateLimit:
    cooldown: 5
    maxPerMinute: 6
    globalPerSecond: 5
    maxConcurrent: 10
    blockDuration: 60
```

*   **个人**　同一 UUID 两次取码至少间隔 5 秒，滚动 60 秒内最多 6 次。冷却结束仍超出额度时暂停 60 秒。
*   **本服**　滚动一秒内最多取码 5 次。取码与轮询合计最多 10 个并发请求，每人同时最多一个。名额用完时跳过本轮轮询，仍消耗一轮。

以上为默认值，均填写正整数。关闭窗口或重新连接不会清空额度。
