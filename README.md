# BiliOneKeyReward

![BiliOneKeyReward 扫码菜单与三连互动贴图预览](docs/images/preview.jpg)

在 Minecraft 服务器内完成哔哩哔哩扫码登录，按视频互动状态核验领取资格，并通过 Kether 脚本发放奖励。

玩家用哔哩哔哩 App 扫描箱子菜单中的二维码。管理员、控制台或服务器菜单插件指定在线玩家和 BV 号后，插件检查该账号的领取记录及视频互动状态。目标玩家尚未登录时，插件会先打开扫码菜单，授权成功后自动继续本次领取。

**默认环境**　Paper 1.21.11 · Java 21 · InterMenu API v1 · CraftEngine 26.11 · Minecraft Java 版 1.21.11  
**客户端**　需加载配套资源包，无需安装 Mod 或光影。每次刷新只更新菜单物品，无需重新下载资源包。

[安全声明](#安全声明) · [快速部署](#快速部署) · [命令与权限](#命令与权限) · [视频奖励](#视频奖励) · [扫码菜单](#扫码菜单) · [轮询与限流](#轮询与限流) · [升级与故障排查](#升级与故障排查) · [从源码构建](#从源码构建)

## 安全声明

> **本项目仅供学习与参考**，请勿用于任何违反相关法律法规或哔哩哔哩服务协议的用途。使用者须自行评估并承担部署、运行及合规风险。

- **不保存用户登录 Cookie**：扫码授权后获取的登录凭证仅在玩家在线期间暂存于服务端内存，仅用于向哔哩哔哩官方接口查询视频互动状态，**不会写入磁盘、日志或数据库，也不会发送至任何第三方服务**。玩家离线、插件卸载或服务器关闭时，内存中的会话凭证会被立即清除。
- **最小化数据记录**：数据库（`bokr_award_record`）仅保存用于防止重复领奖的玩家游戏名、B 站用户 ID、视频 BV 号与领取时间，不存储任何 Cookie、密码或登录令牌。
- **使用提醒**：登录二维码包含临时授权信息。请仅在信任的服务器上扫码并核对手机端授权提示，不要公开或截图传播二维码、登录链接与 Cookie。

## 快速部署

### 1. 安装服务端插件

1. 使用 JDK 21 [构建项目](#从源码构建)，或准备同一版本的插件 JAR 和资源包。
2. 停服后将 CraftEngine、支持外部物品和 API v1 的 InterMenu 主插件、`build/libs/BiliOneKeyReward-1.0-SNAPSHOT.jar` 放入 `plugins/`。升级前先备份配置和数据库，移除旧版 JAR，避免同时加载两份插件。
3. 启动服务器，确认控制台显示插件已启用，并检查 `plugins/BiliOneKeyReward/` 下的配置文件。首次启动时 TabooLib 可能需要下载运行库。扫码和核验需要服务器能通过 HTTPS 访问 `passport.bilibili.com` 和 `api.bilibili.com`。

| 文件 | 用途 |
| --- | --- |
| [config.yml](src/main/resources/config.yml) | 数据库、登录轮询、限流、视频条件与奖励脚本 |
| [menus/login.yml](src/main/resources/menus/login.yml) | 菜单标题、布局和 InterMenu 外部物品引用 |
| [lang.yml](src/main/resources/lang.yml) | 登录结果、重载通知、查询失败与限流提示 |

三个文件均支持自动重载。菜单设置在重新打开后生效。修改数据库连接后请重启服务器。

### 2. 将物品和材质交给 CraftEngine

1. 把 **`build/craftengine/bokr/` 整个目录**复制到 `plugins/CraftEngine/resources/`，或将 `build/craftengine/BiliOneKeyReward-CraftEngine.zip` 解压到该位置。已有旧版 `bokr/` 时合并同名目录。安装包已带齐物品定义和材质，无需手写物品或在 InterMenu 里另建菜单。
2. 执行 `/ce reload all`，确认 CraftEngine 加载了 `bokr` 并通过资源包校验。按服务器现有设置下发生成的资源包，让客户端接受并加载。

安装后应有以下文件。只复制 `assets/` 或使用 `build/pack/` 下的客户端 ZIP 会缺少服务端物品定义。

```text
plugins/CraftEngine/resources/bokr/
├── pack.yml
├── configuration/
│   ├── images.yml
│   └── items.yml
└── resourcepack/assets/bokr/
    ├── items/qr49.json
    ├── items/transparent.json
    ├── models/item/qr49.json
    └── textures/
        ├── font/login.png
        └── item/{coin,dislike,favorite,follow,like,qr_refresh,white}.png
```

### 3. 验证首次登录与领取

1. 用有权限的玩家执行 `/bokr login`。二维码出现后移开鼠标，使用哔哩哔哩 App 扫码并确认登录。成功后菜单自动关闭。
2. 在 `config.yml` 的 `bvids` 中填写测试视频和条件。先使用仅发送消息的奖励脚本。
3. 在控制台执行 `bokr receive Steve BV17L411J7HD`，将示例玩家名和 BV 号替换为在线玩家及已配置的视频。
4. 首次核验通过后，再对同一账号和视频执行一次，确认触发 `deny.received`。**测试成功也会写入领取记录**，建议使用独立测试库。

> 登录二维码包含临时授权信息。请仅在信任的服务器上扫码，核对手机端授权提示，不要公开二维码、登录链接或 Cookie。

## 命令与权限

主命令为 `/bilionekeyreward`，别名为 `/bokr`。非 OP 用户需要主权限 `bilionekeyreward.main` 和对应子命令权限。

| 命令 | 执行者 | 子命令权限 | 行为 |
| --- | --- | --- | --- |
| `/bokr login` | 玩家 | `bokr.login` | 打开自己的扫码菜单，成功后更新当前会话 |
| `/bokr receive <玩家名> <BV号>` | 控制台或管理员 | `bokr.receive` | 为指定在线玩家核验并执行奖励脚本 |

`bokr.receive` 默认仅 OP 拥有。接入其他菜单插件时，请以**控制台身份**执行领取命令，使用菜单插件提供的玩家名变量。目标玩家无需领取权限。单独执行 `login` 不会自动领取任何视频奖励。

### PlaceholderAPI

安装 PlaceholderAPI 后可使用以下变量。两者均返回字符串 `true` 或 `false`。

| 变量 | 返回 `true` 的条件 |
| --- | --- |
| `%bokr_login%` | 当前玩家在本服内存中已有登录会话 |
| `%bokr_receive_state:BV17L411J7HD%` | 当前登录的 B 站账号已有该视频的领取记录 |

未登录时两个变量均返回 `false`。登录变量只检查本地会话，不会实时向 B 站验证凭证。玩家退出游戏后会话清除，领取记录保留。

## 视频奖励

在 `config.yml` 的 `bvids` 下为每个视频添加一个条目。以下示例要求关注 UP 主、至少投 2 枚硬币、收藏、点赞且未点踩。示例成功时只发送消息，请根据服务器实际奖励替换 `actions`。

```yaml
bvids:
  BV17L411J7HD:
    attention: true
    coin: 2
    dislike: false
    favorite: true
    like: true
    actions: |-
      tell color "&a核验通过，感谢你的支持！"
    deny:
      received: |-
        tell color "&e该 B 站账号已领取过本视频的奖励。"
      attention: |-
        tell color "&e请先关注 UP 主。"
      coin: |-
        tell color "&e请为该视频投满 2 枚硬币。"
      dislike: |-
        tell color "&e请取消点踩后再试。"
      favorite: |-
        tell color "&e请先收藏该视频。"
      like: |-
        tell color "&e请先点赞该视频。"
```

### 条件如何判定

**布尔条件使用精确匹配。** 例如 `attention: false` 要求账号当前未关注 UP 主，已关注的账号会被拒绝。省略字段会采用下表默认值，当前没有忽略某个布尔条件的开关。

| 字段 | 缺省值 | 通过条件 |
| --- | --- | --- |
| `attention` | `false` | 关注状态与配置一致 |
| `coin` | `2` | 投币数大于或等于配置值，设为 `0` 可取消最低投币要求 |
| `dislike` | `false` | 点踩状态与配置一致 |
| `favorite` | `true` | 收藏状态与配置一致 |
| `like` | `true` | 点赞状态与配置一致 |

插件先检查 `received`，再按上表顺序核验。多个条件不满足时，只执行首个命中的 `deny` 脚本。Kether 以目标玩家为执行上下文，变量 `&behavior` 为拒绝原因，成功时为 `all`。留空或删除某条拒绝脚本只会取消该提示。

### 数据与发奖顺序

默认 `database.enable: false` 使用插件目录下的 SQLite 文件 `data.db`。使用 MySQL 时，请填写 `database` 下的连接参数、替换示例凭据并启用数据库。切换存储前需自行迁移并核对历史数据。

领取表 `bokr_award_record` 保存玩家名、B 站 UID、BV 号和领取时间。查重依据为 **B 站 UID + BV 号**，更换 Minecraft 角色不会重置同一 B 站账号的领取资格。

> **先记账，再执行脚本。** 若奖励脚本报错，数据库中可能已有记录。补发前请核对领取记录、控制台日志与实际到账情况。并发保护仅覆盖当前服务器进程，多服共享数据库时不保证跨服发奖的原子性。

## 扫码菜单

[menus/login.yml](src/main/resources/menus/login.yml) 使用 InterMenu 原生格式，由 BiliOneKeyReward 注册。配置文件保留在 `plugins/BiliOneKeyReward/menus/`，无需复制到 InterMenu。通过 `/bokr login` 或管理员领取命令打开，直接打开菜单 ID 会被拒绝。

- `layout` 包含 3 至 6 行，每行 9 格。用引号保留空格。`Q` 和 `C` 各出现一次，以 `Q` 为中心的 3×3 区域中其余八格留空。区域外可以添加 InterMenu 图标。
- `icons.Q.display` 定义加载外观。子图标根据 `bokrState` 切换，`ready` 显示二维码，`retry` 显示重试提示。保留状态条件，避免覆盖会话变量 `bokrView`、`bokrState`。
- 点击 `Q` 刷新或重试，点击 `C` 或按 Esc 关闭。插件负责这两个按钮的点击逻辑。关闭后返回的旧请求会被丢弃。

物品与背景图由 CraftEngine 资源包（[items.yml](src/craftengine/configuration/items.yml)、[images.yml](src/craftengine/configuration/images.yml)）定义，菜单按 InterMenu 的 `display.itembase` 格式引用。默认标题 `&f<shift:-8><image:bokr:login>` 对应 5 行箱子 GUI 背景图。

| 位置 | 默认外部物品 | 显示方式 |
| --- | --- | --- |
| `icons.Q.icons.20.display` | `craftengine:bokr:qrcode` | 每次绘制时自动填入当前玩家的二维码颜色，保留 `hideTooltip: true` |
| `icons.Q.icons.10.display` | `craftengine:bokr:qr_refresh` | 二维码过期或获取失败时的刷新按钮 |
| `icons.Q.display`、`icons.C.display` | `craftengine:bokr:transparent` | 透明按钮，悬停显示各自的 `name` |

资源包同时附带 `bokr:coin`、`bokr:dislike`、`bokr:favorite`、`bokr:follow`、`bokr:like` 等互动图标，可在自定义菜单中通过 `craftengine:bokr:<图标名>` 引用。

例如，要让关闭按钮显示自定义图标，将 `icons.C.display.itembase` 改为已注册的 `craftengine:你的命名空间:物品ID`。二维码需要支持 49×49 着色索引的模型。若改用其他二维码物品 ID，请把它放在优先级 `20` 的子图标中，插件会自动补充 `customModelData.colors`。

## 轮询与限流

### 登录轮询

`biliLogin.loginPoll.waitTime` 默认值为 `100` tick，在 20 TPS 下约为 5 秒。`number` 默认配置为 `12` 轮。请求耗时和服务器负载都会影响实际等待时间。

`pollAction.enable` 控制轮询脚本。每次收到结果后，插件按状态执行 `pollAction.actions` 下的对应脚本，可读取状态码 `&code` 和包含本轮的剩余次数 `&counter`。

| 状态码 | 脚本字段 | 含义 |
| --- | --- | --- |
| `86101` | `waiting` | 等待扫码 |
| `86090` | `scanned` | 已扫码，等待手机确认 |
| `0` | `success` | 登录成功 |
| `86038` | `expired` | 二维码已过期 |

### 取码限制

登录命令、菜单刷新、领取触发的登录共享 `biliLogin.rateLimit`。以下配置均为正整数。

| 字段 | 默认值 | 限制范围 |
| --- | --- | --- |
| `cooldown` | `5` 秒 | 同一玩家 UUID 两次取码的最短间隔 |
| `maxPerMinute` | `6` 次 | 同一 UUID 在滚动 60 秒内的取码上限 |
| `globalPerSecond` | `5` 次 | 本服在滚动 1 秒内的取码上限 |
| `maxConcurrent` | `10` 个 | 本服取码与轮询共享的并发名额，每名玩家最多占用 1 个 |
| `blockDuration` | `60` 秒 | 冷却结束后仍超出个人分钟额度时，暂停取码的时长 |

已受理的取码请求即使失败也计数。被拒绝的请求不消耗额度、不延长暂停时间。轮询不消耗取码次数，并发已满时跳过当轮。限流记录保存在本服内存中，关闭菜单、重连和配置重载不会清空记录，重启服务器后重置。

## 升级与故障排查

### 旧版本迁移

- **原有 InterMenu 菜单**　更新插件和完整的 CraftEngine 资源包即可。插件会在内存中把原来的 `bokr:qrcode` 和默认透明按钮转换为外部引用，保留磁盘上的菜单。编辑时可参照新模板改为 `craftengine:bokr:qrcode` 和 `craftengine:bokr:transparent`。
- **旧箱子菜单版**　安装包含 API v1 的 InterMenu 主插件，启动后按新模板调整 `menus/login.yml`。旧 `menu.yml` 不再读取。
- **手持地图版**：移除 `biliLogin.loginItemMap`。将原 `biliLogin.menuTitle` 的值迁至 `menus/login.yml` 的 `title`，安装配套资源包。
- **单段 Kether 脚本**：将原 `case` 分支拆到各自的 `pollAction.actions.<状态>` 和 `deny.<原因>` 字段。旧的整段配置不会执行。
- **空气按钮**　将 `material: AIR` 换为 `itembase: "craftengine:bokr:transparent"`，填写 `name` 设置悬停提示。

### 常见问题

| 现象 | 优先检查 |
| --- | --- |
| 提示扫码菜单缺少物品 | 确认 `plugins/CraftEngine/resources/bokr/configuration/items.yml` 已安装，检查 InterMenu 的 CraftEngine 支持和 `/ce reload all` 的加载日志。 |
| 菜单中央出现紫黑方块 | 检查客户端实际加载的包是否包含 `assets/bokr/items/qr49.json` 和对应模型、白色纹理。确认没有旧包覆盖同名资源。 |
| 关闭按钮看不见 | 默认关闭按钮透明，位于第 5 行第 5 列（背景图底部爱心处）。将鼠标移到该格查看提示，或将 `icons.C.display.itembase` 改为可见物品，如 `minecraft:barrier`。 |
| 二维码出现但无法识别 | 移开鼠标以消除悬停遮罩，检查白边是否完整，尝试增大 GUI 缩放并刷新二维码。 |
| 显示登录成功但没有奖励 | 单独登录只建立会话。检查是否执行了 `receive`、目标 BV 号是否已配置，以及 `actions` 是否包含实际发奖逻辑。 |
| 已关注却提示关注条件不符 | 检查 `attention`。默认值 `false` 要求未关注。要求已关注时设为 `true`，同时调整提示文案。 |
| 获取视频互动状态失败 | 确认 BV 号、服务器出站网络及账号会话是否有效，必要时重新扫码。 |
| 启动时报 `Failed to launch TabooLib runtime` | 查看异常链中最内层的模块名、版本与下载地址，检查依赖仓库可用性和本机缓存。 |

## 从源码构建

`libs/InterMenu-1.0-SNAPSHOT-api.jar` 仅用于编译，不能放入服务器插件目录。同步 API 时，在 InterMenu 项目运行 `.\gradlew.bat build`，将 `build/api/` 下的 API JAR 复制到本项目 `libs/`，服务器使用同一构建的 `build/libs/InterMenu-1.0-SNAPSHOT.jar`。

使用 JDK 21 和仓库内的 Gradle Wrapper。在项目根目录执行下列命令。Linux 与 macOS 可将 `.\gradlew.bat` 替换为 `./gradlew`。

```powershell
.\gradlew.bat clean build
```

| Gradle 任务 | 输出或用途 |
| --- | --- |
| `build` | 构建插件 JAR、生成两种资源包并执行自动化测试 |
| `generatePack` | 同时导出原版资源包和 CraftEngine 模块 |
| `generateVanillaPack` | 生成原版 ZIP、SHA-1 与参考图 |
| `exportCraftEngine` | 生成可直接复制的 `build/craftengine/bokr/` 目录 |
| `generateCraftEnginePack` | 生成 CraftEngine 安装 ZIP |
| `test` | 运行测试，HTML 报告位于 `build/reports/tests/test/index.html` |

### 实现与验证范围

二维码采用 QR Version 8、M 级纠错，矩阵为 49×49，四边各留 4 个模块。含白边约占 53.44 个 GUI 逻辑像素，适配 3×3 格。建议使用 GUI 缩放 2 或更高，并在实际设备上验证扫码效果。服务端将 2,401 个颜色值写入单个物品的 `CustomModelData.colors`，客户端通过 `bokr:qr49` 模型绘制。当前编码器接受可打印 ASCII 登录链接，字节模式容量上限为 152 字节，超长时返回错误。

自动化测试覆盖二维码编解码、模型索引、导出资源一致性、菜单布局、限流与领奖条件。发布前仍需在目标服务器验证真实扫码授权、多人菜单隔离、CraftEngine 下发、历史数据查重与奖励到账。开发时可参考[目录与模块职责](docs/architecture.md)和[原始设计稿](docs/PixelQR-design.md)。

## 许可

项目采用 [CC0 1.0 Universal](LICENSE)。插件包含经重定位的 ZXing Core 3.5.3，适用 [Apache License 2.0](src/main/resources/ZXing-LICENSE.txt)。
