package dev.baritonezhcn;

import com.google.gson.JsonElement;
import com.google.gson.JsonObject;
import com.google.gson.JsonParser;
import dev.baritonezhcn.mixin.SettingAccessor;
import meteordevelopment.meteorclient.settings.Setting;
import meteordevelopment.meteorclient.settings.SettingGroup;
import meteordevelopment.meteorclient.settings.Settings;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.io.InputStream;
import java.io.InputStreamReader;
import java.nio.charset.StandardCharsets;
import java.util.Collections;
import java.util.IdentityHashMap;
import java.util.LinkedHashMap;
import java.util.Map;
import java.util.Set;

/**
 * 仅替换 Meteor 的 Baritone 设置窗口里的可见文字。
 *
 * <p>Setting.name / SettingGroup.name 是 Meteor 配置序列化所用的键，绝不修改：
 * <ul>
 *   <li>Setting.title / Setting.description 只影响显示与搜索，在 BaritoneSettings
 *       构造完成后原地替换为中文；</li>
 *   <li>SettingGroup.name 也是分组序列化键，只在 DefaultSettingsWidgetFactory.create()
 *       期间把传给 theme.section(...) 的显示文本换成中文（@ModifyArg），
 *       连字段本身都不写，因此配置序列化键始终是英文原名。</li>
 * </ul>
 * Baritone 自己的值、defaultValue、onChanged 回调以及 BaritoneAPI 的设置对象都不动。
 */
public final class BaritoneZh {
    private static final String RESOURCE = "/assets/baritone-zh-cn/translations.json";
    private static final String FALLBACK_WINDOW_TITLE = "男中音（Baritone）";
    private static final Logger LOGGER = LoggerFactory.getLogger("baritone-zh-cn");

    private static boolean loaded;
    private static String windowTitle = FALLBACK_WINDOW_TITLE;
    private static Map<String, String> groupLabels = Map.of();
    private static Map<String, String> settingTitles = Map.of();
    private static Map<String, String> settingDescriptions = Map.of();
    private static Map<String, String> supplementalDescriptions = Map.of();

    /** BaritoneSettings 创建出来的那个 Settings 对象；按对象身份识别。 */
    private static final Set<Settings> TRACKED =
        Collections.newSetFromMap(new IdentityHashMap<>());
    private static final Set<Settings> APPLIED =
        Collections.newSetFromMap(new IdentityHashMap<>());
    /**
     * 当前线程是否正在为 Baritone 的设置对象构建控件（仅此期间翻译分组显示文本）。
     * 由 create() HEAD 设置，RETURN 清除；下一次 create() HEAD 也会无条件重设，
     * 因此即使 create() 异常退出也不会污染后续界面或任何序列化数据。
     */
    private static final ThreadLocal<Boolean> IN_BARITONE_CREATE = ThreadLocal.withInitial(() -> false);

    private BaritoneZh() {
    }

    /** 客户端入口点提前读一次 JSON，让资源缺失/损坏能在日志里尽早暴露。 */
    public static synchronized void preload() {
        ensureLoaded();
    }

    /**
     * 在 BaritoneSettings 构造完成（所有包装 Setting 均已创建）后调用。
     * 幂等；不修改任何内部 name、值或序列化数据。
     */
    public static synchronized void apply(Settings settings) {
        if (settings == null) {
            return;
        }
        if (!ensureLoaded()) {
            return;
        }

        TRACKED.add(settings);
        if (!APPLIED.add(settings)) {
            return;
        }

        int total = 0;
        int titleCount = 0;
        int descriptionCount = 0;
        for (SettingGroup group : settings.groups) {
            for (Setting<?> setting : group) {
                total++;
                String title = settingTitles.get(setting.name);
                if (title != null) {
                    if (!title.equals(setting.title)) {
                        ((SettingAccessor) (Object) setting).baritonezh$setTitle(title);
                    }
                    titleCount++;
                } else {
                    LOGGER.warn("缺少 Baritone 设置标题译文：{}", setting.name);
                }

                String description = settingDescriptions.get(setting.name);
                if (description == null) {
                    description = supplementalDescriptions.get(setting.name);
                }
                if (description != null) {
                    ((SettingAccessor) (Object) setting).baritonezh$setDescription(description);
                    descriptionCount++;
                } else {
                    LOGGER.warn("缺少 Baritone 设置说明译文：{}", setting.name);
                }
            }
        }

        LOGGER.info(
            "Baritone 界面汉化已应用：{} 个设置项标题，{} 条说明（共 {} 项，{} 个分组）。",
            titleCount, descriptionCount, total, settings.groups.size()
        );
    }

