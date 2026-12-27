package dev.baritonezhcn.mixin;

import dev.baritonezhcn.BaritoneZh;
import meteordevelopment.meteorclient.pathing.BaritonePathManager;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

/**
 * 路径管理器的 getName() 只被 PathManagerTab 用来创建标签页和窗口标题
 * （PathManagerTab 构造器 super(PathManagers.get().getName())；窗口标题取 tab.name）。
 * 改成中文只影响这一个界面标题，不参与任何路径逻辑或配置键。
 */
@Mixin(BaritonePathManager.class)
public abstract class BaritonePathManagerMixin {
    @Inject(method = "getName", at = @At("HEAD"), cancellable = true)
    private void baritonezh$windowTitle(CallbackInfoReturnable<String> cir) {
        cir.setReturnValue(BaritoneZh.windowTitle());
    }
}
