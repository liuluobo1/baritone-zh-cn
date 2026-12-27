# Baritone（男中音）界面汉化 — 交付与验收说明

## 1. 交付物

| 文件 | 说明 |
|---|---|
| `dist/baritone-zh-cn-1.0.0-zh.1+26.3.jar` | **最终可安装 JAR**，23,788 字节，SHA-256 `91caeb9043ca612ce594a3a6c8c2e64579536ae567e183272124c137038b3a53`（构建脚本会规范化 ZIP 时间戳，重复构建字节完全一致） |
| `localization/baritone/translations.json` | 独立译文数据（JAR 内同一份：`assets/baritone-zh-cn/translations.json`） |
| `localization/baritone/coverage.json` | 机器可读的覆盖统计、钩子清单、依赖与共存说明 |
| `localization/baritone/src/main/java/dev/baritonezhcn/` | 源码（`BaritoneZh`、`BaritoneZhCn`、4 个 mixin/accessor：3 个注入 Mixin + 1 个 accessor） |
| `localization/baritone/src/main/resources/` | `fabric.mod.json`、`baritone-zh-cn.mixins.json` |
| `localization/baritone/build_baritone.py` | 唯一构建脚本（只写本目录 `build/` 与 `dist/baritone-zh-cn-*.jar`） |
| `localization/baritone/LICENSE` | LGPL-3.0 全文（与 Baritone 一致） |
| `analysis/baritone-extract*.py`、`analysis/baritone-*` 等 | 字段/描述抽取与上游语义核对资料（不进入 JAR） |

构建命令（在 `E:\DEEPSEEK\meteorx-nano-zh` 下，使用 DSH 自带 Python 或任意 Python 3.10+）：

```powershell
python localization\baritone\build_baritone.py
```

脚本复用未修改的 `build_originals.py` 的 `classpath()` / `compile_sources()` / `write_jar()`；编译产物、javac 日志和 argfile 全在 `localization/baritone/build/`，不写 `work/`，不改任何现有源码/模板/其他 localization 目录。

## 2. 覆盖统计（重点是截图里的那个窗口）

| 项目 | 覆盖 |
|---|---|
| 窗口内设置项（Meteor `BaritoneSettings.createWrappers()` 实际包装） | **239 / 239** 有中文标题 |
| 窗口内设置说明（tooltip） | **239 / 239** 有中文说明：190 条来自 Meteor 原英文描述，49 条为补充说明 |
| 窗口分组 | **7 / 7**：复选框、小数、整数、文本、颜色、方块列表、物品列表 |
| 窗口 / 标签页标题 | `Baritone` → **男中音（Baritone）** |
| `baritone.api.Settings` 声明的全部 Setting 字段 | **248 / 248** 有中文标题（多出的 9 个是 Meteor 不渲染的类型，见下） |
| `BaritoneSettings.loadDescriptions()` 的英文描述 | **196 / 196** 已翻译（含 5 条属于不渲染字段的描述、以及遗留的 `toastTimer`） |

关于 49 条“补充说明”：Meteor 26.3-60 的 `loadDescriptions()` 只覆盖 190 个窗口内设置；其余 49 个包装 Setting 的 `description` 本来就是 `null`（大多是鞘翅/飞行相关新字段）。
为了让窗口内 **每个** 设置都有中文说明，本补丁按 Baritone 上游 `Settings.java`（1.19.4 / master）的 Javadoc、PR #5016（`farmUsingSelection`）以及已装
`baritone-meteor-26.3.jar` 中的实际用法补写了中文说明。它们放在 JSON 的独立键 `supplementalDescriptions`，与翻译原描述的 `settingDescriptions` 分开；
若只需“原文有什么就翻什么”，删除该键即可退回 190 条原始说明（代码会自动少填 49 条 tooltip，不影响标题/分组）。

Meteor 不包装的 9 个字段（没有进入这个窗口，因此也不存在其 UI 译文；标题仍已备好）：
`buildValidSubstitutes` / `buildSubstitutes`（Map）、`buildIgnoreProperties`（List&lt;String&gt;）、`buildRepeat`（Vec3i）、
`buildSchematicRotation`（Rotation）、`buildSchematicMirror`（Mirror）、`logger`（Consumer）、`notifier` / `toaster`（BiConsumer）。

