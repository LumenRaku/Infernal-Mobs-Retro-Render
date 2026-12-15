package lumenraku.imclassicrender.client;

import static org.junit.jupiter.api.Assertions.*;

import org.junit.jupiter.api.Test;

class ConfigSchemaTest {
    @Test void defaultsMatchRelease15() {
        assertEquals("shader", ConfigSchema.SECTION_SHADER);
        assertEquals("glow", ConfigSchema.SECTION_GLOW);
        assertEquals("shaderGlow", ConfigSchema.KEY_SHADER_GLOW);
        assertEquals("glowEnabled", ConfigSchema.KEY_GLOW_ENABLED);
        assertEquals("glowAlpha", ConfigSchema.KEY_GLOW_ALPHA);
        assertEquals(ShaderGlow.Mode.SOFT, ConfigSchema.DEFAULT_SHADER_GLOW);
        assertTrue(ConfigSchema.DEFAULT_GLOW_ENABLED);
        assertEquals(1.0, ConfigSchema.DEFAULT_GLOW_ALPHA);
        assertEquals(0.0, ConfigSchema.GLOW_ALPHA_MIN);
        assertEquals(1.0, ConfigSchema.GLOW_ALPHA_MAX);
        assertEquals(0.01, ConfigSchema.GLOW_ALPHA_STEP);
    }

    @Test void commentLineCounts() {
        assertEquals(4, ConfigSchema.SHADER_SECTION_COMMENT.length);
        assertEquals(3, ConfigSchema.GLOW_SECTION_COMMENT.length);
    }
}
