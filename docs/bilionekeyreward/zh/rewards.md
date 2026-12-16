---
title: 视频奖励
id: rewards
order: 6
---

# 视频奖励

## 配置一个视频

在 `config.yml` 的 `bvids` 下为每个 BV 号添加一节。以下示例要求玩家已关注 UP 主，并且完成投币、收藏和点赞。

```yaml
bvids:
  BV17L411J7HD:
    attention: true
    coin: 2
    dislike: false
    favorite: true
    like: true
    actions: |-
      tell "领取成功"
    deny:
      received: 'tell "该账号已领取过此视频的奖励"'
      attention: 'tell "请先关注 UP 主"'
      coin: 'tell "请投满两枚硬币"'
      dislike: 'tell "请先取消点踩"'
      favorite: 'tell "请先收藏视频"'
      like: 'tell "请先点赞"'
```

## 条件判断顺序

先查 `received`，再按下表从上往下检查。只执行第一项未通过的 `deny` 脚本，`&behavior` 为该项的键名。没有配置对应提示时仍会拒绝领取。

| 字段 | 省略时的默认值 | 通过条件 |
| --- | --- | --- |
| `attention` | `false` | 默认要求未关注，示例改为已关注 |
| `coin` | `2` | 已投硬币数大于或等于配置值 |
| `dislike` | `false` | 没有点踩 |
| `favorite` | `true` | 已收藏 |
| `like` | `true` | 已点赞 |

> **注意**　布尔条件逐项比较，填 `false` 表示要求该状态为假。删除字段会恢复默认值，无法跳过该项。

## 发放奖励

通过后先写入 `bokr_award_record`，再以玩家为执行对象运行 `actions`，此时 `&behavior` 为 `all`。上面的 `tell` 只发送消息。正式使用前请换成已验证的奖励脚本（例如调用 [InterData Kether 动作](interdata/zh/scripting.md)发放积分，详见[插件联动](integrations.md)）。脚本失败不会自动撤销记录，请核对到账情况再补发。
