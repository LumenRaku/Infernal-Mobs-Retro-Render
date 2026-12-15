package lumenraku.imclassicrender.client;

import static org.junit.jupiter.api.Assertions.*;

import java.util.List;
import org.junit.jupiter.api.Test;

class LayerWatchTest {
    private static final List<String> IDS =
            List.of("infernalmobs:infernalmobs_bossglow", "infernalmobs:infernalmobs_bossbar");

    @Test void seeMatchesOnlyExpected() {
        LayerWatch w = new LayerWatch(IDS, 3);
        assertTrue(w.see("infernalmobs:infernalmobs_bossbar"));
        assertFalse(w.see("minecraft:hotbar"));
    }

    // IM 1.21.1.3NF registers its layers while no mod is active, so getActiveNamespace() gives "minecraft".
    @Test void matchesPathInAnyNamespace() {
        LayerWatch w = new LayerWatch(IDS, 1);
        assertTrue(w.see("minecraft:infernalmobs_bossbar"));
        assertTrue(w.see("minecraft:infernalmobs_bossglow"));
        assertFalse(w.see("minecraft:infernalmobs_bossbar_extra"));
        assertEquals(List.of(), w.frame());
    }

    @Test void reportsMissingOnceAtCheckFrame() {
        LayerWatch w = new LayerWatch(IDS, 3);
        w.see("infernalmobs:infernalmobs_bossbar");
        assertEquals(List.of(), w.frame());
        assertEquals(List.of(), w.frame());
        assertEquals(List.of("infernalmobs:infernalmobs_bossglow"), w.frame());
        assertEquals(List.of(), w.frame());
    }

    @Test void nothingMissingWhenAllSeen() {
        LayerWatch w = new LayerWatch(IDS, 1);
        IDS.forEach(w::see);
        assertEquals(List.of(), w.frame());
    }

    @Test void seenAfterCheckDoesNotReportAgain() {
        LayerWatch w = new LayerWatch(IDS, 1);
        assertEquals(IDS, w.frame());
        assertEquals(List.of(), w.frame());
    }
}
