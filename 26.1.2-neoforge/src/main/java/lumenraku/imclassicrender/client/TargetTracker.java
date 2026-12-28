package lumenraku.imclassicrender.client;

import atomicstryker.infernalmobs.common.InfernalMobsCore;
import atomicstryker.infernalmobs.common.network.HealthPacket;
import atomicstryker.infernalmobs.common.network.MobModsPacket;
import net.minecraft.client.Minecraft;
import net.minecraft.client.multiplayer.ClientPacketListener;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.entity.monster.Enemy;
import net.minecraft.world.entity.projectile.ProjectileUtil;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.EntityHitResult;
import net.minecraft.world.phys.HitResult;
import net.minecraft.world.phys.Vec3;
import net.neoforged.neoforge.client.network.ClientPacketDistributor;

/** Finds the entity under the crosshair and connects {@link TargetLogic} to Infernal Mobs' data and packets. */
public final class TargetTracker {
    public static final double REACH = 32.0D;

    private static final TargetLogic<LivingEntity> LOGIC = new TargetLogic<>(new TargetLogic.World<>() {
        @Override
        public boolean isInfernal(LivingEntity e) {
            return InfernalMobsCore.getMobModifiers(e) != null;
        }

        @Override
        public boolean isQueryable(LivingEntity e) {
            // Only mobs can be infernal, so only they are worth asking the server about.
            return e instanceof Mob || e instanceof Enemy;
        }

        @Override
        public boolean isValid(LivingEntity e) {
            return !e.isRemoved() && e.isAlive();
        }

        @Override
        public void requestMods(LivingEntity e) {
            send(new MobModsPacket(playerName(), e.getId(), (byte) 0));
        }

        @Override
        public void requestHealth(LivingEntity e) {
            send(new HealthPacket(playerName(), e.getId(), 0f, 0f));
        }
    });

    private TargetTracker() {}

    /** @return the target to draw (its modifiers are known client-side), or null */
    public static LivingEntity update(float partialTick) {
        Minecraft mc = Minecraft.getInstance();
        if (mc.player == null || mc.level == null) {
            return null;
        }
        return LOGIC.update(crosshairTarget(mc, partialTick), System.currentTimeMillis());
    }

    private static LivingEntity crosshairTarget(Minecraft mc, float partialTick) {
        Entity cam = mc.getCameraEntity();
        if (cam == null) {
            return null;
        }
        Vec3 eye = cam.getEyePosition(partialTick);
        double dist = REACH;
        HitResult block = cam.pick(REACH, partialTick, false);
        if (block.getType() != HitResult.Type.MISS) {
            dist = eye.distanceTo(block.getLocation());
        }
        Vec3 reach = cam.getViewVector(1.0F).scale(dist);
        AABB box = cam.getBoundingBox().expandTowards(reach).inflate(1.0D);
        EntityHitResult hit = ProjectileUtil.getEntityHitResult(
                cam, eye, eye.add(reach), box, e -> !e.isSpectator() && e.isPickable(), dist * dist);
        return hit != null && hit.getEntity() instanceof LivingEntity living ? living : null;
    }

    /** Sends only if the server knows the payload: on a server without Infernal Mobs it would disconnect us. */
    private static void send(CustomPacketPayload payload) {
        ClientPacketListener connection = Minecraft.getInstance().getConnection();
        if (connection != null && connection.hasChannel(payload)) {
            ClientPacketDistributor.sendToServer(payload);
        }
    }

    private static String playerName() {
        return Minecraft.getInstance().player.getName().getString();
    }
}
