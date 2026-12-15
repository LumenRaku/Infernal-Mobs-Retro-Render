package lumenraku.imclassicrender.client;

import static org.junit.jupiter.api.Assertions.*;

import java.util.function.DoubleSupplier;
import org.junit.jupiter.api.Test;

class GlowSpawnerTest {
    /** Returns the given values in order, then 0.5 forever, counting calls. */
    private static final class SeqRandom implements DoubleSupplier {
        private final double[] values;
        int calls;

        SeqRandom(double... values) {
            this.values = values;
        }

        @Override
        public double getAsDouble() {
            int i = calls++;
            return i < values.length ? values[i] : 0.5;
        }
    }

    private static final double[] SEQ = {0.1, 0.2, 0.3, 0.4, 0.5, 0.6, 0.7};

    @Test void spawnsWithLegacyArgumentOrder() {
        GlowParticle p = GlowSpawner.spawn(10, 64, -5, 0.6f, 1.8f, 10, 65, -5, 0, new SeqRandom(SEQ));
        assertNotNull(p);
        assertEquals(10 + (0.1 - 0.5) * 0.6f, p.lerpX(0f), 1e-12);
        assertEquals(64 + 0.2 * (double) 1.8f - 0.25, p.y(), 1e-12);
        assertEquals(-5 + (0.3 - 0.5) * 0.6f, p.lerpZ(0f), 1e-12);
        assertEquals(RainbowColor.of((0.4 - 0.5) * 2), p.r());
        assertEquals(RainbowColor.of(-0.5), p.g());
        assertEquals(RainbowColor.of((0.6 - 0.5) * 2), p.b());
    }

    @Test void beyondRangeDoesNotConsumeGateRandom() {
        SeqRandom rand = new SeqRandom(SEQ);
        assertNull(GlowSpawner.spawn(10, 64, -5, 0.6f, 1.8f, 100, 64, 100, 0, rand));
        assertEquals(6, rand.calls);
    }

    @Test void decreasedDropsWhenGateRandomBelowThird() {
        assertNull(GlowSpawner.spawn(10, 64, -5, 0.6f, 1.8f, 10, 65, -5, 1,
                new SeqRandom(0.1, 0.2, 0.3, 0.4, 0.5, 0.6, 0.2)));
        assertNotNull(GlowSpawner.spawn(10, 64, -5, 0.6f, 1.8f, 10, 65, -5, 1,
                new SeqRandom(0.1, 0.2, 0.3, 0.4, 0.5, 0.6, 0.5)));
    }

    @Test void minimalNeverSpawns() {
        assertNull(GlowSpawner.spawn(10, 64, -5, 0.6f, 1.8f, 10, 65, -5, 2, new SeqRandom(SEQ)));
    }
}
