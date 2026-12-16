# PixelQR · 独立 Paper 插件开发设计稿

交接对象为负责实现和测试的开发模型。PixelQR 是暂定名。请在独立的 PixelQR/ 目录创建项目，不修改 InterMenu、现有资源包或其他插件。以下命令、类名和默认值均为设计建议。

## 1. 交付目标

在 Paper 1.21.11 上，两个原版 Java 版玩家打开各自的箱子菜单，点击「生成二维码」后，各自在同一槽位看到不同的、可用手机扫码的二维码。再次点击后内容改变，菜单保持打开。整个过程只需加载一次静态资源包，客户端无需 Mod 或 Shader。

只依赖 Paper 提供的服务端 API。用 Java 21、Gradle Wrapper 和 Kotlin DSL 构建，Paper API 作为 compileOnly，ZXing Core 打入插件 JAR 并重定位，附依赖许可。无需 ItemsAdder、InterMenu、ProtocolLib、PlaceholderAPI 或单独的二维码插件。首版不接支付、订单、数据库、外部图片服务或通用图片渲染。

**首先验证原版客户端能否可靠显示并扫描。** Paper 能写入颜色列表，原版模型支持逐面着色。高索引、GUI 放大、像素对齐、模型加载和扫码表现尚未实测。服务端编译通过或模拟预览均不能代替实机验收。

## 2. 玩家体验

- /pixelqr 打开 6 行、54 格的独立箱子菜单。使用自定义 InventoryHolder 识别菜单，每个玩家独立创建 Inventory。
- 槽位编号从 0 起。第 22 格是唯一承载二维码的物品，中心在第 3 行第 5 列。初始显示普通纸，名称为「点击生成二维码」。第 49 格为「关闭」。
- 生成成功后只替换第 22 格，设置隐藏提示框，数量为 1，禁用附魔光效。保留第 1 至 5 行、第 3 至 7 列作为净空区，不放其他物品。鼠标悬停与移开均需测试。提示玩家移开光标扫码。
- 点击第 22 格可刷新，冷却 1 秒。首版演示内容为 PQR- 加 16 个随机大写十六进制字符。通过聊天回显演示文本供扫码比对。不同玩家、不同点击分别生成。演示文本不包含身份、令牌或支付信息。
- /pixelqr show <文本> 使用完整剩余参数生成指定内容，支持空格。只赋予测试管理员。失败时给出原因，保留当前有效图像。不得截断、静默降级纠错或上传内容。
- /pixelqr probe <16|25> 打开诊断图。/pixelqr pack 输出已构建资源包的文件名、版本和 SHA-1。权限 pixelqr.use 默认允许，pixelqr.debug 默认 OP。

## 3. 技术主线

静态资源包预定义白色方格的位置，服务器仅在点击时更新物品的 CustomModelData.colors。一个方格对应二维码的一个模块，顺序固定为从左上到右下逐行排列。不要为每张码生成材质、重新发包或按 tick 刷新。

### 3.1 固定规格

首版选 QR Version 2，25×25，纠错 M。四边各加 4 个白色模块，整体 33×33。白边用固定白色几何面实现，动态颜色只需 625 项。目标 GUI 宽高约 66 个逻辑像素，约为 3.7 个槽位间距。一个物品槽承载，视觉跨格。不可承诺在 16×16 的可见区域内稳定扫码。

建议使用 ZXing Encoder.encode，显式设置 QR_VERSION=2、CHARACTER_SET=UTF-8、纠错 M，读取 QRCode.getMatrix() 得到无边距的模块矩阵。校验宽高均为 25，值 1 为黑，0 为白。若改用 QRCodeWriter，必须确认没有重复添加留白或缩放。限制输入最多 256 个 UTF-8 字节作为预检查，最终容量以编码器为准。超容量时提示缩短内容。较长 URL 需要独立的更大规格模型，等待首版验证后再扩展。

