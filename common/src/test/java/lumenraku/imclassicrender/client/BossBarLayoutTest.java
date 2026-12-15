package lumenraku.imclassicrender.client;

import static lumenraku.imclassicrender.client.BossBarLayout.*;
import static org.junit.jupiter.api.Assertions.*;

import org.junit.jupiter.api.Test;

class BossBarLayoutTest {
    @Test void baseYStacksBelowVanillaBars() {
        assertEquals(12, baseY(0));
        assertEquals(31, baseY(1));
        assertEquals(50, baseY(2));
    }

    @Test void xCentered() {
        assertEquals(122, x(427));
        assertEquals(122, x(426));
        assertEquals(229, x(640));
    }

    @Test void fill() {
        assertEquals(0,   fillWidth(0f, 20f));
        assertEquals(91,  fillWidth(10f, 20f));
        assertEquals(182, fillWidth(20f, 20f));
        assertEquals(182, fillWidth(20.2f, 20f));
        assertEquals(0,   fillWidth(5f, 0f));
        assertEquals(0,   fillWidth(-3f, 20f));
        assertEquals(0,   fillWidth(Float.NaN, 20f));
    }

    @Test void visibility() {
        assertTrue(isVisible(12, 240));
        assertFalse(isVisible(88, 240));
        assertFalse(isVisible(80, 240));
    }

    @Test void nameYOverlapsBar() {
        assertEquals(10, nameY(12));
    }
}
