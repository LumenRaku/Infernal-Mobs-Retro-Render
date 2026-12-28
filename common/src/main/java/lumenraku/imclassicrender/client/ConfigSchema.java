package lumenraku.imclassicrender.client;

/**
 * The client config, config/imclassicrender-client.toml, as plain values: every version builds its loader's config
 * spec from these, so the file looks the same everywhere. The comment arrays must not be modified.
 */
public final class ConfigSchema {
    public static final String SECTION_SHADER = "shader";

    public static final String KEY_SHADER_GLOW = "shaderGlow";
    public static final String KEY_GLOW_STRENGTH = "glowStrength";
    public static final String KEY_FALLBACK_GLOW = "fallbackGlow";

    public static final ShaderGlow.Mode DEFAULT_SHADER_GLOW = ShaderGlow.Mode.NORMAL;
    public static final double DEFAULT_GLOW_STRENGTH = 1.0;
    public static final boolean DEFAULT_FALLBACK_GLOW = false;
    public static final double GLOW_STRENGTH_MIN = 0.0;
    public static final double GLOW_STRENGTH_MAX = 2.0;
    /** Step of the in-game slider (the file accepts any value in range). */
    public static final double GLOW_STRENGTH_STEP = 0.05;

    public static final String[] SHADER_SECTION_COMMENT = {
            "Glow of the particles under a shader pack (Oculus/Iris). Shader pack files are never changed.",
            "Complementary, Photon and BSL light the particles themselves. Other packs only glow with fallbackGlow.",
            "Sildur's shaders are not supported, so the glow is always off there."
    };
    public static final String[] SHADER_GLOW_COMMENT = {
            "OFF, SOFT (50%), NORMAL (100%), STRONG (200%) or MANUAL (uses glowStrength)."
    };
    public static final String[] GLOW_STRENGTH_COMMENT = {"Glow strength for MANUAL: 1.0 = 100%."};
    public static final String[] FALLBACK_GLOW_COMMENT = {
            "Simpler glow for packs that are not supported. It may look blurry or tinted, depending on the pack.",
            "Also used while shaderGlow is OFF."
    };

    private ConfigSchema() {}
}
