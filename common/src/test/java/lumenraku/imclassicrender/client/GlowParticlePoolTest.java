package lumenraku.imclassicrender.client;

import static org.junit.jupiter.api.Assertions.*;

import org.junit.jupiter.api.Test;

class GlowParticlePoolTest {
    static GlowParticle shortLived() { return new GlowParticle(0, 0, 0, 1, -1, 1, () -> 0.999); } // lifetime 8
    static GlowParticle longLived()  { return new GlowParticle(0, 0, 0, 1, -1, 1, () -> 0.0); }   // lifetime 40

    @Test void capsAtMaxDroppingOldest() {
        GlowParticlePool pool = new GlowParticlePool(3);
        GlowParticle first = longLived();
        pool.add(first);
        pool.add(longLived());
        pool.add(longLived());
        pool.add(longLived());
        assertEquals(3, pool.size());
        final boolean[] sawFirst = {false};
        pool.forEach(p -> { if (p == first) sawFirst[0] = true; });
        assertFalse(sawFirst[0]);
    }

    @Test void tickRemovesExpired() {
        GlowParticlePool pool = new GlowParticlePool(16);
        pool.add(shortLived());
        pool.add(longLived());
        for (int i = 0; i < 9; i++) pool.tickAll();
        assertEquals(1, pool.size());
    }

    @Test void clearEmpties() {
        GlowParticlePool pool = new GlowParticlePool(16);
        pool.add(longLived());
        pool.clear();
        assertEquals(0, pool.size());
    }

    @Test void defaultCapIs2048() {
        assertEquals(2048, GlowParticlePool.DEFAULT_MAX);
    }
}
