---
title: Login Polling & Limits
id: login
order: 0
---

# Login Polling & Limits

## Polling

Set `waitTime` and `number` under `biliLogin.loginPoll` in `config.yml`. The bundled file uses 100 ticks between checks and 12 rounds. At 20 TPS this takes roughly a minute plus network time. A missing or nonpositive `number` falls back to 30 rounds.

| `&code` | Key under `pollAction.actions` | Meaning |
| --- | --- | --- |
| `86101` | `waiting` | Waiting for scan |
| `86090` | `scanned` | Scanned, waiting for confirmation |
| `0` | `success` | Signed in |
| `86038` | `expired` | Code expired |

`&counter` includes the current round. Clear `actions.waiting` to silence waiting messages. Setting `pollAction.enable` to `false` disables the scripts while polling continues.

## QR request limits

```yaml
biliLogin:
  rateLimit:
    cooldown: 5
    maxPerMinute: 6
    globalPerSecond: 5
    maxConcurrent: 10
    blockDuration: 60
```

*   **Player** · Allow five seconds between requests per UUID and six requests per rolling minute. Exceeding the quota after cooldown triggers a 60-second block.
*   **Server** · Up to five new codes per rolling second and ten concurrent generation or polling requests, one per player. A skipped poll still consumes a round.

These defaults accept positive integers. Closing the menu or reconnecting preserves usage.
