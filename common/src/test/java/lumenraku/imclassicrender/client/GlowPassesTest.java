package lumenraku.imclassicrender.client;

import static org.junit.jupiter.api.Assertions.*;

import java.util.ArrayList;
import java.util.List;
import org.junit.jupiter.api.Test;

class GlowPassesTest {
    private final List<String> log = new ArrayList<>();

    private final PassDrawer drawer = new PassDrawer() {
        @Override public void drawBase() { log.add("base"); }
        @Override public void drawEmissive(float alpha) { log.add("emissive:" + alpha); }
    };

    /** Fake shader tagger: fixed pack id, fixed tagging result; always runs the draw. */
    private final class FakeTagger implements ShaderTagger {
        final int packId;
        final boolean tagOk;
        final List<String> lookups = new ArrayList<>();

        FakeTagger(int packId, boolean tagOk) {
            this.packId = packId;
            this.tagOk = tagOk;
        }

        @Override public int entityId(String namespace, String path) {
            lookups.add(namespace + ":" + path);
            return packId;
        }

        @Override public boolean withEntityId(int id, Runnable draw) {
            log.add("tag:" + id);
            draw.run();
            log.add("untag");
            return tagOk;
        }
    }

    @Test void noShadersDrawsBaseAndEmissive() {
        FakeTagger t = new FakeTagger(50072, true);
        GlowPasses.render(false, ShaderGlow.Mode.SOFT, true, 0.5f, t, drawer);
        assertEquals(List.of("base", "emissive:0.5"), log);
        assertTrue(t.lookups.isEmpty());
    }

    @Test void noShadersGlowOffDrawsBaseOnly() {
        GlowPasses.render(false, ShaderGlow.Mode.SOFT, false, 1f, new FakeTagger(-1, false), drawer);
        assertEquals(List.of("base"), log);
    }

    @Test void mappedPackTagsBaseWithoutEmissive() {
        FakeTagger t = new FakeTagger(50072, true);
        GlowPasses.render(true, ShaderGlow.Mode.SOFT, true, 1f, t, drawer);
        assertEquals(List.of("minecraft:entity_flame"), t.lookups);
        assertEquals(List.of("tag:50072", "base", "untag"), log);
    }

    @Test void taggingFailureFallsBackToEmissive() {
        GlowPasses.render(true, ShaderGlow.Mode.STRONG, true, 1f, new FakeTagger(50088, false), drawer);
        assertEquals(List.of("tag:50088", "base", "untag", "emissive:1.0"), log);
        log.clear();
        GlowPasses.render(true, ShaderGlow.Mode.STRONG, false, 1f, new FakeTagger(50088, false), drawer);
        assertEquals(List.of("tag:50088", "base", "untag"), log);
    }

    @Test void unmappedPackUsesEmissive() {
        GlowPasses.render(true, ShaderGlow.Mode.SOFT, true, 0.75f, new FakeTagger(-1, true), drawer);
        assertEquals(List.of("base", "emissive:0.75"), log);
    }

    @Test void modeOffSkipsLookup() {
        FakeTagger t = new FakeTagger(50072, true);
        GlowPasses.render(true, ShaderGlow.Mode.OFF, true, 1f, t, drawer);
        assertTrue(t.lookups.isEmpty());
        assertEquals(List.of("base", "emissive:1.0"), log);
    }

    @Test void negligibleAlphaSkipsEmissive() {
        GlowPasses.render(false, ShaderGlow.Mode.SOFT, true, 0.003f, new FakeTagger(-1, false), drawer);
        assertEquals(List.of("base"), log);
    }
}
