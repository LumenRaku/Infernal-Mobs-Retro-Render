package lumenraku.imclassicrender.client;

/**
 * In-between glow strengths for Complementary, whose code is never changed: the particles are drawn as one
 * borrowed entity and then blended with a second one. 0% = no glow, 50% = entity flame, 200% = experience orb.
 *
 * @param baseId  entity id of the first, opaque pass; 0 for none
 * @param blendId entity id of the second pass
 * @param alpha   opacity of the second pass; 0 skips it
 * @param tint    colour multiplier of the second pass
 */
public record GlowMix(int baseId, int blendId, float alpha, float tint) {
    /** Ids Complementary and Euphoria Patches give these entities. */
    static final int FLAME = 50088;
    static final int ORB = 50072;
    static final double FLAME_AT = 0.5;
    static final double ORB_AT = 2.0;
    /** The loader discards pixels below alpha 0.1, so weaker blends keep this alpha and darken the colour instead. */
    static final float MIN_ALPHA = 0.12F;

    /** True when the active pack maps both entities the way Complementary does. */
    public static boolean supports(int flameId, int orbId) {
        return flameId == FLAME && orbId == ORB;
    }

    public static GlowMix of(double strength) {
        double s = Math.max(0.0, Math.min(ORB_AT, strength));
        if (s <= FLAME_AT) {
            float weight = (float) (s / FLAME_AT);
            return new GlowMix(0, FLAME, alpha(weight), weight == 0 ? 0 : Math.min(1.0F, weight / MIN_ALPHA));
        }
        float weight = (float) ((s - FLAME_AT) / (ORB_AT - FLAME_AT));
        // The orb squares its colour, so the square root of the wanted brightness goes in.
        return new GlowMix(FLAME, ORB, alpha(weight), Math.min(1.0F, (float) Math.sqrt(weight / MIN_ALPHA)));
    }

    private static float alpha(float weight) {
        return weight <= 0 ? 0 : Math.max(MIN_ALPHA, weight);
    }

    /** Draws both passes; false if tagging failed. */
    public boolean draw(ShaderTagger tagger, PassDrawer drawer) {
        boolean tagged = tagger.withEntityId(baseId, drawer::drawBase);
        if (tagged && alpha > 0) {
            tagged = tagger.withEntityId(blendId, () -> drawer.drawBlend(alpha, tint));
        }
        return tagged;
    }
}
