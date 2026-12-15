package lumenraku.imclassicrender.client;

/**
 * Native shader-pack glow without touching the pack: while our base pass is written, the particles are tagged with
 * the entity id the pack's entity.properties gives to a vanilla glowing entity. Complementary (entityIPBR.glsl)
 * gives "entity_flame" emission 1.3 with colours unchanged and "experience_orb" emission 7.5 with colours squared.
 */
public final class ShaderGlow {
    public enum Mode {
        OFF(null), SOFT("entity_flame"), STRONG("experience_orb");

        private final String entityPath;

        Mode(String entityPath) {
            this.entityPath = entityPath;
        }

        /** Vanilla (minecraft:) entity id to borrow, or null for no tagging. */
        public String entityPath() {
            return entityPath;
        }
    }

    /**
     * @param baseEntityId shader entity id to tag the base pass with, or -1 for none
     * @param overlay      whether to draw the separate emissive overlay pass
     */
    public record Plan(int baseEntityId, boolean overlay) {}

    private ShaderGlow() {}

    /**
     * Tag the base pass when a shader pack is active and maps the borrowed entity; the shader's own glow then
     * replaces the emissive overlay, which only adds blur. Otherwise keep the overlay as before (config toggle).
     */
    public static Plan plan(boolean shaderPackInUse, int packEntityId, boolean glowEnabled) {
        if (shaderPackInUse && packEntityId >= 0) {
            return new Plan(packEntityId, false);
        }
        return new Plan(-1, glowEnabled);
    }
}
