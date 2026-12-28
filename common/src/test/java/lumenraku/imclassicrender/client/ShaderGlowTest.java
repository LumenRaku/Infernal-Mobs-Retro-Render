package lumenraku.imclassicrender.client;

import static org.junit.jupiter.api.Assertions.*;

import org.junit.jupiter.api.Test;

class ShaderGlowTest {
    @Test void presetsIgnoreTheManualValue() {
        assertEquals(0.0, ShaderGlow.Mode.OFF.strength(0.7));
        assertEquals(0.5, ShaderGlow.Mode.SOFT.strength(0.7));
        assertEquals(1.0, ShaderGlow.Mode.NORMAL.strength(0.7));
        assertEquals(2.0, ShaderGlow.Mode.STRONG.strength(0.7));
    }

    @Test void manualUsesItsValueWithinRange() {
        assertEquals(0.7, ShaderGlow.Mode.MANUAL.strength(0.7));
        assertEquals(0.0, ShaderGlow.Mode.MANUAL.strength(-1));
        assertEquals(2.0, ShaderGlow.Mode.MANUAL.strength(9));
    }

    @Test void fallbackIsIndependentOfTheOffPreset() {
        assertEquals(1.0F, ShaderGlow.Mode.OFF.fallbackAlpha(true, 0.7));
        assertEquals(0.5F, ShaderGlow.Mode.SOFT.fallbackAlpha(true, 0.7));
        assertEquals(1.0F, ShaderGlow.Mode.STRONG.fallbackAlpha(true, 0.7));
        assertEquals(0.7F, ShaderGlow.Mode.MANUAL.fallbackAlpha(true, 0.7));
        assertEquals(0.0F, ShaderGlow.Mode.MANUAL.fallbackAlpha(true, 0.0));
        for (ShaderGlow.Mode mode : ShaderGlow.Mode.values()) {
            assertEquals(0.0F, mode.fallbackAlpha(false, 0.7));
        }
    }

    @Test void onlyManualUnlocksTheSlider() {
        for (ShaderGlow.Mode mode : ShaderGlow.Mode.values()) {
            assertEquals(mode == ShaderGlow.Mode.MANUAL, mode.adjustable());
        }
    }
}
