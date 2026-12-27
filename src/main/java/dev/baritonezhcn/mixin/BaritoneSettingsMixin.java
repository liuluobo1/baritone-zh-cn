package dev.baritonezhcn.mixin;

import dev.baritonezhcn.BaritoneZh;
import meteordevelopment.meteorclient.pathing.BaritoneSettings;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

/**
 * BaritoneSettings.<init>() 末尾（createWrappers() 已全部执行完）接管显示文字。
 * 这里只改 Meteor 包装 Setting 的 title/description，不触碰 baritone.api.Settings。
 */
@Mixin(BaritoneSettings.class)
public abstract class BaritoneSettingsMixin {
    @Inject(method = "<init>", at = @At("RETURN"))
    private void baritonezh$applyTranslations(CallbackInfo ci) {
        BaritoneZh.apply(((BaritoneSettings) (Object) this).get());
    }
}
