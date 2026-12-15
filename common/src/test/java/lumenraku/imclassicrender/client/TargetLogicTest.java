package lumenraku.imclassicrender.client;

import static org.junit.jupiter.api.Assertions.*;

import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;
import java.util.Set;
import org.junit.jupiter.api.Test;

class TargetLogicTest {
    private final Set<String> infernal = new HashSet<>(Set.of("boss"));
    private final Set<String> queryable = new HashSet<>(Set.of("cow", "boss"));
    private final Set<String> invalid = new HashSet<>();
    private final List<String> requests = new ArrayList<>();

    private final TargetLogic<String> logic = new TargetLogic<>(new TargetLogic.World<>() {
        @Override public boolean isInfernal(String e) { return infernal.contains(e); }
        @Override public boolean isQueryable(String e) { return queryable.contains(e); }
        @Override public boolean isValid(String e) { return !invalid.contains(e); }
        @Override public void requestMods(String e) { requests.add("mods:" + e); }
        @Override public void requestHealth(String e) { requests.add("health:" + e); }
    });

    @Test void nonInfernalAimHidesAndQueries() {
        assertNull(logic.update("cow", 0));
        assertEquals(List.of("mods:cow"), requests);
    }

    @Test void nonQueryableAimSendsNothing() {
        assertNull(logic.update("arrow", 0));
        assertTrue(requests.isEmpty());
    }

    @Test void modsRequestsThrottled() {
        logic.update("cow", 0);
        logic.update("cow", 100);
        logic.update("cow", 250);
        assertEquals(List.of("mods:cow", "mods:cow"), requests);
    }

    @Test void infernalShownAndHealthRequested() {
        assertEquals("boss", logic.update("boss", 0));
        assertEquals(List.of("health:boss"), requests);
    }

    @Test void retainedForThreeSeconds() {
        logic.update("boss", 0);
        assertEquals("boss", logic.update(null, 2999));
        assertNull(logic.update(null, 3000));
    }

    @Test void retainedDroppedWhenInvalid() {
        logic.update("boss", 0);
        invalid.add("boss");
        assertNull(logic.update(null, 10));
    }

    @Test void aimingNonInfernalKeepsRetainedTarget() {
        logic.update("boss", 0);
        assertNull(logic.update("cow", 100));
        assertEquals("boss", logic.update(null, 200));
    }
}
