---
title: 安装与快速开始
id: install
order: 1
---

# 安装与快速开始

## 安装服务端插件

默认部署环境为 Paper 1.21.11、Java 21、支持 [API v1](intermenu/zh/api.md) 和外部物品的 [InterMenu](intermenu/zh/install.md)、CraftEngine 26.11。客户端使用 Java 版 1.21.11。需要[占位符](placeholders.md)时再安装 PlaceholderAPI。

1.  停服，将 `build/libs/BiliOneKeyReward-1.0-SNAPSHOT.jar` 和所需插件放进 `plugins/`。InterMenu 请使用完整插件，`libs/` 下的 API 包仅供编译。
2.  启动后检查 `plugins/BiliOneKeyReward/` 下的 `config.yml`、`lang.yml` 和 `menus/login.yml`。服务器需能通过 HTTPS 访问 `passport.bilibili.com` 和 `api.bilibili.com`。
3.  按[资源包安装](resource-pack.md)放好物品和材质，让客户端加载生成的资源包。

## 第一次测试

请使用独立测试库。即使脚本仅发送消息，核验通过也会写入正式的领取记录。

1.  玩家执行 `/bokr login`，移开鼠标，扫码并在手机上确认。成功后窗口自动关闭。
2.  核对 `bvids` 中的测试视频和条件。在控制台执行 `bokr receive Steve BV17L411J7HD`，换成实际在线玩家和配置的 BV 号。
3.  第一次通过后再执行一次，确认显示 `deny.received` 的消息。
