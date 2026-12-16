---
title: Commands
id: commands
order: 3
---

# Commands

The main command is `/bilionekeyreward`, with alias `/bokr`.

## Sign in

*   **Syntax** · `/bokr login`
*   **Sender** · The player, with `bokr.login`.
*   **Action** · Opens your login window. Left- or right-click the center icon to refresh or the close button to cancel.

## Verify and claim

*   **Syntax** · `/bokr receive <player> <BV ID>`
*   **Sender** · Console or administrator with `bokr.receive`.
*   **Arguments** · The target must be online. Match the BV ID to a key under `bvids` in `config.yml`.

```text
/bokr receive Steve BV17L411J7HD
```

An existing session starts verification immediately. Otherwise Steve gets a login window and the claim resumes after confirmation.
