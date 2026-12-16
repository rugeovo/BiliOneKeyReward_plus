---
title: Update Log
id: update-log
order: -1
---

# Update Log

## 1.0-SNAPSHOT

*   InterMenu API v1 registers the login window. CraftEngine supplies the default items and assets.
*   Login, refresh and claim requests share QR request limits.
*   Polling states and claim failures each have their own Kether scripts.

## Migration

1.  Back up the plugin directory and `bokr_award_record`. Update the full InterMenu plugin and the complete `bokr` resource folder.
2.  Retire `menu.yml` and `biliLogin.loginItemMap`. Move the title to `title` in `menus/login.yml`. Legacy `bokr:qrcode` references are converted in memory without rewriting the file.
3.  Split legacy branching scripts into individual `pollAction.actions` and per-video `deny` entries. Test each branch.
