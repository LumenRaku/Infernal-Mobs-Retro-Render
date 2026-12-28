package lumenraku.imclassicrender.client;

import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.Tesselator;
import com.mojang.blaze3d.vertex.VertexConsumer;
import net.minecraft.client.Camera;
import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.LightTexture;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.RenderType;
import net.minecraft.client.renderer.texture.MissingTextureAtlasSprite;
import net.minecraft.client.renderer.texture.OverlayTexture;
import net.minecraft.client.renderer.texture.TextureAtlas;
import net.minecraft.client.renderer.texture.TextureAtlasSprite;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.phys.Vec3;
import com.mojang.math.Matrix3f;
import com.mojang.math.Matrix4f;
import com.mojang.math.Quaternion;
import lumenraku.imclassicrender.ImClassicRender;
import net.minecraftforge.client.event.ClientPlayerNetworkEvent;
import net.minecraftforge.client.event.RenderLevelStageEvent;
import net.minecraftforge.event.TickEvent;

/**
 * Draws our own spell-particle look-alikes. Under a shader pack {@link GlowPasses} picks how they glow; without
 * shaders they are simply full-bright.
 * 1.18.2 differences: drawn at AFTER_CUTOUT_BLOCKS, sprites are particle/effect_N, and the fallback glow uses
 * {@link GlowRenderTypes#EMISSIVE} because entityTranslucentEmissive does not exist yet.
 */
public final class GlowParticleSystem {
    public static final GlowParticles PARTICLES = new GlowParticles();
    /** Vanilla particles/entity_effect.json order: effect_7 first, effect_0 last. */
    private static final ResourceLocation[] FRAMES = new ResourceLocation[8];
    private static boolean spritesChecked;

    static {
        for (int i = 0; i < FRAMES.length; i++) {
            // Before 1.19.3 ParticleEngine stitches particle textures as "particle/<path>".
            FRAMES[i] = new ResourceLocation("minecraft", "particle/effect_" + (7 - i));
        }
    }

    private GlowParticleSystem() {}

    public static void onClientTick(TickEvent.ClientTickEvent event) {
        if (event.phase != TickEvent.Phase.END) {
            return;
        }
        Minecraft mc = Minecraft.getInstance();
        PARTICLES.tick(mc.level, mc.isPaused());
    }

    public static void onLoggingOut(ClientPlayerNetworkEvent.LoggedOutEvent event) {
        PARTICLES.clear();
    }

    public static void onRenderStage(RenderLevelStageEvent event) {
        // Draw before translucent terrain: water/stained glass would otherwise fill the depth buffer first and
        // hide every particle behind it. 1.18.2 has no AFTER_BLOCK_ENTITIES; this is the last stage before it.
        if (event.getStage() != RenderLevelStageEvent.Stage.AFTER_CUTOUT_BLOCKS || PARTICLES.isEmpty()) {
            return;
        }
        // Oculus re-runs terrain stages while building the shadow map, with the shadow camera; skip it.
        if (IrisCompat.isRenderingShadowPass()) {
            return;
        }
        Minecraft mc = Minecraft.getInstance();
        // The particle atlas belongs to ParticleEngine, not ModelManager, so Minecraft.getTextureAtlas()
        // cannot find it (NPE in AtlasSet). Fetch it from the TextureManager instead.
        if (!(mc.getTextureManager().getTexture(TextureAtlas.LOCATION_PARTICLES) instanceof TextureAtlas atlas)) {
            return;
        }
        float[][] frameUv = new float[FRAMES.length][];
        for (int i = 0; i < FRAMES.length; i++) {
            TextureAtlasSprite s = atlas.getSprite(FRAMES[i]);
            frameUv[i] = new float[] {s.getU0(), s.getU1(), s.getV0(), s.getV1()};
            if (!spritesChecked && s.getName().equals(MissingTextureAtlasSprite.getLocation())) {
                ImClassicRender.LOGGER.warn("Particle sprite {} is missing from the particle atlas", FRAMES[i]);
            }
        }
        spritesChecked = true;

        Camera camera = event.getCamera();
        Vec3 cam = camera.getPosition();
        Quaternion rot = camera.rotation();
        float partialTick = event.getPartialTick();
        PoseStack.Pose pose = event.getPoseStack().last();
        Matrix4f matrix = pose.pose();
        Matrix3f normal = pose.normal();

        PassDrawer drawer = new PassDrawer() {
            @Override
            public void drawBase() {
                drawPass(RenderType.entityTranslucent(TextureAtlas.LOCATION_PARTICLES), 1.0F, 1.0F);
            }

            @Override
            public void drawBlend(float alpha, float tint) {
                drawPass(RenderType.entityTranslucent(TextureAtlas.LOCATION_PARTICLES), alpha, tint);
            }

            @Override
            public void drawEmissive(float alpha) {
                drawPass(GlowRenderTypes.EMISSIVE, alpha, 1.0F);
            }

            private void drawPass(RenderType type, float alpha, float tint) {
                MultiBufferSource.BufferSource buffers =
                        MultiBufferSource.immediate(Tesselator.getInstance().getBuilder());
                VertexConsumer consumer = buffers.getBuffer(type);
                QuadBuilder.build(PARTICLES.pool(), partialTick, cam.x, cam.y, cam.z, rot.i(), rot.j(), rot.k(),
                        rot.r(), frameUv, alpha, (x, y, z, r, g, b, a, u, v) -> consumer.vertex(matrix, x, y, z)
                                .color(r * tint, g * tint, b * tint, a)
                                .uv(u, v)
                                .overlayCoords(OverlayTexture.NO_OVERLAY)
                                .uv2(LightTexture.FULL_BRIGHT)
                                .normal(normal, 0.0F, 1.0F, 0.0F)
                                .endVertex());
                buffers.endBatch();
            }
        };
        GlowPasses.render(IrisCompat.isShaderPackInUse(), IrisCompat.packName(), ClientConfig.strength(),
                ClientConfig.fallbackAlpha(), ShaderTagger.IRIS, drawer);
    }
}
