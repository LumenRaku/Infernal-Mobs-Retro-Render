package lumenraku.imclassicrender.client;

import static lumenraku.imclassicrender.client.SliderMath.toFraction;
import static lumenraku.imclassicrender.client.SliderMath.toValue;
import static org.junit.jupiter.api.Assertions.*;

import org.junit.jupiter.api.Test;

class SliderMathTest {
    static final double E = 1e-9;

    @Test void ends()                 { assertEquals(1.0, toValue(0.0, 1.0, 5.0, 0.1), E); assertEquals(5.0, toValue(1.0, 1.0, 5.0, 0.1), E); }
    @Test void middle()               { assertEquals(3.0, toValue(0.5, 1.0, 5.0, 0.1), E); }
    @Test void snapsDownToStep()      { assertEquals(0.12, toValue(0.123, 0.0, 1.0, 0.01), E); }
    @Test void snapsUpToStep()        { assertEquals(0.13, toValue(0.126, 0.0, 1.0, 0.01), E); }
    @Test void noFloatingPointNoise() { assertEquals(2.3, toValue(0.325, 1.0, 5.0, 0.1), E); }
    @Test void clampsOutOfRange()     { assertEquals(1.0, toValue(-0.5, 1.0, 5.0, 0.1), E); assertEquals(5.0, toValue(1.5, 1.0, 5.0, 0.1), E); }
    @Test void fraction()             { assertEquals(0.5, toFraction(3.0, 1.0, 5.0), E); assertEquals(0.12, toFraction(0.12, 0.0, 1.0), E); }
    @Test void fractionClamps()       { assertEquals(1.0, toFraction(10.0, 1.0, 5.0), E); assertEquals(0.0, toFraction(0.0, 1.0, 5.0), E); }
}
