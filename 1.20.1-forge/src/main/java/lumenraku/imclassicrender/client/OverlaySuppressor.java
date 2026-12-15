package lumenraku.imclassicrender.client;

import lumenraku.imclassicrender.ImClassicRender;
import net.minecraft.resources.ResourceLocation;
import net.minecraftforge.client.event.RenderGuiOverlayEvent;
import net.minecraftforge.client.gui.overlay.GuiOverlayManager;

/** Cancels Infernal Mobs' own 1.20.1 particle and boss bar overlays so the classic ones replace them. */
public final class OverlaySuppressor {
    public static final ResourceLocation BOSSGLOW = new ResourceLocation("infernalmobs", "infernalmobs_bossglow");
    public static final ResourceLocation BOSSBAR = new ResourceLocation("infernalmobs", "infernalmobs_bossbar");

    private OverlaySuppressor() {}

    public static void onOverlayPre(RenderGuiOverlayEvent.Pre event) {
        ResourceLocation id = event.getOverlay().id();
        if (BOSSGLOW.equals(id) || BOSSBAR.equals(id)) {
            event.setCanceled(true);
        }
    }

    /** Warns once if Infernal Mobs renamed its overlays; we would then render alongside the originals. */
    public static void verifyTargetsExist() {
        for (ResourceLocation id : new ResourceLocation[] {BOSSGLOW, BOSSBAR}) {
            if (GuiOverlayManager.findOverlay(id) == null) {
                ImClassicRender.LOGGER.warn(
                        "Infernal Mobs overlay {} not found; original rendering may show alongside classic rendering", id);
            }
        }
    }
}