关键原文示例：`allowBreak`→允许挖掘、`allowSprint`→允许疾跑、`allowPlace`→允许放置、`allowInventory`→允许整理物品栏、
`allowDownward`→允许向下挖掘、`assumeExternalAutoTool`→假设外部自动选工具、`avoidUpdatingFallingBlocks`→避免更新下落方块。

## 3. 译文来源与生成

1. **字段与分组**：`baritone-meteor-26.3.jar` 中 `baritone.api.Settings` 用 `javap -p` 得到 248 个 `Setting` 字段；分组名取自 Meteor 源码
   `BaritoneSettings.createWrappers()` 的 7 个 `createGroup(...)`。`analysis/baritone_extract.py` 做了自动抽取。
2. **英文描述**：来自 `E:\DEEPSEEK\wurst-meteor-zh\analysis\meteor-src\...\BaritoneSettings.java` 的 `loadDescriptions()`（196 条）。
   另用脚本逐一确认这 196 个字符串、7 个分组名都真实存在于已装 `meteor-client-26.3-60.jar` 的 `BaritoneSettings.class` 字节码常量池中，避免源码过期。
3. **中文**：标题按字段语义和 Meteor/Baritone 术语人工翻译（camelCase 一律改为自然中文词组，如 `allowJumpAt256`→允许在 256 高度跳跃）；
   原始描述逐条意译（保留原文语气，如 `You know what it is`→你懂的。）；补充说明来源见上。
4. `analysis/baritone_make_translations.py` 是译文作者的生成脚本：校验“248 字段↔标题键”、“196 原描述↔描述键”、“49 个无原描述字段↔补充说明”严格一一对应后，
   写出 `translations.json`。修改译文时改这个脚本再运行，或直接改 JSON（构建脚本也会校验）。

内部名（`allowBreak` 等 camelCase，即 Meteor/Baritone 的配置键）只作为 JSON 的 key，运行时**从不写入** `Setting.name` / `SettingGroup.name`。

## 4. 实现与钩子

包名 `dev.baritonezhcn`，mixin 包 `dev.baritonezhcn.mixin`，mixin 配置优先级 **1300**（高于 Wurstmeteor 1100、MeteorX 1200），
`required: true`、`defaultRequire: 1`，只含 `client` 项。共 6 个 class、3 个注入型 Mixin + 1 个 accessor：

| 目标 | 成员 | 方式 | 作用 |
|---|---|---|---|
| `meteordevelopment.meteorclient.pathing.BaritoneSettings` | `<init>()V` | `@Inject` RETURN | `createWrappers()` 全部结束后，调用 `BaritoneZh.apply(get())`，替换窗口中 239 个 `Setting` 对象的 `title` / `description` |
| `...gui.DefaultSettingsWidgetFactory` | `create(GuiTheme, Settings, String)` | `@Inject` HEAD + RETURN | 仅设置/清除一个 `ThreadLocal<Boolean>` 作用域（标识“当前正在构建 Baritone 设置窗口”）；构造器钩子若未登记则用内容特征（`Checkboxes` 分组含 `allowBreak`）兜底应用 |
| 同上 | `group(WVerticalList, SettingGroup, String, List)` 内对 `GuiTheme.section(String, boolean)` 的调用 | `@ModifyArg` index 0 | 把传给 `WSection` 的**分组标题字符串**换成中文；不改 `SettingGroup.name`，且只在上面作用域为真时替换，不会误伤 Meteor 其他模块的同名 “Colors” 等分组 |
| `...gui.DefaultSettingsWidgetFactory` 等 | — | 未使用任何 `@Redirect` | 不抢占 Wurstmeteor / MeteorX 已有的 Redirect 调用点 |
| `...settings.Setting` | `title`、`description` 字段 | `@Mutable @Accessor`（方法名 `baritonezh$setTitle` / `baritonezh$setDescription`，本补丁独有前缀） | 写两个仅用于显示/搜索的 `final String` 字段 |
| `...pathing.BaritonePathManager` | `getName()String` | `@Inject` HEAD，cancellable | 仅影响 `PathManagerTab` 的标签页与窗口标题（源码检索确认 `PathManagers.get().getName()` 只有 `PathManagerTab` 构造器一个调用点） |

