package lumenraku.imclassicrender.client;

/**
 * Chooses and runs the glow particle passes for one frame. The base pass always draws; with a shader pack it is
 * tagged as a vanilla glowing entity (ShaderGlow) so the pack lights it, which replaces the emissive overlay. When
 * tagging is unavailable or fails, the overlay supplies the glow as before. Without shaders all of this looks the same.
 */
public final class GlowPasses {
    /** Overlay passes fainter than this are skipped. */
    public static final float MIN_ALPHA = 0.004F;

    private GlowPasses() {}

    public static void render(boolean shaderPackInUse, ShaderGlow.Mode mode, boolean glowEnabled, float glowAlpha,
                              ShaderTagger tagger, PassDrawer drawer) {
        String borrowed = mode.entityPath();
        int packId = shaderPackInUse && borrowed != null ? tagger.entityId("minecraft", borrowed) : -1;
        ShaderGlow.Plan plan = ShaderGlow.plan(shaderPackInUse, packId, glowEnabled);
        boolean overlay = plan.overlay();
        if (plan.baseEntityId() >= 0) {
            if (!tagger.withEntityId(plan.baseEntityId(), drawer::drawBase)) {
                overlay = glowEnabled; // tagging failed this frame: keep the old glow
            }
        } else {
            drawer.drawBase();
        }
        if (overlay && glowAlpha >= MIN_ALPHA) {
            drawer.drawEmissive(glowAlpha);
        }
    }
}
