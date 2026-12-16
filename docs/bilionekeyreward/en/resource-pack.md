---
title: Resource Pack Setup
id: resource-pack
order: 0
---

# Resource Pack Setup

Run `.\gradlew.bat generatePack` with JDK 21 in the project root or use the matching packaged resources.

## Install the CraftEngine module

Extract `build/craftengine/BiliOneKeyReward-CraftEngine.zip` into `plugins/CraftEngine/resources/` or copy `build/craftengine/bokr/` there. Check the folder structure.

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

Run `/ce reload all`, check for item errors and distribute the updated pack to clients. `build/pack/BiliOneKeyReward-1.21.11.zip` contains client resources only. The default menu also requires the item definitions above.

QR colors update with the menu item. Refreshing a code requires no new download.
