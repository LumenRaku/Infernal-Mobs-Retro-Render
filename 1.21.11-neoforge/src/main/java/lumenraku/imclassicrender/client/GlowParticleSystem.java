package lumenraku.imclassicrender.client;

import com.mojang.blaze3d.vertex.ByteBufferBuilder;
import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.VertexConsumer;
import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.LightTexture;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.rendertype.RenderType;
import net.minecraft.client.renderer.rendertype.RenderTypes;
import net.minecraft.client.renderer.state.CameraRenderState;
import net.minecraft.client.renderer.texture.MissingTextureAtlasSprite;
import net.minecraft.client.renderer.texture.OverlayTexture;
import net.minecraft.client.renderer.texture.TextureAtlas;
import net.minecraft.client.renderer.texture.TextureAtlasSprite;
import net.minecraft.resources.Identifier;
import net.minecraft.world.phys.Vec3;
import lumenraku.imclassicrender.ImClassicRender;
import net.neoforged.neoforge.client.event.ClientPlayerNetworkEvent;
import net.neoforged.neoforge.client.event.ClientTickEvent;
import net.neoforged.neoforge.client.event.RenderLevelStageEvent;
import org.joml.Matrix4f;
import org.joml.Quaternionf;

/**
 * Draws our own spell-particle look-alikes. Under a shader pack {@link GlowPasses} picks how they glow; without
 * shaders they are simply full-bright.
 */
public final class GlowParticleSystem {
    public static final GlowParticles PARTICLES = new GlowParticles();
    /** Vanilla particles/entity_effect.json order: effect_7 first, effect_0 last. */
    private static final Identifier[] FRAMES = new Identifier[8];
    /** Grows on demand; sized for the 2048-particle pool (4 vertices each) with room to spare. */
    private static final ByteBufferBuilder BUFFER = new ByteBufferBuilder(786432);
    private static boolean spritesChecked;

    static {
        for (int i = 0; i < FRAMES.length; i++) {
            // The particle atlas uses prefix "" (atlases/particles.json), so ids match particles/entity_effect.json.
            FRAMES[i] = Identifier.withDefaultNamespace("effect_" + (7 - i));
        }
    }

    private GlowParticleSystem() {}

    public static void onClientTick(ClientTickEvent.Post event) {
        Minecraft mc = Minecraft.getInstance();
        PARTICLES.tick(mc.level, mc.isPaused());
    }

    public static void onLoggingOut(ClientPlayerNetworkEvent.LoggingOut event) {
        PARTICLES.clear();
    }

    public static void onRenderStage(RenderLevelStageEvent.AfterEntities event) {
        // Draw before translucent terrain: water/stained glass would otherwise fill the depth buffer first and
        // hide every particle behind it (e.g. an infernal mob under water seen from above the surface).
        if (PARTICLES.isEmpty()) {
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
            if (!spritesChecked && s.contents().name().equals(MissingTextureAtlasSprite.getLocation())) {
                ImClassicRender.LOGGER.warn("Particle sprite {} is missing from the particle atlas", FRAMES[i]);
            }
        }
        spritesChecked = true;

        CameraRenderState camera = event.getLevelRenderState().cameraRenderState;
        Vec3 cam = camera.pos;
        // Since 1.21 the camera rotation is turned half way round; QuadBuilder expects the older one. Without this the
        // quads show their dark back face.
        Quaternionf rot = new Quaternionf(camera.orientation).rotateY((float) Math.PI);
        float partialTick = mc.getDeltaTracker().getGameTimeDeltaPartialTick(false);
        PoseStack.Pose pose = event.getPoseStack().last();
        Matrix4f matrix = pose.pose();

        PassDrawer drawer = new PassDrawer() {
            @Override
            public void drawBase() {
                drawPass(RenderTypes.entityTranslucent(TextureAtlas.LOCATION_PARTICLES), 1.0F, 1.0F);
            }

            @Override
            public void drawBlend(float alpha, float tint) {
                drawPass(RenderTypes.entityTranslucent(TextureAtlas.LOCATION_PARTICLES), alpha, tint);
            }

            @Override
            public void drawEmissive(float alpha) {
                drawPass(RenderTypes.entityTranslucentEmissive(TextureAtlas.LOCATION_PARTICLES), alpha, 1.0F);
            }

            private void drawPass(RenderType type, float alpha, float tint) {
                MultiBufferSource.BufferSource buffers = MultiBufferSource.immediate(BUFFER);
                VertexConsumer consumer = buffers.getBuffer(type);
                QuadBuilder.build(PARTICLES.pool(), partialTick, cam.x, cam.y, cam.z, rot.x(), rot.y(), rot.z(),
                        rot.w(), frameUv, alpha, (x, y, z, r, g, b, a, u, v) -> consumer.addVertex(matrix, x, y, z)
                                .setColor(r * tint, g * tint, b * tint, a)
                                .setUv(u, v)
                                .setOverlay(OverlayTexture.NO_OVERLAY)
                                .setLight(LightTexture.FULL_BRIGHT)
                                .setNormal(pose, 0.0F, 1.0F, 0.0F));
                buffers.endBatch();
            }
        };
        GlowPasses.render(IrisCompat.isShaderPackInUse(), IrisCompat.packName(), ClientConfig.strength(),
                ClientConfig.fallbackAlpha(), ShaderTagger.IRIS, drawer);
    }
}
