---
title: Plugin Integrations
id: integrations
order: 9
---

# Plugin Integrations

**BiliOneKeyReward** works closely with **[InterMenu](intermenu/en/intro.md)**: its QR sign-in window is built directly on the InterMenu API, and custom InterMenu menus are the natural front-end for video reward campaigns. You can also pair reward scripts with **[InterData](interdata/en/intro.md)** to grant points or flags (see [InterMenu Plugin Integrations](intermenu/en/integrations.md) for the suite overview).

## Two Layers of InterMenu Integration

*   **Built-in login menu (runtime dependency)**: The plugin registers `menus/login.yml` through [InterMenu API v1](intermenu/en/api.md) with external item support and `bokrState` switching; see [Installation & Quick Start](install.md) and [Login Menu](menu-config.md).
*   **Custom campaign & reward menus**:
    *   In [InterMenu Menu Configuration](intermenu/en/menu-config.md), check `%bokr_login%` first and `%bokr_receive_state:<BV ID>%` second (see [Placeholders](placeholders.md)) to switch sub-icons across unsigned, claimable, and claimed states.
    *   Dispatch `bokr receive <player> <BV ID>` from console on click (see [Commands](commands.md)); if the player has no session yet, the QR window opens automatically and resumes verification after confirmation.
    *   Because the claim-state placeholder queries the database, avoid high-frequency auto-refresh on those buttons.

## Pairing with InterData (Awarding Points & Persistent Flags)

[Video Rewards](rewards.md) `actions` run Kether as the claiming player, so they can call [InterData Kether actions](interdata/en/scripting.md) (such as `idata add player points 50` or setting custom flags) to feed Bilibili rewards directly into your point system and display or spend them in [InterMenu](intermenu/en/intro.md) menus (see [InterData Plugin Integrations](interdata/en/integrations.md)).
