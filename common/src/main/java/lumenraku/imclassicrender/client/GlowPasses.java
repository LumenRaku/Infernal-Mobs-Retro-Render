package lumenraku.imclassicrender.client;

/**
 * Chooses and runs the glow particle passes for one frame. The plain base pass always draws; how the glow is added
 * depends on what the active shader pack supports.
 */
public final class GlowPasses {
    /** Overlay passes fainter than this are skipped. */
    public static final float MIN_ALPHA = 0.004F;

    private GlowPasses() {}

    /**
     * @param strength      shader glow strength, 0 when it is off
     * @param fallbackAlpha opacity of the emissive overlay used when the pack does not light the particles; 0 for none
     */
    public static void render(boolean shaderPackInUse, String packName, double strength, float fallbackAlpha,
                              ShaderTagger tagger, PassDrawer drawer) {
        boolean glowing = shaderPackInUse && strength >= MIN_ALPHA
                ? drawLit(packName, strength, tagger, drawer) : drawPlain(drawer);
        if (shaderPackInUse && !glowing && fallbackAlpha >= MIN_ALPHA && !ShaderSourcePatch.noFallback(packName)) {
            drawer.drawEmissive(fallbackAlpha);
        }
    }

    /** Draws the particles; returns whether the shader pack lights them. */
    private static boolean drawLit(String packName, double strength, ShaderTagger tagger, PassDrawer drawer) {
        int ownId = ShaderSourcePatch.entityId(packName, strength);
        if (ownId >= 0) {
            return tagger.withEntityId(ownId, drawer::drawBase);
        }
        if (GlowMix.supports(tagger.entityId("minecraft", "entity_flame"),
                tagger.entityId("minecraft", "experience_orb"))) {
            return GlowMix.of(strength).draw(tagger, drawer);
        }
        return drawPlain(drawer);
    }

    private static boolean drawPlain(PassDrawer drawer) {
        drawer.drawBase();
        return false;
    }
}
