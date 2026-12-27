package dev.baritonezhcn.mixin;

import meteordevelopment.meteorclient.settings.Setting;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Mutable;
import org.spongepowered.asm.mixin.gen.Accessor;

/** 仅用于把 Meteor 包装 Setting 的显示字段换成中文；name（配置键）不动。 */
@Mixin(Setting.class)
public interface SettingAccessor {
    @Mutable
    @Accessor("title")
    void baritonezh$setTitle(String value);

    @Mutable
    @Accessor("description")
    void baritonezh$setDescription(String value);
}
