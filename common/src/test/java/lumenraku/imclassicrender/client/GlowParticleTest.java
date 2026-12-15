package lumenraku.imclassicrender.client;

import static org.junit.jupiter.api.Assertions.*;

import java.util.function.DoubleSupplier;
import org.junit.jupiter.api.Test;

class GlowParticleTest {
    static final float E = 1e-6f;

    /** Fixed "random" source: every call returns v. */
    static DoubleSupplier constant(double v) { return () -> v; }

    static GlowParticle half(double a, double b, double c) {
        return new GlowParticle(10, 64, -5, a, b, c, constant(0.5));
    }

    @Test void lifetimeLongestWhenRandomIsZero() {
        assertEquals(40, new GlowParticle(0, 0, 0, 1, -1, 1, constant(0.0)).lifetime());
    }

    @Test void lifetimeShortestWhenRandomNearOne() {
        assertEquals(8, new GlowParticle(0, 0, 0, 1, -1, 1, constant(0.999)).lifetime());
    }

    @Test void initialMotionFollowsSpellParticle() {
        // rand 0.5 => x/z jitter 0, so xd = zd = 0 and yd = (-1 * 0.3 * 0.4 + 0.1) * 0.2
        GlowParticle p = half(0.7, -0.5, -0.7);
        assertEquals(0.0, p.xd(), E);
        assertEquals(0.0, p.zd(), E);
        assertEquals((-1.0 * (2.0 * 0.15F) * 0.4F + 0.1F) * 0.2F, p.yd(), E);
    }

    @Test void tickAppliesNegativeGravityThenFriction() {
        GlowParticle p = half(0.7, -0.5, -0.7);
        double y0 = p.y();
        double expectedYd = p.yd() - 0.04D * -0.1F;
        p.tick();
        assertEquals(y0 + expectedYd, p.y(), E);
        assertEquals(expectedYd * 0.96F, p.yd(), E);
        assertEquals(y0, p.yo(), E);
    }

    @Test void removedAfterLifetimePlusOneTicks() {
        GlowParticle p = new GlowParticle(0, 0, 0, 1, -1, 1, constant(0.0)); // lifetime 40
        for (int i = 0; i < 40; i++) p.tick();
        assertFalse(p.isRemoved());
        p.tick();
        assertTrue(p.isRemoved());
    }

    @Test void spriteRunsFromFirstToLast() {
        GlowParticle p = new GlowParticle(0, 0, 0, 1, -1, 1, constant(0.0)); // lifetime 40
        assertEquals(0, p.spriteIndex(8));
        for (int i = 0; i < 20; i++) p.tick();
        assertEquals(3, p.spriteIndex(8));   // 20 * 7 / 40
        for (int i = 0; i < 20; i++) p.tick();
        assertEquals(7, p.spriteIndex(8));
    }

    @Test void interpolatesBetweenTicks() {
        GlowParticle p = half(0.7, -0.5, -0.7);
        p.tick();
        double mid = p.yo() + (p.y() - p.yo()) * 0.25;
        assertEquals(mid, p.lerpY(0.25f), E);
    }

    @Test void quadSizeRange() {
        assertEquals(0.075f, new GlowParticle(0, 0, 0, 1, -1, 1, constant(0.0)).quadSize(), E);
        assertEquals(0.1125f, half(1, -1, 1).quadSize(), E);
    }

    @Test void colourIsRainbowWrap() {
        GlowParticle p = half(-0.3, -0.5, 0.5);
        assertEquals(RainbowColor.of(-0.3), p.r(), E);
        assertEquals(RainbowColor.of(-0.5), p.g(), E);
        assertEquals(RainbowColor.of(0.5), p.b(), E);
    }

    @Test void zeroXZArgsDampHorizontalMotion() {
        // a = c = 0 => vanilla multiplies xd/zd by 0.1; with jitter from rand 0.9 they are non-zero first
        GlowParticle damped = new GlowParticle(0, 0, 0, 0, -0.5, 0, constant(0.9));
        GlowParticle free = new GlowParticle(0, 0, 0, 0.3, -0.5, 0.3, constant(0.9));
        assertEquals(free.xd() * 0.1, damped.xd(), E);
        assertEquals(free.zd() * 0.1, damped.zd(), E);
    }
}
