package lumenraku.imclassicrender.client;

import static org.junit.jupiter.api.Assertions.*;

import java.util.List;
import lumenraku.imclassicrender.client.BossBarModel.Line;
import org.junit.jupiter.api.Test;

class BossBarModelTest {
    @Test void belowOneVanillaBar() {
        BossBarModel.Frame f = BossBarModel.layout(320, 240, 1, 10f, 20f, "Zombie", new String[] {"Rust", "Vengeful"});
        assertNotNull(f);
        assertEquals(69, f.x());
        assertEquals(31, f.baseY());
        assertEquals((int) (0.5f * 183), f.fill());
        assertEquals(List.of(new Line("Zombie", 29, 0x2F96EB), new Line("Rust", 39, 0xFFFFFF),
                new Line("Vengeful", 49, 0xFFFFFF)), f.lines());
    }

    @Test void modifiersStopAtFirstNull() {
        BossBarModel.Frame f = BossBarModel.layout(320, 240, 0, 1f, 1f, "Zombie", new String[] {"A", null, "B"});
        assertEquals(List.of(new Line("Zombie", 10, 0x2F96EB), new Line("A", 20, 0xFFFFFF)), f.lines());
    }

    @Test void nullNameKeepsModifierSpacing() {
        BossBarModel.Frame f = BossBarModel.layout(320, 240, 0, 1f, 1f, null, new String[] {"A"});
        assertEquals(List.of(new Line("A", 20, 0xFFFFFF)), f.lines());
    }

    @Test void nullModifierArrayShowsNameOnly() {
        BossBarModel.Frame f = BossBarModel.layout(320, 240, 0, 1f, 1f, "Zombie", null);
        assertEquals(List.of(new Line("Zombie", 10, 0x2F96EB)), f.lines());
    }

    @Test void hiddenPastTopThird() {
        assertNull(BossBarModel.layout(320, 90, 1, 1f, 1f, "Zombie", null));
    }
}
