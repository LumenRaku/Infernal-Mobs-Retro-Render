package lumenraku.imclassicrender.mixin;

import atomicstryker.infernalmobs.client.InfernalMobsClient;
import net.minecraftforge.client.event.RenderGameOverlayEvent;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

/**
 * Infernal Mobs 1.18 draws its boss bar by inserting into the vanilla boss bar list; it has no named overlay to
 * cancel. Skip only that method, so the rest of the class (modifier lookup, air display) keeps running.
 */
@Mixin(InfernalMobsClient.class)
public abstract class InfernalMobsClientMixin {
    @Inject(method = "onPreRenderGameOverlay", at = @At("HEAD"), cancellable = true, remap = false, require = 0)
    private static void imclassicrender$skipOriginalBar(RenderGameOverlayEvent.Pre event, CallbackInfo ci) {
        ci.cancel();
    }
}
