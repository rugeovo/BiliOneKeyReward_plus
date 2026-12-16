---
title: Permissions
id: perms
order: 4
---

# Permissions

| Permission | Purpose | Suggested recipients |
| --- | --- | --- |
| `bilionekeyreward.main` | Main command | Players and administrators using commands |
| `bokr.login` | Open own login window | Players signing in directly |
| `bokr.receive` | Check a claim for an online player | OP by default, recommended for administrators only |

For non-OP users, check both the main and subcommand permissions.

## Claiming from another menu

Have the menu run `bokr receive Steve BV17L411J7HD` as console. Replace Steve with the menu's current player name and keep the BV ID configured by the administrator. The target needs no `bokr.receive` permission.
