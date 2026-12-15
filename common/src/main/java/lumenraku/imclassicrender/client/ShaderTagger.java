package lumenraku.imclassicrender.client;

/** Shader-pack entity tagging used for native shader glow; {@link #IRIS} goes through Oculus/Iris. */
public interface ShaderTagger {
    /** Entity id the active pack assigns to {@code namespace:path}, or -1 when unavailable or unmapped. */
    int entityId(String namespace, String path);

    /** Runs {@code draw} tagged as entity {@code id}; the draw always runs. Returns false if tagging failed. */
    boolean withEntityId(int id, Runnable draw);

    ShaderTagger IRIS = new ShaderTagger() {
        @Override
        public int entityId(String namespace, String path) {
            return IrisCompat.entityId(namespace, path);
        }

        @Override
        public boolean withEntityId(int id, Runnable draw) {
            return IrisCompat.withEntityId(id, draw);
        }
    };
}
