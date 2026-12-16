---
title: 扫码菜单
id: menu-config
order: 7
---

# 扫码菜单

编辑 `plugins/BiliOneKeyReward/menus/login.yml`。插件通过 [InterMenu API](intermenu/zh/api.md) 注册此窗口，无需再复制到 InterMenu 的菜单目录；布局与子图标语法遵循 [InterMenu 菜单配置](intermenu/zh/menu-config.md)（自定义活动菜单接入见[插件联动](integrations.md)）。

## 默认布局

```yaml
title: "&f<shift:-8><image:bokr:login>"
layout:
  - "         "
  - "         "
  - "    Q    "
  - "         "
  - "    C    "

icons:
  Q:
    display:
      itembase: "craftengine:bokr:transparent"
      name: "&7正在获取二维码…"
    icons:
      20:
        condition: 'check menu-get bokrState == "ready"'
        display:
          itembase: "craftengine:bokr:qrcode"
          hideTooltip: true
      10:
        condition: 'check menu-get bokrState == "retry"'
        display:
          itembase: "craftengine:bokr:qr_refresh"
          name: "&e点击重新获取二维码"
  C:
    display:
      itembase: "craftengine:bokr:transparent"
      name: "&c关闭"
```

## 调整位置

*   布局为 3 至 6 行，每行 9 格。`Q` 和 `C` 各出现一次。给每行加引号，保留前后空格。
*   `Q` 是二维码中心，周围八格只允许空格或点号。其他按钮放在这块 3×3 区域之外。
*   `C` 默认在第 5 行第 5 列（对应背景图底部爱心位置）。需要可见按钮时可将 `icons.C.display.itembase` 改为 `minecraft:barrier`。

## 图标状态

`bokrState` 为 `loading` 时使用默认图标，`ready` 显示二维码，`retry` 提示重试。颜色由当前窗口动态填入。修改后重新打开窗口，若仍是旧布局，请检查控制台的 `menus/login.yml` 加载错误。
