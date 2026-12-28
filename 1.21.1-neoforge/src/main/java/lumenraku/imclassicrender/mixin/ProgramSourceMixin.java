package lumenraku.imclassicrender.mixin;

import java.util.Optional;
import lumenraku.imclassicrender.client.IrisCompat;
import lumenraku.imclassicrender.client.ShaderSourcePatch;
import org.slf4j.LoggerFactory;
import org.spongepowered.asm.mixin.Final;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Pseudo;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

/** Hands the shader loader our copy of the few programs that need the particle glow. Pack files are never changed. */
@Pseudo
@Mixin(targets = "net.irisshaders.iris.shaderpack.programs.ProgramSource", remap = false)
public abstract class ProgramSourceMixin {
    @Shadow(remap = false) @Final private String name;

    @Inject(method = "getFragmentSource", at = @At("RETURN"), cancellable = true, remap = false, require = 0)
    private void imclassicrender$addParticleGlow(CallbackInfoReturnable<Optional<String>> cir) {
        Optional<String> source = cir.getReturnValue();
        if (source == null || source.isEmpty()) {
            return;
        }
        String pack = IrisCompat.packName();
        String patched = ShaderSourcePatch.apply(pack, name, source.get());
        if (!patched.equals(source.get())) {
            LoggerFactory.getLogger("imclassicrender").debug("Particle glow added to {} of {}", name, pack);
            cir.setReturnValue(Optional.of(patched));
        }
    }
}
