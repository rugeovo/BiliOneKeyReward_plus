---
title: Login Menu
id: menu-config
order: 7
---

# Login Menu

Edit `plugins/BiliOneKeyReward/menus/login.yml`. The plugin registers this window through the [InterMenu API](intermenu/en/api.md). No copy is needed in InterMenu's menu folder; layout and sub-icon syntax follow [InterMenu Menu Configuration](intermenu/en/menu-config.md) (see [Plugin Integrations](integrations.md) for custom campaign menus).

## Default layout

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
      name: "&7Loading QR code…"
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
          name: "&eClick to refresh"
  C:
    display:
      itembase: "craftengine:bokr:transparent"
      name: "&cClose"
```

## Layout rules

*   Use 3–6 rows of nine slots, with exactly one `Q` and one `C`. Quote rows to preserve spaces.
*   Center the code on `Q`. Leave its eight neighbors as spaces or dots. Place other buttons outside this 3×3 area.
*   `C` defaults to row 5, column 5 (aligned with the heart on the GUI background). For a visible button, change `icons.C.display.itembase` to `minecraft:barrier`.

## Icon states

`bokrState` selects the default icon while `loading`, the QR code when `ready` and a prompt on `retry`. The active window supplies the colors. Reopen after editing. If the old layout remains, check the console for `menus/login.yml` errors.
