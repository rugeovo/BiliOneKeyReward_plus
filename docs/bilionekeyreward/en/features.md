---
title: Features
id: features
order: 2
---

# Features

## Sessions and claims

| Data | Key | Lifetime |
| --- | --- | --- |
| Session | Minecraft UUID | Server memory until disconnect |
| Claim | Bilibili user ID and BV ID | Persists in the database after disconnect |

The same Bilibili account using another Minecraft character still has its previous claims in the same database. A different BV ID is checked separately.

## What happens on repeated clicks?

A second request for the same account and video is held off while verification runs locally. Servers can share stored records, but the in-flight check is local. Route claims for one campaign through a single server.

> Scan only on a trusted server and review the phone prompt. Keep QR codes, login links and cookies private.
