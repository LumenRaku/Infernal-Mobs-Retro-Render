package lumenraku.imclassicrender.client;

import static org.junit.jupiter.api.Assertions.*;

import java.util.ArrayList;
import java.util.List;
import org.junit.jupiter.api.Test;

class GlowPassesTest {
    private static final String BSL = "uniform int entityId;\nvoid main() {\n GetLighting(albedo.rgb, shadow);\n}\n";
    private final List<String> log = new ArrayList<>();

    private final PassDrawer drawer = new PassDrawer() {
        @Override public void drawBase() { log.add("base"); }
        @Override public void drawBlend(float alpha, float tint) { log.add("blend"); }
        @Override public void drawEmissive(float alpha) { log.add("emissive:" + alpha); }
    };

    /** Fake shader tagger: maps the Complementary ids or nothing; always runs the draw. */
    private ShaderTagger tagger(boolean complementary, boolean tagOk) {
        return new ShaderTagger() {
            @Override public int entityId(String namespace, String path) {
                return !complementary ? -1 : path.equals("entity_flame") ? 50088 : 50072;
            }

            @Override public boolean withEntityId(int id, Runnable draw) {
                log.add("tag:" + id);
                draw.run();
                log.add("untag");
                return tagOk;
            }
        };
    }

    private List<String> render(boolean shaders, String pack, double strength, ShaderTagger tagger) {
        return render(shaders, pack, strength, (float) Math.min(1.0, strength), tagger);
    }

    private List<String> render(boolean shaders, String pack, double strength, float fallback, ShaderTagger tagger) {
        log.clear();
        GlowPasses.render(shaders, pack, strength, fallback, tagger, drawer);
        return List.copyOf(log);
    }

    @Test void noShadersOrNoStrengthDrawsBaseOnly() {
        assertEquals(List.of("base"), render(false, null, 1.0, tagger(true, true)));
        assertEquals(List.of("base"), render(true, "a.zip", 0.0, tagger(true, true)));
    }

    @Test void patchedPackUsesOurId() {
        ShaderSourcePatch.apply("glow-bsl.zip", "gbuffers_entities_translucent", BSL);
        assertEquals(List.of("tag:20150", "base", "untag"), render(true, "glow-bsl.zip", 1.5, tagger(false, true)));
        assertEquals(List.of("tag:20150", "base", "untag", "emissive:1.0"),
                render(true, "glow-bsl.zip", 1.5, tagger(false, false)));
    }

    @Test void complementaryBlendsTwoBorrowedEntities() {
        assertEquals(List.of("tag:50088", "base", "untag", "tag:50072", "blend", "untag"),
                render(true, "c.zip", 1.0, tagger(true, true)));
        assertEquals(List.of("tag:50088", "base", "untag", "emissive:1.0"),
                render(true, "c.zip", 1.0, tagger(true, false)));
    }

    @Test void otherPacksUseTheFallbackAtTheChosenStrength() {
        assertEquals(List.of("base", "emissive:0.5"), render(true, "o.zip", 0.5, tagger(false, true)));
        assertEquals(List.of("base", "emissive:1.0"), render(true, "o.zip", 2.0, tagger(false, true)));
    }

    @Test void fallbackCanBeTurnedOff() {
        assertEquals(List.of("base"), render(true, "o.zip", 1.0, 0.0F, tagger(false, true)));
        assertEquals(List.of("tag:50088", "base", "untag"), render(true, "c.zip", 1.0, 0.0F, tagger(true, false)));
        assertEquals(List.of("tag:50088", "base", "untag", "tag:50072", "blend", "untag"),
                render(true, "c.zip", 1.0, 0.0F, tagger(true, true)));
    }

    @Test void fallbackWorksWhileShaderGlowIsOff() {
        assertEquals(List.of("base", "emissive:1.0"), render(true, "o.zip", 0.0, 1.0F, tagger(false, true)));
        assertEquals(List.of("base", "emissive:1.0"), render(true, "c.zip", 0.0, 1.0F, tagger(true, true)));
        assertEquals(List.of("base"), render(false, null, 0.0, 1.0F, tagger(true, true)));
        assertEquals(List.of("base"), render(true, "Sildurs.zip", 0.0, 1.0F, tagger(false, true)));
    }

    @Test void sildurGetsNoGlowAtAnyStrength() {
        assertEquals(List.of("base"), render(true, "Sildur-s-Vibrant-Shaders.zip", 2.0, tagger(false, true)));
    }
}