### 3.2 资源包构建

用独立 Gradle 任务 generatePack 在构建期生成 JSON 和 ZIP，模型与服务端共享规格常量。ZIP 根目录直接包含 pack.mcmeta 和 assets。按 1.21.11 客户端核实资源包版本字段，不照搬旧版 pack_format。提供本地手动加载 ZIP 的复现路径，正式部署可使用服务器已有的资源包下发机制，无需内置 HTTP 服务。

~~~text
pack.mcmeta
assets/pixelqr/items/qr25.json
assets/pixelqr/models/item/qr25.json
assets/pixelqr/textures/item/white.png
assets/pixelqr/items/probe16.json
assets/pixelqr/models/item/probe16.json
~~~

物品定义的最小结构如下，仅展示前两个索引。生成器必须展开全部 625 个 tints，probe16 展开 256 个。每项 index 与数组位置一致。

~~~json
{
  "model": {
    "type": "minecraft:model",
    "model": "pixelqr:item/qr25",
    "tints": [
      {"type":"minecraft:custom_model_data","index":0,"default":16777215},
      {"type":"minecraft:custom_model_data","index":1,"default":16777215}
    ]
  }
}
~~~

几何模型使用纯白不透明纹理、正对 GUI 的单面矩形、shade=false、ambientocclusion=false，设置 gui_light 为 front。避免继承会额外生成图层或旋转的父模型。每个动态面设置 tintindex = row * N + col。白边用四个无 tintindex 的矩形，与动态区域相邻且不重叠。避免共面闪烁。建议按以下初值生成 qr25，并以实机结果校正朝向与尺寸。

- 模型中心 (8,8,8)，每模块 0.5 模型单位，总宽 16.5，左边界 -0.25，上边界 16.25。display.gui.scale 先用 [4,4,1]。这样无需假定大于 4 的缩放有效。
- 第 r 行 c 列取 x = -0.25 + (c+4) × 0.5，y = 16.25 - (r+4) × 0.5。from=[x,y-0.5,8]，to=[x+0.5,y,8]。初始使用 south 面、完整 UV。probe16 可将总宽改为 16，按同样中心对齐。
- 先看非对称探针确认左右、上下、可见面和白边。若镜像或倒置，统一修正几何生成器，保持编码矩阵和颜色数组顺序不变。

### 3.3 服务端写入

用 PAPER 创建新物品。以下为核心调用示意，按目标 Paper API 编译校验。

~~~java
ItemMeta meta = item.getItemMeta();
meta.setItemModel(new NamespacedKey(plugin, "qr25"));
CustomModelDataComponent cmd = meta.getCustomModelDataComponent();
cmd.setColors(colors);
meta.setCustomModelDataComponent(cmd);
meta.setHideTooltip(true);
item.setItemMeta(meta);
inventory.setItem(22, item);
~~~

plugin.yml 的 name 使用 PixelQR，确认键解析为 pixelqr:qr25。colors 使用 org.bukkit.Color.BLACK 和 WHITE，长度必须与模型匹配。注意组件是快照，需要写回元数据。禁止使用旧版整数 setCustomModelData(int) 代替列表。

## 4. 代码边界与生命周期

| 模块 | 责任 |
|---|---|
| PackGenerator | 生成模型、纹理、物品定义、ZIP 和校验摘要 |
| GridSpec | 共享尺寸、留边、模型键、索引公式 |
| QrEncoder | 纯 Java 编码，输出不可变矩阵或明确的容量错误 |
| PixelItemFactory | 主线程把矩阵转换为物品，复用黑白颜色常量 |
| QrMenuHolder / QrListener | 管理玩家会话、点击、关闭与物品保护 |
| PixelQrCommand | 打开、指定文本、诊断和资源包信息 |

固定小矩阵可先同步编码并测耗时。若改异步，只在线程池里处理纯编码，回主线程后检查玩家在线、当前 Holder、请求序号，丢弃过期结果。每人最多一个在途请求。关闭菜单、退出和插件停用时释放状态。禁止全服共享可变物品或库存。

