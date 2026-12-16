# 项目目录与维护指南

运行目标为 Paper 1.21.11 和 Java 21。源码的基础包名是 `github.rugeovo.bilionekeyreward`，下表省略基础包路径。

## 目录规划

| 目录 | 内容 |
| --- | --- |
| `src/main/kotlin` | 插件生命周期、业务逻辑和平台接入 |
| `src/main/java/…/qr` | 服务端与构建工具共享的二维码规格、编码器 |
| `src/main/resources` | 默认配置、语言文件和 ZXing 许可 |
| `src/pack/java/…/pack` | 仅在构建时运行的资源包工具 |
| `src/craftengine` | CraftEngine 的包清单、`configuration/items.yml`、`configuration/images.yml` 和静态贴图 `resourcepack/`。构建时填入版本并与原版 ZIP 中的 `assets/bokr` 合并 |
| `src/test/java` | 业务规则、配置、插件 JAR 和资源包测试 |
| `docs` | 维护指南与原始 PixelQR 设计稿。原稿中的 25×25 是早期方案 |
| `libs` | ZXing Core 重定位后打包，InterMenu API v1 仅参与编译 |
| `gradle/wrapper` | Gradle Wrapper |
| `build/libs`、`build/pack`、`build/craftengine` | 构建生成的 JAR、ZIP、SHA-1 和参考图，clean 会清除 |

## 运行时职责

每个文件围绕一个职责组织。新增功能时按变更原因选择文件，避免让入口、监听器或配置类承担整条业务流程。

| 包 | 文件和职责 |
| --- | --- |
| 根包 | `BiliOneKeyReward` 只初始化配置、打开数据库和释放资源 |
| command | `Commands` 注册命令，检查权限和输入，选择登录或直接领奖 |
| integration/intermenu | `InterMenuIntegration` 管理 API、打开请求和颜色占位符，`LoginMenuRegistry` 注册及重载菜单，`LoginMenuListener` 路由事件，`LoginMenuController` 管理单次登录视图和二维码矩阵，`QrColors` 按索引提供颜色 |
| auth | `LoginFlow` 编排二维码生成与轮询，`RequestGate` 负责请求代次，`LoginLimiter` 管理滚动窗口与并发名额，`LoginRequests` 处理调度、释放与定时清理，`Credentials` 描述凭证，`Sessions` 管理在线会话，`SessionEvents` 清除离线玩家会话 |
| api | `BiliHttp` 负责 HTTP 与通用响应解析，`LoginApi` 访问登录接口，`VideoApi` 查询视频互动，`LoginCookies` 解析登录响应头，`LoginChallenge` 和 `PollResult` 分别表示两种响应 |
| config | `Settings` 加载并重载配置，`MenuLayout` 验证 menus/login.yml 的二维码占位和关闭按钮位置，`LoginSettings` 读取轮询参数和 `LoginLimits` 限流策略，`VideoSettings` 读取单个视频配置，`Messages` 格式化语言文本 |
| reward | `RewardRules` 判断首个未满足的条件，`RewardService` 协调查重、核验、记账与脚本执行 |
| storage | `RewardRecord` 定义持久化字段，`RewardRepository` 管理数据库连接、查询和写入 |
| integration | `PlayerScripts` 封装 Kether 调用，`RewardPlaceholders` 接入 PlaceholderAPI |
| qr | `GridSpec` 定义版本、尺寸、边距和模型键，`QrEncoder` 将文本编码为行优先的黑白矩阵 |

## 调用与线程边界

1. 登录命令打开独立菜单。领奖命令已有登录凭证时直接核验，否则传入登录成功回调。菜单无需知道视频或奖励规则。
2. HTTP、二维码登录链接编码和领奖查重在异步任务中执行。菜单、玩家消息和脚本通过主线程操作。关闭、退出或刷新后，旧响应必须通过请求代次和当前视图校验才能生效。
3. 配置重载会整批替换视频映射。异步核验完成后复查玩家、凭证和视频配置，避免应用过期结果。
4. 领奖按 B 站账号与 BV 号在单进程内排重。主线程写入领取记录后调用奖励脚本。跨服务器并发与脚本失败补偿没有事务保障，变更存储策略时需单独验证。

## 扫码菜单的物品和颜色

- CraftEngine 通过 `configuration/items.yml` 中的 `data.item_model` 引用包内的 `bokr:qr49` 和 `bokr:transparent`。InterMenu 负责解析 `itembase` 和绘制图标。打开菜单前通过 `InterMenuAPI.getItem` 检查默认物品，避免 CraftEngine 尚未加载时显示替代材质。
- `LoginMenuRegistry` 在内存中迁移旧版默认物品，并为二维码子图标的 `customModelData.colors` 填入逐像素占位符。逐像素列表只在注册时生成，磁盘上的菜单保留简短的 InterMenu 配置。
- 每次绘制 `Q` 时，InterMenu 解析 `{bokr_pixel:索引}`。解析器检查菜单、图标、玩家和 `bokrView`，从当前视图读取黑白矩阵。刷新、过期或关闭会清除旧矩阵。重绘本身不触发网络请求。

## 构建和扩展

- 调整二维码规格先修改 `GridSpec`，再检查 `ModelJson` 的几何尺寸、`QrEncoderTest` 的容量边界和客户端显示。模型键变化时需同步修改 `src/craftengine/configuration/items.yml` 并更新资源包。
- `ModelJson` 生成物品定义与几何模型，`ReferenceImage` 输出示例 PNG，`PackGenerator` 负责组装 ZIP 与摘要。三者不进入插件 JAR。
- 新增领奖条件时同步更新 `VideoSettings`、`RewardRules`、默认配置和状态测试。新增扫码状态时检查 `LoginSettings` 的脚本映射以及 `LoginFlow` 的继续或终止条件。
- 执行 `.\gradlew.bat generatePack` 生成原版 ZIP、参考文件、CraftEngine 模块目录与安装 ZIP，执行 `.\gradlew.bat clean build` 生成全部交付物并运行测试。测试报告在 `build/reports/tests/test/index.html`。
- 实机回归使用 `/bokr login` 检查二维码显示与扫码授权，再验证重复领奖限制。不要将真实登录链接或 Cookie 写入测试数据、日志或提交记录。
