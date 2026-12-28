package lumenraku.imclassicrender.client;

/** Glow strength choices for the particles under a shader pack: fixed presets, or the player's own value. */
public final class ShaderGlow {
    public enum Mode {
        OFF(0.0), SOFT(0.5), NORMAL(1.0), STRONG(2.0), MANUAL(-1);

        private final double preset;

        Mode(double preset) {
            this.preset = preset;
        }

        /** Strength in use, 1.0 = 100%. Only MANUAL reads {@code manual}. */
        public double strength(double manual) {
            if (!adjustable()) {
                return preset;
            }
            return Math.max(ConfigSchema.GLOW_STRENGTH_MIN, Math.min(ConfigSchema.GLOW_STRENGTH_MAX, manual));
        }

        /** Opacity of the fallback glow: follows the strength up to 100%, and is 100% while shader glow is OFF. */
        public float fallbackAlpha(boolean enabled, double manual) {
            if (!enabled) {
                return 0.0F;
            }
            return this == OFF ? 1.0F : (float) Math.min(1.0, strength(manual));
        }

        /** Whether the strength slider can be moved in this mode. */
        public boolean adjustable() {
            return this == MANUAL;
        }
    }

    private ShaderGlow() {}
}
