package lumenraku.imclassicrender.client;

import java.util.Locale;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

/**
 * Adds an adjustable emission for our particles to the shader sources the loader holds in memory; pack files are
 * never changed. The strength travels in the entity id, so it changes without reloading the pack.
 * <ul>
 * <li>Photon lights entities later, so two programs change: the entity program stores the strength as an unused
 * material number, and the deferred program turns that number into emission. Since Minecraft 26 the particles are
 * drawn with the translucent program instead, which lights in place, so it gets the same emission directly.</li>
 * <li>BSL lights translucent entities in place, so the light is added right after its lighting call.</li>
 * </ul>
 * Complementary is never patched, and Sildur's shaders are only recognised so that their glow stays off.
 */
public final class ShaderSourcePatch {
    /** Entity id for strength 0%; the id for n% is BASE_ID + n. Fits the signed 16-bit vertex attribute. */
    static final int BASE_ID = 20000;
    static final int MAX_PERCENT = 200;
    /** Material numbers MASK_BASE..MASK_MAX hold the strength in 5% steps. Photon uses 0-103 only. */
    static final int MASK_BASE = 200;
    static final int STEP = 5;
    static final int MASK_MAX = MASK_BASE + MAX_PERCENT / STEP;
    /** Added light at 100% in BSL, as a multiple of the particle colour. */
    static final String BSL_SCALE = "4.0";

    private static final String PHOTON_ENTITIES = "gbuffers_entities";
    private static final String PHOTON_DEFERRED = "deferred4";
    private static final String TRANSLUCENT = "gbuffers_entities_translucent";
    private static final String MARK = "/* imclassicrender */";
    /** Marks Photon's translucent program, which alone does not make the pack ready. */
    private static final String EXTRA_MARK = "/* imclassicrender extra */";
    /** A pack's own title comment sits at the top; credits to other packs appear further down. */
    private static final int HEADER_LENGTH = 1500;

    private static final Pattern ENTITY_ID = Pattern.compile("\\buniform\\s+int\\s+entityId\\s*;");
    private static final Pattern PHOTON_MASK =
            Pattern.compile("\\buint\\s+new_material_mask\\s*=\\s*fix_material_mask\\s*\\(\\s*\\)\\s*;");
    private static final Pattern PHOTON_MATERIAL =
            Pattern.compile("\\bMaterial\\s+material\\s*=\\s*material_from\\s*\\([^;]*\\)\\s*;");
    private static final Pattern PHOTON_TRANSLUCENT =
            Pattern.compile("\\bmaterial\\s*=\\s*material_from\\s*\\([^;]*\\)\\s*;");
    private static final Pattern BSL_LIGHTING =
            Pattern.compile("\\bGetLighting\\s*\\(\\s*albedo\\.rgb\\s*,\\s*shadow\\b[^;]*;");

    /** Program name to the pack whose copy of it was patched last. */
    private static final Map<String, String> PATCHED = new ConcurrentHashMap<>();
    private static volatile String sildurPack;

    private ShaderSourcePatch() {}

    /** Returns the source to use, and remembers whether {@code pack}'s program now understands our ids. */
    public static String apply(String pack, String program, String source) {
        if (pack == null) {
            PATCHED.remove(program);
            return source;
        }
        String header = lower(source.substring(0, Math.min(HEADER_LENGTH, source.length())));
        if (header.contains("sildur")) {
            sildurPack = pack;
        }
        String patched = isComplementary(lower(pack)) || isComplementary(header) || noFallback(pack)
                ? source : patch(program, source);
        if (patched.contains(MARK)) {
            PATCHED.put(program, pack);
        } else {
            PATCHED.remove(program);
        }
        return patched;
    }

    /** True for packs where even the fallback glow must stay off. */
    public static boolean noFallback(String pack) {
        return pack != null && (pack.equals(sildurPack) || lower(pack).contains("sildur"));
    }

    /** Id to tag the particles with, or -1 unless every program needed for the active pack was patched. */
    public static int entityId(String activePack, double strength) {
        if (activePack == null || !(patched(activePack, PHOTON_ENTITIES, PHOTON_DEFERRED)
                || patched(activePack, TRANSLUCENT))) {
            return -1;
        }
        return BASE_ID + (int) Math.round(Math.max(0, Math.min(MAX_PERCENT, strength * 100)));
    }

    static String patch(String program, String source) {
        if (source.contains(MARK) || source.contains(EXTRA_MARK)) {
            return source;
        }
        return switch (program) {
            case PHOTON_ENTITIES -> hasEntityId(source) ? photonEntities(source) : source;
            case PHOTON_DEFERRED -> photonDeferred(source);
            case TRANSLUCENT -> hasEntityId(source) ? photonTranslucent(bslEntities(source)) : source;
            default -> source;
        };
    }

    private static String photonEntities(String source) {
        return insert(PHOTON_MASK, source, MARK, "", "\n    if (" + ourId() + ") {\n        new_material_mask = uint("
                + MASK_BASE + " + (entityId - " + BASE_ID + ") / " + STEP + ");\n    }\n");
    }

    private static String photonDeferred(String source) {
        return insert(PHOTON_MATERIAL, source, MARK, "", "\n    if (material_mask >= " + MASK_BASE
                + "u && material_mask <= " + MASK_MAX + "u) {\n        material.emission = sqrt(material.albedo)"
                + " * (float(material_mask - " + MASK_BASE + "u) * " + STEP / 100.0 + ");\n    }\n");
    }

    private static String photonTranslucent(String source) {
        return insert(PHOTON_TRANSLUCENT, source, EXTRA_MARK, "", "\n        if (" + ourId()
                + ") {\n            material.emission = sqrt(material.albedo) * (float(entityId - " + BASE_ID
                + ") * 0.01);\n        }\n");
    }

    private static String bslEntities(String source) {
        return insert(BSL_LIGHTING, source, MARK, "vec3 imcr_color = albedo.rgb;\n        ", "\n        if (" + ourId()
                + ") {\n            albedo.rgb += imcr_color * (float(entityId - " + BASE_ID + ") * 0.01 * "
                + BSL_SCALE + ");\n        }\n");
    }

    private static String ourId() {
        return "entityId >= " + BASE_ID + " && entityId <= " + (BASE_ID + MAX_PERCENT);
    }

    private static boolean hasEntityId(String source) {
        return ENTITY_ID.matcher(source).find();
    }

    /** Puts code around the first match of {@code anchor}, or returns the source unchanged without one. */
    private static String insert(Pattern anchor, String source, String mark, String before, String after) {
        Matcher m = anchor.matcher(source);
        if (!m.find()) {
            return source;
        }
        return source.substring(0, m.start()) + mark + " " + before + m.group() + after + source.substring(m.end());
    }

    private static boolean isComplementary(String text) {
        return text.contains("complementary") || text.contains("euphoria");
    }

    private static boolean patched(String pack, String... programs) {
        for (String program : programs) {
            if (!pack.equals(PATCHED.get(program))) {
                return false;
            }
        }
        return true;
    }

    private static String lower(String text) {
        return text.toLowerCase(Locale.ROOT);
    }
}
