---
title: Video Rewards
id: rewards
order: 6
---

# Video Rewards

## Configure a video

Add one section per BV ID under `bvids` in `config.yml`. This example requires following the creator, contributing coins, saving the video and liking it.

```yaml
bvids:
  BV17L411J7HD:
    attention: true
    coin: 2
    dislike: false
    favorite: true
    like: true
    actions: |-
      tell "Reward claimed"
    deny:
      received: 'tell "Already claimed for this account"'
      attention: 'tell "Follow the creator first"'
      coin: 'tell "Contribute two coins"'
      dislike: 'tell "Remove the dislike"'
      favorite: 'tell "Save the video first"'
      like: 'tell "Like the video first"'
```

## Evaluation order

The plugin checks `received` first, then the following rules in order. Only the first failed rule runs its `deny` script, with the key in `&behavior`. Omitting a message still blocks the claim.

| Field | Default if omitted | Required state |
| --- | --- | --- |
| `attention` | `false` | Unfollowed by default, followed in the example |
| `coin` | `2` | At least the configured coin count |
| `dislike` | `false` | No dislike |
| `favorite` | `true` | Saved |
| `like` | `true` | Liked |

> **Note** · Boolean rules require an exact match. Setting `false` requires a false state. Removing a field restores its default and keeps the check active.

## Delivery

On success the plugin inserts a row in `bokr_award_record` and runs `actions` for the player with `&behavior` set to `all`. The sample `tell` only sends a message. Replace it with a tested reward script (for example, calling [InterData Kether actions](interdata/en/scripting.md) to grant points; see [Plugin Integrations](integrations.md)). Script failure leaves the record intact, so verify delivery before compensating.
