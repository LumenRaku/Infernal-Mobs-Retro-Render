package lumenraku.imclassicrender.client;

import atomicstryker.infernalmobs.common.InfernalMobsCore;
import atomicstryker.infernalmobs.common.MobModifier;
import lumenraku.imclassicrender.mixin.BossHealthOverlayAccessor;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.Font;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.renderer.RenderPipelines;
import net.minecraft.resources.Identifier;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.client.DeltaTracker;

/** The 1.12.2 Infernal Mobs health bar, drawn from {@link BossBarModel} with the vanilla pink boss bar sprites. */
public final class ClassicBossBar {
    public static final Identifier LAYER_ID =
            Identifier.fromNamespaceAndPath("imclassicrender", "classic_bossbar");
    // bars.png is gone since 1.20.2; the boss bar colours are GUI sprites now.
    private static final Identifier PINK_BACKGROUND = Identifier.withDefaultNamespace("boss_bar/pink_background");
    private static final Identifier PINK_PROGRESS = Identifier.withDefaultNamespace("boss_bar/pink_progress");

    private ClassicBossBar() {}

    public static void render(GuiGraphicsExtractor g, DeltaTracker delta) {
        OverlaySuppressor.onGuiFrame();
        Minecraft mc = Minecraft.getInstance();
        int width = g.guiWidth();
        int height = g.guiHeight();
        float partialTick = delta.getGameTimeDeltaPartialTick(false);
        if (mc.player == null || mc.gui.hud.isHidden() || InfernalMobsCore.instance().getIsHealthBarDisabled()) {
            return;
        }
        LivingEntity target = TargetTracker.update(partialTick);
        if (target == null) {
            return;
        }
        MobModifier mod = InfernalMobsCore.getMobModifiers(target);
        if (mod == null) {
            return;
        }

        int vanillaBars = ((BossHealthOverlayAccessor) mc.gui.hud.getBossOverlay()).imclassicrender$getEvents().size();
        BossBarModel.Frame frame = BossBarModel.layout(width, height, vanillaBars, mod.getActualHealth(target),
                mod.getActualMaxHealth(target), mod.getEntityDisplayName(target), mod.getDisplayNames());
        if (frame == null) {
            return;
        }

        g.blitSprite(RenderPipelines.GUI_TEXTURED, PINK_BACKGROUND, frame.x(), frame.baseY(), BossBarLayout.WIDTH, BossBarLayout.HEIGHT);
        if (frame.fill() > 0) {
            g.blitSprite(RenderPipelines.GUI_TEXTURED, PINK_PROGRESS, BossBarLayout.WIDTH, BossBarLayout.HEIGHT, 0, 0,
                    frame.x(), frame.baseY(), frame.fill(), BossBarLayout.HEIGHT);
        }

        Font font = mc.font;
        for (BossBarModel.Line line : frame.lines()) {
            // Text without alpha is not drawn at all.
            g.text(font, line.text(), width / 2 - font.width(line.text()) / 2, line.y(),
                    0xFF000000 | line.color(), true);
        }
    }
}
