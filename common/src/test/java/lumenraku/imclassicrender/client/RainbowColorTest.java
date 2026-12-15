package lumenraku.imclassicrender.client;

import static org.junit.jupiter.api.Assertions.assertEquals;

import org.junit.jupiter.api.Test;

class RainbowColorTest {
    static final float E = 1e-6f;

    @Test void zero()          { assertEquals(0f,        RainbowColor.of(0.0),    E); }
    @Test void half()          { assertEquals(127f/255f, RainbowColor.of(0.5),    E); }
    @Test void negWraps()      { assertEquals(180f/255f, RainbowColor.of(-0.3),   E); }
    @Test void minusOne()      { assertEquals(1f/255f,   RainbowColor.of(-1.0),   E); }
    @Test void one()           { assertEquals(1f,        RainbowColor.of(1.0),    E); }
    @Test void tinyNegIsZero() { assertEquals(0f,        RainbowColor.of(-0.001), E); }
}
