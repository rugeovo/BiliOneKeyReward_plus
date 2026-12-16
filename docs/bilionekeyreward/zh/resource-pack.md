---
title: 资源包安装
id: resource-pack
order: 0
---

# 资源包安装

在项目根目录用 JDK 21 执行 `.\gradlew.bat generatePack`，或使用随版本提供的资源包。

## 安装 CraftEngine 模块

把 `build/craftengine/BiliOneKeyReward-CraftEngine.zip` 解压到 `plugins/CraftEngine/resources/`，也可以直接复制 `build/craftengine/bokr/` 到该目录。检查目录层级。

```text
plugins/CraftEngine/resources/bokr/
├── pack.yml
├── configuration/
│   ├── images.yml
│   └── items.yml
└── resourcepack/assets/bokr/
    ├── items/qr49.json
    ├── items/transparent.json
    ├── models/item/qr49.json
    └── textures/
        ├── font/login.png
        └── item/{coin,dislike,favorite,follow,like,qr_refresh,white}.png
```

执行 `/ce reload all`，确认物品加载成功，再按服务器的下发方式让客户端加载新包。`build/pack/BiliOneKeyReward-1.21.11.zip` 只包含客户端资源，默认菜单还需要上面的物品定义。

二维码的颜色随窗口里的物品更新，刷新二维码无需重新下载资源包。
