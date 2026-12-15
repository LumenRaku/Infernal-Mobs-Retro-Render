package lumenraku.imclassicrender.client;

import com.mojang.blaze3d.vertex.DefaultVertexFormat;
import com.mojang.blaze3d.vertex.VertexFormat;
import net.minecraft.client.renderer.RenderType;
import net.minecraft.client.renderer.texture.TextureAtlas;

/**
 * 1.18.2 has no RenderType.entityTranslucentEmissive (added in 1.19). RenderType.eyes is additive (ONE, ONE), so
 * without shaders it would brighten every particle and ignore the glow strength. This type copies what 1.20.1's
 * entityTranslucentEmissive does - translucent blending, no cull, colour-only depth writes, no lightmap - but keeps
 * the eyes shader, which Oculus routes to gbuffers_spidereyes like the 1.20.1 type.
 */
final class GlowRenderTypes extends RenderType {
    static final RenderType EMISSIVE = create("imclassicrender_glow_emissive", DefaultVertexFormat.NEW_ENTITY,
            VertexFormat.Mode.QUADS, 256, false, true,
            CompositeState.builder()
                    .setShaderState(RENDERTYPE_EYES_SHADER)
                    .setTextureState(new TextureStateShard(TextureAtlas.LOCATION_PARTICLES, false, false))
                    .setTransparencyState(TRANSLUCENT_TRANSPARENCY)
                    .setCullState(NO_CULL)
                    .setWriteMaskState(COLOR_WRITE)
                    .setOverlayState(OVERLAY)
                    .createCompositeState(false));

    private GlowRenderTypes(String name, VertexFormat format, VertexFormat.Mode mode, int size, boolean crumbling,
                            boolean sort, Runnable setup, Runnable clear) {
        super(name, format, mode, size, crumbling, sort, setup, clear);
    }
}