**为什么不会破坏配置**：

- 设置键 `Setting.name` 不变；`Setting.toTag()/fromTag()` 只用 `name`，`title`/`description` 不参与 NBT 序列化。
- 分组键 `SettingGroup.name` 连字段都不写；只在 `theme.section(...)` 的参数上替换显示文本，`Settings.toTag()/fromTag()` 始终读写英文原名（“Checkboxes” 等）。
- Baritone 自己的 `baritone.api.Settings` / `Setting.value` / `defaultValue` / `onChanged` 回调一概不碰；Meteor 包装 Setting 的 `value`、`onChanged` 也不碰。
- 全量替换 `Setting.title` 后，这个窗口的搜索框按中文标题过滤（与 Wurstmeteor/MeteorX 的既有行为一致）；英文原名搜索不再匹配。
- `getName()` 的改动只用于显示，不参与路径/命令逻辑；若不想改标题，删除 `BaritonePathManagerMixin.java` 并重新构建即可。

**开窗时的实际流程**：`PathManagers.get()` 构造 `BaritonePathManager` → `new BaritoneSettings()` 末尾（我们的 `@Inject`）应用译文 →
`Tabs.init()` 用 `getName()` 得到“男中音（Baritone）”建 `PathManagerTab` → 打开标签页时 `theme.settings(...)` → `create()` HEAD 打开作用域 →
`group()` 里 `@ModifyArg` 输出中文分组标题 → `create()` RETURN 关闭作用域。失败兜底：若构造器钩子没登记，`create()` HEAD 通过内容特征识别并补应用；
若 JSON 载入失败，只记录错误日志并保持英文，不抛异常让游戏崩溃。

## 5. 依赖与环境

| 项 | 值 | 校验 |
|---|---|---|
| 模组 id / 版本 | `baritone-zh-cn` / `1.0.0-zh.1+26.3` | JAR 内 `fabric.mod.json` |
| environment | `client` | 同上 |
| Meteor | `meteor-client` **26.3-60** | 已装 `meteor-client-26.3-60.jar` |
| Baritone 集成模组 | `baritone-meteor`，实际版本 **26.3-SNAPSHOT**；`depends` 写 `>=26.3-SNAPSHOT` | 用 fabric-loader 0.20.1 的 `VersionPredicateParser` 实测通过（同时验证 `meteor-client 26.3-60`、`minecraft ~26.3`、`fabricloader >=0.19.5`、`java >=25`） |
| Minecraft / Loader / Java | 26.3 Fabric、loader 0.20.1、JDK 25（class 主版本 69） | 编译 `--release 25`；JAR 内 class major 69 已逐类检查 |

JAR 内 11 个条目：`META-INF/MANIFEST.MF`、`fabric.mod.json`、`baritone-zh-cn.mixins.json`、
`assets/baritone-zh-cn/translations.json`、`LICENSE`、6 个 `dev/baritonezhcn/**/*.class`。

## 6. 与已装汉化的共存分析

已核对当前安装的相关模组：

- `wurst-meteor-zh-cn-0.2.06+26.3.jar`：priority 1100。`@Redirect` 只用在 `WDropdown.onCalculateSize` / `WMeteorDropdown` / `WMeteorDropdown$WValue` 的
  `Object.toString()`，以及两个 HUD/附魔的 `getInfoString`；`DefaultSettingsWidgetFactory.create` 用 `@Inject` HEAD/RETURN；有自己的一套 `SettingAccessor` /
  `SettingGroupAccessor`（`zh$...` 方法名）。本补丁不碰这些 Redirect 点；accessor 方法名带 `baritonezh$` 前缀，不冲突；create 上的 `@Inject` 可叠加。
- `meteorx-zh-cn-1.0.0-zh.1+26.3.jar`：priority 1200。`DefaultSettingsWidgetFactory.create` 同样 HEAD/RETURN `@Inject`；下拉框用 `@ModifyArg`；accessor 为 `zh$...`。
  与本补丁的 `create` 注入可叠加；`group()` 上的 `@ModifyArg` 是新增调用点，未被它占用。
