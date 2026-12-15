package lumenraku.imclassicrender.client;

import static org.junit.jupiter.api.Assertions.*;

import org.junit.jupiter.api.Test;

class RetainTimerTest {
    @Test void keepsCurrent() {
        RetainTimer<String> t = new RetainTimer<>(3000);
        assertEquals("a", t.resolve("a", 0, s -> true));
    }

    @Test void retainsWithin3s() {
        RetainTimer<String> t = new RetainTimer<>(3000);
        t.resolve("a", 0, s -> true);
        assertEquals("a", t.resolve(null, 2999, s -> true));
    }

    @Test void expiresAt3s() {
        RetainTimer<String> t = new RetainTimer<>(3000);
        t.resolve("a", 0, s -> true);
        assertNull(t.resolve(null, 3000, s -> true));
    }

    @Test void dropsInvalidAndStaysDropped() {
        RetainTimer<String> t = new RetainTimer<>(3000);
        t.resolve("a", 0, s -> true);
        assertNull(t.resolve(null, 100, s -> false));
        assertNull(t.resolve(null, 200, s -> true));
    }

    @Test void refreshWhileAiming() {
        RetainTimer<String> t = new RetainTimer<>(3000);
        t.resolve("a", 0, s -> true);
        t.resolve("a", 2500, s -> true);
        assertEquals("a", t.resolve(null, 5000, s -> true));
    }

    @Test void newTargetReplacesRetained() {
        RetainTimer<String> t = new RetainTimer<>(3000);
        t.resolve("a", 0, s -> true);
        t.resolve("b", 100, s -> true);
        assertEquals("b", t.resolve(null, 200, s -> true));
    }

    @Test void throttle() {
        RetainTimer.Throttle th = new RetainTimer.Throttle(250);
        assertTrue(th.tryAcquire(0));
        assertFalse(th.tryAcquire(249));
        assertTrue(th.tryAcquire(250));
    }
}
