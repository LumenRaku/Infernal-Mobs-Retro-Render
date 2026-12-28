package lumenraku.imclassicrender.client;

import static org.junit.jupiter.api.Assertions.*;

import org.junit.jupiter.api.Test;

class ShaderSourcePatchTest {
    private static final String ENT = "uniform int entityId;\nvoid main() {\n uint new_material_mask = fix_material_mask();\n end();\n}\n";
    private static final String DEF = "void main() {\n Material material = material_from(\n a, f(1), b\n );\n end();\n}\n";
    private static final String BSL = "uniform int entityId;\nvoid GetLighting(inout vec3 albedo, out vec3 shadow) {}\n"
            + "void main() {\n GetLighting(albedo.rgb, shadow, viewPos,\n emission, 0.0);\n Fog(albedo.rgb);\n}\n";
    private static final String TRANS = "uniform int entityId;\nvoid main() {\n Material material;\n if (water) {\n"
            + "  material = get_water_material(\n a, b\n );\n } else {\n  material = material_from(\n a, f(1), b\n );\n"
            + "  end();\n }\n}\n";
    private static final String PLAIN = "void main() {}";

    @Test void photonEntityProgramStoresTheStrength() {
        String out = ShaderSourcePatch.patch("gbuffers_entities", ENT);
        int at = out.indexOf("new_material_mask = uint(200 + (entityId - 20000) / 5);");
        assertTrue(at > out.indexOf("fix_material_mask()") && at < out.indexOf("end();"));
    }

    @Test void photonDeferredProgramAddsEmission() {
        String out = ShaderSourcePatch.patch("deferred4", DEF);
        int at = out.indexOf("material.emission = sqrt(material.albedo) * (float(material_mask - 200u) * 0.05);");
        assertTrue(at > out.indexOf("material_from(") && at < out.indexOf("end();"));
    }

    @Test void photonTranslucentProgramAddsEmission() {
        String out = ShaderSourcePatch.patch("gbuffers_entities_translucent", TRANS);
        int at = out.indexOf("material.emission = sqrt(material.albedo) * (float(entityId - 20000) * 0.01);");
        assertTrue(at > out.indexOf("material_from(") && at < out.indexOf("end();"));
        assertTrue(out.contains("if (entityId >= 20000 && entityId <= 20200) {"));
        assertEquals(out, ShaderSourcePatch.patch("gbuffers_entities_translucent", out));
    }

    @Test void photonTranslucentProgramAloneIsNotEnough() {
        ShaderSourcePatch.apply("photon2.zip", "gbuffers_entities", PLAIN);
        ShaderSourcePatch.apply("photon2.zip", "gbuffers_entities_translucent", TRANS);
        assertEquals(-1, ShaderSourcePatch.entityId("photon2.zip", 1.0));
    }

    @Test void bslAddsLightAfterItsLightingCall() {
        String out = ShaderSourcePatch.patch("gbuffers_entities_translucent", BSL);
        int save = out.indexOf("vec3 imcr_color = albedo.rgb;");
        int add = out.indexOf("albedo.rgb += imcr_color * (float(entityId - 20000) * 0.01 * 4.0);");
        assertTrue(save > out.indexOf("void main") && save < out.indexOf("GetLighting(albedo.rgb"));
        assertTrue(add > out.indexOf("GetLighting(albedo.rgb") && add < out.indexOf("Fog("));
    }

    @Test void unknownStructureOrProgramUnchanged() {
        assertEquals(PLAIN, ShaderSourcePatch.patch("gbuffers_entities", PLAIN));
        assertEquals(PLAIN, ShaderSourcePatch.patch("deferred4", PLAIN));
        assertEquals(DEF, ShaderSourcePatch.patch("deferred3", DEF));
    }

    @Test void neverPatchesTwice() {
        String once = ShaderSourcePatch.apply("twice.zip", "gbuffers_entities_translucent", BSL);
        assertNotEquals(BSL, once);
        assertEquals(once, ShaderSourcePatch.apply("twice.zip", "gbuffers_entities_translucent", once));
        assertEquals(20100, ShaderSourcePatch.entityId("twice.zip", 1.0));
    }

    @Test void photonNeedsBothProgramsOfTheActivePack() {
        ShaderSourcePatch.apply("photon.zip", "gbuffers_entities", ENT);
        assertEquals(-1, ShaderSourcePatch.entityId("photon.zip", 1.0));
        ShaderSourcePatch.apply("photon.zip", "deferred4", DEF);
        assertEquals(20100, ShaderSourcePatch.entityId("photon.zip", 1.0));
        assertEquals(20200, ShaderSourcePatch.entityId("photon.zip", 9.0));
        assertEquals(20000, ShaderSourcePatch.entityId("photon.zip", 0.0));
        assertEquals(-1, ShaderSourcePatch.entityId("other.zip", 1.0));
        assertEquals(-1, ShaderSourcePatch.entityId(null, 1.0));
        ShaderSourcePatch.apply("other.zip", "deferred4", PLAIN);
        assertEquals(-1, ShaderSourcePatch.entityId("photon.zip", 1.0));
    }

    @Test void bslNeedsOnlyItsOwnProgram() {
        ShaderSourcePatch.apply("bsl.zip", "gbuffers_entities", PLAIN);
        ShaderSourcePatch.apply("bsl.zip", "gbuffers_entities_translucent", BSL);
        assertEquals(20050, ShaderSourcePatch.entityId("bsl.zip", 0.5));
    }

    @Test void complementaryIsNeverPatched() {
        String program = "gbuffers_entities_translucent";
        assertEquals(BSL, ShaderSourcePatch.apply("ComplementaryShaders_v4.zip", program, BSL));
        assertEquals(BSL, ShaderSourcePatch.apply("EuphoriaPatches.zip", program, BSL));
        String header = "/*\nComplementary Shaders by EminGT\n*/\n" + BSL;
        assertEquals(header, ShaderSourcePatch.apply("renamed.zip", program, header));
        assertEquals(-1, ShaderSourcePatch.entityId("renamed.zip", 1.0));
    }

    @Test void complementaryCreditDeepInsideAnotherPackIsFine() {
        String credited = "x".repeat(2000) + "\n// from Complementary\n" + BSL;
        assertNotEquals(credited, ShaderSourcePatch.apply("bsl2.zip", "gbuffers_entities_translucent", credited));
    }

    @Test void sildurIsLeftAloneAndHasNoFallback() {
        String header = "#version 120\n/*\n* Sildur's Vibrant Shaders\n*/\n" + PLAIN;
        assertFalse(ShaderSourcePatch.noFallback("renamed-pack.zip"));
        assertEquals(header, ShaderSourcePatch.apply("renamed-pack.zip", "composite", header));
        assertTrue(ShaderSourcePatch.noFallback("renamed-pack.zip"));
        assertTrue(ShaderSourcePatch.noFallback("Sildur-s-Vibrant-Shaders-v2.03-Extreme-VL.zip"));
        assertTrue(ShaderSourcePatch.noFallback("Sildur's Vibrant Shaders v1.541 Lite.zip"));
        assertFalse(ShaderSourcePatch.noFallback("photon.zip"));
        assertFalse(ShaderSourcePatch.noFallback(null));
    }
}
