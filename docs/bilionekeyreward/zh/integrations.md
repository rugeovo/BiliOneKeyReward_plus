---
title: 插件联动
id: integrations
order: 9
---

# 插件联动

**BiliOneKeyReward** 与 **[InterMenu](intermenu/zh/intro.md)** 紧密协作：扫码窗口本身建立在 InterMenu API 之上，同时也推荐通过自定义 InterMenu 菜单承接活动领奖入口，并可配合 **[InterData](interdata/zh/intro.md)** 发放积分与状态标记（总览见 [InterMenu 生态整合与插件联动](intermenu/zh/integrations.md)）。

## 与 InterMenu 的两层衔接

*   **内置扫码菜单（运行依赖）**：本插件在启动时通过 [InterMenu API v1](intermenu/zh/api.md) 自动注册 `menus/login.yml`，支持外部物品库与 `bokrState` 动态切换，详见[安装与快速开始](install.md)和[扫码菜单](menu-config.md)。
*   **接入自定义活动 / 福利菜单**：
    *   在 [InterMenu 菜单配置](intermenu/zh/menu-config.md)中，先判断 `%bokr_login%` 再判断 `%bokr_receive_state:<BV号>%`（见[占位符](placeholders.md)），用多状态图标区分「未登录 / 可领取 / 已领取」。
    *   在按钮点击动作中以控制台身份执行 `bokr receive <玩家名> <BV号>`（见[命令](commands.md)）；玩家尚未扫码时会自动先打开扫码窗口，授权后继续核验。
    *   领取状态占位符会查询数据库，请避免对相关图标启用高频自动刷新。

## 配合 InterData（奖励脚本写入积分与数据）

[视频奖励](rewards.md)的 `actions` 以目标玩家身份执行 Kether 脚本，可直接调用 [InterData Kether 动作](interdata/zh/scripting.md)（如 `idata add player points 50` 或写入自定义标记），让 B 站三连奖励直接汇入服务器积分系统，并在 [InterMenu](intermenu/zh/intro.md) 商店或个人中心菜单中展示与消费（参见 [InterData 插件联动](interdata/zh/integrations.md)）。
