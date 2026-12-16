---
title: 常见问题
id: faq
order: 9
---

# 常见问题

## 二维码没有出现怎么办？

*   **提示缺少物品**　检查 `plugins/CraftEngine/resources/bokr/configuration/items.yml` 和 InterMenu 的外部物品支持。
*   **显示紫黑方块**　检查客户端加载的包里是否有 `assets/bokr/items/qr49.json` 和对应模型，排除旧包覆盖。
*   **有图但扫不出来**　将鼠标移出二维码，保留完整白边，增大 GUI 缩放并点击中央刷新。

## 登录成功却没有收到物品？

先确认执行过 `receive`，再检查 `actions` 是否只有 `tell`。如果重复领取提示已领取，请按 `userid` 和 `bvid` 查 `bokr_award_record`，结合脚本日志核对到账情况。`name` 保存游戏名，`time` 保存领取时间。

## 已经关注却无法领取？

默认 `attention: false` 要求未关注。需要已关注时设为 `true`，同时修改 `deny.attention` 的提示。

## 核验失败或没有回复？

检查数据库连接、BV 号、出站网络和会话。若核验期间玩家离线、重新授权或视频配置被重载，旧核验结果会被丢弃。先核对记录，再重新发起领取。
