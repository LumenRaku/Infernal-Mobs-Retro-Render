package lumenraku.imclassicrender.client;

import static org.junit.jupiter.api.Assertions.*;

import org.junit.jupiter.api.Test;

class ConfigSchemaTest {
    @Test void keysFrom15StayTheSame() {
        assertEquals("shader", ConfigSchema.SECTION_SHADER);
        assertEquals("shaderGlow", ConfigSchema.KEY_SHADER_GLOW);
        for (String saved : new String[] {"OFF", "SOFT", "STRONG"}) {
            assertNotNull(ShaderGlow.Mode.valueOf(saved));
        }
    }

    @Test void fallbackGlowStartsOffUnderANewKey() {
        assertEquals("fallbackGlow", ConfigSchema.KEY_FALLBACK_GLOW);
        assertFalse(ConfigSchema.DEFAULT_FALLBACK_GLOW);
    }

    @Test void strengthDefaultsAndRange() {
        assertEquals("glowStrength", ConfigSchema.KEY_GLOW_STRENGTH);
        assertEquals(ShaderGlow.Mode.NORMAL, ConfigSchema.DEFAULT_SHADER_GLOW);
        assertEquals(1.0, ConfigSchema.DEFAULT_GLOW_STRENGTH);
        assertEquals(0.0, ConfigSchema.GLOW_STRENGTH_MIN);
        assertEquals(2.0, ConfigSchema.GLOW_STRENGTH_MAX);
        assertEquals(0.05, ConfigSchema.GLOW_STRENGTH_STEP);
    }
}
