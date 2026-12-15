package lumenraku.imclassicrender.client;

import atomicstryker.infernalmobs.common.InfernalMobsCore;
import atomicstryker.infernalmobs.common.MobModifier;
import com.mojang.blaze3d.systems.RenderSystem;
import lumenraku.imclassicrender.mixin.BossHealthOverlayAccessor;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.Font;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.entity.LivingEntity;
import net.minecraftforge.client.gui.overlay.ForgeGui;

/** The 1.12.2 Infernal Mobs health bar, drawn from {@link BossBarModel} with the pink row of bars.png. */
public final class ClassicBossBar {
    public static final String OVERLAY_ID = "classic_bossbar";
    private static final ResourceLocation BARS = new ResourceLocation("textures/gui/bars.png");

    private ClassicBossBar() {}

    public static void render(ForgeGui gui, GuiGraphics g, float partialTick, int width, int height) {
        Minecraft mc = Minecraft.getInstance();
        if (mc.player == null || mc.options.hideGui || InfernalMobsCore.instance().getIsHealthBarDisabled()) {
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

        int vanillaBars = ((BossHealthOverlayAccessor) mc.gui.getBossOverlay()).imclassicrender$getEvents().size();
        BossBarModel.Frame frame = BossBarModel.layout(width, height, vanillaBars, mod.getActualHealth(target),
                mod.getActualMaxHealth(target), mod.getEntityDisplayName(target), mod.getDisplayNames());
        if (frame == null) {
            return;
        }

        RenderSystem.setShaderColor(1f, 1f, 1f, 1f);
        g.blit(BARS, frame.x(), frame.baseY(), 0, 0, BossBarLayout.WIDTH, BossBarLayout.HEIGHT);
        if (frame.fill() > 0) {
            g.blit(BARS, frame.x(), frame.baseY(), 0, BossBarLayout.HEIGHT, frame.fill(), BossBarLayout.HEIGHT);
        }

        Font font = mc.font;
        for (BossBarModel.Line line : frame.lines()) {
            g.drawString(font, line.text(), width / 2 - font.width(line.text()) / 2, line.y(), line.color(), true);
        }
    }
}
