---
title: 更新日志
id: update-log
order: -1
---

# 更新日志

## 1.0-SNAPSHOT

*   扫码窗口由 InterMenu API v1 注册，默认物品与材质通过 CraftEngine 提供。
*   登录、点击刷新和领奖触发的扫码共享取码限制。
*   轮询状态与领取失败原因分别配置 Kether 脚本。

## 旧版迁移

1.  备份插件目录和 `bokr_award_record` 表。更新 InterMenu 主插件和完整的 `bokr` 资源目录。
2.  旧的 `menu.yml`、`biliLogin.loginItemMap` 不再使用。将旧标题移到 `menus/login.yml` 的 `title`。旧版默认 `bokr:qrcode` 引用会在内存中转换，磁盘文件保持原样。
3.  把旧版整段分支脚本拆到 `pollAction.actions` 和各视频的 `deny` 下，逐项测试。
