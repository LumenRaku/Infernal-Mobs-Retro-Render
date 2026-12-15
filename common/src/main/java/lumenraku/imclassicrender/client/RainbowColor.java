package lumenraku.imclassicrender.client;

/**
 * Reproduces the 1.12.2 SPELL_MOB colour quirk: the particle colour came straight from
 * out-of-range velocity arguments, and BufferBuilder truncated (int)(v * 255) to a byte,
 * wrapping negative values around into bright colours.
 */
public final class RainbowColor {
    private RainbowColor() {}

    public static float of(double v) {
        return (((int) ((float) v * 255.0F)) & 0xFF) / 255.0F;
    }
}
