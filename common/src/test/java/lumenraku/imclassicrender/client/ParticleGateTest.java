package lumenraku.imclassicrender.client;

import static lumenraku.imclassicrender.client.ParticleGate.allow;
import static org.junit.jupiter.api.Assertions.*;

import org.junit.jupiter.api.Test;

class ParticleGateTest {
    @Test void allAlwaysSpawns()          { assertTrue(allow(0, 0.99)); }
    @Test void decreasedDropsOneThird()   { assertFalse(allow(1, 0.30)); assertTrue(allow(1, 0.34)); }
    @Test void minimalNeverSpawns()       { assertFalse(allow(2, 0.0)); }
    @Test void unknownStatusSpawnsNothing() { assertFalse(allow(7, 0.0)); }
}
