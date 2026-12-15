package lumenraku.imclassicrender.client;

/**
 * The client config, config/imclassicrender-client.toml, as plain values: every version builds its loader's config
 * spec from these, so the file looks the same everywhere. The comment arrays must not be modified.
 */
public final class ConfigSchema {
    public static final String SECTION_SHADER = "shader";
    public static final String SECTION_GLOW = "glow";

    public static final String KEY_SHADER_GLOW = "shaderGlow";
    public static final String KEY_GLOW_ENABLED = "glowEnabled";
    public static final String KEY_GLOW_ALPHA = "glowAlpha";

    public static final ShaderGlow.Mode DEFAULT_SHADER_GLOW = ShaderGlow.Mode.SOFT;
    public static final boolean DEFAULT_GLOW_ENABLED = true;
    public static final double DEFAULT_GLOW_ALPHA = 1.0;
    public static final double GLOW_ALPHA_MIN = 0.0;
    public static final double GLOW_ALPHA_MAX = 1.0;
    /** Step of the in-game slider (the file accepts any value in range). */
    public static final double GLOW_ALPHA_STEP = 0.01;

    public static final String[] SHADER_SECTION_COMMENT = {
            "Native shader-pack glow (Oculus): the particles borrow the entity id a shader pack already makes glow,",
            "so the pack lights them itself. The shader pack is not modified.",
            "SOFT = entity flame (Complementary: weak glow, colours kept), STRONG = experience orb (strong glow, deeper colours), OFF = disabled.",
            "When it works, the emissive overlay pass below is skipped; it stays as the fallback otherwise."
    };
    public static final String[] SHADER_GLOW_COMMENT = {"Shader glow mode: OFF, SOFT or STRONG."};

    public static final String[] GLOW_SECTION_COMMENT = {
            "Fallback when native shader glow is OFF or the shader pack does not map the borrowed entity:",
            "an emissive pass drawn over each rainbow particle; shader packs make it glow.",
            "Without shaders it looks the same as the base pass, so these only matter with a shader pack."
    };
    public static final String[] GLOW_ENABLED_COMMENT = {"Draw the emissive glow pass over the particles."};
    public static final String[] GLOW_ALPHA_COMMENT = {"Glow strength (opacity of the emissive pass)."};

    private ConfigSchema() {}
}
