---
title: 权限
id: perms
order: 4
---

# 权限

| 权限节点 | 作用 | 建议授予 |
| --- | --- | --- |
| `bilionekeyreward.main` | 进入主命令 | 需要使用命令的玩家和管理员 |
| `bokr.login` | 打开自己的扫码菜单 | 需要主动登录的玩家 |
| `bokr.receive` | 为指定在线玩家核验奖励 | 默认 OP，建议仅授予管理员 |

非 OP 用户使用命令时请同时检查主权限和子命令权限。

## 从其他菜单领取

让菜单以控制台身份执行 `bokr receive Steve BV17L411J7HD`。将 Steve 替换为菜单提供的当前玩家名，BV 号由服主预先配置。目标玩家无需 `bokr.receive`。