- `Meteor-I18n-Support-26.2+build.26.12.3.jar`：`SettingMixin` 在 `Setting.<init>` 里用自身资源翻译 `title`/`description`；本补丁在 `BaritoneSettings` 构造完成时才覆盖，
  时序在它之后。它没有动 `BaritoneSettings` / `DefaultSettingsWidgetFactory` / `BaritonePathManager`。
- 其他（I18nUpdateMod 等）不修改这些类。

本补丁不修改任何原 JAR、不向 `mods/` 或游戏目录写文件、不启动游戏；`build_baritone.py` 只写 `localization/baritone/build/`、`localization/baritone/coverage.json`
和 `dist/baritone-zh-cn-1.0.0-zh.1+26.3.jar`。

## 7. 已做的静态验证（本子代理）

- `build_baritone.py` 干净编译（6 sources → 6 classes，`build/javac.log` 为空）并打包；ZIP `testzip()` CRC 通过、无重复条目、必需条目齐全。
- 每个 class 的 major version = 69（Java 25）；JAR 内 `translations.json` 与源文件逐字节等价；无其他汉化包（`dev/zhcn/wurstmeteor`、`com/meteorx/zhcn`、`com/yalu/addon`）的引用。
- 构建脚本用 `javap -p -s` 校验了全部 mixin 目标成员签名：`BaritoneSettings.<init>()V`、`BaritoneSettings.get()`、`BaritonePathManager.getName()`、
  `DefaultSettingsWidgetFactory.create(GuiTheme,Settings,String)WWidget`、`DefaultSettingsWidgetFactory.group(WVerticalList,SettingGroup,String,List)V`、
  `GuiTheme.section(String,boolean)`、`Setting.title` / `Setting.description` 字段；以及 7 个关键 Baritone 字段存在。
- `javap -v` 人工核对了编译后的 `@Inject`（含 `cancellable=true`）、`@ModifyArg`（index=0、section 目标描述符）、`@Mutable @Accessor` 注解均已正确写入 class。
- Fabric `VersionPredicateParser` 实测 `depends` 全部通过（见上）。
- 196 条英文描述、7 个分组名在已装 Meteor 26.3-60 的 `BaritoneSettings.class` 字节码里全部命中；248 个字段名在已装 Baritone `Settings.class` 里全部命中。
- 译文数据自动校验：248/248 标题含中文且无 camelCase；196/196 原描述有对应中文；49/49 补充说明恰好对应“无原描述”的包装项；239/239 窗口设置标题与说明均有译文。
- `analysis/baritone_versioncheck/BaritoneVersionCheck.java` 是上述 Fabric 版本谓词测试的可复现源码。

**未做**：没有启动 Minecraft / 没有实际打开 GUI 截图。按任务要求，运行时验收由根代理统一进行；本子代理无法对实际渲染结果和第三方模组组合下的运行期行为作最终保证。

## 8. 风险与未覆盖

1. **运行时尚未实机验证**（最大不确定性）。已用编译 + 注解检查 + 目标签名 + 依赖谓词尽量前置排险；若启动即崩，优先查看日志里的 Mixin 注入错误。
2. **第三个 Setting accessor**：本补丁通过 `@Mutable @Accessor` 写 `Setting.title` / `description`（与既有两个汉化模组相同的机制，方法名唯一）。已阅读 Mixin 0.8.7 的
   `MixinApplicatorStandard.mergeMethod`：同名 accessor 指向同一字段会被视为可重叠；本补丁方法名不同，不会覆盖其他模组的 accessor。若未来有模组以不兼容方式写同名字段则可能冲突。
3. **49 条补充说明是超出原英文数据的增补**（原版这些 Setting 的 description 为 null，hover 不显示说明）。它们来自上游 Javadoc/分支行为，可能与 `baritone-meteor` 分支的
   个别行为有偏差；JSON 中独立存于 `supplementalDescriptions`，可一键关闭（删键重构建）退回 190 条原始说明。
