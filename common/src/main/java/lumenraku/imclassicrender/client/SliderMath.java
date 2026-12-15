package lumenraku.imclassicrender.client;

/** Pure conversion between a slider position (0..1) and a stepped config value. */
public final class SliderMath {
    private SliderMath() {}

    /** Slider position to a value in [min, max], snapped to {@code step} and free of float noise. */
    public static double toValue(double fraction, double min, double max, double step) {
        double raw = min + clamp(fraction, 0.0, 1.0) * (max - min);
        double snapped = Math.round(raw / step) * step;
        double clean = Math.round(snapped * 1_000_000.0) / 1_000_000.0;
        return clamp(clean, min, max);
    }

    /** Value to slider position in [0, 1]. */
    public static double toFraction(double value, double min, double max) {
        return max > min ? clamp((value - min) / (max - min), 0.0, 1.0) : 0.0;
    }

    private static double clamp(double v, double lo, double hi) {
        return v < lo ? lo : (v > hi ? hi : v);
    }
}