    /**
     * DefaultSettingsWidgetFactory.create() 的 HEAD：登记本次正在构建 Baritone 设置，
     * 并对构造器钩子未登记过的 Baritone Settings 兜底应用译文（不修改分组字段）。
     */
    public static synchronized void enterSettings(Settings settings) {
        IN_BARITONE_CREATE.set(false);
        if (settings == null) {
            return;
        }
        if (!ensureLoaded()) {
            return;
        }
        if (!TRACKED.contains(settings)) {
            if (!looksLikeBaritoneSettings(settings)) {
                return;
            }
            apply(settings);
        }
        IN_BARITONE_CREATE.set(true);
    }

    /** DefaultSettingsWidgetFactory.create() 的 RETURN：结束本次 Baritone 分组翻译窗口。 */
    public static synchronized void exitSettings(Settings settings) {
        IN_BARITONE_CREATE.set(false);
    }

    /**
     * @ModifyArg 于 DefaultSettingsWidgetFactory.group(...) 内 theme.section(group.name, ...)
     * 的标题参数：只改传给 WSection 的显示文本，SettingGroup.name 不变。
     */
    public static String groupLabel(String name) {
        if (!Boolean.TRUE.equals(IN_BARITONE_CREATE.get())) {
            return name;
        }
        String translated = groupLabels.get(name);
        return translated != null ? translated : name;
    }

    /** 供 BaritonePathManager.getName() 使用：窗口标题 / 标签页标题。 */
    public static synchronized String windowTitle() {
        ensureLoaded();
        return windowTitle;
    }

    /**
     * 兜底识别：Meteor 的 BaritoneSettings 固定创建 "Checkboxes" 分组并含 allowBreak。
     * 仅在构造器钩子没有登记该 Settings 对象时使用。
     */
    private static boolean looksLikeBaritoneSettings(Settings settings) {
        for (SettingGroup group : settings.groups) {
            if (!"Checkboxes".equals(group.name)) {
                continue;
            }
            for (Setting<?> setting : group) {
                if ("allowBreak".equals(setting.name)) {
                    return true;
                }
            }
        }
        return false;
    }

    private static boolean ensureLoaded() {
        if (loaded) {
            return true;
        }
        try (InputStream stream = BaritoneZh.class.getResourceAsStream(RESOURCE)) {
            if (stream == null) {
                throw new IllegalStateException("缺少汉化资源：" + RESOURCE);
            }
            JsonObject root = JsonParser.parseReader(
                new InputStreamReader(stream, StandardCharsets.UTF_8)
            ).getAsJsonObject();

            JsonElement titleElement = root.get("windowTitle");
            if (titleElement != null && !titleElement.getAsString().isBlank()) {
                windowTitle = titleElement.getAsString();
            }
            groupLabels = readFlat(root, "groups");
            settingTitles = readFlat(root, "settingTitles");
            settingDescriptions = readFlat(root, "settingDescriptions");
            supplementalDescriptions = readFlat(root, "supplementalDescriptions");

            if (groupLabels.isEmpty() || settingTitles.isEmpty()) {
                throw new IllegalStateException("汉化资源内容为空：" + RESOURCE);
            }

            loaded = true;
            LOGGER.info(
                "已载入 Baritone 汉化数据：{} 个标题，{} 条原始说明，{} 条补充说明，{} 个分组。",
                settingTitles.size(), settingDescriptions.size(),
                supplementalDescriptions.size(), groupLabels.size()
            );
            return true;
        } catch (Exception e) {
            // 数据损坏时保留英文界面，而不是让游戏崩溃。
            LOGGER.error("无法载入 Baritone 汉化数据，本次保持英文显示", e);
            return false;
        }
    }

    private static Map<String, String> readFlat(JsonObject root, String key) {
        Map<String, String> result = new LinkedHashMap<>();
        JsonElement element = root.get(key);
        if (element == null || !element.isJsonObject()) {
            return result;
        }
        for (Map.Entry<String, JsonElement> entry : element.getAsJsonObject().entrySet()) {
            result.put(entry.getKey(), entry.getValue().getAsString());
        }
        return result;
    }
}
