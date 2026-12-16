---
title: FAQ
id: faq
order: 9
---

# FAQ

## Why is the code missing?

*   **Missing items** · Check `plugins/CraftEngine/resources/bokr/configuration/items.yml` and external item support in InterMenu.
*   **Missing texture** · Check the active client pack for `assets/bokr/items/qr49.json` and its model. Look for older packs overriding it.
*   **Scan fails** · Move the cursor away, keep the white border visible, increase GUI scale and refresh at the center.

## Signed in but no item?

Confirm that `receive` ran and check whether `actions` contains only `tell`. If a retry says claimed, look up `userid` and `bvid` in `bokr_award_record` and compare with script logs. `name` holds the Minecraft name and `time` the claim time.

## Why does following the creator fail?

The default `attention: false` requires an unfollowed state. Set it to `true` to require following and update `deny.attention` accordingly.

## Verification failed or no response?

Check database access, BV ID, outbound connectivity and login state. Disconnects, a new session or a video configuration reload can invalidate a pending result. Check the record before trying again.
