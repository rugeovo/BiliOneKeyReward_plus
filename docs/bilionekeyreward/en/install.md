---
title: Installation & Quick Start
id: install
order: 1
---

# Installation & Quick Start

## Server setup

The default setup uses Paper 1.21.11, Java 21, [InterMenu](intermenu/en/install.md) with [API v1](intermenu/en/api.md) and external item support, CraftEngine 26.11 and a Java Edition 1.21.11 client. Install PlaceholderAPI for [placeholders](placeholders.md).

1.  Stop the server and put `build/libs/BiliOneKeyReward-1.0-SNAPSHOT.jar` and the required plugins in `plugins/`. Install the full InterMenu plugin. The API JAR in `libs/` is for compilation only.
2.  Start the server and check for `config.yml`, `lang.yml` and `menus/login.yml` in `plugins/BiliOneKeyReward/`. Allow HTTPS access to `passport.bilibili.com` and `api.bilibili.com`.
3.  Follow [Resource Pack Setup](resource-pack.md) to install the items and assets. Load the resulting pack on the client.

## First test

Use an isolated test database. Even a message-only script creates a claim record on success.

1.  Run `/bokr login`, move the cursor away, scan and confirm on the phone. The window closes on success.
2.  Check the test entry under `bvids`. Run `bokr receive Steve BV17L411J7HD` in the console with your online player and configured BV ID.
3.  After a successful claim, repeat the command and verify the `deny.received` message.
