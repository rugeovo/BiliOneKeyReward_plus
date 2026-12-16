---
title: 占位符
id: placeholders
order: 8
---

# 占位符

安装 PlaceholderAPI 后可使用以下两个变量，结果为文本 `true` 或 `false`。

| 占位符 | 返回 true 的条件 |
| --- | --- |
| `%bokr_login%` | 玩家在本服有登录会话 |
| `%bokr_receive_state:BV17L411J7HD%` | 当前会话对应的 B 站账号已领取该视频奖励 |

## 在游戏里验证

```text
/papi parse me %bokr_login%
/papi parse me %bokr_receive_state:BV17L411J7HD%
```

未登录时两个变量都返回 `false`。在 [InterMenu 多状态图标](intermenu/zh/menu-config.md)中展示按钮时先判断登录状态，再检查领取记录（详见[插件联动](integrations.md)）。登录变量不向 B 站实时验证凭证，领取变量会查询数据库，请避免高频刷新。
