---
title: Introduction
id: intro
order: 0
---

# Introduction

![BiliOneKeyReward Poster](../poster.png)

**BiliOneKeyReward** lets players sign in to Bilibili by scanning a QR code in Minecraft. Set requirements for each video and run a reward script when a player qualifies.

## How does a player claim a reward?

1.  An administrator or console-backed [InterMenu](intermenu/en/intro.md) menu runs `bokr receive Steve BV17L411J7HD`.
2.  If Steve has no session, a QR code appears. Scan it with the Bilibili app and confirm to resume the claim.
3.  The plugin checks previous claims and then video interactions. On success it records the claim and runs `actions`.

> **Tip** · `/bokr login` only signs the player in. The default script sends a thank-you message. Configure [video rewards](rewards.md) to deliver items or points, and see [Plugin Integrations](integrations.md) to wire into custom menus or award [InterData](interdata/en/intro.md) points.
