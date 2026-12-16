---
title: 全局配置
id: global-config
order: 5
---

# 全局配置

文件均位于 `plugins/BiliOneKeyReward/`。

| 文件 | 用途 |
| --- | --- |
| `config.yml` | 数据库、[登录轮询](login.md)、[视频奖励](rewards.md) |
| `menus/login.yml` | [扫码菜单](menu-config.md)的布局与物品 |
| `lang.yml` | 登录、配置重载、查询失败和限流提示 |

三个文件支持自动重载。菜单修改后重新打开查看。数据库连接在启动时建立，修改连接后请重启。

## 数据库

下方示例已将密码换成占位文本。

```yaml
database:
  enable: false
  host: localhost
  port: 3306
  user: root
  password: 'replace-me'
  database: minecraft
```

默认使用插件目录中的 `data.db`。使用 MySQL 时先建库，设置 `enable: true` 并替换主机、端口、用户名、密码和库名。切换前请备份并迁移旧记录，避免原来的领取记录查不到。

## 消息

`lang.yml` 中的 `{prefix}` 代表前缀，`login.true` 可用 `{userID}`，`reload` 可用 `{fileName}`。视频未配置时看 `getBvidFalse`，核验异常时看 `getUserFalse`。重复领取的提示请修改对应视频的 `deny.received`。
