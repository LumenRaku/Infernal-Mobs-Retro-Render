package lumenraku.imclassicrender.client;

import static org.junit.jupiter.api.Assertions.*;

import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.Test;

class IrisCompatTest {
    @AfterEach void resetInternalClasses() {
        IrisCompat.useInternalClasses(null, null, null);
        IrisCompat.useIrisClass(null);
    }

    @Test void packNameComesFromTheGivenClass() {
        assertNull(IrisCompat.packName());
        IrisCompat.useIrisClass(StubIris.class.getName());
        assertEquals("pack.zip", IrisCompat.packName());
        IrisCompat.useIrisClass("no.such.Iris");
        assertNull(IrisCompat.packName());
    }

    /** Same shape as the main Iris class. */
    public static final class StubIris {
        public static String getCurrentPackName() { return "pack.zip"; }
    }

    @Test void entityIdMissingWhenInternalClassesUnset() {
        IrisCompat.useInternalClasses(null, null, null);
        assertEquals(-1, IrisCompat.entityId("minecraft", "experience_orb"));
    }

    @Test void withEntityIdRunsDrawWhenInternalClassesUnset() {
        IrisCompat.useInternalClasses(null, null, null);
        int[] runs = {0};
        assertFalse(IrisCompat.withEntityId(50088, () -> runs[0]++));
        assertEquals(1, runs[0]);
    }

    @Test void useInternalClassesRoutesToGivenClasses() {
        IrisCompat.useInternalClasses(StubSettings.class.getName(), StubId.class.getName(), StubState.class.getName());
        assertEquals(50072, IrisCompat.entityId("minecraft", "experience_orb"));
        StubState.INSTANCE.current = 7;
        int[] seen = {0};
        assertTrue(IrisCompat.withEntityId(50088, () -> seen[0] = StubState.INSTANCE.current));
        assertEquals(50088, seen[0]);
        assertEquals(7, StubState.INSTANCE.current);
    }

    @Test void notShadowPassWhenIrisAbsent() {
        // No Oculus/Iris on the test classpath: must quietly report false, never throw.
        assertFalse(IrisCompat.isRenderingShadowPass());
        assertFalse(IrisCompat.isRenderingShadowPass()); // cached lookup path
    }

    @Test void stubReportsTrueWhileShadowing() {
        StubIrisApi.shadow = true;
        assertTrue(IrisCompat.query(StubIrisApi.class.getName()));
        StubIrisApi.shadow = false;
        assertFalse(IrisCompat.query(StubIrisApi.class.getName()));
    }

    @Test void noShaderPackWhenIrisAbsent() {
        assertFalse(IrisCompat.isShaderPackInUse());
        assertFalse(IrisCompat.isShaderPackInUse()); // cached lookup path
    }

    @Test void stubReportsShaderPackInUse() {
        StubIrisApi.pack = true;
        assertTrue(IrisCompat.queryShaderPack(StubIrisApi.class.getName()));
        StubIrisApi.pack = false;
        assertFalse(IrisCompat.queryShaderPack(StubIrisApi.class.getName()));
    }

    @Test void entityIdMissingWhenIrisAbsent() {
        assertEquals(-1, IrisCompat.entityId("minecraft", "experience_orb"));
    }

    @Test void stubEntityIdLookup() {
        assertEquals(50072, IrisCompat.lookupEntityId(StubSettings.class.getName(), StubId.class.getName(),
                "minecraft", "experience_orb"));
        assertEquals(-1, IrisCompat.lookupEntityId(StubSettings.class.getName(), StubId.class.getName(),
                "minecraft", "zombie"));
        StubSettings.INSTANCE.ids = null; // no pack loaded yet
        assertEquals(-1, IrisCompat.lookupEntityId(StubSettings.class.getName(), StubId.class.getName(),
                "minecraft", "experience_orb"));
        StubSettings.INSTANCE.ids = StubSettings.DEFAULT;
    }

    @Test void cachedLookupStillFailsForMissingClass() {
        assertEquals(50072, IrisCompat.lookupEntityId(StubSettings.class.getName(), StubId.class.getName(),
                "minecraft", "experience_orb"));
        assertEquals(-1, IrisCompat.lookupEntityId("no.such.Settings", StubId.class.getName(),
                "minecraft", "experience_orb"));
        assertEquals(50072, IrisCompat.lookupEntityId(StubSettings.class.getName(), StubId.class.getName(),
                "minecraft", "experience_orb"));
    }

    @Test void withEntityIdSetsAndRestores() {
        StubState.INSTANCE.current = 7;
        int[] seen = {0};
        boolean ok = IrisCompat.withEntityId(StubState.class.getName(), 50088,
                () -> seen[0] = StubState.INSTANCE.current);
        assertTrue(ok);
        assertEquals(50088, seen[0]);
        assertEquals(7, StubState.INSTANCE.current);
    }

    @Test void withEntityIdRestoresOnException() {
        StubState.INSTANCE.current = 3;
        assertThrows(IllegalStateException.class, () -> IrisCompat.withEntityId(StubState.class.getName(), 9,
                () -> { throw new IllegalStateException("boom"); }));
        assertEquals(3, StubState.INSTANCE.current);
    }

    @Test void withEntityIdStillRunsWhenStateMissing() {
        int[] runs = {0};
        assertFalse(IrisCompat.withEntityId("no.such.State", 9, () -> runs[0]++));
        assertEquals(1, runs[0]);
    }

    /** Same shape as net.irisshaders.iris.shaderpack.materialmap.NamespacedId. */
    public static final class StubId {
        final String ns, name;
        public StubId(String ns, String name) { this.ns = ns; this.name = name; }
        @Override public boolean equals(Object o) {
            return o instanceof StubId s && s.ns.equals(ns) && s.name.equals(name);
        }
        @Override public int hashCode() { return ns.hashCode() * 31 + name.hashCode(); }
    }

    /** Same shape as WorldRenderingSettings: INSTANCE + getEntityIds() returning an Object2IntFunction-like map. */
    public static final class StubSettings {
        static final java.util.function.ToIntFunction<Object> DEFAULT =
                k -> k.equals(new StubId("minecraft", "experience_orb")) ? 50072 : -1;
        public static final StubSettings INSTANCE = new StubSettings();
        java.util.function.ToIntFunction<Object> ids = DEFAULT;
        public Object getEntityIds() { return ids; }
    }

    /** Same shape as CapturedRenderingState: INSTANCE + current entity getter/setter. */
    public static final class StubState {
        public static final StubState INSTANCE = new StubState();
        int current;
        public int getCurrentRenderedEntity() { return current; }
        public void setCurrentEntity(int id) { current = id; }
    }

    /** Same shape as net.irisshaders.iris.api.v0.IrisApi: static getInstance() + the two queries we use. */
    public static final class StubIrisApi {
        static boolean shadow;
        static boolean pack;
        private static final StubIrisApi INSTANCE = new StubIrisApi();
        public static StubIrisApi getInstance() { return INSTANCE; }
        public boolean isRenderingShadowPass() { return shadow; }
        public boolean isShaderPackInUse() { return pack; }
    }
}
