---
title: 命令
id: commands
order: 3
---

# 命令

主命令为 `/bilionekeyreward`，别名为 `/bokr`。

## 扫码登录

*   **语法**　`/bokr login`
*   **执行者**　玩家本人，需要 `bokr.login`。
*   **操作**　打开自己的扫码菜单。普通左键或右键点击中央图标刷新，点击关闭按钮取消。

## 核验并领取

*   **语法**　`/bokr receive <玩家名> <BV号>`
*   **执行者**　控制台或拥有 `bokr.receive` 的管理员。
*   **参数**　目标必须在线，BV 号必须与 `config.yml` 中 `bvids` 的键完全一致。

```text
/bokr receive Steve BV17L411J7HD
```

已有登录会话时直接核验。没有会话时会为 Steve 打开扫码菜单，成功后继续，无需重复执行命令。