4. **`elytra` 等新字段的术语**：如 `elytraTermsAccepted`→同意鞘翅飞行条款，为直译；若用户对术语有偏好，改 `analysis/baritone_make_translations.py` 后重跑即可。
5. **窗口标题变更**：`getName()` 返回“男中音（Baritone）”，会同时改变顶部标签与窗口标题（`PathManagerTab` 唯一消费者）。未发现序列化/路径逻辑使用它；如不希望改变，删除该 Mixin 即可。
6. **搜索行为**：由于 `Setting.title` 替换为中文，过滤框只匹配中文标题与中文说明（`create` 用 `Strings.CI.contains(setting.title, filter)`）；英文原名/原描述不再能搜到。`Setting.name` 未变。
7. **上游版本漂移**：本补丁针对 Meteor 26.3-60 的 `BaritoneSettings`（239 个包装项）与 baritone-meteor 26.3-SNAPSHOT 的 248 个字段。若 Meteor/Baritone 更新增删字段，未识别的新字段保持英文并打印
   “缺少 Baritone 设置标题译文”警告；旧的键不会影响运行。需重新跑 `analysis/baritone_extract.py` 与 translation 生成脚本补译。
8. **Mixin 配置 `required: true`**：若目标版本不匹配，Mixin 会明确报错而不是静默部分生效；`fabric.mod.json` 已用精确 Meteor 版本约束。
9. **`SettingGroup.name` 未修改**：即便 `create()` 中途异常，也不会把中文写进配置；最坏只是该次未完成的窗口分组标题未翻译（异常退出后下次 `create()` 会重设作用域）。
10. **许可**：补丁代码/译文按 LGPL-3.0-only 发布（Baritone 为 LGPL-3.0；描述文本源于其设置说明）。JAR 内含 `LICENSE`；未包含原模组代码或资源。

## 9. 建议的根代理验收步骤

1. 把 `dist/baritone-zh-cn-1.0.0-zh.1+26.3.jar` 复制进实际实例 `mods/`（与现有汉化、`baritone-meteor`、`meteor-client` 并存），启动游戏。
2. 打开 Meteor GUI → **Baritone** 标签；确认顶部标签/窗口标题显示“男中音（Baritone）”。
3. 确认 7 个分组依次显示“复选框 / 小数 / 整数 / 文本 / 颜色 / 方块列表 / 物品列表”，且没有空分组。
4. 抽查：`allowBreak`→允许挖掘（tooltip：允许 Baritone 破坏方块。）、`allowInventory`→允许整理物品栏、`avoidUpdatingFallingBlocks`→避免更新下落方块、
   颜色项→当前路径颜色、`acceptableThrowawayItems`→可丢弃的物品、`elytraAutoJump`→自动起跳（补充 tooltip：在地面时自动寻路到边缘并起跳，以开始鞘翅飞行。）。
5. 关窗/重启后检查 Meteor 配置中的 Baritone 分组键仍是英文 `Checkboxes` 等，且改动过的 Baritone 设置值仍能正常保存/读取；检查日志有无 `baritone-zh-cn` 的 warn/error。
6. 回归其他汉化：打开 Wurstmeteor / MeteorX / 原版设置窗口，确认分组标题与字段未被误翻（尤其其他模块的 “Colors” 分组）。

## 10. 文件清单（源码）

```
localization/baritone/
  LICENSE
  build_baritone.py
  coverage.json
  notes.md
  translations.json
  src/main/java/dev/baritonezhcn/BaritoneZh.java
  src/main/java/dev/baritonezhcn/BaritoneZhCn.java
  src/main/java/dev/baritonezhcn/mixin/BaritoneSettingsMixin.java
  src/main/java/dev/baritonezhcn/mixin/BaritonePathManagerMixin.java
  src/main/java/dev/baritonezhcn/mixin/DefaultSettingsWidgetFactoryMixin.java
  src/main/java/dev/baritonezhcn/mixin/SettingAccessor.java
  src/main/resources/fabric.mod.json
  src/main/resources/baritone-zh-cn.mixins.json
```

`build/` 为可丢弃的编译中间产物（classes、javac.log、javac.args），不属于交付物。
