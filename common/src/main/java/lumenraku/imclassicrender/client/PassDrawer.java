package lumenraku.imclassicrender.client;

/** Draws the glow particles with one render type; implemented by each version's renderer. */
public interface PassDrawer {
    /** Plain translucent pass, alpha 1: keeps the colours solid (also in daylight under shader packs). */
    void drawBase();

    /** Emissive overlay pass with the given alpha: the fallback glow under shader packs. */
    void drawEmissive(float alpha);
}
