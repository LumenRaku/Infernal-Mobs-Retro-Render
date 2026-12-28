package lumenraku.imclassicrender.client;

import java.util.List;
import lumenraku.imclassicrender.ImClassicRender;
import net.neoforged.neoforge.client.event.RenderGuiLayerEvent;

/** Cancels Infernal Mobs' own particle and boss bar GUI layers so the classic ones replace them. */
public final class OverlaySuppressor {
    private static final LayerWatch WATCH = new LayerWatch(
            List.of("infernalmobs:infernalmobs_bossglow", "infernalmobs:infernalmobs_bossbar"),
            LayerWatch.DEFAULT_CHECK_FRAMES);

    private OverlaySuppressor() {}

    public static void onLayerPre(RenderGuiLayerEvent.Pre event) {
        if (WATCH.see(event.getName().toString())) {
            event.setCanceled(true);
        }
    }

    /** Called once per GUI frame; warns once if Infernal Mobs renamed its layers (originals would then show). */
    public static void onGuiFrame() {
        for (String id : WATCH.frame()) {
            ImClassicRender.LOGGER.warn(
                    "Infernal Mobs overlay {} not found; original rendering may show alongside classic rendering", id);
        }
    }
}
