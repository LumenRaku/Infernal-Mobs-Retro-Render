package lumenraku.imclassicrender.client;

import static org.junit.jupiter.api.Assertions.*;

import org.junit.jupiter.api.Test;

class ShaderGlowTest {
    @Test void modesBorrowVanillaEntityIds() {
        assertNull(ShaderGlow.Mode.OFF.entityPath());
        assertEquals("entity_flame", ShaderGlow.Mode.SOFT.entityPath());
        assertEquals("experience_orb", ShaderGlow.Mode.STRONG.entityPath());
    }

    @Test void taggedWhenShaderOnAndPackKnowsTheId() {
        ShaderGlow.Plan plan = ShaderGlow.plan(true, 50072, true);
        assertEquals(50072, plan.baseEntityId());
        assertFalse(plan.overlay()); // shader glow replaces the blurry emissive overlay
    }

    @Test void fallsBackToOverlayWhenPackLacksTheId() {
        ShaderGlow.Plan plan = ShaderGlow.plan(true, -1, true);
        assertEquals(-1, plan.baseEntityId());
        assertTrue(plan.overlay());
    }

    @Test void overlayFollowsGlowToggleInFallback() {
        assertFalse(ShaderGlow.plan(true, -1, false).overlay());
        assertFalse(ShaderGlow.plan(false, -1, false).overlay());
        assertTrue(ShaderGlow.plan(false, -1, true).overlay());
    }

    @Test void neverTagsWithoutShaderPack() {
        ShaderGlow.Plan plan = ShaderGlow.plan(false, 50072, true);
        assertEquals(-1, plan.baseEntityId());
        assertTrue(plan.overlay());
    }
}
