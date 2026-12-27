package dev.baritonezhcn;

import net.fabricmc.api.ClientModInitializer;

/** Fabric 客户端入口；真正的文字替换由 BaritoneSettings 构造器末尾的 Mixin 触发。 */
public final class BaritoneZhCn implements ClientModInitializer {
    @Override
    public void onInitializeClient() {
        BaritoneZh.preload();
    }
}
