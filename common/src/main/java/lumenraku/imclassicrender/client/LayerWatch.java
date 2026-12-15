package lumenraku.imclassicrender.client;

import java.util.ArrayList;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Set;

/**
 * Notices when Infernal Mobs renamed the GUI layers we cancel, on loaders that cannot list layers up front: records
 * every expected layer seen while rendering and, after a number of GUI frames, reports the ones never seen (once).
 * Layers match by path in any namespace: IM 1.21.1.3NF names its layers with getActiveNamespace() while no mod is
 * active, so they arrive as "minecraft:infernalmobs_*" rather than "infernalmobs:infernalmobs_*". Render thread only.
 */
public final class LayerWatch {
    public static final int DEFAULT_CHECK_FRAMES = 100;

    private final List<String> expected;
    private final int checkAfterFrames;
    private final Set<String> seen = new LinkedHashSet<>();
    private int frames;

    public LayerWatch(List<String> expected, int checkAfterFrames) {
        this.expected = List.copyOf(expected);
        this.checkAfterFrames = checkAfterFrames;
    }

    /** @return true if {@code id} is one of the expected layers (the caller cancels it) */
    public boolean see(String id) {
        String path = path(id);
        for (String e : expected) {
            if (path(e).equals(path)) {
                seen.add(e);
                return true;
            }
        }
        return false;
    }

    private static String path(String id) {
        return id.substring(id.indexOf(':') + 1);
    }

    /** Call once per GUI frame. Returns the expected layers not seen, only on the check frame; else empty. */
    public List<String> frame() {
        if (++frames != checkAfterFrames) {
            return List.of();
        }
        List<String> missing = new ArrayList<>();
        for (String id : expected) {
            if (!seen.contains(id)) {
                missing.add(id);
            }
        }
        return missing;
    }
}
