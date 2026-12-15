package lumenraku.imclassicrender.client;

import static lumenraku.imclassicrender.client.ConfigSchema.*;

import net.minecraftforge.common.ForgeConfigSpec;

/** Client config: config/imclassicrender-client.toml, built from {@link ConfigSchema}. */
public final class ClientConfig {
    public static final ForgeConfigSpec SPEC;
    public static final ForgeConfigSpec.EnumValue<ShaderGlow.Mode> SHADER_GLOW;
    public static final ForgeConfigSpec.BooleanValue GLOW_ENABLED;
    public static final ForgeConfigSpec.DoubleValue GLOW_ALPHA;

    static {
        ForgeConfigSpec.Builder b = new ForgeConfigSpec.Builder();
        b.comment(SHADER_SECTION_COMMENT).push(SECTION_SHADER);
        SHADER_GLOW = b.comment(SHADER_GLOW_COMMENT).defineEnum(KEY_SHADER_GLOW, DEFAULT_SHADER_GLOW);
        b.pop();

        b.comment(GLOW_SECTION_COMMENT).push(SECTION_GLOW);
        GLOW_ENABLED = b.comment(GLOW_ENABLED_COMMENT).define(KEY_GLOW_ENABLED, DEFAULT_GLOW_ENABLED);
        GLOW_ALPHA = b.comment(GLOW_ALPHA_COMMENT)
                .defineInRange(KEY_GLOW_ALPHA, DEFAULT_GLOW_ALPHA, GLOW_ALPHA_MIN, GLOW_ALPHA_MAX);
        b.pop();

        SPEC = b.build();
    }

    private ClientConfig() {}

    // Forge throws IllegalStateException if a value is read before the config file has loaded; use the defaults.

    public static ShaderGlow.Mode shaderGlow() {
        try {
            return SHADER_GLOW.get();
        } catch (IllegalStateException e) {
            return DEFAULT_SHADER_GLOW;
        }
    }

    public static boolean glowEnabled() {
        try {
            return GLOW_ENABLED.get();
        } catch (IllegalStateException e) {
            return DEFAULT_GLOW_ENABLED;
        }
    }

    public static float glowAlpha() {
        try {
            return (float) (double) GLOW_ALPHA.get();
        } catch (IllegalStateException e) {
            return (float) DEFAULT_GLOW_ALPHA;
        }
    }
}
