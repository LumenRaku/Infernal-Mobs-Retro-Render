package lumenraku.imclassicrender.client;

import atomicstryker.infernalmobs.common.SidedCache;
import net.minecraft.client.Minecraft;
import net.minecraft.client.multiplayer.ClientLevel;
import net.minecraft.client.renderer.culling.Frustum;
import net.minecraft.util.RandomSource;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.boss.enderdragon.EnderDragon;
import net.minecraft.world.phys.Vec3;
import net.neoforged.neoforge.client.event.ExtractLevelRenderStateEvent;

/**
 * 1.12.2 RendererBossGlow, ported: one rainbow particle per visible infernal mob every 10 ms ({@link GlowSpawner}),
 * spawned into {@link GlowParticleSystem} so it can glow under shader packs.
 */
public final class ClassicGlowParticles {
    private ClassicGlowParticles() {}

    public static void onExtract(ExtractLevelRenderStateEvent event) {
        if (IrisCompat.isRenderingShadowPass()) {
            return;
        }
        if (!GlowParticleSystem.PARTICLES.spawnFrameDue(System.currentTimeMillis())) {
            return;
        }

        Minecraft mc = Minecraft.getInstance();
        ClientLevel level = mc.level;
        // Vanilla queues new particles until the next tick; we draw immediately, so do not spawn while paused.
        if (level == null || mc.player == null || mc.isPaused()) {
            return;
        }
        int status = mc.options.particles().get().ordinal();
        if (status == 2) {
            return;
        }

        Vec3 cam = event.getCamera().position();
        Frustum frustum = event.getFrustum();
        RandomSource rand = level.getRandom();

        for (LivingEntity ent : SidedCache.getInfernalMobs(level).keySet()) {
            if (ent.level() != level || !ent.isAlive()
                    || !ent.shouldRenderAtSqrDistance(ent.position().distanceToSqr(cam))
                    || !(ent instanceof EnderDragon || frustum.isVisible(ent.getBoundingBox()))) {
                continue;
            }
            GlowParticle p = GlowSpawner.spawn(ent.getX(), ent.getY(), ent.getZ(), ent.getBbWidth(),
                    ent.getBbHeight(), cam.x, cam.y, cam.z, status, rand::nextDouble);
            if (p != null) {
                GlowParticleSystem.PARTICLES.add(p);
            }
        }
    }
}
