# Baritone 汉化

Meteor 中 Baritone（男中音）设置窗口的独立简体中文显示补丁，适用于 **Minecraft 26.3 · Fabric · Meteor Client 26.3-60 · baritone-meteor 26.3-SNAPSHOT**。

原模组保持原样，只需额外放入这一个汉化 JAR。

![Baritone 设置窗口中文界面](docs/screenshots/05-baritone.png)

## 下载与安装

从 [Releases](https://github.com/liuluobo1/baritone-zh-cn/releases) 下载 `baritone-zh-cn-1.0.0-zh.1+26.3.jar`，放入：

```text
<游戏目录>/versions/26.3-Fabric/mods/
```

需要 `baritone-meteor-26.3.jar`、`meteor-client-26.3-60.jar`、Fabric API、Fabric Loader 0.19.5+、Java 25。客户端模组，服务器不需要安装。

### 中文字形

Meteor 默认字体不含中文字形。本补丁沿用实例里由 Meteor I18n Support 提供的 `WenQuanWeiMiHei` 字体，不重复打包字体文件。

## 汉化范围

| 内容 | 数量 |
| --- | ---: |
| 窗口内 Meteor 包装设置项标题 | 239 / 239 |
| 窗口内 Meteor 包装设置项说明 | 239 / 239（190 条译自 Meteor 原英文 + 49 条补充说明） |
| 分组 | 7 / 7：`复选框`、`小数`、`整数`、`文本`、`颜色`、`方块列表`、`物品列表` |
| 窗口 / 标签标题 | `男中音（Baritone）` |
| `baritone.api.Settings` 全字段标题 | 248 / 248（Meteor 不渲染的 9 个字段也准备了标题） |
| Meteor `loadDescriptions()` 原说明 | 196 / 196 已翻译（`toastTimer` 是未在设置中使用的遗留项） |

说明：

- 49 条补充说明仅针对 Meteor `loadDescriptions()` 本来没有描述、但实际会显示的字段，来源为 Baritone 上游 `Settings.java` Javadoc/行为；单独保存在译文 JSON 的 `supplementalDescriptions`，删除后会退回 190 条原始英文说明的翻译。
- 设置内部 `name`、值、回调和配置键都不变；分组只在 GUI 显示层替换，`SettingGroup.name` 保持英文。
- 没有改 Baritone 的路径计算、寻路或任何功能逻辑。

## 实现方式

- `BaritoneSettings.<init>` RETURN：替换 Meteor 包装 `Setting` 的 `title`/`description`。
- `DefaultSettingsWidgetFactory.create` HEAD/RETURN 维护一个私有作用域标记，`group()` 用 `@ModifyArg` 替换 `theme.section(...)` 的分组显示文字；`SettingGroup.name` 从不写入。
- `BaritonePathManager.getName()` 只改窗口/标签标题。
- 无 `@Redirect`；`Setting` accessor 方法名唯一，与 Wurstmeteor、NanoFutureAddon、MeteorX、Orbiter、TrouserStreak 的汉化共存通过联测。

## 从源码构建

需要 Python 3.10+、JDK 25，以及装好 `baritone-meteor` / Meteor Client 的 Minecraft 26.3 Fabric 实例。

```powershell
$env:MC_GAME_DIR = 'C:\Path\to\.minecraft'
$env:JAVA_HOME = 'C:\Path\to\jdk-25'

python build.py
```

译文源在 `src/main/resources/assets/baritone-zh-cn/translations.json`（改完直接运行 `python build.py`）。输出 `dist/baritone-zh-cn-1.0.0-zh.1+26.3.jar`，并把 `LICENSE` 一并打进 JAR。覆盖与来源记录见 `coverage.json` 与 [docs/source-notes.md](docs/source-notes.md)。

## 验收记录

本发布 JAR 在完整 mods 环境（37 个既有模组 + 5 个汉化 + 2 个原拓展）中通过 31 条游戏内断言，0 条失败；`Path Manager` 显示为 `男中音（Baritone）`，日志记录“Baritone 界面汉化已应用：239 个设置项标题，239 条说明（共 239 项，7 个分组）”，`05-baritone.png` 为真实游戏帧缓冲截图。完整日志：[docs/selftest.log](docs/selftest.log)。

## 许可与来源

- 上游 [Baritone](https://github.com/cabaletta/baritone) 与 `baritone-meteor` 采用 **LGPL-3.0**；许可全文见根目录 [LICENSE](LICENSE) 与 [LICENSES/Baritone-LGPL-3.0.txt](LICENSES/Baritone-LGPL-3.0.txt)。
- 本汉化仓库按 **LGPL-3.0-only** 发布；原模组不包含在本仓库中，独立汉化的源码随仓库提供。原项目权利归 leijurv、Brady 等上游作者；本项目不代表其认可或参与。

见 [THIRD_PARTY_NOTICES.md](THIRD_PARTY_NOTICES.md)。
