package lumenraku.imclassicrender.client;

import static org.junit.jupiter.api.Assertions.*;

import org.junit.jupiter.api.Test;

class GlowMixTest {
    @Test
    void anchorsMatchTheOldModes() {
        assertEquals(0.0F, GlowMix.of(0.0).alpha());
        assertEquals(new GlowMix(0, 50088, 1.0F, 1.0F), GlowMix.of(0.5));
        assertEquals(new GlowMix(50088, 50072, 1.0F, 1.0F), GlowMix.of(2.0));
        assertEquals(GlowMix.of(2.0), GlowMix.of(9.0));
    }

    @Test
    void hundredPercentIsOneThirdOrb() {
        assertEquals(1.0F / 3.0F, GlowMix.of(1.0).alpha(), 1e-6);
        assertEquals(1.0F, GlowMix.of(1.0).tint());
    }

    @Test
    void weakBlendsStayAboveTheAlphaTest() {
        GlowMix m = GlowMix.of(0.55);
        assertEquals(0.12F, m.alpha());
        assertEquals(1.0 / 30.0, m.alpha() * m.tint() * m.tint(), 1e-6);
    }

    @Test
    void brightnessNeverDropsForAFullColour() {
        double last = 0;
        for (int p = 50; p <= 200; p += 5) {
            GlowMix m = GlowMix.of(p / 100.0);
            double light = p == 50 ? 1.3 : (1 - m.alpha()) * 1.3 + m.alpha() * m.tint() * m.tint() * 7.5;
            assertTrue(light > last, p + "%");
            last = light;
        }
    }

    @Test
    void onlyComplementaryIds() {
        assertTrue(GlowMix.supports(50088, 50072));
        assertFalse(GlowMix.supports(-1, 50072));
        assertFalse(GlowMix.supports(10001, 10002));
    }
}
