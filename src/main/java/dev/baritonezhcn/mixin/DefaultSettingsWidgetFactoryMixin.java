package dev.baritonezhcn.mixin;

import dev.baritonezhcn.BaritoneZh;
import meteordevelopment.meteorclient.gui.DefaultSettingsWidgetFactory;
import meteordevelopment.meteorclient.gui.GuiTheme;
import meteordevelopment.meteorclient.gui.widgets.WWidget;
import meteordevelopment.meteorclient.settings.Settings;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.ModifyArg;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

/**
 * 只在 Meteor 构建 Baritone 设置控件期间翻译显示文本，且不写 SettingGroup.name：
 * group(...) 把分组标题传给 theme.section(...) 时用 @ModifyArg 替换参数，
 * 序列化键永远是英文原名。create() 的 HEAD/RETURN 只负责设置/清除本次翻译作用域。
 * 不占用任何 @Redirect 调用点，可与 Wurstmeteor / MeteorX 等已有汉化补丁同时存在。
 */
@Mixin(DefaultSettingsWidgetFactory.class)
public abstract class DefaultSettingsWidgetFactoryMixin {
    @Inject(method = "create", at = @At("HEAD"))
    private void baritonezh$enterSettings(GuiTheme theme, Settings settings, String filter,
                                          CallbackInfoReturnable<WWidget> cir) {
        BaritoneZh.enterSettings(settings);
    }

    @Inject(method = "create", at = @At("RETURN"))
    private void baritonezh$exitSettings(GuiTheme theme, Settings settings, String filter,
                                         CallbackInfoReturnable<WWidget> cir) {
        BaritoneZh.exitSettings(settings);
    }

    @ModifyArg(
        method = "group",
        at = @At(
            value = "INVOKE",
            target = "Lmeteordevelopment/meteorclient/gui/GuiTheme;section(Ljava/lang/String;Z)Lmeteordevelopment/meteorclient/gui/widgets/containers/WSection;"
        ),
        index = 0
    )
    private String baritonezh$groupLabel(String name) {
        return BaritoneZh.groupLabel(name);
    }
}