当顶部库存为本插件菜单时，取消该视图的点击和拖拽，覆盖 Shift、数字键、双击、丢弃、副手交换和创造模式取物。只处理顶部指定 rawSlot 的合法点击。需打开或关闭库存时安排到下一 tick，并复查会话。避免在日志中记录用户自定义内容。

本地手动加载资源包时服务器无法可靠确认是否已加载。提供 /pixelqr probe 供人工检查。若由服务端下发并能追踪对应包，则对拒绝、下载失败或加载失败给出提示。不要把任意资源包加载成功当作本插件资源可用。

## 5. 实施顺序与验收

### M1 · 先交付能暴露问题的探针

构建可运行 JAR 与 ZIP。16×16 校验索引 0 至 255，25×25 复用正式模型。四角使用不同颜色，在索引 254、255、256、511、512、624 中选取当前有效项做醒目标记，生成同尺寸参考 PNG，标记冲突按固定优先级处理。检查客户端日志、缺失模型、颜色错位、白边、裁切、悬停遮罩。若超过某个索引后异常，记录首个失败值，区分数据写入、传输与客户端显示问题。

### M2 · 真实二维码

接入 ZXing 和刷新操作。为固定测试文本生成参考图，单元测试使用独立解码步骤从渲染出的黑白图恢复原文。检查生成的 JSON 面索引完整且唯一、tints 数量一致、固定白边无着色、ZIP 路径正确。测试空输入、中文、超容量、重复点击及关闭后返回的请求。

### M3 · 原版客户端验收

| 场景 | 通过标准 |
|---|---|
| 原版 1.21.11，只有 PixelQR 和对应资源包 | 正确显示，无缺失纹理和模型解析错误 |
| GUI 缩放 2、3、4，在分辨率允许时逐档测试 | 每档连续生成 5 次，手机扫码结果逐次与原文相同 |
| 两名玩家同时打开，各刷新 10 次 | 各自内容正确，另一人的菜单不变 |
| 连续刷新、关闭、重开、退出 | 无物品泄漏、旧请求覆盖或重复资源包下载 |
| 性能 | 记录同一场景空菜单与二维码菜单的 FPS、生成耗时及测试环境 |

没有图形客户端或手机时，继续交付可复现构建、自动测试、资源包和实机操作步骤，将对应项标为「未验证」。不得把参考 PNG 解码成功写成游戏内扫码通过。

## 6. 失败处理与交付清单

若单模型高索引异常，先尝试按行分组的 minecraft:composite，每个子模型使用局部 tintindex 0–24，tint source 的 index 仍读取全局颜色位置。该方法仅针对局部面索引限制，无法绕过颜色列表本身的限制。若列表也受限，记录证据和可用规模，再评估 flags 条件模型。未经确认不切换为字体、地图或客户端 Mod。

最终提交源码、Gradle Wrapper、可部署 JAR、资源包 ZIP、SHA-1、参考图、中文 README 和测试记录。README 写明构建命令、部署步骤、命令权限、已验证版本、输入限制和未通过项。禁止自动覆盖现有服务器资源包或插件。优先交付可复现的原型，实测通过后再扩展为通用图像 API。

## 7. 参考

- [Mojang 原版物品模型、tints 和 CustomModelData 定义](https://feedback.minecraft.net/hc/en-us/articles/32385811139085-Minecraft-Java-Edition-1-21-4-The-Garden-Awakens)
- [Paper 1.21.11 CustomModelDataComponent](https://jd.papermc.io/paper/1.21.11/org/bukkit/inventory/meta/components/CustomModelDataComponent.html)
- [Paper 1.21.11 ItemMeta](https://jd.papermc.io/paper/1.21.11/org/bukkit/inventory/meta/ItemMeta.html)
