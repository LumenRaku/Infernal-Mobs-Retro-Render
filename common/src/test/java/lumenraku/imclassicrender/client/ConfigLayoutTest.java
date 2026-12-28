package lumenraku.imclassicrender.client;

import static org.junit.jupiter.api.Assertions.*;

import org.junit.jupiter.api.Test;

class ConfigLayoutTest {
    @Test void centeredOnNormalScreen() {
        assertEquals(new ConfigLayout.Rows(60, 54, 66, 82, 104, 134, 164, 98, 162), ConfigLayout.of(320, 240));
    }

    @Test void smallScreenClampsTop() {
        assertEquals(8, ConfigLayout.of(320, 100).title());
    }

    @Test void buttonsDoNotOverlap() {
        ConfigLayout.Rows r = ConfigLayout.of(320, 240);
        assertTrue(r.doneX() >= r.x() + r.buttonWidth());
    }
}
