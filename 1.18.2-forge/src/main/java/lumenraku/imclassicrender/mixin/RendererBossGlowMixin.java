package lumenraku.imclassicrender.mixin;

import atomicstryker.infernalmobs.client.RendererBossGlow;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

/** Skips Infernal Mobs 1.18's single-colour vanilla particles; the classic rainbow ones replace them. */
@Mixin(RendererBossGlow.class)
public abstract class RendererBossGlowMixin {
    @Inject(method = "renderBossGlow", at = @At("HEAD"), cancellable = true, remap = false, require = 0)
    private static void imclassicrender$skipOriginalGlow(CallbackInfo ci) {
        ci.cancel();
    }
}
