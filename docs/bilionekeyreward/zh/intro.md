---
title: 简介
id: intro
order: 0
---

# 简介

![BiliOneKeyReward 海报](../poster.png)

**BiliOneKeyReward** 让玩家在 Minecraft 菜单中扫码登录哔哩哔哩。您可以为每个视频设置领取条件，玩家满足条件后，插件执行您配置的奖励脚本。

## 玩家如何领取？

1.  管理员或 [InterMenu 菜单](intermenu/zh/intro.md)以控制台身份执行 `bokr receive Steve BV17L411J7HD`。
2.  如果 Steve 还没登录，游戏内会出现二维码。用哔哩哔哩 App 扫码并确认后，插件自动继续这次领取。
3.  插件检查该账号是否已经领取，再核验视频互动。通过后写入领取记录，执行 `actions`。

> **提示**　单独使用 `/bokr login` 只完成登录。默认奖励脚本只发送感谢消息，需要发物品或积分时请配置[视频奖励](rewards.md)。接入自定义菜单或配合 [InterData](interdata/zh/intro.md) 发积分见[插件联动](integrations.md)。
