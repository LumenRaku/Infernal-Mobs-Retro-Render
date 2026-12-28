package lumenraku.imclassicrender.client;

import static lumenraku.imclassicrender.client.ConfigSchema.*;

import net.minecraftforge.common.ForgeConfigSpec;

/** Client config: config/imclassicrender-client.toml, built from {@link ConfigSchema}. */
public final class ClientConfig {
    public static final ForgeConfigSpec SPEC;
    public static final ForgeConfigSpec.EnumValue<ShaderGlow.Mode> SHADER_GLOW;
    public static final ForgeConfigSpec.DoubleValue GLOW_STRENGTH;
    public static final ForgeConfigSpec.BooleanValue FALLBACK_GLOW;

    static {
        ForgeConfigSpec.Builder b = new ForgeConfigSpec.Builder();
        b.comment(SHADER_SECTION_COMMENT).push(SECTION_SHADER);
        SHADER_GLOW = b.comment(SHADER_GLOW_COMMENT).defineEnum(KEY_SHADER_GLOW, DEFAULT_SHADER_GLOW);
        GLOW_STRENGTH = b.comment(GLOW_STRENGTH_COMMENT)
                .defineInRange(KEY_GLOW_STRENGTH, DEFAULT_GLOW_STRENGTH, GLOW_STRENGTH_MIN, GLOW_STRENGTH_MAX);
        FALLBACK_GLOW = b.comment(FALLBACK_GLOW_COMMENT).define(KEY_FALLBACK_GLOW, DEFAULT_FALLBACK_GLOW);
        b.pop();

        SPEC = b.build();
    }

    private ClientConfig() {}

    // Forge throws IllegalStateException if a value is read before the config file has loaded; use the defaults.

    /** Glow strength in use: the preset, or the player's own value in MANUAL. 1.0 = 100%. */
    public static double strength() {
        try {
            return SHADER_GLOW.get().strength(GLOW_STRENGTH.get());
        } catch (IllegalStateException e) {
            return DEFAULT_SHADER_GLOW.strength(DEFAULT_GLOW_STRENGTH);
        }
    }

    /** Opacity of the fallback glow, 0 when it is turned off. */
    public static float fallbackAlpha() {
        try {
            return SHADER_GLOW.get().fallbackAlpha(FALLBACK_GLOW.get(), GLOW_STRENGTH.get());
        } catch (IllegalStateException e) {
            return DEFAULT_SHADER_GLOW.fallbackAlpha(DEFAULT_FALLBACK_GLOW, DEFAULT_GLOW_STRENGTH);
        }
    }
}
