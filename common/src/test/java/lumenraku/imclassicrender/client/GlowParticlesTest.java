package lumenraku.imclassicrender.client;

import static org.junit.jupiter.api.Assertions.*;

import org.junit.jupiter.api.Test;

class GlowParticlesTest {
    /** Every random value 0.99: lifetime (int)(8 / 0.992) = 8 ticks. */
    private static GlowParticle particle() {
        return new GlowParticle(0, 0, 0, 0, -0.5, 0, () -> 0.99);
    }

    @Test void spawnGateOpensAfterTenMs() {
        GlowParticles ps = new GlowParticles();
        assertTrue(ps.spawnFrameDue(1000));
        assertFalse(ps.spawnFrameDue(1000));
        assertFalse(ps.spawnFrameDue(1010));
        assertTrue(ps.spawnFrameDue(1011));
    }

    @Test void levelChangeClears() {
        GlowParticles ps = new GlowParticles();
        ps.tick("A", false);
        ps.add(particle());
        ps.tick("A", false);
        assertFalse(ps.isEmpty());
        ps.tick("B", false);
        assertTrue(ps.isEmpty());
    }

    @Test void pausedDoesNotTick() {
        GlowParticles ps = new GlowParticles();
        ps.tick("A", false);
        GlowParticle p = particle();
        ps.add(p);
        for (int i = 0; i <= p.lifetime() + 1; i++) {
            ps.tick("A", true);
        }
        assertFalse(ps.isEmpty());
        for (int i = 0; i <= p.lifetime() + 1; i++) {
            ps.tick("A", false);
        }
        assertTrue(ps.isEmpty());
    }

    @Test void nullLevelClearsAndSkips() {
        GlowParticles ps = new GlowParticles();
        ps.tick("A", false);
        ps.add(particle());
        ps.tick(null, false);
        assertTrue(ps.isEmpty());
        ps.add(particle());
        ps.tick(null, false);
        assertFalse(ps.isEmpty()); // same (null) level, no tick while there is no level
    }

    @Test void clearEmptiesPool() {
        GlowParticles ps = new GlowParticles();
        ps.add(particle());
        ps.clear();
        assertTrue(ps.isEmpty());
        assertEquals(0, ps.pool().size());
    }
}
