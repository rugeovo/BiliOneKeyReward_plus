---
title: Placeholders
id: placeholders
order: 8
---

# Placeholders

Install PlaceholderAPI to use these variables. Both return the text `true` or `false`.

| Placeholder | When it returns true |
| --- | --- |
| `%bokr_login%` | The player has a local session |
| `%bokr_receive_state:BV17L411J7HD%` | The signed-in Bilibili account has a claim record for this video |

## Test in game

```text
/papi parse me %bokr_login%
/papi parse me %bokr_receive_state:BV17L411J7HD%
```

Both return `false` without a session. When wiring [InterMenu sub-icons](intermenu/en/menu-config.md), check login first and then the claim record (see [Plugin Integrations](integrations.md)). Login reads local state without validating credentials remotely. Claim status queries the database, so avoid frequent refreshes.
